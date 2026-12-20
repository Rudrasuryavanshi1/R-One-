package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CatalogData
import com.example.data.db.BookingEntity
import com.example.data.model.BookingMode
import com.example.data.model.GlobalCategory
import com.example.data.model.GlobalOffer
import com.example.data.model.LiveSubTab
import com.example.ui.components.ComplianceNoticeStrip
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver

@Composable
fun HomeScreen(
    state: MainUiState,
    onOpenBooking: (BookingMode, GlobalCategory) -> Unit,
    onOpenLive: (LiveSubTab, String?) -> Unit,
    onOpenCards: () -> Unit,
    onShowBoardingPass: (BookingEntity) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Brand Header
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "R INDIA",
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        letterSpacing = 3.sp,
                        color = GoldPrimary
                    )
                    Text(
                        text = "PRIVATE AVIATION · RAIL · GLOBAL CONCIERGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MutedTaupe,
                            letterSpacing = 1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onOpenLive(LiveSubTab.SATELLITE, null) },
                        modifier = Modifier.testTag("home_satellite_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SatelliteAlt,
                            contentDescription = "Satellite status",
                            tint = StatusAmber
                        )
                    }
                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Itinerary notifications",
                                tint = GoldBright
                            )
                        }
                        if (state.unreadNotificationCount > 0) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                            ) {
                                Text(
                                    text = state.unreadNotificationCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ObsidianVoid,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hero Private Jet Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .clickable { onOpenBooking(BookingMode.PRIVATE_JET, GlobalCategory.FLIGHTS) }
                    .testTag("hero_private_jet_card")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_jet),
                    contentDescription = "Private jet charter hero banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.25f),
                                    ObsidianVoid.copy(alpha = 0.55f),
                                    ObsidianVoid.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatusPill(text = "DEMO CONCIERGE", accentColor = GoldBright)
                        StatusPill(text = "24/7 DISPATCH", accentColor = StatusEmerald)
                    }
                    Column {
                        Text(
                            text = "Charter Beyond Horizons",
                            style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "On-demand Light to Ultra Long Range jets worldwide with digital boarding passes.",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldPrimaryButton(
                                text = "Book Private Jet",
                                onClick = { onOpenBooking(BookingMode.PRIVATE_JET, GlobalCategory.FLIGHTS) },
                                testTag = "home_book_jet_button"
                            )
                        }
                    }
                }
            }
        }

        // Active Journey Live Card
        state.activeJourney?.let { journey ->
            item {
                LuxuryCard(
                    borderColor = GoldPrimary.copy(alpha = 0.45f),
                    backgroundColor = ObsidianSurfaceElevated,
                    onClick = { onShowBoardingPass(journey) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_journey_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatusPill(
                                text = if (journey.status == "IN_TRANSIT") "LIVE IN TRANSIT" else "UPCOMING",
                                accentColor = if (journey.status == "IN_TRANSIT") StatusEmerald else GoldPrimary
                            )
                            Text(
                                text = "Ref ${journey.referenceCode}",
                                style = MaterialTheme.typography.labelMedium.copy(color = MutedTaupe)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = journey.routeOrLocation,
                            style = MaterialTheme.typography.headlineLarge.copy(color = IvoryPrimary)
                        )
                        Text(
                            text = "${journey.title} · ${journey.departureDate}",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { if (journey.status == "IN_TRANSIT") 0.62f else 0.18f },
                            color = GoldPrimary,
                            trackColor = ObsidianBase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GoldOutlinedButton(
                                text = "Boarding Pass",
                                onClick = { onShowBoardingPass(journey) },
                                modifier = Modifier.weight(1f),
                                testTag = "home_boarding_pass_button"
                            )
                            GoldPrimaryButton(
                                text = "Live GPS",
                                onClick = {
                                    val assetId = if (journey.category == "TRAIN") "track_train_1" else "track_jet_1"
                                    onOpenLive(LiveSubTab.GPS, assetId)
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "home_live_gps_button"
                            )
                        }
                    }
                }
            }
        }

        // Quick Services Grid (2x2)
        item {
            Text(
                text = "Concierge Services",
                style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickServiceTile(
                    icon = Icons.Filled.FlightTakeoff,
                    title = "Private Jets",
                    subtitle = "Global charter fleet",
                    onClick = { onOpenBooking(BookingMode.PRIVATE_JET, GlobalCategory.FLIGHTS) },
                    modifier = Modifier.weight(1f),
                    testTag = "tile_private_jets"
                )
                QuickServiceTile(
                    icon = Icons.Filled.Train,
                    title = "Indian Railways",
                    subtitle = "PNR, live track & 1A",
                    onClick = { onOpenBooking(BookingMode.TRAIN, GlobalCategory.FLIGHTS) },
                    modifier = Modifier.weight(1f),
                    testTag = "tile_trains"
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickServiceTile(
                    icon = Icons.Filled.Flight,
                    title = "Global Travel",
                    subtitle = "Flights, stays & cars",
                    onClick = { onOpenBooking(BookingMode.GLOBAL, GlobalCategory.FLIGHTS) },
                    modifier = Modifier.weight(1f),
                    testTag = "tile_global_travel"
                )
                QuickServiceTile(
                    icon = Icons.Filled.CreditCard,
                    title = "4 Travel Cards",
                    subtitle = "Black · Gold · Global",
                    onClick = onOpenCards,
                    modifier = Modifier.weight(1f),
                    testTag = "tile_travel_cards"
                )
            }
        }

        // Curated Luxury Carousel
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Signature Collections",
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Explore",
                    style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary),
                    modifier = Modifier
                        .clickable { onOpenBooking(BookingMode.GLOBAL, GlobalCategory.PACKAGES) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            val featured = CatalogData.globalOffers.filter {
                it.category == GlobalCategory.PACKAGES || it.category == GlobalCategory.HOTELS
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured, key = { it.id }) { offer ->
                    SignatureOfferCard(
                        offer = offer,
                        onClick = { onOpenBooking(BookingMode.GLOBAL, offer.category) }
                    )
                }
            }
        }

        // Live & Satellite Banner
        item {
            LuxuryCard(
                borderColor = ObsidianBorder,
                backgroundColor = ObsidianSurface,
                onClick = { onOpenLive(LiveSubTab.SATELLITE, null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StatusAmber.copy(alpha = 0.14f))
                            .border(1.dp, StatusAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = "GPS and satellite relay",
                            tint = StatusAmber
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Satellite SOS & Live Tracking",
                            style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                        )
                        Text(
                            text = "Real-time aircraft & rail routes · Share location with trusted contacts",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = GoldPrimary
                    )
                }
            }
        }

        // Compliance Footer
        item {
            ComplianceNoticeStrip()
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun QuickServiceTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    LuxuryCard(
        borderColor = ObsidianBorder,
        backgroundColor = ObsidianSurface,
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GoldPrimary.copy(alpha = 0.12f))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SignatureOfferCard(
    offer: GlobalOffer,
    onClick: () -> Unit
) {
    val imageRes = when (offer.imageKey) {
        "train" -> R.drawable.img_train_luxury
        "hotel" -> R.drawable.img_hotel_suite
        "globe" -> R.drawable.img_globe_sat
        else -> R.drawable.img_hero_jet
    }
    Box(
        modifier = Modifier
            .width(248.dp)
            .height(168.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = offer.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.9f))
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            StatusPill(text = offer.tag, accentColor = GoldBright)
            Column {
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${offer.durationOrNights} · ${CatalogData.formatInr(offer.priceInr)}",
                    style = MaterialTheme.typography.bodySmall.copy(color = GoldBright),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
