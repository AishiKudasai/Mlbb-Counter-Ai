package com.mlbbcounter.ai

import java.security.MessageDigest

/** Content of one data pack, as text lines. Heroes are name|classes|lanes|damage. */
data class Pack(
    val version: Int, val minApp: Int, val checksum: String,
    val heroes: List<String>, val traits: List<String>, val items: List<String>, val stats: List<String>
) {
    fun digest(): String = MessageDigest.getInstance("SHA-256")
        .digest((heroes + traits + items + stats).joinToString("\n").toByteArray())
        .joinToString("") { "%02x".format(it) }

    /** Null means valid; otherwise the reason it was refused. */
    fun problem(current: Int, app: Int, requiredItems: Set<String>): String? {
        if (version <= current) return "Version $version is not newer than $current."
        if (minApp > app) return "This pack needs a newer app."
        if (checksum.isNotEmpty() && !checksum.equals(digest(), ignoreCase = true)) return "Checksum does not match."
        val cells = heroes.map { it.split("|") }
        if (cells.isEmpty() || cells.any { it.size != 4 || it.any(String::isBlank) }) return "A hero entry is incomplete."
        val names = cells.map { it[0] }
        if (names.distinct().size != names.size) return "A hero is listed twice."
        val rated = runCatching { parseTraits(traits.joinToString("\n")) }.getOrNull()
            ?: return "A trait line is invalid."
        if (rated.values.any { t ->
                listOf(t.control, t.mobility, t.burst, t.sustain, t.shield, t.tough, t.range, t.antiDash).any { it !in 0..3 }
            }) return "Trait ratings must be 0 to 3."
        if (!rated.keys.containsAll(names)) return "Some heroes have no traits."
        if (!items.map { it.substringBefore("|") }.toSet().containsAll(requiredItems)) return "Required items are missing."
        if (parseDataset(stats.joinToString("\n")) == null) return "The statistics are invalid."
        return null
    }
}
