package com.galyaminsky.zachetenot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.galyaminsky.zachetenot.data.AssetContentRepository
import com.galyaminsky.zachetenot.data.DataStoreProgressRepository
import com.galyaminsky.zachetenot.ui.LearningScreen
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this, viewModelFactory {
            initializer {
                val context = this@MainActivity.applicationContext
                LearningViewModel(AssetContentRepository(context), DataStoreProgressRepository(context))
            }
        })[LearningViewModel::class.java]

        setContent {
            ZachetEnotTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                LearningScreen(state = state, onEvent = viewModel::onEvent)
            }
        }
    }
}
