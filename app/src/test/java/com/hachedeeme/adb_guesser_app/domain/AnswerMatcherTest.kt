package com.hachedeeme.adb_guesser_app.domain

import org.junit.Assert.assertEquals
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

    @Test
    fun distinctiveWordsSkipASharedFamilyName() {
        val amande = card("amande", "Charlotte Amande")
        val pudding = card("pudding", "Charlotte Pudding")
        val family = AnswerMatcher(listOf(amande, pudding))
        assertEquals(listOf(1), family.distinctiveWordIndexes(listOf("charlotte", "amande")))
    }

    @Test
    fun everyUniqueWordStays() {
        val doji = card("doji", "Ashura Doji")
        val alone = AnswerMatcher(listOf(doji))
        assertEquals(listOf(0, 1), alone.distinctiveWordIndexes(listOf("ashura", "doji")))
    }

    @Test
    fun noUniqueWordUsesTheWholeName() {
        val lola = card("lola", "Charlotte Lola")
        val zombie = card("zombie", "Lola")
        val family = AnswerMatcher(listOf(lola, zombie, card("charlotte", "Charlotte")))
        assertEquals(listOf(0, 1), family.distinctiveWordIndexes(listOf("charlotte", "lola")))
    }

    private fun card(id: String, answer: String) = Card(id, answer, emptyList())
}
