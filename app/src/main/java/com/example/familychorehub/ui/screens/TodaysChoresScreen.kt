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
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.TodayUiState
import com.example.familychorehub.ui.components.HearthTopBar
import com.example.familychorehub.ui.components.PointsBadge

@Composable
fun TodaysChoresScreen(
    state: TodayUiState,
    onFilterChange: (String) -> Unit,
    onToggleChore: (String, Boolean) -> Unit,
    onChoreClick: (String) -> Unit,
    onQuickAdd: (String, String, String, Int) -> Unit,
    onSelectDay: (String, Int) -> Unit = { _, _ -> },
    onSelectProfile: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showWeekDialog by remember { mutableStateOf(false) }
    var showRhythmDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(HearthBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                HearthTopBar(
                    subtitle = "Hearth Family",
                    title = "Today",
                    avatarInitial = state.activeProfileName.take(1).uppercase(),
                    onNotificationsClick = { showNotificationsDialog = true },
                    onAvatarClick = { showProfileDialog = true }
                )
            }

            // Date picker row
            item {
                DateSelectorSection(
                    selectedDayNumber = state.selectedDayNumber,
                    selectedDayLabel = state.selectedDayLabel,
                    onSelectDay = onSelectDay,
                    onOpenWeek = { showWeekDialog = true }
                )
            }

            // Team Goal Card
            item {
                TeamGoalCard(state = state)
            }

            // Routine Filter Chips
            item {
                FilterChipsSection(
                    activeFilter = state.activeFilter,
                    onSelect = onFilterChange
                )
            }

            // Morning Routine Section
            val morningChores = state.chores.filter { it.routineType == "Morning" }
            if (morningChores.isNotEmpty()) {
                item {
                    val done = morningChores.count { it.isCompleted }
                    RoutineSectionHeader(
                        title = "Morning Routine",
                        icon = Icons.Outlined.WbSunny,
                        badge = "$done of ${morningChores.size}"
                    )
                }
                items(morningChores, key = { it.id }) { chore ->
                    ChoreCardItem(
                        chore = chore,
                        onToggle = { onToggleChore(chore.id, chore.isCompleted) },
                        onClick = { onChoreClick(chore.id) }
                    )
                }
            }

            // Evening Routine Section
            val eveningChores = state.chores.filter { it.routineType == "Evening" }
            if (eveningChores.isNotEmpty()) {
                item {
                    val done = eveningChores.count { it.isCompleted }
                    RoutineSectionHeader(
                        title = "Evening Routine",
                        icon = Icons.Outlined.NightsStay,
                        badge = "$done of ${eveningChores.size}"
                    )
                }
                items(eveningChores, key = { it.id }) { chore ->
                    ChoreCardItem(
                        chore = chore,
                        onToggle = { onToggleChore(chore.id, chore.isCompleted) },
                        onClick = { onChoreClick(chore.id) }
                    )
                }
            }

            // Household Rhythm Banner
            item {
                HouseholdRhythmBanner(onClick = { showRhythmDialog = true })
            }
        }

        // Floating Quick Add Pill Button
        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = HearthPrimary,
            contentColor = Color.White,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 20.dp, end = 20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Quick Add", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (showAddDialog) {
            QuickAddDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { title, assignee, routine, points ->
                    onQuickAdd(title, assignee, routine, points)
                    showAddDialog = false
                }
            )
        }

        if (showProfileDialog) {
            SwitchProfileDialog(
                activeProfile = state.activeProfileName,
                onDismiss = { showProfileDialog = false },
                onSelectProfile = {
                    onSelectProfile(it)
                    showProfileDialog = false
                }
            )
        }

        if (showNotificationsDialog) {
            NotificationsDialog(
                onDismiss = { showNotificationsDialog = false }
            )
        }

        if (showWeekDialog) {
            WeekSelectorDialog(
                onDismiss = { showWeekDialog = false }
            )
        }

        if (showRhythmDialog) {
            HouseholdRhythmDialog(
                onDismiss = { showRhythmDialog = false }
            )
        }
    }
}

