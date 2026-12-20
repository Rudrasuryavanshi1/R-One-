package com.example.ui.screens.booking

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CatalogData
import com.example.data.db.TravelCardStateEntity
import com.example.ui.components.ComplianceNoticeStrip
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.WarmSilver

@Composable
fun DemoCheckoutDialog(
    title: String,
    subtitle: String,
    totalInr: Long,
    defaultPassengerName: String,
    cardStates: List<TravelCardStateEntity>,
    onConfirm: (passengerName: String, selectedCardId: String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var passengerName by remember { mutableStateOf(defaultPassengerName) }
    var selectedCardId by remember {
        mutableStateOf(
            CatalogData.travelCards.firstOrNull { card ->
                cardStates.none { it.cardId == card.id && it.isFrozen }
            }?.id ?: "card_black"
        )
    }

    val isSelectedCardFrozen = cardStates.firstOrNull { it.cardId == selectedCardId }?.isFrozen == true

    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(
            borderColor = GoldPrimary.copy(alpha = 0.6f),
            backgroundColor = ObsidianSurface,
            cornerRadius = 24.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Confirm Reservation",
                        style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close checkout", tint = WarmSilver)
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(color = GoldBright),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = passengerName,
                    onValueChange = { passengerName = it },
                    label = { Text("Lead Passenger / Guest Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryPrimary,
                        unfocusedTextColor = IvoryPrimary,
                        focusedLabelColor = GoldBright,
                        unfocusedLabelColor = MutedTaupe
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Select Demo Travel Card",
                    style = MaterialTheme.typography.labelLarge.copy(color = WarmSilver)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogData.travelCards.forEach { card ->
                        val frozen = cardStates.firstOrNull { it.cardId == card.id }?.isFrozen == true
                        val selected = selectedCardId == card.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) ObsidianSurfaceElevated else ObsidianBase)
                                .border(
                                    1.dp,
                                    when {
                                        frozen -> StatusCrimson.copy(alpha = 0.5f)
                                        selected -> GoldPrimary
                                        else -> ObsidianBorder
                                    },
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !frozen) { selectedCardId = card.id }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (frozen) Icons.Filled.Lock else Icons.Filled.CreditCard,
                                    contentDescription = null,
                                    tint = if (frozen) StatusCrimson else GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = card.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (frozen) MutedTaupe else IvoryPrimary
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (frozen) "Card frozen — unlock in Cards tab" else card.maskedNumber,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (frozen) StatusCrimson else MutedTaupe
                                        )
                                    )
                                }
                            }
                            if (selected && !frozen) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Selected card",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = ObsidianBorder)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Authorized Demo Fare",
                        style = MaterialTheme.typography.bodyMedium.copy(color = WarmSilver)
                    )
                    Text(
                        text = CatalogData.formatInr(totalInr),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                ComplianceNoticeStrip(
                    text = "Demo travel checkout only · No UPI, net banking, or bank transfers."
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlinedButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    GoldPrimaryButton(
                        text = "Confirm",
                        enabled = !isSelectedCardFrozen,
                        onClick = { onConfirm(passengerName, selectedCardId) },
                        modifier = Modifier.weight(1.3f),
                        testTag = "confirm_demo_checkout_button"
                    )
                }
            }
        }
    }
}
