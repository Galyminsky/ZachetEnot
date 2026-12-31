package com.galyaminsky.zachetenot.data

import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.ContentPackageMetadata
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.EvidenceRef
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.Rule
import com.galyaminsky.zachetenot.domain.model.TextField
import com.galyaminsky.zachetenot.domain.model.Topic
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

object ContentParser {
    private val questionFields = setOf(
        "id", "version", "topicId", "ruleId", "direction", "skillId", "skillVersion",
        "difficulty", "format", "text", "stimulus", "explanation", "evidenceRefs", "decisionId"
    )

    private val choiceFields = questionFields + setOf("options", "correctOptionId")
    private val inputFields = questionFields + "fields"
    private val matchingFields = questionFields + setOf("left", "right", "pairs")
    private val sequenceFields = questionFields + setOf("items", "orderIds")

    fun parse(json: String, expectedGrade: Int): ContentBundle {
        require(expectedGrade in 1..4) { "Expected class from 1 to 4: $expectedGrade" }
        val root = StrictJson.parse(json).asObject("Package")
        root.requireFields("contractVersion", "packageId", "grade", "scoringPolicyVersion",
            "manifestId", "topics", "rules", "questions")
        val contract = root.string("contractVersion")
        require(contract == "2.0.0") { "Unsupported contractVersion: $contract" }
        val policy = root.string("scoringPolicyVersion")
        require(policy == "CF-2.0.0") { "Unsupported scoringPolicyVersion: $policy" }
        val grade = root.int("grade")
        require(grade == expectedGrade) { "Package class $grade does not match requested class $expectedGrade" }
        val metadata = ContentPackageMetadata(
            contractVersion = contract,
            packageId = root.nonBlank("packageId"),
            grade = grade,
            scoringPolicyVersion = policy,
            manifestId = root.nonBlank("manifestId")
        )

        val topics = root.readObjects("topics") {
            requireFields("id", "title", "order", "description")
            Topic(nonBlank("id"), nonBlank("title"), int("order"), string("description"))
        }
        val rules = root.readObjects("rules") {
            requireFields("id", "title", "explanation")
            Rule(nonBlank("id"), nonBlank("title"), nonBlank("explanation"))
        }
        val topicIds = uniqueIds("topic", topics.map { it.id })
        val ruleIds = uniqueIds("rule", rules.map { it.id })
        val questions = root.readObjects("questions") {
            val topicId = nonBlank("topicId")
            val ruleId = nonBlank("ruleId")
            require(topicId in topicIds) { "Unknown topicId: $topicId" }
            require(ruleId in ruleIds) { "Unknown ruleId: $ruleId" }
            readQuestion(grade, topicId, ruleId)
        }
        uniqueIds("question", questions.map { it.id })

        return ContentBundle(topics, rules, questions, metadata)
    }

    private fun JsonObject.readQuestion(grade: Int, topicId: String, ruleId: String): Question {
        val questionId = nonBlank("id")
        val task = when (val format = string("format")) {
            "single_choice" -> {
                requireFields(choiceFields)
                QuestionTask.SingleChoice(readOptions("options"), nonBlank("correctOptionId"))
            }
            "text_input" -> {
                requireFields(inputFields)
                QuestionTask.TextInput(readObjects("fields") {
                    requireFields("id", "label", "acceptedAnswers")
                    val fieldId = nonBlank("id")
                    val acceptedAnswers = strings("acceptedAnswers")
                    require(acceptedAnswers.isNotEmpty()) { "acceptedAnswers must not be empty" }
                    require(acceptedAnswers.all { it.isNotEmpty() && it == it.trim(' ') }) {
                        "Unreachable acceptedAnswers value in question $questionId, field $fieldId"
                    }
                    TextField(fieldId, nonBlank("label"), acceptedAnswers)
                })
            }
            "matching" -> {
                requireFields(matchingFields)
                val left = readOptions("left")
                val right = readOptions("right")
                require(left.isNotEmpty() && right.isNotEmpty()) { "Both matching columns must contain elements" }
                uniqueIds("matching element", (left + right).map { it.id })
                val pairs = readObjects("pairs") {
                    requireFields("leftId", "rightId")
                    MatchedPair(nonBlank("leftId"), nonBlank("rightId"))
                }
                QuestionTask.Matching(left, right, pairs)
            }
            "sequence" -> {
                requireFields(sequenceFields)
                val items = readOptions("items")
                require(items.isNotEmpty()) { "Sequence items must not be empty" }
                QuestionTask.Sequence(items, strings("orderIds"))
            }
            else -> throw IllegalArgumentException("Unknown question format: $format")
        }
        val direction = string("direction")
        val evidence = readObjects("evidenceRefs") {
            requireFields("id", "sourceId", "page")
            val page = int("page")
            require(page > 0) { "page must be positive" }
            EvidenceRef(nonBlank("id"), nonBlank("sourceId"), page)
        }
        require(evidence.toSet().size == evidence.size) { "Duplicate evidenceRefs entry" }

        return Question(
            id = questionId,
            topicId = topicId,
            ruleId = ruleId,
            text = nonBlank("text"),
            task = task,
            grade = grade,
            direction = requireNotNull(Direction.entries.firstOrNull { it.label == direction }) {
                "Unknown direction: $direction"
            },
            difficulty = int("difficulty"),
            stimulus = string("stimulus"),
            explanation = nonBlank("explanation"),
            version = nonBlank("version"),
            skillId = nonBlank("skillId"),
            skillVersion = nonBlank("skillVersion"),
            evidenceRefs = evidence,
            decisionId = nonBlank("decisionId")
        )
    }

    private fun JsonObject.readOptions(key: String) = readObjects(key) {
        requireFields("id", "text")
        Option(nonBlank("id"), string("text"))
    }

    private fun uniqueIds(label: String, ids: List<String>): Set<String> {
        val seen = mutableSetOf<String>()
        ids.forEach { id -> require(seen.add(id)) { "Duplicate $label ID: $id" } }
        return seen
    }

    private fun JsonObject.requireFields(vararg expected: String) = requireFields(expected.toSet())

    private fun JsonObject.requireFields(expected: Set<String>) {
        require(keys == expected) {
            "Invalid fields, missing=${expected - keys}, unexpected=${keys - expected}"
        }
    }

    private fun JsonObject.nonBlank(key: String) = string(key).also {
        require(it.isNotBlank()) { "$key must not be blank" }
    }

    private fun JsonObject.string(key: String) = get(key).asString(key)

    private fun JsonElement?.asString(label: String): String =
        requireNotNull((this as? JsonPrimitive)?.takeIf { it.isString }) {
            "$label must be a JSON string"
        }.content

    private fun JsonObject.int(key: String): Int =
        requireNotNull((get(key) as? JsonPrimitive)?.takeUnless { it.isString }?.content?.toIntOrNull()) {
            "$key must be a JSON integer"
        }

    private fun JsonObject.array(key: String): JsonArray =
        requireNotNull(get(key) as? JsonArray) { "$key must be a JSON array" }

    private fun JsonObject.strings(key: String) =
        array(key).mapIndexed { index, value -> value.asString("$key[$index]") }

    private fun JsonElement.asObject(label: String): JsonObject =
        requireNotNull(this as? JsonObject) { "$label must be a JSON object" }

    private fun <T> JsonObject.readObjects(key: String, read: JsonObject.() -> T): List<T> =
        array(key).mapIndexed { index, value ->
            val path = "$key[$index]"
            try {
                read(value.asObject(path))
            } catch (error: IllegalArgumentException) {
                throw IllegalArgumentException("$path: ${error.message}", error)
            }
        }
}
