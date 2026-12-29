package com.planto.domain.recurrence

import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.usecase.recurrence.SyncTaskSeriesUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch

/**
 * Background syncer that listens to changes in tasks, series, and current date ([TodayProvider]),
 * triggering [SyncTaskSeriesUseCase] to keep recurring task series up to date.
 */
class RecurrenceSyncer(
	private val taskRepo: ITaskRepository,
	private val seriesRepo: ITaskSeriesRepository,
	private val todayProvider: TodayProvider,
	private val syncTaskSeriesUseCase: SyncTaskSeriesUseCase
) {
	fun start(scope: CoroutineScope) {
		scope.launch(Dispatchers.IO) {
			combine(
				taskRepo.getAll(),
				seriesRepo.getAll(),
				todayProvider.today
			) { _, _, today ->
				today
			}.conflate().collect { today ->
				syncTaskSeriesUseCase(today)
			}
		}
	}
}
