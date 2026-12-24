/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.servlets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServlet;

import java.io.IOException;

/**
 * The Class ForwardServlet.
 */
public class ForwardServlet extends HttpServlet {
    /**
     * Instantiates a new forward servlet.
     */
    public ForwardServlet() {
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
        String targetUrl = request.getParameter("target");
        request.getRequestDispatcher(targetUrl).forward(request, response);
    }
}
