package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class PackTest {
    private val good = Pack(2, 1, "", listOf("Miya|Marksman|Gold|Physical"), listOf("Miya,1,1,1,1,0,0,3,0"),
        listOf("Boots|+20 MS"), listOf("1 day|ALL|17-12-2026|x|test", "Miya,1,50,1"))

    @Test fun acceptsValidPack() = assertNull(good.problem(1, 10, setOf("Boots")))
    @Test fun rejectsOldVersion() = assertNotNull(good.problem(2, 10, emptySet()))
    @Test fun rejectsBadChecksum() = assertNotNull(good.copy(checksum = "abc").problem(1, 10, emptySet()))
    @Test fun rejectsMissingTraits() = assertNotNull(good.copy(traits = emptyList()).problem(1, 10, emptySet()))
}
