package com.example.familychorehub.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chores")
data class ChoreEntity(
    @PrimaryKey val id: String,
    val title: String,
    val assignedTo: String,
    val zoneOrRole: String,
    val routineType: String, // "Morning", "Evening", "Weekly"
    val points: Int,
    val isCompleted: Boolean,
    val completedTime: String? = null,
    val notes: String? = null,
    val dueTime: String? = null,
    val estimatedMins: Int = 15,
    val effortLevel: String = "Medium effort",
    val isAwaitingApproval: Boolean = false,
    val proofDescription: String? = null,
    val proofImagePath: String? = null
)

@Entity(tableName = "subtasks")
data class SubTaskEntity(
    @PrimaryKey val id: String,
    val choreId: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String? = null,
    val helperTip: String? = null,
    val isCompleted: Boolean = false,
    val completedTime: String? = null,
    val isPhotoStep: Boolean = false
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String, // "Organizer", "Child"
    val age: Int? = null,
    val tag: String,
    val avatarInitials: String,
    val choresLeft: Int = 0,
    val pointsEarned: Int = 0
)

@Entity(tableName = "chore_zones")
data class ChoreZoneEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val iconType: String,
    val isSelected: Boolean = true,
    val progressPercent: Int = 80,
    val isDone: Boolean = false
)

@Entity(tableName = "family_settings")
data class FamilySettingsEntity(
    @PrimaryKey val id: Int = 1,
    val familyName: String = "The Miller Family Hearth",
    val sanctuaryScore: Int = 340,
    val maxSanctuaryScore: Int = 450,
    val streakDays: Int = 5,
    val activeRewardTitle: String = "Roller Skating Outing",
    val rewardPercent: Int = 75,
    val rewardPointsNeeded: Int = 110,
    val rewardTasksLeft: Int = 4,
    val parentApprovalRequired: Boolean = true,
    val reminderChimesEnabled: Boolean = true,
    val choreResetTime: String = "6:00 AM Daily",
    val quietHours: String = "8:30 PM - 7:00 AM",
    val streakFreezeMonthly: Int = 1,
    val localDbSizeMb: String = "1.4 MB",
    val weeklyTakeHomeCents: Long = 65950L,
    val fixedWeeklyReserveCents: Long = 37850L
)

@Entity(tableName = "mode_check_ins")
data class ModeCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: Int, // 1 = Alpha (Zero-Day), 2 = Maintenance, 3 = Architect
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cash_tags")
data class CashTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val label: String,
    val category: String = "Cash/Misc",
    val isOneTimeShock: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "safe_meals")
data class SafeMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val effortTier: String, // "ZERO_DAY", "NORMAL", "BATCH"
    val prepMinutes: Int = 15,
    val ingredientsCsv: String = "",
    val isPickedTonight: Boolean = false,
    val lastServedAt: Long? = null
)
