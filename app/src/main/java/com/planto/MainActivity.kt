package com.planto

import android.app.LocaleManager
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.planto.ui.screens.AppRoot

class MainActivity : AppCompatActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		setContent {
			AppRoot()
		}
	}

	private fun forceChangeLanguage(tag: String) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			// Android 13+ — use system LocaleManager
			val localeManager = getSystemService(LocaleManager::class.java)
			localeManager.applicationLocales = LocaleList.forLanguageTags(tag)
		} else {
			// Android 5.0–12 — use AppCompat backport
			val localeList = LocaleListCompat.forLanguageTags(tag)
			AppCompatDelegate.setApplicationLocales(localeList)
		}
	}
}