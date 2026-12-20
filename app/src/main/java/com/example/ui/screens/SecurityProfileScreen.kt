package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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

@Composable
fun SecurityProfileScreen(
    state: MainUiState,
    onVerifyMobileOtp: (String, String) -> Unit,
    onCompleteAadhaarDemo: (Boolean, String) -> Unit,
    onCameraPermissionResult: (Boolean) -> Unit,
    onSetFaceAuthEnabled: (Boolean) -> Unit,
    onAddEmergencyContact: (String, String, String) -> Unit,
    onRemoveEmergencyContact: (Int) -> Unit,
    onUpdatePrivacy: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onShowBoardingPass: (BookingEntity) -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.securityProfile
    var mobileInput by remember(profile.mobileNumber) { mutableStateOf(profile.mobileNumber) }
    var otpInput by remember { mutableStateOf("") }
    var showOtpRow by remember { mutableStateOf(false) }

    var showAadhaarDialog by remember { mutableStateOf(false) }
    var aadhaarConsent by remember { mutableStateOf(false) }
    var aadhaarTokenLast4 by remember { mutableStateOf("") }

    var showFaceConsentDialog by remember { mutableStateOf(false) }

    var showAddContactDialog by remember { mutableStateOf(false) }
    var newContactName by remember { mutableStateOf("") }
    var newContactRelation by remember { mutableStateOf("") }
    var newContactPhone by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onCameraPermissionResult(granted)
        if (granted) {
            onSetFaceAuthEnabled(true)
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
                    text = "Identity & Security",
                    style = MaterialTheme.typography.displayMedium.copy(color = IvoryPrimary)
                )
                Text(
                    text = "Device trust, authorized e-KYC demo & emergency contacts",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                )
            }
        }

        // Member Identity Header
        item {
            LuxuryCard(
                borderColor = GoldPrimary.copy(alpha = 0.5f),
                backgroundColor = ObsidianSurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.16f))
                            .border(1.5.dp, GoldPrimary, CircleShape)
                    ) {
                        Text(
                            text = profile.memberName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineLarge.copy(color = GoldBright)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.memberName,
                            style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
                        )
                        Text(
                            text = profile.lastVerifiedDevice,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(
                            text = if (profile.isDeviceVerified) "DEVICE VERIFIED" else "PENDING",
                            accentColor = StatusEmerald
                        )
                    }
                }
            }
        }

        // Mobile Registration & OTP Flow
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PhoneAndroid, null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mobile Registration & OTP", style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary))
                        }
                        StatusPill(
                            text = if (profile.isMobileVerified) "VERIFIED" else "UNVERIFIED",
                            accentColor = if (profile.isMobileVerified) StatusEmerald else StatusAmber
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = mobileInput,
                        onValueChange = { mobileInput = it },
                        label = { Text("Registered Mobile Number") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = IvoryPrimary,
                            unfocusedTextColor = IvoryPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (showOtpRow) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { otpInput = it },
                                label = { Text("Demo OTP: 482910") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = ObsidianBorder,
                                    focusedTextColor = IvoryPrimary,
                                    unfocusedTextColor = IvoryPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("otp_input_field")
                            )
                            GoldPrimaryButton(
                                text = "Verify",
                                onClick = {
                                    onVerifyMobileOtp(mobileInput, otpInput)
                                    if (otpInput == "482910") {
                                        showOtpRow = false
                                        otpInput = ""
                                    }
                                },
                                testTag = "verify_otp_button"
                            )
                        }
                    } else {
                        GoldOutlinedButton(
                            text = "Re-verify Mobile (Send Demo OTP)",
                            onClick = { showOtpRow = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Aadhaar e-KYC (Zero Storage) + Face Auth (Camera Consent)
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.VerifiedUser, null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Aadhaar Identity Verification", style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary))
                                Text(
                                    text = if (profile.isAadhaarVerified) {
                                        "Authorized e-KYC Token ••••${profile.kycTokenLast4}"
                                    } else {
                                        "Via authorized gateway · No raw number/OTP stored"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                )
                            }
                        }
                        StatusPill(
                            text = if (profile.isAadhaarVerified) "VERIFIED" else "DEMO",
                            accentColor = if (profile.isAadhaarVerified) StatusEmerald else StatusAmber
                        )
                    }
                    if (!profile.isAadhaarVerified) {
                        GoldPrimaryButton(
                            text = "Start Authorized e-KYC Demo",
                            onClick = { showAadhaarDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "start_aadhaar_ekyc_button"
                        )
                    }
                    ComplianceNoticeStrip(
                        text = "Privacy guarantee: No Aadhaar OTPs or unnecessary Aadhaar numbers are stored."
                    )

                    HorizontalDivider(color = ObsidianBorder)

                    // Face Authentication with explicit consent + real CAMERA permission launcher
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Face, null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Face Authentication", style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary))
                                Text(
                                    text = if (profile.isFaceAuthEnabled) "Enabled with explicit camera consent" else "Optional biometric consent using camera",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                )
                            }
                        }
                        Switch(
                            checked = profile.isFaceAuthEnabled,
                            onCheckedChange = { enable ->
                                if (enable) showFaceConsentDialog = true else onSetFaceAuthEnabled(false)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = GoldPrimary),
                            modifier = Modifier.testTag("face_auth_switch")
                        )
                    }
                }
            }
        }

        // Emergency Contacts CRUD
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Emergency Contacts", style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary))
                        IconButton(
                            onClick = { showAddContactDialog = true },
                            modifier = Modifier.testTag("add_emergency_contact_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add emergency contact", tint = GoldBright)
                        }
                    }
                    state.contacts.forEachIndexed { idx, contact ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary)
                                )
                                Text(
                                    text = "${contact.relation} · ${contact.phoneNumber}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                )
                            }
                            IconButton(onClick = { onRemoveEmergencyContact(contact.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove contact", tint = StatusCrimson)
                            }
                        }
                        if (idx < state.contacts.lastIndex) {
                            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        // Privacy & Security Settings
        item {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Privacy & Security Settings", style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary))
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "App Biometric Lock",
                        subtitle = "Require device verification on resume",
                        checked = profile.isBiometricLockEnabled,
                        onCheckedChange = { onUpdatePrivacy(null, null, null, it) }
                    )
                    SettingSwitchRow(
                        title = "Trusted GPS Sharing",
                        subtitle = "Allow live journey links with emergency contacts",
                        checked = profile.isLocationSharingEnabled,
                        onCheckedChange = { onUpdatePrivacy(it, null, null, null) }
                    )
                    SettingSwitchRow(
                        title = "Satellite Connectivity Alerts",
                        subtitle = "Notify when LEO relay signal changes",
                        checked = profile.isSatelliteAlertsEnabled,
                        onCheckedChange = { onUpdatePrivacy(null, it, null, null) }
                    )
                    SettingSwitchRow(
                        title = "Travel Itinerary Notifications",
                        subtitle = "Gate changes, PNR updates & boarding reminders",
                        checked = profile.isItineraryNotificationsEnabled,
                        onCheckedChange = { onUpdatePrivacy(null, null, it, null) }
                    )
                }
            }
        }

        // All Trips & Booking History
        item {
            Text(
                text = "All Trips & History (${state.bookings.size})",
                style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.bookings.forEach { booking ->
                    LuxuryCard(
                        onClick = { onShowBoardingPass(booking) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = booking.title,
                                        style = MaterialTheme.typography.titleMedium.copy(color = IvoryPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${booking.routeOrLocation} · ${booking.referenceCode}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe)
                                    )
                                }
                                StatusPill(
                                    text = booking.status,
                                    accentColor = if (booking.status == "CANCELLED") StatusCrimson else StatusEmerald
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = CatalogData.formatInr(booking.totalAmountInr),
                                    style = MaterialTheme.typography.titleSmall.copy(color = GoldBright)
                                )
                                if (booking.status != "CANCELLED") {
                                    Text(
                                        text = if (booking.category == "TRAIN") "Cancel / Refund" else "View Pass",
                                        style = MaterialTheme.typography.labelMedium.copy(color = GoldPrimary),
                                        modifier = Modifier
                                            .clickable {
                                                if (booking.category == "TRAIN") onCancelBooking(booking) else onShowBoardingPass(booking)
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showAadhaarDialog) {
        AlertDialog(
            onDismissRequest = { showAadhaarDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Authorized e-KYC Demo", style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Simulate authorized identity verification. Do NOT enter a real Aadhaar number or OTP — no raw Aadhaar data or OTPs are ever stored.",
                        style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                    )
                    OutlinedTextField(
                        value = aadhaarTokenLast4,
                        onValueChange = { aadhaarTokenLast4 = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Demo 4-digit token suffix (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = aadhaarConsent,
                            onCheckedChange = { aadhaarConsent = it },
                            colors = CheckboxDefaults.colors(checkedColor = GoldPrimary, checkmarkColor = ObsidianVoid)
                        )
                        Text(
                            text = "I consent to authorized e-KYC demo verification.",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarmSilver)
                        )
                    }
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Verify Demo",
                    onClick = {
                        onCompleteAadhaarDemo(aadhaarConsent, aadhaarTokenLast4)
                        if (aadhaarConsent) showAadhaarDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAadhaarDialog = false }) { Text("Cancel", color = WarmSilver) }
            }
        )
    }

    if (showFaceConsentDialog) {
        AlertDialog(
            onDismissRequest = { showFaceConsentDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Face Auth Consent", style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)) },
            text = {
                Text(
                    text = "R India requests Camera permission exclusively for optional face authentication. No images are uploaded or stored.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = WarmSilver)
                )
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Grant & Enable",
                    onClick = {
                        showFaceConsentDialog = false
                        cameraLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showFaceConsentDialog = false }) { Text("Decline", color = WarmSilver) }
            }
        )
    }

    if (showAddContactDialog) {
        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Add Trusted Contact", style = MaterialTheme.typography.headlineMedium.copy(color = IvoryPrimary)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newContactName,
                        onValueChange = { newContactName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newContactRelation,
                        onValueChange = { newContactRelation = it },
                        label = { Text("Relationship") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newContactPhone,
                        onValueChange = { newContactPhone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    onClick = {
                        onAddEmergencyContact(newContactName, newContactRelation, newContactPhone)
                        newContactName = ""
                        newContactRelation = ""
                        newContactPhone = ""
                        showAddContactDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddContactDialog = false }) { Text("Cancel", color = WarmSilver) }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(color = IvoryPrimary))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MutedTaupe))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = GoldPrimary)
        )
    }
}
