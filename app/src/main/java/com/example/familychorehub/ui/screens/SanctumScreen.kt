package com.example.familychorehub.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.familychorehub.data.CashTagEntity
import com.example.familychorehub.data.SafeMealEntity
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.SanctumUiState
import kotlin.math.roundToLong

@Composable
fun SanctumScreen(
    state: SanctumUiState,
    onSetMode: (Int, String) -> Unit,
    onAddCashTag: (Long, String, String, Boolean) -> Unit,
    onDeleteCashTag: (Long) -> Unit,
    onUpdateWeeklyBudget: (Long, Long) -> Unit,
    onAutoPickDinnerForMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showWhyDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }
    var labelInput by remember { mutableStateOf("") }
    var isShockInput by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HearthBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. State-Aware Operating Mode Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HearthOutlineVariant, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "OPERATING MODE ROUTER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = HearthSecondary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = state.modeTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = HearthOnBackground
                            )
                        }
                        AssistChip(
                            onClick = { showWhyDialog = true },
                            label = { Text("Why?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = "Explicability rationale",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeChip(
                            title = "1 • Alpha",
                            subtitle = "Zero-Day",
                            selected = state.activeMode == 1,
                            onClick = { onSetMode(1, "Zero-Day survival floor selected") },
                            modifier = Modifier.weight(1f)
                        )
                        ModeChip(
                            title = "2 • Steady",
                            subtitle = "Maintenance",
                            selected = state.activeMode == 2,
                            onClick = { onSetMode(2, "Maintenance rhythm selected") },
                            modifier = Modifier.weight(1f)
                        )
                        ModeChip(
                            title = "3 • Flow",
                            subtitle = "Architect",
                            selected = state.activeMode == 3,
                            onClick = { onSetMode(3, "Architect high-focus mode selected") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = if (state.activeMode == 1) HearthTertiaryContainer else HearthSurfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = state.modeGuidance,
                                fontSize = 13.sp,
                                color = if (state.activeMode == 1) HearthOnTertiaryContainer else HearthOnSurfaceVariant,
                                lineHeight = 18.sp
                            )
                            if (state.activeMode == 1) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Human Floor: Lean on Kelly, a trusted friend, your prescriber, or call/text 988 anytime things feel heavy.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HearthOnTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Tonight's Dinner Quick-Link + Partner Relief Brief
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HearthPrimaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TONIGHT'S SAFE DINNER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = HearthPrimary
                            )
                            Text(
                                text = state.pickedDinner?.name ?: "No dinner picked yet",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HearthOnBackground
                            )
                        }
                        TextButton(onClick = onAutoPickDinnerForMode) {
                            Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rotate")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "This Week's Bills & Dinners")
                                putExtra(Intent.EXTRA_TEXT, state.partnerBriefDraft)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Send Partner Relief Brief"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Weekly Relief Brief with Kelly")
                    }
                }
            }
        }

        // 3. Safe-to-Spend & 5-Second CashTag Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HearthSurfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HearthOutlineVariant, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "WEEKLY SAFE-TO-SPEND PULSE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = HearthSecondary
                            )
                            Text(
                                text = formatCents(state.safeToSpendCents),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (state.safeToSpendCents >= 0) HearthPrimary else Color(0xFFB71C1C)
                            )
                        }
                        OutlinedButton(
                            onClick = { showBudgetDialog = true },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Baseline", fontSize = 12.sp)
                        }
                    }

                    Text(
                        text = "Paycheck ${formatCents(state.weeklyTakeHomeCents)} − Fixed Bills Reserve ${formatCents(state.fixedWeeklyReserveCents)} − Tagged ${formatCents(state.weeklyTaggedCents)}",
                        fontSize = 12.sp,
                        color = HearthSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1-Tap Quick CashTag presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTagChip("+$20 Gas", Modifier.weight(1f)) {
                            onAddCashTag(2000L, "Gas / Fuel", "Fuel", false)
                        }
                        QuickTagChip("+$45 Grocery", Modifier.weight(1f)) {
                            onAddCashTag(4500L, "Walmart / DG Run", "Grocery/Food", false)
                        }
                        QuickTagChip("+$80 Water", Modifier.weight(1f)) {
                            onAddCashTag(8000L, "Water Bill", "Bill", false)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Custom 5-Second CashTag Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it },
                            label = { Text("$ Amt") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(0.35f)
                        )
                        OutlinedTextField(
                            value = labelInput,
                            onValueChange = { labelInput = it },
                            label = { Text("What was it for?") },
                            singleLine = true,
                            modifier = Modifier.weight(0.65f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isShockInput,
                                onCheckedChange = { isShockInput = it }
                            )
                            Text("One-time shock (exclude from weekly burn)", fontSize = 12.sp, color = HearthSecondary)
                        }
                        Button(
                            onClick = {
                                val parsed = amountInput.trim().toDoubleOrNull()
                                if (parsed != null && parsed > 0.0 && labelInput.isNotBlank()) {
                                    val cents = (parsed * 100.0).roundToLong()
                                    onAddCashTag(
                                        cents,
                                        labelInput.trim(),
                                        if (isShockInput) "One-Time Shock" else "Cash/Misc",
                                        isShockInput
                                    )
                                    amountInput = ""
                                    labelInput = ""
                                    isShockInput = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HearthPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Tag")
                        }
                    }
                }
            }
        }

        // 4. Recent CashTags List
        if (state.cashTags.isNotEmpty()) {
            item {
                Text(
                    text = "RECENT CASH & EXPENSE TAGS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthSecondary,
                    letterSpacing = 0.5.sp
                )
            }
            items(state.cashTags.take(10), key = { it.id }) { tag ->
                CashTagRow(tag = tag, onDelete = { onDeleteCashTag(tag.id) })
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showWhyDialog) {
        AlertDialog(
            onDismissRequest = { showWhyDialog = false },
            title = { Text("DENNIS Explicability — Why This View?") },
            text = { Text(state.whyRationale) },
            confirmButton = {
                TextButton(onClick = { showWhyDialog = false }) { Text("Got It") }
            }
        )
    }

    if (showBudgetDialog) {
        var payStr by remember { mutableStateOf("%.2f".format(state.weeklyTakeHomeCents / 100.0)) }
        var resStr by remember { mutableStateOf("%.2f".format(state.fixedWeeklyReserveCents / 100.0)) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Weekly Cash-Flow Baseline") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = payStr,
                        onValueChange = { payStr = it },
                        label = { Text("Weekly Net Paycheck ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = resStr,
                        onValueChange = { resStr = it },
                        label = { Text("Weekly Fixed-Bills Reserve ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = ((payStr.toDoubleOrNull() ?: 659.50) * 100.0).roundToLong()
                    val r = ((resStr.toDoubleOrNull() ?: 378.50) * 100.0).roundToLong()
                    onUpdateWeeklyBudget(p, r)
                    showBudgetDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ModeChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) HearthPrimary else HearthSurfaceContainer)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else HearthOnBackground
        )
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = if (selected) Color.White.copy(alpha = 0.85f) else HearthSecondary
        )
    }
}

@Composable
private fun QuickTagChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = HearthSecondaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HearthOnSecondaryContainer)
        }
    }
}

@Composable
private fun CashTagRow(tag: CashTagEntity, onDelete: () -> Unit) {
    Surface(
        color = HearthSurfaceContainerLowest,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HearthSurfaceContainerHigh, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tag.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HearthOnBackground)
                Text(
                    text = if (tag.isOneTimeShock) "${tag.category} • Excluded from weekly burn" else tag.category,
                    fontSize = 11.sp,
                    color = HearthSecondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatCents(tag.amountCents),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthOnBackground
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Close, contentDescription = "Remove tag", tint = HearthOutline, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

fun formatCents(cents: Long): String {
    val sign = if (cents < 0) "-" else ""
    val absCents = kotlin.math.abs(cents)
    return "%s$%.2f".format(sign, absCents / 100.0)
}
