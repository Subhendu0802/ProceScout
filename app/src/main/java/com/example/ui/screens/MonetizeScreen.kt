package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AffiliateClick
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.formatCurrency
import com.example.ui.components.AdBannerSlotPreview
import com.example.ui.components.AffiliateDisclosureBar
import com.example.ui.components.MonoPriceText
import com.example.ui.components.StoreBreakdownBars
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldVibrant

@Composable
fun MonetizeScreen(
    userEmail: String?,
    profile: UserProfile?,
    clicksState: UiState<List<AffiliateClick>>,
    onSaveTags: (amazon: String, bestBuy: String, walmart: String, ebay: String) -> Unit,
    onToggleSponsored: (Boolean) -> Unit,
    onToggleProWaitlist: (joined: Boolean, cycle: String) -> Unit,
    onDeleteClick: (AffiliateClick) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amazonTag by remember { mutableStateOf(profile?.amazonTag ?: "pricescout-20") }
    var bestBuyTag by remember { mutableStateOf(profile?.bestBuyTag.orEmpty()) }
    var walmartTag by remember { mutableStateOf(profile?.walmartTag.orEmpty()) }
    var ebayTag by remember { mutableStateOf(profile?.ebayTag.orEmpty()) }
    var billingCycle by remember { mutableStateOf(profile?.preferredBillingCycle ?: "annual") }

    LaunchedEffect(profile?.amazonTag, profile?.bestBuyTag, profile?.walmartTag, profile?.ebayTag, profile?.preferredBillingCycle) {
        if (profile != null) {
            amazonTag = profile.amazonTag
            bestBuyTag = profile.bestBuyTag
            walmartTag = profile.walmartTag
            ebayTag = profile.ebayTag
            billingCycle = profile.preferredBillingCycle
        }
    }

    val clicks = (clicksState as? UiState.Success)?.data.orEmpty()
    val totalEstCommission = clicks.sumOf { it.estimatedCommissionCents }
    val storeCounts = remember(clicks) {
        clicks.groupingBy { it.storeName }.eachCount()
            .entries.sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    val proBannerPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_pro_banner)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monetize & Pro",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = userEmail ?: "Connected account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Sign out")
                }
            }
        }

        // Affiliate Revenue Analytics
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Affiliate Click Revenue",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Logged automatically on every outbound store tap.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Est. Commission", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                MonoPriceText(
                                    text = formatCurrency(totalEstCommission),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSizeSp = 22
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Outbound Clicks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                MonoPriceText(
                                    text = "${clicks.size}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSizeSp = 22
                                )
                            }
                        }
                    }

                    if (storeCounts.isNotEmpty()) {
                        StoreBreakdownBars(entries = storeCounts)
                    } else {
                        Text(
                            text = "Tap any retailer link in Compare or Catalog to track live partner clicks and estimated commission.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // PriceScout Pro Membership Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_pro_banner,
                    contentDescription = "PriceScout Pro abstract banner",
                    placeholder = proBannerPainter,
                    error = proBannerPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0F172A).copy(alpha = 0.92f),
                                    Color(0xFF0F172A).copy(alpha = 0.65f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "PriceScout Pro",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (billingCycle == "annual") "$39.99 / year (save 33%)" else "$4.99 / month",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldVibrant
                    )
                    Text(
                        text = "• Unlimited price alerts & 90-day history\n• Ad-free app & website\n• Export affiliate CSV reports",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = billingCycle == "monthly",
                            onClick = { billingCycle = "monthly" },
                            label = { Text("Monthly") }
                        )
                        FilterChip(
                            selected = billingCycle == "annual",
                            onClick = { billingCycle = "annual" },
                            label = { Text("Annual · -33%") }
                        )
                    }
                    val joined = profile?.proWaitlistJoined == true
                    Button(
                        onClick = { onToggleProWaitlist(!joined, billingCycle) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (joined) Color.White.copy(alpha = 0.16f) else EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pro_waitlist_button")
                    ) {
                        if (joined) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("On Pro Waitlist (Tap to Leave)")
                        } else {
                            Text("Join Pro Launch Waitlist")
                        }
                    }
                }
            }
        }

        // Affiliate Partner Tracking Tags (real editable tags synced to Firestore!)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Your Affiliate Partner IDs",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Every outbound link automatically appends your own tracking tags so commissions flow to you.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = amazonTag,
                        onValueChange = { amazonTag = it },
                        label = { Text("Amazon Associates tag") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amazon_tag_input")
                    )
                    OutlinedTextField(
                        value = bestBuyTag,
                        onValueChange = { bestBuyTag = it },
                        label = { Text("Best Buy Partner ref") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = walmartTag,
                        onValueChange = { walmartTag = it },
                        label = { Text("Walmart Creator ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ebayTag,
                        onValueChange = { ebayTag = it },
                        label = { Text("eBay Partner campaign ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onSaveTags(amazonTag, bestBuyTag, walmartTag, ebayTag) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_affiliate_tags_button")
                    ) {
                        Text("Save Tracking Tags")
                    }
                }
            }
        }

        // Sponsored Deals & Ad slot revenue settings
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sponsored Deal Placements",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Always clearly labeled \"Sponsored\" per FTC & Play policy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile?.showSponsoredDeals ?: true,
                            onCheckedChange = onToggleSponsored,
                            modifier = Modifier.testTag("toggle_sponsored_deals")
                        )
                    }
                    AdBannerSlotPreview()
                }
            }
        }

        // Companion Website Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Companion Website Included",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Responsive HTML/CSS/JS web app saved in /website/ready to deploy on Firebase Hosting or Vercel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent outbound click records
        if (clicks.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Tracked Clicks",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(clicks.size.coerceAtMost(8)) { idx ->
                val click = clicks[idx]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = click.productTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${click.storeName} · ${click.commissionRatePct}% est. rate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        MonoPriceText(
                            text = "+${formatCurrency(click.estimatedCommissionCents)}",
                            color = EmeraldPrimary,
                            fontSizeSp = 14
                        )
                        IconButton(onClick = { onDeleteClick(click) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete click entry",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            AffiliateDisclosureBar(text = stringResource(R.string.affiliate_disclosure))
        }
    }
}
