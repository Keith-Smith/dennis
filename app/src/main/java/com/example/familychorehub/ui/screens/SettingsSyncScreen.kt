package com.example.familychorehub.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.familychorehub.data.FamilySettingsEntity
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.components.HearthTopBar

@Composable
fun SettingsSyncScreen(
    settings: FamilySettingsEntity,
    onToggleParentApproval: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onUpdateResetTime: (String) -> Unit = {},
    onUpdateQuietHours: (String) -> Unit = {},
    onExportCsv: () -> String = { "" },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showQrDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showQuietDialog by remember { mutableStateOf(false) }
    var showCloudDialog by remember { mutableStateOf(false) }
    var selectedDevice by remember { mutableStateOf<String?>(null) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(HearthBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            HearthTopBar(subtitle = "Hearth Family", title = "Settings")
        }

        // Household Hub Card
        item {
            HouseholdHubCard(
                settings = settings,
                onCloudSyncClick = { showCloudDialog = true }
            )
        }

        // Connected Devices Section
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CONNECTED DEVICES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthSecondary, letterSpacing = 0.5.sp)
                Text("3 Active", fontSize = 11.sp, color = HearthSecondary)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            DeviceCard(
                name = "Maya's Tablet",
                desc = "Galaxy Tab S8 • Bedtime mode on",
                initial = "M",
                bg = HearthTertiaryContainer,
                badge = "Online",
                onClick = { selectedDevice = "Maya's Tablet (Galaxy Tab S8 • IP: 192.168.1.42 • Battery: 94% • Sync Status: Synchronized 2m ago)" }
            )
        }
        item {
            DeviceCard(
                name = "Leo's Pixel 7a",
                desc = "Battery 84% • Daily chores: 3/4",
                initial = "L",
                bg = Color(0xFFC8E6C9),
                badge = "Online",
                onClick = { selectedDevice = "Leo's Pixel 7a (Pixel 7a • IP: 192.168.1.58 • Battery: 84% • Sync Status: Synchronized 1m ago)" }
            )
        }
        item {
            DeviceCard(
                name = "Parental Guardian Controls",
                desc = "Sarah & Mark • Admin access",
                initial = "🛡️",
                bg = HearthSecondaryContainer,
                badge = "Active",
                onClick = { selectedDevice = "Parental Guardian Hub (Sarah & Mark • Admin Access • Master Vault Encryption: Enabled)" }
            )
        }

        // Invite via QR Code button
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showQrDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(44.dp)
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Invite Member via QR Code", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Chore Rules & Logic
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "CHORE RULES & LOGIC",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = HearthSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Reset time
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showResetDialog = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Chore Reset Time", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("Resets checklist aut...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Surface(color = HearthSurfaceContainerHigh, shape = RoundedCornerShape(10.dp)) {
                            Text(settings.choreResetTime, fontSize = 11.sp, color = HearthOnBackground, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }

                    Divider(color = HearthOutlineVariant.copy(alpha = 0.3f))

                    // Parent Approval Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Parent Approval for Rewa...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("Requires parent tap to dispense...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Switch(
                            checked = settings.parentApprovalRequired,
                            onCheckedChange = onToggleParentApproval,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = HearthPrimary)
                        )
                    }

                    Divider(color = HearthOutlineVariant.copy(alpha = 0.3f))

                    // Streak Freeze
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.AcUnit, contentDescription = null, tint = HearthTertiary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Streak Freeze Allowa...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("Protects routines during ill...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Surface(color = HearthTertiary, shape = RoundedCornerShape(10.dp)) {
                            Text("${settings.streakFreezeMonthly} / Month", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }

        // Notifications & Peace
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "NOTIFICATIONS & PEACE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = HearthSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Gentle Reminder
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Gentle Reminder Chimes", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("Tone: Hearth Bell (Warm Wood...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Switch(
                            checked = settings.reminderChimesEnabled,
                            onCheckedChange = onToggleReminders,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = HearthPrimary)
                        )
                    }

                    Divider(color = HearthOutlineVariant.copy(alpha = 0.3f))

                    // Bedtime Quiet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showQuietDialog = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Bedtime, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Bedtime Quiet Hours", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("All child notifi...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Surface(color = HearthSurfaceContainerHigh, shape = RoundedCornerShape(10.dp)) {
                            Text(settings.quietHours, fontSize = 11.sp, color = HearthOnBackground, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }

        // Data & Family Ownership
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "DATA & FAMILY OWNERSHIP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = HearthSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val csv = onExportCsv()
                                try {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, csv)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Export Chore History (CSV)")
                                    context.startActivity(shareIntent)
                                    exportStatusMessage = "Chore history exported to CSV!"
                                } catch (e: Exception) {
                                    exportStatusMessage = "CSV generated (${csv.lines().size} rows)."
                                }
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.FileDownload, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Export Chore History", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                Text("Download all task timestamps in CSV fo...", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Icon(Icons.Default.Download, contentDescription = "Download", tint = HearthSecondary, modifier = Modifier.size(18.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Local Device Storage Prioritized Box
                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Local Device Storage Prioritized", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Your family routines and reward balances are stored on your local devices first. No ads, tracking, or personal data monetization.",
                                fontSize = 11.sp,
                                color = HearthSecondary,
                                lineHeight = 15.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(HearthPrimary))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Local Database Size: ${settings.localDbSizeMb}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = HearthPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Footer version
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Spa, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hearth Family OS v3.4", fontSize = 11.sp, color = HearthSecondary, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text("Crafted for peaceful domestic collaboration", fontSize = 10.sp, color = HearthOutline)
            }
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Invite Member", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.size(140.dp).background(Color.White).border(1.dp, HearthOutlineVariant), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(120.dp), tint = HearthPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Scan to link new family device locally", fontSize = 12.sp, color = HearthSecondary)
                }
            },
            confirmButton = {
                Button(onClick = { showQrDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                    Text("Done")
                }
            }
        )
    }

    if (showResetDialog) {
        ResetTimeDialog(
            currentTime = settings.choreResetTime,
            onDismiss = { showResetDialog = false },
            onSelectTime = {
                onUpdateResetTime(it)
                showResetDialog = false
            }
        )
    }

    if (showQuietDialog) {
        QuietHoursDialog(
            currentHours = settings.quietHours,
            onDismiss = { showQuietDialog = false },
            onSelectHours = {
                onUpdateQuietHours(it)
                showQuietDialog = false
            }
        )
    }

    if (showCloudDialog) {
        CloudSyncDialog(
            onDismiss = { showCloudDialog = false }
        )
    }

    selectedDevice?.let { devInfo ->
        AlertDialog(
            onDismissRequest = { selectedDevice = null },
            title = { Text("Device Status", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(devInfo, fontSize = 13.sp, color = HearthOnBackground, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = HearthSecondaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("P2P Wi-Fi Sync Verified", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedDevice = null }, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                    Text("Close")
                }
            }
        )
    }

    exportStatusMessage?.let { msg ->
        Snackbar(
            modifier = Modifier
                .padding(16.dp),
            action = {
                TextButton(onClick = { exportStatusMessage = null }) {
                    Text("Dismiss", color = Color.White)
                }
            }
        ) {
            Text(msg)
        }
    }
}

