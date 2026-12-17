package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class BuildTest {
    private val estes = Fighter("Estes", "Roam", "Magic", Traits(1, 0, 0, 3, 1, 0, 2, 0))

    @Test fun healerTriggersAntiHeal() =
        assertTrue(loadout("Marksman", "Physical", "Gold", listOf(estes)).items.any { it.first == "Sea Halberd" })

    @Test fun alwaysSixDifferentItems() =
        assertEquals(6, loadout("Tank", "Physical", "Roam", listOf(estes)).items.map { it.first }.toSet().size)

    @Test fun junglerTakesRetribution() =
        assertEquals("Retribution", loadout("Assassin", "Physical", "Jungle", emptyList()).spell)
}
