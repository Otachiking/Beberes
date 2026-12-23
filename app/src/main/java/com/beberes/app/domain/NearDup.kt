package com.beberes.app.domain

/** Ambang konservatif: Hamming distance <= 6 dari 64 bit (~90%+ mirip). */
const val NEAR_DUP_MAX_DISTANCE = 6

/** Data ringan untuk pengelompokan foto mirip (murni Kotlin, mudah di-unit-test). */
data class NearDupCandidate(
    val id: Long,
    val dhash: Long,
    val blur: Double,
    val size: Long,
)

data class NearDupAssignment(
    val id: Long,
    val groupId: Long,
    val isKeeper: Boolean,
)

/**
 * Difference Hash (dHash) 64-bit dari gambar grayscale ukuran (w x h).
 * Mengambil sampel 9x8 lalu membandingkan piksel kiri vs kanan per baris.
 */
fun computeDHash(gray: DoubleArray, w: Int, h: Int): Long {
    if (w < 9 || h < 8) return 0L
    val grid = DoubleArray(9 * 8)
    for (gy in 0 until 8) {
        val sy = (gy * (h - 1)) / 7
        for (gx in 0 until 9) {
            val sx = (gx * (w - 1)) / 8
            grid[gy * 9 + gx] = gray[sy * w + sx]
        }
    }
    var hash = 0L
    var bit = 0
    for (gy in 0 until 8) {
        val row = gy * 9
        for (gx in 0 until 8) {
            if (grid[row + gx] > grid[row + gx + 1]) {
                hash = hash or (1L shl bit)
            }
            bit++
        }
    }
    return hash
}

fun hammingDistance(a: Long, b: Long): Int = (a xor b).countOneBits()

/**
 * Mengelompokkan foto mirip dengan union-find.
 * Di setiap grup (>= 2 foto), auto-pilih keeper = paling tajam (blur tertinggi),
 * lalu ukuran terbesar, lalu ID terkecil.
 */
fun clusterNearDuplicates(
    candidates: List<NearDupCandidate>,
    maxDistance: Int = NEAR_DUP_MAX_DISTANCE,
): List<NearDupAssignment> {
    val n = candidates.size
    if (n < 2) return emptyList()

    val parent = IntArray(n) { it }
    fun find(x: Int): Int {
        var r = x
        while (parent[r] != r) r = parent[r]
        var c = x
        while (parent[c] != r) {
            val next = parent[c]
            parent[c] = r
            c = next
        }
        return r
    }
    fun union(a: Int, b: Int) {
        val ra = find(a)
        val rb = find(b)
        if (ra != rb) parent[rb] = ra
    }

    for (i in 0 until n) {
        val hi = candidates[i].dhash
        for (j in i + 1 until n) {
            if (hammingDistance(hi, candidates[j].dhash) <= maxDistance) {
                union(i, j)
            }
        }
    }

    val groups = HashMap<Int, MutableList<NearDupCandidate>>()
    for (i in 0 until n) {
        groups.getOrPut(find(i)) { mutableListOf() }.add(candidates[i])
    }

    val result = ArrayList<NearDupAssignment>()
    for (members in groups.values) {
        if (members.size < 2) continue
        val keeper = members.maxWith(
            compareBy<NearDupCandidate> { it.blur }
                .thenBy { it.size }
                .thenBy { -it.id }
        )
        val groupId = members.minOf { it.id }
        for (m in members) {
            result += NearDupAssignment(id = m.id, groupId = groupId, isKeeper = m.id == keeper.id)
        }
    }
    return result
}
