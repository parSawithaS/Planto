package com.planto.data.mapper

import com.planto.data.localDB.entity.CategoryEntity
import com.planto.ui.model.CategoryUiModel

object CategoryMapper {
	fun CategoryEntity.toUi() = CategoryUiModel(
		this.id!!,
		this.name,
		this.icon,
		this.color,
		this.nameRes
	)

	fun CategoryUiModel.toEntity() = CategoryEntity(
		this.id,
		this.name,
		this.icon,
		this.color,
		this.nameRes
	)
}