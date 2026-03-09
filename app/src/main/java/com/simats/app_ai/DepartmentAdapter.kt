package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DepartmentAdapter(
    private val departments: MutableList<Department>,
    private val onActionClick: (Department, String) -> Unit
) : RecyclerView.Adapter<DepartmentAdapter.DepartmentViewHolder>() {

    class DepartmentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDeptName: TextView = view.findViewById(R.id.tv_dept_name)
        val tvDeptCode: TextView = view.findViewById(R.id.tv_dept_code)
        val tvDeptHead: TextView = view.findViewById(R.id.tv_dept_head)
        val tvFacultyCount: TextView = view.findViewById(R.id.tv_faculty_count)
        val tvStudentsCount: TextView = view.findViewById(R.id.tv_students_count)
        val tvCoursesCount: TextView = view.findViewById(R.id.tv_courses_count)
        val btnMore: ImageView = view.findViewById(R.id.btn_more)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DepartmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_department_card, parent, false)
        return DepartmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: DepartmentViewHolder, position: Int) {
        val department = departments[position]
        holder.tvDeptName.text = department.name
        holder.tvDeptCode.text = department.code
        holder.tvDeptHead.text = "Head: ${department.head}"
        holder.tvFacultyCount.text = department.facultyCount.toString()
        holder.tvStudentsCount.text = department.studentCount.toString()
        holder.tvCoursesCount.text = department.courseCount.toString()

        holder.btnMore.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.menu.add("View Details")
            popup.menu.add("Edit")
            popup.menu.add("Delete")
            
            popup.setOnMenuItemClickListener { item ->
                onActionClick(department, item.title.toString())
                true
            }
            popup.show()
        }
    }

    override fun getItemCount() = departments.size
}