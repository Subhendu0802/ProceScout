package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DraftOffer
import com.example.data.RetailerCatalog
import com.example.data.formatCurrency
import com.example.data.parsePriceToCents

@Composable
fun CustomComparisonDialog(
    onDismiss: () -> Unit,
    onSave: (productName: String, category: String, offers: List<Pair<String, Long>>, alsoWatch: Boolean) -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Audio") }
    var alsoWatch by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val draftOffers = remember {
        mutableStateListOf(
            DraftOffer("Amazon", "", "0"),
            DraftOffer("Best Buy", "", "0"),
            DraftOffer("Walmart", "", "0")
        )
    }

    val liveParsed = draftOffers.mapNotNull { offer ->
        val store = offer.storeName.trim()
        val base = parsePriceToCents(offer.priceText) ?: return@mapNotNull null
        val ship = parsePriceToCents(offer.shippingText) ?: 0L
        if (store.isEmpty()) null else store to (base + ship)
    }.sortedBy { it.second }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Compare Custom Product",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "We compute landed cost (price + shipping).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_comparison_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close comparison builder",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = productName,
                    onValueChange = {
                        productName = it
                        errorMsg = null
                    },
                    label = { Text("Product name") },
                    placeholder = { Text("e.g. Bose QuietComfort Ultra") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_product_name_input")
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RetailerCatalog.categories.drop(1).take(4).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                draftOffers.forEachIndexed { idx, draft ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.storeName,
                            onValueChange = { draftOffers[idx] = draft.copy(storeName = it) },
                            label = { Text("Store") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = draft.priceText,
                            onValueChange = {
                                draftOffers[idx] = draft.copy(priceText = it)
                                errorMsg = null
                            },
                            label = { Text("Price") },
                            placeholder = { Text("0.00") },
                            prefix = { Text("$") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_offer_price_$idx")
                        )
                        OutlinedTextField(
                            value = draft.shippingText,
                            onValueChange = { draftOffers[idx] = draft.copy(shippingText = it) },
                            label = { Text("Ship") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(0.75f)
                        )
                        if (draftOffers.size > 2) {
                            IconButton(
                                onClick = { draftOffers.removeAt(idx) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove store row",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (draftOffers.size < 6) {
                    OutlinedButton(
                        onClick = { draftOffers.add(DraftOffer("Target", "", "0")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_store_row_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add another platform")
                    }
                }

                if (liveParsed.isNotEmpty()) {
                    val winner = liveParsed.first()
                    val highest = liveParsed.last()
                    val spread = (highest.second - winner.second).coerceAtLeast(0L)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Lowest: ${winner.first}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (spread > 0) "Saves ${formatCurrency(spread)} vs ${highest.first}" else "Enter more stores to compare",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            MonoPriceText(
                                text = formatCurrency(winner.second),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSizeSp = 20
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = alsoWatch,
                        onCheckedChange = { alsoWatch = it },
                        modifier = Modifier.testTag("also_watch_checkbox")
                    )
                    Text(
                        text = "Also add winner to my Watchlist",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        when {
                            productName.isBlank() -> errorMsg = "Enter a product name first."
                            liveParsed.isEmpty() -> errorMsg = "Enter at least one store price."
                            else -> onSave(productName, selectedCategory, liveParsed, alsoWatch)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_comparison_button")
                ) {
                    Text("Save Comparison", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
