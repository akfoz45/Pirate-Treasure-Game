package com.korsanhazinesi

import com.korsanhazinesi.domain.DynamicProgrammingOpponent
import com.korsanhazinesi.domain.GreedyOpponent
import com.korsanhazinesi.domain.LevelGenerator
import com.korsanhazinesi.domain.RandomOpponent
import com.korsanhazinesi.domain.model.Side
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

        val table = decision.dpSubTable!!
        assertEquals(4, table.size)
        assertEquals(6, table[0][3])
        assertEquals(6, table[1][3])
        assertEquals(-3, table[0][2])
        assertEquals(null, table[2][1])
    }

    @Test
    fun greedy_picksLargerEndChest() {
        val chests = listOf(4, 8, 1, 3)
        val greedy = GreedyOpponent()

        val decision = greedy.decideMove(chests, left = 0, right = chests.lastIndex, rng = Random.Default)

        assertEquals(Side.LEFT, decision.chosenSide)
    }

    @Test
    fun dp_singleChestRemaining_handlesEdgeCase() {
        val chests = listOf(4, 8, 1, 3)
        val dpOpponent = DynamicProgrammingOpponent()

        val decision = dpOpponent.decideMove(chests, left = 2, right = 2, rng = Random.Default)

        assertEquals(listOf(1), decision.boardSlice)
        assertEquals(1, decision.leftExpectedDiff)
        assertEquals(1, decision.rightExpectedDiff)
    }

    @Test
    fun all200Levels_followChestCountUniquenessAndRangeRules() {
        val generator = LevelGenerator()

        for (level in 1..200) {
            val config = generator.generate(level)
            val expectedCount = minOf(100, 4 + 2 * ((level - 1) / 2))

            assertEquals("Level $level sandık sayısı hatalı", expectedCount, config.chestCount)
            assertEquals("Level $level liste boyutu hatalı", expectedCount, config.chests.size)
            assertEquals("Level $level benzersiz değil", expectedCount, config.chests.toSet().size)
            assertTrue(
                "Level $level değer aralığı [1, ${2 * expectedCount}] dışında",
                config.chests.all { it in 1..(2 * expectedCount) }
            )

            // Deterministik üretim kontrolü
            val secondCall = generator.generate(level)
            assertEquals(config.chests, secondCall.chests)
            assertEquals(config.startingPlayer, secondCall.startingPlayer)
        }
    }

    @Test
    fun dp_level200_100Chests_runsFastAndReturnsValidDecision() {
        val generator = LevelGenerator()
        val dpOpponent = DynamicProgrammingOpponent()
        val level200 = generator.generate(200)

        val startMs = System.currentTimeMillis()
        val decision = dpOpponent.decideMove(
            chests = level200.chests,
            left = 0,
            right = level200.chests.lastIndex,
            rng = Random.Default
        )
        val elapsedMs = System.currentTimeMillis() - startMs

        assertEquals(100, decision.boardSlice.size)
        assertTrue("100 sandıkta DP 500ms altında çalışmalı, süre: ${elapsedMs}ms", elapsedMs < 500)
    }

    @Test
    fun randomOpponent_returnsValidSide() {
        val randomOpponent = RandomOpponent()
        val decision = randomOpponent.decideMove(listOf(5, 10), 0, 1, Random(42))
        assertTrue(decision.chosenSide == Side.LEFT || decision.chosenSide == Side.RIGHT)
    }
}