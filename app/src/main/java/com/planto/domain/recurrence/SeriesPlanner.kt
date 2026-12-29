package com.planto.domain.recurrence

import java.time.LocalDate

data class Occurrence(
	val taskId: Long,
	val occurrenceDay: LocalDate,
	val dueDay: LocalDate,
	val isCompleted: Boolean,
	val isArchived: Boolean,
	val isPristine: Boolean
)

data class SeriesPlan(
	val removeIds: List<Long>,
	val createDays: List<LocalDate>,
	val generatedUntil: LocalDate,
	val lastSyncDay: LocalDate
)

/**
 * Pure function that computes the series plan (removals and creations) given the rule,
 * anchor, calendar, missed policy, synchronization markers, today, and existing occurrences.
 */
object SeriesPlanner {
	fun plan(
		rule: RepetitionRule,
		anchor: LocalDate,
		calendar: CalendarSystem,
		missedPolicy: MissedPolicy,
		generatedUntil: LocalDate,
		lastSyncDay: LocalDate,
		today: LocalDate,
		occurrences: List<Occurrence>
	): SeriesPlan {
		val removeIds = mutableListOf<Long>()
		val createDays = mutableListOf<LocalDate>()
		val originalGeneratedUntil = generatedUntil

		// Step 1: Expired = pristine instances with lastSyncDay <= dueDay < today
		val expired = occurrences.filter {
			it.isPristine && it.dueDay in lastSyncDay..<today
		}

		// Step 2: SKIP: remove all expired
		if (missedPolicy == MissedPolicy.SKIP) {
			removeIds.addAll(expired.map { it.taskId })
		}

		// Step 3: KEEP_LATEST
		if (missedPolicy == MissedPolicy.KEEP_LATEST) {
			var lastCreatedOverdue: LocalDate? = null
			var curr = rule.nextAfter(originalGeneratedUntil, anchor, calendar)
			while (curr != null && curr < today) {
				lastCreatedOverdue = curr
				curr = rule.nextAfter(curr, anchor, calendar)
			}
			if (lastCreatedOverdue != null) {
				val existsInOccs = occurrences.any { !removeIds.contains(it.taskId) && (it.occurrenceDay == lastCreatedOverdue || it.dueDay == lastCreatedOverdue) }
				if (!existsInOccs && !createDays.contains(lastCreatedOverdue)) {
					createDays.add(lastCreatedOverdue)
				}
			}

			if (expired.isNotEmpty() || lastCreatedOverdue != null) {
				val pristineOverdueExisting = occurrences.filter {
					it.isPristine && !it.isCompleted && !it.isArchived && it.dueDay < today && !removeIds.contains(it.taskId)
				}
				val allPristineOverdueDates = mutableListOf<LocalDate>()
				allPristineOverdueDates.addAll(pristineOverdueExisting.map { it.dueDay })
				createDays.filter { it < today }.forEach { allPristineOverdueDates.add(it) }

				val newestDate = allPristineOverdueDates.maxOrNull()
				if (newestDate != null) {
					pristineOverdueExisting.filter { it.dueDay < newestDate }.forEach {
						removeIds.add(it.taskId)
					}
					createDays.removeAll { it < today && it < newestDate }
				}
			}
		}

		// Step 4: Today: if the rule occurs on today and today > generatedUntil (original value), create today.
		if (rule.occursOn(today, anchor, calendar) && today > originalGeneratedUntil) {
			val hasToday = occurrences.any { !removeIds.contains(it.taskId) && (it.occurrenceDay == today || it.dueDay == today) } || createDays.contains(today)
			if (!hasToday) {
				createDays.add(today)
			}
		}

		fun getActiveFutureInstances(): List<Pair<LocalDate, Long?>> {
			val list = mutableListOf<Pair<LocalDate, Long?>>()
			occurrences.filter { !it.isCompleted && !it.isArchived && !removeIds.contains(it.taskId) && it.occurrenceDay > today }
				.forEach { list.add(it.occurrenceDay to it.taskId) }
			createDays.filter { it > today }.forEach { list.add(it to null) }
			return list.sortedBy { it.first }
		}

		var currentGeneratedUntil = generatedUntil

		// Step 5: Surplus: if more than one active instance has occurrenceDay > today, remove the pristine ones after the earliest, then lower generatedUntil to the latest remaining active future day.
		var activeFutures = getActiveFutureInstances()
		if (activeFutures.size > 1) {
			val surplus = activeFutures.drop(1)
			for ((occDay, taskId) in surplus) {
				if (taskId != null) {
					val occ = occurrences.find { it.taskId == taskId }
					if (occ != null && occ.isPristine) {
						removeIds.add(taskId)
					}
				} else {
					createDays.remove(occDay)
				}
			}
			activeFutures = getActiveFutureInstances()
			if (activeFutures.isNotEmpty()) {
				currentGeneratedUntil = activeFutures.last().first
			}
		}

		// Step 6: Future: if no active instance with occurrenceDay > today exists or is being created, take nextAfter(max(today, generatedUntil)), skip days that already have a row, and create it.
		activeFutures = getActiveFutureInstances()
		if (activeFutures.isEmpty()) {
			val searchFrom = if (today > currentGeneratedUntil) today else currentGeneratedUntil
			var nextDay = rule.nextAfter(searchFrom, anchor, calendar)
			while (nextDay != null && (occurrences.any { !removeIds.contains(it.taskId) && (it.occurrenceDay == nextDay || it.dueDay == nextDay) } || createDays.contains(nextDay))) {
				nextDay = rule.nextAfter(nextDay, anchor, calendar)
			}
			if (nextDay != null) {
				createDays.add(nextDay)
			}
		}

		// Step 7: Set generatedUntil to the maximum of its value and all created days.
		val maxCreated = createDays.maxOrNull()
		var finalGeneratedUntil = currentGeneratedUntil
		if (maxCreated != null && maxCreated > finalGeneratedUntil) {
			finalGeneratedUntil = maxCreated
		}
		if (originalGeneratedUntil > finalGeneratedUntil) {
			val remainingActiveFuture = getActiveFutureInstances().lastOrNull()?.first
			finalGeneratedUntil = remainingActiveFuture ?: maxOf(finalGeneratedUntil, originalGeneratedUntil)
		}

		return SeriesPlan(
			removeIds = removeIds.distinct(),
			createDays = createDays.distinct(),
			generatedUntil = finalGeneratedUntil,
			lastSyncDay = today
		)
	}
}
