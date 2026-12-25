/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.unittests;

import com.opensymphony.module.sitemesh.PageParser;
import com.opensymphony.module.sitemesh.parser.HTMLPageParser;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The Class ParserGrinder.
 */
public class ParserGrinder {
    /**
     * Instantiates a new parser grinder.
     */
    public ParserGrinder() {
    }

    /**
     * Main.
     *
     * @param args
     *            the args
     *
     * @throws IOException
     *             the io exception
     * @throws InterruptedException
     *             the interrupted exception
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length == 0) {
            System.err.println("Usage: java " + ParserGrinder.class.getName() + " <html file>");
            System.exit(1);
        }
        File file = Path.of(args[0]).toFile();
        if (!file.exists() || file.isDirectory()) {
            System.err.println("File " + args[0] + " does not exist or is a directory");
            System.exit(1);
        }
        InputStream fis = Files.newInputStream(file.toPath());
        byte[] contents = new byte[(int) file.length()];
        fis.read(contents);
        String page = new String(contents, StandardCharsets.UTF_8);
        final char[] chars = page.toCharArray();
        // warm up parser

        for (int i = 0; i < 10; i++) {
            PageParser parser = new HTMLPageParser();
            // FastPageParser parser = new FastPageParser();
            parser.parse(chars);
        }

        // now go crazy
        final int threadCount = 5;
        Thread[] threads = new Thread[threadCount];
        final List[] lists = new ArrayList[threadCount];
        final int passes = 50;
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            lists[index] = new ArrayList(passes);
            threads[index] = new Thread(new Runnable() {
                /**
                 * Run.
                 */
                @Override
                public void run() {
                    for (int j = 0; j < passes; j++) {
                        PageParser parser = new HTMLPageParser();
                        // PageParser parser = new FastPageParser();
                        try {
                            lists[index].add(parser.parse(chars));
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    }
                }
            });
        }
        // we do this here instead of above just to not count the thread creation overhead
        long now = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().freeMemory();
        System.out.println("startMemory=" + startMemory);
        for (int i = 0; i < threads.length; i++) {
            threads[i].start();
        }

        for (int i = 0; i < threads.length; i++) {
            threads[i].join();
        }
        long timeTaken = System.currentTimeMillis() - now;
        // System.gc();
        long endMemory = Runtime.getRuntime().freeMemory();
        System.out.println("time taken " + timeTaken + " for " + (threads.length * passes) + " parses. Memory used="
                + (endMemory - startMemory));
    }
}
