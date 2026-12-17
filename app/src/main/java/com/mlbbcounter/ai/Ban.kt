package com.mlbbcounter.ai

data class Ban(val hero: Fighter, val score: Int, val threatened: List<String>, val reasons: List<String>)

/** Ranks heroes by their trait advantage over the targets. Matchup theory, not statistics. */
fun bans(all: List<Fighter>, targets: List<Fighter>, unavailable: List<String>): List<Ban> {
    if (targets.isEmpty()) return emptyList()
    val taken = unavailable.map { it.lowercase() }.toSet()
    return all.filter { it.name.lowercase() !in taken }.mapNotNull { h ->
        var total = 0
        val threatened = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        targets.filter { it.name != h.name }.forEach { t ->
            val good = edges(h.traits, t.traits)
            val diff = good.sumOf { it.first } - edges(t.traits, h.traits).sumOf { it.first }
            if (diff > 0) {
                total += diff
                threatened += t.name
                good.forEach { reasons += "${t.name}: ${it.second}" }
            }
        }
        if (total == 0) null
        else Ban(h, (total * 100 / (targets.size * 6)).coerceIn(1, 100), threatened, reasons)
    }.sortedWith(compareByDescending<Ban> { it.score }.thenByDescending { it.threatened.size }.thenBy { it.hero.name })
        .take(5)
}
