package com.planto.data.repository

import kotlinx.coroutines.flow.Flow

interface BaseRepository<T, U> {
	fun getAll(): Flow<List<U>>
	suspend fun getItem(id: Int): U
	suspend fun add(model: T)
	suspend fun update(model: T)
	suspend fun delete(model: T)
}