package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.LiveSubTab
import com.example.data.model.LiveTrackedAsset
import com.example.ui.components.ComplianceNoticeStrip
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.WarmSilver
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TrackingSatelliteScreen(
    state: MainUiState,
    onSetSubTab: (LiveSubTab) -> Unit,
    onSelectTrackedAsset: (String) -> Unit,
    onUpdateCoordinates: (String, Boolean) -> Unit,
    onToggleSos: (Boolean) -> Unit,
    onRefreshSatellite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSosDialog by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val coords = readDeviceCoordsOrFallback(context)
            onUpdateCoordinates(coords, true)
        } else {
            onUpdateCoordinates("Demo Coordinates · 19.0896° N, 72.8656° E", false)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "Live Telemetry & SOS",
                    style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Real-time aircraft, train GPS tracking & satellite status",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
            }
        }

        // Sub-Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBase)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                LiveSubTab.entries.forEach { tab ->
                    val selected = tab == state.liveSubTab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) GoldPrimary else ObsidianBase)
                            .clickable { onSetSubTab(tab) }
                            .padding(vertical = 12.dp)
                            .testTag("live_subtab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) ObsidianVoid else WarmSilver,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        if (state.liveSubTab == LiveSubTab.GPS) {
            item {
                val asset = CatalogData.liveTrackedAssets.firstOrNull { it.id == state.selectedTrackedAssetId }
                    ?: CatalogData.liveTrackedAssets.first()
                GpsTrackingContent(
                    asset = asset,
                    deviceCoordinates = state.deviceCoordinates,
                    locationGranted = state.locationPermissionGranted,
                    contactsCount = state.contacts.size,
                    onSelectAsset = onSelectTrackedAsset,
                    onRequestLocation = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onShareLocation = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "R India Live Journey: ${asset.title} (${asset.code})\nPosition: ${asset.currentLocationName}\nETA: ${asset.etaText}\nDevice GPS: ${state.deviceCoordinates}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share journey location"))
                    }
                )
            }
        } else {
            item {
                SatelliteConnectivityContent(
                    state = state,
                    onRefresh = onRefreshSatellite,
                    onRequestSos = {
                        if (state.sosActive) onToggleSos(false) else showSosDialog = true
                    },
                    onShareEmergencyCoords = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "EMERGENCY SOS (R India Demo)\nCoordinates: ${state.deviceCoordinates}\nTrusted contacts notified: ${state.contacts.joinToString { it.name }}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share SOS location"))
                    }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            containerColor = ObsidianSurface,
            title = {
                Text(
                    text = "Activate Emergency SOS?",
                    style = MaterialTheme.typography.headlineMedium.copy(color = StatusCrimson)
                )
            },
            text = {
                Text(
                    text = "This demo arms the satellite SOS beacon with your GPS coordinates (${state.deviceCoordinates}) and prepares alerts for ${state.contacts.size} trusted contact(s). Real satellite SOS requires compatible hardware and an authorized provider.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = WarmSilver)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSosDialog = false
                        onToggleSos(true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCrimson, contentColor = IvoryPrimary)
                ) {
                    Text("Arm SOS (Demo)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosDialog = false }) {
                    Text("Cancel", color = WarmSilver)
                }
            }
        )
    }
}

