package com.tuapp.braintrainer

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnEasy).setOnClickListener {
            startGame("FÁCIL")
        }
        findViewById<Button>(R.id.btnMedium).setOnClickListener {
            startGame("INTERMEDIO")
        }
        findViewById<Button>(R.id.btnHard).setOnClickListener {
            startGame("AVANZADO")
        }
    }

    private fun startGame(level: String) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("LEVEL", level)
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menuHistory -> {
                startActivity(Intent(this, HistoryActivity::class.java))
                true
            }
            R.id.menuExit -> {
                finishAffinity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}