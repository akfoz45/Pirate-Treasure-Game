package com.korsanhazinesi.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
                            coroutineScope.launch { listState.animateScrollToItem(0) }
                        }
                    ) {
                        Text("← Sol uca git")
                    }
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(decision.boardSlice.lastIndex)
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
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

            Spacer(modifier = Modifier.height(16.dp))

            // Seçilen uç özeti
            val chosenText = when (decision.chosenSide) {
                Side.LEFT -> "✓ Sol uç seçildi."
                Side.RIGHT -> "✓ Sağ uç seçildi."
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
        }
    }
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