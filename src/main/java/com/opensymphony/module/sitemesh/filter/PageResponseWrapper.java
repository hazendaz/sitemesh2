/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
/* This software is published under the terms of the OpenSymphony Software
 * License version 1.1, of which a copy has been included with this
 * distribution in the LICENSE.txt file. */
package com.opensymphony.module.sitemesh.filter;

import com.opensymphony.module.sitemesh.Page;
import com.opensymphony.module.sitemesh.PageParserSelector;
import com.opensymphony.module.sitemesh.RequestConstants;
import com.opensymphony.module.sitemesh.SitemeshBuffer;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Implementation of HttpServletResponseWrapper that captures page data instead of sending to the writer.
 * <p>
 * Should be used in filter-chains or when forwarding/including pages using a RequestDispatcher.
 */
public class PageResponseWrapper extends HttpServletResponseWrapper {

    /** The routable print writer. */
    private final RoutablePrintWriter routablePrintWriter;

    /** The routable servlet output stream. */
    private final RoutableServletOutputStream routableServletOutputStream;

    /** The parser selector. */
    private final PageParserSelector parserSelector;

    /** The request. */
    private final HttpServletRequest request;

    /** The buffer. */
    private Buffer buffer;

    /** The aborted. */
    private boolean aborted;

    /** The parseable page. */
    private boolean parseablePage;

    /**
     * Instantiates a new page response wrapper.
     *
     * @param response
     *            the response
     * @param parserSelector
     *            the parser selector
     */
    public PageResponseWrapper(final HttpServletResponse response, PageParserSelector parserSelector) {
        this(response, null, parserSelector);
    }

    /**
     * Wrap a response with support for request-scoped decoration bypass.
     *
     * @param response
     *            the response to wrap
     * @param request
     *            the request or null
     * @param parserSelector
     *            the parser selector
     */
    public PageResponseWrapper(HttpServletResponse response, HttpServletRequest request,
            PageParserSelector parserSelector) {
        super(response);
        this.request = request;
        this.parserSelector = parserSelector;

        routablePrintWriter = new RoutablePrintWriter(response::getWriter);
        routableServletOutputStream = new RoutableServletOutputStream(response::getOutputStream);

    }

    /**
     * Set the content-type of the request and store it so it can be passed to the
     * {@link com.opensymphony.module.sitemesh.PageParser}.
     */
    @Override
    public void setContentType(String type) {
        super.setContentType(type);
        selectParser(type);
    }

    /**
     * Select a parser without resetting the response headers.
     *
     * @param type
     *            the response content type
     */
    protected void selectParser(String type) {
        if (type != null) {
            HttpContentType httpContentType = new HttpContentType(type);

            if (parserSelector.shouldParsePage(httpContentType.getType())) {
                activateSiteMesh(httpContentType.getType(), httpContentType.getEncoding());
            } else {
                deactivateSiteMesh();
            }
        }
    }

    /**
     * Activate site mesh.
     *
     * @param contentType
     *            the content type
     * @param encoding
     *            the encoding
     */
    public void activateSiteMesh(String contentType, String encoding) {
        if (parseablePage || bufferingDisabled()) {
            return;
        }
        // A container may set a zero or source-page length before the content type is known.
        // The buffered, decorated response will have a different length, so discard it.
        super.setHeader("Content-Length", null);
        buffer = new Buffer(parserSelector.getPageParser(contentType), encoding);
        routablePrintWriter.updateDestination(() -> bypassBuffer() ? getResponse().getWriter() : buffer.getWriter());
        routableServletOutputStream
                .updateDestination(() -> bypassBuffer() ? getResponse().getOutputStream() : buffer.getOutputStream());
        parseablePage = true;
    }

    /**
     * Buffering disabled.
     *
     * @return true, if successful
     */
    private boolean bufferingDisabled() {
        return request != null && request.getAttribute(RequestConstants.DISABLE_BUFFER_AND_DECORATION) != null;
    }

