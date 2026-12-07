package com.example.familychorehub.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FamilyChoreRepository(private val database: AppDatabase) {
    private val choreDao = database.choreDao()
    private val subTaskDao = database.subTaskDao()
    private val familyDao = database.familyDao()
    private val zoneDao = database.zoneDao()
    private val settingsDao = database.settingsDao()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val currentChores = choreDao.getAllChores().first()
        if (currentChores.isEmpty()) {
            val initialChores = listOf(
                ChoreEntity("c1", "Make Bed & Open Blinds", "Leo", "Leo", "Morning", 10, true, "Done 7:45 AM"),
                ChoreEntity("c2", "Empty Dishwasher", "Maya", "Kitchen zone", "Morning", 15, false),
                ChoreEntity("c3", "Feed & Water Pepper 🐾", "Leo", "Pets", "Morning", 10, false),
                ChoreEntity("c4", "Pack School Backpack", "Maya", "Maya", "Morning", 10, true, "Done 8:10 AM"),
                ChoreEntity("c5", "Clear Dinner Table", "Shared", "Dining area", "Evening", 15, false),
                ChoreEntity("c6", "Fold Laundry Basket", "Maya", "Upstairs", "Evening", 25, false),
                ChoreEntity("c7", "15m Quick Room Tidy", "Leo", "Leo's room", "Evening", 15, false),
                ChoreEntity("c8", "Set Out Clothes for Tomorrow", "Leo", "Wardrobe", "Evening", 10, false),
                ChoreEntity(
                    "detail_1",
                    "Deep Clean Bedroom & Organize Bookshelf",
                    "Maya",
                    "Upstairs Room 2",
                    "Weekly",
                    50,
                    false,
                    dueTime = "Due Today, 5:00 PM",
                    estimatedMins = 30,
                    effortLevel = "Medium effort",
                    notes = "Great effort on Tuesday! Remember to check under the desk for loose school notebooks before you vacuum."
                ),
                ChoreEntity(
                    "signoff_1",
                    "Leo cleaned the fish tank",
                    "Leo",
                    "Living Sanctuary",
                    "Afternoon",
                    30,
                    false,
                    isAwaitingApproval = true,
                    proofDescription = "Gave Bubbles fresh water and cleaned the glass."
                ),
                ChoreEntity(
                    "signoff_2",
                    "Maya folded guest linens",
                    "Maya",
                    "Upstairs Closet",
                    "Afternoon",
                    25,
                    false,
                    isAwaitingApproval = true,
                    proofDescription = "Bleached by outer water and neatly stacked in hall closet."
                )
            )
            choreDao.insertChores(initialChores)

            val initialSubtasks = listOf(
                SubTaskEntity("s1", "detail_1", 1, "Strip bedsheets & toss into laundry hamper", "Completed • Fresh sheets prepared in hall closet", null, true, "2:15 PM"),
                SubTaskEntity("s2", "detail_1", 2, "Dust headboard and bedside nightstand", "Completed • Microfiber cloth used", null, true, "2:30 PM"),
                SubTaskEntity("s3", "detail_1", 3, "Organize graphic novels and school books on shelf by color/size", "Stack upright with spine facing outwards.", "Helper Tip: Place larger binders & hardcovers on bottom shelf for balance.", false, null),
                SubTaskEntity("s4", "detail_1", 4, "Vacuum rug and corners under bed", "Move desk chair out of room first", null, false, null),
                SubTaskEntity("s5", "detail_1", 5, "Snap completion photo for verification", "Show bookshelf arrangement and tidy floor", null, false, null, isPhotoStep = true)
            )
            subTaskDao.insertSubTasks(initialSubtasks)

            val initialMembers = listOf(
                FamilyMemberEntity("m1", "Sarah", "Organizer", null, "Full permissions & routines", "S", 0, 120),
                FamilyMemberEntity("m2", "Maya", "Child", 10, "Chores & Rewards", "M", 2, 140),
                FamilyMemberEntity("m3", "Leo", "Child", 7, "Micro-tasks", "L", 2, 110)
            )
            familyDao.insertMembers(initialMembers)

            val initialZones = listOf(
                ChoreZoneEntity("z1", "Bedroom & Living", "Tidying & dust", "bed", true, 85, false),
                ChoreZoneEntity("z2", "Pet Care", "Pepper the dog", "pets", true, 100, true),
                ChoreZoneEntity("z3", "Kitchen & Dining", "Dishes & counters", "dining", true, 60, false),
                ChoreZoneEntity("z4", "School & Study", "Bags & homework desk", "school", true, 90, false),
                ChoreZoneEntity("z5", "Garden & Yard", "Watering & patio", "yard", false, 0, false),
                ChoreZoneEntity("z6", "Bath & Laundry", "Hampers & towels", "bath", false, 0, false)
            )
            zoneDao.insertZones(initialZones)

            val initialSettings = FamilySettingsEntity()
            settingsDao.insertSettings(initialSettings)
        }
    }

    fun getAllChores(): Flow<List<ChoreEntity>> = choreDao.getAllChores()
    fun getChoreById(id: String): Flow<ChoreEntity?> = choreDao.getChoreById(id)
    fun getAwaitingApprovalChores(): Flow<List<ChoreEntity>> = choreDao.getAwaitingApprovalChores()
    fun getSubTasks(choreId: String): Flow<List<SubTaskEntity>> = subTaskDao.getSubTasksForChore(choreId)
    fun getMembers(): Flow<List<FamilyMemberEntity>> = familyDao.getMembers()
    fun getZones(): Flow<List<ChoreZoneEntity>> = zoneDao.getZones()
    fun getSettings(): Flow<FamilySettingsEntity?> = settingsDao.getSettings()

    suspend fun toggleChoreCompletion(choreId: String, currentStatus: Boolean) {
        val newStatus = !currentStatus
        val timeString = if (newStatus) "Done Just now" else null
        choreDao.updateCompletion(choreId, newStatus, timeString)
    }

    suspend fun toggleSubTask(subtaskId: String, currentStatus: Boolean) {
        val newStatus = !currentStatus
        val timeString = if (newStatus) "Done Just now" else null
        subTaskDao.updateSubTaskCompletion(subtaskId, newStatus, timeString)
    }

    suspend fun approveChore(choreId: String) {
        choreDao.approveChore(choreId)
    }

    suspend fun toggleZone(zoneId: String, currentSelected: Boolean) {
        zoneDao.updateZoneSelected(zoneId, !currentSelected)
    }

    suspend fun addFamilyMember(name: String, age: Int?, tag: String) {
        val newMember = FamilyMemberEntity(
            id = "m_${System.currentTimeMillis()}",
            name = name,
            role = if (age != null) "Child" else "Organizer",
            age = age,
            tag = tag,
            avatarInitials = name.take(1).uppercase()
        )
        familyDao.insertMember(newMember)
    }

    suspend fun updateFamilyMember(member: FamilyMemberEntity) {
        familyDao.updateMember(member)
    }

    suspend fun deleteFamilyMember(memberId: String) {
        familyDao.deleteMember(memberId)
    }

    suspend fun addZone(name: String, description: String, iconType: String) {
        val newZone = ChoreZoneEntity(
            id = "z_${System.currentTimeMillis()}",
            name = name,
            description = description,
            iconType = iconType,
            isSelected = true,
            progressPercent = 0,
            isDone = false
        )
        zoneDao.insertZone(newZone)
    }

    suspend fun reassignChore(choreId: String, newAssignee: String) {
        choreDao.reassignChore(choreId, newAssignee)
    }

    suspend fun submitChoreForApproval(choreId: String) {
        choreDao.submitForApproval(choreId)
    }

    suspend fun requestHelpOnChore(choreId: String, note: String) {
        choreDao.updateChoreNotes(choreId, note)
    }

    suspend fun addChore(title: String, assignedTo: String, routineType: String, points: Int) {
        val newChore = ChoreEntity(
            id = "c_${System.currentTimeMillis()}",
            title = title,
            assignedTo = assignedTo,
            zoneOrRole = "$assignedTo's task",
            routineType = routineType,
            points = points,
            isCompleted = false
        )
        choreDao.insertChore(newChore)
    }

    suspend fun updateSettings(settings: FamilySettingsEntity) {
        settingsDao.updateSettings(settings)
    }
}
