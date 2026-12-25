/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Class PathMapperTest.
 */
class PathMapperTest {

    /**
     * Handles wildcard boundaries and repeated stars.
     */
    @Test
    void handlesWildcardBoundariesAndRepeatedStars() {
        PathMapper mapper = new PathMapper();
        mapper.put("match", "ab*cd*ef");
        mapper.put("default", "*");
        for (String path : new String[] { "abcdef", "abXcdYef", "ABcdEF", "ab123cd456ef" }) {
            assertEquals("match", mapper.get(path), path);
        }
        for (String path : new String[] { "", "a", "ab", "abef", "abdcxxef", "xxcdxef", "abxxcdxxeg" }) {
            assertEquals("default", mapper.get(path), path);
        }
        PathMapper adjacent = new PathMapper();
        adjacent.put("match", "*a**b*");
        adjacent.put("default", "*");
        assertEquals("match", adjacent.get("aab"));
        assertEquals("match", adjacent.get("xxaYYbzz"));
        assertEquals("default", adjacent.get("bba"));
    }

    /**
     * Matches and rejects patterns with multiple stars.
     */
    @Test
    void matchesAndRejectsPatternsWithMultipleStars() {
        PathMapper mapper = new PathMapper();
        mapper.put("fallback", "*");
        mapper.put("middle", "/start/*one*two*/end");
        mapper.put("adjacent", "/other/**part**/end");
        mapper.put("question", "/file?.txt");
        assertEquals("middle", mapper.get("/start/xoneYtwoZ/end"));
        assertEquals("middle", mapper.get("/START/onetwo/end"));
        assertEquals("fallback", mapper.get("/start/one/end"));
        assertEquals("fallback", mapper.get("/start/twoone/end"));
        assertEquals("fallback", mapper.get("/start/onetwo/other"));
        assertEquals("adjacent", mapper.get("/other/part/end"));
        assertEquals("adjacent", mapper.get("/other/xxpartyy/end"));
        assertEquals("fallback", mapper.get("/other/no/end"));
        assertEquals("question", mapper.get("/file1.txt"));
        assertEquals("fallback", mapper.get("/file12.txt"));
        assertEquals("fallback", mapper.get("/file1.txz"));
    }

    /** The path mapper. */
    private PathMapper pathMapper;

    /**
     * Instantiates a new path mapper test.
     */
    PathMapperTest() {
    }

    /**
     * The test setup. throws Exception the exception
     *
     * @throws Exception
     *             the exception
     */
    @BeforeEach
    void setUp() throws Exception {
        pathMapper = new PathMapper();

        // exact matches come first
        pathMapper.put("exact1", "/myexactfile.html");
        pathMapper.put("exact2", "/mydir/myexactfile.html");
        pathMapper.put("exact3", "/mydir/myexactfile.jsp");
        pathMapper.put("exact4", "/mydir/dodo");

        // then the complex matches
        pathMapper.put("complex1", "/mydir/*");
        pathMapper.put("complex2", "/mydir/otherdir/*.jsp");
        pathMapper.put("complex3", "/otherdir/*.??p");
        pathMapper.put("complex4", "*.xml");
        pathMapper.put("complex5", "/*/admin/*.??ml");
        pathMapper.put("complex6", "/*/complexx/a*b.x?tml");

        // if all the rest fails, use the default matches
        pathMapper.put("default", "*");
    }

    /**
     * Test hardening.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void hardening() throws Exception {
        PathMapper bad = new PathMapper();
        bad.put(null, null);
        Assertions.assertNull(bad.get(null));
        Assertions.assertNull(bad.get(""));
        Assertions.assertNull(bad.get("/somenonexistingpath"));
    }

    /**
     * Test find exact key.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void findExactKey() throws Exception {
        Assertions.assertEquals("exact1", pathMapper.get("/myexactfile.html"));
        Assertions.assertEquals("exact2", pathMapper.get("/mydir/myexactfile.html"));
        Assertions.assertEquals("exact3", pathMapper.get("/mydir/myexactfile.jsp"));
        Assertions.assertEquals("exact4", pathMapper.get("/mydir/dodo"));
    }

    /**
     * Test find complex key.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void findComplexKey() throws Exception {
        Assertions.assertEquals("complex1", pathMapper.get("/mydir/"));
        Assertions.assertEquals("complex1", pathMapper.get("/mydir/test1.xml"));
        Assertions.assertEquals("complex1", pathMapper.get("/mydir/test321.jsp"));
        Assertions.assertEquals("complex1", pathMapper.get("/mydir/otherdir"));

        Assertions.assertEquals("complex2", pathMapper.get("/mydir/otherdir/test321.jsp"));

        Assertions.assertEquals("complex3", pathMapper.get("/otherdir/test2.jsp"));
        Assertions.assertEquals("complex3", pathMapper.get("/otherdir/test2.bpp"));

        Assertions.assertEquals("complex4", pathMapper.get("/somedir/one/two/some/deep/file/test.xml"));
        Assertions.assertEquals("complex4", pathMapper.get("/somedir/321.jsp.xml"));

        Assertions.assertEquals("complex5", pathMapper.get("/mydir/otherdir/admin/myfile.html"));
        Assertions.assertEquals("complex5", pathMapper.get("/mydir/somedir/admin/text.html"));

        Assertions.assertEquals("complex6", pathMapper.get("/mydir/complexx/a-some-test-b.xctml"));
        Assertions.assertEquals("complex6", pathMapper.get("/mydir/complexx/a b.xhtml"));
        Assertions.assertEquals("complex6", pathMapper.get("/mydir/complexx/a___b.xhtml"));
    }

    /**
     * Test find default key.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void findDefaultKey() throws Exception {
        Assertions.assertEquals("default", pathMapper.get(null));
        Assertions.assertEquals("default", pathMapper.get("/"));
        Assertions.assertEquals("default", pathMapper.get("/*"));
        Assertions.assertEquals("default", pathMapper.get("*"));
        Assertions.assertEquals("default", pathMapper.get("blah.txt"));
        Assertions.assertEquals("default", pathMapper.get("somefilewithoutextension"));
        Assertions.assertEquals("default", pathMapper.get("/file_with_underscores-and-dashes.test"));
        Assertions.assertEquals("default", pathMapper.get("/tuuuu*/file.with.dots.test.txt"));
    }
}
