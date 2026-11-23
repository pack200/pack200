/*
 * Copyright (c) 2015, 2016, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package io.pack200;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/*
 * @test
 * @bug 8066272
 * @summary tests a simple multi-versioned jar file
 * @compile -XDignore.symbol.file Utils.java MultiRelease.java
 * @run main MultiRelease
 * @author ksrini
 */

public class MultiReleaseTest {
    // specify alternate name via arguments to verify
    // if permanent fix works

    private static final String PropKey = "pack200.MultiRelease.META-INF";
    private static final String MetaInfName = System.getProperty(PropKey, "META-INF");

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void testCase1() throws Exception {
        new TestCase1(tmp.getRoot()).run();
    }

    @Test
    public void testCase2() throws Exception {
        new TestCase2(tmp.getRoot()).run();
    }

    /*
     * An abstract class to eliminate test boiler plating.
     */
    static abstract class TestCase {
        final File root;
        final File tcwd;
        final File metaInfDir;
        final File versionsDir;
        final File manifestFile;

        TestCase(File root, String directory) throws IOException {
            System.out.println("initializing directories");
            this.root = root;
            tcwd = mkdir(new File(root, directory));
            metaInfDir = mkdir(new File(tcwd, MetaInfName));
            versionsDir = mkdir(new File(metaInfDir, "versions"));
            manifestFile = new File(tcwd, "manifest.tmp");
            List<String> scratch = new ArrayList<>();
            scratch.add("Multi-Release: true");
            TestUtils.createFile(manifestFile, scratch);
        }

        File mkdir(File f) throws IOException {
            if (f.exists() && f.isDirectory() && f.canRead() && f.canWrite()) {
                return f;
            }
            if (!f.mkdirs()) {
               throw new IOException("mkdirs failed: " + f.getAbsolutePath());
            }
            return f;
        }

        abstract void emitClassFiles() throws Exception;

        void run() throws Exception {
            emitClassFiles();
            // jar the file up
            File testFile = new File(root, tcwd.getName() + TestUtils.JAR_FILE_EXT);
            TestUtils.jar("cvfm",
                    testFile.getAbsolutePath(),
                    manifestFile.getAbsolutePath(),
                    "-C",
                    tcwd.getAbsolutePath(),
                    ".");
            File outFile = new File(root, tcwd.getName() + "-repacked" + TestUtils.JAR_FILE_EXT);
            List<String> cmdsList = new ArrayList<>();

            cmdsList.add(TestUtils.getJavaCmd());
            cmdsList.add("-ea");
            cmdsList.add("-esa");
            cmdsList.add("-cp");
            cmdsList.add("target/classes");
            cmdsList.add("io.pack200.Driver");
            cmdsList.add("--repack");
            cmdsList.add(outFile.getAbsolutePath());
            cmdsList.add(testFile.getAbsolutePath());
            List<String> output = TestUtils.runExec(cmdsList);
            TestUtils.doCompareVerify(testFile.getAbsoluteFile(), outFile.getAbsoluteFile());
        }
    }

    static class TestCase1 extends TestCase {
        TestCase1(File root) throws IOException {
            super(root, "case1");
        }

        @Override
        void emitClassFiles() throws Exception {
            emitClassFile("");
            emitClassFile("7");
            emitClassFile("8");
            emitClassFile("9");
        }

        /*
         * Adds different variants of types
         */
        void emitClassFile(String version) throws IOException {
            final File outDir = mkdir(version.isEmpty()
                    ? tcwd
                    : new File(versionsDir, version));

            final File srcDir = mkdir(version.isEmpty()
                            ? new File(tcwd, "src")
                            : new File(new File(versionsDir, version), "src"));

            final String fname = "Foo";
            final File srcFile = new File(srcDir, fname + TestUtils.JAVA_FILE_EXT);
            List<String> scratch = new ArrayList<>();

            scratch.add("package pkg;");
            switch (version) {
                case "7":
                    scratch.add("public class Foo {");
                    scratch.add("public static final class Bar {}");
                    break;
                case "8":
                    scratch.add("public abstract class Foo {");
                    scratch.add("public final class Bar {}");
                    break;
                case "9":
                    scratch.add("public interface Foo {");
                    scratch.add("public final class Bar {}");
                    break;
                default:
                    scratch.add("public class Foo {");
                    scratch.add("public final class Bar {}");
                    break;
            }
            scratch.add("}");

            TestUtils.createFile(srcFile, scratch);
            TestUtils.compiler("-d",
                    outDir.getAbsolutePath(),
                    srcFile.getAbsolutePath());
        }
    }

    static class TestCase2 extends TestCase {
        TestCase2(File root) throws IOException {
            super(root, "case2");
        }

        @Override
        void emitClassFiles() throws Exception {
            emitClassFile("");
            emitClassFile("8");
        }

        /*
         * Adds different variants of types and tries to invoke an
         * interface or concrete method defined by them.
         */
        void emitClassFile(String version) throws IOException {

            final File outDir = mkdir(version.isEmpty()
                    ? tcwd
                    : new File(versionsDir, version));

            final File srcDir = mkdir(version.isEmpty()
                    ? new File(tcwd, "src")
                    : new File(new File(versionsDir, version), "src"));

            List<String> scratch = new ArrayList<>();
            final String fname1 = "Ab";
            final File srcFile1 = new File(srcDir, fname1 + TestUtils.JAVA_FILE_EXT);

            final String fname2 = "AbNormal";
            final File srcFile2 = new File(srcDir, fname2 + TestUtils.JAVA_FILE_EXT);
            switch (version) {
                case "8":
                    scratch.clear();
                    scratch.add("import java.io.IOException;");
                    scratch.add("public interface " + fname1 + "{");
                    scratch.add("    public abstract void close() throws IOException ;");
                    scratch.add("}");
                    TestUtils.createFile(srcFile1, scratch);
                    break;
                default:
                    scratch.clear();
                    scratch.add("import java.io.IOException;");
                    scratch.add("public abstract class " + fname1 + "{");
                    scratch.add("    public abstract void close() throws IOException ;");
                    scratch.add("}");
                    TestUtils.createFile(srcFile1, scratch);
            }

            scratch.clear();
            scratch.add("import java.io.IOException;");
            scratch.add("public class " + fname2 + "{");
            scratch.add("    public void doSomething(Ab ab) throws IOException {");
            scratch.add("       ab.close();");
            scratch.add("    }");
            scratch.add("}");

            TestUtils.createFile(srcFile2, scratch);
            TestUtils.compiler("-d",
                    outDir.getAbsolutePath(),
                    srcFile1.getAbsolutePath(),
                    srcFile2.getAbsolutePath());
        }
    }
}
