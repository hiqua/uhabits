/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.isoron.platform.gui

import kotlin.math.abs

interface Image {
    val width: Int
    val height: Int

    fun getPixel(x: Int, y: Int): Color
    fun setPixel(x: Int, y: Int, color: Color)

    suspend fun export(path: String)

    fun getLuminosities(): DoubleArray {
        val w = width
        val h = height
        val result = DoubleArray(w * h)
        var idx = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                result[idx++] = getPixel(x, y).luminosity
            }
        }
        return result
    }

    fun setGrayscalePixels(luminosities: DoubleArray) {
        val w = width
        val h = height
        var idx = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                val l = luminosities[idx++]
                setPixel(x, y, Color(l, l, l, 1.0))
            }
        }
    }

    fun diff(other: Image) {
        if (width != other.width) error("Width must match: $width !== ${other.width}")
        if (height != other.height) error("Height must match: $height !== ${other.height}")

        val w = width
        val h = height
        val lum1 = getLuminosities()
        val lum2 = other.getLuminosities()
        val out = DoubleArray(w * h)

        for (y in 0 until h) {
            val rowOffset = y * w
            val yMin = if (y >= 2) y - 2 else 0
            val yMax = if (y + 2 < h) y + 2 else h - 1
            for (x in 0 until w) {
                val idx = rowOffset + x
                val l1 = lum1[idx]
                var l = abs(l1 - lum2[idx])
                if (l > 0.0) {
                    val xMin = if (x >= 2) x - 2 else 0
                    val xMax = if (x + 2 < w) x + 2 else w - 1
                    outer@ for (ny in yMin..yMax) {
                        val nRow = ny * w
                        for (nx in xMin..xMax) {
                            val d = abs(l1 - lum2[nRow + nx])
                            if (d < l) {
                                l = d
                                if (l == 0.0) break@outer
                            }
                        }
                    }
                }
                out[idx] = l
            }
        }
        setGrayscalePixels(out)
    }

    val averageLuminosity: Double
        get() {
            val luminosities = getLuminosities()
            var luminosity = 0.0
            for (l in luminosities) {
                luminosity += l
            }
            return luminosity / luminosities.size
        }
}
