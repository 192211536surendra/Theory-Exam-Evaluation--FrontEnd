package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class MyExamsActivity : AppCompatActivity() {
    
    private lateinit var upcomingContainer: LinearLayout
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_exams)
        
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        upcomingContainer = findViewById(R.id.upcoming_exams_container)

        findViewById<TextView>(R.id.completed_tab).setOnClickListener {
            val intent = Intent(this, CompletedExamsActivity::class.java)
            startActivity(intent)
            finish()
            overridePendingTransition(0, 0)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        fetchUpcomingExams()
    }

    private fun fetchUpcomingExams() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentExams(token)
                if (response.isSuccessful && response.body() != null) {
                    val exams = response.body()!!.allExams
                    // Broad filter: Show EVERYTHING that isn't completed or evaluated
                    val upcoming = exams.filter { 
                        val s = it.status?.lowercase()?.trim() ?: ""
                        s != "completed" && s != "evaluated" && s != "finished"
                    }
                    displayExams(upcoming)
                }
            } catch (e: Exception) {
                Toast.makeText(this@MyExamsActivity, "Failed to load exams", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayExams(exams: List<ExamModel>) {
        upcomingContainer.removeAllViews()
        
        if (exams.isEmpty()) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_empty_state, upcomingContainer, false)
            itemView.findViewById<TextView>(R.id.tv_empty_message).text = "No upcoming exams scheduled."
            upcomingContainer.addView(itemView)
            return
        }

        for (exam in exams) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_exam_upcoming, upcomingContainer, false)
            
            val tvName = itemView.findViewById<TextView>(R.id.tv_exam_name)
            val tvCourse = itemView.findViewById<TextView>(R.id.tv_course_code)
            val tvDate = itemView.findViewById<TextView>(R.id.tv_exam_date)
            val tvStatus = itemView.findViewById<TextView>(R.id.tv_status)
            val tvMarks = itemView.findViewById<TextView>(R.id.tv_total_marks)
            
            tvName.text = exam.examName
            tvCourse.text = exam.courseCode ?: exam.subjectCode ?: "General"
            
            // Format date if possible
            val rawDate = exam.createdAt
            tvDate.text = rawDate?.split("T")?.get(0) ?: "Scheduled"
            
            tvStatus.text = exam.status ?: "Pending"
            tvMarks.text = "Total Marks: ${exam.totalMarks ?: 0.0}"
            
            upcomingContainer.addView(itemView)
        }
    }
}
