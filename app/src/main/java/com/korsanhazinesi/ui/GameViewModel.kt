package com.korsanhazinesi.ui

import androidx.lifecycle.viewModelScope
import com.korsanhazinesi.domain.DynamicProgrammingOpponent
import com.korsanhazinesi.domain.GreedyOpponent
import com.korsanhazinesi.domain.LevelGenerator
import com.korsanhazinesi.domain.OpponentStrategy
import com.korsanhazinesi.domain.RandomOpponent
import com.korsanhazinesi.domain.model.OpponentMode
import com.korsanhazinesi.domain.model.Player
import com.korsanhazinesi.domain.model.Side
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random
import com.korsanhazinesi.domain.model.MoveDecision
import com.korsanhazinesi.domain.model.MoveRecord
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.korsanhazinesi.data.ProgressRepository

class GameViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val levelGenerator = LevelGenerator()
    private val randomOpponent: OpponentStrategy = RandomOpponent()
    private val greedyOpponent: OpponentStrategy = GreedyOpponent()
    private val dpOpponent = DynamicProgrammingOpponent()
    private val progressRepository = ProgressRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private data class UndoSnapshot(
        val leftIndex: Int,
        val rightIndex: Int,
        val humanScore: Int,
        val computerScore: Int,
        val lastComputerDecision: MoveDecision?,
        val moveHistory: List<MoveRecord>
    )

    private var computerTurnJob: Job? = null
    private var dpPrepareJob: Job? = null
    private val undoStack = ArrayDeque<UndoSnapshot>()

    init {
        viewModelScope.launch {
            progressRepository.completedLevelKeys.collect { keys ->
                _uiState.update { it.copy(completedLevelKeys = keys) }
            }
        }
        startLevel(level = 1, mode = OpponentMode.HARD)
    }

    fun selectLevel(level: Int) {
        if (level !in 1..200) return
        startLevel(level = level, mode = _uiState.value.mode)
    }

    fun selectMode(mode: OpponentMode) {
        startLevel(level = _uiState.value.level, mode = mode)
    }

    fun restartLevel() {
        startLevel(level = _uiState.value.level, mode = _uiState.value.mode)
    }

    fun nextLevel() {
        val next = _uiState.value.level + 1
        if (next <= 200) {
            startLevel(level = next, mode = _uiState.value.mode)
        }
    }

    fun pickLeft() = makeHumanMove(Side.LEFT)

    fun pickRight() = makeHumanMove(Side.RIGHT)

    fun undoLastMove() {
        val snapshot = undoStack.removeLastOrNull() ?: return
        computerTurnJob?.cancel()
        _uiState.update {
            it.copy(
                leftIndex = snapshot.leftIndex,
                rightIndex = snapshot.rightIndex,
                humanScore = snapshot.humanScore,
                computerScore = snapshot.computerScore,
                currentTurn = Player.HUMAN,
                isComputerThinking = false,
                lastComputerDecision = snapshot.lastComputerDecision,
                isExplanationVisible = false,
                isGameOver = false,
                result = null,
                moveHistory = snapshot.moveHistory,
                canUndo = undoStack.isNotEmpty()
            )
        }
    }

    fun openExplanation() {
        if (_uiState.value.canShowExplanation) {
            _uiState.update { it.copy(isExplanationVisible = true) }
        }
    }

    fun closeExplanation() {
        _uiState.update { it.copy(isExplanationVisible = false) }
    }

    private fun startLevel(level: Int, mode: OpponentMode) {
        computerTurnJob?.cancel()
        dpPrepareJob?.cancel()
        undoStack.clear()

        val config = levelGenerator.generate(level)
        if (mode == OpponentMode.HARD) {
            dpPrepareJob = viewModelScope.launch(Dispatchers.Default) {
                dpOpponent.prepareLevel(config.chests)
            }
        }

        val currentCompleted = _uiState.value.completedLevelKeys
        _uiState.value = GameUiState(
            level = config.level,
            mode = mode,
            chests = config.chests,
            leftIndex = 0,
            rightIndex = config.chests.lastIndex,
            humanScore = 0,
            computerScore = 0,
            currentTurn = config.startingPlayer,
            startingPlayer = config.startingPlayer,
            isComputerThinking = false,
            lastComputerDecision = null,
            isExplanationVisible = false,
            isGameOver = false,
            result = null,
            completedLevelKeys = currentCompleted,
            canUndo = false
        )

        if (config.startingPlayer == Player.COMPUTER) {
            triggerComputerTurn()
        }
    }

    private fun makeHumanMove(side: Side) {
        val state = _uiState.value
        if (!state.canHumanPlay) return

        undoStack.addLast(
            UndoSnapshot(
                leftIndex = state.leftIndex,
                rightIndex = state.rightIndex,
                humanScore = state.humanScore,
                computerScore = state.computerScore,
                lastComputerDecision = state.lastComputerDecision,
                moveHistory = state.moveHistory
            )
        )

        val pickedGold = when (side) {
            Side.LEFT -> state.chests[state.leftIndex]
            Side.RIGHT -> state.chests[state.rightIndex]
        }

        val newLeft = if (side == Side.LEFT) state.leftIndex + 1 else state.leftIndex
        val newRight = if (side == Side.RIGHT) state.rightIndex - 1 else state.rightIndex
        val newHumanScore = state.humanScore + pickedGold
        val gameOver = newLeft > newRight
        val newRecord = MoveRecord(
            turnNumber = state.moveHistory.size + 1,
            player = Player.HUMAN,
            side = side,
            gold = pickedGold
        )

        _uiState.update {
            it.copy(
                leftIndex = newLeft,
                rightIndex = newRight,
                humanScore = newHumanScore,
                currentTurn = Player.COMPUTER,
                isGameOver = gameOver,
                moveHistory = it.moveHistory + newRecord,
                result = if (gameOver) computeResult(newHumanScore, state.computerScore) else null,
                canUndo = undoStack.isNotEmpty()
            )
        }

        if (gameOver) {
            if (computeResult(newHumanScore, state.computerScore) == GameResult.HUMAN_WIN) {
                viewModelScope.launch {
                    progressRepository.markLevelCompleted(state.level, state.mode)
                }
            }
        } else {
            triggerComputerTurn()
        }
    }

    private fun triggerComputerTurn() {
        computerTurnJob?.cancel()
        computerTurnJob = viewModelScope.launch {
            _uiState.update { it.copy(isComputerThinking = true) }
            delay(450L)

            val state = _uiState.value
            if (state.isGameOver || state.leftIndex > state.rightIndex) {
                _uiState.update { it.copy(isComputerThinking = false) }
                return@launch
            }

            val strategy = when (state.mode) {
                OpponentMode.EASY -> randomOpponent
                OpponentMode.MEDIUM -> greedyOpponent
                OpponentMode.HARD -> dpOpponent
            }

            val decision = withContext(Dispatchers.Default) {
                strategy.decideMove(
                    chests = state.chests,
                    left = state.leftIndex,
                    right = state.rightIndex,
                    rng = Random.Default
                )
            }

            val pickedGold = when (decision.chosenSide) {
                Side.LEFT -> state.chests[state.leftIndex]
                Side.RIGHT -> state.chests[state.rightIndex]
            }

            val newLeft = if (decision.chosenSide == Side.LEFT) state.leftIndex + 1 else state.leftIndex
            val newRight = if (decision.chosenSide == Side.RIGHT) state.rightIndex - 1 else state.rightIndex
            val newComputerScore = state.computerScore + pickedGold
            val gameOver = newLeft > newRight
            val newRecord = MoveRecord(
                turnNumber = state.moveHistory.size + 1,
                player = Player.COMPUTER,
                side = decision.chosenSide,
                gold = pickedGold
            )

            val finalResult = if (gameOver) computeResult(state.humanScore, newComputerScore) else null

            _uiState.update {
                it.copy(
                    leftIndex = newLeft,
                    rightIndex = newRight,
                    computerScore = newComputerScore,
                    currentTurn = Player.HUMAN,
                    isComputerThinking = false,
                    lastComputerDecision = decision,
                    isGameOver = gameOver,
                    moveHistory = it.moveHistory + newRecord,
                    result = finalResult
                )
            }

            if (finalResult == GameResult.HUMAN_WIN) {
                progressRepository.markLevelCompleted(state.level, state.mode)
            }
        }
    }

    private fun computeResult(humanScore: Int, computerScore: Int): GameResult {
        return when {
            humanScore > computerScore -> GameResult.HUMAN_WIN
            computerScore > humanScore -> GameResult.COMPUTER_WIN
            else -> GameResult.DRAW
        }
    }

    fun openHistory() {
        _uiState.update { it.copy(isHistoryVisible = true) }
    }

    fun closeHistory() {
        _uiState.update { it.copy(isHistoryVisible = false) }
    }
}