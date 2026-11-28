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

import java.util.TimeZone;
import java.util.zip.ZipEntry;

/**
 * Reads and writes the time of the zip entries independently of the time zone.
 *
 * <p>A zip entry stores a local date and time without time zone (the DOS time). ZipEntry.getTime()
 * and setTime() convert it to and from an instant with the default time zone of the moment, so the
 * default time zone is switched to UTC around each call, like the JDK 8 did around the whole packing
 * and unpacking. The other threads of the JVM see UTC during the call.
 */
final class ZipTime {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private ZipTime() {
    }

    /**
     * Returns the time of the entry in milliseconds since the epoch, its local time being taken as UTC.
     */
    static synchronized long get(ZipEntry entry) {
        TimeZone timezone = TimeZone.getDefault();
        TimeZone.setDefault(UTC);
        try {
            return entry.getTime();
        } finally {
            TimeZone.setDefault(timezone);
        }
    }

    /**
     * Sets the time of the entry from milliseconds since the epoch, taken as its local time in UTC.
     */
    static synchronized void set(ZipEntry entry, long time) {
        TimeZone timezone = TimeZone.getDefault();
        TimeZone.setDefault(UTC);
        try {
            entry.setTime(time);
        } finally {
            TimeZone.setDefault(timezone);
        }
    }
}
