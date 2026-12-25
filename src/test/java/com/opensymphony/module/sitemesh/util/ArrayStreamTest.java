/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The Class ArrayStreamTest.
 */
class ArrayStreamTest {
    /**
     * Instantiates a new array stream test.
     */
    ArrayStreamTest() {
    }

    /**
     * Reads within slice and resets to mark.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void readsWithinSliceAndResetsToMark() throws IOException {
        try (CharArrayReader reader = new CharArrayReader("abcd".toCharArray(), 1, 10)) {
            assertTrue(reader.ready());
            assertTrue(reader.markSupported());
            assertEquals(0, reader.skip(-1));
            assertEquals('b', reader.read());
            reader.mark(2);
            assertEquals(1, reader.skip(1));
            assertEquals('d', reader.read());
            assertFalse(reader.ready());
            assertEquals(-1, reader.read());
            reader.reset();
            char[] target = ".....".toCharArray();
            assertEquals(2, reader.read(target, 1, 4));
            assertEquals(".cd..", new String(target));
            assertEquals(0, reader.read(target, 0, 0));
            assertEquals(-1, reader.read(target, 0, 1));
            reader.reset();
            assertEquals(2, reader.skip(Long.MAX_VALUE));
        }
    }

    /**
     * Rejects invalid slices.
     *
     * @param offset
     *            the offset
     * @param length
     *            the length
     */
    @ParameterizedTest
    @CsvSource({ "-1,1", "4,0", "1,-1", "1,2147483647" })
    void rejectsInvalidSlices(int offset, int length) {
        assertThrows(IllegalArgumentException.class, () -> new CharArrayReader(new char[3], offset, length));
    }

    /**
     * Rejects invalid transfers.
     *
     * @param offset
     *            the offset
     * @param length
     *            the length
     */
    @ParameterizedTest
    @CsvSource({ "-1,1", "4,0", "1,-1", "2,2", "1,2147483647" })
    void rejectsInvalidTransfers(int offset, int length) {
        char[] data = new char[3];
        try (CharArrayReader reader = new CharArrayReader(data);
                CharArrayWriter writer = new CharArrayWriter()) {
            assertThrows(IndexOutOfBoundsException.class, () -> reader.read(data, offset, length));
            assertThrows(IndexOutOfBoundsException.class, () -> writer.write(data, offset, length));
            assertEquals(0, writer.size());
        }
    }

    /**
     * Grows and reuses character buffer.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void growsAndReusesCharacterBuffer() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> new CharArrayWriter(-1));
        try (CharArrayWriter writer = new CharArrayWriter(0)) {
            writer.write('a');
            writer.write("xbc".toCharArray(), 1, 2);
            writer.write("xyz", 1, 2);
            writer.write(new char[0], 0, 0);
            writer.flush();
            StringWriter copy = new StringWriter();
            writer.writeTo(copy);
            assertEquals("abcyz", copy.toString());
            char[] snapshot = writer.toCharArray();
            writer.reset();
            writer.write('X');
            assertEquals("X", writer.toString());
            assertArrayEquals("abcyz".toCharArray(), snapshot);
        }
    }

    /**
     * Copies bytes across block boundaries.
     *
     * @param blockSize
     *            the block size
     *
     * @throws IOException
     *             the io exception
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 3, 6, 16 })
    @SuppressWarnings("DefaultCharset") // FastByteArrayOutputStream.toString() explicitly uses UTF-8.
    void copiesBytesAcrossBlockBoundaries(int blockSize) throws IOException {
        try (FastByteArrayOutputStream stream = new FastByteArrayOutputStream(blockSize)) {
            byte[] data = "_caf\u00e9".getBytes(StandardCharsets.UTF_8);
            stream.write(data, 1, data.length - 1);
            stream.write('!');
            stream.flush();
            ByteArrayOutputStream copy = new ByteArrayOutputStream();
            stream.writeTo(copy);
            assertEquals(6, stream.size());
            assertEquals("caf\u00e9!", stream.toString());
            assertEquals(stream.toString(), stream.toString("UTF-8"));
            assertArrayEquals("caf\u00e9!".getBytes(StandardCharsets.UTF_8), copy.toByteArray());
            stream.reset();
            assertEquals(0, stream.size());
            stream.write('X');
            assertEquals("X", stream.toString());
        }
    }

    /**
     * Rejects invalid byte ranges before writing.
     */
    @Test
    void rejectsInvalidByteRangesBeforeWriting() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] bytes = new byte[2];
        assertThrows(NullPointerException.class, () -> stream.write(null, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(bytes, -1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(bytes, 1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(bytes, 1, -1));
        assertEquals(0, stream.size());
    }
}
