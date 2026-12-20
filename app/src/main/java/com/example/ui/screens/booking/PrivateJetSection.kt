package com.example.ui.screens.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CatalogData
import com.example.data.model.Airport
import com.example.data.model.PrivateJet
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver

@Composable
fun PrivateJetSection(
    state: MainUiState,
    onToggleRoundTrip: (Boolean) -> Unit,
    onSelectOrigin: (Airport) -> Unit,
    onSelectDestination: (Airport) -> Unit,
    onSwapAirports: () -> Unit,
    onSelectDate: (String) -> Unit,
    onChangePassengers: (Int) -> Unit,
    onSelectCategoryFilter: (String) -> Unit,
    onConfirmBooking: (PrivateJet, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pickOriginModal by remember { mutableStateOf(false) }
    var pickDestModal by remember { mutableStateOf(false) }
    var pendingJet by remember { mutableStateOf<PrivateJet?>(null) }

    val dates = listOf("26 Dec 2026", "28 Dec 2026", "02 Jan 2027", "05 Jan 2027")
    val categories = listOf("All", "Light Jet", "Midsize", "Super Midsize", "Heavy Jet", "Ultra Long Range")

    val estimatedDistance = remember(state.jetOrigin, state.jetDestination) {
        CatalogData.estimateDistanceKm(state.jetOrigin, state.jetDestination)
    }

    val matchingJets = remember(state.jetCategoryFilter, state.jetPassengers, estimatedDistance) {
        CatalogData.privateJets.filter { jet ->
            val categoryMatch = state.jetCategoryFilter == "All" || jet.category == state.jetCategoryFilter
            categoryMatch && jet.seats >= state.jetPassengers
        }.ifEmpty {
            CatalogData.privateJets.filter { state.jetCategoryFilter == "All" || it.category == state.jetCategoryFilter }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Charter Search Panel
        LuxuryCard(borderColor = GoldPrimary.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                // One-way / Round-trip toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBase)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    TripTypeTab("One-Way", !state.jetRoundTrip, Modifier.weight(1f)) { onToggleRoundTrip(false) }
                    TripTypeTab("Round-Trip", state.jetRoundTrip, Modifier.weight(1f)) { onToggleRoundTrip(true) }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Departure / Arrival Airport selectors
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EndpointBox(
                        label = "FROM",
                        code = state.jetOrigin.code,
                        city = state.jetOrigin.city,
                        onClick = { pickOriginModal = true },
                        modifier = Modifier.weight(1f),
                        testTag = "jet_origin_selector"
                    )
                    IconButton(
                        onClick = onSwapAirports,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.14f))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "Swap airports",
                            tint = GoldBright
                        )
                    }
                    EndpointBox(
                        label = "TO",
                        code = state.jetDestination.code,
                        city = state.jetDestination.city,
                        onClick = { pickDestModal = true },
                        modifier = Modifier.weight(1f),
                        testTag = "jet_destination_selector"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Distance & Date chips
                Text(
                    text = "GREAT-CIRCLE DISTANCE: $estimatedDistance km",
                    style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary, letterSpacing = 0.8.sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dates) { date ->
                        val selected = date == state.jetDate
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) GoldPrimary else ObsidianBase)
                                .border(1.dp, if (selected) GoldBright else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { onSelectDate(date) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = date,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) ObsidianVoid else WarmSilver,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Passenger Stepper (48.dp touch targets!)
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
                    Column {
                        Text(
                            text = "PASSENGERS",
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                        )
                        Text(
                            text = "${state.jetPassengers} Guests",
                            style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onChangePassengers(state.jetPassengers - 1) },
                            modifier = Modifier.testTag("jet_pax_minus")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease passengers", tint = GoldBright)
                        }
                        Text(
                            text = state.jetPassengers.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary),
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = { onChangePassengers(state.jetPassengers + 1) },
                            modifier = Modifier.testTag("jet_pax_plus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase passengers", tint = GoldBright)
                        }
                    }
                }
            }
        }

        // Category Filters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                val selected = category == state.jetCategoryFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GoldPrimary.copy(alpha = 0.22f) else ObsidianSurface)
                        .border(1.dp, if (selected) GoldPrimary else ObsidianBorder, RoundedCornerShape(50))
                        .clickable { onSelectCategoryFilter(category) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (selected) GoldBright else WarmSilver
                        )
                    )
                }
            }
        }

        // Aircraft Results
        Text(
            text = "${matchingJets.size} Private Aircraft Available",
            style = MaterialTheme.typography.headlineSmall.copy(color = IvoryPrimary)
        )

        matchingJets.forEach { jet ->
            val (distKm, estPrice) = CatalogData.calculateJetCharterPrice(
                jet = jet,
                origin = state.jetOrigin,
                dest = state.jetDestination,
                roundTrip = state.jetRoundTrip
            )
            val rangeOk = jet.rangeKm >= distKm
            LuxuryCard(
                borderColor = if (rangeOk) ObsidianBorder else ObsidianBorder.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = jet.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldPrimary,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = "${jet.manufacturer} ${jet.model}",
                                style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                            )
                            Text(
                                text = "Tail ${jet.tailNumber} · Up to ${jet.seats} pax",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                            )
                        }
                        StatusPill(
                            text = if (rangeOk) jet.availability else "1 Tech Stop",
                            accentColor = if (rangeOk) StatusEmerald else GoldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = jet.highlights,
                        style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.FlightTakeoff,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${jet.rangeKm} km range",
                                style = MaterialTheme.typography.labelMedium.copy(color = WarmSilver)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Speed,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${jet.cruiseSpeedKmh} km/h",
                                style = MaterialTheme.typography.labelMedium.copy(color = WarmSilver)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = ObsidianBorder)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = if (state.jetRoundTrip) "EST. ROUND-TRIP" else "EST. CHARTER FARE",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                            )
                            Text(
                                text = CatalogData.formatInr(estPrice),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        GoldPrimaryButton(
                            text = "Charter Jet",
                            onClick = { pendingJet = jet },
                            testTag = "charter_${jet.id}"
                        )
                    }
                }
            }
        }
    }

    if (pickOriginModal) {
        AirportPickerDialog(
            title = "Select Departure Airport",
            selectedCode = state.jetOrigin.code,
            onSelect = {
                onSelectOrigin(it)
                pickOriginModal = false
            },
            onDismiss = { pickOriginModal = false }
        )
    }
    if (pickDestModal) {
        AirportPickerDialog(
            title = "Select Arrival Airport",
            selectedCode = state.jetDestination.code,
            onSelect = {
                onSelectDestination(it)
                pickDestModal = false
            },
            onDismiss = { pickDestModal = false }
        )
    }
    pendingJet?.let { jet ->
        val (_, price) = CatalogData.calculateJetCharterPrice(
            jet = jet,
            origin = state.jetOrigin,
            dest = state.jetDestination,
            roundTrip = state.jetRoundTrip
        )
        DemoCheckoutDialog(
            title = "${jet.manufacturer} ${jet.model} (${jet.tailNumber})",
            subtitle = "${state.jetOrigin.code} ${if (state.jetRoundTrip) "⇄" else "→"} ${state.jetDestination.code} · ${state.jetDate} · ${state.jetPassengers} pax",
            totalInr = price,
            defaultPassengerName = state.securityProfile.memberName,
            cardStates = state.cardStates,
            onConfirm = { paxName, cardId ->
                onConfirmBooking(jet, paxName, cardId)
                pendingJet = null
            },
            onDismiss = { pendingJet = null }
        )
    }
}

@Composable
private fun TripTypeTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) GoldPrimary else ObsidianBase)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) ObsidianVoid else WarmSilver,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
fun EndpointBox(
    label: String,
    code: String,
    city: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBase)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary)
        )
        Text(
            text = code,
            style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
        )
        Text(
            text = city,
            style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AirportPickerDialog(
    title: String,
    selectedCode: String,
    onSelect: (Airport) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(borderColor = GoldPrimary.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(CatalogData.airports, key = { it.code }) { airport ->
                        val selected = airport.code == selectedCode
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) ObsidianSurfaceElevated else ObsidianBase)
                                .border(
                                    1.dp,
                                    if (selected) GoldPrimary else ObsidianBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelect(airport) }
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${airport.city} (${airport.code})",
                                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                                )
                                Text(
                                    text = "${airport.name} · ${airport.country}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
