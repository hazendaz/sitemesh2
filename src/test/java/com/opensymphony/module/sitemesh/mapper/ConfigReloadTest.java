/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.opensymphony.module.sitemesh.factory.DefaultFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Class ConfigReloadTest.
 */
class ConfigReloadTest {
    /** The directory. */
    @TempDir
    Path directory;

    /**
     * Instantiates a new config reload test.
     */
    ConfigReloadTest() {
    }

    /**
     * Reloads changed configuration and keeps unchanged mappings.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void reloadsChangedConfigurationAndKeepsUnchangedMappings() throws Exception {
        Path file = directory.resolve("decorators.xml");
        Files.writeString(file,
                "<decorators defaultDir='/views'><decorator name='first' page='first.jsp'>"
                        + "<pattern>/one/*</pattern><init-param><param-name>color</param-name>"
                        + "<param-value>blue</param-value></init-param></decorator></decorators>");
        long originalTime = Files.getLastModifiedTime(file).toMillis();
        long interval = DefaultFactory.configCheckMillis;
        try {
            DefaultFactory.configCheckMillis = 0;
            ConfigLoader loader = new ConfigLoader(file.toFile());
            assertEquals("first", loader.getMappedName("/one/page"));
            assertEquals("/views/first.jsp", loader.getDecoratorByName("first").getPage());
            assertEquals("blue", loader.getDecoratorByName("first").getInitParameter("color"));
            assertNull(loader.getMappedName("/two/page"));
            Files.writeString(file, "<decorators><decorator name='second' page='/second.jsp' role='admin'>"
                    + "<url-pattern>/two/*</url-pattern></decorator></decorators>");
            Files.setLastModifiedTime(file, FileTime.fromMillis(originalTime + 5000));
            assertEquals("secondadmin", loader.getMappedName("/two/page"));
            assertEquals("/second.jsp", loader.getDecoratorByName("secondadmin").getPage());
            assertNull(loader.getDecoratorByName("first"));
            assertNull(loader.getMappedName("/one/page"));
        } finally {
            DefaultFactory.configCheckMillis = interval;
        }
    }
}
