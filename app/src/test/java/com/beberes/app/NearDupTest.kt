package com.beberes.app

import com.beberes.app.domain.NearDupCandidate
import com.beberes.app.domain.clusterNearDuplicates
import com.beberes.app.domain.computeDHash
import com.beberes.app.domain.hammingDistance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NearDupTest {
    @Test fun hammingCountsDifferingBits() {
        assertEquals(0, hammingDistance(0L, 0L))
        assertEquals(1, hammingDistance(0b1010L, 0b1011L))
        assertEquals(4, hammingDistance(0b0000L, 0b1111L))
    }

    @Test fun dHashIsConsistentForIdenticalGradients() {
        val g = DoubleArray(16 * 16) { (it % 16).toDouble() * 10.0 }
        assertEquals(computeDHash(g, 16, 16), computeDHash(g.copyOf(), 16, 16))
        // Gradien kiri -> kanan naik berarti kiri > kanan selalu false (0L)
        assertEquals(0L, computeDHash(g, 16, 16))
    }

    @Test fun clusterPicksSharpestAsKeeper() {
        val list = listOf(
            NearDupCandidate(id = 1L, dhash = 0b1010L, blur = 40.0, size = 1000L),
            NearDupCandidate(id = 2L, dhash = 0b1011L, blur = 120.0, size = 900L), // paling tajam
            NearDupCandidate(id = 3L, dhash = 0x7FFF_FFFFL, blur = 50.0, size = 500L), // beda jauh
        )
        val res = clusterNearDuplicates(list, maxDistance = 6)
        assertEquals(2, res.size)
        val keeper = res.first { it.isKeeper }
        val nonKeeper = res.first { !it.isKeeper }
        assertEquals(2L, keeper.id)
        assertEquals(1L, nonKeeper.id)
        assertEquals(keeper.groupId, nonKeeper.groupId)
    }

    @Test fun singletonsAreIgnored() {
        val list = listOf(
            NearDupCandidate(id = 1L, dhash = 0L, blur = 50.0, size = 100L),
            NearDupCandidate(id = 2L, dhash = -1L, blur = 50.0, size = 100L),
        )
        assertTrue(clusterNearDuplicates(list, maxDistance = 6).isEmpty())
    }
}
