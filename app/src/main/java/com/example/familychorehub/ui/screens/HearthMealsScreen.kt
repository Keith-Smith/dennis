package com.example.familychorehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.familychorehub.data.SafeMealEntity
import com.example.familychorehub.theme.*

@Composable
fun HearthMealsScreen(
    meals: List<SafeMealEntity>,
    activeMode: Int,
    onPickTonight: (Long) -> Unit,
    onAddSafeMeal: (String, String, Int, String) -> Unit,
    onDeleteSafeMeal: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTier by remember(activeMode) {
        mutableStateOf(if (activeMode == 1) "ZERO_DAY" else "ALL")
    }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredMeals = remember(meals, selectedTier) {
        if (selectedTier == "ALL") meals else meals.filter { it.effortTier == selectedTier }
    }
    val tonightMeal = remember(meals) { meals.firstOrNull { it.isPickedTonight } ?: meals.firstOrNull() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HearthBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tonight's Highlight Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HearthPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TONIGHT'S NO-BATTLE DINNER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tonightMeal?.name ?: "Tap any safe meal below",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (tonightMeal != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${tierDisplayName(tonightMeal.effortTier)} • ~${tonightMeal.prepMinutes} min • Needs: ${tonightMeal.ingredientsCsv}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    if (activeMode == 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = HearthTertiaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Why: Zero-Day Mode is active — filtering to effortless 5–10 min safe meals first.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HearthOnTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Filter Chips + Add Meal Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TierFilterChip("All", selectedTier == "ALL") { selectedTier = "ALL" }
                    TierFilterChip("Zero-Day", selectedTier == "ZERO_DAY") { selectedTier = "ZERO_DAY" }
                    TierFilterChip("Normal", selectedTier == "NORMAL") { selectedTier = "NORMAL" }
                    TierFilterChip("Batch", selectedTier == "BATCH") { selectedTier = "BATCH" }
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Safe Meal", tint = HearthPrimary)
                }
            }
        }

        // Safe Meals Cards
        items(filteredMeals, key = { it.id }) { meal ->
            SafeMealCard(
                meal = meal,
                onPick = { onPickTonight(meal.id) },
                onDelete = { onDeleteSafeMeal(meal.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var tier by remember { mutableStateOf("ZERO_DAY") }
        var mins by remember { mutableStateOf("10") }
        var ingredients by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Girls' Safe Meal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Meal Name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TierFilterChip("Zero-Day", tier == "ZERO_DAY") { tier = "ZERO_DAY" }
                        TierFilterChip("Normal", tier == "NORMAL") { tier = "NORMAL" }
                        TierFilterChip("Batch", tier == "BATCH") { tier = "BATCH" }
                    }
                    OutlinedTextField(
                        value = mins,
                        onValueChange = { mins = it },
                        label = { Text("Prep Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ingredients,
                        onValueChange = { ingredients = it },
                        label = { Text("Grocery / Walmart Items (comma-separated)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddSafeMeal(name, tier, mins.toIntOrNull() ?: 15, ingredients)
                        showAddDialog = false
                    }
                }) {
                    Text("Add Meal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TierFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) HearthPrimary else HearthSurfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else HearthOnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun SafeMealCard(
    meal: SafeMealEntity,
    onPick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (meal.isPickedTonight) HearthSecondaryContainer else HearthSurfaceContainerLowest
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (meal.isPickedTonight) 1.5.dp else 1.dp,
                color = if (meal.isPickedTonight) HearthPrimary else HearthOutlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HearthOnBackground
                    )
                    Text(
                        text = "${tierDisplayName(meal.effortTier)} • ${meal.prepMinutes} min",
                        fontSize = 12.sp,
                        color = HearthSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onPick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (meal.isPickedTonight) HearthPrimary else HearthSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(if (meal.isPickedTonight) "Tonight ✓" else "Pick", fontSize = 12.sp)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete meal", tint = HearthOutline, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (meal.ingredientsCsv.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Walmart / Pantry: ${meal.ingredientsCsv}",
                    fontSize = 12.sp,
                    color = HearthOnSurfaceVariant
                )
            }
        }
    }
}

private fun tierDisplayName(tier: String): String = when (tier) {
    "ZERO_DAY" -> "Zero-Day (5–10m)"
    "BATCH" -> "Batch / Slow-Cooker"
    else -> "Normal (15–20m)"
}
