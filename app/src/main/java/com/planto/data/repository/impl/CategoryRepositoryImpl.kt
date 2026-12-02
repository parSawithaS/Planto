package com.planto.data.repository.impl

import com.planto.data.localDB.PlantoLocalDataBase
import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.ui.model.CategoryUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(plantoLocalDataBase: PlantoLocalDataBase) : ICategoryRepository {
	private val categoryDao = plantoLocalDataBase.categoryDao

	override fun getAll(): Flow<List<CategoryUiModel>> =
		categoryDao.selectAll().map { list -> list.map { it.toUi() } }

	override suspend fun getItem(id: Int): CategoryUiModel = categoryDao.selectItem(id).toUi()
	override suspend fun add(model: CategoryEntity) = categoryDao.insert(model)
	override suspend fun update(model: CategoryEntity) = categoryDao.update(model)
	override suspend fun delete(model: CategoryEntity) = categoryDao.delete(model)
}