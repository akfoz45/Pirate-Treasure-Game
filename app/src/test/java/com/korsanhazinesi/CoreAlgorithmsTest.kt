package com.korsanhazinesi

import com.korsanhazinesi.domain.DynamicProgrammingOpponent
import com.korsanhazinesi.domain.GreedyOpponent
import com.korsanhazinesi.domain.LevelGenerator
import com.korsanhazinesi.domain.model.Side
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class CoreAlgorithmsTest {

    @Test
    fun dp_controlExample_4_8_1_3_matchesExpectedDiffs() {
        val chests = listOf(4, 8, 1, 3)
        val dpOpponent = DynamicProgrammingOpponent()

        val decision = dpOpponent.decideMove(chests, left = 0, right = chests.lastIndex, rng = Random.Default)

        assertEquals(-2, decision.leftExpectedDiff)
        assertEquals(6, decision.rightExpectedDiff)
        assertEquals(Side.RIGHT, decision.chosenSide)
        assertEquals(listOf(4, 8, 1, 3), decision.boardSlice)
    }

    @Test
    fun greedy_picksLargerEndChest() {
        val chests = listOf(4, 8, 1, 3)
        val greedy = GreedyOpponent()

        val decision = greedy.decideMove(chests, left = 0, right = chests.lastIndex, rng = Random.Default)

        assertEquals(Side.LEFT, decision.chosenSide)
    }

    @Test
    fun levelGenerator_chestCountsAndDeterministicSeed() {
        val generator = LevelGenerator()

        assertEquals(4, generator.chestCountForLevel(1))
        assertEquals(4, generator.chestCountForLevel(2))
        assertEquals(6, generator.chestCountForLevel(3))
        assertEquals(98, generator.chestCountForLevel(95))
        assertEquals(100, generator.chestCountForLevel(97))
        assertEquals(100, generator.chestCountForLevel(200))

        val firstCall = generator.generate(12)
        val secondCall = generator.generate(12)
        assertEquals(firstCall.chests, secondCall.chests)
        assertEquals(firstCall.startingPlayer, secondCall.startingPlayer)
    }
}