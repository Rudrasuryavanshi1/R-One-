package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.TravelRepository
import com.example.data.db.AppDatabase
import com.example.data.model.LiveSubTab
import com.example.data.model.MainTab
import com.example.ui.MainViewModel
import com.example.ui.components.DigitalBoardingPassDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.screens.BookingHubScreen
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SecurityProfileScreen
import com.example.ui.screens.TrackingSatelliteScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RIndiaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        MainViewModel.Factory(TravelRepository(db))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RIndiaTheme {
                RIndiaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun RIndiaApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = state.selectedTab != MainTab.CONCIERGE && state.activeBoardingPassBooking == null && !showNotifications) {
        viewModel.selectTab(MainTab.CONCIERGE)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBase,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurfaceElevated,
                        contentColor = GoldBright,
                        actionColor = GoldPrimary
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianVoid,
                        contentColor = GoldPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianVoid,
                                    selectedTextColor = GoldBright,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = MutedTaupe,
                                    unselectedTextColor = MutedTaupe
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                        containerColor = ObsidianVoid,
                        contentColor = GoldPrimary
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianVoid,
                                    selectedTextColor = GoldBright,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = MutedTaupe,
                                    unselectedTextColor = MutedTaupe
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (state.selectedTab) {
                        MainTab.CONCIERGE -> HomeScreen(
                            state = state,
                            onOpenBooking = viewModel::openBooking,
                            onOpenLive = viewModel::openLive,
                            onOpenCards = { viewModel.selectTab(MainTab.CARDS) },
                            onShowBoardingPass = viewModel::showBoardingPass,
                            onOpenNotifications = { showNotifications = true }
                        )
                        MainTab.BOOK -> BookingHubScreen(
                            state = state,
                            onSetMode = viewModel::setBookingMode,
                            onToggleJetRoundTrip = viewModel::updateJetRoundTrip,
                            onSelectJetOrigin = viewModel::updateJetOrigin,
                            onSelectJetDestination = viewModel::updateJetDestination,
                            onSwapJetAirports = viewModel::swapJetAirports,
                            onSelectJetDate = viewModel::updateJetDate,
                            onChangeJetPassengers = viewModel::updateJetPassengers,
                            onSelectJetCategoryFilter = viewModel::updateJetCategoryFilter,
                            onConfirmJetBooking = viewModel::confirmJetBooking,
                            onSelectTrainOrigin = viewModel::updateTrainOrigin,
                            onSelectTrainDestination = viewModel::updateTrainDestination,
                            onSwapTrainStations = viewModel::swapTrainStations,
                            onChangeTrainPassengers = viewModel::updateTrainPassengers,
                            onPnrTextChange = viewModel::updatePnrLookupText,
                            onLookupPnr = viewModel::lookupPnr,
                            onConfirmTrainBooking = viewModel::confirmTrainBooking,
                            onCancelBooking = viewModel::cancelBooking,
                            onSelectGlobalCategory = viewModel::setGlobalCategory,
                            onConfirmGlobalOffer = viewModel::confirmGlobalOffer,
                            onOpenLive = viewModel::openLive
                        )
                        MainTab.CARDS -> CardsScreen(
                            state = state,
                            onSelectCard = viewModel::selectCard,
                            onToggleReveal = viewModel::toggleRevealCardNumber,
                            onToggleFrozen = viewModel::toggleCardFrozen,
                            onViewBooking = viewModel::showBoardingPass
                        )
                        MainTab.LIVE -> TrackingSatelliteScreen(
                            state = state,
                            onSetSubTab = viewModel::setLiveSubTab,
                            onSelectTrackedAsset = viewModel::selectTrackedAsset,
                            onUpdateCoordinates = viewModel::updateDeviceCoordinates,
                            onToggleSos = viewModel::toggleSos,
                            onRefreshSatellite = viewModel::refreshSatelliteTelemetry
                        )
                        MainTab.ACCOUNT -> SecurityProfileScreen(
                            state = state,
                            onVerifyMobileOtp = viewModel::verifyMobileOtp,
                            onCompleteAadhaarDemo = viewModel::completeAadhaarDemoVerification,
                            onCameraPermissionResult = viewModel::setCameraPermissionGranted,
                            onSetFaceAuthEnabled = viewModel::setFaceAuthEnabled,
                            onAddEmergencyContact = viewModel::addEmergencyContact,
                            onRemoveEmergencyContact = viewModel::removeEmergencyContact,
                            onUpdatePrivacy = viewModel::updatePrivacyToggle,
                            onShowBoardingPass = viewModel::showBoardingPass,
                            onCancelBooking = viewModel::cancelBooking
                        )
                    }
                }
            }
        }
    }

    state.activeBoardingPassBooking?.let { booking ->
        DigitalBoardingPassDialog(
            booking = booking,
            onDismiss = viewModel::dismissBoardingPass,
            onTrackLive = {
                val assetId = if (booking.category == "TRAIN") "track_train_1" else "track_jet_1"
                viewModel.openLive(LiveSubTab.GPS, assetId)
            }
        )
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = state.notifications,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onDismiss = { showNotifications = false }
        )
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.CONCIERGE -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.BOOK -> if (selected) Icons.Filled.FlightTakeoff else Icons.Outlined.FlightTakeoff
    MainTab.CARDS -> if (selected) Icons.Filled.CreditCard else Icons.Outlined.CreditCard
    MainTab.LIVE -> if (selected) Icons.Filled.MyLocation else Icons.Outlined.MyLocation
    MainTab.ACCOUNT -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
}
