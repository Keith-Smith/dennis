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
import com.example.familychorehub.data.SubTaskEntity
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.DetailUiState
import com.example.familychorehub.ui.components.HearthTopBar

@Composable
fun TaskDetailScreen(
    state: DetailUiState,
    onBackClick: () -> Unit,
    onToggleSubTask: (String, Boolean) -> Unit,
    onReassignChore: (String, String) -> Unit = { _, _ -> },
    onRequestHelp: (String, String) -> Unit = { _, _ -> },
    onSubmitForReview: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isSubmitted by remember { mutableStateOf(state.chore?.isAwaitingApproval == true) }
    var showTradeDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPhotoCaptureDialog by remember { mutableStateOf(false) }
    var activePhotoSubtaskId by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize().background(HearthBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            item {
                HearthTopBar(
                    subtitle = "Hearth Family",
                    title = "Chore Details",
                    showBack = true,
                    onBackClick = onBackClick
                )
            }

            // Breadcrumb tag
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Living Sanctuary • Family Routine",
                        fontSize = 11.sp,
                        color = HearthSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(6.dp).clip(CircleShape).background(HearthPrimary)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Active Sync", fontSize = 11.sp, color = HearthPrimary)
                    }
                }
            }

            // Member & Routine Pill
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = HearthSurfaceContainer, shape = RoundedCornerShape(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(16.dp).clip(CircleShape).background(HearthTertiaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("M", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = HearthTertiary)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Maya", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = HearthOnBackground)
                            Text(" • Weekly Chore", fontSize = 11.sp, color = HearthSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            "🕒 Due Today, 5:00 PM",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC62828),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Chore Title
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.chore?.title ?: "Deep Clean Bedroom & Organize Bookshelf",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Metadata chips
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaItem(icon = Icons.Outlined.Timer, text = "30 mins est.")
                    Text("•", color = HearthOutline)
                    MetaItem(icon = Icons.Outlined.Bolt, text = state.chore?.effortLevel ?: "Medium effort")
                    Text("•", color = HearthOutline)
                    MetaItem(icon = Icons.Outlined.DoorFront, text = state.chore?.zoneOrRole ?: "Upstairs Room 2")
                }
            }

            // Chore Rewards Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                ChoreRewardsCard()
            }

            // Routine Progress
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Routine Progress", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text(
                        "${state.completedStepsCount} of ${state.totalStepsCount} completed (${state.progressPercent}%)",
                        fontSize = 12.sp,
                        color = HearthSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (state.totalStepsCount > 0) state.completedStepsCount.toFloat() / state.totalStepsCount else 0.4f },
                    color = HearthPrimary,
                    trackColor = HearthSurfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            // Sub-tasks header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Step-by-Step Sub-Tasks", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text("Tap step to toggle", fontSize = 11.sp, color = HearthOutline)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Subtasks list
            items(state.subtasks, key = { it.id }) { subtask ->
                SubTaskCardItem(
                    subtask = subtask,
                    onToggle = { onToggleSubTask(subtask.id, subtask.isCompleted) },
                    onPhotoClick = {
                        activePhotoSubtaskId = subtask.id
                        showPhotoCaptureDialog = true
                    }
                )
            }

            // Note from Mom Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                NoteFromParentCard(notes = state.chore?.notes)
            }
        }

        // Bottom CTAs
        Surface(
            color = HearthSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, HearthSurfaceContainerHigh)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        state.chore?.let {
                            onSubmitForReview(it.id)
                            isSubmitted = true
                            snackbarMessage = "Chore submitted for parent review! Check the Family tab sign-off queue."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSubmitted) HearthSecondary else HearthPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(
                        if (isSubmitted) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isSubmitted) "Submitted for Review ✓" else "Submit for Parent Review (1 Req)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { showHelpDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Request Help", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedButton(
                        onClick = { showTradeDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Trade / Delegate", fontSize = 12.sp)
                    }
                }
            }
        }

        if (showTradeDialog) {
            TradeChoreDialog(
                currentAssignee = state.chore?.assignedTo ?: "Maya",
                onDismiss = { showTradeDialog = false },
                onSelectAssignee = { newAssignee ->
                    state.chore?.let { onReassignChore(it.id, newAssignee) }
                    showTradeDialog = false
                    snackbarMessage = "Chore traded with $newAssignee!"
                }
            )
        }

        if (showHelpDialog) {
            RequestHelpDialog(
                choreTitle = state.chore?.title ?: "Chore",
                onDismiss = { showHelpDialog = false },
                onSubmitHelp = { note ->
                    state.chore?.let { onRequestHelp(it.id, note) }
                    showHelpDialog = false
                    snackbarMessage = "Help request sent to parents!"
                }
            )
        }

        if (showPhotoCaptureDialog) {
            PhotoCaptureDialog(
                onDismiss = { showPhotoCaptureDialog = false },
                onCapturePhoto = {
                    activePhotoSubtaskId?.let { subId ->
                        onToggleSubTask(subId, false)
                    }
                    showPhotoCaptureDialog = false
                    snackbarMessage = "Proof photo captured and attached to chore!"
                }
            )
        }

        snackbarMessage?.let { msg ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { snackbarMessage = null }) {
                        Text("OK", color = Color.White)
                    }
                }
            ) {
                Text(msg)
            }
        }
    }
}

