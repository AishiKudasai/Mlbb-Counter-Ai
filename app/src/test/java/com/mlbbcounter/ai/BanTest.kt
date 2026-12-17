package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class BanTest {
    private val fanny = Fighter("Fanny", "Jungle", "Physical", Traits(0, 3, 3, 0, 0, 0, 0, 0))
    private val khufra = Fighter("Khufra", "Roam", "Physical", Traits(3, 2, 0, 0, 0, 3, 0, 3))

    @Test fun suggestsTheThreat() =
        assertEquals("Khufra", bans(listOf(fanny, khufra), listOf(fanny), emptyList()).first().hero.name)

    @Test fun neverSuggestsBannedHero() =
        assertTrue(bans(listOf(fanny, khufra), listOf(fanny), listOf("Khufra")).isEmpty())
}
