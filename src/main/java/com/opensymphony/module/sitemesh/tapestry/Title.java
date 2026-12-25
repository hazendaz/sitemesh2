/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.tapestry;

import org.apache.hivemind.HiveMind;

/**
 * The Class Title.
 */
public abstract class Title extends SiteMeshBase {

    /**
     * Instantiates a new title.
     */
    public Title() {
    }

    /**
     * Gets the default.
     *
     * @return the default
     */
    public abstract String getDefault();

    /**
     * Gets the title.
     *
     * @return the title
     */
    public String getTitle() {
        String title = getSiteMeshPage().getTitle();
        return HiveMind.isBlank(title) ? getDefault() : title;
    }
}
