/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * The Class ContentLengthServlet.
 */
public class ContentLengthServlet extends HttpServlet {

    /**
     * Instantiates a new content length servlet.
     */
    public ContentLengthServlet() {
    }

    /**
     * Do get.
     *
     * @param request
     *            the request
     * @param response
     *            the response
     *
     * @throws ServletException
     *             the servlet exception
     * @throws IOException
     *             the io exception
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        int length = Integer.parseInt(request.getParameter("content-length"));
        if (request.getRequestURI().endsWith("ContentLengthNoDecorator")) {
            response.setContentLength(length);
        }
        for (int i = 0; i < length; i++) {
            response.getWriter().write("a");
        }
    }
}
