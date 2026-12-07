package com.example.familychorehub.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.familychorehub.data.AppDatabase
import com.example.familychorehub.data.ChoreEntity
import com.example.familychorehub.data.ChoreZoneEntity
import com.example.familychorehub.data.FamilyChoreRepository
import com.example.familychorehub.data.FamilyMemberEntity
import com.example.familychorehub.data.FamilySettingsEntity
import com.example.familychorehub.data.SubTaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    TODAY,
    FAMILY,
    TASK_DETAIL,
    SETUP,
    SETTINGS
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

    private val _currentTab = MutableStateFlow(AppTab.TODAY)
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
