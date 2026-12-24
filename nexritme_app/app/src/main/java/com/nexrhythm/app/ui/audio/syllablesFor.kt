package com.nexrhythm.app.ui.audio



internal fun syllablesFor(subdivision: Int): List<String> {
    return when (subdivision) {
        1 -> listOf("TA")
        2 -> listOf("TA", "KA")
        3 -> listOf("TA", "KI", "TA")
        4 -> listOf("TA", "KA", "DI", "MI")
        5 -> listOf("TA", "KA", "TA", "KI", "TA")
        6 -> listOf("TA", "KA", "DI", "MI", "TA", "KA")
        7 -> listOf("TA", "KA", "DI", "MI", "TA", "KI", "TA")
        8 -> listOf("TA", "KA", "DI", "MI", "TA", "KA", "JU", "NU")
        else -> listOf("TA")
    }
}
