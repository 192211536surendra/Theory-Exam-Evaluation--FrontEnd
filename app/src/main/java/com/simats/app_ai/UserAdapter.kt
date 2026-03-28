package com.simats.app_ai

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(
    private var users: List<User>,
    private val onStatusChanged: () -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_user_name)
        val email: TextView = view.findViewById(R.id.tv_user_email)
        val details: TextView = view.findViewById(R.id.tv_user_details)
        val status: TextView = view.findViewById(R.id.tv_user_status)
        val ivMore: ImageView = view.findViewById(R.id.iv_more)
        val examsCompleted: TextView = view.findViewById(R.id.tv_exams_completed)
        val examsPending: TextView = view.findViewById(R.id.tv_exams_pending)
        val tvCourseCount: TextView = view.findViewById(R.id.tv_course_count)
        val llExamStats: LinearLayout = view.findViewById(R.id.ll_exam_stats)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.name.text = user.name
        holder.email.text = user.email
        holder.details.text = user.details

        if (user.type == UserType.STUDENT) {
            holder.llExamStats.visibility = View.VISIBLE
            holder.examsCompleted.text = "Done: ${user.examsCompleted}"
            holder.examsPending.text = "Pending: ${user.examsPending}"
            holder.tvCourseCount.text = "Courses: ${user.courseCount}"
        } else {
            // For faculty, we can also show course count if available
            holder.llExamStats.visibility = View.VISIBLE
            holder.examsCompleted.visibility = View.GONE
            holder.examsPending.visibility = View.GONE
            holder.tvCourseCount.text = "Courses: ${user.courseCount}"
        }
        
        updateStatusUI(holder.status, user.isActive)

        holder.ivMore.setOnClickListener { v ->
            showPopupMenu(v, user, position)
        }
    }

    private fun updateStatusUI(statusTv: TextView, isActive: Boolean) {
        if (isActive) {
            statusTv.text = "Active"
            statusTv.setTextColor(Color.parseColor("#4CAF50"))
            statusTv.setBackgroundResource(R.drawable.status_bg_green)
        } else {
            statusTv.text = "Inactive"
            statusTv.setTextColor(Color.parseColor("#F44336"))
            statusTv.setBackgroundResource(R.drawable.status_bg_red)
        }
    }

    private fun showPopupMenu(view: View, user: User, position: Int) {
        val popup = PopupMenu(view.context, view)
        popup.menu.add(if (user.isActive) "Set Inactive" else "Set Active")
        popup.menu.add("Change Password")
        
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Set Active", "Set Inactive" -> {
                    user.isActive = !user.isActive
                    notifyItemChanged(position)
                    onStatusChanged()
                    true
                }
                "Change Password" -> {
                    showChangePasswordDialog(view.context, user)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showChangePasswordDialog(context: android.content.Context, user: User) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_change_password, null)
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val etNewPassword = dialogView.findViewById<EditText>(R.id.new_password)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.confirm_password)
        val btnChange = dialogView.findViewById<Button>(R.id.change_password_button)
        val ivClose = dialogView.findViewById<ImageView>(R.id.close_dialog)
        
        // Hide current password for admin override
        dialogView.findViewById<View>(R.id.current_password)?.parent?.let { 
            (it as View).visibility = View.GONE 
        }
        dialogView.findViewById<TextView>(R.id.current_password)?.let { it.visibility = View.GONE }

        ivClose.setOnClickListener { dialog.dismiss() }

        btnChange.setOnClickListener {
            val pass = etNewPassword.text.toString()
            val confirm = etConfirmPassword.text.toString()
            
            if (pass.isNotEmpty() && pass == confirm) {
                user.password = pass
                Toast.makeText(context, "Password updated for ${user.name}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    override fun getItemCount() = users.size

    fun updateUsers(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
