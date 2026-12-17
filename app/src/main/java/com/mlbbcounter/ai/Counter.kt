package com.mlbbcounter.ai

data class Traits(
    val control: Int, val mobility: Int, val burst: Int, val sustain: Int,
    val shield: Int, val tough: Int, val range: Int, val antiDash: Int
)

data class Fighter(val name: String, val lanes: String, val damage: String, val traits: Traits)

data class Pick(
    val hero: Fighter, val score: Int, val matchup: Int, val team: Int,
    val reasons: List<String>, val risks: List<String>, val countered: List<String>
)

fun parseTraits(csv: String) = csv.lines().filter { it.isNotBlank() }.associate { line ->
    val c = line.trim().split(",")
    val n = c.drop(1).map { it.toInt() }
    c[0] to Traits(n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7])
}

/** Theoretical rules only. No match statistics are involved. */
fun edges(a: Traits, b: Traits): List<Pair<Int, String>> = buildList {
    if (a.antiDash >= 2 && b.mobility >= 2) add(a.antiDash to "can stop their dashes")
    if (a.control >= 2 && b.mobility >= 2) add(2 to "crowd control catches a mobile target")
    if (a.burst >= 2 && b.tough == 0) add(a.burst to "burst threatens a fragile target")
    if (a.tough >= 2 && b.burst >= 2) add(2 to "durable enough to absorb burst")
    if (a.mobility >= 2 && b.range >= 2 && b.mobility <= 1) add(2 to "can reach a low-mobility backliner")
    if (a.range >= 2 && b.range == 0 && b.mobility <= 1) add(2 to "outranges a slow melee hero")
}

fun recommend(all: List<Fighter>, enemies: List<String>, allies: List<String>, banned: List<String>, lane: String): List<Pick> {
    fun find(n: String) = all.find { it.name.equals(n, ignoreCase = true) }
    val foes = enemies.mapNotNull(::find)
    if (foes.isEmpty()) return emptyList()
    val mates = allies.mapNotNull(::find)
    val taken = (enemies + allies + banned).map { it.lowercase() }.toSet()

    return all.filter { lane in it.lanes.split("/") && it.name.lowercase() !in taken }.map { h ->
        val reasons = mutableListOf<String>()
        val risks = mutableListOf<String>()
        val countered = mutableListOf<String>()
        var net = 0
        foes.forEach { f ->
            val good = edges(h.traits, f.traits)
            val bad = edges(f.traits, h.traits)
            val diff = good.sumOf { it.first } - bad.sumOf { it.first }
            net += diff
            if (diff > 0) countered += f.name
            good.forEach { reasons += "Against ${f.name}: ${it.second}" }
            bad.forEach { risks += "${f.name} ${it.second}" }
        }
        val matchup = (50 + 6 * net / foes.size).coerceIn(0, 90)
        var team = 0
        if (mates.isNotEmpty()) {
            if (mates.none { it.traits.tough >= 2 } && h.traits.tough >= 2) { team += 4; reasons += "Adds a frontline" }
            if (mates.none { it.traits.control >= 2 } && h.traits.control >= 2) { team += 3; reasons += "Adds crowd control" }
            if (mates.none { it.damage == "Magic" } && h.damage == "Magic") { team += 3; reasons += "Adds magic damage" }
        }
        Pick(h, (matchup + team).coerceIn(0, 100), matchup, team, reasons, risks, countered)
    }.sortedWith(compareByDescending<Pick> { it.score }.thenBy { it.hero.name }).take(5)
}
