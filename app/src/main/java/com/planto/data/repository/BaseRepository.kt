package com.planto.data.repository

import kotlinx.coroutines.flow.Flow

interface BaseRepository<T> {
	fun getAll(): Flow<List<T>>
	suspend fun getItem(id: Int): T
	suspend fun add(model: T) : Long
	suspend fun update(model: T)
	suspend fun delete(model: T)

	suspend fun exists(id: Int?) : Boolean
}