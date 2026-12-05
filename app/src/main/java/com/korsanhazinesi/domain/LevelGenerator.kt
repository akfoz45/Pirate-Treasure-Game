package com.korsanhazinesi.domain

import com.korsanhazinesi.domain.model.LevelConfig
import com.korsanhazinesi.domain.model.Player
import kotlin.random.Random

class LevelGenerator {

    fun chestCountForLevel(level: Int): Int {
        require(level in 1..200) { "Bölüm numarası 1 ile 200 arasında olmalıdır: $level" }
        val rawCount = 4 + 2 * ((level - 1) / 2)
        return minOf(100, rawCount)
    }

    fun generate(level: Int): LevelConfig {
        val n = chestCountForLevel(level)
        val maxGold = 2 * n
        val rng = Random(seed = level * 1009 + 7)

        val chests = (1..maxGold)
            .shuffled(rng)
            .take(n)
            .shuffled(rng)

        val startingPlayer = if (rng.nextBoolean()) Player.HUMAN else Player.COMPUTER

        return LevelConfig(
            level = level,
            chestCount = n,
            chests = chests,
            startingPlayer = startingPlayer
        )
    }
}