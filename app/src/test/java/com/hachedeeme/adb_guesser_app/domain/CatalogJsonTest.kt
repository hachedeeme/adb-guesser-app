package com.hachedeeme.adb_guesser_app.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogJsonTest {
    @Test
    fun decodesCatalogJson() {
        val catalog = Json.decodeFromString<Catalog>(
            """
            {
              "franchises": [
                {
                  "id": "one-piece",
                  "title": "One Piece",
                  "dir": "packs/one-piece",
                  "modes": [
                    { "id": "manga", "title": "Manga", "pack": "pack-manga.json" },
                    { "id": "anime", "title": "Anime", "pack": "pack-anime.json" }
                  ]
                }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(1, catalog.franchises.size)
        val franchise = catalog.franchises.single()
        assertEquals("one-piece", franchise.id)
        assertEquals("One Piece", franchise.title)
        assertEquals("packs/one-piece", franchise.dir)
        assertEquals(2, franchise.modes.size)
        val manga = franchise.modes[0]
        assertEquals("manga", manga.id)
        assertEquals("Manga", manga.title)
        assertEquals("pack-manga.json", manga.pack)
        val anime = franchise.modes[1]
        assertEquals("anime", anime.id)
        assertEquals("Anime", anime.title)
        assertEquals("pack-anime.json", anime.pack)
    }
}
