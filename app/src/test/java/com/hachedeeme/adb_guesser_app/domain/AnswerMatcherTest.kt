package com.hachedeeme.adb_guesser_app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerMatcherTest {
    private val luffy = card("luffy", "Monkey D. Luffy")
    private val dragon = card("dragon", "Monkey D. Dragon")
    private val jose = card("jose", "José")
    private val bob = card("bob", "Bob")
    private val bobSmith = card("bob-smith", "Bob Smith")
    private val matcher = AnswerMatcher(listOf(luffy, dragon, jose, bob, bobSmith))

    @Test
    fun fullNameIgnoresCaseAndPunctuation() {
        assertTrue(matcher.isCorrect("Monkey D. Luffy", luffy))
        assertTrue(matcher.isCorrect("monkey d luffy", luffy))
    }

    @Test
    fun accentIsOptional() {
        assertTrue(matcher.isCorrect("Jose", jose))
    }

    @Test
    fun uniqueTokenMatches() {
        assertTrue(matcher.isCorrect("luffy", luffy))
    }

    @Test
    fun sharedTokenDoesNotMatch() {
        assertFalse(matcher.isCorrect("monkey", luffy))
        assertFalse(matcher.isCorrect("monkey", dragon))
    }

    @Test
    fun exactShortNameWinsOverLongerCard() {
        assertTrue(matcher.isCorrect("Bob", bob))
        assertFalse(matcher.isCorrect("Bob", bobSmith))
    }

    @Test
    fun blankGuessIsIncorrect() {
        assertFalse(matcher.isCorrect("", luffy))
        assertFalse(matcher.isCorrect("   ", luffy))
    }

    @Test
    fun guessForAnotherCardIsIncorrect() {
        assertFalse(matcher.isCorrect("dragon", luffy))
    }

    private fun card(id: String, answer: String) = Card(id, answer, emptyList())
}
