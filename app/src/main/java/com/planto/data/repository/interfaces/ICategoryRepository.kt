package com.planto.data.repository.interfaces

import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.repository.BaseRepository
import com.planto.ui.model.CategoryUiModel

interface ICategoryRepository : BaseRepository<CategoryEntity, CategoryUiModel>