/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.i18n;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

/**
 * Filter used by the acceptance webapp to preserve UTF-8 response encoding.
 */
public class EncodingFilter implements Filter {

    /**
     * Instantiates a new encoding filter.
     */
    public EncodingFilter() {
    }

    @Override
    public void destroy() {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        servletRequest.setCharacterEncoding("UTF-8");
        servletResponse.setContentType("text/html;charset=UTF-8");

        filterChain.doFilter(servletRequest, new HttpServletResponseWrapper((HttpServletResponse) servletResponse) {
            @Override
            public void setContentType(String contentType) {
                if (contentType.length() > "text/html".length() && contentType.startsWith("text/html")) {
                    // Keep the charset selected above when JSPs set the content type.
                } else {
                    super.setContentType(contentType);
                }
            }
        });
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }
}
