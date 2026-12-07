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
import com.example.familychorehub.data.ChoreZoneEntity
import com.example.familychorehub.data.FamilyMemberEntity
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.components.HearthTopBar

@Composable
fun SetupFamilyZonesScreen(
    members: List<FamilyMemberEntity>,
    zones: List<ChoreZoneEntity>,
    onToggleZone: (String, Boolean) -> Unit,
    onAddMember: (String, Int?, String) -> Unit,
    onEditMember: (FamilyMemberEntity) -> Unit = {},
    onDeleteMember: (String) -> Unit = {},
    onAddZone: (String, String, String) -> Unit = { _, _, _ -> },
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }
    var showAddZoneDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(HearthBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            item {
                HearthTopBar(subtitle = "Household Setup", title = "Setup")
            }

            // Step Progress
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = HearthSurfaceContainer, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Step 2 of 3 • Household Setup", fontSize = 11.sp, color = HearthSecondary)
                            }
                        }
                        Text("Skip for now", fontSize = 11.sp, color = HearthSecondary, modifier = Modifier.clickable { onContinue() })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.66f },
                        color = HearthPrimary,
                        trackColor = HearthSurfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                    )
                }
            }

            // Title & Subtitle
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Let's set up your home & spaces",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add who's pitching in and select the chore zones you want to cultivate together.",
                    fontSize = 13.sp,
                    color = HearthSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Family Members Section Header
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Family Members", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        Text("Who lives in this home?", fontSize = 11.sp, color = HearthSecondary)
                    }
                    Surface(color = HearthSurfaceContainer, shape = RoundedCornerShape(10.dp)) {
                        Text("${members.size} members", fontSize = 11.sp, color = HearthSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Member Items
            items(members, key = { it.id }) { member ->
                MemberCard(
                    member = member,
                    onEditClick = { editingMember = member }
                )
            }

            // Add Family Member Button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = HearthSurfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showAddMemberDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(24.dp).clip(CircleShape).background(HearthPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ Add Family Member", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                    }
                }
            }

            // Chore Zones Header
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Chore Zones", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        Text("Select areas you'd like to maintain rhythm in.", fontSize = 11.sp, color = HearthSecondary)
                    }
                    Surface(color = HearthPrimaryContainer, shape = RoundedCornerShape(10.dp)) {
                        Text("${zones.count { it.isSelected }} selected", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HearthPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 2-Column Zone Selector Grid
            for (i in zones.indices step 2) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ZoneToggleCard(
                            zone = zones[i],
                            onToggle = { onToggleZone(zones[i].id, zones[i].isSelected) },
                            modifier = Modifier.weight(1f)
                        )
                        if (i + 1 < zones.size) {
                            ZoneToggleCard(
                                zone = zones[i + 1],
                                onToggle = { onToggleZone(zones[i + 1].id, zones[i + 1].isSelected) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Add Custom Zone Button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = HearthSurfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showAddZoneDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AddHome, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ Add Custom Zone", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthPrimary)
                    }
                }
            }

            // Smart Routine Suggestions
            item {
                Spacer(modifier = Modifier.height(14.dp))
                SmartSuggestionsCard()
            }
        }

        // Bottom Continue CTA
        Surface(
            color = HearthSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, HearthSurfaceContainerHigh)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Continue to Daily Rhythms", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "I'll customize zones later",
                    fontSize = 11.sp,
                    color = HearthSecondary,
                    modifier = Modifier.clickable { onContinue() }.padding(4.dp)
                )
            }
        }

        if (showAddMemberDialog) {
            AddMemberDialog(
                onDismiss = { showAddMemberDialog = false },
                onAdd = { name, age, tag ->
                    onAddMember(name, age, tag)
                    showAddMemberDialog = false
                }
            )
        }

        editingMember?.let { member ->
            EditMemberDialog(
                member = member,
                onDismiss = { editingMember = null },
                onSave = { updated ->
                    onEditMember(updated)
                    editingMember = null
                },
                onDelete = { id ->
                    onDeleteMember(id)
                    editingMember = null
                }
            )
        }

        if (showAddZoneDialog) {
            AddCustomZoneDialog(
                onDismiss = { showAddZoneDialog = false },
                onAdd = { name, desc, icon ->
                    onAddZone(name, desc, icon)
                    showAddZoneDialog = false
                }
            )
        }
    }
}

@Composable
private fun MemberCard(
    member: FamilyMemberEntity,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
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
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            when (member.name) {
                                "Sarah" -> HearthSecondaryContainer
                                "Maya" -> HearthTertiaryContainer
                                else -> Color(0xFFC8E6C9)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(member.avatarInitials, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(member.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                        if (member.age != null) {
                            Text(" • Age ${member.age}", fontSize = 11.sp, color = HearthSecondary)
                        } else {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(color = HearthPrimaryContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(member.role, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HearthPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(member.tag, fontSize = 11.sp, color = HearthSecondary)
                }
            }

            IconButton(onClick = onEditClick) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = HearthSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ZoneToggleCard(zone: ChoreZoneEntity, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (zone.isSelected) HearthSecondaryContainer.copy(alpha = 0.5f) else HearthSurfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (zone.iconType) {
                        "bed" -> Icons.Default.Bed
                        "pets" -> Icons.Default.Pets
                        "dining" -> Icons.Default.Restaurant
                        "school" -> Icons.Default.School
                        "yard" -> Icons.Default.Yard
                        else -> Icons.Default.Bathtub
                    }
                    Icon(icon, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(16.dp))
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (zone.isSelected) HearthPrimary else HearthSurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (zone.isSelected) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        tint = if (zone.isSelected) Color.White else HearthSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(zone.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
            Text(zone.description, fontSize = 11.sp, color = HearthSecondary)
        }
    }
}

@Composable
private fun SmartSuggestionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(HearthPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Psychology, contentDescription = null, tint = HearthPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("Smart Routine Suggestions", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthOnBackground)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "We'll automatically tailor age-appropriate daily micro-tasks: 5-minute tasks for Leo (7) and cooperative team chores for Maya (10).",
                    fontSize = 11.sp,
                    color = HearthSecondary,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun AddMemberDialog(onDismiss: () -> Unit, onAdd: (String, Int?, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Chores & Rewards") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Family Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Chore Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, age.toIntOrNull(), tag)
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

@Composable
private fun EditMemberDialog(
    member: FamilyMemberEntity,
    onDismiss: () -> Unit,
    onSave: (FamilyMemberEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    var name by remember { mutableStateOf(member.name) }
    var age by remember { mutableStateOf(member.age?.toString() ?: "") }
    var tag by remember { mutableStateOf(member.tag) }
    var role by remember { mutableStateOf(member.role) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Member: ${member.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role (Child / Organizer)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Tag description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(
                                member.copy(
                                    name = name,
                                    age = age.toIntOrNull(),
                                    role = role,
                                    tag = tag,
                                    avatarInitials = name.take(1).uppercase()
                                )
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
                ) {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { onDelete(member.id) },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun AddCustomZoneDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var iconType by remember { mutableStateOf("bed") }

    val iconOptions = listOf(
        "bed" to "Bedroom",
        "pets" to "Pets",
        "dining" to "Kitchen",
        "school" to "Study",
        "yard" to "Garden",
        "bath" to "Bathroom"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Zone", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Zone Name (e.g., Garage, Playroom)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Short Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Select Icon Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HearthSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    iconOptions.take(4).forEach { (type, label) ->
                        FilterChip(
                            selected = iconType == type,
                            onClick = { iconType = type },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, desc.ifBlank { "Custom household space" }, iconType)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary)
            ) {
                Text("Add Zone")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
