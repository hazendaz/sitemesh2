/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
/*
 * Title:        TitleTag
 * Description:
 *
 * This software is published under the terms of the OpenSymphony Software
 * License version 1.1, of which a copy has been included with this
 * distribution in the LICENSE.txt file.
 */

package com.opensymphony.module.sitemesh.taglib.decorator;

import com.opensymphony.module.sitemesh.taglib.AbstractTag;

/**
 * Write the Page <code>&lt;title&gt;</code> value to out.
 *
 * @see com.opensymphony.module.sitemesh.HTMLPage#getTitle()
 */
public class TitleTag extends AbstractTag {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 1L;

    /** The default title. */
    private String defaultTitle = null;

    /**
     * Instantiates a new title tag.
     */
    public TitleTag() {
    }

    /**
     * Value to write if no title is found (optional).
     *
     * @param defaultTitle
     *            the new default
     */
    public void setDefault(String defaultTitle) {
        this.defaultTitle = defaultTitle;
    }

    @Override
    public final int doEndTag() {
        try {
            String title = getPage().getTitle();
            if (title == null || title.trim().length() == 0) {
                title = defaultTitle;
            }
            if (title != null) {
                getOut().write(title);
            }
        } catch (Exception e) {
            trace(e);
        }
        return EVAL_PAGE;
    }

}
