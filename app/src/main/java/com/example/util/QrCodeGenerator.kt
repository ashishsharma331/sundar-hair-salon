package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import java.io.ByteArrayOutputStream

/**
 * Pure Kotlin ISO/IEC 18004 QR Code encoder (Versions 1..12, Byte mode, ECC Level M)
 * with Reed-Solomon GF(256) error correction, 8-mask penalty scoring, and Bitmap rendering.
 */
object QrCodeGenerator {

    private data class EcBlockSpec(val count: Int, val dataCodewords: Int)

    private data class VersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val blocks: List<EcBlockSpec>,
        val alignmentCenters: IntArray,
        val remainderBits: Int,
    ) {
        val size: Int get() = 17 + 4 * version
        val totalDataCodewords: Int get() = blocks.sumOf { it.count * it.dataCodewords }
    }

    // ECC Level M specifications for Versions 1..12
    private val VERSION_SPECS = listOf(
        VersionSpec(1, 26, 10, listOf(EcBlockSpec(1, 16)), intArrayOf(), 0),
        VersionSpec(2, 44, 16, listOf(EcBlockSpec(1, 28)), intArrayOf(6, 18), 7),
        VersionSpec(3, 70, 26, listOf(EcBlockSpec(1, 44)), intArrayOf(6, 22), 7),
        VersionSpec(4, 100, 18, listOf(EcBlockSpec(2, 32)), intArrayOf(6, 26), 7),
        VersionSpec(5, 134, 24, listOf(EcBlockSpec(2, 43)), intArrayOf(6, 30), 7),
        VersionSpec(6, 172, 16, listOf(EcBlockSpec(4, 27)), intArrayOf(6, 34), 7),
        VersionSpec(7, 196, 18, listOf(EcBlockSpec(4, 31)), intArrayOf(6, 22, 38), 0),
        VersionSpec(8, 242, 22, listOf(EcBlockSpec(2, 38), EcBlockSpec(2, 39)), intArrayOf(6, 24, 42), 0),
        VersionSpec(9, 292, 22, listOf(EcBlockSpec(3, 36), EcBlockSpec(2, 37)), intArrayOf(6, 26, 46), 0),
        VersionSpec(10, 346, 26, listOf(EcBlockSpec(4, 43), EcBlockSpec(1, 44)), intArrayOf(6, 28, 50), 0),
        VersionSpec(11, 404, 30, listOf(EcBlockSpec(1, 50), EcBlockSpec(4, 51)), intArrayOf(6, 30, 54), 0),
        VersionSpec(12, 466, 22, listOf(EcBlockSpec(6, 36), EcBlockSpec(2, 37)), intArrayOf(6, 32, 58), 0),
    )

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x and 0x100 != 0) {
                x = x xor 0x11D
            }
        }
        for (i in 255 until 512) {
            GF_EXP[i] = GF_EXP[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = GF_EXP[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeRemainder(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val result = IntArray(ecCount)
        for (b in data) {
            val factor = b xor result[0]
            System.arraycopy(result, 1, result, 0, ecCount - 1)
            result[ecCount - 1] = 0
            for (i in 0 until ecCount) {
                result[i] = result[i] xor gfMul(gen[i + 1], factor)
            }
        }
        return result
    }

    /**
     * Generates a boolean matrix ([size] x [size]) representing the encoded QR code modules
     * (true = dark module, false = light module). Does not include quiet zone.
     */
    fun encodeMatrix(content: String): Array<BooleanArray> {
        val payload = content.ifBlank { "https://sundarsalon.app" }.toByteArray(Charsets.UTF_8)
        val spec = VERSION_SPECS.firstOrNull { spec ->
            val countBits = if (spec.version >= 10) 16 else 8
            val headerBits = 4 + countBits
            val totalBits = headerBits + payload.size * 8
            (totalBits + 7) / 8 <= spec.totalDataCodewords
        } ?: throw IllegalArgumentException("Content too long for QR Version 1..12 (${payload.size} bytes)")

        val dataCodewords = buildDataCodewords(payload, spec)
        val finalBitStream = interleaveBlocks(dataCodewords, spec)

        val size = spec.size
        val isFunction = Array(size) { BooleanArray(size) }
        val baseModules = Array(size) { BooleanArray(size) }

        drawFunctionPatterns(spec, baseModules, isFunction)
        drawCodewords(baseModules, isFunction, finalBitStream)

        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestMatrix = baseModules

        for (mask in 0 until 8) {
            val candidate = Array(size) { r -> baseModules[r].copyOf() }
            applyMask(candidate, isFunction, mask)
            drawFormatInfo(candidate, mask)
            val penalty = computePenalty(candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestMatrix = candidate
            }
        }
        // Best mask already has format info applied on bestMatrix
        return bestMatrix
    }

    /**
     * Renders [content] to an Android [Bitmap] with a 4-module quiet zone around the QR code.
     */
    fun generateBitmap(
        content: String,
        sizePx: Int = 640,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE,
    ): Bitmap {
        val matrix = encodeMatrix(content)
        val modules = matrix.size
        val quiet = 4
        val totalModules = modules + quiet * 2
        val scale = (sizePx / totalModules).coerceAtLeast(4)
        val actualPx = totalModules * scale

        val pixels = IntArray(actualPx * actualPx) { lightColor }
        for (my in 0 until modules) {
            val row = matrix[my]
            for (mx in 0 until modules) {
                if (row[mx]) {
                    val startY = (my + quiet) * scale
                    val startX = (mx + quiet) * scale
                    for (dy in 0 until scale) {
                        val rowOffset = (startY + dy) * actualPx + startX
                        for (dx in 0 until scale) {
                            pixels[rowOffset + dx] = darkColor
                        }
                    }
                }
            }
        }
        return Bitmap.createBitmap(pixels, actualPx, actualPx, Bitmap.Config.ARGB_8888)
    }

    private fun buildDataCodewords(payload: ByteArray, spec: VersionSpec): IntArray {
        val bits = ArrayList<Int>(spec.totalDataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode indicator = 0100
        appendBits(0b0100, 4)
        val countBits = if (spec.version >= 10) 16 else 8
        appendBits(payload.size, countBits)
        for (b in payload) {
            appendBits(b.toInt() and 0xFF, 8)
        }

        val maxBits = spec.totalDataCodewords * 8
        val terminator = minOf(4, maxBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) {
            bits.add(0)
        }

        val out = ByteArrayOutputStream(spec.totalDataCodewords)
        var idx = 0
        while (idx < bits.size) {
            var byteVal = 0
            for (b in 0 until 8) {
                byteVal = (byteVal shl 1) or bits[idx + b]
            }
            out.write(byteVal)
            idx += 8
        }

        var padIndex = 0
        val bytesList = out.toByteArray().toMutableList()
        while (bytesList.size < spec.totalDataCodewords) {
            bytesList.add(if (padIndex % 2 == 0) 0xEC.toByte() else 0x11.toByte())
            padIndex++
        }
        return IntArray(bytesList.size) { bytesList[it].toInt() and 0xFF }
    }

    private fun interleaveBlocks(data: IntArray, spec: VersionSpec): BooleanArray {
        val dataBlocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var offset = 0
        for (group in spec.blocks) {
            for (c in 0 until group.count) {
                val slice = data.copyOfRange(offset, offset + group.dataCodewords)
                offset += group.dataCodewords
                dataBlocks.add(slice)
                ecBlocks.add(rsComputeRemainder(slice, spec.ecCodewordsPerBlock))
            }
        }

        val interleaved = ArrayList<Int>(spec.totalCodewords)
        val maxDataLen = dataBlocks.maxOf { it.size }
        for (i in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (i < block.size) interleaved.add(block[i])
            }
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (ec in ecBlocks) {
                interleaved.add(ec[i])
            }
        }

        val totalBits = interleaved.size * 8 + spec.remainderBits
        val bitStream = BooleanArray(totalBits)
        var bitIdx = 0
        for (cw in interleaved) {
            for (b in 7 downTo 0) {
                bitStream[bitIdx++] = ((cw ushr b) and 1) != 0
            }
        }
        return bitStream
    }

    private fun setFunctionModule(
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
        r: Int,
        c: Int,
        dark: Boolean,
    ) {
        if (r in modules.indices && c in modules.indices) {
            modules[r][c] = dark
            isFunction[r][c] = true
        }
    }

    private fun drawFunctionPatterns(
        spec: VersionSpec,
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
    ) {
        val size = spec.size

        // Finder patterns + 1px white separator
        fun drawFinder(top: Int, left: Int) {
            for (dy in -1..7) {
                for (dx in -1..7) {
                    val r = top + dy
                    val c = left + dx
                    if (r !in 0 until size || c !in 0 until size) continue
                    val dist = maxOf(kotlin.math.abs(dy - 3), kotlin.math.abs(dx - 3))
                    val dark = dist == 0 || dist == 1 || dist == 3
                    setFunctionModule(modules, isFunction, r, c, dark)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Alignment patterns
        val centers = spec.alignmentCenters
        for (cy in centers) {
            for (cx in centers) {
                if ((cy == 6 && cx == 6) ||
                    (cy == 6 && cx == size - 7) ||
                    (cy == size - 7 && cx == 6)
                ) {
                    continue
                }
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val dist = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx))
                        setFunctionModule(modules, isFunction, cy + dy, cx + dx, dist != 1)
                    }
                }
            }
        }

        // Timing patterns
        for (i in 8 until size - 8) {
            val dark = i % 2 == 0
            setFunctionModule(modules, isFunction, 6, i, dark)
            setFunctionModule(modules, isFunction, i, 6, dark)
        }

        // Dark module
        setFunctionModule(modules, isFunction, size - 8, 8, true)

        // Reserve format info modules
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8][i] = true
                isFunction[i][8] = true
            }
        }
        for (i in size - 8 until size) {
            isFunction[8][i] = true
            isFunction[i][8] = true
        }

        // Version info (for version >= 7)
        if (spec.version >= 7) {
            var rem = spec.version
            for (i in 0 until 12) {
                rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25)
            }
            val bits = (spec.version shl 12) or rem
            for (i in 0 until 18) {
                val dark = ((bits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFunctionModule(modules, isFunction, a, b, dark)
                setFunctionModule(modules, isFunction, b, a, dark)
            }
        }
    }

    private fun drawCodewords(
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
        bits: BooleanArray,
    ) {
        val size = modules.size
        var bitIdx = 0
        var right = size - 1
        while (right >= 1) {
            if (right == 6) right--
            for (vert in 0 until size) {
                for (j in 0..1) {
                    val col = right - j
                    val upward = ((right + 1) and 2) == 0
                    val row = if (upward) size - 1 - vert else vert
                    if (!isFunction[row][col] && bitIdx < bits.size) {
                        modules[row][col] = bits[bitIdx++]
                    }
                }
            }
            right -= 2
        }
    }

    private fun applyMask(
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
        mask: Int,
    ) {
        val size = modules.size
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (isFunction[r][c]) continue
                val invert = when (mask) {
                    0 -> (r + c) % 2 == 0
                    1 -> r % 2 == 0
                    2 -> c % 3 == 0
                    3 -> (r + c) % 3 == 0
                    4 -> ((r / 2) + (c / 3)) % 2 == 0
                    5 -> ((r * c) % 2) + ((r * c) % 3) == 0
                    6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
                    7 -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
                    else -> false
                }
                if (invert) {
                    modules[r][c] = !modules[r][c]
                }
            }
        }
    }

    private fun drawFormatInfo(modules: Array<BooleanArray>, mask: Int) {
        val size = modules.size
        // ECC Level M indicator = 00 (0)
        val data = (0 shl 3) or mask
        var rem = data
        for (i in 0 until 10) {
            rem = (rem shl 1) xor ((rem ushr 9) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        // First copy (top-left)
        for (i in 0..5) modules[8][i] = ((bits ushr i) and 1) != 0
        modules[8][7] = ((bits ushr 6) and 1) != 0
        modules[8][8] = ((bits ushr 7) and 1) != 0
        modules[7][8] = ((bits ushr 8) and 1) != 0
        for (i in 9..14) modules[14 - i][8] = ((bits ushr i) and 1) != 0

        // Second copy (top-right & bottom-left)
        for (i in 0..7) modules[size - 1 - i][8] = ((bits ushr i) and 1) != 0
        for (i in 8..14) modules[8][size - 15 + i] = ((bits ushr i) and 1) != 0
        modules[size - 8][8] = true
    }

    private fun computePenalty(modules: Array<BooleanArray>): Int {
        val size = modules.size
        var penalty = 0

        // Rule 1: 5+ same color modules in row/col
        for (r in 0 until size) {
            var runColor = modules[r][0]
            var runLen = 1
            for (c in 1 until size) {
                if (modules[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = modules[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = modules[0][c]
            var runLen = 1
            for (r in 1 until size) {
                if (modules[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = modules[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }

        // Rule 2: 2x2 blocks of same color
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val color = modules[r][c]
                if (modules[r][c + 1] == color && modules[r + 1][c] == color && modules[r + 1][c + 1] == color) {
                    penalty += 3
                }
            }
        }

        // Rule 3: Finder-like 1:1:3:1:1 patterns
        fun hasPattern(arr: BooleanArray, start: Int, len: Int): Boolean {
            if (start + len > arr.size) return false
            val p1 = listOf(true, false, true, true, true, false, true, false, false, false, false)
            val p2 = listOf(false, false, false, false, true, false, true, true, true, false, true)
            return p1.indices.all { arr[start + it] == p1[it] } ||
                p2.indices.all { arr[start + it] == p2[it] }
        }
        for (r in 0 until size) {
            for (c in 0..size - 11) {
                if (hasPattern(modules[r], c, 11)) penalty += 40
            }
        }
        val colArr = BooleanArray(size)
        for (c in 0 until size) {
            for (r in 0 until size) colArr[r] = modules[r][c]
            for (r in 0..size - 11) {
                if (hasPattern(colArr, r, 11)) penalty += 40
            }
        }

        // Rule 4: Dark proportion balance
        var darkCount = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (modules[r][c]) darkCount++
            }
        }
        val total = size * size
        val k = kotlin.math.abs((darkCount * 20 - total * 10)) / total
        penalty += k * 10

        return penalty
    }
}
