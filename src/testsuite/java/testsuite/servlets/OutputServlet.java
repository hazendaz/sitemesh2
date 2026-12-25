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
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;

/**
 * The Class OutputServlet.
 */
public class OutputServlet extends HttpServlet {
    /**
     * Instantiates a new output servlet.
     */
    public OutputServlet() {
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
        String mode = request.getParameter("out");
        String reset = request.getParameter("reset");
        if (reset != null) {
            response.setContentType("text/html");
            response.setHeader("X-Before-Reset", "present");
            response.getWriter().write("discarded");
            if ("full".equals(reset)) {
                response.reset();
            } else {
                response.resetBuffer();
            }
        }
        PrintWriter pw = null;

        if (mode.equals("stream")) {
            OutputStreamWriter osw = new OutputStreamWriter(response.getOutputStream(), Charset.forName(response.getCharacterEncoding()));
            pw = new PrintWriter(osw);
        }

        if (pw == null) {
            pw = response.getWriter();
        }
        response.setContentType("text/html");
        pw.println("<html><head><title>Servlet using " + mode + "</title></head>");
        pw.println("<body>This is a servlet using " + mode + " to output</body></html>");
        pw.flush();
    }
}
