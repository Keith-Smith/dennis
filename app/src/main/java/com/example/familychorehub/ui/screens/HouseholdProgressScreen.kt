package com.example.familychorehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.familychorehub.data.ChoreEntity
import com.example.familychorehub.data.ChoreZoneEntity
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.FamilyUiState
import com.example.familychorehub.ui.components.HearthTopBar

@Composable
fun HouseholdProgressScreen(
    state: FamilyUiState,
    onMemberFilterSelect: (String) -> Unit,
    onApproveChore: (String) -> Unit,
    onChoreClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var photoToPreview by remember { mutableStateOf<ChoreEntity?>(null) }
    var showAllReviewsDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(HearthBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
        item {
            HearthTopBar(subtitle = "Hearth Family", title = "Family")
        }

        // Member Selector Chips
        item {
            MemberFilterSection(
                activeFilter = state.activeMemberFilter,
                onSelect = onMemberFilterSelect
            )
        }

        // Weekly Sanctuary Score Card
        item {
            SanctuaryScoreCard(state = state)
        }

        // Category Rhythms (2x2 grid)
        item {
            CategoryRhythmsSection(zones = state.zones)
        }

        // Weekly Rhythm Bar Chart
        item {
            WeeklyRhythmChartSection()
        }

        // Awaiting Sign-off Section
        if (state.awaitingSignOff.isNotEmpty()) {
            item {
                AwaitingSignOffHeader(
                    count = state.awaitingSignOff.size,
                    onReviewAllClick = { showAllReviewsDialog = true }
                )
            }
            items(state.awaitingSignOff, key = { it.id }) { item ->
                AwaitingSignOffCard(
                    item = item,
                    onApprove = { onApproveChore(item.id) },
                    onView = { onChoreClick(item.id) },
                    onPhotoClick = { photoToPreview = item }
                )
            }
        }

        // Encouragement Banner
        item {
            EncouragementBanner()
        }
    }

    photoToPreview?.let { chore ->
        PhotoProofDialog(
            chore = chore,
            onDismiss = { photoToPreview = null },
            onApprove = {
                onApproveChore(chore.id)
                photoToPreview = null
            }
        )
    }

    if (showAllReviewsDialog) {
        AllReviewsDialog(
            awaitingList = state.awaitingSignOff,
            onDismiss = { showAllReviewsDialog = false },
            onApprove = { onApproveChore(it) },
            onView = { onChoreClick(it) }
        )
    }
}
}

