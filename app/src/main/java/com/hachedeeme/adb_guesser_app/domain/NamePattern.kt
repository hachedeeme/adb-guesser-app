package com.hachedeeme.adb_guesser_app.domain

data class NamePattern(val words: List<String>) {
    fun closedCount(
        opened: Set<Pair<Int, Int>> = emptySet(),
        wordIndexes: List<Int> = words.indices.toList(),
    ): Int = closedSlots(opened, wordIndexes).size

    fun hint(
        opened: Set<Pair<Int, Int>> = emptySet(),
        wordIndexes: List<Int> = words.indices.toList(),
    ): Set<Pair<Int, Int>> {
        val closed = closedSlots(opened, wordIndexes)
        if (wordIndexes.isEmpty() || closed.isEmpty()) return opened
        val longest = wordIndexes.maxOf { words[it].length }
        val count = if (longest >= TwoLettersFrom) 2 else 1
        return opened + closed.take(count)
    }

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

    private fun closedSlots(
        opened: Set<Pair<Int, Int>>,
        wordIndexes: List<Int>,
    ): List<Pair<Int, Int>> =
        wordIndexes.flatMap { wordIndex ->
            words[wordIndex].indices.map { wordIndex to it }.filter { it !in opened }
        }

    companion object {
        fun from(answer: String) = NamePattern(wordsOf(answer))
    }
}

private const val TwoLettersFrom = 8

private fun wordsOf(text: String): List<String> =
    AnswerMatcher.normalize(text).split(' ').filter { it.isNotEmpty() }
