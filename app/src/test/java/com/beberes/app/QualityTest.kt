package com.beberes.app

import com.beberes.app.domain.laplacianVariance
import com.beberes.app.domain.meanBrightness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QualityTest {
    @Test fun flatImageIsMaximallyBlurry() {
        assertEquals(0.0, laplacianVariance(DoubleArray(100) { 128.0 }, 10, 10), 1e-9)
    }

    @Test fun checkerboardIsSharp() {
        val g = DoubleArray(100) { if ((it / 10 + it % 10) % 2 == 0) 0.0 else 255.0 }
        assertTrue(laplacianVariance(g, 10, 10) > 1000)
    }

    @Test fun brightness() = assertEquals(100.0, meanBrightness(DoubleArray(4) { 100.0 }), 1e-9)
}
