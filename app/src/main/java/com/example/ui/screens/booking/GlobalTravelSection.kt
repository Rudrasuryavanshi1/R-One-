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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.GlobalCategory
import com.example.data.model.GlobalOffer
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmSilver

@Composable
fun GlobalTravelSection(
    state: MainUiState,
    onSelectCategory: (GlobalCategory) -> Unit,
    onConfirmOffer: (GlobalOffer, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingOffer by remember { mutableStateOf<GlobalOffer?>(null) }
    val filteredOffers = remember(state.globalCategory) {
        CatalogData.globalOffers.filter { it.category == state.globalCategory }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Sub-category pills
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GlobalCategory.entries) { cat ->
                val selected = cat == state.globalCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GoldPrimary else ObsidianSurface)
                        .border(1.dp, if (selected) GoldBright else ObsidianBorder, RoundedCornerShape(50))
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("global_cat_${cat.name.lowercase()}")
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) ObsidianVoid else WarmSilver,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        Text(
            text = "Authorized ${state.globalCategory.label}",
            style = MaterialTheme.typography.headlineSmall.copy(color = IvoryPrimary)
        )

        filteredOffers.forEach { offer ->
            val imgRes = when (offer.imageKey) {
                "hotel" -> R.drawable.img_hotel_suite
                "train" -> R.drawable.img_train_luxury
                "globe" -> R.drawable.img_globe_sat
                else -> R.drawable.img_hero_jet
            }
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                    ) {
                        Image(
                            painter = painterResource(id = imgRes),
                            contentDescription = offer.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            StatusPill(text = offer.tag, accentColor = GoldBright)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(ObsidianVoid.copy(alpha = 0.72f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "Rating",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = offer.rating,
                                    style = MaterialTheme.typography.labelSmall.copy(color = IvoryPrimary)
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = offer.provider.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary)
                        )
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.titleLarge.copy(color = IvoryPrimary)
                        )
                        Text(
                            text = offer.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = offer.durationOrNights,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                                )
                                Text(
                                    text = CatalogData.formatInr(offer.priceInr),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            GoldPrimaryButton(
                                text = "Reserve",
                                onClick = { pendingOffer = offer },
                                testTag = "reserve_${offer.id}"
                            )
                        }
                    }
                }
            }
        }
    }

    pendingOffer?.let { offer ->
        DemoCheckoutDialog(
            title = offer.title,
            subtitle = "${offer.originOrCity} → ${offer.destinationOrArea} · ${offer.durationOrNights}",
            totalInr = offer.priceInr,
            defaultPassengerName = state.securityProfile.memberName,
            cardStates = state.cardStates,
            onConfirm = { paxName, cardId ->
                onConfirmOffer(offer, "30 Dec 2026", paxName, cardId)
                pendingOffer = null
            },
            onDismiss = { pendingOffer = null }
        )
    }
}
