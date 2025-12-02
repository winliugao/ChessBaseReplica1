package com.example.chessbasereplica

data class GameModel(
    val id: String,
    val base: String,
    val moves: MutableList<String> = mutableListOf(),
    var initialFen: String = "startpos",
    var lastUpdated: Long = System.currentTimeMillis()
)