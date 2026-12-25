/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.InputStream;

import org.junit.jupiter.api.Test;

/**
 * The Class ClassLoaderUtilTest.
 */
class ClassLoaderUtilTest {
    /**
     * Instantiates a new class loader util test.
     */
    ClassLoaderUtilTest() {
    }

    /**
     * Falls back to the calling loader.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void fallsBackToTheCallingLoader() throws Exception {
        Thread thread = Thread.currentThread();
        ClassLoader original = thread.getContextClassLoader();
        try {
            thread.setContextClassLoader(new ClassLoader(null) {
                @Override
                public java.net.URL getResource(String name) {
                    return null;
                }

                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    throw new ClassNotFoundException(name);
                }
            });
            assertSame(String.class, ClassLoaderUtil.loadClass("java.lang.String", getClass()));
            assertThrows(ClassNotFoundException.class, () -> ClassLoaderUtil.loadClass("missing.NoClass", getClass()));
            assertNotNull(ClassLoaderUtil.getResource("com/opensymphony/module/sitemesh/util/ClassLoaderUtil.class",
                    getClass()));
            try (InputStream stream = ClassLoaderUtil
                    .getResourceAsStream("com/opensymphony/module/sitemesh/util/ClassLoaderUtil.class", getClass())) {
                assertNotNull(stream);
            }
            assertNull(ClassLoaderUtil.getResource("missing-resource", getClass()));
        } finally {
            thread.setContextClassLoader(original);
        }
    }
}
