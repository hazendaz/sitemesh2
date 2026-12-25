/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.sitemesh;

/**
 * The Interface SiteMeshContext.
 *
 * @since SiteMesh 3
 */
public interface SiteMeshContext {

    /**
     * Sets the content type.
     *
     * @param contentType
     *            the new content type
     */
    void setContentType(String contentType);

    /**
     * Gets the content type.
     *
     * @return the content type
     */
    String getContentType();

}
