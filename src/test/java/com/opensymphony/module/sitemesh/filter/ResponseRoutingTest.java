/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/**
 * The Class ResponseRoutingTest.
 */
class ResponseRoutingTest {
    /**
     * Instantiates a new response routing test.
     */
    ResponseRoutingTest() {
    }

    /**
     * Redirects text and propagates destination errors.
     */
    @Test
    void redirectsTextAndPropagatesDestinationErrors() {
        StringWriter first = new StringWriter();
        StringWriter second = new StringWriter();
        PrintWriter destination = new PrintWriter(second);
        try (RoutablePrintWriter writer = new RoutablePrintWriter(() -> new PrintWriter(first))) {
            writer.write('a');
            writer.write("b");
            writer.write("xcx", 1, 1);
            writer.write(new char[] { 'd' });
            writer.write("xex".toCharArray(), 1, 1);
            writer.flush();
            writer.updateDestination(() -> destination);
            writer.print(true);
            writer.print(':');
            writer.print(1);
            writer.print(2L);
            writer.print(3.5f);
            writer.print(4.5);
            writer.print(new char[] { '!' });
            writer.print("end");
            writer.print((Object) null);
            writer.println();
            writer.println(false);
            writer.println(':');
            writer.println(1);
            writer.println(2L);
            writer.println(3.5f);
            writer.println(4.5);
            writer.println(new char[] { '!' });
            writer.println("end");
            writer.println((Object) null);
            assertFalse(writer.checkError());
            assertThrows(IllegalStateException.class, writer::getSitemeshBuffer);
            assertEquals("abcde", first.toString());
            assertEquals(String.join(System.lineSeparator(), "true:123.54.5!endnull", "false", ":", "1", "2", "3.5",
                    "4.5", "!", "end", "null", ""), second.toString());
            destination.close();
            writer.print("closed");
            assertTrue(writer.checkError());
        }
    }

    /**
     * Redirects binary and formatted servlet output.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void redirectsBinaryAndFormattedServletOutput() throws IOException {
        RecordingStream first = new RecordingStream();
        RecordingStream second = new RecordingStream();
        try (RoutableServletOutputStream stream = new RoutableServletOutputStream(() -> first)) {
            stream.write('a');
            stream.write(new byte[] { 'b' });
            stream.write(new byte[] { 0, 'c', 0 }, 1, 1);
            stream.flush();
            assertTrue(first.flushed);
            stream.updateDestination(() -> second);
            stream.print(true);
            stream.print(':');
            stream.print(1);
            stream.print(2L);
            stream.print(3.5f);
            stream.print(4.5);
            stream.print("end");
            stream.println();
            stream.println(false);
            stream.println(':');
            stream.println(1);
            stream.println(2L);
            stream.println(3.5f);
            stream.println(4.5);
            stream.println("end");
        }
        assertFalse(first.closed);
        assertTrue(second.closed);
        assertEquals("abc", first.bytes.toString(StandardCharsets.US_ASCII));
        assertEquals("true:123.54.5end\r\nfalse\r\n:\r\n1\r\n2\r\n3.5\r\n4.5\r\nend\r\n",
                second.bytes.toString(StandardCharsets.US_ASCII));
    }

    /**
     * The Class RecordingStream.
     */
    private static class RecordingStream extends ServletOutputStream {
        /** The bytes. */
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        /** The flushed. */
        private boolean flushed;
        /** The closed. */
        private boolean closed;

        /**
         * Instantiates a new recording stream.
         */
        private RecordingStream() {
        }

        @Override
        public void write(int value) {
            bytes.write(value);
        }

        @Override
        public void flush() {
            flushed = true;
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setWriteListener(WriteListener listener) {
            throw new UnsupportedOperationException();
        }
    }
}
