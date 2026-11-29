package com.hachedeeme.adb_guesser_app.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PackJsonTest {
    @Test
    fun decodesPackJson() {
        val pack = Json.decodeFromString<Pack>(
            """
            {
              "id": "one-piece",
              "title": "One Piece",
              "prompt": "¿Quién es?",
              "cards": [
                {
                  "id": "3f9a1c2e",
                  "answer": "Monkey D. Luffy",
                  "images": [
                    "images/3f9a1c2e_pre_timeskip.webp",
                    "images/3f9a1c2e_post_timeskip.webp"
                  ],
                  "source": "https://onepiece.fandom.com/wiki/Monkey_D._Luffy"
                }
              ]
            }
            """.trimIndent(),
        )

        assertEquals("one-piece", pack.id)
        assertEquals("One Piece", pack.title)
        assertEquals("¿Quién es?", pack.prompt)
        assertEquals(1, pack.cards.size)
        val card = pack.cards.single()
        assertEquals("3f9a1c2e", card.id)
        assertEquals("Monkey D. Luffy", card.answer)
        assertEquals(
            listOf(
                "images/3f9a1c2e_pre_timeskip.webp",
                "images/3f9a1c2e_post_timeskip.webp",
            ),
            card.images,
        )
        assertEquals("https://onepiece.fandom.com/wiki/Monkey_D._Luffy", card.source)
    }
}
