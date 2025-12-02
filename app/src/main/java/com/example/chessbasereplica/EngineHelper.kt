package com.example.chessbasereplica

import android.content.Context
import java.io.File

/**
 * Extremely small UCI controller to call a Stockfish binary placed in assets/stockfish.
 *
 * You must place a compiled Android Stockfish binary in app/src/main/assets/stockfish
 * or later copy it into the app files dir and make it executable.
 */
object EngineHelper {

    private fun engineFile(context: Context): File {
        val f = File(context.filesDir, "stockfish")
        
        // Check if the file exists and is executable. If not, or if we want to force update
        // (simplified logic here: if not exists), copy from assets.
        if (!f.exists()) {
            try {
                // Attempt to open "stockfish" from assets. 
                // Note: In the user's project, "stockfish" is a directory containing the binary "stockfish-android-armv8".
                // We need to be specific about which file to copy.
                // For simplicity, we will try to open "stockfish-android-armv8" directly if "stockfish" fails 
                // or assume the user has placed the correct file at the root of assets or inside the folder properly.
                
                // Based on file listing, the binary is likely at: assets/stockfish/stockfish-android-armv8
                // But the previous code tried to open just "stockfish".
                
                val assetPath = "stockfish/stockfish-android-armv8" 
                // Fallback logic could be added, but let's target the likely correct path found in file listing.

                context.assets.open(assetPath).use { inp ->
                    f.outputStream().use { out -> inp.copyTo(out) }
                }
                f.setExecutable(true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return f
    }

    fun getBestMoveFor(game: GameModel): String? {
        // To keep the helper dependency-free we run the binary via ProcessBuilder
        // and interact via UCI commands.
        try {
            val ctx = App.instance.applicationContext
            val bin = engineFile(ctx)
            
            if (!bin.exists() || !bin.canExecute()) {
                System.err.println("Engine binary not found or not executable at ${bin.absolutePath}")
                return null
            }

            val pb = ProcessBuilder(bin.absolutePath)
            pb.redirectErrorStream(true)
            val proc = pb.start()

            val writer = proc.outputStream.bufferedWriter()
            val reader = proc.inputStream.bufferedReader()

            fun readUntil(prompt: String): String {
                val sb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line).append('\n')
                    if (line?.contains(prompt) == true) break
                }
                return sb.toString()
            }

            writer.write("uci\n")
            writer.flush()
            readUntil("uciok")

            // Build position command
            val pos = if (game.initialFen == "startpos") {
                if (game.moves.isEmpty()) "position startpos"
                else "position startpos moves ${game.moves.joinToString(" ")}"
            } else {
                if (game.moves.isEmpty()) "position fen ${game.initialFen}"
                else "position fen ${game.initialFen} moves ${game.moves.joinToString(" ")}"
            }

            writer.write(pos + "\n")
            writer.flush()

            writer.write("go depth 12\n")
            writer.flush()

            // read until bestmove
            var best: String? = null
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val l = line ?: break
                if (l.startsWith("bestmove")) {
                    val parts = l.split(' ')
                    if (parts.size >= 2) best = parts[1]
                    break
                }
            }

            writer.write("quit\n")
            writer.flush()
            proc.waitFor()

            return best
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}