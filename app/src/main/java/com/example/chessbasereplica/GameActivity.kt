package com.example.chessbasereplica

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GameActivity : AppCompatActivity() {
    private lateinit var repo: GameRepository
    private lateinit var currentGame: GameModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        repo = GameRepository(applicationContext)
        val base = intent.getStringExtra("base") ?: "Opening-Whites"
        findViewById<TextView>(R.id.tv_header).text = "Base: $base"

        // create a new game for the base (in production show list & open existing)
        currentGame = repo.createNew(base)

        val board = findViewById<ChessBoardView>(R.id.chessBoard)
        board.setOnMoveListener { from, to ->
            // convert to UCI like e2e4
            val uciMove = from + to
            currentGame.moves.add(uciMove)
            repo.save(currentGame)
        }

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            repo.save(currentGame)
        }

        findViewById<Button>(R.id.btn_back).setOnClickListener { finish() }

        findViewById<Button>(R.id.btn_best_move).setOnClickListener {
            // Query Stockfish in background
            CoroutineScope(Dispatchers.IO).launch {
                val best = EngineHelper.getBestMoveFor(currentGame)
                runOnUiThread {
                    board.showHint(best)
                }
            }
        }
    }
}