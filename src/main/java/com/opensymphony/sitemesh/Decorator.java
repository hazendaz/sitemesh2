/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.sitemesh;

/**
 * The Interface Decorator.
 *
 * @since SiteMesh 3
 */
public interface Decorator {

    /**
     * Render.
     *
     * @param content
     *            the content
     * @param context
     *            the context
     */
    void render(Content content, SiteMeshContext context);

}
