package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CatalogData
import com.example.data.db.BookingEntity
import com.example.data.db.NotificationEntity
import com.example.data.model.TravelCardDesign
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPrimary
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseGoldLine
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    backgroundColor: Color = ObsidianSurface,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(1.dp, borderColor, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    Box(modifier = baseModifier) {
        content()
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldPrimary,
            contentColor = ObsidianVoid,
            disabledContainerColor = ObsidianSurfaceHigh,
            disabledContentColor = MutedTaupe
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    accentColor: Color = GoldPrimary,
    backgroundColor: Color = accentColor.copy(alpha = 0.14f),
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ComplianceNoticeStrip(
    text: String = "Authorized travel providers only · No UPI, net banking, or bank account linking.",
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceElevated)
            .border(1.dp, GoldPrimary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = "Compliance notice",
            tint = GoldPrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver),
            lineHeight = 16.sp
        )
    }
}

@Composable
fun LuxuryTravelCardVisual(
    card: TravelCardDesign,
    revealNumber: Boolean,
    isFrozen: Boolean,
    modifier: Modifier = Modifier
) {
    val bgBrush = when (card.styleKey) {
        "BLACK" -> Brush.linearGradient(
            colors = listOf(Color(0xFF0A0A0D), Color(0xFF1D1B16), Color(0xFF050507))
        )
        "GOLD" -> Brush.linearGradient(
            colors = listOf(Color(0xFF2B220B), Color(0xFF8A6B1C), Color(0xFF3E2F0A), Color(0xFF161106))
        )
        "TRAVEL" -> Brush.linearGradient(
            colors = listOf(Color(0xFF111419), Color(0xFF22211C), Color(0xFF0C0D10))
        )
        else -> Brush.linearGradient(
            colors = listOf(Color(0xFF161214), Color(0xFF2D211F), Color(0xFF0E0B0D))
        )
    }
    val accentColor = when (card.styleKey) {
        "GLOBAL" -> RoseGoldLine
        "GOLD" -> GoldBright
        else -> GoldPrimary
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(accentColor.copy(alpha = 0.9f), accentColor.copy(alpha = 0.2f), GoldDeep.copy(alpha = 0.7f))
                ),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        // Subtle metallic geometric guilloche arcs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = accentColor.copy(alpha = 0.08f),
                radius = h * 0.95f,
                center = Offset(w * 0.88f, h * 0.15f),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.06f),
                radius = h * 0.72f,
                center = Offset(w * 0.88f, h * 0.15f),
                style = Stroke(width = 1.5f)
            )
            val diagonal = Path().apply {
                moveTo(w * 0.55f, 0f)
                lineTo(w, 0f)
                lineTo(w, h)
                lineTo(w * 0.35f, h)
                close()
            }
            drawPath(
                path = diagonal,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent)
                )
            )
            // Gold EMV chip
            val chipLeft = 24.dp.toPx()
            val chipTop = 76.dp.toPx()
            val chipW = 42.dp.toPx()
            val chipH = 30.dp.toPx()
            drawRoundRect(
                brush = Brush.linearGradient(listOf(GoldBright, GoldDeep)),
                topLeft = Offset(chipLeft, chipTop),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawLine(
                color = ObsidianVoid.copy(alpha = 0.45f),
                start = Offset(chipLeft + chipW * 0.33f, chipTop),
                end = Offset(chipLeft + chipW * 0.33f, chipTop + chipH),
                strokeWidth = 1.4f
            )
            drawLine(
                color = ObsidianVoid.copy(alpha = 0.45f),
                start = Offset(chipLeft, chipTop + chipH * 0.5f),
                end = Offset(chipLeft + chipW, chipTop + chipH * 0.5f),
                strokeWidth = 1.4f
            )
        }

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = card.name,
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 1.4.sp,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.tierSubtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = WarmSilver.copy(alpha = 0.85f),
                            letterSpacing = 1.2.sp
                        )
                    )
                }
                if (isFrozen) {
                    StatusPill(
                        text = "LOCKED",
                        accentColor = StatusCrimson
                    )
                } else {
                    StatusPill(
                        text = "DEMO ACTIVE",
                        accentColor = StatusEmerald
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = if (revealNumber) card.fullDemoNumber else card.maskedNumber,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = IvoryPrimary,
                    letterSpacing = 2.2.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "CARDHOLDER",
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                    )
                    Text(
                        text = card.holderName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = IvoryPrimary,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "VALID THRU",
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                    )
                    Text(
                        text = card.expiry,
                        style = MaterialTheme.typography.labelLarge.copy(color = accentColor)
                    )
                }
            }
        }
    }
}

