package com.korsanhazinesi.ui

import com.korsanhazinesi.domain.model.MoveDecision
import com.korsanhazinesi.domain.model.OpponentMode
import com.korsanhazinesi.domain.model.Player
import com.korsanhazinesi.domain.model.MoveRecord

enum class GameResult {
    HUMAN_WIN,
    COMPUTER_WIN,
    DRAW
}

data class GameUiState(
    val level: Int = 1,
    val mode: OpponentMode = OpponentMode.HARD,
    val chests: List<Int> = emptyList(),
    val leftIndex: Int = 0,
    val rightIndex: Int = -1,
    val humanScore: Int = 0,
    val computerScore: Int = 0,
    val currentTurn: Player = Player.HUMAN,
    val startingPlayer: Player = Player.HUMAN,
    val isComputerThinking: Boolean = false,
    val lastComputerDecision: MoveDecision? = null,
    val isExplanationVisible: Boolean = false,
    val isGameOver: Boolean = false,
    val result: GameResult? = null,
    val moveHistory: List<MoveRecord> = emptyList(),
    val isHistoryVisible: Boolean = false,
    val completedLevelKeys: Set<String> = emptySet(),
    val canUndo: Boolean = false,
) {
    val remainingChests: List<Int>
        get() = if (leftIndex in chests.indices && rightIndex in chests.indices && leftIndex <= rightIndex) {
            chests.subList(leftIndex, rightIndex + 1)
        } else {
            emptyList()
        }

    val canHumanPlay: Boolean
        get() = !isGameOver && currentTurn == Player.HUMAN && !isComputerThinking

    val canShowExplanation: Boolean
        get() = mode == OpponentMode.HARD && lastComputerDecision != null

    fun isCompleted(targetLevel: Int, targetMode: OpponentMode = mode): Boolean {
        return "${targetLevel}_${targetMode.name}" in completedLevelKeys
    }

    val completedCountInCurrentMode: Int
        get() = completedLevelKeys.count { it.endsWith("_${mode.name}") }
}