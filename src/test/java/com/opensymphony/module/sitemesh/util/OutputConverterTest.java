/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package com.opensymphony.module.sitemesh.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.StringWriter;
import java.io.Writer;

import org.junit.jupiter.api.Test;

class OutputConverterTest {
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
