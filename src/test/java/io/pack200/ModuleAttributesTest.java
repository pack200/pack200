/*
 * Copyright (c) 2014, 2018, Oracle and/or its affiliates. All rights reserved.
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

import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/*
 * @test
 * @bug 8048100
 * @summary test the new Module attributes
 * @modules jdk.compiler
 *          jdk.zipfs
 * @compile -XDignore.symbol.file Utils.java ModuleAttributes.java
 * @run main ModuleAttributes
 */
public class ModuleAttributesTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void testModule() throws Exception {
        Assume.assumeTrue(Double.parseDouble(System.getProperty("java.specification.version")) >= 9);

        File file = new File(tmp.getRoot(), "rt.jar");
        TestUtils.createRtJar(".*module-info\\.class", file);
        TestUtils.testWithRepack(file,
                "--effort=1",
                "--unknown-attribute=error");
    }
}
