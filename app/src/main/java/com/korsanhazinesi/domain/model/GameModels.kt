package com.korsanhazinesi.domain.model

enum class Player {
    HUMAN,
    COMPUTER
}

enum class Side {
    LEFT,
    RIGHT
}

enum class OpponentMode(val label: String) {
    EASY("Kolay (Rastgele)"),
    MEDIUM("Orta (Açgözlü)"),
    HARD("Zor (Dinamik Programlama)")
}

data class MoveDecision(
    val chosenSide: Side,
    val boardSlice: List<Int>,
    val leftExpectedDiff: Int?,
    val rightExpectedDiff: Int?,
    val alternativeHint: String? = null,
    val dpSubTable: List<List<Int?>>? = null
)

data class MoveRecord(
    val turnNumber: Int,
    val player: Player,
    val side: Side,
    val gold: Int
)

data class LevelConfig(
    val level: Int,
    val chestCount: Int,
    val chests: List<Int>,
    val startingPlayer: Player
)