package com.hachedeeme.adb_guesser_app.domain

data class NamePattern(val words: List<String>) {
    fun reveal(guess: String, opened: Set<Pair<Int, Int>> = emptySet()): Set<Pair<Int, Int>> {
        val next = opened.toMutableSet()
        for (token in wordsOf(guess)) {
            words.forEachIndexed { wordIndex, word ->
                val singleLetterWord = token.length == 1 && word.length == 1
                if ((token.length >= 2 || singleLetterWord) && word.startsWith(token)) {
                    for (letterIndex in token.indices) {
                        next += wordIndex to letterIndex
                    }
                }
            }
        }
        return next
    }

    companion object {
        fun from(answer: String) = NamePattern(wordsOf(answer))
    }
}

private fun wordsOf(text: String): List<String> =
    AnswerMatcher.normalize(text).split(' ').filter { it.isNotEmpty() }
