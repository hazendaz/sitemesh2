/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/**
 * The Class RequestDispatcherWrapperTest.
 */
class RequestDispatcherWrapperTest {
    /**
     * Instantiates a new request dispatcher wrapper test.
     */
    RequestDispatcherWrapperTest() {
    }

    /**
     * Includes forwards once and suppresses conditional headers.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void includesForwardsOnceAndSuppressesConditionalHeaders() throws Exception {
        AtomicInteger includes = new AtomicInteger();
        RequestDispatcher dispatcher = new RequestDispatcher() {
            @Override
            public void forward(ServletRequest request, ServletResponse response) {
                throw new AssertionError("Forward must be converted to include");
            }

            @Override
            public void include(ServletRequest request, ServletResponse response) {
                includes.incrementAndGet();
            }
        };
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(), new Class<?>[] { HttpServletRequest.class },
                (object, method, args) -> {
                    switch (method.getName()) {
                        case "getRequestDispatcher":
                            return dispatcher;
                        case "getHeader":
                            return "original";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        PageRequestWrapper wrapper = new PageRequestWrapper(request);
        assertEquals("", wrapper.getHeader("if-modified-since"));
        assertEquals("original", wrapper.getHeader("Accept"));
        RequestDispatcher wrapped = wrapper.getRequestDispatcher("/page");
        wrapped.include(null, null);
        wrapped.forward(null, null);
        assertEquals(2, includes.get());
        assertThrows(IllegalStateException.class, () -> wrapped.include(null, null));
        assertThrows(IllegalStateException.class, () -> wrapped.forward(null, null));
    }
}
