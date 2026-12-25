/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
/*
 * Title:        UsePageTag
 * Description:
 *
 * This software is published under the terms of the OpenSymphony Software
 * License version 1.1, of which a copy has been included with this
 * distribution in the LICENSE.txt file.
 */

package com.opensymphony.module.sitemesh.taglib.decorator;

import com.opensymphony.module.sitemesh.taglib.AbstractTag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.PageContext;

/**
 * Expose the Page as a bean to the page which can then be accessed from scriptlets.
 * <p>
 * Depending on the TEI used, the object will be {@link com.opensymphony.module.sitemesh.Page} or
 * {@link com.opensymphony.module.sitemesh.HTMLPage}.
 *
 * @see UsePageTEI
 * @see UseHTMLPageTEI
 */
public class UsePageTag extends AbstractTag {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = 1L;

    /**
     * Instantiates a new use page tag.
     */
    public UsePageTag() {
    }

    @Override
    public final int doEndTag() throws JspException {
        pageContext.setAttribute(id, getPage(), PageContext.PAGE_SCOPE);
        return EVAL_PAGE;
    }
}
