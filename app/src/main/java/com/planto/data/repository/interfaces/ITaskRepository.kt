package com.planto.data.repository.interfaces


import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.repository.BaseRepository
import com.planto.ui.model.TaskUiModel

interface ITaskRepository : BaseRepository<TaskEntity, TaskUiModel>