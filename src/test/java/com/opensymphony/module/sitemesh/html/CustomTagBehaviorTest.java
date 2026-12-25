/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.html.tokenizer.TagTokenizer;
import com.opensymphony.module.sitemesh.html.tokenizer.TokenHandler;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

/**
 * The Class CustomTagBehaviorTest.
 */
class CustomTagBehaviorTest {
    /**
     * Instantiates a new custom tag behavior test.
     */
    CustomTagBehaviorTest() {
    }

    /**
     * Grows attributes and compares tag structure.
     */
    @Test
    void growsAttributesAndComparesTagStructure() {
        CustomTag first = new CustomTag("a", Tag.OPEN);
        CustomTag second = new CustomTag("a", Tag.OPEN);
        for (int i = 0; i < 8; i++) {
            first.addAttribute("key" + i, "value" + i);
            second.addAttribute("key" + i, "value" + i);
        }
        assertTrue(first.equals(second));
        second.setAttributeValue(0, "changed");
        assertFalse(first.equals(second));
        second.setAttributeValue(0, "value0");
        second.setName("b");
        assertFalse(first.equals(second));
        second.setName("a");
        second.setType(Tag.EMPTY);
        assertFalse(first.equals(second));
        first.removeAttribute(0);
        assertEquals(7, first.getAttributeCount());
        assertEquals("value1", first.getAttributeValue(0));
    }

    /**
     * Copies and edits attributes without changing the original.
     */
    @Test
    void copiesAndEditsAttributesWithoutChangingTheOriginal() {
        CustomTag original = new CustomTag("input", Tag.EMPTY);
        original.addAttribute("Name", "first");
        original.addAttribute("disabled", null);
        CustomTag copy = new CustomTag(original);
        assertEquals(2, copy.getAttributeCount());
        assertEquals(0, copy.getAttributeIndex("name", false));
        assertEquals(-1, copy.getAttributeIndex("name", true));
        assertTrue(copy.hasAttribute("disabled", true));
        assertNull(copy.getAttributeValue("missing", false));
        copy.setAttributeValue("name", false, "second");
        copy.setAttributeValue("class", true, "wide");
        copy.setAttributeName(1, "readonly");
        copy.setAttributeValue(1, "yes");
        copy.removeAttribute("CLASS", false);
        assertEquals("<input Name=\"second\" readonly=\"yes\"/>", copy.toString());
        assertEquals("<input Name=\"first\" disabled/>", original.getContents());
        assertThrows(IllegalArgumentException.class, () -> copy.removeAttribute("missing", true));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> copy.removeAttribute(10));
        copy.setName("button");
        copy.setType(Tag.CLOSE);
        assertEquals("</button Name=\"second\" readonly=\"yes\">", copy.getContents());
        assertThrows(IllegalArgumentException.class, () -> copy.setName(null));
        assertThrows(IllegalArgumentException.class, () -> copy.setName(""));
        assertThrows(IllegalArgumentException.class, () -> copy.setType(99));
    }

    /**
     * Copies token and generic tags and grows empty attribute storage.
     */
    @Test
    void copiesTokenAndGenericTagsAndGrowsEmptyAttributeStorage() {
        AtomicReference<CustomTag> captured = new AtomicReference<>();
        new TagTokenizer("<a href='x' title='y'>").start(new TokenHandler() {
            @Override
            public boolean shouldProcessTag(String name) {
                return true;
            }

            @Override
            public void tag(Tag tag) {
                captured.set(new CustomTag(tag));
            }

            @Override
            public void text(Text text) {
            }

            @Override
            public void warning(String message, int line, int column) {
            }
        });
        assertEquals("<a href=\"x\" title=\"y\">", captured.get().getContents());
        Tag generic = (Tag) Proxy.newProxyInstance(Tag.class.getClassLoader(), new Class<?>[] { Tag.class },
                (object, method, args) -> {
                    switch (method.getName()) {
                        case "getName":
                            return "br";
                        case "getType":
                            return Tag.EMPTY;
                        case "getAttributeCount":
                            return 0;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        CustomTag empty = new CustomTag(generic);
        empty.addAttribute("id", "one");
        assertEquals("<br id=\"one\"/>", empty.getContents());
        CustomTag copy = new CustomTag(empty);
        assertTrue(copy.equals(copy));
        assertFalse(copy.equals(null));
        assertFalse(copy.equals("br"));
        assertNotEquals(copy, new CustomTag("other", Tag.EMPTY));
        assertEquals(0, copy.getPosition());
        assertEquals(0, copy.getLength());
        CustomTag same = new CustomTag(empty);
        assertEquals(copy, same);
        assertEquals(copy.hashCode(), same.hashCode());
    }
}
