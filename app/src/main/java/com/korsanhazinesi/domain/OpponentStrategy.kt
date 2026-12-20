package com.korsanhazinesi.domain

import com.korsanhazinesi.domain.model.MoveDecision
import com.korsanhazinesi.domain.model.Side
import kotlin.random.Random

// Strategy Design Pattern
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


//Tabulation (Bottom-Up)
class DynamicProgrammingOpponent : OpponentStrategy {

    private var cachedChests: List<Int>? = null
    private var cachedDpTable: Array<IntArray>? = null

    @Synchronized
    fun prepareLevel(chests: List<Int>) {
        if (cachedChests != chests) {
            cachedChests = chests.toList()
            cachedDpTable = buildDpTable(chests)
        }
    }

    fun buildDpTable(chests: List<Int>): Array<IntArray> {
        val n = chests.size
        val dp = Array(n) { IntArray(n) }

        for (i in 0 until n) {
            dp[i][i] = chests[i]
        }

        for (len in 2..n) {
            for (l in 0..(n - len)) {
                val r = l + len - 1

                //dp[l][r] = max(chests[l] - dp[l+1][r], chests[r] - dp[l][r-1])
                val pickLeftDiff = chests[l] - dp[l + 1][r]
                val pickRightDiff = chests[r] - dp[l][r - 1]
                dp[l][r] = maxOf(pickLeftDiff, pickRightDiff)
            }
        }

        return dp
    }

    @Synchronized
    override fun decideMove(
        chests: List<Int>,
        left: Int,
        right: Int,
        rng: Random
    ): MoveDecision {
        require(left in chests.indices && right in chests.indices && left <= right) {
            "Geçersiz aralık: left=$left, right=$right, size=${chests.size}"
        }

        prepareLevel(chests)
        val dp = cachedDpTable!!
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
        val hint = buildAlternativeHint(chests, dp, left, right, chosen)
        val subTable = extractDpSubTable(dp, left, right)

        return MoveDecision(
            chosenSide = chosen,
            boardSlice = slice,
            leftExpectedDiff = leftDiff,
            rightExpectedDiff = rightDiff,
            alternativeHint = hint,
            dpSubTable = subTable
        )
    }

    private fun extractDpSubTable(
        dp: Array<IntArray>,
        left: Int,
        right: Int,
        maxSize: Int = MAX_VISIBLE_DP_TABLE_SIZE
    ): List<List<Int?>>? {
        val len = right - left + 1
        if (len > maxSize) return null
        return List(len) { i ->
            List(len) { j ->
                if (i <= j) dp[left + i][left + j] else null
            }
        }
    }

    companion object {
        const val MAX_VISIBLE_DP_TABLE_SIZE = 12
    }

    private fun buildAlternativeHint(
        chests: List<Int>,
        dp: Array<IntArray>,
        left: Int,
        right: Int,
        chosen: Side
    ): String? {
        if (left >= right) return null

        val unchosenSide = if (chosen == Side.LEFT) Side.RIGHT else Side.LEFT
        val unchosenGold = if (unchosenSide == Side.LEFT) chests[left] else chests[right]
        val nextLeft = if (unchosenSide == Side.LEFT) left + 1 else left
        val nextRight = if (unchosenSide == Side.RIGHT) right - 1 else right

        val opponentBestGold = if (nextLeft == nextRight) {
            chests[nextLeft]
        } else {
            val oppLeftScore = chests[nextLeft] - dp[nextLeft + 1][nextRight]
            val oppRightScore = chests[nextRight] - dp[nextLeft][nextRight - 1]
            if (oppLeftScore >= oppRightScore) chests[nextLeft] else chests[nextRight]
        }

        val sideLabel = if (unchosenSide == Side.LEFT) "Sol uç" else "Sağ uç"
        return "$sideLabel ($unchosenGold) seçilseydi oyuncu bir sonraki turda $opponentBestGold altınlık sandığı alacaktı."
    }
}