    // The servlet can opt out after obtaining the writer or stream but before writing.
    /**
     * Bypass buffer.
     *
     * @return true, if successful
     */
    private boolean bypassBuffer() {
        if (bufferingDisabled()) {
            deactivateSiteMesh();
            return true;
        }
        return false;
    }

    /**
     * Deactivate site mesh.
     */
    private void deactivateSiteMesh() {
        parseablePage = false;
        buffer = null;
        routablePrintWriter.updateDestination(() -> getResponse().getWriter());
        routableServletOutputStream.updateDestination(() -> getResponse().getOutputStream());
    }

    /**
     * Prevent content-length being set if page is parseable.
     */
    @Override
    public void setContentLength(int contentLength) {
        if (!parseablePage) {
            super.setContentLength(contentLength);
        }
    }

    /**
     * Prevent the content length being set if the page is parseable.
     *
     * @param contentLength
     *            the content length
     */
    @Override
    public void setContentLengthLong(long contentLength) {
        if (!parseablePage) {
            super.setContentLengthLong(contentLength);
        }
    }

    @Override
    public void reset() {
        super.reset();
        aborted = false;
        deactivateSiteMesh();
    }

    /**
     * Discard the body while retaining the selected writer or stream.
     *
     * @throws IllegalStateException
     *             if the response has already been committed
     */
    @Override
    public void resetBuffer() {
        super.resetBuffer();
        if (buffer != null) {
            buffer.resetBuffer();
        }
    }

    /**
     * Prevent buffer from being flushed if this is a page being parsed.
     */
    @Override
    public void flushBuffer() throws IOException {
        if (!parseablePage) {
            super.flushBuffer();
        }
    }

    /**
     * Prevent content-length being set if page is parseable.
     */
    @Override
    public void setHeader(String name, String value) {
        if (name.equalsIgnoreCase("content-type")) { // ensure ContentType is always set through setContentType()
            setContentType(value);
        } else if (!parseablePage || !name.equalsIgnoreCase("content-length")) {
            super.setHeader(name, value);
        }
    }

    /**
     * Prevent content-length being set if page is parseable.
     */
    @Override
    public void addHeader(String name, String value) {
        if (name.equalsIgnoreCase("content-type")) { // ensure ContentType is always set through setContentType()
            setContentType(value);
        } else if (!parseablePage || !name.equalsIgnoreCase("content-length")) {
            super.addHeader(name, value);
        }
    }

    /**
     * If 'not modified' (304) HTTP status is being sent - then abort parsing, as there shouldn't be any body
     */
    @Override
    public void setStatus(int sc) {
        if (sc == HttpServletResponse.SC_NOT_MODIFIED) {
            aborted = true;
            // route any content back to the original writer. There shouldn't be any content, but just to be safe
            deactivateSiteMesh();
        }
        super.setStatus(sc);
    }

    @Override
    public ServletOutputStream getOutputStream() {
        if (buffer != null) {
            buffer.getOutputStream();
        }
        return routableServletOutputStream;
    }

    @Override
    public PrintWriter getWriter() {
        if (buffer != null) {
            buffer.getWriter();
        }
        return routablePrintWriter;
    }

    /**
     * Gets the page.
     *
     * @return the page
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    public Page getPage() throws IOException {
        if (aborted || !parseablePage) {
            return null;
        }
        return buffer.parse();
    }

    @Override
    public void sendError(int sc) throws IOException {
        aborted = true;
        super.sendError(sc);
    }

    @Override
    public void sendError(int sc, String msg) throws IOException {
        aborted = true;
        super.sendError(sc, msg);
    }

    @Override
    public void sendRedirect(String location) throws IOException {
        aborted = true;
        super.sendRedirect(location);
    }

    /**
     * Checks if is using stream.
     *
     * @return true, if is using stream
     */
    public boolean isUsingStream() {
        return buffer != null && buffer.isUsingStream();
    }

    /**
     * Gets the contents.
     *
     * @return the contents
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    public SitemeshBuffer getContents() throws IOException {
        if (aborted || !parseablePage) {
            return null;
        }
        return buffer.getContents();
    }

}
