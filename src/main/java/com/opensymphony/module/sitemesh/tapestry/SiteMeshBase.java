/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.tapestry;

import com.opensymphony.module.sitemesh.Page;

import org.apache.tapestry.BaseComponent;

/**
 * Base class for Tapestry decorator components.
 */
public class SiteMeshBase extends BaseComponent {

    /**
     * Instantiates a new site mesh base.
     */
    public SiteMeshBase() {
    }

    /**
     * Gets the site mesh page.
     *
     * @return the site mesh page
     */
    public Page getSiteMeshPage() {
        return Util.getPage(getPage().getRequestCycle());
    }
}
