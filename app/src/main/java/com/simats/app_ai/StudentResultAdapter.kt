package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

data class StudentResult(
    val name: String,
    val rollNo: String,
    val score: String,
    val status: String,
    val initials: String,
    val grade: String = "F",
    val percentage: String = "0%"
)

class StudentResultAdapter(
    private var studentList: List<StudentResult>,
    private val onDeleteClick: (StudentResult) -> Unit
) : RecyclerView.Adapter<StudentResultAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.student_name)
        val rollNo: TextView = view.findViewById(R.id.student_roll)
        val score: TextView = view.findViewById(R.id.student_score)
        val statusBadge: TextView = view.findViewById(R.id.student_status_badge)
        val grade: TextView = view.findViewById(R.id.student_grade)
        val percentage: TextView = view.findViewById(R.id.student_percentage)
        val avatarCard: androidx.cardview.widget.CardView = view.findViewById(R.id.avatar_card)
        val avatarIcon: ImageView = view.findViewById(R.id.student_avatar_icon)
        val moreOptions: ImageView = view.findViewById(R.id.btn_more)
    }

    fun updateList(newList: List<StudentResult>) {
        studentList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = studentList[position]
        holder.name.text = student.name
        holder.rollNo.text = student.rollNo
        holder.score.text = student.score
        holder.grade.text = student.grade
        holder.percentage.text = student.percentage
        
        holder.moreOptions.visibility = View.VISIBLE
        holder.moreOptions.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.menu.add("Delete")
            popup.setOnMenuItemClickListener { item ->
                if (item.title == "Delete") {
                    onDeleteClick(student)
                    true
                } else false
            }
            popup.show()
        }

        if (student.status == "Failed") {
            holder.statusBadge.text = "FAIL"
            holder.statusBadge.setBackgroundResource(R.drawable.status_failed_outline_bg)
            val redColor = ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_light)
            holder.statusBadge.setTextColor(redColor)
            holder.statusBadge.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_close, 0, 0, 0)
            holder.statusBadge.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(redColor)
            holder.grade.setTextColor(redColor)
            holder.avatarCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_light).withAlpha(30))
            holder.avatarIcon.setColorFilter(redColor)
        } else {
            holder.statusBadge.text = "PASS"
            holder.statusBadge.setBackgroundResource(R.drawable.status_published_bg)
            val greenColor = ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_dark)
            holder.statusBadge.setTextColor(greenColor)
            holder.statusBadge.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check_mark, 0, 0, 0)
            holder.statusBadge.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(greenColor)
            holder.grade.setTextColor(greenColor)
            holder.avatarCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_light).withAlpha(30))
            holder.avatarIcon.setColorFilter(greenColor)
        }
    }

    private fun Int.withAlpha(alpha: Int): Int {
        return (this and 0x00FFFFFF) or (alpha shl 24)
    }

    override fun getItemCount() = studentList.size
}
