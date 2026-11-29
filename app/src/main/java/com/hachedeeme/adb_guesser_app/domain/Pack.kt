package com.hachedeeme.adb_guesser_app.domain

import kotlinx.serialization.Serializable

@Serializable
data class Pack(
    val id: String,
    val title: String,
    val prompt: String,
    val cards: List<Card>,
)