@Composable
fun DigitalBoardingPassDialog(
    booking: BookingEntity,
    onDismiss: () -> Unit,
    onTrackLive: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid.copy(alpha = 0.85f))
                .padding(20.dp)
        ) {
            LuxuryCard(
                borderColor = GoldPrimary.copy(alpha = 0.65f),
                backgroundColor = ObsidianSurface,
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (booking.category == "TRAIN") Icons.Filled.Train else Icons.Filled.FlightTakeoff,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (booking.category == "TRAIN") "DIGITAL RAIL TICKET" else "DIGITAL BOARDING PASS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = GoldPrimary,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_boarding_pass_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close boarding pass",
                                tint = WarmSilver
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = booking.routeOrLocation,
                        style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary)
                    )
                    Text(
                        text = booking.title,
                        style = MaterialTheme.typography.bodyMedium.copy(color = GoldBright)
                    )
                    Text(
                        text = booking.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = ObsidianBorder)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PassMetaCell("PASSENGER", booking.passengerName)
                        PassMetaCell("REF / PNR", booking.referenceCode, Alignment.End)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PassMetaCell("DEPARTURE", booking.departureDate)
                        PassMetaCell("STATUS", booking.status, Alignment.End, valueColor = when (booking.status) {
                            "CANCELLED" -> StatusCrimson
                            "IN_TRANSIT" -> StatusEmerald
                            else -> GoldBright
                        })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PassMetaCell("CABIN / BERTH", booking.seatOrTailInfo)
                        PassMetaCell("GATE / PLATFORM", booking.gateOrPlatform, Alignment.End)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Stylized vector QR verification pattern (demo pass)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianBase)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        DemoQrMatrix(
                            seed = booking.referenceCode.hashCode(),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = StatusEmerald,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Authorized Demo Pass",
                                    style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Settled: ${CatalogData.formatInr(booking.totalAmountInr)} via Demo Card · Present at VIP gate.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GoldOutlinedButton(
                            text = "Close",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        GoldPrimaryButton(
                            text = "Live Track",
                            onClick = {
                                onDismiss()
                                onTrackLive()
                            },
                            modifier = Modifier.weight(1.3f),
                            testTag = "boarding_pass_track_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassMetaCell(
    label: String,
    value: String,
    alignment: Alignment.Horizontal = Alignment.Start,
    valueColor: Color = IvoryPrimary
) {
    Column(horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(color = valueColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DemoQrMatrix(
    seed: Int,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(IvoryPrimary)
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = 9
            val cellW = size.width / grid
            val cellH = size.height / grid
            var s = seed xor 0x5A3C19
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val isCornerFinder =
                        (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                    val fill = if (isCornerFinder) {
                        !(r == 1 && c == 1) && !(r == 1 && c == grid - 2) && !(r == grid - 2 && c == 1)
                    } else {
                        s = (s * 1103515245 + 12345)
                        ((s ushr 16) and 1) == 1
                    }
                    if (fill) {
                        drawRect(
                            color = ObsidianVoid,
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW * 0.92f, cellH * 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(
            borderColor = GoldPrimary.copy(alpha = 0.5f),
            backgroundColor = ObsidianSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Itinerary Alerts",
                            style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close alerts", tint = WarmSilver)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                notifications.take(5).forEach { alert ->
                    Surface(
                        color = if (alert.isUnread) ObsidianSurfaceElevated else ObsidianBase,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (alert.isUnread) GoldPrimary.copy(alpha = 0.35f) else ObsidianBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.titleSmall.copy(color = GoldBright),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = alert.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = alert.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlinedButton(
                        text = "Mark Read",
                        onClick = onMarkAllRead,
                        modifier = Modifier.weight(1f)
                    )
                    GoldPrimaryButton(
                        text = "Done",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