@Composable
private fun GpsTrackingContent(
    asset: LiveTrackedAsset,
    deviceCoordinates: String,
    locationGranted: Boolean,
    contactsCount: Int,
    onSelectAsset: (String) -> Unit,
    onRequestLocation: () -> Unit,
    onShareLocation: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "radarPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "pulseVal"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Tracked Asset Switcher
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CatalogData.liveTrackedAssets, key = { it.id }) { item ->
                val selected = item.id == asset.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GoldPrimary.copy(alpha = 0.2f) else ObsidianSurface)
                        .border(1.dp, if (selected) GoldPrimary else ObsidianBorder, RoundedCornerShape(50))
                        .clickable { onSelectAsset(item.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "${item.type}: ${item.originCode} → ${item.destinationCode}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (selected) GoldBright else WarmSilver,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Orbital Map Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_globe_sat),
                contentDescription = "Global route tracking map",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.42f))
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val start = Offset(size.width * 0.16f, size.height * 0.68f)
                val control = Offset(size.width * 0.5f, size.height * 0.16f)
                val end = Offset(size.width * 0.84f, size.height * 0.44f)

                val routePath = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticTo(control.x, control.y, end.x, end.y)
                }
                drawPath(
                    path = routePath,
                    color = GoldPrimary.copy(alpha = 0.45f),
                    style = Stroke(
                        width = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )

                val t = asset.progress
                val px = (1 - t) * (1 - t) * start.x + 2 * (1 - t) * t * control.x + t * t * end.x
                val py = (1 - t) * (1 - t) * start.y + 2 * (1 - t) * t * control.y + t * t * end.y
                val marker = Offset(px, py)

                drawCircle(color = GoldPrimary, radius = 8f, center = start)
                drawCircle(color = StatusEmerald, radius = 8f, center = end)
                drawCircle(
                    color = GoldBright.copy(alpha = (1f - pulse) * 0.6f),
                    radius = 16f + pulse * 30f,
                    center = marker
                )
                drawCircle(color = IvoryPrimary, radius = 9f, center = marker)
                drawCircle(color = GoldPrimary, radius = 14f, center = marker, style = Stroke(width = 3f))
            }

            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusPill(text = asset.statusText, accentColor = StatusEmerald)
                    StatusPill(text = asset.code, accentColor = GoldBright)
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianVoid.copy(alpha = 0.78f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = asset.currentLocationName,
                        style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ETA ${asset.etaText} · ${asset.speedText} · ${asset.altitudeOrPlatform}",
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldBright),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Actions: Real GPS & Share Journey
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            GoldOutlinedButton(
                text = if (locationGranted) "Refresh GPS" else "Enable GPS",
                onClick = onRequestLocation,
                modifier = Modifier.weight(1f),
                testTag = "enable_gps_button"
            )
            GoldPrimaryButton(
                text = "Share ($contactsCount)",
                onClick = onShareLocation,
                modifier = Modifier.weight(1f),
                testTag = "share_journey_button"
            )
        }

        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Device coordinates",
                    tint = if (locationGranted) StatusEmerald else StatusAmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (locationGranted) "Live Device GPS Connected" else "Device GPS Coordinates (Demo Fallback)",
                        style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary)
                    )
                    Text(
                        text = deviceCoordinates,
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldBright)
                    )
                }
            }
        }

        // Airport / Station Navigation Checklist
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Airport & Station Navigation",
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                )
                Spacer(modifier = Modifier.height(10.dp))
                asset.navSteps.forEachIndexed { idx, step ->
                    val completed = idx < 2
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (completed) StatusEmerald.copy(alpha = 0.2f) else ObsidianBase)
                                .border(1.dp, if (completed) StatusEmerald else GoldPrimary.copy(alpha = 0.5f), CircleShape)
                        ) {
                            if (completed) {
                                Icon(Icons.Filled.CheckCircle, null, tint = StatusEmerald, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (completed) IvoryPrimary else WarmSilver
                            )
                        )
                    }
                    if (idx < asset.navSteps.lastIndex) {
                        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SatelliteConnectivityContent(
    state: MainUiState,
    onRefresh: () -> Unit,
    onRequestSos: () -> Unit,
    onShareEmergencyCoords: () -> Unit
) {
    val sat = state.satelliteStatus
    val orbitTransition = rememberInfiniteTransition(label = "orbit")
    val orbitAngle by orbitTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "angle"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Satellite Orbital Card
        LuxuryCard(
            borderColor = if (state.sosActive) StatusCrimson else GoldPrimary.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusPill(
                        text = if (state.sosActive) "SOS BEACON ARMED" else "STANDBY · READY",
                        accentColor = if (state.sosActive) StatusCrimson else StatusAmber
                    )
                    Text(
                        text = sat.lastSyncLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianVoid)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r1 = size.height * 0.3f
                        val r2 = size.height * 0.44f
                        drawCircle(color = ObsidianBorder, radius = r1, center = center, style = Stroke(2f))
                        drawCircle(
                            color = if (state.sosActive) StatusCrimson.copy(alpha = 0.6f) else GoldPrimary.copy(alpha = 0.35f),
                            radius = r2,
                            center = center,
                            style = Stroke(2f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    if (state.sosActive) StatusCrimson.copy(alpha = 0.5f) else GoldPrimary.copy(alpha = 0.35f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = r1
                            ),
                            radius = r1,
                            center = center
                        )
                        listOf(0f, 120f, 240f).forEachIndexed { idx, offsetDeg ->
                            val rad = Math.toRadians((orbitAngle + offsetDeg).toDouble())
                            val radDist = if (idx == 1) r1 else r2
                            val satPos = Offset(
                                center.x + (cos(rad) * radDist).toFloat(),
                                center.y + (sin(rad) * radDist).toFloat()
                            )
                            drawLine(
                                color = if (state.sosActive) StatusCrimson.copy(alpha = 0.45f) else GoldBright.copy(alpha = 0.3f),
                                start = center,
                                end = satPos,
                                strokeWidth = 1.6f
                            )
                            drawCircle(color = if (state.sosActive) StatusCrimson else GoldBright, radius = 6f, center = satPos)
                        }
                    }
                    Icon(
                        imageVector = if (state.sosActive) Icons.Filled.Warning else Icons.Filled.SatelliteAlt,
                        contentDescription = "Satellite link",
                        tint = if (state.sosActive) StatusCrimson else GoldBright,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = sat.providerName,
                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = sat.constellation,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SatMetric("SIGNAL", "${sat.signalBars}/5 Bars")
                    SatMetric("ELEVATION", "${sat.elevationDeg}°")
                    SatMetric("LATENCY", "${sat.latencyMs} ms")
                }
            }
        }

        // SOS Trigger Control
        LuxuryCard(
            borderColor = StatusCrimson.copy(alpha = 0.55f),
            backgroundColor = ObsidianSurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Emergency SOS Beacon",
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Shares locked coordinates (${state.deviceCoordinates}) with ${state.contacts.size} trusted emergency contacts.",
                    style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onRequestSos,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.sosActive) ObsidianBorder else StatusCrimson,
                            contentColor = IvoryPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_trigger_button")
                    ) {
                        Text(
                            text = if (state.sosActive) "Disarm SOS" else "Trigger SOS",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GoldOutlinedButton(
                        text = "Share Coords",
                        onClick = onShareEmergencyCoords,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        GoldOutlinedButton(
            text = "Sync Satellite Telemetry (Demo)",
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth(),
            testTag = "refresh_satellite_button"
        )

        ComplianceNoticeStrip(
            text = "Satellite connectivity requires compatible hardware and an authorized satellite service provider. Demo telemetry shown."
        )
    }
}

@Composable
private fun SatMetric(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianBase)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = MutedTaupe))
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(color = GoldBright))
    }
}

@SuppressLint("MissingPermission")
private fun readDeviceCoordsOrFallback(context: Context): String {
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val loc = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        if (loc != null) {
            String.format("%.4f° N, %.4f° E", loc.latitude, loc.longitude)
        } else {
            "19.0896° N, 72.8656° E (Simulated)"
        }
    } catch (_: Exception) {
        "19.0896° N, 72.8656° E (Simulated)"
    }
}
