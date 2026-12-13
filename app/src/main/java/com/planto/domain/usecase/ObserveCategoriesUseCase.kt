package com.planto.domain.usecase

import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.ui.model.CategoryUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class ObserveCategoriesUseCase(
	private val categoryRepo: ICategoryRepository
) {
	operator fun invoke(): Flow<List<CategoryUiModel>> = categoryRepo.getAll().map {
		it.map { entity -> entity.toUi() }.toMutableList().apply {
			if (none { category -> category.id == CategoryUiModel.ALL_ID }) {
				add(0, CategoryUiModel.allCategoryUiModel)
			}
		}
	}

}

