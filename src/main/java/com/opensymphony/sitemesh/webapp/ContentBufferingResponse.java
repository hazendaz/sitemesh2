/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.sitemesh.webapp;

import com.opensymphony.module.sitemesh.PageParser;
import com.opensymphony.module.sitemesh.PageParserSelector;
import com.opensymphony.module.sitemesh.SitemeshBuffer;
import com.opensymphony.module.sitemesh.filter.PageResponseWrapper;
import com.opensymphony.sitemesh.Content;
import com.opensymphony.sitemesh.ContentProcessor;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.IOException;

/**
 * The Class ContentBufferingResponse.
 *
 * @since SiteMesh 3
 */
public class ContentBufferingResponse extends HttpServletResponseWrapper {

    // TODO: Temporary SM3 migration implementation! Wraps SM2 PageResponseWrapper. This class is an evil stopgap.
    // Eventually PageResponseWrapper will go away and the functionality will be rolled into this class.

    /** The page response wrapper. */
    private final PageResponseWrapper pageResponseWrapper;

    /** The content processor. */
    private final ContentProcessor contentProcessor;

    /** The web app context. */
    private final SiteMeshWebAppContext webAppContext;

    /**
     * Instantiates a new content buffering response.
     *
     * @param response
     *            the response
     * @param contentProcessor
     *            the content processor
     * @param webAppContext
     *            the web app context
     */
    public ContentBufferingResponse(HttpServletResponse response, final ContentProcessor contentProcessor,
            final SiteMeshWebAppContext webAppContext) {
        super(new PageResponseWrapper(response, webAppContext.getRequest(), new PageParserSelector() {
            @Override
            public boolean shouldParsePage(String contentType) {
                return contentProcessor.handles(contentType);
            }

            @Override
            public PageParser getPageParser(String contentType) {
                // Migration: Not actually needed by PageResponseWrapper, so long as getPage() isn't called.
                return null;
            }
        }) {
            {
                String type = response.getContentType();
                if (type != null) {
                    selectParser(type);
                }
            }

            @Override
            public void reset() {
                super.reset();
                webAppContext.setContentType(null);
            }

            @Override
            protected void selectParser(String contentType) {
                webAppContext.setContentType(contentType);
                super.selectParser(contentType);
            }
        });
        this.contentProcessor = contentProcessor;
        this.webAppContext = webAppContext;
        pageResponseWrapper = (PageResponseWrapper) getResponse();
    }

    /**
     * Checks if is using stream.
     *
     * @return true, if is using stream
     */
    public boolean isUsingStream() {
        return pageResponseWrapper.isUsingStream();
    }

    /**
     * Gets the content.
     *
     * @return the content
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    public Content getContent() throws IOException {
        SitemeshBuffer content = pageResponseWrapper.getContents();
        if (content != null) {
            return contentProcessor.build(content, webAppContext);
        }
        return null;
    }

}
