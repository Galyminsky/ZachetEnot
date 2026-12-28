package com.galyaminsky.zachetenot.data

import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.test.TestEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

class AssetContentRepositoryTest {
    @Test
    fun `loads all four technical packages by requested class`() = runTest {
        val repository = AssetContentRepository { path -> File("src/technical/assets", path).inputStream() }
        val allIds = mutableSetOf<String>()
        val expectedCounts = listOf(293, 330, 474, 403)

        expectedCounts.forEachIndexed { index, count ->
            val grade = index + 1
            val content = repository.loadContent(grade)
            assertEquals("RU0$grade-CF2", content.packageMetadata?.packageId)
            assertEquals(grade, requireNotNull(content.packageMetadata).grade)
            assertEquals(count, content.questions.size)
            assertEquals(4, content.questions.map { it.task::class }.toSet().size)
            Direction.entries.forEach { direction ->
                val available = content.questions.count { it.direction == direction }
                val session = requireNotNull(TestEngine().startSession(content.questions, grade, direction))
                assertEquals(minOf(10, available), session.questions.size)
                assertTrue(session.questions.all { it.grade == grade && it.direction == direction })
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
