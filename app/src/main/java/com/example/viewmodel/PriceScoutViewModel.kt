package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AffiliateClick
import com.example.data.CatalogProduct
import com.example.data.PriceScoutRepository
import com.example.data.RetailerCatalog
import com.example.data.SavedComparison
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WatchlistItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CatalogSortMode(val label: String) {
    BIGGEST_DROP("Biggest drop"),
    LOWEST_PRICE("Lowest price"),
    BIGGEST_SPREAD("Best savings")
}

class PriceScoutViewModel(
    private val repository: PriceScoutRepository,
    private val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortMode = MutableStateFlow(CatalogSortMode.BIGGEST_DROP)
    val sortMode: StateFlow<CatalogSortMode> = _sortMode.asStateFlow()

    private val _selectedProduct = MutableStateFlow<CatalogProduct?>(null)
    val selectedProduct: StateFlow<CatalogProduct?> = _selectedProduct.asStateFlow()

    private val _showComparisonDialog = MutableStateFlow(false)
    val showComparisonDialog: StateFlow<Boolean> = _showComparisonDialog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = error.findFirestoreError()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Profile observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val watchlistState: StateFlow<UiState<List<WatchlistItem>>> = repository.observeWatchlist(currentUserId)
        .map<List<WatchlistItem>, UiState<List<WatchlistItem>>> { items ->
            UiState.Success(items.sortedByDescending { it.updatedAt?.seconds ?: 0L })
        }
        .catch { error ->
            val fsError = error.findFirestoreError()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Watchlist observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load watchlist"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val comparisonsState: StateFlow<UiState<List<SavedComparison>>> = repository.observeComparisons(currentUserId)
        .map<List<SavedComparison>, UiState<List<SavedComparison>>> { items ->
            UiState.Success(items.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { error ->
            val fsError = error.findFirestoreError()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Comparisons observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load comparisons"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val clicksState: StateFlow<UiState<List<AffiliateClick>>> = repository.observeAffiliateClicks(currentUserId)
        .map<List<AffiliateClick>, UiState<List<AffiliateClick>>> { items ->
            UiState.Success(items.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { error ->
            val fsError = error.findFirestoreError()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Affiliate clicks observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load click analytics"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureProfile(initialDisplayName)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectSortMode(mode: CatalogSortMode) {
        _sortMode.value = mode
    }

    fun openProductDetail(product: CatalogProduct) {
        _selectedProduct.value = product
    }

    fun closeProductDetail() {
        _selectedProduct.value = null
    }

    fun openComparisonDialog() {
        _showComparisonDialog.value = true
    }

    fun closeComparisonDialog() {
        _showComparisonDialog.value = false
    }

    fun filteredCatalog(showSponsored: Boolean): List<CatalogProduct> {
        val cat = _selectedCategory.value
        val q = _searchQuery.value.trim().lowercase()
        val base = RetailerCatalog.referenceProducts.filter { product ->
            val catMatch = cat == "All" || product.category.equals(cat, ignoreCase = true)
            val sponsoredMatch = showSponsored || !product.sponsored
            val queryMatch = q.isEmpty() ||
                product.title.lowercase().contains(q) ||
                product.brand.lowercase().contains(q) ||
                product.category.lowercase().contains(q)
            catMatch && sponsoredMatch && queryMatch
        }
        return when (_sortMode.value) {
            CatalogSortMode.BIGGEST_DROP -> base.sortedByDescending { it.dropPctVsMsrp }
            CatalogSortMode.LOWEST_PRICE -> base.sortedBy { it.lowestOffer.landedPriceCents }
            CatalogSortMode.BIGGEST_SPREAD -> base.sortedByDescending { it.spreadSavingsCents }
        }
    }

    fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun saveToWatchlist(product: CatalogProduct, targetPriceCents: Long) {
        viewModelScope.launch {
            val result = repository.upsertWatchlistItem(
                productId = product.id,
                title = product.title,
                category = product.category,
                lowestStore = product.lowestOffer.storeName,
                currentPriceCents = product.lowestOffer.landedPriceCents,
                targetPriceCents = targetPriceCents,
                originalPriceCents = product.msrpCents
            )
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Saved ${product.title} to watchlist")
            } else {
                _snackbarEvents.tryEmit("Could not save to watchlist")
            }
        }
    }

    fun saveCustomToWatchlist(
        title: String,
        category: String,
        lowestStore: String,
        lowestPriceCents: Long,
        highestPriceCents: Long
    ) {
        viewModelScope.launch {
            val target = (lowestPriceCents * 0.92).toLong().coerceAtLeast(0L)
            val result = repository.upsertWatchlistItem(
                productId = "custom_${title}",
                title = title,
                category = category,
                lowestStore = lowestStore,
                currentPriceCents = lowestPriceCents,
                targetPriceCents = target,
                originalPriceCents = highestPriceCents,
                notes = "Added from custom comparison"
            )
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Added $title to watchlist")
            }
        }
    }

    fun updateWatchlistTarget(item: WatchlistItem, targetPriceCents: Long, alertsEnabled: Boolean) {
        viewModelScope.launch {
            val result = repository.updateWatchlistTarget(item.id, targetPriceCents, alertsEnabled)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Updated alert settings for ${item.title}")
            } else {
                _snackbarEvents.tryEmit("Failed to update alert")
            }
        }
    }

    fun removeWatchlistItem(item: WatchlistItem) {
        viewModelScope.launch {
            val result = repository.deleteWatchlistItem(item.id)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Removed ${item.title}")
            } else {
                _snackbarEvents.tryEmit("Failed to remove item")
            }
        }
    }

    fun saveCustomComparison(
        productName: String,
        category: String,
        offers: List<Pair<String, Long>>,
        alsoWatch: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.saveComparison(productName, category, offers)
            if (result.isSuccess) {
                if (alsoWatch) {
                    val sorted = offers.sortedBy { it.second }
                    val low = sorted.first()
                    val high = sorted.last()
                    repository.upsertWatchlistItem(
                        productId = "custom_$productName",
                        title = productName,
                        category = category,
                        lowestStore = low.first,
                        currentPriceCents = low.second,
                        targetPriceCents = (low.second * 0.92).toLong(),
                        originalPriceCents = high.second
                    )
                }
                _showComparisonDialog.value = false
                _snackbarEvents.tryEmit("Saved comparison for $productName")
            } else {
                _snackbarEvents.tryEmit("Please enter valid product and store prices")
            }
        }
    }

    fun removeComparison(comparison: SavedComparison) {
        viewModelScope.launch {
            val result = repository.deleteComparison(comparison.id)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Deleted comparison")
            }
        }
    }

    fun logOutboundClick(
        productId: String,
        productTitle: String,
        storeName: String,
        priceCents: Long,
        commissionRatePct: Double,
        sponsored: Boolean
    ) {
        viewModelScope.launch {
            repository.recordAffiliateClick(
                productId = productId,
                productTitle = productTitle,
                storeName = storeName,
                priceCents = priceCents,
                commissionRatePct = commissionRatePct,
                sponsored = sponsored
            )
        }
    }

    fun deleteClickRecord(click: AffiliateClick) {
        viewModelScope.launch {
            repository.deleteAffiliateClick(click.id)
        }
    }

    fun saveAffiliateTags(amazon: String, bestBuy: String, walmart: String, ebay: String) {
        viewModelScope.launch {
            val result = repository.updateAffiliateTags(amazon, bestBuy, walmart, ebay)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Affiliate tracking tags synced to cloud")
            } else {
                _snackbarEvents.tryEmit("Could not save tags")
            }
        }
    }

    fun toggleSponsoredDeals(show: Boolean) {
        viewModelScope.launch {
            val result = repository.updateSponsoredPreference(show)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit(
                    if (show) "Sponsored deals visible (labeled)" else "Sponsored deals hidden"
                )
            }
        }
    }

    fun toggleProWaitlist(joined: Boolean, billingCycle: String) {
        viewModelScope.launch {
            val result = repository.setProWaitlist(joined, billingCycle)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit(
                    if (joined) "Joined PriceScout Pro waitlist ($billingCycle)" else "Removed from Pro waitlist"
                )
            } else {
                _snackbarEvents.tryEmit("Could not update Pro status")
            }
        }
    }

    private fun Throwable.findFirestoreError(): FirebaseFirestoreException? =
        generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "PriceScoutVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
