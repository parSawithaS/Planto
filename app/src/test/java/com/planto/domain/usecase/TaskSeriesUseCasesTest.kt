package com.planto.domain.usecase

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.recurrence.Daily
import com.planto.domain.recurrence.Recurrence
import com.planto.domain.recurrence.Weekly
import com.planto.domain.usecase.recurrence.DeleteSeriesFromUseCase
import com.planto.domain.usecase.recurrence.GetRepetitionPreviewsUseCase
import com.planto.domain.usecase.recurrence.StartSeriesUseCase
import com.planto.domain.usecase.recurrence.StopSeriesUseCase
import com.planto.domain.usecase.recurrence.SyncTaskSeriesUseCase
import com.planto.domain.usecase.recurrence.UpdateSeriesFromUseCase
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.model.SimpleDateType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class FakeTaskRepository : ITaskRepository {
	val tasks = mutableListOf<TaskEntity>()
	private var idCounter = 1

	override fun getAll(): Flow<List<TaskEntity>> = MutableStateFlow(tasks)

	override suspend fun getItem(id: Int): TaskEntity =
		tasks.find { it.id == id } ?: throw IllegalArgumentException("Task not found")

	override suspend fun add(model: TaskEntity): Long {
		val id = model.id ?: idCounter++
		val entity = model.copy(id = id)
		tasks.add(entity)
		return id.toLong()
	}

	override suspend fun update(model: TaskEntity) {
		val index = tasks.indexOfFirst { it.id == model.id }
		if (index != -1) {
			tasks[index] = model
		}
	}

	override suspend fun delete(model: TaskEntity) {
		tasks.removeAll { it.id == model.id }
	}

	override suspend fun exists(id: Int?): Boolean = tasks.any { it.id == id }
}

class FakeTaskSeriesRepository(private val taskRepo: FakeTaskRepository) : ITaskSeriesRepository {
	val seriesList = mutableListOf<TaskSeriesEntity>()
	private var idCounter = 1

	override fun getAll(): Flow<List<TaskSeriesEntity>> = MutableStateFlow(seriesList)

	override suspend fun getAllSeriesList(): List<TaskSeriesEntity> = seriesList.toList()

	override suspend fun getSeriesItem(id: Int): TaskSeriesEntity? = seriesList.find { it.id == id }

	override suspend fun getInstances(seriesId: Int): List<TaskEntity> =
		taskRepo.tasks.filter { it.seriesId == seriesId }

	override suspend fun deleteSeries(id: Int) {
		seriesList.removeAll { it.id == id }
	}

	override suspend fun deleteTasksByIds(ids: List<Int>) {
		taskRepo.tasks.removeAll { ids.contains(it.id) }
	}

	override suspend fun deleteTasksBySeriesId(seriesId: Int) {
		taskRepo.tasks.removeAll { it.seriesId == seriesId }
	}

	override suspend fun <T> transaction(block: suspend () -> T): T = block()

	override suspend fun getItem(id: Int): TaskSeriesEntity =
		seriesList.find { it.id == id } ?: throw IllegalArgumentException("Series not found")

	override suspend fun add(model: TaskSeriesEntity): Long {
		val id = model.id ?: idCounter++
		val entity = model.copy(id = id)
		seriesList.add(entity)
		return id.toLong()
	}

	override suspend fun update(model: TaskSeriesEntity) {
		val index = seriesList.indexOfFirst { it.id == model.id }
		if (index != -1) {
			seriesList[index] = model
		}
	}

	override suspend fun delete(model: TaskSeriesEntity) {
		seriesList.removeAll { it.id == model.id }
	}

	override suspend fun exists(id: Int?): Boolean = seriesList.any { it.id == id }
}

class TaskSeriesUseCasesTest {

	private lateinit var taskRepo: FakeTaskRepository
	private lateinit var seriesRepo: FakeTaskSeriesRepository

	private lateinit var startSeriesUseCase: StartSeriesUseCase
	private lateinit var syncTaskSeriesUseCase: SyncTaskSeriesUseCase
	private lateinit var updateSeriesFromUseCase: UpdateSeriesFromUseCase
	private lateinit var stopSeriesUseCase: StopSeriesUseCase
	private lateinit var deleteSeriesFromUseCase: DeleteSeriesFromUseCase
	private lateinit var getRepetitionPreviewsUseCase: GetRepetitionPreviewsUseCase

	@Before
	fun setUp() {
		taskRepo = FakeTaskRepository()
		seriesRepo = FakeTaskSeriesRepository(taskRepo)

		startSeriesUseCase = StartSeriesUseCase(seriesRepo, taskRepo)
		syncTaskSeriesUseCase = SyncTaskSeriesUseCase(seriesRepo, taskRepo)
		updateSeriesFromUseCase = UpdateSeriesFromUseCase(seriesRepo, taskRepo)
		stopSeriesUseCase = StopSeriesUseCase(seriesRepo, taskRepo)
		deleteSeriesFromUseCase = DeleteSeriesFromUseCase(seriesRepo, taskRepo)
		getRepetitionPreviewsUseCase = GetRepetitionPreviewsUseCase(seriesRepo)
	}

