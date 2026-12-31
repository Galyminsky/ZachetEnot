package com.galyaminsky.zachetenot.data

import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.test.TestEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory

class AssetContentRepositoryTest {
    @Test
    fun `each merged variant exposes the full bank and only Technical declares the expert activity`() = runTest {
        val config = Properties()
        requireNotNull(javaClass.getResourceAsStream("/com/android/tools/test_config.properties")).use {
            config.load(it)
        }
        val assets = File(config.getProperty("android_merged_assets"))
        assertTrue("Merged assets directory is missing: $assets", assets.isDirectory)
        val manifest = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(File(config.getProperty("android_merged_manifest")))
        val android = "http://schemas.android.com/apk/res/android"
        val application = manifest.getElementsByTagName("application").item(0) as Element
        val technical = manifest.documentElement.getAttribute("package").endsWith(".technical")
        val activities = application.getElementsByTagName("activity")
        val hasExpertActivity = (0 until activities.length).any { index ->
            val activity = activities.item(index) as Element
            activity.getAttributeNS(android, "name") == "com.galyaminsky.zachetenot.expert.ExpertActivity"
        }
        assertEquals(technical, hasExpertActivity)

        val contentRoot = File(assets, "content")
        val bankFiles = contentRoot.walkTopDown()
            .filter { it.isFile && it.extension.equals("json", ignoreCase = true) }
            .map { it.relativeTo(contentRoot).invariantSeparatorsPath }
            .toSet()
        val expectedCounts = listOf(293, 330, 474, 403)
        assertEquals(expectedCounts.indices.map { "cf2/RU0${it + 1}_CF2.0.0_Z87_TECH_ONLY.json" }.toSet(), bankFiles)

        val repository = AssetContentRepository { path -> File(assets, path).inputStream() }
        val allIds = mutableSetOf<String>()

        expectedCounts.forEachIndexed { index, count ->
            val grade = index + 1
            val content = repository.loadContent(grade)
            assertEquals("RU0$grade-CF2", content.packageMetadata?.packageId)
            assertEquals(grade, requireNotNull(content.packageMetadata).grade)
            assertEquals(count, content.questions.size)
            assertEquals(4, content.questions.map { it.task::class }.toSet().size)
            val catalogue = studyCatalog(grade, content.questions)
            assertEquals(Direction.entries.toList(), catalogue.map { it.direction })
            val engine = TestEngine()
            catalogue.forEach { direction ->
                assertTrue(direction.canStart)
                val session = requireNotNull(engine.startSession(content.questions, grade, direction.direction))
                assertEquals(10, session.questions.map { it.id }.toSet().size)
                assertTrue(session.questions.all { it.grade == grade && it.direction == direction.direction })
                val visibleIds = mutableSetOf<String>()
                val definitions = studySectionDefinitions.count { it.grade == grade && it.direction == direction.direction }
                assertEquals(definitions, direction.sections.size)
                direction.sections.forEach { section ->
                    assertTrue(section.questionIds.size >= 10)
                    assertTrue(section.questionIds.all { visibleIds.add(it) })
                    val fromSection = requireNotNull(engine.startSession(content.questions, grade, direction.direction,
                        questionIds = section.questionIds))
                    assertEquals(10, fromSection.questions.map { it.id }.toSet().size)
                    assertTrue(fromSection.questions.all { it.id in section.questionIds })
                }
            }
            content.questions.forEach { question ->
                assertEquals(grade, question.grade)
                assertTrue(allIds.add(question.id))
                assertNotNull(question.version)
                assertNotNull(question.decisionId)
            }
        }
        assertEquals(1500, allIds.size)
    }

    @Test
    fun cancellationAtStreamCloseSkipsParsingInvalidContent() = runTest {
        var failure: Throwable? = null
        val load = launch {
            val request = coroutineContext.job
            val repository = AssetContentRepository {
                object : ByteArrayInputStream("{".toByteArray()) {
                    override fun close() {
                        super.close()
                        request.cancel()
                    }
                }
            }
            failure = runCatching { repository.loadContent(1) }.exceptionOrNull()
        }
        load.join()
        assertTrue(load.isCancelled)
        assertTrue(failure is CancellationException)
    }

    @Test
    fun `missing class asset is reported without a legacy fallback`() = runTest {
        val expectedPath = "content/cf2/RU02_CF2.0.0_Z87_TECH_ONLY.json"
        val missingAsset = FileNotFoundException(expectedPath)
        val paths = mutableListOf<String>()
        val repository = AssetContentRepository { path ->
            paths += path
            throw missingAsset
        }

        val error = runCatching { repository.loadContent(2) }.exceptionOrNull()
        assertTrue(error is IOException)
        assertEquals("Cannot read content asset '$expectedPath'", error?.message)
        // Stack-trace recovery can insert a copy of the IOException at the coroutine boundary.
        assertSame(missingAsset, generateSequence(error) { it.cause }.last())
        assertEquals(listOf(expectedPath), paths)
    }

    @Test
    fun `corrupt JSON and malformed UTF8 report the class asset`() = runTest {
        val corruptJson = AssetContentRepository { "{".byteInputStream() }
        val brokenEncoding = AssetContentRepository { byteArrayOf(0xC3.toByte(), 0x28).inputStream() }

        val jsonError = runCatching { corruptJson.loadContent(3) }.exceptionOrNull()
        assertTrue(jsonError is IllegalArgumentException)
        assertTrue(jsonError?.message.orEmpty().contains("RU03"))
        val encodingError = runCatching { brokenEncoding.loadContent(4) }.exceptionOrNull()
        assertTrue(encodingError is IOException)
        assertTrue(encodingError?.message.orEmpty().contains("Invalid UTF-8"))
        assertTrue(encodingError?.message.orEmpty().contains("RU04"))
    }

}
