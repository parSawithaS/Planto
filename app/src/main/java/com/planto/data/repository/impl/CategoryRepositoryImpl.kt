package com.planto.data.repository.impl

import com.planto.data.localDB.PlantoLocalDataBase
import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.mapper.CategoryMapper.toEntity
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.ui.model.CategoryUiModel
import kotlinx.coroutines.flow.Flow

class CategoryRepositoryImpl(plantoLocalDataBase: PlantoLocalDataBase) : ICategoryRepository {
	private val categoryDao = plantoLocalDataBase.categoryDao

	override fun getAll(): Flow<List<CategoryEntity>> = categoryDao.selectAll()
	override suspend fun getItem(id: Int): CategoryEntity =
		if (categoryDao.idExists(id)) categoryDao.selectItem(id)
		else CategoryUiModel.allCategoryUiModel.toEntity()
	override suspend fun add(model: CategoryEntity) = categoryDao.insert(model)
	override suspend fun update(model: CategoryEntity) = categoryDao.update(model)
	override suspend fun delete(model: CategoryEntity) = categoryDao.delete(model)
	override suspend fun exists(id: Int?): Boolean = categoryDao.idExists(id)
}