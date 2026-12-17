package com.mlbbcounter.ai

import org.junit.Assert.*
import org.junit.Test

class StatsTest {
    private val head = "Past 1 day|ALL|17-12-2026|not recorded|test\n"

    @Test fun readsValidRows() = assertEquals(38.09, parseDataset(head + "Masha,0.43,59.13,38.09%")!!.rows[0].ban, 0.001)
    @Test fun rejectsBadRate() = assertNull(parseDataset(head + "Masha,0.43,159,38"))
    @Test fun rejectsEmpty() = assertNull(parseDataset(head))
}
