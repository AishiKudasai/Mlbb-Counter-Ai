package com.mlbbcounter.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackerTest {
    @Test fun bansAreNotPicks() {
        val s = summarize(listOf(
            Seen(Side.ENEMY_BAN, "Ling", false),
            Seen(Side.ENEMY, "Miya", false),
            Seen(Side.ENEMY, null, false),
            Seen(Side.ENEMY, null, true)
        ))
        assertEquals(2, s.revealed)
        assertEquals(3, s.hidden)
        assertEquals(listOf("Miya"), s.enemies)
        assertEquals(listOf("Ling"), s.bans)
    }
}
