/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html.tokenizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.html.Tag;
import com.opensymphony.module.sitemesh.html.Text;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * The Class TokenizerBufferTest.
 */
class TokenizerBufferTest {
    /**
     * Instantiates a new tokenizer buffer test.
     */
    TokenizerBufferTest() {
    }

    /**
     * Tokenizes large unicode inputs across reader buffers.
     */
    @Test
    void tokenizesLargeUnicodeInputsAcrossReaderBuffers() {
        String body = "x".repeat(2047) + "😀" + "é".repeat(5000);
        String attribute = "value".repeat(900);
        List<String> text = new ArrayList<>();
        List<String> attributes = new ArrayList<>();
        new TagTokenizer(body + "<item data='" + attribute + "'/>" + body).start(new TokenHandler() {
            @Override
            public boolean shouldProcessTag(String name) {
                return true;
            }

            @Override
            public void tag(Tag tag) {
                attributes.add(tag.getAttributeValue("data", true));
            }

            @Override
            public void text(Text value) {
                text.add(value.getContents());
            }

            @Override
            public void warning(String message, int line, int column) {
                throw new AssertionError(message);
            }
        });
        assertEquals(body + body, String.join("", text));
        assertEquals(List.of(attribute), attributes);
        assertTrue(body.length() > 2048);
    }
}
