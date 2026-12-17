package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class CounterTest {
    private val heroes = listOf(
        Fighter("Fanny", "Jungle", "Physical", Traits(0, 3, 3, 0, 0, 0, 0, 0)),
        Fighter("Khufra", "Roam", "Physical", Traits(3, 2, 0, 0, 0, 3, 0, 3)),
        Fighter("Estes", "Roam", "Magic", Traits(1, 0, 0, 3, 1, 0, 2, 0))
    )

    @Test fun antiDashRanksFirst() =
        assertEquals("Khufra", recommend(heroes, listOf("Fanny"), emptyList(), emptyList(), "Roam").first().hero.name)

    @Test fun bannedHeroIsExcluded() =
        assertTrue(recommend(heroes, listOf("Fanny"), emptyList(), listOf("Khufra"), "Roam").none { it.hero.name == "Khufra" })

    @Test fun noEnemyGivesNoPicks() =
        assertTrue(recommend(heroes, emptyList(), emptyList(), emptyList(), "Roam").isEmpty())
}
