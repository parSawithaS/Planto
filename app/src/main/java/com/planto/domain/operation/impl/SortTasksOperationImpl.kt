package com.planto.domain.operation.impl

import com.planto.domain.operation.SortTasksOperation
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.SortOption.CompletedDateNewest
import com.planto.ui.model.task.SortOption.CompletedDateOldest
import com.planto.ui.model.task.SortOption.CreateDateNewest
import com.planto.ui.model.task.SortOption.CreateDateOldest
import com.planto.ui.model.task.SortOption.Default
import com.planto.ui.model.task.SortOption.DueDateNewest
import com.planto.ui.model.task.SortOption.DueDateOldest
import com.planto.ui.model.task.SortOption.UrgencyASC
import com.planto.ui.model.task.SortOption.UrgencyDESC
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.toMillisecond
import kotlin.math.abs

class SortTasksOperationImpl : SortTasksOperation {
	override fun sortTasks(tasks: List<TaskUiModel>, option: SortOption): List<TaskUiModel> =
		when (option) {
			UrgencyASC -> tasks.sortedBy {
				if (!it.isCompleted) it.urgency.ordinal
				else it.completedDate?.endDate?.toMillisecond()?.toInt()
			}

			UrgencyDESC -> tasks.sortedBy { if (!it.isCompleted) it.urgency.ordinal else Int.MAX_VALUE }
				.reversed()

			DueDateOldest -> tasks.sortedBy { it.dueDate?.endDate }.reversed()
			DueDateNewest -> tasks.sortedBy { it.dueDate?.endDate }
			CreateDateOldest -> tasks.sortedBy { it.createdDate }.reversed()
			CreateDateNewest -> tasks.sortedBy { it.createdDate }
			CompletedDateOldest -> tasks.sortedBy { it.completedDate }.reversed()
			CompletedDateNewest -> tasks.sortedBy { it.completedDate }
			Default -> tasks.sortedBy {
				val date =
					if (it.isCompleted) it.completedDate?.startDate?.toMillisecond() else it.dueDate?.endDate?.toMillisecond()
				abs((date ?: Long.MAX_VALUE) - now.toMillisecond())
			}.sortedBy { it.isCompleted }
		}
}