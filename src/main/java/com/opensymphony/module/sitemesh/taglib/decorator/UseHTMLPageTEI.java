/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
/*
 * Title:        UseHTMLPageTEI
 * Description:
 *
 * This software is published under the terms of the OpenSymphony Software
 * License version 1.1, of which a copy has been included with this
 * distribution in the LICENSE.txt file.
 */

package com.opensymphony.module.sitemesh.taglib.decorator;

/**
 * TagExtraInfo implementation to expose HTMLPage object as variable.
 *
 * @see UsePageTag
 * @see UsePageTEI
 *
 * @author <a href="joe@truemesh.com">Joe Walnes</a>
 */
public class UseHTMLPageTEI extends UsePageTEI {
    /**
     * Instantiates a new use html page tei.
     */
    public UseHTMLPageTEI() {
    }

    @Override
    protected String getType() {
        return "com.opensymphony.module.sitemesh.HTMLPage";
    }
}
