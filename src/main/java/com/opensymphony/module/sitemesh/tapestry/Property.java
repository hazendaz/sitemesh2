/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.tapestry;

import org.apache.hivemind.HiveMind;

/**
 * Because Tapestry templating works differently than JSP taglibs, the writeEntireProperty feature is not implemented
 * here. The built-in
 *
 * <pre>
 * {@code
 *   &#64;Body component is most frequently used, to do something like this taglib example:
 *       <p>
 *       <body bgcolor="White"<decorator:getProperty property="body.onload" writeEntireProperty="true" />>
 *       <p>
 *       it would be done like this in Tapestry:
 *       <p>
 *       <body jwcid="@Body" bgcolor="White" onload=
 *       "ognl:@org.opensymphony.module.sitemesh.tapestry@Util.getProperty('onload', requestCycle)"/>
 * }
 * </pre>
 */
public abstract class Property extends SiteMeshBase {

    /**
     * Instantiates a new property.
     */
    public Property() {
    }

    /**
     * Gets the property.
     *
     * @return the property
     */
    public abstract String getProperty();

    /**
     * Gets the default.
     *
     * @return the default
     */
    public abstract String getDefault();

    /**
     * Gets the value.
     *
     * @return the value
     */
    public String getValue() {
        String propertyName = getProperty();
        String propertyValue = getSiteMeshPage().getProperty(propertyName);

        if (HiveMind.isBlank(propertyValue)) {
            propertyValue = getDefault();
        }

        return propertyValue;
    }
}
