package com.hachedeeme.adb_guesser_app.domain

import kotlinx.serialization.Serializable

@Serializable
data class Card(
    val id: String,
    val answer: String,
    val images: List<String>,
    val source: String? = null,
)
