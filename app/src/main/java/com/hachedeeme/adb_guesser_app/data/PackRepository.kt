package com.hachedeeme.adb_guesser_app.data

import android.content.Context
import com.hachedeeme.adb_guesser_app.domain.Pack
import kotlinx.serialization.json.Json

object PackRepository {
    const val PACK_DIR = "packs/one-piece"

    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): Pack {
        val text = context.assets.open("$PACK_DIR/pack.json")
            .bufferedReader()
            .use { it.readText() }
        return json.decodeFromString<Pack>(text)
    }

    fun imageAssetPath(relativePath: String): String = "$PACK_DIR/$relativePath"
}
