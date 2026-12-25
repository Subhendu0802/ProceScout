package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UiState
import com.example.data.WatchlistItem
import com.example.data.formatCurrency
import com.example.ui.components.MonoPriceText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary

@Composable
fun WatchlistScreen(
    watchlistState: UiState<List<WatchlistItem>>,
    onUpdateTarget: (WatchlistItem, Long, Boolean) -> Unit,
    onDeleteItem: (WatchlistItem) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingItem by remember { mutableStateOf<WatchlistItem?>(null) }
    val emptyPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_watchlist)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Watchlist & Alerts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Synced in real time to your Google account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (watchlistState) {
            UiState.Loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = watchlistState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            is UiState.Success -> {
                val items = watchlistState.data
                if (items.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_watchlist,
                                contentDescription = "Empty watchlist bell illustration",
                                placeholder = emptyPainter,
                                error = emptyPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(180.dp)
                                    .clip(RoundedCornerShape(28.dp))
                            )
                            Text(
                                text = stringResource(R.string.watchlist_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.watchlist_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onExploreCatalog,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_watchlist_explore_button")
                            ) {
                                Icon(Icons.Rounded.TrendingDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Browse Price Drops")
                            }
                        }
                    }
                } else {
                    val totalSavings = items.sumOf { it.savingsCents }
                    val activeAlerts = items.count { it.alertsEnabled }
                    val hits = items.count { it.belowTarget }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiCard(
                                label = "Total Savings",
                                value = formatCurrency(totalSavings),
                                accent = EmeraldPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                label = "Active Alerts",
                                value = "$activeAlerts",
                                accent = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(0.7f)
                            )
                            KpiCard(
                                label = "At Target",
                                value = "$hits",
                                accent = AmberGold,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    }

                    items(items, key = { it.id }) { item ->
                        WatchlistItemCard(
                            item = item,
                            onToggleAlert = { enabled ->
                                onUpdateTarget(item, item.targetPriceCents, enabled)
                            },
                            onEditTarget = { editingItem = item },
                            onDelete = { onDeleteItem(item) }
                        )
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        var sliderPrice by remember(item.id) {
            mutableFloatStateOf((item.targetPriceCents / 100f).coerceAtLeast(1f))
        }
        val maxVal = ((item.originalPriceCents.coerceAtLeast(item.currentPriceCents)) / 100f).coerceAtLeast(sliderPrice + 5f)
        val minVal = ((item.currentPriceCents * 0.5f) / 100f).coerceAtLeast(1f)

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Set Target Price") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Alert me below:", style = MaterialTheme.typography.bodySmall)
                        MonoPriceText(
                            text = formatCurrency((sliderPrice * 100).toLong()),
                            color = EmeraldPrimary,
                            fontSizeSp = 16
                        )
                    }
                    Slider(
                        value = sliderPrice.coerceIn(minVal, maxVal),
                        onValueChange = { sliderPrice = it },
                        valueRange = minVal..maxVal
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTarget(item, (sliderPrice * 100).toLong(), true)
                        editingItem = null
                    },
                    modifier = Modifier.testTag("confirm_target_price_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            MonoPriceText(
                text = value,
                color = accent,
                fontSizeSp = 17
            )
        }
    }
}

@Composable
private fun WatchlistItemCard(
    item: WatchlistItem,
    onToggleAlert: (Boolean) -> Unit,
    onEditTarget: () -> Unit,
    onDelete: () -> Unit
) {
    val diff = item.currentPriceCents - item.targetPriceCents
    val progress = if (item.originalPriceCents > item.targetPriceCents) {
        ((item.originalPriceCents - item.currentPriceCents).toFloat() /
            (item.originalPriceCents - item.targetPriceCents).toFloat()).coerceIn(0f, 1f)
    } else 1f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.belowTarget) 1.5.dp else 1.dp,
            color = if (item.belowTarget) EmeraldPrimary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.category} · Lowest at ${item.lowestStore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEditTarget,
                    modifier = Modifier.testTag("edit_target_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit target price",
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_watchlist_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove from watchlist",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Current", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MonoPriceText(
                        text = formatCurrency(item.currentPriceCents),
                        color = EmeraldPrimary,
                        fontSizeSp = 20
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Target", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MonoPriceText(
                        text = formatCurrency(item.targetPriceCents),
                        color = AmberGold,
                        fontSizeSp = 16
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = if (item.belowTarget) EmeraldPrimary else AmberGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (item.belowTarget) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (diff <= 0) "Target reached!" else "${formatCurrency(diff)} away from target",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (diff <= 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = item.alertsEnabled,
                    onCheckedChange = onToggleAlert,
                    modifier = Modifier.testTag("toggle_alert_${item.id}")
                )
            }
        }
    }
}
