/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.factory;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/**
 * The Class FactoryExceptionTest.
 */
class FactoryExceptionTest {
    /**
     * Instantiates a new factory exception test.
     */
    FactoryExceptionTest() {
    }

    /**
     * Prints nested cause to both output types.
     */
    @Test
    void printsNestedCauseToBothOutputTypes() {
        Exception cause = new Exception("original");
        FactoryException exception = new FactoryException("factory failed", cause);
        assertSame(cause, exception.getRootCause());
        assertNull(new FactoryException().getRootCause());
        assertNull(new FactoryException("message").getRootCause());
        assertSame(cause, new FactoryException(cause).getRootCause());
        StringWriter text = new StringWriter();
        exception.printStackTrace(new PrintWriter(text));
        assertTrue(text.toString().contains("Root cause:"));
        assertTrue(text.toString().contains("original"));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        exception.printStackTrace(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("original"));
        text = new StringWriter();
        new FactoryException("message").printStackTrace(new PrintWriter(text));
        assertTrue(text.toString().contains("message"));
    }
}
