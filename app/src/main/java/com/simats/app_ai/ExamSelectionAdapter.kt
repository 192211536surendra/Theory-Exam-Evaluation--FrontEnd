package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.ExamModel

class ExamSelectionAdapter(
    private var exams: List<ExamModel>,
    private val onExamSelected: (ExamModel) -> Unit
) : RecyclerView.Adapter<ExamSelectionAdapter.ExamViewHolder>() {

    class ExamViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.exam_title)
        val code: TextView = view.findViewById(R.id.course_code)
        val date: TextView = view.findViewById(R.id.exam_date)
        val duration: TextView = view.findViewById(R.id.exam_duration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExamViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exam_selection, parent, false)
        return ExamViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExamViewHolder, position: Int) {
        val exam = exams[position]
        holder.title.text = exam.examName
        holder.code.text = exam.courseCode ?: ""
        holder.date.text = exam.createdAt ?: ""
        holder.duration.text = "Type: ${exam.type}"

        holder.itemView.setOnClickListener {
            onExamSelected(exam)
        }
    }

    override fun getItemCount() = exams.size

    fun updateExams(newExams: List<ExamModel>) {
        exams = newExams
        notifyDataSetChanged()
    }
}
