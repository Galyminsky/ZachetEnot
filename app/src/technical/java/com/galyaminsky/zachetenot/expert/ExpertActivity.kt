package com.galyaminsky.zachetenot.expert

import android.content.ActivityNotFoundException
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.AssetContentRepository
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExpertActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val model = ViewModelProvider(this, viewModelFactory {
            initializer {
                val context = this@ExpertActivity.applicationContext
                ExpertViewModel(AssetContentRepository(context), ExpertReviewStore(context))
            }
        })[ExpertViewModel::class.java]

        val resolver = applicationContext.contentResolver
        val createDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) model.cancelExport() else model.export { bytes ->
                withContext(Dispatchers.IO) {
                    val stream = resolver.openOutputStream(uri, "wt") ?: throw IOException("Could not open export")
                    stream.use { it.write(bytes) }
                }
            }
        }
        setContent {
            ZachetEnotTheme {
                val state by model.state.collectAsStateWithLifecycle()
                ExpertScreen(state = state, onEvent = model::onEvent, onExport = {
                    if (model.prepareExport()) {
                        try {
                            createDocument.launch(getString(R.string.expert_export_filename))
                        } catch (_: ActivityNotFoundException) {
                            model.cancelExport(failed = true)
                        } catch (_: SecurityException) {
                            model.cancelExport(failed = true)
                        }
                    }
                })
            }
        }
    }
}
