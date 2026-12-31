package com.galyaminsky.zachetenot.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/** Checks source tokens before JsonObject can collapse repeated keys. */
internal object StrictJson {
    fun parse(source: String): JsonElement {
        StructureCheck(source).check()
        return Json.parseToJsonElement(source)
    }

    private class StructureCheck(private val source: String) {
        private var offset = 0

        fun check() {
            readValue(depth = 0)
            skipWhitespace()
            if (offset != source.length) invalid("Unexpected content after JSON value")
        }

        private fun readValue(depth: Int) {
            if (depth > 32) invalid("JSON nesting is too deep for a content package")
            skipWhitespace()
            when (peek()) {
                '{' -> readObject(depth)
                '[' -> readArray(depth)
                '"' -> readString()
                else -> readPrimitive()
            }
        }

        private fun readObject(depth: Int) {
            expect('{')
            if (take('}')) return

            val keys = mutableSetOf<String>()
            do {
                skipWhitespace()
                val start = offset
                readString()
                val raw = source.substring(start + 1, offset - 1)
                val key = if ('\\' in raw) {
                    (Json.parseToJsonElement(source.substring(start, offset)) as JsonPrimitive).content
                } else raw
                if (!keys.add(key)) invalid("Duplicate JSON key '$key'")
                expect(':')
                readValue(depth + 1)
            } while (take(','))
            expect('}')
        }

        private fun readArray(depth: Int) {
            expect('[')
            if (take(']')) return

            do {
                readValue(depth + 1)
            } while (take(','))
            expect(']')
        }

        private fun readString() {
            expect('"')
            while (offset < source.length) {
                when (val character = source[offset++]) {
                    '"' -> return
                    '\\' -> readEscape()
                    else -> if (character < ' ') invalid("Unescaped control character in JSON string")
                }
            }
            invalid("Unterminated JSON string")
        }

        private fun readEscape() {
            when (peek()) {
                '"', '\\', '/', 'b', 'f', 'n', 'r', 't' -> offset++
                'u' -> {
                    offset++
                    repeat(4) {
                        val character = peek() ?: invalid("Incomplete JSON Unicode escape")
                        if (character !in '0'..'9' && character !in 'a'..'f' && character !in 'A'..'F') {
                            invalid("Invalid JSON Unicode escape")
                        }
                        offset++
                    }
                }
                else -> invalid("Invalid JSON escape")
            }
        }

        private fun readPrimitive() {
            val start = offset
            while (offset < source.length && source[offset] !in PRIMITIVE_END) offset++
            val token = source.substring(start, offset)
            if (token !in LITERALS && !NUMBER.matches(token)) invalid("Invalid JSON value")
        }

        private fun peek(): Char? = source.getOrNull(offset)

        private fun skipWhitespace() {
            while (offset < source.length && source[offset] in WHITESPACE) offset++
        }

        private fun take(character: Char): Boolean {
            skipWhitespace()
            if (peek() != character) return false
            offset++
            return true
        }

        private fun expect(character: Char) {
            if (!take(character)) invalid("Expected '$character'")
        }

        private fun invalid(message: String): Nothing =
            throw IllegalArgumentException("$message at JSON offset $offset")
    }

    private const val WHITESPACE = " \t\r\n"
    private const val PRIMITIVE_END = WHITESPACE + ",]}"
    private val LITERALS = setOf("null", "true", "false")
    private val NUMBER = Regex("""-?(0|[1-9][0-9]*)(\.[0-9]+)?([eE][+-]?[0-9]+)?""")
}
