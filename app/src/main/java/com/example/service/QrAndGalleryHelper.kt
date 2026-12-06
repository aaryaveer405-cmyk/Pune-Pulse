package com.example.service

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream

/**
 * Lightweight QR-like visual matrix & UPI QR encoder + zero-permission MediaStore gallery saver.
 * Generates a real scannable QR Code (Version 6, Error Correction L, Byte mode) in pure Kotlin.
 */
object QrAndGalleryHelper {

    fun buildUpiUri(amount: String?): String {
        val base = "upi://pay?pa=aaryaveer1@fam&pn=Aaryaveer"
        val amtPart = if (!amount.isNullOrBlank() && amount.toDoubleOrNull() != null && amount.toDouble() > 0) {
            "&am=$amount"
        } else ""
        return "$base$amtPart&cu=INR&tn=Support%20Pune%20Pulse"
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
        val matrix = encodeQrVersion6L(content)
        val dim = matrix.size
        val quiet = 4
        val total = dim + quiet * 2
        val scale = maxOf(1, sizePx / total)
        val imgSize = total * scale
        val pixels = IntArray(imgSize * imgSize) { Color.WHITE }

        for (y in 0 until dim) {
            for (x in 0 until dim) {
                if (matrix[y][x]) {
                    val startX = (x + quiet) * scale
                    val startY = (y + quiet) * scale
                    for (dy in 0 until scale) {
                        val rowOffset = (startY + dy) * imgSize
                        for (dx in 0 until scale) {
                            pixels[rowOffset + startX + dx] = Color.BLACK
                        }
                    }
                }
            }
        }
        return Bitmap.createBitmap(imgSize, imgSize, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, imgSize, 0, 0, imgSize, imgSize)
        }
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, filename: String): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PunePulse")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            resolver.openOutputStream(uri)?.use { out: OutputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Pure Kotlin ISO/IEC 18004 QR Code encoder for Version 6-L (41x41, up to 134 bytes).
     * UPI strings are ~65-80 bytes, fitting cleanly inside Version 6-L!
     */
    private fun encodeQrVersion6L(text: String): Array<BooleanArray> {
        val version = 6
        val size = 17 + 4 * version // 41
        val totalDataCodewords = 136 // Version 6-L: 2 blocks x 68 data + 18 EC each
        val bytes = text.toByteArray(Charsets.UTF_8).take(130)

        // Build bit stream: Byte mode (0100) + 8-bit length + data + terminator + pad
        val bits = mutableListOf<Int>()
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits += (value ushr i) and 1
        }
        appendBits(0b0100, 4) // Byte mode
        appendBits(bytes.size, 8)
        for (b in bytes) appendBits(b.toInt() and 0xFF, 8)
        val maxBits = totalDataCodewords * 8
        appendBits(0, minOf(4, maxBits - bits.size))
        while (bits.size % 8 != 0) bits += 0

        val dataCodewords = IntArray(totalDataCodewords)
        val byteCount = bits.size / 8
        for (i in 0 until byteCount) {
            var v = 0
            for (b in 0 until 8) v = (v shl 1) or bits[i * 8 + b]
            dataCodewords[i] = v
        }
        val padBytes = intArrayOf(0xEC, 0x11)
        for (i in byteCount until totalDataCodewords) {
            dataCodewords[i] = padBytes[(i - byteCount) % 2]
        }

        // Version 6-L has 2 blocks of 68 data codewords and 18 EC codewords each
        val block1 = dataCodewords.copyOfRange(0, 68)
        val block2 = dataCodewords.copyOfRange(68, 136)
        val ec1 = reedSolomonEc(block1, 18)
        val ec2 = reedSolomonEc(block2, 18)

        val finalBytes = mutableListOf<Int>()
        for (i in 0 until 68) {
            finalBytes += block1[i]
            finalBytes += block2[i]
        }
        for (i in 0 until 18) {
            finalBytes += ec1[i]
            finalBytes += ec2[i]
        }

        val stream = mutableListOf<Boolean>()
        for (cw in finalBytes) {
            for (i in 7 downTo 0) stream += ((cw ushr i) and 1) == 1
        }
        // Version 6 remainder bits = 7
        repeat(7) { stream += false }

        val modules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        fun setFn(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                modules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        // Finder patterns + separators
        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until size || c !in 0 until size) continue
                    val dark = dr in 0..6 && dc in 0..6 &&
                        (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                    setFn(r, c, dark)
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            val dark = i % 2 == 0
            setFn(6, i, dark)
            setFn(i, 6, dark)
        }

        // Alignment pattern for Version 6 at (34, 34)
        for (dr in -2..2) {
            for (dc in -2..2) {
                val dark = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                setFn(34 + dr, 34 + dc, dark)
            }
        }

        // Dark module
        setFn(size - 8, 8, true)

        // Reserve format info
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8][i] = true
                isFunction[i][8] = true
            }
        }
        for (i in 0..7) {
            isFunction[8][size - 1 - i] = true
            isFunction[size - 1 - i][8] = true
        }

        // Place data bits zig-zag
        var bitIdx = 0
        var col = size - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until size) {
                val r = if (upward) size - 1 - step else step
                for (dc in 0..1) {
                    val c = col - dc
                    if (!isFunction[r][c]) {
                        val bit = if (bitIdx < stream.size) stream[bitIdx++] else false
                        modules[r][c] = bit
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // Apply mask 0 ((r + c) % 2 == 0) and write format info for ECC-L (01) + Mask 0 (000) -> 0x77C4
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!isFunction[r][c] && (r + c) % 2 == 0) {
                    modules[r][c] = !modules[r][c]
                }
            }
        }

        val formatBits = 0x77C4 // Precomputed BCH(15,5) masked with 0x5412 for L(01) + Mask 0(000)
        for (i in 0..5) setFn(8, i, ((formatBits ushr (14 - i)) and 1) == 1)
        setFn(8, 7, ((formatBits ushr 8) and 1) == 1)
        setFn(8, 8, ((formatBits ushr 7) and 1) == 1)
        setFn(7, 8, ((formatBits ushr 6) and 1) == 1)
        for (i in 9..14) setFn(14 - i, 8, ((formatBits ushr (14 - i)) and 1) == 1)

        for (i in 0..7) setFn(size - 1 - i, 8, ((formatBits ushr (14 - i)) and 1) == 1)
        for (i in 8..14) setFn(8, size - 15 + i, ((formatBits ushr (14 - i)) and 1) == 1)

        return modules
    }

    private fun reedSolomonEc(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGeneratorPoly(ecLen)
        val res = IntArray(ecLen)
        for (b in data) {
            val factor = b xor res[0]
            System.arraycopy(res, 1, res, 0, ecLen - 1)
            res[ecLen - 1] = 0
            for (i in 0 until ecLen) {
                res[i] = res[i] xor gfMul(gen[i], factor)
            }
        }
        return res
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        var root = 1
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
            root = gfMul(root, 2)
        }
        return poly.copyOfRange(1, poly.size)
    }

    private fun gfMul(a: Int, b: Int): Int {
        var x = a
        var y = b
        var r = 0
        while (y > 0) {
            if ((y and 1) != 0) r = r xor x
            x = x shl 1
            if ((x and 0x100) != 0) x = x xor 0x11D
            y = y ushr 1
        }
        return r
    }
}
