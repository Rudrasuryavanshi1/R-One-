package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogData
import com.example.data.db.BookingEntity
import com.example.ui.components.ComplianceNoticeStrip
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryTravelCardVisual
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
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver

@Composable
fun CardsScreen(
    state: MainUiState,
    onSelectCard: (String) -> Unit,
    onToggleReveal: () -> Unit,
    onToggleFrozen: (String, Boolean) -> Unit,
    onViewBooking: (BookingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCard = CatalogData.travelCards.firstOrNull { it.id == state.selectedCardId }
        ?: CatalogData.travelCards.first()
    val cardState = state.cardStates.firstOrNull { it.cardId == selectedCard.id }
    val isFrozen = cardState?.isFrozen ?: false
    val spendInr = cardState?.demoSpendInr ?: 0L
    val points = cardState?.rewardPoints ?: 0
    val filteredHistory = state.bookings.filter { it.cardUsedId == selectedCard.id }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "R India Travel Cards",
                    style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Four black-and-gold digital demo cards for travel privileges",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
            }
        }

        // Card Selector Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CatalogData.travelCards, key = { it.id }) { card ->
                    val selected = card.id == selectedCard.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) GoldPrimary else ObsidianSurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) GoldBright else ObsidianBorder,
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectCard(card.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("select_${card.id}")
                    ) {
                        Text(
                            text = card.name.removePrefix("R INDIA ").removeSuffix(" CARD"),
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

        // Selected Card Showcase
        item {
            LuxuryTravelCardVisual(
                card = selectedCard,
                revealNumber = state.revealDemoCardNumber,
                isFrozen = isFrozen
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GoldOutlinedButton(
                    text = if (state.revealDemoCardNumber) "Mask Number" else "Reveal Demo #",
                    onClick = onToggleReveal,
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_reveal_card_button"
                )
                GoldPrimaryButton(
                    text = if (isFrozen) "Unlock Card" else "Freeze Card",
                    onClick = { onToggleFrozen(selectedCard.id, isFrozen) },
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_freeze_card_button"
                )
            }
        }

        // Demo Spend & Points Metrics
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "DEMO TRAVEL SPEND",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                            )
                            Text(
                                text = CatalogData.formatInr(spendInr),
                                style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "R INDIA MILES",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                            )
                            Text(
                                text = "$points pts",
                                style = MaterialTheme.typography.headlineMedium.copy(color = GoldBright)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = selectedCard.annualLimitLabel,
                        style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    // Spend comparison bar across the 4 cards
                    val maxSpend = (state.cardStates.maxOfOrNull { it.demoSpendInr } ?: 1L).coerceAtLeast(1L)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    ) {
                        val barCount = CatalogData.travelCards.size
                        val gap = 10.dp.toPx()
                        val barW = (size.width - gap * (barCount - 1)) / barCount
                        CatalogData.travelCards.forEachIndexed { idx, c ->
                            val cSpend = state.cardStates.firstOrNull { it.cardId == c.id }?.demoSpendInr ?: 0L
                            val ratio = (cSpend.toFloat() / maxSpend.toFloat()).coerceIn(0.12f, 1f)
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = ObsidianBase,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                            drawRoundRect(
                                color = if (c.id == selectedCard.id) GoldPrimary else GoldPrimary.copy(alpha = 0.28f),
                                topLeft = Offset(x, 0f),
                                size = Size(barW * ratio, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        // Card Benefits
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Travel Benefits",
                        style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    selectedCard.benefits.forEachIndexed { index, benefit ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = benefit,
                                style = MaterialTheme.typography.bodyMedium.copy(color = WarmSilver)
                            )
                        }
                        if (index < selectedCard.benefits.lastIndex) {
                            HorizontalDivider(
                                color = ObsidianBorder.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Filtered Booking History
        item {
            Text(
                text = "Card Booking History",
                style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (filteredHistory.isEmpty()) {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "No bookings yet on this card",
                            style = MaterialTheme.typography.titleMedium.copy(color = WarmSilver)
                        )
                        Text(
                            text = "Select this demo card while booking a jet, train, or hotel.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredHistory.forEach { booking ->
                        LuxuryCard(
                            onClick = { onViewBooking(booking) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = booking.title,
                                        style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${booking.routeOrLocation} · Ref ${booking.referenceCode}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CatalogData.formatInr(booking.totalAmountInr),
                                        style = MaterialTheme.typography.titleSmall.copy(color = GoldBright)
                                    )
                                    StatusPill(
                                        text = booking.status,
                                        accentColor = if (booking.status == "CANCELLED") StatusCrimson else StatusEmerald
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Strict Demo Disclaimer
        item {
            ComplianceNoticeStrip(
                text = "These are demo travel preview cards — not real payment cards. No UPI, net banking, or bank account linking."
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
