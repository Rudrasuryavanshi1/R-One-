package com.example.ui.screens.booking

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.CatalogData
import com.example.data.db.BookingEntity
import com.example.data.model.RailwayStation
import com.example.data.model.TrainClassAvailability
import com.example.data.model.TrainService
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver

@Composable
fun TrainSection(
    state: MainUiState,
    onSelectOrigin: (RailwayStation) -> Unit,
    onSelectDestination: (RailwayStation) -> Unit,
    onSwapStations: () -> Unit,
    onChangePassengers: (Int) -> Unit,
    onPnrTextChange: (String) -> Unit,
    onLookupPnr: () -> Unit,
    onConfirmTrainBooking: (TrainService, TrainClassAvailability, String, String) -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    onTrackLiveTrain: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickOrigin by remember { mutableStateOf(false) }
    var pickDest by remember { mutableStateOf(false) }
    var pendingTrainSelection by remember { mutableStateOf<Pair<TrainService, TrainClassAvailability>?>(null) }

    val matchingTrains = remember(state.trainOrigin, state.trainDestination) {
        val exact = CatalogData.trains.filter {
            it.originCode == state.trainOrigin.code && it.destinationCode == state.trainDestination.code
        }
        exact.ifEmpty { CatalogData.trains }
    }

    val trainBookings = state.bookings.filter { it.category == "TRAIN" }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Luxury Train Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_train_luxury),
                contentDescription = "Indian Railways luxury express banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ObsidianVoid.copy(alpha = 0.92f), ObsidianVoid.copy(alpha = 0.35f))
                        )
                    )
            )
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                StatusPill(text = "INDIA RAILWAYS · DEMO", accentColor = GoldBright)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Executive Rail Booking",
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Rajdhani · Vande Bharat · PNR & Live Running Status",
                    style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                )
            }
        }

        // Source & Destination Search
        LuxuryCard(borderColor = GoldPrimary.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EndpointBox(
                        label = "FROM STATION",
                        code = state.trainOrigin.code,
                        city = state.trainOrigin.city,
                        onClick = { pickOrigin = true },
                        modifier = Modifier.weight(1f),
                        testTag = "train_origin_selector"
                    )
                    IconButton(
                        onClick = onSwapStations,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.14f))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap stations", tint = GoldBright)
                    }
                    EndpointBox(
                        label = "TO STATION",
                        code = state.trainDestination.code,
                        city = state.trainDestination.city,
                        onClick = { pickDest = true },
                        modifier = Modifier.weight(1f),
                        testTag = "train_destination_selector"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBase)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${state.trainDate} · ${state.trainPassengers} Passenger(s)",
                        style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onChangePassengers(state.trainPassengers - 1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Remove passenger", tint = GoldBright)
                        }
                        IconButton(onClick = { onChangePassengers(state.trainPassengers + 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add passenger", tint = GoldBright)
                        }
                    }
                }
            }
        }

        // PNR Status Lookup Card
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PNR Status & Live Track",
                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Try seeded PNR 4829104521 or any newly booked ticket",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.pnrLookupText,
                        onValueChange = onPnrTextChange,
                        placeholder = { Text("10-digit PNR") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = IvoryPrimary,
                            unfocusedTextColor = IvoryPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pnr_input_field")
                    )
                    GoldPrimaryButton(
                        text = "Check",
                        onClick = onLookupPnr,
                        testTag = "pnr_check_button"
                    )
                }
                state.pnrLookupMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldBright)
                    )
                }
                state.pnrLookupResult?.let { ticket ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBase)
                            .padding(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ticket.title} · ${ticket.referenceCode}",
                                style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary)
                            )
                            Text(
                                text = "${ticket.seatOrTailInfo} · ${ticket.status}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (ticket.status == "CANCELLED") StatusCrimson else StatusEmerald
                                )
                            )
                        }
                        GoldOutlinedButton(text = "Track", onClick = onTrackLiveTrain)
                    }
                }
            }
        }

        // Train Search Results
        Text(
            text = if (matchingTrains.any { it.originCode == state.trainOrigin.code && it.destinationCode == state.trainDestination.code }) {
                "Direct Trains (${state.trainOrigin.code} → ${state.trainDestination.code})"
            } else {
                "Popular Indian Railways Corridors (Demo)"
            },
            style = MaterialTheme.typography.headlineSmall.copy(color = IvoryPrimary)
        )

        matchingTrains.forEach { train ->
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "#${train.number} · ${train.runningDays}",
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary)
                            )
                            Text(
                                text = train.name,
                                style = MaterialTheme.typography.titleLarge.copy(color = IvoryPrimary)
                            )
                        }
                        Text(
                            text = train.duration,
                            style = MaterialTheme.typography.labelMedium.copy(color = WarmSilver)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${train.originCode} ${train.departureTime}  ───  ${train.destinationCode} ${train.arrivalTime}",
                        style = MaterialTheme.typography.titleSmall.copy(color = GoldBright)
                    )
                    Text(
                        text = "Stops: ${train.stops.joinToString(" · ")}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        train.classes.forEach { cls ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianBase)
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .clickable { pendingTrainSelection = train to cls }
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .testTag("train_${train.number}_${cls.code}")
                            ) {
                                Text(
                                    text = cls.code,
                                    style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                                )
                                Text(
                                    text = "AVL ${cls.availableSeats}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = StatusEmerald)
                                )
                                Text(
                                    text = CatalogData.formatInr(cls.fareInr),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = IvoryPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Booked Train History & Cancellation / Refund Management
        if (trainBookings.isNotEmpty()) {
            Text(
                text = "Your Rail Tickets & Refunds",
                style = MaterialTheme.typography.headlineSmall.copy(color = IvoryPrimary)
            )
            trainBookings.forEach { booking ->
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = booking.title,
                                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                                )
                                Text(
                                    text = "PNR ${booking.referenceCode} · ${booking.seatOrTailInfo}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                )
                            }
                            StatusPill(
                                text = booking.status,
                                accentColor = if (booking.status == "CANCELLED") StatusCrimson else StatusEmerald
                            )
                        }
                        if (booking.status == "CANCELLED") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Refund ${booking.refundStatus}: ${CatalogData.formatInr(booking.refundAmountInr)} (80% policy demo)",
                                style = MaterialTheme.typography.bodySmall.copy(color = StatusAmber)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                GoldOutlinedButton(
                                    text = "Live Track",
                                    onClick = onTrackLiveTrain,
                                    modifier = Modifier.weight(1f)
                                )
                                GoldOutlinedButton(
                                    text = "Cancel & Refund",
                                    onClick = { onCancelBooking(booking) },
                                    modifier = Modifier.weight(1.2f),
                                    testTag = "cancel_train_${booking.referenceCode}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (pickOrigin) {
        StationPickerDialog("Select Source Station", state.trainOrigin.code, onSelectOrigin) { pickOrigin = false }
    }
    if (pickDest) {
        StationPickerDialog("Select Destination Station", state.trainDestination.code, onSelectDestination) { pickDest = false }
    }
    pendingTrainSelection?.let { (train, cls) ->
        DemoCheckoutDialog(
            title = "${train.number} ${train.name} (${cls.code})",
            subtitle = "${train.originCode} → ${train.destinationCode} · ${state.trainDate} · ${state.trainPassengers} pax",
            totalInr = cls.fareInr * state.trainPassengers,
            defaultPassengerName = state.securityProfile.memberName,
            cardStates = state.cardStates,
            onConfirm = { paxName, cardId ->
                onConfirmTrainBooking(train, cls, paxName, cardId)
                pendingTrainSelection = null
            },
            onDismiss = { pendingTrainSelection = null }
        )
    }
}

@Composable
private fun StationPickerDialog(
    title: String,
    selectedCode: String,
    onSelect: (RailwayStation) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(borderColor = GoldPrimary.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary))
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(320.dp)) {
                    items(CatalogData.stations, key = { it.code }) { station ->
                        val selected = station.code == selectedCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) ObsidianSurfaceElevated else ObsidianBase)
                                .border(1.dp, if (selected) GoldPrimary else ObsidianBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelect(station)
                                    onDismiss()
                                }
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${station.city} (${station.code})",
                                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                                )
                                Text(
                                    text = "${station.name} · ${station.state}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
