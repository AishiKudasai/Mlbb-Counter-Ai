package com.mlbbcounter.ai

enum class Feature(val title: String, val summary: String, val stage: Int) {
    SCREEN_READER("Screen reader", "Read the draft from your screen", 2),
    HEROES("Hero database", "Search heroes, roles and matchups", 4),
    DRAFT("Draft assistant", "Pick position and enemy tracker", 5),
    COUNTERS("Counter picks", "Single hero or full team", 6),
    BANS("Ban assistant", "Meta, role and team bans", 7),
    ITEMS("Item builder", "Six slots with reasons", 8),
    EMBLEMS("Emblem builder", "Talents and battle spell", 8),
    META("Patch and meta", "Patch notes and ranked statistics", 9),
    SYNC("Data updates", "Import, export and restore", 10),
    SETTINGS("Settings", "Overlay, capture and privacy", 11)
}
