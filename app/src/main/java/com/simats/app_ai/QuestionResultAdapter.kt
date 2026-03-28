package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.TheoryAnswerDetail

class QuestionResultAdapter(private val answers: List<TheoryAnswerDetail>) :
    RecyclerView.Adapter<QuestionResultAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val questionText: TextView = view.findViewById(R.id.tv_question_text)
        val questionScore: TextView = view.findViewById(R.id.tv_question_score)
        val progress: ProgressBar = view.findViewById(R.id.progress_question)
        val feedback: TextView = view.findViewById(R.id.tv_question_feedback)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_question_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ans = answers[position]
        
        holder.questionText.text = "Q${ans.questionNumber ?: (position + 1)}. ${ans.questionText ?: ""}"
        
        val marks = ans.marks?.toInt() ?: 0
        val maxMarks = ans.maxScore?.toInt() ?: 5 // Default to 5 if not provided
        holder.questionScore.text = "$marks / $maxMarks"
        
        val percent = if (maxMarks > 0) (marks * 100) / maxMarks else 0
        holder.progress.progress = percent
        
        holder.feedback.text = ans.feedback ?: "No feedback provided."
    }

    override fun getItemCount(): Int = answers.size
}
