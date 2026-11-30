package com.hachedeeme.adb_guesser_app.domain

import java.text.Normalizer

class AnswerMatcher(cards: List<Card>) {
    private val tokensById: Map<String, Set<String>> =
        cards.associate { it.id to tokens(it.answer) }

    private val cardCountByToken: Map<String, Int> =
        tokensById.values
            .asSequence()
            .flatMap { it }
            .groupingBy { it }
            .eachCount()

    fun distinctiveWordIndexes(words: List<String>): List<Int> {
        val unique = words.indices.filter { cardCountByToken[words[it]] == 1 }
        return unique.ifEmpty { words.indices.toList() }
    }

    fun isCorrect(guess: String, target: Card): Boolean {
        val guessTokens = tokens(guess)
        if (guessTokens.isEmpty()) return false
        if (normalize(guess) == normalize(target.answer)) return true

        val matches = tokensById.filterValues { it.containsAll(guessTokens) }
        return matches.keys == setOf(target.id)
    }

    companion object {
        private val DIACRITICS = Regex("\\p{Mn}+")
        private val NON_ALNUM = Regex("[^a-z0-9]+")

        fun normalize(text: String): String =
            Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
                .replace(DIACRITICS, "")
                .replace(NON_ALNUM, " ")
                .trim()

        fun tokens(text: String): Set<String> =
            normalize(text).split(" ").filter { it.isNotEmpty() }.toSet()
    }
}
