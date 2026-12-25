/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.html.util.StringSitemeshBuffer;

import java.io.StringWriter;

import org.junit.jupiter.api.Test;

/**
 * The Class BufferFragmentTest.
 */
class BufferFragmentTest {
    /**
     * Instantiates a new buffer fragment test.
     */
    BufferFragmentTest() {
    }

    /**
     * Deletes ranges and copies fragments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void deletesRangesAndCopiesFragments() throws Exception {
        SitemeshBuffer buffer = new DefaultSitemeshBuffer("0123456789".toCharArray());
        SitemeshBufferFragment.Builder builder = SitemeshBufferFragment.builder().setBuffer(buffer).markStart(1).end(9)
                .markStartDelete(3).endDelete(5).delete(7, 1);
        SitemeshBufferFragment fragment = builder.build();
        assertEquals("12568", fragment.getStringContent());
        assertEquals(5, fragment.getTotalLength());
        assertEquals(1, fragment.getStart());
        assertEquals(8, fragment.getLength());
        assertTrue(fragment.toString().contains("start=1"));
        SitemeshBufferFragment copy = SitemeshBufferFragment.builder(fragment).delete(1, 1).build();
        assertEquals("2568", copy.getStringContent());
        assertEquals("12568", fragment.getStringContent());
        assertThrows(IllegalStateException.class, () -> builder.endDelete(6));
        builder.markStartDelete(2);
        assertThrows(IllegalStateException.class, () -> builder.markStartDelete(3));
    }

    /**
     * Inserts nested fragments at boundaries.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void insertsNestedFragmentsAtBoundaries() throws Exception {
        SitemeshBufferFragment nested = StringSitemeshBuffer.createBufferFragment("X");
        SitemeshBuffer buffer = DefaultSitemeshBuffer.builder().setBuffer("abcd".toCharArray()).setLength(4)
                .insert(0, nested).insert(2, nested).insert(4, nested).build();
        assertTrue(buffer.hasFragments());
        assertFalse(new DefaultSitemeshBuffer(new char[0]).hasFragments());
        assertEquals(7, buffer.getTotalLength());
        assertEquals(2, buffer.getTotalLength(1, 1));
        StringWriter out = new StringWriter();
        buffer.writeTo(out, 1, 2);
        assertEquals("bXc", out.toString());
        SitemeshBufferFragment fragment = SitemeshBufferFragment.builder().setBuffer(buffer).insert(1, "Y").build();
        assertEquals("XaYbXcdX", fragment.getStringContent());
    }
}
