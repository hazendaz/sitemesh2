/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html.tokenizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.html.Tag;
import com.opensymphony.module.sitemesh.html.Text;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * The Class TokenizerRecoveryTest.
 */
class TokenizerRecoveryTest {
    /**
     * Instantiates a new tokenizer recovery test.
     */
    TokenizerRecoveryTest() {
    }

    /**
     * Recovers from missing and invalid attribute values.
     */
    @Test
    void recoversFromMissingAndInvalidAttributeValues() {
        List<String> tags = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        new TagTokenizer("<a x=> <b x=/> <c x==y> <d disabled> <e path=/one/two> <unfinished")
                .start(new TokenHandler() {
                    @Override
                    public boolean shouldProcessTag(String name) {
                        return true;
                    }

                    @Override
                    public void tag(Tag tag) {
                        tags.add(tag.getName());
                    }

                    @Override
                    public void text(Text value) {
                    }

                    @Override
                    public void warning(String message, int line, int column) {
                        warnings.add(message);
                    }
                });
        assertEquals(List.of("a", "b", "c", "d", "e"), tags);
        assertTrue(warnings.contains("Illegal attribute value"));
    }

    /**
     * Skips unselected tags and captures many attributes.
     */
    @Test
    void skipsUnselectedTagsAndCapturesManyAttributes() {
        List<String> text = new ArrayList<>();
        List<String> tags = new ArrayList<>();
        new TagTokenizer("<skip a='x'>text</skip><keep a=1 b=2 c=3 d=4 e=5 f='six' flag/>").start(new TokenHandler() {
            @Override
            public boolean shouldProcessTag(String name) {
                return "keep".equals(name);
            }

            @Override
            public void tag(Tag tag) {
                assertEquals(Tag.EMPTY, tag.getType());
                assertEquals(7, tag.getAttributeCount());
                assertEquals("six", tag.getAttributeValue("F", false));
                assertFalse(tag.hasAttribute("F", true));
                assertTrue(tag.hasAttribute("flag", true));
                tags.add(tag.getContents());
            }

            @Override
            public void text(Text value) {
                text.add(value.getContents());
            }

            @Override
            public void warning(String message, int line, int column) {
            }
        });
        assertEquals(1, tags.size());
        assertEquals("<skip a='x'>text</skip>", String.join("", text));
    }

    /**
     * Reports malformed attributes and preserves unfinished tags.
     */
    @Test
    void reportsMalformedAttributesAndPreservesUnfinishedTags() {
        List<String> warnings = new ArrayList<>();
        List<String> text = new ArrayList<>();
        new TagTokenizer("<a =x>tail <unfinished").start(new TokenHandler() {
            @Override
            public boolean shouldProcessTag(String name) {
                return true;
            }

            @Override
            public void tag(Tag tag) {
            }

            @Override
            public void text(Text value) {
                text.add(value.getContents());
            }

            @Override
            public void warning(String message, int line, int column) {
                warnings.add(message);
            }
        });
        assertFalse(warnings.isEmpty());
        assertTrue(String.join("", text).contains("unfinished"));
    }
}
