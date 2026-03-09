package com.simats.app_ai

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.ExamModel

class ManageExamsAdapter(
    private var exams: List<ExamModel>,
    private val onAction: (ExamModel, String) -> Unit
) : RecyclerView.Adapter<ManageExamsAdapter.ExamViewHolder>() {

    class ExamViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.exam_title)
        val code: TextView = view.findViewById(R.id.course_code)
        val date: TextView = view.findViewById(R.id.exam_date)
        val duration: TextView = view.findViewById(R.id.exam_duration)
        val options: ImageView = view.findViewById(R.id.options_button)
        val status: TextView = view.findViewById(R.id.tv_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExamViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manage_exam, parent, false)
        return ExamViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExamViewHolder, position: Int) {
        val exam = exams[position]
        holder.title.text = exam.examName
        holder.code.text = "Type: ${exam.type}"
        
        // Handle date formatting from backend strftime("%Y-%m-%d") or full timestamp
        val dateText = exam.createdAt?.split(" ")?.get(0) ?: exam.createdAt ?: "No date"
        holder.date.text = dateText
        
        holder.duration.text = "ID: ${exam.id}"

        updateStatusUI(holder.status, exam.status)

        holder.options.setOnClickListener { v ->
            val popup = PopupMenu(v.context, v)
            popup.menu.add("View Details")
            popup.menu.add("Edit")
            popup.menu.add("Delete")
            popup.setOnMenuItemClickListener { item ->
                onAction(exam, item.title.toString())
                true
            }
            popup.show()
        }
    }

    private fun updateStatusUI(statusTv: TextView, status: String?) {
        val displayStatus = status ?: "Upcoming"
        statusTv.text = displayStatus
        
        val normalizedStatus = status?.lowercase() ?: "upcoming"
        
        when (normalizedStatus) {
            "completed", "evaluated", "finished" -> {
                statusTv.setTextColor(Color.parseColor("#2E7D32"))
                statusTv.backgroundTintList = ContextCompat.getColorStateList(statusTv.context, android.R.color.holo_green_light)
            }
            "ongoing", "active" -> {
                statusTv.setTextColor(Color.parseColor("#E65100"))
                statusTv.backgroundTintList = ContextCompat.getColorStateList(statusTv.context, android.R.color.holo_orange_light)
            }
            else -> {
                statusTv.setTextColor(Color.parseColor("#1565C0"))
                statusTv.backgroundTintList = ContextCompat.getColorStateList(statusTv.context, R.color.light_blue)
            }
        }
    }

    override fun getItemCount() = exams.size

    fun updateExams(newExams: List<ExamModel>) {
        exams = newExams
        notifyDataSetChanged()
    }
}
