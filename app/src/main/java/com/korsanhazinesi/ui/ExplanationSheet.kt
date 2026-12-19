package com.korsanhazinesi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlin.math.abs
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korsanhazinesi.domain.model.MoveDecision
import com.korsanhazinesi.domain.model.Side
import com.korsanhazinesi.ui.components.TreasureChestIcon
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplanationSheet(
    decision: MoveDecision,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showDpTable by remember(decision) { mutableStateOf(false) }
    val leftGold = decision.boardSlice.firstOrNull()
    val rightGold = decision.boardSlice.lastOrNull()

    LaunchedEffect(decision) {
        if (decision.boardSlice.isNotEmpty()) {
            val targetIndex = when (decision.chosenSide) {
                Side.LEFT -> 0
                Side.RIGHT -> decision.boardSlice.lastIndex
            }
            listState.scrollToItem(targetIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Üst Başlık
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Neden bu sandık?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text("Kapat")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Karar anındaki dizi
            Text(
                text = "Karar anındaki dizi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (decision.boardSlice.size > 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.smoothJumpToEdge(
                                    targetIndex = 0,
                                    lastIndex = decision.boardSlice.lastIndex
                                )
                            }
                        }
                    ) {
                        Text("← Sol uca git")
                    }
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.smoothJumpToEdge(
                                    targetIndex = decision.boardSlice.lastIndex,
                                    lastIndex = decision.boardSlice.lastIndex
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
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(decision.boardSlice) { index, gold ->
                    val isChosen = (decision.chosenSide == Side.LEFT && index == 0) ||
                        (decision.chosenSide == Side.RIGHT && index == decision.boardSlice.lastIndex)

                    Card(
                        modifier = Modifier
                            .width(72.dp)
                            .height(88.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isChosen) 2.5.dp else 1.dp,
                            color = if (isChosen) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChosen) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TreasureChestIcon(
                                size = 28.dp,
                                isHighlighted = isChosen
                            )
                            Text(
                                text = gold.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Beklenen puan farkı
            Text(
                text = "Beklenen puan farkı",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            val isSingleChest = decision.boardSlice.size == 1

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isSingleChest) {
                        DiffRow(
                            label = "Son sandık (${leftGold ?: "-"})",
                            diff = decision.leftExpectedDiff,
                            isHighlighted = true
                        )
                    } else {
                        DiffRow(
                            label = "Sol uç (${leftGold ?: "-"})",
                            diff = decision.leftExpectedDiff,
                            isHighlighted = decision.chosenSide == Side.LEFT
                        )
                        HorizontalDivider()
                        DiffRow(
                            label = "Sağ uç (${rightGold ?: "-"})",
                            diff = decision.rightExpectedDiff,
                            isHighlighted = decision.chosenSide == Side.RIGHT
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Seçilen uç özeti
            val chosenText = when {
                isSingleChest -> "✓ Tek sandık kaldığı için doğrudan alındı."
                decision.chosenSide == Side.LEFT -> "✓ Sol uç seçildi."
                else -> "✓ Sağ uç seçildi."
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = chosenText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            decision.alternativeHint?.let { hint ->
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "💡 $hint",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val dpTable = decision.dpSubTable
            if (dpTable != null) {
                OutlinedButton(
                    onClick = { showDpTable = !showDpTable },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (showDpTable) {
                            "DP Tablosunu Gizle ▲"
                        } else {
                            "DP Tablosunu Göster (dp[l][r]) ▼"
                        },
                        fontWeight = FontWeight.Medium
                    )
                }

                AnimatedVisibility(visible = showDpTable) {
                    DpTableSection(
                        chests = decision.boardSlice,
                        table = dpTable
                    )
                }
            } else {
                Text(
                    text = "Not: DP tablosu görünümü 12 ve daha az sandık kaldığında açılır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DpTableSection(
    chests: List<Int>,
    table: List<List<Int?>>
) {
    val n = chests.size
    val cellWidth = 52.dp
    val cellHeight = 36.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Text(
            text = "dp[l][r] = [l..r] aralığında sırası gelenin en iyi puan farkı",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                // Sütun Başlıkları (r)
                Row {
                    DpCell(
                        text = "l \\ r",
                        width = cellWidth,
                        height = cellHeight,
                        isHeader = true
                    )
                    chests.forEachIndexed { colIndex, gold ->
                        DpCell(
                            text = "[$colIndex] $gold",
                            width = cellWidth,
                            height = cellHeight,
                            isHeader = true
                        )
                    }
                }

                // Satırlar (l)
                table.forEachIndexed { rowIndex, rowValues ->
                    Row {
                        DpCell(
                            text = "[$rowIndex] ${chests[rowIndex]}",
                            width = cellWidth,
                            height = cellHeight,
                            isHeader = true
                        )
                        rowValues.forEachIndexed { colIndex, value ->
                            val isRoot = rowIndex == 0 && colIndex == n - 1
                            val isSubChoice = n >= 2 && (
                                (rowIndex == 1 && colIndex == n - 1) ||
                                    (rowIndex == 0 && colIndex == n - 2)
                                )
                            val formatted = when {
                                value == null -> "—"
                                value > 0 -> "+$value"
                                else -> value.toString()
                            }
                            DpCell(
                                text = formatted,
                                width = cellWidth,
                                height = cellHeight,
                                isRoot = isRoot,
                                isSubChoice = isSubChoice,
                                isEmpty = value == null
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Vurgulu: dp[0][${n - 1}] mevcut durum" +
                if (n >= 2) ", dp[1][${n - 1}] ve dp[0][${n - 2}] iki seçimin alt problemleri." else ".",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DpCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    isHeader: Boolean = false,
    isRoot: Boolean = false,
    isSubChoice: Boolean = false,
    isEmpty: Boolean = false
) {
    val bgColor = when {
        isRoot -> MaterialTheme.colorScheme.primaryContainer
        isSubChoice -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        isHeader -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        isRoot -> MaterialTheme.colorScheme.onPrimaryContainer
        isSubChoice -> MaterialTheme.colorScheme.onSecondaryContainer
        isEmpty -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(bgColor)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (isHeader) 11.sp else 12.sp,
            fontWeight = if (isHeader || isRoot || isSubChoice) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private suspend fun LazyListState.smoothJumpToEdge(
    targetIndex: Int,
    lastIndex: Int
) {
    if (lastIndex < 0) return
    val clampedTarget = targetIndex.coerceIn(0, lastIndex)
    val current = firstVisibleItemIndex
    if (abs(clampedTarget - current) > 8) {
        val nearIndex = if (clampedTarget > current) {
            (clampedTarget - 5).coerceAtLeast(0)
        } else {
            (clampedTarget + 5).coerceAtMost(lastIndex)
        }
        scrollToItem(nearIndex)
    }
    animateScrollToItem(clampedTarget)
}

@Composable
private fun DiffRow(
    label: String,
    diff: Int?,
    isHighlighted: Boolean
) {
    val formattedDiff = when {
        diff == null -> "-"
        diff > 0 -> "+$diff"
        else -> diff.toString()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = formattedDiff,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}