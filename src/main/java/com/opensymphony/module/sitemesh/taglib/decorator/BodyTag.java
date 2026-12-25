/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
/*
 * Title:        BodyTag
 * Description:
 *
 * This software is published under the terms of the OpenSymphony Software
 * License version 1.1, of which a copy has been included with this
 * distribution in the LICENSE.txt file.
 */

package com.opensymphony.module.sitemesh.taglib.decorator;

import com.opensymphony.module.sitemesh.taglib.AbstractTag;

/**
 * Write original Page body to out.
 *
 * @see com.opensymphony.module.sitemesh.HTMLPage#writeBody(java.io.Writer)
 */
public class BodyTag extends AbstractTag {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 1L;

    /**
     * Instantiates a new body tag.
     */
    public BodyTag() {
    }

    @Override
    public final int doEndTag() {
        try {
            getPage().writeBody(getOut());
        } catch (Exception e) {
            trace(e);
        }
        return EVAL_PAGE;
    }

}
