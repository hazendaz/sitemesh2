/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html.tokenizer;

/**
 * Splits a chunk of HTML into 'text' and 'tag' tokens, for easy processing. Is VERY tolerant to badly formed HTML.
 * <h2>Usage</h2>
 * <p>
 * You need to supply a custom {@link TokenHandler} that will receive callbacks as text and tags are processed.
 *
 * <pre>
 * char[] input = ...;
 * HTMLTagTokenizer tokenizer = new HTMLTagTokenizer(input);
 * TokenHandler handler = new MyTokenHandler();
 * tokenizer.start(handler);
 * </pre>
 *
 * @see TokenHandler
 * @see com.opensymphony.module.sitemesh.parser.HTMLPageParser
 */
public class TagTokenizer {

    /** The input. */
    private final char[] input;

    /** The length. */
    private final int length;

    /**
     * Instantiates a new tag tokenizer.
     *
     * @param input
     *            the input
     */
    public TagTokenizer(char[] input) {
        this(input, input.length);
    }

    /**
     * Instantiates a new tag tokenizer.
     *
     * @param input
     *            the input
     * @param length
     *            the length
     */
    public TagTokenizer(char[] input, int length) {
        this.input = input;
        this.length = length;
    }

    /**
     * Instantiates a new tag tokenizer.
     *
     * @param input
     *            the input
     */
    public TagTokenizer(String input) {
        this(input.toCharArray());
    }

    /**
     * Start.
     *
     * @param handler
     *            the handler
     */
    public void start(TokenHandler handler) {
        Parser parser = new Parser(input, length, handler);
        parser.start();
    }

}