@Composable
private fun DateSelectorSection(
    selectedDayNumber: Int,
    selectedDayLabel: String,
    onSelectDay: (String, Int) -> Unit,
    onOpenWeek: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = HearthSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedDayLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground
                )
            }
            Surface(
                color = HearthSurfaceContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenWeek)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "Week 43", fontSize = 12.sp, color = HearthSecondary)
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = HearthSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Weekday pills
        val days = listOf("M" to 21, "T" to 22, "W" to 23, "T" to 24, "F" to 25, "S" to 26, "S" to 27)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            days.forEach { (d, num) ->
                val isSelected = num == selectedDayNumber
                Box(
                    modifier = Modifier
                        .size(
                            width = if (isSelected) 46.dp else 42.dp,
                            height = if (isSelected) 68.dp else 60.dp
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) HearthPrimary else HearthSurfaceContainer)
                        .clickable { onSelectDay(d, num) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = d,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else HearthOutline
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$num",
                            fontSize = if (isSelected) 16.sp else 15.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else HearthOnBackground
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF85E388))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamGoalCard(state: TodayUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = HearthTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TEAM GOAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HearthTertiary,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${state.completedCount} of ${state.totalCount} Completed",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = HearthOnBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "You're on track for movie night! 🍿",
                        fontSize = 13.sp,
                        color = HearthSecondary
                    )
                }

                // Progress circle
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(HearthSurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { if (state.totalCount > 0) state.completedCount.toFloat() / state.totalCount else 0.6f },
                        color = HearthPrimary,
                        trackColor = HearthOutlineVariant.copy(alpha = 0.3f),
                        strokeWidth = 5.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${state.percentCompleted}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = HearthOnBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = HearthOutlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            // Sub-status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MemberAvatarPill(initial = "L", bg = Color(0xFFC8E6C9), text = "Leo (${state.leoRemaining} left)")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("·", color = HearthOutline)
                    Spacer(modifier = Modifier.width(6.dp))
                    MemberAvatarPill(initial = "M", bg = HearthTertiaryContainer, text = "Maya (${state.mayaRemaining} left)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Stars, contentDescription = null, tint = HearthTertiary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("+${state.pointsAvailable} pts", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthTertiary)
                }
            }
        }
    }
}

@Composable
private fun MemberAvatarPill(initial: String, bg: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = initial, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 12.sp, color = HearthSecondary)
    }
}

@Composable
private fun FilterChipsSection(activeFilter: String, onSelect: (String) -> Unit) {
    val filters = listOf("All", "Morning", "Evening", "Mine only")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { f ->
            val isSelected = f == activeFilter
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) HearthPrimary else HearthSurfaceContainer)
                    .clickable { onSelect(f) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = f,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else HearthSecondary
                )
            }
        }
    }
}

@Composable
private fun RoutineSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, badge: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(HearthTertiaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = HearthTertiary, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
        }
        Surface(
            color = HearthSurfaceContainer,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = badge,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = HearthSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun ChoreCardItem(
    chore: ChoreEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (chore.isCompleted) HearthSurfaceContainerLow else HearthSurfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (chore.isCompleted) HearthPrimary else Color.White)
                    .border(
                        width = 1.5.dp,
                        color = if (chore.isCompleted) HearthPrimary else HearthOutlineVariant,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (chore.isCompleted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chore.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (chore.isCompleted) HearthOutline else HearthOnBackground
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "• ${chore.assignedTo}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (chore.assignedTo == "Maya") HearthTertiary else HearthSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = chore.completedTime ?: chore.zoneOrRole,
                        fontSize = 12.sp,
                        color = HearthOutline
                    )
                }
            }

            PointsBadge(points = chore.points)
        }
    }
}

