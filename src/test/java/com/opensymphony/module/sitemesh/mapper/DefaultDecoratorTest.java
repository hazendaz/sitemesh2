/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * The Class DefaultDecoratorTest.
 */
class DefaultDecoratorTest {
    /**
     * Instantiates a new default decorator test.
     */
    DefaultDecoratorTest() {
    }

    /**
     * Exposes metadata and optional parameters.
     */
    @Test
    void exposesMetadataAndOptionalParameters() {
        DefaultDecorator plain = new DefaultDecorator("plain", "/plain.jsp", null);
        assertNull(plain.getInitParameter("color"));
        assertFalse(plain.getInitParameterNames().hasNext());
        DefaultDecorator configured = new DefaultDecorator("named", "/page.jsp", "/other", "admin",
                Map.of("color", "blue"));
        assertEquals("named", configured.getName());
        assertEquals("/page.jsp", configured.getPage());
        assertEquals("/other", configured.getURIPath());
        assertEquals("admin", configured.getRole());
        assertEquals("blue", configured.getInitParameter("color"));
        assertNull(configured.getInitParameter("missing"));
        assertTrue(configured.getInitParameterNames().hasNext());
        assertEquals("color", configured.getInitParameterNames().next());
    }
}
