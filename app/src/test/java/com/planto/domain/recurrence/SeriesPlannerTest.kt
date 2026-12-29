package com.planto.domain.recurrence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class SeriesPlannerTest {

	@Test
	fun testWeeklyMonWedCreatedMonday() {
		val rule = Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
		val anchor = LocalDate.of(2026, 3, 2) // Monday
		val today = LocalDate.of(2026, 3, 2)
		val cal = CalendarSystem.GREGORIAN

		val plan = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = anchor.minusDays(1),
			lastSyncDay = today.minusDays(1),
			today = today,
			occurrences = emptyList()
		)

		// Expected: creates Monday (today) and Wednesday (next future)
		assertEquals(listOf(LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 4)), plan.createDays)
		assertEquals(emptyList<Long>(), plan.removeIds)
		assertEquals(LocalDate.of(2026, 3, 4), plan.generatedUntil)
		assertEquals(today, plan.lastSyncDay)
	}

	@Test
	fun testCompleteWedOnMonday() {
		val rule = Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
		val anchor = LocalDate.of(2026, 3, 2) // Monday
		val today = LocalDate.of(2026, 3, 2)
		val cal = CalendarSystem.GREGORIAN

		// Existing: Monday (active), Wednesday (completed)
		val occurrences = listOf(
			Occurrence(taskId = 1L, occurrenceDay = LocalDate.of(2026, 3, 2), dueDay = LocalDate.of(2026, 3, 2), isCompleted = false, isArchived = false, isPristine = true),
			Occurrence(taskId = 2L, occurrenceDay = LocalDate.of(2026, 3, 4), dueDay = LocalDate.of(2026, 3, 4), isCompleted = true, isArchived = false, isPristine = false)
		)

		val plan = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = LocalDate.of(2026, 3, 4),
			lastSyncDay = today,
			today = today,
			occurrences = occurrences
		)

		// Next Monday (2026-03-09) appears, no second Wed
		assertEquals(listOf(LocalDate.of(2026, 3, 9)), plan.createDays)
		assertEquals(emptyList<Long>(), plan.removeIds)
		assertEquals(LocalDate.of(2026, 3, 9), plan.generatedUntil)
	}

	@Test
	fun testUncheckWedRemovesExtraNextMon() {
		val rule = Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
		val anchor = LocalDate.of(2026, 3, 2) // Monday
		val today = LocalDate.of(2026, 3, 2)
		val cal = CalendarSystem.GREGORIAN

		// Existing: Monday (active), Wed (uncompleted = active), Next Mon (pristine active)
		val occurrences = listOf(
			Occurrence(taskId = 1L, occurrenceDay = LocalDate.of(2026, 3, 2), dueDay = LocalDate.of(2026, 3, 2), isCompleted = false, isArchived = false, isPristine = true),
			Occurrence(taskId = 2L, occurrenceDay = LocalDate.of(2026, 3, 4), dueDay = LocalDate.of(2026, 3, 4), isCompleted = false, isArchived = false, isPristine = false),
			Occurrence(taskId = 3L, occurrenceDay = LocalDate.of(2026, 3, 9), dueDay = LocalDate.of(2026, 3, 9), isCompleted = false, isArchived = false, isPristine = true)
		)

		val plan = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = LocalDate.of(2026, 3, 9),
			lastSyncDay = today,
			today = today,
			occurrences = occurrences
		)

		// Extra next Mon (taskId = 3L) is removed
		assertEquals(listOf(3L), plan.removeIds)
		assertEquals(emptyList<LocalDate>(), plan.createDays)
	}

	@Test
	fun testDailyAppClosed5DaysSkip() {
		val rule = Daily(1)
		val anchor = LocalDate.of(2026, 3, 1)
		val today = LocalDate.of(2026, 3, 6)
		val cal = CalendarSystem.GREGORIAN

		// Pristine instance from 2026-03-01
		val occurrences = listOf(
			Occurrence(taskId = 1L, occurrenceDay = LocalDate.of(2026, 3, 1), dueDay = LocalDate.of(2026, 3, 1), isCompleted = false, isArchived = false, isPristine = true)
		)

		val plan = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = LocalDate.of(2026, 3, 1),
			lastSyncDay = LocalDate.of(2026, 3, 1),
			today = today,
			occurrences = occurrences
		)

		// 2026-03-01 is removed because SKIP removes expired
		assertEquals(listOf(1L), plan.removeIds)
		// Today (2026-03-06) and tomorrow (2026-03-07) exist
		assertEquals(listOf(LocalDate.of(2026, 3, 6), LocalDate.of(2026, 3, 7)), plan.createDays)
	}

	@Test
	fun testMonthlyAppClosed3MonthsKeepLatest() {
		val rule = Monthly(1)
		val anchor = LocalDate.of(2026, 1, 1)
		val today = LocalDate.of(2026, 4, 1)
		val cal = CalendarSystem.GREGORIAN

		// App was at Jan 1, now opened on April 1
		val occurrences = listOf(
			Occurrence(taskId = 1L, occurrenceDay = LocalDate.of(2026, 1, 1), dueDay = LocalDate.of(2026, 1, 1), isCompleted = false, isArchived = false, isPristine = true)
		)

		val plan = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.KEEP_LATEST,
			generatedUntil = LocalDate.of(2026, 1, 1),
			lastSyncDay = LocalDate.of(2026, 1, 1),
			today = today,
			occurrences = occurrences
		)

		// Old Jan 1 removed, March 1 created as newest overdue, April 1 created as today, April 2 (or May 1) as future
		// Wait! With KEEP_LATEST:
		// Step 3 creates March 1 (latest overdue). Old Jan 1 removed.
		// Step 4 creates April 1 (today).
		// Step 6 creates May 1 (future).
		assertTrue(plan.removeIds.contains(1L))
		assertTrue(plan.createDays.contains(LocalDate.of(2026, 3, 1)))
		assertTrue(plan.createDays.contains(LocalDate.of(2026, 4, 1)))
		assertTrue(plan.createDays.contains(LocalDate.of(2026, 5, 1)))
	}

	@Test
	fun testIdempotentSecondRun() {
		val rule = Daily(1)
		val anchor = LocalDate.of(2026, 3, 1)
		val today = LocalDate.of(2026, 3, 1)
		val cal = CalendarSystem.GREGORIAN

		val plan1 = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = anchor.minusDays(1),
			lastSyncDay = today.minusDays(1),
			today = today,
			occurrences = emptyList()
		)

		val occsAfterPlan1 = listOf(
			Occurrence(taskId = 10L, occurrenceDay = LocalDate.of(2026, 3, 1), dueDay = LocalDate.of(2026, 3, 1), isCompleted = false, isArchived = false, isPristine = true),
			Occurrence(taskId = 11L, occurrenceDay = LocalDate.of(2026, 3, 2), dueDay = LocalDate.of(2026, 3, 2), isCompleted = false, isArchived = false, isPristine = true)
		)

		val plan2 = SeriesPlanner.plan(
			rule = rule,
			anchor = anchor,
			calendar = cal,
			missedPolicy = MissedPolicy.SKIP,
			generatedUntil = plan1.generatedUntil,
			lastSyncDay = plan1.lastSyncDay,
			today = today,
			occurrences = occsAfterPlan1
		)

		assertTrue(plan2.createDays.isEmpty())
		assertTrue(plan2.removeIds.isEmpty())
	}
}
