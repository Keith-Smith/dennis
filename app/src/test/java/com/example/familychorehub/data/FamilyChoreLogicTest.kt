package com.example.familychorehub.data

import com.example.familychorehub.ui.DennisFloorMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyChoreLogicTest {

    @Test
    fun testTodayChoreFiltering_morningOnly() {
        val chores = listOf(
            ChoreEntity(id = "1", title = "Make Bed", assignedTo = "Leo", routineType = "Morning", zoneOrRole = "Bedroom", points = 10, isCompleted = true),
            ChoreEntity(id = "2", title = "Feed Pets", assignedTo = "Leo", routineType = "Morning", zoneOrRole = "Pets", points = 10, isCompleted = false),
            ChoreEntity(id = "3", title = "Clear Table", assignedTo = "Shared", routineType = "Evening", zoneOrRole = "Dining", points = 15, isCompleted = false)
        )
        val morningOnly = chores.filter { it.routineType == "Morning" }
        assertEquals(2, morningOnly.size)
        assertTrue(morningOnly.all { it.routineType == "Morning" })
    }

    @Test
    fun testTodayChoreFiltering_mineOnly() {
        val chores = listOf(
            ChoreEntity(id = "1", title = "Make Bed", assignedTo = "Leo", routineType = "Morning", zoneOrRole = "Bedroom", points = 10, isCompleted = true),
            ChoreEntity(id = "2", title = "Empty Dishwasher", assignedTo = "Maya", routineType = "Morning", zoneOrRole = "Kitchen", points = 15, isCompleted = false),
            ChoreEntity(id = "3", title = "Pack Backpack", assignedTo = "Maya", routineType = "Morning", zoneOrRole = "Hallway", points = 10, isCompleted = true)
        )
        val mayaOnly = chores.filter { it.assignedTo == "Maya" }
        assertEquals(2, mayaOnly.size)
        assertEquals(1, mayaOnly.count { !it.isCompleted })
    }

    @Test
    fun testCompletionPercentage_calculation() {
        val completed = 3
        val total = 10
        val percent = (completed * 100) / total
        assertEquals(30, percent)
    }

    @Test
    fun testSanctuaryScore_progressRatio() {
        val score = 340
        val maxScore = 450
        val ratio = score.toFloat() / maxScore.toFloat()
        assertTrue(ratio > 0.75f && ratio < 0.76f)
    }

    @Test
    fun testAwaitingApproval_pointsCalculation() {
        val pendingChores = listOf(
            ChoreEntity(id = "a", title = "Fold Laundry", assignedTo = "Leo", routineType = "Weekly", zoneOrRole = "Laundry", points = 15, isCompleted = false, isAwaitingApproval = true),
            ChoreEntity(id = "b", title = "Weed Garden", assignedTo = "Maya", routineType = "Weekly", zoneOrRole = "Garden", points = 25, isCompleted = false, isAwaitingApproval = true)
        )
        val totalPendingPoints = pendingChores.sumOf { it.points }
        assertEquals(40, totalPendingPoints)
    }

    @Test
    fun testSubTaskProgress_updatesAccurately() {
        val subtasks = listOf(
            SubTaskEntity("s1", "chore_1", 1, "Rinse bowls", isCompleted = true),
            SubTaskEntity("s2", "chore_1", 2, "Load bottom rack", isCompleted = true),
            SubTaskEntity("s3", "chore_1", 3, "Add detergent tab", isCompleted = false),
            SubTaskEntity("s4", "chore_1", 4, "Start normal cycle", isCompleted = false)
        )
        val doneCount = subtasks.count { it.isCompleted }
        val percent = (doneCount * 100) / subtasks.size
        assertEquals(2, doneCount)
        assertEquals(50, percent)
    }

    @Test
    fun testSafeToSpend_excludesOneTimeShocksAndExpiredTags() {
        val now = 1_800_000_000_000L
        val tenDaysAgo = now - (10L * 24L * 60L * 60L * 1000L)
        val tags = listOf(
            CashTagEntity(id = 1, amountCents = 2000L, label = "Gas", timestamp = now - 1000L),
            CashTagEntity(id = 2, amountCents = 4500L, label = "Walmart", timestamp = now - 2000L),
            CashTagEntity(id = 3, amountCents = 46500L, label = "Water Leak Repair", isOneTimeShock = true, timestamp = now - 3000L),
            CashTagEntity(id = 4, amountCents = 8000L, label = "Old Water Bill", timestamp = tenDaysAgo)
        )
        val weeklyTagged = DennisFloorMath.computeWeeklyTaggedCents(tags, nowMs = now)
        assertEquals(6500L, weeklyTagged)

        val safeCents = DennisFloorMath.computeSafeToSpendCents(
            weeklyTakeHomeCents = 65950L,
            fixedWeeklyReserveCents = 37850L,
            weeklyTaggedCents = weeklyTagged
        )
        assertEquals(21600L, safeCents)
    }

    @Test
    fun testPartnerBrief_includesSafeBufferAndPickedMeals() {
        val tonight = SafeMealEntity(id = 1, name = "Soft Tacos", effortTier = "NORMAL", isPickedTonight = true)
        val others = listOf(
            tonight,
            SafeMealEntity(id = 2, name = "Chicken Nuggets", effortTier = "ZERO_DAY"),
            SafeMealEntity(id = 3, name = "Cheese Quesadillas", effortTier = "ZERO_DAY")
        )
        val brief = DennisFloorMath.buildPartnerBriefDraft(14000L, tonight, others)
        assertTrue(brief.contains("~$140"))
        assertTrue(brief.contains("Soft Tacos, Chicken Nuggets, Cheese Quesadillas"))
        assertTrue(brief.contains("Anything you want me to swap"))
    }
}
