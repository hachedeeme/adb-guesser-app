package com.hachedeeme.adb_guesser_app.domain

import kotlinx.serialization.Serializable

@Serializable
data class Catalog(
    val franchises: List<Franchise>,
)

@Serializable
data class Franchise(
    val id: String,
    val title: String,
    val dir: String,
    val modes: List<Mode>,
)

@Serializable
data class Mode(
    val id: String,
    val title: String,
    val pack: String,
)
