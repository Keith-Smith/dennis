package com.example.familychorehub.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.familychorehub.data.AppDatabase
import com.example.familychorehub.data.CashTagEntity
import com.example.familychorehub.data.ChoreEntity
import com.example.familychorehub.data.ChoreZoneEntity
import com.example.familychorehub.data.FamilyChoreRepository
import com.example.familychorehub.data.FamilyMemberEntity
import com.example.familychorehub.data.FamilySettingsEntity
import com.example.familychorehub.data.ModeCheckInEntity
import com.example.familychorehub.data.SafeMealEntity
import com.example.familychorehub.data.SubTaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppSpace {
    SANCTUM,
    HEARTH
}

enum class AppTab {
    SANCTUM,
    MEALS,
    TODAY,
    FAMILY,
    TASK_DETAIL,
    SETUP,
    SETTINGS
}

data class SanctumUiState(
    val activeMode: Int = 2,
    val modeTitle: String = "Mode 2 • Maintenance Floor",
    val modeGuidance: String = "Steady cadence: 1 small order win, 1 family touchpoint, 20m guilt-free rest.",
    val whyRationale: String = "",
    val weeklyTakeHomeCents: Long = 65950L,
    val fixedWeeklyReserveCents: Long = 37850L,
    val weeklyTaggedCents: Long = 0L,
    val safeToSpendCents: Long = 28100L,
    val cashTags: List<CashTagEntity> = emptyList(),
    val pickedDinner: SafeMealEntity? = null,
    val partnerBriefDraft: String = ""
)

object DennisFloorMath {
    private const val SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L

    fun computeWeeklyTaggedCents(tags: List<CashTagEntity>, nowMs: Long = System.currentTimeMillis()): Long {
        val cutoff = nowMs - SEVEN_DAYS_MS
        return tags
            .filter { !it.isOneTimeShock && it.timestamp >= cutoff }
            .sumOf { it.amountCents }
    }

    fun computeSafeToSpendCents(
        weeklyTakeHomeCents: Long,
        fixedWeeklyReserveCents: Long,
        weeklyTaggedCents: Long
    ): Long = weeklyTakeHomeCents - fixedWeeklyReserveCents - weeklyTaggedCents

    fun buildPartnerBriefDraft(
        safeToSpendCents: Long,
        tonightMeal: SafeMealEntity?,
        backupMeals: List<SafeMealEntity>
    ): String {
        val safeDollars = "%.0f".format(safeToSpendCents / 100.0)
        val mealNames = buildList {
            if (tonightMeal != null) add(tonightMeal.name)
            addAll(backupMeals.filter { it.id != tonightMeal?.id }.take(2).map { it.name })
        }
        val dinnerLine = if (mealNames.isEmpty()) {
            "easy safe dinners queued for the girls"
        } else {
            "easy safe dinners queued for the girls (${mealNames.joinToString(", ")})"
        }
        return "Hey — mapped out bills and dinners for this week so neither of us has to stress it: fixed bills are reserved, we have ~\$$safeDollars clear wiggle room until Friday's check, and I've got $dinnerLine. Anything you want me to swap before Walmart?"
    }
}

data class TodayUiState(
    val chores: List<ChoreEntity> = emptyList(),
    val activeFilter: String = "All",
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val percentCompleted: Int = 0,
    val leoRemaining: Int = 0,
    val mayaRemaining: Int = 0,
    val pointsAvailable: Int = 80,
    val selectedDayNumber: Int = 24,
    val selectedDayLabel: String = "Thursday, Oct 24",
    val activeProfileName: String = "Sarah"
)

data class FamilyUiState(
    val sanctuaryScore: Int = 340,
    val maxScore: Int = 450,
    val streakDays: Int = 5,
    val activeReward: String = "Roller Skating Outing",
    val rewardPercent: Int = 75,
    val pointsNeeded: Int = 110,
    val tasksLeft: Int = 4,
    val activeMemberFilter: String = "Everyone",
    val zones: List<ChoreZoneEntity> = emptyList(),
    val awaitingSignOff: List<ChoreEntity> = emptyList()
)

data class DetailUiState(
    val chore: ChoreEntity? = null,
    val subtasks: List<SubTaskEntity> = emptyList(),
    val completedStepsCount: Int = 0,
    val totalStepsCount: Int = 0,
    val progressPercent: Int = 0,
    val isSubmittedForReview: Boolean = false
)

class FamilyChoreViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FamilyChoreRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = FamilyChoreRepository(db)
    }

    private val _activeSpace = MutableStateFlow(AppSpace.SANCTUM)
    val activeSpace: StateFlow<AppSpace> = _activeSpace.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.SANCTUM)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _routineFilter = MutableStateFlow("All")
    val routineFilter: StateFlow<String> = _routineFilter.asStateFlow()

    private val _familyFilter = MutableStateFlow("Everyone")
    val familyFilter: StateFlow<String> = _familyFilter.asStateFlow()

    private val _selectedDayNumber = MutableStateFlow(24)
    val selectedDayNumber: StateFlow<Int> = _selectedDayNumber.asStateFlow()

    private val _selectedDayLabel = MutableStateFlow("Thursday, Oct 24")
    val selectedDayLabel: StateFlow<String> = _selectedDayLabel.asStateFlow()

    private val _activeProfile = MutableStateFlow("Sarah")
    val activeProfile: StateFlow<String> = _activeProfile.asStateFlow()

    private val _selectedChoreId = MutableStateFlow("detail_1")
    val selectedChoreId: StateFlow<String> = _selectedChoreId.asStateFlow()

    val allChores: StateFlow<List<ChoreEntity>> = repository.getAllChores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val awaitingApprovalChores: StateFlow<List<ChoreEntity>> = repository.getAwaitingApprovalChores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val familyMembers: StateFlow<List<FamilyMemberEntity>> = repository.getMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val choreZones: StateFlow<List<ChoreZoneEntity>> = repository.getZones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val familySettings: StateFlow<FamilySettingsEntity> = repository.getSettings()
        .combine(MutableStateFlow(FamilySettingsEntity())) { s, default -> s ?: default }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FamilySettingsEntity())

    val latestModeCheckIn: StateFlow<ModeCheckInEntity?> = repository.getLatestModeCheckIn()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cashTags: StateFlow<List<CashTagEntity>> = repository.getAllCashTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val safeMeals: StateFlow<List<SafeMealEntity>> = repository.getAllSafeMeals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sanctumUiState: StateFlow<SanctumUiState> = combine(
        latestModeCheckIn,
        familySettings,
        cashTags,
        safeMeals
    ) { checkIn, settings, tags, meals ->
        val mode = checkIn?.mode ?: 2
        val (title, guidance, why) = when (mode) {
            1 -> Triple(
                "Mode 1 • Protocol Alpha (Zero-Day)",
                "Floor Only: Medications taken • Girls fed & safe • Basic hygiene met. Hitting these three = 100% successful day. Guilt is unauthorized.",
                "DENNIS is running Protocol Alpha because Mode 1 (Zero-Day) was selected. Non-essential backlog is hidden and Hearth dinner picks default to 5–10 minute Zero-Day safe meals to protect recovery."
            )
            3 -> Triple(
                "Mode 3 • Architect Flow",
                "High-focus window active. Execute 1 flagship milestone without opening a 3rd project folder; step down before 11:00 PM.",
                "DENNIS is surfacing full cash-flow telemetry and active milestones while enforcing your WIP cap (1–2 flagships) and late-night burnout guardrail."
            )
            else -> Triple(
                "Mode 2 • Maintenance Rhythm",
                "Steady Micro-Services: 1 small order step • 15m family/project touchpoint • 20m disconnected rest with zero guilt.",
                "DENNIS defaults to Mode 2 (Maintenance) so daily cash visibility and tonight's dinner take under 10 seconds without overwhelming executive bandwidth."
            )
        }
        val weeklyTagged = DennisFloorMath.computeWeeklyTaggedCents(tags)
        val safeCents = DennisFloorMath.computeSafeToSpendCents(
            settings.weeklyTakeHomeCents,
            settings.fixedWeeklyReserveCents,
            weeklyTagged
        )
        val picked = meals.firstOrNull { it.isPickedTonight } ?: meals.firstOrNull()
        val brief = DennisFloorMath.buildPartnerBriefDraft(safeCents, picked, meals)

        SanctumUiState(
            activeMode = mode,
            modeTitle = title,
            modeGuidance = guidance,
            whyRationale = why,
            weeklyTakeHomeCents = settings.weeklyTakeHomeCents,
            fixedWeeklyReserveCents = settings.fixedWeeklyReserveCents,
            weeklyTaggedCents = weeklyTagged,
            safeToSpendCents = safeCents,
            cashTags = tags,
            pickedDinner = picked,
            partnerBriefDraft = brief
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SanctumUiState())

    val todayUiState: StateFlow<TodayUiState> = combine(
        allChores,
        _routineFilter,
        _selectedDayNumber,
        _selectedDayLabel,
        _activeProfile
    ) { chores, filter, dayNum, dayLabel, profile ->
        val nonWeeklyChores = chores.filter { it.routineType in listOf("Morning", "Evening") }
        val filtered = when (filter) {
            "Morning" -> nonWeeklyChores.filter { it.routineType == "Morning" }
            "Evening" -> nonWeeklyChores.filter { it.routineType == "Evening" }
            "Mine only" -> nonWeeklyChores.filter { it.assignedTo == profile || (profile == "Sarah" && it.assignedTo == "Maya") }
            else -> nonWeeklyChores
        }
        val completed = nonWeeklyChores.count { it.isCompleted }
        val total = nonWeeklyChores.size
        val percent = if (total > 0) (completed * 100) / total else 0
        val leoRem = nonWeeklyChores.filter { it.assignedTo == "Leo" }.count { !it.isCompleted }
        val mayaRem = nonWeeklyChores.filter { it.assignedTo == "Maya" }.count { !it.isCompleted }

        TodayUiState(
            chores = filtered,
            activeFilter = filter,
            completedCount = completed,
            totalCount = total,
            percentCompleted = percent,
            leoRemaining = leoRem,
            mayaRemaining = mayaRem,
            pointsAvailable = 80,
            selectedDayNumber = dayNum,
            selectedDayLabel = dayLabel,
            activeProfileName = profile
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodayUiState())

    val familyUiState: StateFlow<FamilyUiState> = combine(
        familySettings,
        choreZones,
        awaitingApprovalChores,
        _familyFilter
    ) { settings, zones, awaiting, filter ->
        FamilyUiState(
            sanctuaryScore = settings.sanctuaryScore,
            maxScore = settings.maxSanctuaryScore,
            streakDays = settings.streakDays,
            activeReward = settings.activeRewardTitle,
            rewardPercent = settings.rewardPercent,
            pointsNeeded = settings.rewardPointsNeeded,
            tasksLeft = settings.rewardTasksLeft,
            activeMemberFilter = filter,
            zones = zones,
            awaitingSignOff = awaiting
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FamilyUiState())

    val detailSubtasks: StateFlow<List<SubTaskEntity>> = _selectedChoreId
        .combine(repository.getSubTasks("detail_1")) { _, subtasks -> subtasks }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detailUiState: StateFlow<DetailUiState> = combine(
        allChores,
        _selectedChoreId,
        detailSubtasks
    ) { chores, choreId, subtasks ->
        val chore = chores.find { it.id == choreId } ?: chores.find { it.id == "detail_1" }
        val doneCount = subtasks.count { it.isCompleted }
        val totalCount = subtasks.size
        val percent = if (totalCount > 0) (doneCount * 100) / totalCount else 0
        DetailUiState(
            chore = chore,
            subtasks = subtasks,
            completedStepsCount = doneCount,
            totalStepsCount = totalCount,
            progressPercent = percent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState())

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectSpace(space: AppSpace) {
        _activeSpace.value = space
        _currentTab.value = when (space) {
            AppSpace.SANCTUM -> AppTab.SANCTUM
            AppSpace.HEARTH -> AppTab.MEALS
        }
    }

    fun setOperatingMode(mode: Int, note: String = "") {
        viewModelScope.launch {
            repository.recordModeCheckIn(mode, note)
            if (mode == 1) {
                val zeroDayMeal = safeMeals.value.firstOrNull { it.effortTier == "ZERO_DAY" }
                if (zeroDayMeal != null) {
                    repository.pickMealForTonight(zeroDayMeal.id)
                }
            }
        }
    }

    fun addCashTag(amountCents: Long, label: String, category: String, isOneTimeShock: Boolean) {
        viewModelScope.launch {
            repository.addCashTag(amountCents, label, category, isOneTimeShock)
        }
    }

    fun deleteCashTag(id: Long) {
        viewModelScope.launch {
            repository.deleteCashTag(id)
        }
    }

    fun updateWeeklyBudget(weeklyTakeHomeCents: Long, fixedWeeklyReserveCents: Long) {
        viewModelScope.launch {
            val curr = familySettings.value
            repository.updateSettings(
                curr.copy(
                    weeklyTakeHomeCents = weeklyTakeHomeCents,
                    fixedWeeklyReserveCents = fixedWeeklyReserveCents
                )
            )
        }
    }

    fun pickSafeMealForTonight(mealId: Long) {
        viewModelScope.launch {
            repository.pickMealForTonight(mealId)
        }
    }

    fun autoRotateDinnerForMode() {
        viewModelScope.launch {
            val meals = safeMeals.value
            if (meals.isEmpty()) return@launch
            val mode = latestModeCheckIn.value?.mode ?: 2
            val pool = if (mode == 1) {
                meals.filter { it.effortTier == "ZERO_DAY" }.ifEmpty { meals }
            } else {
                meals
            }
            val currentIdx = pool.indexOfFirst { it.isPickedTonight }
            val nextMeal = pool[(currentIdx + 1) % pool.size]
            repository.pickMealForTonight(nextMeal.id)
        }
    }

    fun addSafeMeal(name: String, effortTier: String, prepMinutes: Int, ingredientsCsv: String) {
        viewModelScope.launch {
            repository.addSafeMeal(name, effortTier, prepMinutes, ingredientsCsv)
        }
    }

    fun deleteSafeMeal(id: Long) {
        viewModelScope.launch {
            repository.deleteSafeMeal(id)
        }
    }

    fun setRoutineFilter(filter: String) {
        _routineFilter.value = filter
    }

    fun setFamilyFilter(filter: String) {
        _familyFilter.value = filter
    }

    fun toggleChore(choreId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleChoreCompletion(choreId, currentStatus)
        }
    }

    fun toggleSubTask(subtaskId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleSubTask(subtaskId, currentStatus)
        }
    }

    fun approveChore(choreId: String) {
        viewModelScope.launch {
            repository.approveChore(choreId)
        }
    }

    fun toggleZone(zoneId: String, currentSelected: Boolean) {
        viewModelScope.launch {
            repository.toggleZone(zoneId, currentSelected)
        }
    }

    fun openChoreDetail(choreId: String) {
        _selectedChoreId.value = choreId
        _currentTab.value = AppTab.TASK_DETAIL
    }

    fun addQuickChore(title: String, assignedTo: String, routineType: String, points: Int) {
        viewModelScope.launch {
            repository.addChore(title, assignedTo, routineType, points)
        }
    }

    fun addMember(name: String, age: Int?, tag: String) {
        viewModelScope.launch {
            repository.addFamilyMember(name, age, tag)
        }
    }

    fun updateMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            repository.updateFamilyMember(member)
        }
    }

    fun deleteMember(memberId: String) {
        viewModelScope.launch {
            repository.deleteFamilyMember(memberId)
        }
    }

    fun addCustomZone(name: String, description: String, iconType: String) {
        viewModelScope.launch {
            repository.addZone(name, description, iconType)
        }
    }

    fun reassignChore(choreId: String, newAssignee: String) {
        viewModelScope.launch {
            repository.reassignChore(choreId, newAssignee)
        }
    }

    fun submitChoreForApproval(choreId: String) {
        viewModelScope.launch {
            repository.submitChoreForApproval(choreId)
        }
    }

    fun requestHelpOnChore(choreId: String, note: String) {
        viewModelScope.launch {
            repository.requestHelpOnChore(choreId, note)
        }
    }

    fun toggleParentApproval(enabled: Boolean) {
        viewModelScope.launch {
            val curr = familySettings.value
            repository.updateSettings(curr.copy(parentApprovalRequired = enabled))
        }
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch {
            val curr = familySettings.value
            repository.updateSettings(curr.copy(reminderChimesEnabled = enabled))
        }
    }

    fun selectDay(dayName: String, dayNumber: Int) {
        _selectedDayNumber.value = dayNumber
        val fullDayName = when (dayName) {
            "M" -> "Monday, Oct $dayNumber"
            "T" -> if (dayNumber == 22) "Tuesday, Oct 22" else "Thursday, Oct 24"
            "W" -> "Wednesday, Oct $dayNumber"
            "F" -> "Friday, Oct $dayNumber"
            "S" -> if (dayNumber == 26) "Saturday, Oct 26" else "Sunday, Oct 27"
            else -> "$dayName, Oct $dayNumber"
        }
        _selectedDayLabel.value = fullDayName
    }

    fun setActiveProfile(profileName: String) {
        _activeProfile.value = profileName
    }

    fun updateChoreResetTime(time: String) {
        viewModelScope.launch {
            val curr = familySettings.value
            repository.updateSettings(curr.copy(choreResetTime = time))
        }
    }

    fun updateQuietHours(hours: String) {
        viewModelScope.launch {
            val curr = familySettings.value
            repository.updateSettings(curr.copy(quietHours = hours))
        }
    }

    fun getChoresCsv(): String {
        val chores = allChores.value
        val sb = StringBuilder()
        sb.append("ID,Title,Assignee,Routine,Points,Status,CompletionTime,Effort,Notes\n")
        chores.forEach { c ->
            val status = if (c.isCompleted) "Completed" else "Pending"
            val notes = (c.notes ?: "").replace("\"", "\"\"")
            sb.append("${c.id},\"${c.title}\",\"${c.assignedTo}\",\"${c.routineType}\",${c.points},\"$status\",\"${c.completedTime ?: ""}\",\"${c.effortLevel ?: ""}\",\"$notes\"\n")
        }
        return sb.toString()
    }
}