	private fun georgianDate(date: LocalDate): PlantoDate {
		return PlantoDate.NormalDate(
			SimpleDate(
				day = date.dayOfMonth,
				month = date.monthValue,
				year = date.year,
				type = SimpleDateType.Georgian
			)
		)
	}

	@Test
	fun testStartSeriesCreatesSeriesAndInitialTask() = runBlocking {
		val today = LocalDate.of(2026, 3, 2) // Monday
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)))

		val seriesId = startSeriesUseCase(
			title = "Gym",
			description = "Workout",
			categoryId = 1,
			isStarred = true,
			dueDate = anchor,
			recurrence = recurrence,
			today = today
		)

		assertEquals(1, seriesRepo.seriesList.size)
		val series = seriesRepo.seriesList.first()
		assertEquals("Gym", series.title)
		assertEquals(seriesId, series.id)

		assertEquals(1, taskRepo.tasks.size)
		val initialTask = taskRepo.tasks.first()
		assertEquals("Gym", initialTask.title)
		assertEquals(seriesId, initialTask.seriesId)
		assertEquals(today.toEpochDay(), initialTask.occurrenceDay)
	}

	@Test
	fun testSyncTaskSeriesGeneratesFutureOccurrence() = runBlocking {
		val today = LocalDate.of(2026, 3, 2) // Monday
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)))

		startSeriesUseCase("Study", "", null, false, anchor, recurrence, today)

		assertEquals(1, taskRepo.tasks.size)

		syncTaskSeriesUseCase(today)

		assertEquals(2, taskRepo.tasks.size)
		val occDays = taskRepo.tasks.map { it.occurrenceDay }.sortedBy { it }
		assertEquals(
			listOf(
				LocalDate.of(2026, 3, 2).toEpochDay(),
				LocalDate.of(2026, 3, 4).toEpochDay()
			), occDays
		)
	}

	@Test
	fun testUpdateSeriesFromThisAndFuture() = runBlocking {
		val today = LocalDate.of(2026, 3, 2)
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Daily(1))

		startSeriesUseCase("Daily Task", "Old Desc", null, false, anchor, recurrence, today)
		syncTaskSeriesUseCase(today)

		val firstTask = taskRepo.tasks.first()
		val newRecurrence = Recurrence(Daily(2))

		updateSeriesFromUseCase(
			task = firstTask,
			title = "Updated Daily Task",
			description = "New Desc",
			categoryId = 2,
			isStarred = true,
			dueDate = anchor,
			recurrence = newRecurrence
		)

		val series = seriesRepo.seriesList.first()
		assertEquals("Updated Daily Task", series.title)
		assertEquals("New Desc", series.description)
		assertEquals(Daily(2), series.rule)

		val updatedTask = taskRepo.tasks.find { it.id == firstTask.id }
		assertNotNull(updatedTask)
		assertEquals("Updated Daily Task", updatedTask!!.title)
		assertEquals("New Desc", updatedTask.description)
	}

	@Test
	fun testStopSeriesDetachesTasks() = runBlocking {
		val today = LocalDate.of(2026, 3, 2)
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Daily(1))

		startSeriesUseCase("Temp Series", "", null, false, anchor, recurrence, today)
		val taskId = taskRepo.tasks.first().id!!

		stopSeriesUseCase(taskId)

		assertTrue(seriesRepo.seriesList.isEmpty())

		val task = taskRepo.tasks.find { it.id == taskId }
		assertNotNull(task)
		assertNull(task!!.seriesId)
		assertNull(task.occurrenceDay)
	}

	@Test
	fun testDeleteSeriesFromThisAndFuture() = runBlocking {
		val today = LocalDate.of(2026, 3, 2)
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Daily(1))

		startSeriesUseCase("Series to Delete", "", null, false, anchor, recurrence, today)
		syncTaskSeriesUseCase(today)

		val taskId = taskRepo.tasks.first().id!!

		deleteSeriesFromUseCase(taskId)

		assertTrue(seriesRepo.seriesList.isEmpty())
		assertTrue(taskRepo.tasks.isEmpty())
	}

	@Test
	fun testGetRepetitionPreviewsForFutureDate() = runBlocking {
		val today = LocalDate.of(2026, 3, 2) // Monday
		val anchor = georgianDate(today)
		val recurrence = Recurrence(Daily(1))

		startSeriesUseCase("Daily Water", "", null, false, anchor, recurrence, today)
		syncTaskSeriesUseCase(today)

		val futureDate = LocalDate.of(2026, 3, 10)
		val previews = getRepetitionPreviewsUseCase(futureDate, today)

		assertEquals(1, previews.size)
		assertEquals("Daily Water", previews.first().title)
		assertEquals(futureDate.toEpochDay(), previews.first().occurrenceDay)
	}
}
