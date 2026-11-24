/*
 * Copyright (c) 2013, Oracle and/or its affiliates. All rights reserved.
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
import java.util.Arrays;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Checks that the invokespecial and invokestatic instructions on interface method references,
 * generated for the default and static interface methods of Java 8, survive a pack/unpack round trip.
 *
 * @test
 * @bug 8003549 8007297
 * @summary tests class files instruction formats introduced in JSR-335
 * @compile -XDignore.symbol.file Utils.java InstructionTests.java
 * @run main InstructionTests
 * @author ksrini
 */
public class InstructionTests {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    interface I {
        default void forEach() {}
        static void next() {}
    }

    static class A implements I {
        public void forEach(Object o) {
            I.super.forEach();
            I.next();
        }
    }

    @Test
    public void testInvokeOpCodes() throws Exception {
        File propsFile = new File(tmp.getRoot(), "pack.props");
        TestUtils.createFile(propsFile, Arrays.asList("io.pack200.class.format.error=error", "pack.unknown.attribute=error"));

        // jar the classes up
        File testjarFile = new File(tmp.getRoot(), "test" + TestUtils.JAR_FILE_EXT);
        String prefix = "io/pack200/" + InstructionTests.class.getSimpleName() + "$";
        String classes = TestUtils.TEST_CLS_DIR.getAbsolutePath();
        TestUtils.jar("cvf", testjarFile.getAbsolutePath(), "-C", classes, prefix + "I.class", "-C", classes, prefix + "A.class");

        TestUtils.testWithRepack(testjarFile, "--config-file=" + propsFile.getAbsolutePath());
    }
}
