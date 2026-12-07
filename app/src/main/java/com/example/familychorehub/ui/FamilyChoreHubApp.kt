package com.example.familychorehub.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.familychorehub.theme.HearthBackground
import com.example.familychorehub.ui.components.DennisSpaceSwitcher
import com.example.familychorehub.ui.components.HearthBottomNavBar
import com.example.familychorehub.ui.screens.*

@Composable
fun FamilyChoreHubApp(
    viewModel: FamilyChoreViewModel = viewModel()
) {
    val activeSpace by viewModel.activeSpace.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val sanctumState by viewModel.sanctumUiState.collectAsState()
    val safeMeals by viewModel.safeMeals.collectAsState()
    val todayState by viewModel.todayUiState.collectAsState()
    val familyState by viewModel.familyUiState.collectAsState()
    val detailState by viewModel.detailUiState.collectAsState()
    val members by viewModel.familyMembers.collectAsState()
    val zones by viewModel.choreZones.collectAsState()
    val settings by viewModel.familySettings.collectAsState()

    Scaffold(
        topBar = {
            DennisSpaceSwitcher(
                activeSpace = activeSpace,
                onSpaceSelected = { viewModel.selectSpace(it) }
            )
        },
        bottomBar = {
            HearthBottomNavBar(
                activeSpace = activeSpace,
                selectedTab = currentTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        containerColor = HearthBackground,
        modifier = Modifier.fillMaxSize().safeDrawingPadding()
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (currentTab) {
                AppTab.SANCTUM -> {
                    SanctumScreen(
                        state = sanctumState,
                        onSetMode = { mode, note -> viewModel.setOperatingMode(mode, note) },
                        onAddCashTag = { cents, label, cat, isShock ->
                            viewModel.addCashTag(cents, label, cat, isShock)
                        },
                        onDeleteCashTag = { viewModel.deleteCashTag(it) },
                        onUpdateWeeklyBudget = { pay, res -> viewModel.updateWeeklyBudget(pay, res) },
                        onAutoPickDinnerForMode = { viewModel.autoRotateDinnerForMode() }
                    )
                }
                AppTab.MEALS -> {
                    HearthMealsScreen(
                        meals = safeMeals,
                        activeMode = sanctumState.activeMode,
                        onPickTonight = { viewModel.pickSafeMealForTonight(it) },
                        onAddSafeMeal = { name, tier, mins, ing ->
                            viewModel.addSafeMeal(name, tier, mins, ing)
                        },
                        onDeleteSafeMeal = { viewModel.deleteSafeMeal(it) }
                    )
                }
                AppTab.TODAY -> {
                    TodaysChoresScreen(
                        state = todayState,
                        onFilterChange = { viewModel.setRoutineFilter(it) },
                        onToggleChore = { id, status -> viewModel.toggleChore(id, status) },
                        onChoreClick = { viewModel.openChoreDetail(it) },
                        onQuickAdd = { title, assignee, routine, points ->
                            viewModel.addQuickChore(title, assignee, routine, points)
                        },
                        onSelectDay = { dayName, dayNumber -> viewModel.selectDay(dayName, dayNumber) },
                        onSelectProfile = { viewModel.setActiveProfile(it) }
                    )
                }
                AppTab.FAMILY -> {
                    HouseholdProgressScreen(
                        state = familyState,
                        onMemberFilterSelect = { viewModel.setFamilyFilter(it) },
                        onApproveChore = { viewModel.approveChore(it) },
                        onChoreClick = { viewModel.openChoreDetail(it) }
                    )
                }
                AppTab.TASK_DETAIL -> {
                    TaskDetailScreen(
                        state = detailState,
                        onBackClick = { viewModel.selectTab(AppTab.TODAY) },
                        onToggleSubTask = { id, status -> viewModel.toggleSubTask(id, status) },
                        onReassignChore = { id, newAssignee -> viewModel.reassignChore(id, newAssignee) },
                        onRequestHelp = { id, note -> viewModel.requestHelpOnChore(id, note) },
                        onSubmitForReview = { id -> viewModel.submitChoreForApproval(id) }
                    )
                }
                AppTab.SETUP -> {
                    SetupFamilyZonesScreen(
                        members = members,
                        zones = zones,
                        onToggleZone = { id, status -> viewModel.toggleZone(id, status) },
                        onAddMember = { name, age, tag -> viewModel.addMember(name, age, tag) },
                        onEditMember = { member -> viewModel.updateMember(member) },
                        onDeleteMember = { id -> viewModel.deleteMember(id) },
                        onAddZone = { name, desc, icon -> viewModel.addCustomZone(name, desc, icon) },
                        onContinue = { viewModel.selectTab(AppTab.TODAY) }
                    )
                }
                AppTab.SETTINGS -> {
                    SettingsSyncScreen(
                        settings = settings,
                        onToggleParentApproval = { viewModel.toggleParentApproval(it) },
                        onToggleReminders = { viewModel.toggleReminders(it) },
                        onUpdateResetTime = { viewModel.updateChoreResetTime(it) },
                        onUpdateQuietHours = { viewModel.updateQuietHours(it) },
                        onExportCsv = { viewModel.getChoresCsv() }
                    )
                }
            }
        }
    }
}
