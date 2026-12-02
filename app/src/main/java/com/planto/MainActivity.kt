package com.planto

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.lifecycleScope
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.ui.screens.AppRoot
import com.planto.util.ext.debugLog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : AppCompatActivity() {
	private val repo: ITaskRepository by inject()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			AppRoot()
		}

		lifecycleScope.launch {
			repo.getAll().collectLatest {
				debugLog("task : $it")
			}
		}
	}
}