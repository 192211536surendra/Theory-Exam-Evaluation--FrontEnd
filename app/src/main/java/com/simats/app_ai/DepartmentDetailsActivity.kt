package com.simats.app_ai

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class DepartmentDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_department_details)

        val department = intent.getSerializableExtra("department") as? Department

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        department?.let {
            findViewById<TextView>(R.id.tv_dept_name).text = it.name
            findViewById<TextView>(R.id.tv_dept_code).text = it.code
            findViewById<TextView>(R.id.tv_dept_head).text = it.head
            findViewById<TextView>(R.id.tv_faculty_count).text = it.facultyCount.toString()
            findViewById<TextView>(R.id.tv_students_count).text = it.studentCount.toString()
            findViewById<TextView>(R.id.tv_courses_count).text = it.courseCount.toString()
        }
    }
}