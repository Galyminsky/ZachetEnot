package com.galyaminsky.zachetenot.data

import com.galyaminsky.zachetenot.domain.model.ContentPackageMetadata
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.EvidenceRef
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TextField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CfContentParserTest {
    @Test
    fun `maps all formats and keeps metadata and exact content`() {
        val content = ContentParser.parse(pack(
            question("choice", "single_choice", choice),
            question("input", "text_input", input),
            question("pairs", "matching", matching),
            question("order", "sequence", sequence)
        ), expectedGrade = 1)

        assertEquals(ContentPackageMetadata("2.0.0", "RU01-CF2", 1, "CF-2.0.0", "MANIFEST"), content.packageMetadata)
        assertEquals("Описание", content.topics.single().description)
        assertEquals("Правило", content.rules.single().explanation)
        val first = content.questions.first()
        assertEquals(1, first.grade)
        assertEquals("r1", first.version)
        assertEquals("skill", first.skillId)
        assertEquals("1.0", first.skillVersion)
        assertEquals("decision-choice", first.decisionId)
        assertEquals(Direction.WORD, first.direction)
        assertEquals(2, first.difficulty)
        assertEquals("Ё\u0301ж\nЧасть 2", first.stimulus)
        assertEquals("Объяснение с Ё\u0301", first.explanation)
        assertEquals(listOf(EvidenceRef("e1", "pdf1", 5)), first.evidenceRefs)
        assertEquals(
            listOf(
                QuestionTask.SingleChoice(listOf(Option("a", "Е"), Option("b", "Ё")), "b"),
                QuestionTask.TextInput(listOf(
                    TextField("f1", "Буква", listOf("Ё", "е\u0308")),
                    TextField("f2", "Знак", listOf("-"))
                )),
                QuestionTask.Matching(
                    listOf(Option("l1", "Л")), listOf(Option("r1", "П")), listOf(MatchedPair("l1", "r1"))
                ),
                QuestionTask.Sequence(listOf(Option("s1", "А"), Option("s2", "Б")), listOf("s2", "s1"))
            ),
            content.questions.map { it.task }
        )
    }

    @Test
    fun `rejects incompatible versions wrong classes and wrongly typed values`() {
        val valid = pack(question("q1", "single_choice", choice))
        rejects(valid.replace(""""contractVersion":"2.0.0"""", """"contractVersion":"2.1.0""""), "contractVersion")
        rejects(valid.replace("CF-2.0.0", "CF-2.1.0"), "scoringPolicyVersion")
        rejects(valid, "does not match", expectedGrade = 2)
        rejects(valid.replace(""""grade":1""", """"grade":"1""""), "JSON integer")
        rejects(valid.replace(""""difficulty":2""", """"difficulty":4"""), "Invalid difficulty")
        rejects(valid.replace(""""version":"r1"""", """"version":1"""), "JSON string")
        rejects(valid.replace(""""page":5""", """"page":0"""), "positive")
        rejects(valid.replace(""""direction":"Слово"""", """"direction":"Неизвестно""""), "Unknown direction")
    }

    @Test
    fun `rejects duplicate IDs and broken topic or rule references`() {
        val validQuestion = question("q1", "single_choice", choice)
        val valid = pack(validQuestion)
        rejects(pack(validQuestion, validQuestion), "Duplicate question ID")
        rejects(valid.replace("[$topic]", "[$topic,$topic]"), "Duplicate topic ID")
        rejects(valid.replace("[$rule]", "[$rule,$rule]"), "Duplicate rule ID")
        rejects(valid.replace(""""topicId":"t1"""", """"topicId":"unknown""""), "Unknown topicId")
        rejects(valid.replace(""""ruleId":"r1"""", """"ruleId":"unknown""""), "Unknown ruleId")
    }

    @Test
    fun `rejects repeat JSON keys even when one spelling is escaped`() {
        val valid = pack(question("q1", "single_choice", choice))
        rejects(valid.replace(""""grade":1""", """"grade":1,"grade":1"""), "Duplicate JSON key")
        rejects(valid.replace(""""id":"e1"""", """"id":"e1","\u0069d":"e2""""), "Duplicate JSON key")
    }

    @Test
    fun `rejects broken JSON mixed payloads and missing mandatory fields`() {
        val valid = pack(question("q1", "single_choice", choice))
        rejects(valid.dropLast(1), "JSON offset")
        rejects(valid.replace(""""grade":1""", """grade:1"""), "JSON offset")
        rejects(valid.replace(""""difficulty":2,""", ""), "missing=[difficulty]")
        rejects(valid.replace(""""description":"Описание"""", """"description":null"""), "JSON string")
        rejects(pack(question("q", "single_choice", "$choice,$input")), "unexpected=[fields]")
        rejects(pack(question("q", "text_input", """$input,"options":null""")), "unexpected=[options]")
        rejects(pack(question("q", "unknown", choice)), "Unknown question format")
    }

    @Test
    fun `rejects invalid keys and duplicate elements across the four formats`() {
        rejects(pack(question("q", "single_choice", choice.replace(""""correctOptionId":"b"""", """"correctOptionId":"absent""""))),
            "Unknown correct option ID")
        rejects(pack(question("q", "single_choice", choice.replace(""""id":"b"""", """"id":"a""""))),
            "unique")
        rejects(pack(question("q", "text_input", input.replace(""""id":"f2"""", """"id":"f1""""))),
            "unique")
        rejects(pack(question("q", "text_input", input.replace("""["-"]""", "[]"))), "fields[1]")
        rejects(pack(question("q", "matching", matching.replace(""""rightId":"r1"""", """"rightId":"unknown""""))),
            "exactly once")
        rejects(pack(question("q", "matching", matching.replace(""""id":"r1"""", """"id":"l1""""))),
            "Duplicate matching element ID")
        rejects(pack(question("q", "sequence", sequence.replace("""["s2","s1"]""", """["s1","s1"]"""))),
            "exactly once")
        rejects(pack(question("q", "sequence", sequence.replace("""["s2","s1"]""", """["s1"]"""))),
            "exactly once")
    }

    @Test
    fun rejectsUnreachableAlternativesButPreservesOtherUnicodeCharacters() {
        for (key in listOf("", " ", " ответ", "ответ ")) {
            for (answers in listOf("""["$key"]""", """["-","$key"]""")) {
                val fields = input.replace("""["-"]""", answers)
                rejects(pack(question("q", "text_input", fields)), "question q, field f2")
            }
        }
        val valid = input.replace("""["-"]""", """["а  б","\tа","\u00a0"]""")
        ContentParser.parse(pack(question("q", "text_input", valid)), expectedGrade = 1)
    }

    private fun rejects(json: String, message: String, expectedGrade: Int = 1) {
        val error = assertThrows(IllegalArgumentException::class.java) {
            ContentParser.parse(json, expectedGrade)
        }
        assertTrue(error.message, error.message.orEmpty().contains(message))
    }

    private fun pack(vararg questions: String) = """
        {"contractVersion":"2.0.0","packageId":"RU01-CF2","grade":1,"scoringPolicyVersion":"CF-2.0.0",
         "manifestId":"MANIFEST","topics":[$topic],"rules":[$rule],"questions":[${questions.joinToString()}]}
    """.trimIndent()

    private fun question(id: String, format: String, payload: String) = """
        {"id":"$id","version":"r1","topicId":"t1","ruleId":"r1","direction":"Слово","skillId":"skill",
         "skillVersion":"1.0","format":"$format","text":"Вопрос","stimulus":"Ё\u0301ж\nЧасть 2",
         "explanation":"Объяснение с Ё\u0301","difficulty":2,"evidenceRefs":[{"id":"e1","sourceId":"pdf1","page":5}],
         "decisionId":"decision-$id",$payload}
    """.trimIndent()

    private val topic = """{"id":"t1","title":"Тема","order":1,"description":"Описание"}"""
    private val rule = """{"id":"r1","title":"Название","explanation":"Правило"}"""
    private val choice = """"options":[{"id":"a","text":"Е"},{"id":"b","text":"Ё"}],"correctOptionId":"b""""
    private val input = """"fields":[{"id":"f1","label":"Буква","acceptedAnswers":["Ё","е\u0308"]},
        {"id":"f2","label":"Знак","acceptedAnswers":["-"]}]"""
    private val matching = """"left":[{"id":"l1","text":"Л"}],"right":[{"id":"r1","text":"П"}],
        "pairs":[{"leftId":"l1","rightId":"r1"}]"""
    private val sequence = """"items":[{"id":"s1","text":"А"},{"id":"s2","text":"Б"}],"orderIds":["s2","s1"]"""
}
