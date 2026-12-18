package com.example.snakegame

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        gameView = findViewById(R.id.gameView)
    }

    override fun onResume() {
        super.onResume()
        gameView.setActive(true)
    }

    override fun onPause() {
        gameView.setActive(false)
        super.onPause()
    }
}
