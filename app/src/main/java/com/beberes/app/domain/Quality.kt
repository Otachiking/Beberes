package com.beberes.app.domain

/** Ambang konservatif: lebih baik melewatkan foto buram daripada salah menandai foto bagus. */
const val BLUR_THRESHOLD = 35.0
const val DARK_THRESHOLD = 30.0

/** Variansi Laplacian (kernel 4-tetangga) pada gambar grayscale. Makin kecil = makin buram. */
fun laplacianVariance(gray: DoubleArray, w: Int, h: Int): Double {
    if (w < 3 || h < 3) return 0.0
    var sum = 0.0
    var sumSq = 0.0
    var n = 0
    for (y in 1 until h - 1) {
        for (x in 1 until w - 1) {
            val i = y * w + x
            val l = 4 * gray[i] - gray[i - 1] - gray[i + 1] - gray[i - w] - gray[i + w]
            sum += l
            sumSq += l * l
            n++
        }
    }
    val mean = sum / n
    return sumSq / n - mean * mean
}

fun meanBrightness(gray: DoubleArray): Double = if (gray.isEmpty()) 0.0 else gray.sum() / gray.size
