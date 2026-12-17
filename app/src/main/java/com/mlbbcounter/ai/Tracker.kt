package com.mlbbcounter.ai

import android.content.Context

enum class Role(val title: String, val icon: String, val about: String) {
    EXP("EXP Lane", "⚔️", "Durable fighters who hold a side lane"),
    JUNGLE("Jungle", "🌲", "Clears camps and secures objectives"),
    MID("Mid Lane", "🔮", "Wave clear, burst and crowd control"),
    GOLD("Gold Lane", "🏹", "Scaling damage that needs protection"),
    ROAM("Roam", "🛡️", "Vision, initiation and protection")
}

val PICKS = listOf("First", "Second", "Third", "Fourth", "Fifth", "Last")

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("draft", Context.MODE_PRIVATE)
    var role: Role?
        get() = Role.entries.find { it.name == p.getString("role", null) }
        set(value) = p.edit().putString("role", value?.name).apply()
    var pick: String?
        get() = p.getString("pick", null)
        set(value) = p.edit().putString("pick", value).apply()
}

data class Seen(val side: Side, val name: String?, val empty: Boolean)

data class Summary(val enemies: List<String>, val unidentified: Int, val allies: List<String>, val bans: List<String>) {
    val revealed get() = enemies.size + unidentified
    val hidden get() = 5 - revealed
}

/** Bans are listed separately and never counted as picks. */
fun summarize(slots: List<Seen>): Summary {
    val enemy = slots.filter { it.side == Side.ENEMY && !it.empty }
    return Summary(
        enemies = enemy.mapNotNull { it.name },
        unidentified = enemy.count { it.name == null },
        allies = slots.filter { it.side == Side.ALLY }.mapNotNull { it.name },
        bans = slots.filter { it.side == Side.ALLY_BAN || it.side == Side.ENEMY_BAN }.mapNotNull { it.name }.distinct()
    )
}

fun List<Slot>.summary() = summarize(map { Seen(it.side, it.name, it.empty) })
