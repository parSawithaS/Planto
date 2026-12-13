package com.planto.domain.usecase

import com.planto.data.mapper.CategoryMapper.toEntity
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.ui.model.CategoryUiModel

class SaveCategoryUseCase(private val categoryRepo: ICategoryRepository) {
	suspend operator fun invoke(category: CategoryUiModel) : Int{
		val entity = category.toEntity()
		val id = if (categoryRepo.exists(category.id)) {
			categoryRepo.update(entity)
			entity.id!!
		}
		else categoryRepo.add(entity).toInt()
		return id
	}
}