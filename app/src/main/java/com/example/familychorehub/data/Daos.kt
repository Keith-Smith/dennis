package com.example.familychorehub.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChoreDao {
    @Query("SELECT * FROM chores")
    fun getAllChores(): Flow<List<ChoreEntity>>

    @Query("SELECT * FROM chores WHERE id = :id LIMIT 1")
    fun getChoreById(id: String): Flow<ChoreEntity?>

    @Query("SELECT * FROM chores WHERE isAwaitingApproval = 1")
    fun getAwaitingApprovalChores(): Flow<List<ChoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChores(chores: List<ChoreEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChore(chore: ChoreEntity)

    @Update
    suspend fun updateChore(chore: ChoreEntity)

    @Query("UPDATE chores SET isCompleted = :completed, completedTime = :completedTime WHERE id = :choreId")
    suspend fun updateCompletion(choreId: String, completed: Boolean, completedTime: String?): Int

    @Query("UPDATE chores SET isAwaitingApproval = 0, isCompleted = 1 WHERE id = :choreId")
    suspend fun approveChore(choreId: String): Int

    @Query("UPDATE chores SET assignedTo = :newAssignee WHERE id = :choreId")
    suspend fun reassignChore(choreId: String, newAssignee: String): Int

    @Query("UPDATE chores SET isAwaitingApproval = 1 WHERE id = :choreId")
    suspend fun submitForApproval(choreId: String): Int

    @Query("UPDATE chores SET notes = :notes WHERE id = :choreId")
    suspend fun updateChoreNotes(choreId: String, notes: String): Int
}

@Dao
interface SubTaskDao {
    @Query("SELECT * FROM subtasks WHERE choreId = :choreId ORDER BY stepNumber ASC")
    fun getSubTasksForChore(choreId: String): Flow<List<SubTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubTasks(subtasks: List<SubTaskEntity>)

    @Query("UPDATE subtasks SET isCompleted = :completed, completedTime = :completedTime WHERE id = :subtaskId")
    suspend fun updateSubTaskCompletion(subtaskId: String, completed: Boolean, completedTime: String?): Int
}

@Dao
interface FamilyDao {
    @Query("SELECT * FROM family_members")
    fun getMembers(): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<FamilyMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity)

    @Update
    suspend fun updateMember(member: FamilyMemberEntity): Int

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMember(id: String): Int
}

@Dao
interface ZoneDao {
    @Query("SELECT * FROM chore_zones")
    fun getZones(): Flow<List<ChoreZoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZones(zones: List<ChoreZoneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZone(zone: ChoreZoneEntity)

    @Query("UPDATE chore_zones SET isSelected = :selected WHERE id = :zoneId")
    suspend fun updateZoneSelected(zoneId: String, selected: Boolean): Int
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM family_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<FamilySettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: FamilySettingsEntity)

    @Update
    suspend fun updateSettings(settings: FamilySettingsEntity)
}

@Dao
interface DennisDao {
    @Query("SELECT * FROM mode_check_ins ORDER BY timestamp DESC LIMIT 1")
    fun getLatestModeCheckIn(): Flow<ModeCheckInEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModeCheckIn(checkIn: ModeCheckInEntity)

    @Query("SELECT * FROM cash_tags ORDER BY timestamp DESC")
    fun getAllCashTags(): Flow<List<CashTagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashTag(tag: CashTagEntity)

    @Query("DELETE FROM cash_tags WHERE id = :id")
    suspend fun deleteCashTag(id: Long)

    @Query("SELECT * FROM safe_meals ORDER BY id ASC")
    fun getAllSafeMeals(): Flow<List<SafeMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeMeals(meals: List<SafeMealEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeMeal(meal: SafeMealEntity)

    @Query("UPDATE safe_meals SET isPickedTonight = CASE WHEN id = :mealId THEN 1 ELSE 0 END, lastServedAt = CASE WHEN id = :mealId THEN :servedAt ELSE lastServedAt END")
    suspend fun pickMealForTonight(mealId: Long, servedAt: Long)

    @Query("DELETE FROM safe_meals WHERE id = :id")
    suspend fun deleteSafeMeal(id: Long)
}
