/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html;

import com.opensymphony.module.sitemesh.SitemeshBuffer;
import com.opensymphony.module.sitemesh.SitemeshBufferFragment;
import com.opensymphony.module.sitemesh.html.tokenizer.TagTokenizer;
import com.opensymphony.module.sitemesh.html.tokenizer.TokenHandler;

import java.io.IOException;
import java.util.Locale;

/**
 * The Class HTMLProcessor.
 */
public class HTMLProcessor {

    /** The sitemesh buffer. */
    private final SitemeshBuffer sitemeshBuffer;

    /** The body. */
    private final SitemeshBufferFragment.Builder body;

    /** The default state. */
    private final State defaultState = new State();

    /** The current state. */
    private State currentState = defaultState;

    /**
     * Instantiates a new HTML processor.
     *
     * @param sitemeshBuffer
     *            the sitemesh buffer
     * @param body
     *            the body
     */
    public HTMLProcessor(SitemeshBuffer sitemeshBuffer, SitemeshBufferFragment.Builder body) {
        this.sitemeshBuffer = sitemeshBuffer;
        this.body = body;
    }

    /**
     * Default state.
     *
     * @return the state
     */
    public State defaultState() {
        return defaultState;
    }

    /**
     * Equivalent of htmlProcessor.defaultState().addRule()
     *
     * @param rule
     *            the rule
     */
    public void addRule(TagRule rule) {
        defaultState.addRule(rule);
    }

    /**
     * Process.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    public void process() throws IOException {
        TagTokenizer tokenizer = new TagTokenizer(sitemeshBuffer.getCharArray(), sitemeshBuffer.getBufferLength());
        final HTMLProcessorContext context = new HTMLProcessorContext() {

            @Override
            public SitemeshBuffer getSitemeshBuffer() {
                return sitemeshBuffer;
            }

            @Override
            public State currentState() {
                return currentState;
            }

            @Override
            public void changeState(State newState) {
                currentState = newState;
            }

            /** The buffers. */
            private SitemeshBufferFragment.Builder[] buffers = new SitemeshBufferFragment.Builder[10];
            /** The size. */
            private int size;

            @Override
            public void pushBuffer(SitemeshBufferFragment.Builder buffer) {
                if (size == buffers.length) {
                    SitemeshBufferFragment.Builder[] newBuffers = new SitemeshBufferFragment.Builder[buffers.length
                            * 2];
                    System.arraycopy(buffers, 0, newBuffers, 0, buffers.length);
                    buffers = newBuffers;
                }
                buffers[size++] = buffer;
            }

            @Override
            public SitemeshBufferFragment.Builder currentBuffer() {
                return buffers[size - 1];
            }

            @Override
            public SitemeshBufferFragment.Builder popBuffer() {
                SitemeshBufferFragment.Builder last = buffers[size - 1];
                buffers[--size] = null;
                return last;
            }
        };
        context.pushBuffer(body);
        tokenizer.start(new TokenHandler() {

            @Override
            public boolean shouldProcessTag(String name) {
                return currentState.shouldProcessTag(name.toLowerCase(Locale.ROOT));
            }

            @Override
            public void tag(Tag tag) {
                TagRule tagRule = currentState.getRule(tag.getName().toLowerCase(Locale.ROOT));
                tagRule.setContext(context);
                tagRule.process(tag);
            }

            @Override
            public void text(Text text) {
                currentState.handleText(text, context);
            }

            @Override
            public void warning(String message, int line, int column) {
                // TODO Enable logging here
                // logger.info("{},{}: ", line, column, message);
            }
        });
        defaultState.endOfState();
    }

    /**
     * Adds the text filter.
     *
     * @param textFilter
     *            the text filter
     */
    public void addTextFilter(TextFilter textFilter) {
        currentState.addTextFilter(textFilter);
    }

}
