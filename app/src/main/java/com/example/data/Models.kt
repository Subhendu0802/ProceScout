package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Shopper",
    val plan: String = "free",
    val proWaitlistJoined: Boolean = false,
    val preferredBillingCycle: String = "annual",
    val showSponsoredDeals: Boolean = true,
    val amazonTag: String = "pricescout-20",
    val bestBuyTag: String = "",
    val walmartTag: String = "",
    val ebayTag: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val title: String = "",
    val category: String = "",
    val lowestStore: String = "",
    val currentPriceCents: Long = 0L,
    val targetPriceCents: Long = 0L,
    val originalPriceCents: Long = 0L,
    val alertsEnabled: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val savingsCents: Long get() = (originalPriceCents - currentPriceCents).coerceAtLeast(0L)
    val belowTarget: Boolean get() = currentPriceCents <= targetPriceCents
}

@Keep
@IgnoreExtraProperties
data class SavedComparison(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productName: String = "",
    val category: String = "",
    val lowestStore: String = "",
    val lowestPriceCents: Long = 0L,
    val highestPriceCents: Long = 0L,
    val storeCount: Long = 0L,
    val offersSummary: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val maxSavingsCents: Long get() = (highestPriceCents - lowestPriceCents).coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class AffiliateClick(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val storeName: String = "",
    val priceCents: Long = 0L,
    val commissionRatePct: Double = 0.0,
    val estimatedCommissionCents: Long = 0L,
    val sponsored: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class RetailerPlatform(
    val id: String,
    val name: String,
    val domain: String,
    val accentHex: Long,
    val commissionRatePct: Double,
    val shippingNote: String,
    val buildSearchUrl: (query: String, tag: String) -> String
)

data class CatalogOffer(
    val storeId: String,
    val storeName: String,
    val priceCents: Long,
    val shippingCents: Long,
    val couponCode: String? = null,
    val inStock: Boolean = true,
    val deliveryEta: String = "2–4 days",
    val sponsored: Boolean = false,
    val commissionRatePct: Double = 3.0
) {
    val landedPriceCents: Long get() = priceCents + shippingCents
}

data class PricePoint(
    val dayOffset: Int,
    val priceCents: Long
)

data class CatalogProduct(
    val id: String,
    val title: String,
    val brand: String,
    val category: String,
    val subtitle: String,
    val msrpCents: Long,
    val rating: Double,
    val reviewCount: Int,
    val offers: List<CatalogOffer>,
    val history90d: List<PricePoint>,
    val sponsored: Boolean = false
) {
    val lowestOffer: CatalogOffer
        get() = offers.filter { it.inStock }.minByOrNull { it.landedPriceCents }
            ?: offers.minBy { it.landedPriceCents }
    val highestLandedCents: Long get() = offers.maxOf { it.landedPriceCents }
    val spreadSavingsCents: Long get() = (highestLandedCents - lowestOffer.landedPriceCents).coerceAtLeast(0L)
    val dropPctVsMsrp: Int
        get() = if (msrpCents <= 0) 0 else (((msrpCents - lowestOffer.landedPriceCents) * 100.0) / msrpCents).toInt()
            .coerceAtLeast(0)
}

data class DraftOffer(
    val storeName: String,
    val priceText: String,
    val shippingText: String
)

fun formatCurrency(cents: Long): String {
    val dollars = cents / 100.0
    return String.format(Locale.US, "$%,.2f", dollars)
}

fun formatWholeCurrency(cents: Long): String {
    val dollars = cents / 100.0
    return String.format(Locale.US, "$%,.0f", dollars)
}

fun parsePriceToCents(raw: String): Long? {
    val cleaned = raw.trim().replace("$", "").replace(",", "")
    if (cleaned.isEmpty()) return null
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value < 0.0 || value > 1_000_000.0) return null
    return Math.round(value * 100.0)
}

fun sanitizeFirestoreId(raw: String): String {
    val cleaned = raw.lowercase(Locale.US)
        .replace(Regex("[^a-z0-9_\\-]+"), "_")
        .trim('_')
    return if (cleaned.isBlank()) "item_${System.currentTimeMillis()}" else cleaned.take(64)
}
