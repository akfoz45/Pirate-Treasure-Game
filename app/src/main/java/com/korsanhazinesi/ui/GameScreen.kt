package com.korsanhazinesi.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlin.math.abs
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.korsanhazinesi.domain.model.OpponentMode
import com.korsanhazinesi.domain.model.Player
import com.korsanhazinesi.domain.model.Side
import com.korsanhazinesi.ui.components.TreasureChestIcon
import kotlinx.coroutines.launch

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Başlık, Geri Al ve Yeniden Başlat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Korsan Hazinesi",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = viewModel::undoLastMove,
                        enabled = state.canUndo,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("↶ Geri Al", fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = viewModel::restartLevel,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("↺ Yeniden", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bölüm ve Mod Seçicileri
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LevelSelector(
                    selectedLevel = state.level,
                    completedCount = state.completedCountInCurrentMode,
                    isLevelCompleted = { lvl -> state.isCompleted(lvl) },
                    onLevelSelected = viewModel::selectLevel,
                    modifier = Modifier.weight(1f)
                )
                ModeSelector(
                    selectedMode = state.mode,
                    onModeSelected = viewModel::selectMode,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Skor Kartları
            ScoreBoard(
                humanScore = state.humanScore,
                computerScore = state.computerScore,
                activePlayer = if (state.isGameOver) null else state.currentTurn
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Sıra / Sonuç Göstergesi
            StatusBanner(
                state = state,
                onRestart = viewModel::restartLevel,
                onNextLevel = viewModel::nextLevel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Kalan Sandık ve İlk Başlayan Bilgisi
            val starterLabel = if (state.startingPlayer == Player.HUMAN) "Oyuncu" else "Bilgisayar"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kalan sandık: ${state.remainingChests.size} / ${state.chests.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "İlk hamle: $starterLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Yatay Kaydırılabilir Sandık Şeridi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (state.remainingChests.isNotEmpty()) {
                    ChestRow(
                        chests = state.remainingChests,
                        resetKey = state.level to state.mode,
                        canHumanPlay = state.canHumanPlay,
                        onPickLeft = viewModel::pickLeft,
                        onPickRight = viewModel::pickRight
                    )
                } else {
                    Text(
                        text = "Tüm sandıklar toplandı!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sabit Sol / Sağ Seçim Butonları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val leftGold = state.remainingChests.firstOrNull()
                val rightGold = state.remainingChests.lastOrNull()

                Button(
                    onClick = viewModel::pickLeft,
                    enabled = state.canHumanPlay && leftGold != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (leftGold != null) "Solu al ($leftGold)" else "Solu al",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = viewModel::pickRight,
                    enabled = state.canHumanPlay && rightGold != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (rightGold != null) "Sağı al ($rightGold)" else "Sağı al",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::openExplanation,
                    enabled = state.canShowExplanation,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Neden bu sandık?", fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = viewModel::openHistory,
                    enabled = state.moveHistory.isNotEmpty(),
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Geçmiş (${state.moveHistory.size})")
                }
            }
        }
    }

    // Zor Mod DP Açıklama Ekranı
    if (state.isExplanationVisible) {
        state.lastComputerDecision?.let { decision ->
            ExplanationSheet(
                decision = decision,
                onDismiss = viewModel::closeExplanation
            )
        }
    }
    if (state.isHistoryVisible) {
        MoveHistorySheet(
            history = state.moveHistory,
            onDismiss = viewModel::closeHistory
        )
    }

}

@Composable
private fun LevelSelector(
    selectedLevel: Int,
    completedCount: Int,
    isLevelCompleted: (Int) -> Boolean,
    onLevelSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = modifier,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text("Bölüm $selectedLevel ▼")
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Column {
                    Text("Bölüm Seç (1 - 200)")
                    Text(
                        text = "Bu modda kazanılan: $completedCount / 200",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 50, 100, 200).forEach { lvl ->
                            OutlinedButton(
                                onClick = {
                                    showDialog = false
                                    onLevelSelected(lvl)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = lvl.toString(), fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.height(330.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(200) { index ->
                            val level = index + 1
                            val isSelected = level == selectedLevel
                            val isCompleted = isLevelCompleted(level)

                            OutlinedButton(
                                onClick = {
                                    showDialog = false
                                    onLevelSelected(level)
                                },
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isCompleted -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                            ) {
                                Text(
                                    text = if (isCompleted) "$level ✓" else level.toString(),
                                    fontWeight = if (isSelected || isCompleted) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Kapat")
                }
            }
        )
    }
}

@Composable
private fun ModeSelector(
    selectedMode: OpponentMode,
    onModeSelected: (OpponentMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val shortLabel = when (selectedMode) {
        OpponentMode.EASY -> "Kolay"
        OpponentMode.MEDIUM -> "Orta"
        OpponentMode.HARD -> "Zor"
    }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("$shortLabel ▼")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            OpponentMode.entries.forEach { mode ->
                DropdownMenuItem(
                    text = { Text(mode.label) },
                    onClick = {
                        expanded = false
                        onModeSelected(mode)
                    }
                )
            }
        }
    }
}

@Composable
private fun ScoreBoard(
    humanScore: Int,
    computerScore: Int,
    activePlayer: Player?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScoreCard(
            title = "Oyuncu",
            score = humanScore,
            isActive = activePlayer == Player.HUMAN,
            modifier = Modifier.weight(1f)
        )
        ScoreCard(
            title = "Bilgisayar",
            score = computerScore,
            isActive = activePlayer == Player.COMPUTER,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ScoreCard(
    title: String,
    score: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isActive) "● $title" else title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(
                targetState = score,
                transitionSpec = {
                    (slideInVertically { -it } + fadeIn()) togetherWith
                            (slideOutVertically { it } + fadeOut())
                },
                label = "score_anim"
            ) { animatedScore ->
                Text(
                    text = animatedScore.toString(),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(
    state: GameUiState,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit
) {
    val statusText = when {
        state.isGameOver -> when (state.result) {
            GameResult.HUMAN_WIN -> "Kazandınız!"
            GameResult.COMPUTER_WIN -> "Bilgisayar kazandı!"
            GameResult.DRAW -> "Oyun berabere!"
            null -> "Oyun bitti"
        }
        state.isComputerThinking || state.currentTurn == Player.COMPUTER -> "Bilgisayar düşünüyor..."
        else -> "Sıra sizde"
    }

    val lastMoveText = state.moveHistory.lastOrNull()?.let { last ->
        val actor = if (last.player == Player.HUMAN) "Siz" else "Bilgisayar"
        val side = if (last.side == Side.LEFT) "soldan" else "sağdan"
        "Son hamle: $actor $side ${last.gold} altın aldı"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            if (lastMoveText != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lastMoveText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }

            if (state.isGameOver) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onRestart) {
                        Text("Tekrar Oyna")
                    }
                    if (state.level < 200) {
                        Button(onClick = onNextLevel) {
                            Text("Sonraki Bölüm →")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChestRow(
    chests: List<Int>,
    resetKey: Any,
    canHumanPlay: Boolean,
    onPickLeft: () -> Unit,
    onPickRight: () -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(resetKey) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (chests.size > 6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.smoothJumpToItem(targetIndex = 0, lastIndex = chests.lastIndex)
                        }
                    }
                ) {
                    Text("← Sol uca git")
                }
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.smoothJumpToItem(
                                targetIndex = chests.lastIndex,
                                lastIndex = chests.lastIndex
                            )
                        }
                    }
                ) {
                    Text("Sağ uca git →")
                }
            }
        }

        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(
                items = chests,
                key = { _, gold -> gold }
            ) { index, gold ->
                val isLeftEdge = index == 0
                val isRightEdge = index == chests.lastIndex
                val isSelectable = isLeftEdge || isRightEdge

                ChestItem(
                    modifier = Modifier.animateItem(),
                    gold = gold,
                    isSelectable = isSelectable,
                    isClickable = isSelectable && canHumanPlay,
                    edgeLabel = when {
                        isLeftEdge && isRightEdge -> "SON"
                        isLeftEdge -> "SOL"
                        isRightEdge -> "SAĞ"
                        else -> null
                    },
                    onClick = {
                        when {
                            isLeftEdge -> onPickLeft()
                            isRightEdge -> onPickRight()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ChestItem(
    gold: Int,
    isSelectable: Boolean,
    isClickable: Boolean,
    edgeLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelectable) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    val containerColor = if (isSelectable) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = modifier
            .width(84.dp)
            .height(112.dp)
            .alpha(if (isSelectable) 1f else 0.55f)
            .clickable(enabled = isClickable, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isSelectable) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (edgeLabel != null) {
                Text(
                    text = edgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }

            TreasureChestIcon(
                size = 34.dp,
                isHighlighted = isSelectable
            )

            Text(
                text = gold.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private suspend fun LazyListState.smoothJumpToItem(
    targetIndex: Int,
    lastIndex: Int
) {
    if (lastIndex < 0) return
    val clampedTarget = targetIndex.coerceIn(0, lastIndex)
    val current = firstVisibleItemIndex
    val jumpThreshold = 8
    val approachOffset = 5

    if (abs(clampedTarget - current) > jumpThreshold) {
        val nearIndex = if (clampedTarget > current) {
            (clampedTarget - approachOffset).coerceAtLeast(0)
        } else {
            (clampedTarget + approachOffset).coerceAtMost(lastIndex)
        }
        scrollToItem(nearIndex)
    }
    animateScrollToItem(clampedTarget)
}