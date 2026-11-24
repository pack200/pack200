/*
 * Copyright (c) 2010, 2018, Oracle and/or its affiliates. All rights reserved.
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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;
import java.util.jar.JarOutputStream;
import io.pack200.Pack200.Packer;
import io.pack200.Pack200.Unpacker;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertThrows;

/*
 * @test
 * @bug 6985763
 * @summary verify that proper exceptions are thrown
 * @compile -XDignore.symbol.file Utils.java TestExceptions.java
 * @run main TestExceptions
 * @author ksrini
 */

public class TestExceptions {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    File testJar;
    File testPackFile;

    @Before
    public void init() {
        testJar = new File(tmp.getRoot(), "test.jar");
        testPackFile = new File(tmp.getRoot(), "test.pack");
        TestUtils.jar("cvf", testJar.getAbsolutePath(), TestUtils.TEST_CLS_DIR.getAbsolutePath());
        try (JarFile jf = new JarFile(testJar)) {
            TestUtils.pack(jf, testPackFile);
        } catch (IOException ioe) {
            throw new Error("Initialization error", ioe);
        }
    }

    @Test
    public void packClosedJarFile() throws IOException {
        Packer packer = Pack200.newPacker();
        JarFile jarFile = new JarFile(testJar);
        jarFile.close();
        assertThrows(IOException.class, () -> packer.pack(jarFile, new ByteArrayOutputStream()));
    }

    @Test
    public void packJarFileWithNullArguments() throws IOException {
        Packer packer = Pack200.newPacker();
        assertThrows(NullPointerException.class, () -> packer.pack((JarFile) null, null));
        assertThrows(NullPointerException.class, () -> packer.pack((JarFile) null, new ByteArrayOutputStream()));
        try (JarFile jarFile = new JarFile(testJar)) {
            assertThrows(NullPointerException.class, () -> packer.pack(jarFile, null));
        }
    }

    @Test
    public void packJarInputStreamWithNullArguments() throws IOException {
        Packer packer = Pack200.newPacker();
        assertThrows(NullPointerException.class, () -> packer.pack((JarInputStream) null, null));
        assertThrows(NullPointerException.class, () -> packer.pack((JarInputStream) null, new ByteArrayOutputStream()));
        try (JarInputStream in = new JarInputStream(new FileInputStream(testJar))) {
            assertThrows(NullPointerException.class, () -> packer.pack(in, null));
        }
    }

    @Test
    public void unpackInputStreamWithNullArguments() throws IOException {
        Unpacker unpacker = Pack200.newUnpacker();
        assertThrows(NullPointerException.class, () -> unpacker.unpack((InputStream) null, null));
        assertThrows(NullPointerException.class, () -> unpacker.unpack((InputStream) null, new JarOutputStream(new ByteArrayOutputStream())));
        try (InputStream in = new FileInputStream(testPackFile)) {
            assertThrows(NullPointerException.class, () -> unpacker.unpack(in, null));
        }
    }

    @Test
    public void unpackFileWithNullArguments() {
        Unpacker unpacker = Pack200.newUnpacker();
        assertThrows(NullPointerException.class, () -> unpacker.unpack((File) null, null));
        assertThrows(NullPointerException.class, () -> unpacker.unpack((File) null, new JarOutputStream(new ByteArrayOutputStream())));
        assertThrows(NullPointerException.class, () -> unpacker.unpack(testPackFile, null));
    }
}
