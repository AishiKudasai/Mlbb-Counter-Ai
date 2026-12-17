package com.mlbbcounter.ai

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class Stat(val name: String, val pick: Double, val win: Double, val ban: Double)

data class Dataset(
    val window: String, val rank: String, val updated: String, val patch: String,
    val source: String, val rows: List<Stat>
) {
    /** Days since the source's update date, or null if the date cannot be read. */
    fun age(today: LocalDate): Long? = runCatching {
        ChronoUnit.DAYS.between(LocalDate.parse(updated.take(10), DateTimeFormatter.ofPattern("dd-MM-yyyy")), today)
    }.getOrNull()
}

/** Returns null unless the header and every row are valid, so bad data never replaces good data. */
fun parseDataset(text: String): Dataset? {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val head = lines.firstOrNull()?.split("|") ?: return null
    if (head.size != 5 || lines.size < 2) return null
    val rows = lines.drop(1).map { line ->
        val c = line.split(",").map { it.trim().removeSuffix("%") }
        if (c.size != 4 || c[0].isEmpty()) return null
        val n = c.drop(1).map { v -> v.toDoubleOrNull()?.takeIf { it in 0.0..100.0 } ?: return null }
        Stat(c[0], n[0], n[1], n[2])
    }
    if (rows.map { it.name.lowercase() }.distinct().size != rows.size) return null
    return Dataset(head[0], head[1], head[2], head[3], head[4], rows)
}

object StatsStore {
    private fun file(c: android.content.Context) = java.io.File(c.filesDir, "stats.csv")
    fun text(c: android.content.Context): String =
        file(c).takeIf { it.exists() }?.readText()
            ?: Data.read(c, "stats.csv")

    fun load(c: android.content.Context) = parseDataset(text(c))

    fun save(c: android.content.Context, text: String): Boolean {
        if (parseDataset(text) == null) return false
        val temp = java.io.File(c.filesDir, "stats.tmp").apply { writeText(text) }
        return temp.renameTo(file(c))
    }
}
