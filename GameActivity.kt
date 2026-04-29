package com.tuapp.braintrainer

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random
import android.content.Intent
import android.view.Menu
import android.view.MenuItem

class GameActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var tvScore: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvOperation: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var buttons: List<Button>

    private var level = "FÁCIL"
    private var score = 0
    private var total = 0
    private var correctAnswer = 0
    private var answered = false
    private var timer: CountDownTimer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val gameDuration = 60_000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        level = intent.getStringExtra("LEVEL") ?: "FÁCIL"

        tvTimer     = findViewById(R.id.tvTimer)
        tvScore     = findViewById(R.id.tvScore)
        tvLevel     = findViewById(R.id.tvLevel)
        tvOperation = findViewById(R.id.tvOperation)
        tvFeedback  = findViewById(R.id.tvFeedback)

        buttons = listOf(
            findViewById(R.id.btnA),
            findViewById(R.id.btnB),
            findViewById(R.id.btnC),
            findViewById(R.id.btnD)
        )

        tvLevel.text = level

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener { onAnswerSelected(index) }
        }

        startTimer()
        generateQuestion()
    }

    private fun startTimer() {
        timer?.cancel()
        tvTimer.setTextColor(Color.parseColor("#4FC3F7"))

        timer = object : CountDownTimer(gameDuration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000).toInt()
                tvTimer.text = "${secondsLeft}s"
                if (secondsLeft <= 10) {
                    tvTimer.setTextColor(Color.RED)
                }
            }
            override fun onFinish() {
                tvTimer.text = "0s"
                endGame()
            }
        }.start()
    }

    private fun generateQuestion() {
        answered = false
        tvFeedback.text = ""
        resetButtonColors()

        val (a, b, op) = generateOperation()
        correctAnswer = calculate(a, b, op)
        tvOperation.text = "$a $op $b"

        val options = generateOptions(correctAnswer)
        options.shuffle()

        buttons.forEachIndexed { i, btn ->
            btn.text = options[i].toString()
            btn.isEnabled = true
        }
    }

    private fun generateOperation(): Triple<Int, Int, String> {
        val ops: List<String>
        val range: IntRange

        when (level) {
            "FÁCIL" -> {
                ops = listOf("+", "-")
                range = 0..10
            }
            "INTERMEDIO" -> {
                ops = listOf("+", "-", "*")
                range = 0..20
            }
            else -> {
                ops = listOf("+", "-", "*", "/")
                range = 1..50
            }
        }

        val op = ops.random()
        var a = range.random()
        var b = range.random()

        if (op == "/") {
            if (b == 0) b = 1
            a = b * (1..10).random()
            if (a > 50) a = b * (1..3).random()
            if (a == 0) a = b
        }

        return Triple(a, b, op)
    }

    private fun calculate(a: Int, b: Int, op: String): Int {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> a / b
            else -> 0
        }
    }

    private fun generateOptions(correct: Int): MutableList<Int> {
        val options = mutableSetOf(correct)
        var attempts = 0
        while (options.size < 4 && attempts < 200) {
            val offset = Random.nextInt(1, 20) * if (Random.nextBoolean()) 1 else -1
            options.add(correct + offset)
            attempts++
        }
        var extra = correct + 1
        while (options.size < 4) {
            if (!options.contains(extra)) options.add(extra)
            extra++
        }
        return options.toMutableList()
    }

    private fun onAnswerSelected(index: Int) {
        if (answered) return
        answered = true
        total++
        buttons.forEach { it.isEnabled = false }

        val selected = buttons[index].text.toString().toIntOrNull() ?: return

        if (selected == correctAnswer) {
            score++
            tvFeedback.text = "✅ ¡Correcto!"
            tvFeedback.setTextColor(Color.GREEN)
            buttons[index].backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#2E7D32"))
        } else {
            tvFeedback.text = "❌ Incorrecto"
            tvFeedback.setTextColor(Color.RED)
            buttons[index].backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#B71C1C"))
            // Resaltar la respuesta correcta
            buttons.find { it.text.toString().toIntOrNull() == correctAnswer }
                ?.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#2E7D32"))
        }

        tvScore.text = "$score/$total"
        handler.postDelayed({ generateQuestion() }, 900)
    }

    private fun resetButtonColors() {
        buttons.forEach {
            it.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#4A148C"))
        }
    }

    private fun endGame() {
        handler.removeCallbacksAndMessages(null)
        buttons.forEach { it.isEnabled = false }
        AppData.addSession(score, total, level)

        AlertDialog.Builder(this)
            .setTitle("⏱ ¡Tiempo!")
            .setMessage("Nivel: $level\nPuntaje: $score / $total")
            .setPositiveButton("🔄 Jugar de nuevo") { _, _ ->
                score = 0
                total = 0
                tvScore.text = "0/0"
                startTimer()
                generateQuestion()
            }
            .setNegativeButton("🏠 Salir") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        handler.removeCallbacksAndMessages(null)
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
                timer?.cancel()
                handler.removeCallbacksAndMessages(null)
                finishAffinity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}