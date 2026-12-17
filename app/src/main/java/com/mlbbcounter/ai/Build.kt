package com.mlbbcounter.ai

data class Loadout(
    val items: List<Pair<String, String>>, val emblem: String, val talents: List<Pair<String, String>>,
    val spell: String, val spellWhy: String, val note: String
)

/** Fixed rules from hero class and enemy traits. Not a statistically ranked build. */
fun loadout(classes: String, damage: String, lane: String, foes: List<Fighter>): Loadout {
    val type = classes.substringBefore("/")
    val magic = damage == "Magic"
    val control = foes.count { it.traits.control >= 2 } >= 2
    val magicHeavy = foes.count { it.damage == "Magic" } * 2 > foes.size
    val healers = foes.filter { it.traits.sustain >= 2 || it.traits.shield >= 2 }.map { it.name }
    val tanks = foes.filter { it.traits.tough >= 2 }.map { it.name }
    val bursty = foes.count { it.traits.burst >= 2 } >= 2
    val defender = type == "Tank" || type == "Support"

    val boots = when {
        control -> "Tough Boots" to "Two or more enemies have strong crowd control"
        defender -> "Warrior Boots" to "Physical defense"
        type == "Marksman" -> "Swift Boots" to "Attack speed"
        type == "Mage" -> "Arcane Boots" to "Magic penetration"
        else -> "Magic Shoes" to "Cooldown reduction"
    }
    val core = when (type) {
        "Marksman" -> listOf("Windtalker", "Berserker's Fury", "Haas's Claws", "Blade of Despair", "Immortality")
        "Mage" -> listOf("Enchanted Talisman", "Lightning Truncheon", "Genius Wand", "Holy Crystal", "Immortality")
        "Assassin" -> listOf("Hunter Strike", "Endless Battle", "Blade of Despair", "War Axe", "Immortality")
        "Fighter" -> listOf("War Axe", "Endless Battle", "Hunter Strike", "Oracle", "Immortality")
        else -> listOf("Cursed Helmet", "Antique Cuirass", "Radiant Armor", "Guardian Helmet", "Immortality")
    }
    val extra = buildList {
        if (healers.isNotEmpty()) {
            val item = if (defender) "Dominance Ice" else if (magic) "Glowing Wand" else "Sea Halberd"
            add(item to "Anti-heal against ${healers.joinToString()}")
        }
        if (tanks.size >= 2 && !defender)
            add((if (magic) "Divine Glaive" else "Malefic Roar") to "Penetration against ${tanks.joinToString()}")
        if (bursty || defender) {
            val item = when {
                magicHeavy -> "Athena's Shield"
                type == "Marksman" -> "Wind of Nature"
                else -> "Blade Armor"
            }
            add(item to if (magicHeavy) "Mostly magic damage on the enemy team" else "Physical defense option")
        }
    }
    val kept = core.filter { c -> extra.none { it.first == c } }.take(5 - extra.size)
    val items = listOf(boots) + kept.map { it to "Core for ${type.lowercase()}" } + extra

    val (emblem, talents) = when (type) {
        "Marksman" -> "Marksman" to listOf("Swift" to "attack speed", "Weapon Master" to "more from item stats", "Weakness Finder" to "attacks can slow")
        "Mage" -> "Mage" to listOf("Inspire" to "cooldown reduction", "Bargain Hunter" to "cheaper items", "Lethal Ignition" to "burns after heavy damage")
        "Assassin" -> "Assassin" to listOf("Rupture" to "penetration", "Seasoned Hunter" to "objective damage", "Killing Spree" to "heal and speed on takedown")
        "Fighter" -> "Fighter" to listOf("Firmness" to "defense", "Festival of Blood" to "spell vamp", "Brave Smite" to "healing after crowd control")
        "Support" -> "Support" to listOf("Agility" to "movement speed", "Pull Yourself Together" to "shorter spell cooldown", "Focusing Mark" to "allies deal more damage")
        else -> "Tank" to listOf("Vitality" to "extra HP", "Tenacity" to "defense at low HP", "Concussive Blast" to "area magic damage")
    }
    val (spell, why) = when {
        lane == "Jungle" -> "Retribution" to "Needed to jungle"
        lane == "Gold" && control -> "Purify" to "Escapes crowd control"
        lane == "EXP" && tanks.size >= 2 -> "Vengeance" to "Survives long frontline fights"
        else -> "Flicker" to "Flexible repositioning"
    }
    val note = when (lane) {
        "Jungle" -> "Add a Retribution blessing to your boots: Ice to chase, Flame to duel, Bloody to sustain."
        "Roam" -> "Add a roam blessing to your boots: Conceal, Favor, Encourage or Dire Hit."
        else -> "Buy the situational item earlier if that threat is ahead."
    }
    return Loadout(items, emblem, talents, spell, why, note)
}
