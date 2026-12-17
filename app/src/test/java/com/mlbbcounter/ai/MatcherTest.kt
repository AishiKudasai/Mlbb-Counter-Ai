package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class MatcherTest {
    private fun gray(v: Int) = (v shl 16) or (v shl 8) or v
    private val ramp = IntArray(100) { gray(it) }

    @Test fun brighterCopyStillMatches() =
        assertTrue(Matcher.similarity(ramp, IntArray(100) { gray(it + 50) }) > 0.99f)

    @Test fun reversedImageDoesNotMatch() =
        assertTrue(Matcher.similarity(ramp, ramp.reversedArray()) < Matcher.THRESHOLD)

    @Test fun flatImageHasNoContrast() = assertEquals(0f, Matcher.contrast(IntArray(100) { gray(40) }), 0.01f)
}
