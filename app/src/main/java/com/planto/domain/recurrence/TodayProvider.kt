package com.planto.domain.recurrence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

/**
 * Provides a reactive [StateFlow] of the current date and automatically refreshes when system broadcasts
 * for date, time, or timezone changes are received.
 */
class TodayProvider(context: Context) {
	private val _today = MutableStateFlow(LocalDate.now())
	val today: StateFlow<LocalDate> = _today.asStateFlow()

	init {
		val receiver = object : BroadcastReceiver() {
			override fun onReceive(context: Context?, intent: Intent?) {
				refresh()
			}
		}
		val filter = IntentFilter().apply {
			addAction(Intent.ACTION_DATE_CHANGED)
			addAction(Intent.ACTION_TIME_CHANGED)
			addAction(Intent.ACTION_TIMEZONE_CHANGED)
		}
		context.applicationContext.registerReceiver(receiver, filter)
	}

	fun refresh() {
		_today.value = LocalDate.now()
	}
}
