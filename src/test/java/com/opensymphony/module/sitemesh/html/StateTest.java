/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * The Class StateTest.
 */
class StateTest {

    /**
     * The Class DummyRule.
     */
    private static final class DummyRule extends BasicRule {

        /**
         * Instantiates a new dummy rule.
         *
         * @param acceptableTagName
         *            the acceptable tag name
         */
        private DummyRule(String acceptableTagName) {
            super(acceptableTagName);
        }

        @Override
        public void process(Tag tag) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Instantiates a new state test.
     */
    StateTest() {
    }

    /**
     * Test maps tag name to rule.
     */
    @Test
    void mapsTagNameToRule() {
        TagRule mouseRule = new DummyRule("mouse");
        TagRule donkeyRule = new DummyRule("donkey");
        TagRule lemonRule = new DummyRule("lemon");

        State state = new State();
        state.addRule(mouseRule);
        state.addRule(donkeyRule);
        state.addRule(lemonRule);

        Assertions.assertSame(donkeyRule, state.getRule("donkey"));
        Assertions.assertSame(lemonRule, state.getRule("lemon"));
        Assertions.assertSame(mouseRule, state.getRule("mouse"));
    }

    /**
     * Test exposes whether it should process A tag based on available rules.
     */
    @Test
    void exposesWhetherItShouldProcessATagBasedOnAvailableRules() {
        TagRule mouseRule = new DummyRule("mouse");
        TagRule donkeyRule = new DummyRule("donkey");
        TagRule lemonRule = new DummyRule("lemon");

        State state = new State();
        state.addRule(mouseRule);
        state.addRule(donkeyRule);
        state.addRule(lemonRule);

        Assertions.assertTrue(state.shouldProcessTag("donkey"));
        Assertions.assertTrue(state.shouldProcessTag("lemon"));
        Assertions.assertFalse(state.shouldProcessTag("yeeeehaa"));
    }

    /**
     * Test returns most recently added rule if multiple matches found.
     */
    @Test
    void returnsMostRecentlyAddedRuleIfMultipleMatchesFound() {
        TagRule oldRule = new DummyRule("something");
        TagRule newRule = new DummyRule("something");

        State state = new State();
        state.addRule(oldRule);
        state.addRule(newRule);

        Assertions.assertSame(newRule, state.getRule("something"));
    }
}
