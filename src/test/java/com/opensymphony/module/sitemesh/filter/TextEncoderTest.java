/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/**
 * The Class TextEncoderTest.
 */
class TextEncoderTest {
    /**
     * Instantiates a new text encoder test.
     */
    TextEncoderTest() {
    }

    /**
     * Decodes and trims buffers using the requested charset.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void decodesAndTrimsBuffersUsingTheRequestedCharset() throws Exception {
        TextEncoder encoder = new TextEncoder();
        assertEquals("café", new String(encoder.encode("café".getBytes(StandardCharsets.UTF_8), "UTF-8")));
        assertEquals("plain", new String(encoder.encode("plain".getBytes(Charset.defaultCharset()), null)));
        assertEquals("�", new String(encoder.encode(new byte[] { (byte) 0xff }, "UTF-8")));
        assertThrows(IOException.class, () -> encoder.encode(new byte[0], "X-unsupported-charset"));
    }
}