@Composable
private fun HouseholdRhythmBanner(onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HearthSecondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = HearthPrimary)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Household Rhythm",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground
                )
                Text(
                    text = "Dinner prep begins at 5:30 PM with roast...",
                    fontSize = 12.sp,
                    color = HearthSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SwitchProfileDialog(
    activeProfile: String,
    onDismiss: () -> Unit,
    onSelectProfile: (String) -> Unit
) {
    val profiles = listOf(
        Triple("Sarah", "Mom • Organizer", "S"),
        Triple("Mark", "Dad • Guardian", "M"),
        Triple("Maya", "Child • 10 yrs", "M"),
        Triple("Leo", "Child • 7 yrs", "L")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Switch Active Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select the family member currently using this device:", fontSize = 12.sp, color = HearthSecondary)
                profiles.forEach { (name, role, initial) ->
                    val isCurrent = name == activeProfile
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurrent) HearthPrimaryContainer else HearthSurfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectProfile(name) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(if (name in listOf("Sarah", "Mark")) HearthSecondaryContainer else HearthTertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(initial, fontWeight = FontWeight.Bold, color = if (name in listOf("Sarah", "Mark")) HearthPrimary else HearthTertiary)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HearthOnBackground)
                                    Text(role, fontSize = 11.sp, color = HearthSecondary)
                                }
                            }
                            if (isCurrent) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun NotificationsDialog(
    onDismiss: () -> Unit
) {
    val notifications = listOf(
        "Maya submitted 'Deep Clean Bedroom' for review" to "15m ago",
        "Leo completed 'Make Bed & Open Blinds' (+10 pts)" to "1h ago",
        "Sanctuary streak reached 5 continuous days! 🔥" to "Yesterday",
        "Dinner prep begins at 5:30 PM (Roast Chicken & Veggies)" to "Today"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = HearthPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Household Activity", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notifications.forEach { (text, time) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HearthSurfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text, fontSize = 12.sp, color = HearthOnBackground, modifier = Modifier.weight(1f), lineHeight = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(time, fontSize = 10.sp, color = HearthOutline)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)) {
                Text("Mark All Read")
            }
        }
    )
}

@Composable
private fun WeekSelectorDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Week", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val weeks = listOf(
                    "Week 43: Oct 21 – Oct 27 (Current)" to true,
                    "Week 42: Oct 14 – Oct 20 (Archived)" to false,
                    "Week 41: Oct 07 – Oct 13 (Archived)" to false
                )
                weeks.forEach { (label, isCurrent) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) HearthPrimaryContainer else HearthSurfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().clickable { onDismiss() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, fontSize = 13.sp, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium, color = if (isCurrent) HearthPrimary else HearthOnBackground)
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
                Text("Close")
            }
        }
    )
}

@Composable
private fun HouseholdRhythmDialog(
    onDismiss: () -> Unit
) {
    val timeline = listOf(
        "7:00 AM – 8:30 AM" to "Morning Routine & School Prep",
        "3:30 PM – 5:00 PM" to "Afternoon Wind-down & Homework Desk",
        "5:30 PM – 6:30 PM" to "Dinner Prep & Dining Room Reset",
        "8:30 PM – 7:00 AM" to "Bedtime Quiet Hours & Device Chime Silence"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Household Rhythm Timeline", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                timeline.forEach { (time, desc) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HearthSurfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(time, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(desc, fontSize = 13.sp, color = HearthOnBackground)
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
private fun QuickAddDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var assignee by remember { mutableStateOf("Leo") }
    var routine by remember { mutableStateOf("Morning") }
    var points by remember { mutableStateOf("15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add Chore", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chore Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { assignee = if (assignee == "Leo") "Maya" else "Leo" },
                        colors = ButtonDefaults.buttonColors(containerColor = HearthSecondaryContainer, contentColor = HearthPrimary)
                    ) {
                        Text("For: $assignee")
                    }
                    Button(
                        onClick = { routine = if (routine == "Morning") "Evening" else "Morning" },
                        colors = ButtonDefaults.buttonColors(containerColor = HearthSecondaryContainer, contentColor = HearthPrimary)
                    ) {
                        Text(routine)
                    }
                }
                OutlinedTextField(
                    value = points,
                    onValueChange = { points = it },
                    label = { Text("Points") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, assignee, routine, points.toIntOrNull() ?: 10)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
