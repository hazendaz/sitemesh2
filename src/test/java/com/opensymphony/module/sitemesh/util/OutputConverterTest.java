/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.StringWriter;
import java.io.Writer;

import org.junit.jupiter.api.Test;

/**
 * The Class OutputConverterTest.
 */
class OutputConverterTest {
    /**
     * Instantiates a new output converter test.
     */
    OutputConverterTest() {
    }

    /**
     * Applies resin encoding workaround only when enabled.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void appliesResinEncodingWorkaroundOnlyWhenEnabled() throws Exception {
        String key = OutputConverter.WORK_AROUND_RESIN_I18N_BUG;
        String original = System.getProperty(key);
        try {
            System.clearProperty(key);
            StringWriter target = new StringWriter();
            assertSame(target, OutputConverter.getWriter(target));
            assertEquals("café", OutputConverter.convert("café"));
            System.setProperty(key, "true");
            assertEquals("cafÃ©", OutputConverter.convert("café"));
            try (Writer writer = OutputConverter.getWriter(target)) {
                writer.write("café");
                writer.flush();
            }
            assertEquals("cafÃ©", target.toString());
        } finally {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }
}