@Composable
private fun MetaItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 12.sp, color = HearthSecondary)
    }
}

@Composable
private fun ChoreRewardsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = HearthTertiaryContainer.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "CHORE REWARDS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthTertiary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("50 Hearth Points", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+1 Hr Screen Time Pass", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(HearthTertiary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun SubTaskCardItem(
    subtask: SubTaskEntity,
    onToggle: () -> Unit,
    onPhotoClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (subtask.isCompleted) HearthSurfaceContainerLow else HearthSurfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Step indicator or checkbox
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (subtask.isCompleted) HearthPrimary else HearthSurfaceContainerHigh)
                        .border(
                            1.dp,
                            if (subtask.isCompleted) HearthPrimary else HearthOutlineVariant,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (subtask.isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text("${subtask.stepNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthSecondary)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = subtask.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (subtask.isCompleted) HearthOutline else HearthOnBackground,
                            modifier = Modifier.weight(1f)
                        )
                        if (subtask.completedTime != null) {
                            Text(subtask.completedTime, fontSize = 11.sp, color = HearthOutline)
                        } else if (subtask.stepNumber == 3) {
                            Surface(color = Color(0xFFC8E6C9), shape = RoundedCornerShape(6.dp)) {
                                Text("In progress", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HearthPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        } else {
                            Text("Pending", fontSize = 11.sp, color = HearthOutline)
                        }
                    }

                    if (subtask.subtitle != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(subtask.subtitle, fontSize = 11.sp, color = HearthSecondary)
                    }

                    if (subtask.helperTip != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = HearthSurfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = HearthTertiary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(subtask.helperTip, fontSize = 11.sp, color = HearthOnBackground)
                            }
                        }
                    }

                    // Verification Photo Buttons
                    if (subtask.isPhotoStep && !subtask.isCompleted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HearthSecondaryContainer,
                                modifier = Modifier.clickable { onPhotoClick() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Take Quick Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HearthSurfaceContainerHigh,
                                modifier = Modifier.clickable { onPhotoClick() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = HearthSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Library", fontSize = 11.sp, color = HearthSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteFromParentCard(notes: String?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(HearthTertiaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("S", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthTertiary)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Note from Mom (Sarah)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                    Text("Yesterday", fontSize = 10.sp, color = HearthOutline)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "\"${notes ?: "Great effort on Tuesday! Remember to check under the desk for loose school notebooks before you vacuum."}\"",
                    fontSize = 12.sp,
                    color = HearthSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun TradeChoreDialog(
    currentAssignee: String,
    onDismiss: () -> Unit,
    onSelectAssignee: (String) -> Unit
) {
    val potentialAssignees = listOf("Leo", "Maya", "Sarah", "Shared").filter { it != currentAssignee }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trade / Delegate Chore", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Currently assigned to $currentAssignee. Who would you like to trade or pass this chore to?",
                    fontSize = 13.sp,
                    color = HearthSecondary
                )
                potentialAssignees.forEach { person ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HearthSurfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectAssignee(person) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(person, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun RequestHelpDialog(
    choreTitle: String,
    onDismiss: () -> Unit,
    onSubmitHelp: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Help with Chore", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Send an alert to parents for \"$choreTitle\".",
                    fontSize = 13.sp,
                    color = HearthSecondary
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("What do you need help with? (e.g. reach high shelf)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitHelp(note.ifBlank { "Help requested by child" }) },
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
            ) {
                Text("Send Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PhotoCaptureDialog(
    onDismiss: () -> Unit,
    onCapturePhoto: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = HearthPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verification Photo Proof", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Take a photo of your completed chore to show parents before sign-off.",
                    fontSize = 12.sp,
                    color = HearthSecondary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2E382E)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Viewfinder Ready", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold)
                        Text("Bookshelf & Bedroom Zone", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCapturePhoto,
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
            ) {
                Icon(Icons.Default.Camera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Snap & Attach Proof")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
