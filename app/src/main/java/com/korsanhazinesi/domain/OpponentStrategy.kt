package com.korsanhazinesi.domain

import com.korsanhazinesi.domain.model.MoveDecision
import com.korsanhazinesi.domain.model.Side
import kotlin.random.Random

fun interface OpponentStrategy {
    fun decideMove(
        chests: List<Int>,
        left: Int,
        right: Int,
        rng: Random
    ): MoveDecision
}

class RandomOpponent : OpponentStrategy {
    override fun decideMove(
        chests: List<Int>,
        left: Int,
        right: Int,
        rng: Random
    ): MoveDecision {
        val slice = chests.subList(left, right + 1).toList()
        val chosen = if (rng.nextBoolean()) Side.LEFT else Side.RIGHT
        return MoveDecision(
            chosenSide = chosen,
            boardSlice = slice,
            leftExpectedDiff = null,
            rightExpectedDiff = null
        )
    }
}

class GreedyOpponent : OpponentStrategy {
    override fun decideMove(
        chests: List<Int>,
        left: Int,
        right: Int,
        rng: Random
    ): MoveDecision {
        val slice = chests.subList(left, right + 1).toList()
        val leftVal = chests[left]
        val rightVal = chests[right]
        val chosen = if (leftVal >= rightVal) Side.LEFT else Side.RIGHT
        return MoveDecision(
            chosenSide = chosen,
            boardSlice = slice,
            leftExpectedDiff = null,
            rightExpectedDiff = null
        )
    }
}

class DynamicProgrammingOpponent : OpponentStrategy {

    fun buildDpTable(chests: List<Int>): Array<IntArray> {
        val n = chests.size
        val dp = Array(n) { IntArray(n) }

        for (i in 0 until n) {
            dp[i][i] = chests[i]
        }

        for (len in 2..n) {
            for (l in 0..(n - len)) {
                val r = l + len - 1
                val pickLeftDiff = chests[l] - dp[l + 1][r]
                val pickRightDiff = chests[r] - dp[l][r - 1]
                dp[l][r] = maxOf(pickLeftDiff, pickRightDiff)
            }
        }

        return dp
    }

    override fun decideMove(
        chests: List<Int>,
        left: Int,
        right: Int,
        rng: Random
    ): MoveDecision {
        require(left in chests.indices && right in chests.indices && left <= right) {
            "Geçersiz aralık: left=$left, right=$right, size=${chests.size}"
        }

        val dp = buildDpTable(chests)
        val slice = chests.subList(left, right + 1).toList()

        val leftDiff = if (left + 1 <= right) {
            chests[left] - dp[left + 1][right]
        } else {
            chests[left]
        }

        val rightDiff = if (left <= right - 1) {
            chests[right] - dp[left][right - 1]
        } else {
            chests[right]
        }

        val chosen = if (leftDiff >= rightDiff) Side.LEFT else Side.RIGHT

        return MoveDecision(
            chosenSide = chosen,
            boardSlice = slice,
            leftExpectedDiff = leftDiff,
            rightExpectedDiff = rightDiff
        )
    }
}