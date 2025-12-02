package com.example.chessbasereplica

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class ChessBoardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {


    private val light = Paint().apply { style = Paint.Style.FILL }
    private val dark = Paint().apply { style = Paint.Style.FILL }
    private val hintPaint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 6f }


    private var squareSize = 0f
    private var selection: Pair<Int, Int>? = null


    private var onMove: ((from: String, to: String) -> Unit)? = null


    init {
        light.color = 0xFFDDB88B.toInt()
        dark.color = 0xFF8B5A2B.toInt()
        hintPaint.color = 0xFF00AA00.toInt()
    }


    fun setOnMoveListener(l: (String, String) -> Unit) {
        onMove = l
    }


    fun showHint(move: String?) {
// move in uci like e2e4
// We could highlight squares; for now just invalidate and (in future) store hint
// TODO
        invalidate()
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        squareSize = (width.coerceAtMost(height) / 8f)
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                val left = c * squareSize
                val top = r * squareSize
                val isLight = (r + c) % 2 == 0
                canvas.drawRect(left, top, left + squareSize, top + squareSize, if (isLight) light else dark)
            }
        }


// selection highlight
        selection?.let { (r, c) ->
            val left = c * squareSize
            val top = r * squareSize
            canvas.drawRect(left + 4f, top + 4f, left + squareSize - 4f, top + squareSize - 4f, hintPaint)
        }
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return true
        val c = (event.x / squareSize).toInt().coerceIn(0, 7)
        val r = (event.y / squareSize).toInt().coerceIn(0, 7)
        val boardRow = r
        val boardCol = c
        val coord = coordFrom(boardRow, boardCol)


        if (selection == null) {
            selection = Pair(boardRow, boardCol)
            invalidate()
        } else {
            val from = coordFrom(selection!!.first, selection!!.second)
            val to = coord
            selection = null
            invalidate()
            onMove?.invoke(from, to)
        }
        return true
    }


    private fun coordFrom(row: Int, col: Int): String {
// row 0 at top -> rank 8
        val file = 'a' + col
        val rank = 8 - row
        return "$file$rank"
    }
}