package com.hachedeeme.adb_guesser_app.domain

import java.text.Normalizer

class AnswerMatcher(cards: List<Card>) {
    private val tokensById: Map<String, Set<String>> =
        cards.associate { it.id to tokens(it.answer) }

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
