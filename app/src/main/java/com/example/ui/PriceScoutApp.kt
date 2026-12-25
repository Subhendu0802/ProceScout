package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.PriceScoutRepository
import com.example.data.RetailerCatalog
import com.example.data.UiState
import com.example.ui.components.CustomComparisonDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.MonetizeScreen
import com.example.ui.screens.ProductDetailSheet
import com.example.ui.screens.WatchlistScreen
import com.example.viewmodel.PriceScoutViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class PriceScoutTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    COMPARE(R.string.nav_compare, Icons.Rounded.CompareArrows, Icons.Outlined.CompareArrows, "nav_compare"),
    CATALOG(R.string.nav_catalog, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer, "nav_catalog"),
    WATCHLIST(R.string.nav_watchlist, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_watchlist"),
    MONETIZE(R.string.nav_revenue, Icons.Rounded.MonetizationOn, Icons.Outlined.MonetizationOn, "nav_monetize")
}

@Composable
fun PriceScoutAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedPriceScoutApp(
                currentUserId = user.uid,
                displayName = user.displayName ?: "Shopper",
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedPriceScoutApp(
    currentUserId: String,
    displayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PriceScoutViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PriceScoutViewModel(
                    repository = PriceScoutRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    var activeTab by remember { mutableStateOf(PriceScoutTab.COMPARE) }
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val watchlistState by viewModel.watchlistState.collectAsStateWithLifecycle()
    val comparisonsState by viewModel.comparisonsState.collectAsStateWithLifecycle()
    val clicksState by viewModel.clicksState.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
    val showComparisonDialog by viewModel.showComparisonDialog.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (activeTab != PriceScoutTab.COMPARE) {
        BackHandler { activeTab = PriceScoutTab.COMPARE }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (activeTab == PriceScoutTab.COMPARE || activeTab == PriceScoutTab.WATCHLIST) {
                    FloatingActionButton(
                        onClick = { viewModel.openComparisonDialog() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_comparison")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_custom_comparison)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        PriceScoutTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        PriceScoutTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                        when (activeTab) {
                            PriceScoutTab.COMPARE -> CompareScreen(
                                searchQuery = searchQuery,
                                profile = profile,
                                comparisonsState = comparisonsState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onOpenCustomBuilder = viewModel::openComparisonDialog,
                                onDeleteComparison = viewModel::removeComparison,
                                onPlatformClick = { platform, query ->
                                    viewModel.logOutboundClick(
                                        productId = "search_${platform.id}",
                                        productTitle = query,
                                        storeName = platform.name,
                                        priceCents = 0L,
                                        commissionRatePct = platform.commissionRatePct,
                                        sponsored = false
                                    )
                                },
                                onBrowseCatalog = { activeTab = PriceScoutTab.CATALOG }
                            )

                            PriceScoutTab.CATALOG -> CatalogScreen(
                                products = viewModel.filteredCatalog(
                                    showSponsored = profile?.showSponsoredDeals ?: true
                                ),
                                selectedCategory = selectedCategory,
                                sortMode = sortMode,
                                profile = profile,
                                onCategorySelected = viewModel::selectCategory,
                                onSortModeSelected = viewModel::selectSortMode,
                                onProductClick = viewModel::openProductDetail,
                                onOfferClick = { product, offer ->
                                    viewModel.logOutboundClick(
                                        productId = product.id,
                                        productTitle = product.title,
                                        storeName = offer.storeName,
                                        priceCents = offer.landedPriceCents,
                                        commissionRatePct = offer.commissionRatePct,
                                        sponsored = offer.sponsored || product.sponsored
                                    )
                                }
                            )

                            PriceScoutTab.WATCHLIST -> WatchlistScreen(
                                watchlistState = watchlistState,
                                onUpdateTarget = viewModel::updateWatchlistTarget,
                                onDeleteItem = viewModel::removeWatchlistItem,
                                onExploreCatalog = { activeTab = PriceScoutTab.CATALOG }
                            )

                            PriceScoutTab.MONETIZE -> MonetizeScreen(
                                userEmail = userEmail,
                                profile = profile,
                                clicksState = clicksState,
                                onSaveTags = viewModel::saveAffiliateTags,
                                onToggleSponsored = viewModel::toggleSponsoredDeals,
                                onToggleProWaitlist = viewModel::toggleProWaitlist,
                                onDeleteClick = viewModel::deleteClickRecord,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            profile = profile,
            onDismiss = viewModel::closeProductDetail,
            onSaveToWatchlist = { prod, target ->
                viewModel.saveToWatchlist(prod, target)
                viewModel.closeProductDetail()
            },
            onOfferClick = { prod, offer ->
                viewModel.logOutboundClick(
                    productId = prod.id,
                    productTitle = prod.title,
                    storeName = offer.storeName,
                    priceCents = offer.landedPriceCents,
                    commissionRatePct = RetailerCatalog.commissionRateForStore(offer.storeName),
                    sponsored = offer.sponsored || prod.sponsored
                )
            }
        )
    }

    if (showComparisonDialog) {
        CustomComparisonDialog(
            onDismiss = viewModel::closeComparisonDialog,
            onSave = viewModel::saveCustomComparison
        )
    }
}