@Composable
private fun MemberFilterSection(activeFilter: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val members = listOf(
            "Everyone" to Icons.Default.Groups,
            "Maya (10)" to Icons.Default.Face,
            "Leo (7)" to Icons.Default.Face
        )
        members.forEach { (name, icon) ->
            val isSelected = name == activeFilter
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) HearthPrimary else HearthSurfaceContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelect(name) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else HearthSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = name,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else HearthOnBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun SanctuaryScoreCard(state: FamilyUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WEEKLY SANCTUARY SCORE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthSecondary,
                    letterSpacing = 0.5.sp
                )
                Surface(
                    color = HearthTertiaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = HearthTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${state.streakDays} Days Streak",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HearthTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${state.sanctuaryScore}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground
                )
                Text(
                    text = " / ${state.maxScore} pts",
                    fontSize = 16.sp,
                    color = HearthSecondary,
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Nested Reward Goal Card
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(HearthSecondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.RollerSkating, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Active Reward Goal", fontSize = 10.sp, color = HearthSecondary)
                                Text(state.activeReward, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                            }
                        }
                        Text("${state.rewardPercent}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.rewardPercent / 100f },
                        color = HearthPrimary,
                        trackColor = HearthSurfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${state.pointsNeeded} pts needed", fontSize = 11.sp, color = HearthSecondary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Checklist, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${state.tasksLeft} tasks left", fontSize = 11.sp, color = HearthSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryRhythmsSection(zones: List<ChoreZoneEntity>) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Category Rhythms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
            Text("${zones.count { it.isSelected }} Zones", fontSize = 12.sp, color = HearthSecondary)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Grid
        val selectedZones = zones.take(4)
        for (i in selectedZones.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZoneCard(zone = selectedZones[i], modifier = Modifier.weight(1f))
                if (i + 1 < selectedZones.size) {
                    ZoneCard(zone = selectedZones[i + 1], modifier = Modifier.weight(1f))
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ZoneCard(zone: ChoreZoneEntity, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (zone.isDone) HearthPrimaryContainer else HearthSurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (zone.iconType) {
                        "bed" -> Icons.Default.Bed
                        "pets" -> Icons.Default.Pets
                        "dining" -> Icons.Default.Restaurant
                        else -> Icons.Default.School
                    }
                    Icon(icon, contentDescription = null, tint = if (zone.isDone) HearthPrimary else HearthSecondary, modifier = Modifier.size(16.dp))
                }

                if (zone.isDone) {
                    Surface(color = HearthPrimary, shape = RoundedCornerShape(8.dp)) {
                        Text("✓ Done", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                } else {
                    Text("${zone.progressPercent}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HearthSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(zone.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { zone.progressPercent / 100f },
                color = HearthPrimary,
                trackColor = HearthOutlineVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun WeeklyRhythmChartSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Weekly Rhythm", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text("38 total routines completed", fontSize = 12.sp, color = HearthSecondary)
                }
                Surface(color = HearthSurfaceContainerHigh, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        "↗ +14% vs last wk",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = HearthPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bar chart representation
            val heights = listOf("M" to 35.dp, "T" to 45.dp, "W" to 38.dp, "T" to 55.dp, "F" to 80.dp, "S" to 25.dp, "S" to 15.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                heights.forEach { (day, h) ->
                    val isPeak = day == "F"
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isPeak) {
                            Text("9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(h)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (isPeak) HearthPrimary else HearthPrimaryContainer.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(day, fontSize = 11.sp, color = HearthSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AwaitingSignOffHeader(
    count: Int,
    onReviewAllClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Awaiting Sign-off", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
            Spacer(modifier = Modifier.width(6.dp))
            Surface(color = Color(0xFF693A00), shape = RoundedCornerShape(8.dp)) {
                Text("$count new", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
        Text(
            text = "Review all",
            fontSize = 12.sp,
            color = HearthSecondary,
            modifier = Modifier.clickable(onClick = onReviewAllClick).padding(4.dp)
        )
    }
}

@Composable
private fun AwaitingSignOffCard(
    item: ChoreEntity,
    onApprove: () -> Unit,
    onView: () -> Unit,
    onPhotoClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (item.assignedTo == "Leo") Color(0xFFFFCC80) else Color(0xFFC8E6C9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.assignedTo.take(1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text("Today, 3:15 PM • +${item.points} pts", fontSize = 11.sp, color = HearthSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onPhotoClick)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HearthSecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "\"${item.proofDescription ?: "Completed task"}\"",
                            fontSize = 11.sp,
                            color = HearthOnBackground,
                            maxLines = 1
                        )
                        Text("Tap photo to expand", fontSize = 10.sp, color = HearthOutline)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("✓ Approve", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onView,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("View", fontSize = 12.sp, color = HearthOnBackground)
                    }
                }
            }
        }
    }
}

@Composable
private fun EncouragementBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainerHigh)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Celebration, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Terrific rhythm today!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground
                )
                Text(
                    text = "The Hearth has reached 88% of daily goals before sunset.",
                    fontSize = 11.sp,
                    color = HearthSecondary
                )
            }
        }
    }
}

@Composable
private fun PhotoProofDialog(
    chore: ChoreEntity,
    onDismiss: () -> Unit,
    onApprove: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Photo Verification", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HearthSecondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Proof Snapshot Verified", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HearthPrimary)
                            Text("Captured by ${chore.assignedTo}", fontSize = 11.sp, color = HearthSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "\"${chore.proofDescription ?: "Task completed accurately"}\"",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = HearthOnBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${chore.title} • +${chore.points} points reward",
                    fontSize = 11.sp,
                    color = HearthSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onApprove,
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
            ) {
                Text("✓ Approve & Award Points")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun AllReviewsDialog(
    awaitingList: List<ChoreEntity>,
    onDismiss: () -> Unit,
    onApprove: (String) -> Unit,
    onView: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("All Awaiting Sign-offs (${awaitingList.size})", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (awaitingList.isEmpty()) {
                    Text("All completed chores have been signed off! 🎉", color = HearthSecondary)
                } else {
                    awaitingList.forEach { chore ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = HearthSurfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(chore.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                                    Text("${chore.assignedTo} • +${chore.points} pts", fontSize = 11.sp, color = HearthSecondary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { onApprove(chore.id) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
                                    ) {
                                        Text("Approve", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onView(chore.id)
                                            onDismiss()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("View", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
