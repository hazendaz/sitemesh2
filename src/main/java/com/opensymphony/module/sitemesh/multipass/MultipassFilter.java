/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.multipass;

import com.opensymphony.module.sitemesh.Page;
import com.opensymphony.module.sitemesh.PageParser;
import com.opensymphony.module.sitemesh.PageParserSelector;
import com.opensymphony.module.sitemesh.filter.PageResponseWrapper;
import com.opensymphony.sitemesh.Content;
import com.opensymphony.sitemesh.Decorator;
import com.opensymphony.sitemesh.DecoratorSelector;
import com.opensymphony.sitemesh.compatability.Content2HTMLPage;
import com.opensymphony.sitemesh.webapp.SiteMeshFilter;
import com.opensymphony.sitemesh.webapp.SiteMeshWebAppContext;
import com.opensymphony.sitemesh.webapp.decorator.BaseWebAppDecorator;
import com.opensymphony.sitemesh.webapp.decorator.NoDecorator;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * The Class MultipassFilter.
 */
public class MultipassFilter extends SiteMeshFilter {

    /**
     * Instantiates a new multipass filter.
     */
    public MultipassFilter() {
    }

    @Override
    protected DecoratorSelector initDecoratorSelector(SiteMeshWebAppContext context) {
        DecoratorSelector selector = super.initDecoratorSelector(context);
        return (content, selectionContext) -> {
            Decorator selected = selector.selectDecorator(content, selectionContext);
            if (selected instanceof NoDecorator) {
                return selected;
            }
            return new BaseWebAppDecorator() {
                @Override
                protected void render(Content source, HttpServletRequest request, HttpServletResponse response,
                        ServletContext servletContext, SiteMeshWebAppContext original) throws IOException {
                    // The decorator marks extracted properties on the shared content during rendering.
                    PageResponseWrapper buffer = secondPassResponse(response, new Content2HTMLPage(source, request));
                    SiteMeshWebAppContext buffered = new SiteMeshWebAppContext(request, buffer, servletContext);
                    buffered.setContentType(original.getContentType());
                    selected.render(source, buffered);
                    buffer.getPage();
                }
            };
        };
    }

    /**
     * Write decorator.
     *
     * @param response
     *            the response
     * @param page
     *            the page
     * @param dispatcher
     *            the dispatcher
     * @param request
     *            the request
     *
     * @throws ServletException
     *             the servlet exception
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    protected void writeDecorator(final HttpServletResponse response, final Page page, RequestDispatcher dispatcher,
            HttpServletRequest request) throws ServletException, IOException {
        PageResponseWrapper pageResponse = secondPassResponse(response, page);
        dispatcher.include(request, pageResponse);
        pageResponse.getPage();
    }

    /**
     * Second pass response.
     *
     * @param response
     *            the response
     * @param page
     *            the page
     *
     * @return the page response wrapper
     */
    private PageResponseWrapper secondPassResponse(HttpServletResponse response, Page page) {
        PageResponseWrapper pageResponse = new PageResponseWrapper(response, new PageParserSelector() {
            @Override
            public boolean shouldParsePage(String contentType) {
                return true;
            }

            @Override
            public PageParser getPageParser(String contentType) {
                return new MultipassReplacementPageParser(page, response);
            }
        });
        pageResponse.activateSiteMesh("text/html", response.getCharacterEncoding());
        return pageResponse;
    }

}
