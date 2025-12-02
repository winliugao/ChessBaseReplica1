package com.example.chessbasereplica

import android.content.Context
import com.google.gson.Gson
import java.io.File
import java.util.UUID

class GameRepository(private val context: Context) {
    private val baseDir: File = File(context.filesDir, "chess_bases").apply { mkdirs() }
    private val gson = Gson()

    fun save(game: GameModel) {
        game.lastUpdated = System.currentTimeMillis()
        val f = File(baseDir, "${game.base}_${game.id}.json")
        f.writeText(gson.toJson(game))
    }

    fun list(base: String): List<GameModel> {
        val files = baseDir.listFiles { _, name -> name.startsWith(base) } ?: arrayOf()
        return files.mapNotNull {
            try { gson.fromJson(it.readText(), GameModel::class.java) } catch (e: Exception) { null }
        }
    }

    fun createNew(base: String): GameModel {
        val g = GameModel(UUID.randomUUID().toString(), base)
        save(g)
        return g
    }
}