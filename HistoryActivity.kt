package com.tuapp.braintrainer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val fmt = "%.1f"

        findViewById<TextView>(R.id.tvAvgAll).text =
            "Promedio general: ${fmt.format(AppData.averageAll())} pts"
        findViewById<TextView>(R.id.tvAvgEasy).text =
            "Promedio Fácil: ${fmt.format(AppData.averageByLevel("FÁCIL"))} pts"
        findViewById<TextView>(R.id.tvAvgMed).text =
            "Promedio Intermedio: ${fmt.format(AppData.averageByLevel("INTERMEDIO"))} pts"
        findViewById<TextView>(R.id.tvAvgHard).text =
            "Promedio Avanzado: ${fmt.format(AppData.averageByLevel("AVANZADO"))} pts"

        val rv = findViewById<RecyclerView>(R.id.rvSessions)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = SessionAdapter(AppData.sessions.reversed())
    }
}

class SessionAdapter(private val sessions: List<GameSession>) :
    RecyclerView.Adapter<SessionAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvLevel: TextView = view.findViewById(R.id.tvSessionLevel)
        val tvScore: TextView = view.findViewById(R.id.tvSessionScore)
        val tvDate: TextView  = view.findViewById(R.id.tvSessionDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = sessions[position]
        holder.tvLevel.text = s.level
        holder.tvScore.text = "${s.score} / ${s.total}"
        holder.tvDate.text  = s.dateTime
    }

    override fun getItemCount() = sessions.size
}