@Composable
private fun ResetTimeDialog(
    currentTime: String,
    onDismiss: () -> Unit,
    onSelectTime: (String) -> Unit
) {
    val times = listOf("5:30 AM", "6:00 AM", "6:30 AM", "7:00 AM", "7:30 AM", "8:00 AM")
    var customTime by remember { mutableStateOf(currentTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chore Reset Time", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select the morning time when daily chores reset to incomplete.", fontSize = 12.sp, color = HearthSecondary)
                times.forEach { t ->
                    val isCurrent = t == customTime
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) HearthPrimaryContainer else HearthSurfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                customTime = t
                                onSelectTime(t)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(t, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium, color = if (isCurrent) HearthPrimary else HearthOnBackground)
                            if (isCurrent) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun QuietHoursDialog(
    currentHours: String,
    onDismiss: () -> Unit,
    onSelectHours: (String) -> Unit
) {
    val options = listOf(
        "8:00 PM – 6:30 AM",
        "8:30 PM – 7:00 AM",
        "9:00 PM – 7:30 AM",
        "9:30 PM – 8:00 AM"
    )
    var selected by remember { mutableStateOf(currentHours) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bedtime Quiet Hours", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("During quiet hours, chimes, reminders, and child screen-time alerts will be silenced.", fontSize = 12.sp, color = HearthSecondary)
                options.forEach { opt ->
                    val isSelected = opt == selected
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) HearthPrimaryContainer else HearthSurfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = opt
                                onSelectHours(opt)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(opt, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) HearthPrimary else HearthOnBackground)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun CloudSyncDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Household Cloud Sync", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hearth Cloud Sync links your local offline-first vault to your family's personal Google Drive or iCloud storage.", fontSize = 12.sp, color = HearthSecondary, lineHeight = 16.sp)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Zero-Knowledge Encryption Active", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("All chores, notes, and photos are encrypted client-side before leaving your local Wi-Fi mesh.", fontSize = 11.sp, color = HearthSecondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                Text("Understood")
            }
        }
    )
}

@Composable
private fun HouseholdHubCard(
    settings: FamilySettingsEntity,
    onCloudSyncClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(HearthPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Diversity3, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("HOUSEHOLD HUB", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HearthSecondary, letterSpacing = 0.5.sp)
                        Text(settings.familyName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    }
                }
                Surface(color = HearthSecondaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(HearthPrimary))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Live Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("All 4 devices synced", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        }
                        Text("2m ago", fontSize = 11.sp, color = HearthOutline)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Offline-first vault enabled. Tasks and streaks sync peer-to-peer instantly over local Wi-Fi and encrypt via cloud backup.",
                        fontSize = 11.sp,
                        color = HearthSecondary,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCloudSyncClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.Sync, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Google Link •", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    }
                }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCloudSyncClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.CloudQueue, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("iCloud Sync •", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(
    name: String,
    desc: String,
    initial: String,
    bg: Color,
    badge: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initial, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text(desc, fontSize = 11.sp, color = HearthSecondary)
                }
            }
            Surface(color = HearthPrimaryContainer, shape = RoundedCornerShape(8.dp)) {
                Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HearthPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
    }
}
