package com.mlbbcounter.ai

import kotlin.math.sqrt

/** Brightness-independent comparison of equally sized ARGB thumbnails. */
object Matcher {
    const val THRESHOLD = 0.80f

    private fun channels(p: IntArray) = FloatArray(p.size * 3) { ((p[it / 3] shr (16 - 8 * (it % 3))) and 255).toFloat() }

    fun contrast(p: IntArray): Float {
        val c = channels(p)
        val mean = c.average().toFloat()
        return sqrt(c.fold(0f) { s, v -> s + (v - mean) * (v - mean) } / c.size)
    }

    fun similarity(a: IntArray, b: IntArray): Float {
        val x = channels(a); val y = channels(b)
        val mx = x.average().toFloat(); val my = y.average().toFloat()
        var xy = 0f; var xx = 0f; var yy = 0f
        for (i in x.indices) {
            val dx = x[i] - mx; val dy = y[i] - my
            xy += dx * dy; xx += dx * dx; yy += dy * dy
        }
        return if (xx == 0f || yy == 0f) 0f else xy / sqrt(xx * yy)
    }
}
