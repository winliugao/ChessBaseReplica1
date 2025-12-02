package com.example.chessbasereplica


import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button


class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        findViewById<Button>(R.id.btn_opening_whites).setOnClickListener {
            openBase("Opening-Whites")
        }
        findViewById<Button>(R.id.btn_opening_blacks).setOnClickListener {
            openBase("Opening-Blacks")
        }
        findViewById<Button>(R.id.btn_tactics).setOnClickListener {
            openBase("Tactics")
        }
        findViewById<Button>(R.id.btn_problems).setOnClickListener {
            openBase("Problems")
        }
    }


    private fun openBase(base: String) {
        val i = Intent(this, GameActivity::class.java)
        i.putExtra("base", base)
        startActivity(i)
    }
}