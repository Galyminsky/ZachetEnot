package com.galyaminsky.zachetenot.data

import android.content.Context
import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.CharacterCodingException

class AssetContentRepository internal constructor(
    private val openAsset: (String) -> InputStream
) : ContentRepository {
    constructor(context: Context) : this({ path -> context.assets.open(path) })

    override suspend fun loadContent(grade: Int): ContentBundle {
        require(grade in 1..4) { "Expected class from 1 to 4: $grade" }
        return loadAsset("content/cf2/RU0${grade}_CF2.0.0_Z87_TECH_ONLY.json") {
            ContentParser.parse(it, expectedGrade = grade)
        }
    }

    private suspend fun loadAsset(path: String, parse: (String) -> ContentBundle): ContentBundle =
        withContext(Dispatchers.IO) {
            val content = try {
                openAsset(path).use { stream ->
                    InputStreamReader(stream, Charsets.UTF_8.newDecoder()).buffered().readText()
                }
            } catch (error: CharacterCodingException) {
                throw IOException("Invalid UTF-8 in content asset '$path'", error)
            } catch (error: IOException) {
                throw IOException("Cannot read content asset '$path'", error)
            }
            ensureActive()
            try {
                parse(content)
            } catch (error: IllegalArgumentException) {
                throw IllegalArgumentException("Invalid content asset '$path': ${error.message}", error)
            }
        }
}
