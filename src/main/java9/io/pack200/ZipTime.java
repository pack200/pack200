/*
 * Copyright (c) 2026, Emmanuel Bourg
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * Linking this library statically or dynamically with other modules is
 * making a combined work based on this library.  Thus, the terms and
 * conditions of the GNU General Public License cover the whole
 * combination.
 *
 * As a special exception, the copyright holders of this library give you
 * permission to link this library with independent modules to produce an
 * executable, regardless of the license terms of these independent
 * modules, and to copy and distribute the resulting executable under
 * terms of your choice, provided that you also meet, for each linked
 * independent module, the terms and conditions of the license of that
 * module.  An independent module is a module which is not derived from
 * or based on this library.  If you modify this library, you may extend
 * this exception to your version of the library, but you are not
 * obligated to do so.  If you do not wish to do so, delete this
 * exception statement from your version.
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
 */

package io.pack200;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.zip.ZipEntry;

/**
 * Reads and writes the time of the zip entries independently of the time zone, with the
 * ZipEntry.getTimeLocal() and setTimeLocal() methods of Java 9 which access the DOS time directly.
 */
final class ZipTime {

    private ZipTime() {
    }

    /**
     * Returns the time of the entry in milliseconds since the epoch, its local time being taken as UTC.
     */
    static long get(ZipEntry entry) {
        return entry.getTimeLocal().toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    /**
     * Sets the time of the entry from milliseconds since the epoch, taken as its local time in UTC.
     */
    static void set(ZipEntry entry, long time) {
        entry.setTimeLocal(LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneOffset.UTC));
    }
}
