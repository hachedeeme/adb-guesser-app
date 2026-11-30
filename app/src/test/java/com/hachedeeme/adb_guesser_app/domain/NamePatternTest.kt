package com.hachedeeme.adb_guesser_app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class NamePatternTest {
    @Test
    fun patternFollowsTheNormalizedName() {
        assertEquals(listOf("ashura", "doji"), NamePattern.from("Ashura Doji").words)
        assertEquals(listOf("monkey", "d", "luffy"), NamePattern.from("Monkey D. Luffy").words)
        assertEquals(listOf("bell", "mere"), NamePattern.from("Bell-mère").words)
        assertEquals(listOf("mr", "11"), NamePattern.from("Mr. 11").words)
    }

    @Test
    fun prefixOpensThoseLettersAndKeepsWhatWasAlreadyOpen() {
        val pattern = NamePattern.from("Ashura Doji")
        val afterAsh = pattern.reveal("ash")
        assertEquals(setOf(0 to 0, 0 to 1, 0 to 2), afterAsh)

        val afterDoji = pattern.reveal("doji", afterAsh)
        assertEquals(
            afterAsh + setOf(1 to 0, 1 to 1, 1 to 2, 1 to 3),
            afterDoji,
        )
    }

    @Test
    fun severalWordsInOneGuessOpenEachPrefix() {
        val pattern = NamePattern.from("Ashura Doji")
        assertEquals(
            setOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1),
            pattern.reveal("ash do"),
        )
    }

    @Test
    fun singleLetterOnlyOpensAOneLetterWord() {
        assertEquals(emptySet<Pair<Int, Int>>(), NamePattern.from("Ashura Doji").reveal("a"))

        val luffy = NamePattern.from("Monkey D. Luffy")
        assertEquals(setOf(1 to 0), luffy.reveal("d"))
        assertEquals(emptySet<Pair<Int, Int>>(), luffy.reveal("m"))
    }

    @Test
    fun guessThatMatchesNothingLeavesTheOpenLetters() {
        val pattern = NamePattern.from("Ashura Doji")
        val opened = pattern.reveal("ash")
        assertEquals(opened, pattern.reveal("xyz", opened))
        assertEquals(opened, pattern.reveal("dojix", opened))
    }

    @Test
    fun accentAndCaseDoNotChangeThePrefix() {
        val pattern = NamePattern.from("Ashura Doji")
        assertEquals(pattern.reveal("ash"), pattern.reveal("Ásh"))
    }

    @Test
    fun hintOpensTheNextClosedLetterInOrder() {
        val pattern = NamePattern.from("Ashura Doji")
        val afterAsh = pattern.reveal("ash")
        val next = pattern.hint(afterAsh)
        assertEquals(afterAsh + (0 to 3), next)

        val intoSecondWord = pattern.hint(pattern.reveal("ashura"))
        assertEquals(pattern.reveal("ashura") + (1 to 0), intoSecondWord)
    }

    @Test
    fun hintSkipsLettersThatAreAlreadyOpen() {
        val pattern = NamePattern.from("Ab")
        assertEquals(setOf(0 to 0), pattern.hint())
        assertEquals(setOf(0 to 0, 0 to 1), pattern.hint(setOf(0 to 0)))
    }

    @Test
    fun hintOpensTwoLettersFromAWordOfEightOrMore() {
        val bavarois = NamePattern.from("Charlotte Bavarois")
        assertEquals(setOf(1 to 0, 1 to 1), bavarois.hint(wordIndexes = listOf(1)))

        val brownie = NamePattern.from("Charlotte Brownie")
        assertEquals(setOf(1 to 0), brownie.hint(wordIndexes = listOf(1)))
    }

    @Test
    fun hintStaysInsideTheWordThatIdentifiesTheCharacter() {
        val pattern = NamePattern.from("Charlotte Amande")
        assertEquals(setOf(1 to 0), pattern.hint(wordIndexes = listOf(1)))
    }

    @Test
    fun hintOpensWhateverIsLeftWhenFewerLettersRemain() {
        val pattern = NamePattern.from("abcdefgh")
        val opened = (0..6).map { 0 to it }.toSet()
        assertEquals(opened + (0 to 7), pattern.hint(opened))
    }

    @Test
    fun hintOnAFullPatternChangesNothing() {
        val pattern = NamePattern.from("Bob")
        val opened = setOf(0 to 0, 0 to 1, 0 to 2)
        assertEquals(0, pattern.closedCount(opened))
        assertEquals(opened, pattern.hint(opened))
    }
}
