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

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class JavaImage(val bufferedImage: BufferedImage) : Image {
    override fun setPixel(x: Int, y: Int, color: Color) {
        bufferedImage.setRGB(
            x,
            y,
            java.awt.Color(
                color.red.toFloat(),
                color.green.toFloat(),
                color.blue.toFloat()
            ).rgb
        )
    }

    override suspend fun export(path: String) {
        val file = File(path)
        file.parentFile.mkdirs()
        ImageIO.write(bufferedImage, "png", file)
    }

    override val width: Int
        get() = bufferedImage.width

    override val height: Int
        get() = bufferedImage.height

    override fun getPixel(x: Int, y: Int): Color {
        return Color(bufferedImage.getRGB(x, y))
    }

    override fun getLuminosities(): DoubleArray {
        val w = bufferedImage.width
        val h = bufferedImage.height
        val pixels = IntArray(w * h)
        bufferedImage.getRGB(0, 0, w, h, pixels, 0, w)
        val result = DoubleArray(pixels.size)
        for (i in pixels.indices) {
            val rgb = pixels[i]
            val r = ((rgb shr 16) and 0xFF) / 255.0
            val g = ((rgb shr 8) and 0xFF) / 255.0
            val b = (rgb and 0xFF) / 255.0
            result[i] = 0.21 * r + 0.72 * g + 0.07 * b
        }
        return result
    }

    override fun setGrayscalePixels(luminosities: DoubleArray) {
        val w = bufferedImage.width
        val h = bufferedImage.height
        val pixels = IntArray(luminosities.size)
        for (i in luminosities.indices) {
            val v = (luminosities[i].toFloat() * 255.0f + 0.5f).toInt() and 0xFF
            pixels[i] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        bufferedImage.setRGB(0, 0, w, h, pixels, 0, w)
    }
}
