package com.hachedeeme.adb_guesser_app.data

import android.content.Context
import com.hachedeeme.adb_guesser_app.domain.Catalog
import com.hachedeeme.adb_guesser_app.domain.Franchise
import com.hachedeeme.adb_guesser_app.domain.Mode
import com.hachedeeme.adb_guesser_app.domain.Pack
import kotlinx.serialization.json.Json

object PackRepository {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadCatalog(context: Context): Catalog {
        val text = context.assets.open("catalog.json")
            .bufferedReader()
            .use { it.readText() }
        return json.decodeFromString<Catalog>(text)
    }

    fun loadPack(context: Context, franchise: Franchise, mode: Mode): Pack {
        val text = context.assets.open("${franchise.dir}/${mode.pack}")
            .bufferedReader()
            .use { it.readText() }
        return json.decodeFromString<Pack>(text)
    }

    fun imageAssetPath(franchiseDir: String, relativePath: String): String =
        "$franchiseDir/$relativePath"
}
