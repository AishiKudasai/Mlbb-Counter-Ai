package com.mlbbcounter.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class HeroFilterTest {
    private val heroes = listOf(Hero("Chou", "Fighter", "EXP/Roam", "Physical"), Hero("Miya", "Marksman", "Gold", "Physical"))

    @Test fun filtersByLane() = assertEquals(listOf("Chou"), filterHeroes(heroes, "", "Roam").map { it.name })
    @Test fun searchIgnoresCase() = assertEquals(listOf("Miya"), filterHeroes(heroes, "mi", null).map { it.name })
}
