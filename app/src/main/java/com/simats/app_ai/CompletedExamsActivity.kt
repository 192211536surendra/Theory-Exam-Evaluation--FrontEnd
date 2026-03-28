package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.StudentMyResultsResponse
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class CompletedExamsActivity : AppCompatActivity() {
    
    private lateinit var completedContainer: LinearLayout
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_completed_exams)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        completedContainer = findViewById(R.id.completed_exams_container)

        findViewById<TextView>(R.id.upcoming_tab).setOnClickListener {
            val intent = Intent(this, MyExamsActivity::class.java)
            startActivity(intent)
            finish()
            overridePendingTransition(0, 0)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        fetchCompletedExams()
    }

    private fun fetchCompletedExams() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val resultsResponse = RetrofitClient.apiService.getStudentMyResults(token)
                val examsResponse = RetrofitClient.apiService.getStudentExams(token)
                
                val completedList = mutableListOf<StudentMyResultsResponse>()
                
                if (resultsResponse.isSuccessful && resultsResponse.body() != null) {
                    val body = resultsResponse.body()!!
                    val allExamsFromApi = examsResponse.body()?.allExams ?: emptyList()
                    
                    body.forEach { res ->
                        // Attempt to find matching exam to get total marks
                        val matchedExam = allExamsFromApi.find { it.id == res.examId }
                        if (matchedExam != null) {
                            res.totalMarks = matchedExam.totalMarks
                            if (res.obtainedMarks == null || res.obtainedMarks == 0.0) {
                                if (res.percent != null && matchedExam.totalMarks != null && matchedExam.totalMarks!! > 0) {
                                    res.obtainedMarks = (res.percent!! * matchedExam.totalMarks!! / 100.0)
                                }
                            }
                        }
                    }
                    completedList.addAll(body)
                }
                
                if (examsResponse.isSuccessful && examsResponse.body() != null) {
                    val allExams = examsResponse.body()!!.allExams
                    val evaluated = allExams.filter {
                        val status = it.status?.lowercase()?.trim() ?: ""
                        status == "evaluated" || status == "completed" || status == "finished"
                    }
                    
                    for (exam in evaluated) {
                        if (completedList.none { it.examId == exam.id }) {
                            completedList.add(
                                StudentMyResultsResponse(
                                    examId = exam.id,
                                    examName = exam.examName,
                                    percent = null,
                                    totalMarks = exam.totalMarks,
                                    aiFeedback = null,
                                    performance = null,
                                    createdAt = exam.createdAt
                                )
                            )
                        }
                    }
                }
                
                completedList.sortByDescending { it.examId }
                displayExams(completedList)
            } catch (e: Exception) {
                Toast.makeText(this@CompletedExamsActivity, "Failed to load exams: ${e.message}", Toast.LENGTH_SHORT).show()
                displayExams(emptyList())
            }
        }
    }

    private fun displayExams(results: List<StudentMyResultsResponse>) {
        completedContainer.removeAllViews()
        
        if (results.isEmpty()) {
            val emptyView = LayoutInflater.from(this).inflate(R.layout.item_empty_state, completedContainer, false)
            val tvMsg = emptyView.findViewById<TextView>(R.id.tv_empty_message)
            tvMsg.text = "No completed exams found."
            completedContainer.addView(emptyView)
            return
        }

        for (result in results) {
            val itemView = LayoutInflater.from(this)
                .inflate(R.layout.item_recent_exam, completedContainer, false)
            
            val tvName = itemView.findViewById<TextView>(R.id.tv_exam_name)
            val tvDate = itemView.findViewById<TextView>(R.id.tv_exam_date)
            val tvPercent = itemView.findViewById<TextView>(R.id.tv_score_percent)
            val progressBar = itemView.findViewById<ProgressBar>(R.id.pb_score)
            val statusTag = itemView.findViewById<TextView>(R.id.tv_status_tag)
            
            tvName.text = result.examName
            tvDate.text = result.createdAt?.split("T")?.get(0) ?: "Completed"
            
            val percentage = result.percent
            if (percentage != null && percentage >= 0) {
                tvPercent.text = "${percentage.toInt()}%"
                progressBar.progress = percentage.toInt()
                statusTag.text = "Evaluated"
                statusTag.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E8F5E9"))
                statusTag.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            } else {
                tvPercent.text = "View"
                progressBar.progress = 0
                statusTag.text = "Results Pending"
                statusTag.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFF3E0"))
                statusTag.setTextColor(android.graphics.Color.parseColor("#EF6C00"))
            }
            
            itemView.setOnClickListener {
                val intent = Intent(this, ExamResultsActivity::class.java)
                intent.putExtra("EXAM_ID", result.examId)
                intent.putExtra("EXAM_NAME", result.examName)
                intent.putExtra("OBTAINED_MARKS", result.obtainedMarks ?: 0.0)
                intent.putExtra("TOTAL_MARKS", result.totalMarks ?: 0.0)
                intent.putExtra("PERCENTAGE", result.percent ?: 0.0)
                startActivity(intent)
            }
            
            completedContainer.addView(itemView)
        }
    }
}
