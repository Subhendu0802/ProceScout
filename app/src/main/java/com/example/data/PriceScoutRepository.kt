package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

class PriceScoutRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = error.findFirestoreError()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = userDoc(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Shopper" }.take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "plan" to "free",
                    "proWaitlistJoined" to false,
                    "preferredBillingCycle" to "annual",
                    "showSponsoredDeals" to true,
                    "amazonTag" to "pricescout-20",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAffiliateTags(
        amazonTag: String,
        bestBuyTag: String,
        walmartTag: String,
        ebayTag: String
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "amazonTag" to amazonTag.trim().take(64),
                "bestBuyTag" to bestBuyTag.trim().take(64),
                "walmartTag" to walmartTag.trim().take(64),
                "ebayTag" to ebayTag.trim().take(64),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSponsoredPreference(showSponsored: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            userDoc(uid).update(
                mapOf(
                    "showSponsoredDeals" to showSponsored,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setProWaitlist(joined: Boolean, billingCycle: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeCycle = if (billingCycle == "monthly") "monthly" else "annual"
            userDoc(uid).update(
                mapOf(
                    "proWaitlistJoined" to joined,
                    "preferredBillingCycle" to safeCycle,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> = flow {
        val path = "users/$userId/watchlist"
        emitAll(
            userDoc(userId).collection("watchlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = error.findFirestoreError()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertWatchlistItem(
        productId: String,
        title: String,
        category: String,
        lowestStore: String,
        currentPriceCents: Long,
        targetPriceCents: Long,
        originalPriceCents: Long,
        notes: String = ""
    ): Result<Unit> {
        val safeId = sanitizeFirestoreId(productId)
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/watchlist/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("watchlist").document(safeId)
            val existing = docRef.get().await()
            val clampedCurrent = currentPriceCents.coerceIn(0L, 100_000_000L)
            val clampedTarget = targetPriceCents.coerceIn(0L, 100_000_000L)
            val clampedOriginal = originalPriceCents.coerceIn(clampedCurrent, 100_000_000L)
            val safeTitle = title.trim().ifBlank { "Tracked Product" }.take(120)
            val safeCategory = category.trim().ifBlank { "General" }.take(40)
            val safeStore = lowestStore.trim().ifBlank { "Store" }.take(40)
            val safeNotes = notes.trim().take(240)

            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "title" to safeTitle,
                    "category" to safeCategory,
                    "lowestStore" to safeStore,
                    "currentPriceCents" to clampedCurrent,
                    "targetPriceCents" to clampedTarget,
                    "originalPriceCents" to clampedOriginal,
                    "alertsEnabled" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeNotes.isNotEmpty()) {
                    updateMap["notes"] = safeNotes
                }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "productId" to safeId.take(80),
                    "title" to safeTitle,
                    "category" to safeCategory,
                    "lowestStore" to safeStore,
                    "currentPriceCents" to clampedCurrent,
                    "targetPriceCents" to clampedTarget,
                    "originalPriceCents" to clampedOriginal,
                    "alertsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeNotes.isNotEmpty()) {
                    createMap["notes"] = safeNotes
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWatchlistTarget(itemId: String, targetPriceCents: Long, alertsEnabled: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/watchlist/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Watchlist item ID required" }
            userDoc(uid).collection("watchlist").document(itemId)
                .update(
                    mapOf(
                        "targetPriceCents" to targetPriceCents.coerceIn(0L, 100_000_000L),
                        "alertsEnabled" to alertsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWatchlistItem(itemId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/watchlist/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Watchlist item ID required" }
            userDoc(uid).collection("watchlist").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeComparisons(userId: String): Flow<List<SavedComparison>> = flow {
        val path = "users/$userId/comparisons"
        emitAll(
            userDoc(userId).collection("comparisons")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedComparison::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = error.findFirestoreError()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveComparison(
        productName: String,
        category: String,
        offers: List<Pair<String, Long>>
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/comparisons"
        return try {
            val uid = requireUserId()
            val validOffers = offers
                .map { (store, price) -> store.trim().take(40) to price.coerceIn(0L, 100_000_000L) }
                .filter { it.first.isNotBlank() }
                .sortedBy { it.second }
                .take(10)
            require(validOffers.isNotEmpty()) { "At least one store offer is required." }

            val lowest = validOffers.first()
            val highest = validOffers.last()
            val summary = validOffers.map { (store, price) -> "$store|${formatCurrency(price)}" }

            val payload = mapOf(
                "userId" to uid,
                "productName" to productName.trim().ifBlank { "Custom Product" }.take(120),
                "category" to category.trim().ifBlank { "General" }.take(40),
                "lowestStore" to lowest.first,
                "lowestPriceCents" to lowest.second,
                "highestPriceCents" to highest.second.coerceAtLeast(lowest.second),
                "storeCount" to validOffers.size.toLong(),
                "offersSummary" to summary,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("comparisons").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComparison(comparisonId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/comparisons/$comparisonId"
        return try {
            val uid = requireUserId()
            require(comparisonId.isNotBlank()) { "Comparison ID required" }
            userDoc(uid).collection("comparisons").document(comparisonId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAffiliateClicks(userId: String): Flow<List<AffiliateClick>> = flow {
        val path = "users/$userId/affiliateClicks"
        emitAll(
            userDoc(userId).collection("affiliateClicks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AffiliateClick::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = error.findFirestoreError()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordAffiliateClick(
        productId: String,
        productTitle: String,
        storeName: String,
        priceCents: Long,
        commissionRatePct: Double,
        sponsored: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/affiliateClicks"
        return try {
            val uid = requireUserId()
            val clampedPrice = priceCents.coerceIn(0L, 100_000_000L)
            val clampedRate = commissionRatePct.coerceIn(0.0, 30.0)
            val estCommission = (clampedPrice * (clampedRate / 100.0)).roundToLong().coerceIn(0L, 10_000_000L)
            val payload = mapOf(
                "userId" to uid,
                "productId" to sanitizeFirestoreId(productId).take(80),
                "productTitle" to productTitle.trim().ifBlank { "Search" }.take(120),
                "storeName" to storeName.trim().ifBlank { "Store" }.take(40),
                "priceCents" to clampedPrice,
                "commissionRatePct" to clampedRate,
                "estimatedCommissionCents" to estCommission,
                "sponsored" to sponsored,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("affiliateClicks").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAffiliateClick(clickId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/affiliateClicks/$clickId"
        return try {
            val uid = requireUserId()
            userDoc(uid).collection("affiliateClicks").document(clickId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun Throwable.findFirestoreError(): FirebaseFirestoreException? =
        generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
