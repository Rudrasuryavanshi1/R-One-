package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.BookingEntity
import com.example.data.model.Airport
import com.example.data.model.BookingMode
import com.example.data.model.GlobalCategory
import com.example.data.model.GlobalOffer
import com.example.data.model.LiveSubTab
import com.example.data.model.PrivateJet
import com.example.data.model.RailwayStation
import com.example.data.model.TrainClassAvailability
import com.example.data.model.TrainService
import com.example.ui.components.ComplianceNoticeStrip
import com.example.ui.screens.booking.GlobalTravelSection
import com.example.ui.screens.booking.PrivateJetSection
import com.example.ui.screens.booking.TrainSection
import com.example.ui.state.MainUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmSilver

@Composable
fun BookingHubScreen(
    state: MainUiState,
    onSetMode: (BookingMode) -> Unit,
    onToggleJetRoundTrip: (Boolean) -> Unit,
    onSelectJetOrigin: (Airport) -> Unit,
    onSelectJetDestination: (Airport) -> Unit,
    onSwapJetAirports: () -> Unit,
    onSelectJetDate: (String) -> Unit,
    onChangeJetPassengers: (Int) -> Unit,
    onSelectJetCategoryFilter: (String) -> Unit,
    onConfirmJetBooking: (PrivateJet, String, String) -> Unit,
    onSelectTrainOrigin: (RailwayStation) -> Unit,
    onSelectTrainDestination: (RailwayStation) -> Unit,
    onSwapTrainStations: () -> Unit,
    onChangeTrainPassengers: (Int) -> Unit,
    onPnrTextChange: (String) -> Unit,
    onLookupPnr: () -> Unit,
    onConfirmTrainBooking: (TrainService, TrainClassAvailability, String, String) -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    onSelectGlobalCategory: (GlobalCategory) -> Unit,
    onConfirmGlobalOffer: (GlobalOffer, String, String, String) -> Unit,
    onOpenLive: (LiveSubTab, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "Global Reservations",
                    style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Private aviation, Indian Railways & worldwide travel desk",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
            }
        }

        // Segmented Mode Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBase)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                BookingMode.entries.forEach { mode ->
                    val selected = mode == state.bookingMode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) GoldPrimary else ObsidianBase)
                            .clickable { onSetMode(mode) }
                            .padding(vertical = 12.dp)
                            .testTag("booking_mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) ObsidianVoid else WarmSilver,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        item {
            when (state.bookingMode) {
                BookingMode.PRIVATE_JET -> PrivateJetSection(
                    state = state,
                    onToggleRoundTrip = onToggleJetRoundTrip,
                    onSelectOrigin = onSelectJetOrigin,
                    onSelectDestination = onSelectJetDestination,
                    onSwapAirports = onSwapJetAirports,
                    onSelectDate = onSelectJetDate,
                    onChangePassengers = onChangeJetPassengers,
                    onSelectCategoryFilter = onSelectJetCategoryFilter,
                    onConfirmBooking = onConfirmJetBooking
                )
                BookingMode.TRAIN -> TrainSection(
                    state = state,
                    onSelectOrigin = onSelectTrainOrigin,
                    onSelectDestination = onSelectTrainDestination,
                    onSwapStations = onSwapTrainStations,
                    onChangePassengers = onChangeTrainPassengers,
                    onPnrTextChange = onPnrTextChange,
                    onLookupPnr = onLookupPnr,
                    onConfirmTrainBooking = onConfirmTrainBooking,
                    onCancelBooking = onCancelBooking,
                    onTrackLiveTrain = { onOpenLive(LiveSubTab.GPS, "track_train_1") }
                )
                BookingMode.GLOBAL -> GlobalTravelSection(
                    state = state,
                    onSelectCategory = onSelectGlobalCategory,
                    onConfirmOffer = onConfirmGlobalOffer
                )
            }
        }

        item {
            ComplianceNoticeStrip()
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
