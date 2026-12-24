/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.servlets;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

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
