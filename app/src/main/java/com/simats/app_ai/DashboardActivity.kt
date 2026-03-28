package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.models.StudentMyResultsResponse
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var resultsContainer: LinearLayout
    private lateinit var upcomingContainer: LinearLayout
    private lateinit var tvAvgScore: TextView
    private lateinit var tvExamsTaken: TextView
    private lateinit var tvExamsPending: TextView
    private lateinit var tvRankStat: TextView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    
    private lateinit var nameTextView: TextView
    private lateinit var rollNumberTextView: TextView
    private lateinit var cgpaTextView: TextView
    private lateinit var semesterTextView: TextView
    private lateinit var rankTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mydashboard)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        resultsContainer = findViewById(R.id.results_container)
        upcomingContainer = findViewById(R.id.upcoming_container)
        tvAvgScore = findViewById(R.id.tv_avg_score)
        tvExamsTaken = findViewById(R.id.tv_exams_taken)
        tvExamsPending = findViewById(R.id.tv_exams_pending)
        tvRankStat = findViewById(R.id.tv_rank_stat)
        swipeRefreshLayout = findViewById(R.id.swipe_refresh)

        nameTextView = findViewById(R.id.tv_dashboard_name)
        rollNumberTextView = findViewById(R.id.tv_dashboard_roll_number)
        cgpaTextView = findViewById(R.id.tv_dashboard_cgpa)
        semesterTextView = findViewById(R.id.tv_dashboard_semester)
        rankTextView = findViewById(R.id.tv_dashboard_rank)
        
        UserRepository.currentUser?.let { user ->
            nameTextView.text = user.name
            rollNumberTextView.text = "Roll No: ${user.rollNumber ?: ""}"
        }

        swipeRefreshLayout.setOnRefreshListener {
            refreshData()
        }

        findViewById<FrameLayout>(R.id.profile_button_container).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.exams_card).setOnClickListener {
            val intent = Intent(this, MyExamsActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.results_card).setOnClickListener {
            val intent = Intent(this, CompletedExamsActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.analytics_card).setOnClickListener {
            val intent = Intent(this, PerformanceAnalyticsActivity::class.java)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.view_all_exams).setOnClickListener {
            val intent = Intent(this, MyExamsActivity::class.java)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.view_all_results).setOnClickListener {
            val intent = Intent(this, CompletedExamsActivity::class.java)
            startActivity(intent)
        }
        
        refreshData()
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    private fun refreshData() {
        swipeRefreshLayout.isRefreshing = true
        fetchAndLoadProfile()
        fetchMyResults()
        fetchUpcomingExams()
    }

    private fun fetchAndLoadProfile() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getProfile(token)
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    
                    rollNumberTextView.text = "Roll No: ${profile.rollNumber ?: ""}"
                    cgpaTextView.text = profile.cgpa?.toString() ?: "0.0"
                    semesterTextView.text = profile.semester ?: "-"
                    rankTextView.text = profile.studentRank?.toString() ?: "-"
                    
                    tvAvgScore.text = profile.cgpa?.toString() ?: "0.0"
                    tvExamsTaken.text = profile.examsCompleted.toString()
                    tvExamsPending.text = profile.examsPending.toString()
                    tvRankStat.text = profile.studentRank?.toString() ?: "-"

                    UserRepository.currentUser?.let {
                        it.rollNumber = profile.rollNumber ?: ""
                    }
                }
            } catch (e: Exception) {
                // Silent fail
            } finally {
                // Check if all finished to stop swipe refresh
                checkRefreshFinished()
            }
        }
    }

    private fun fetchMyResults() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val resultsResponse = RetrofitClient.apiService.getStudentMyResults(token)
                val examsResponse = RetrofitClient.apiService.getStudentExams(token)
                
                val completedList = mutableListOf<StudentMyResultsResponse>()
                
                if (resultsResponse.isSuccessful && resultsResponse.body() != null) {
                    val body = resultsResponse.body()!! // It's a List now
                    val allExamsFromApi = examsResponse.body()?.allExams ?: emptyList()
                    
                    body.forEach { res ->
                        // Match with exam to get total marks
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
                displayResults(completedList)
            } catch (e: Exception) {
                // Silent fail
            } finally {
                checkRefreshFinished()
            }
        }
    }

    private fun fetchUpcomingExams() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentExams(token)
                if (response.isSuccessful && response.body() != null) {
                    val exams = response.body()!!.allExams
                    val upcoming = exams.filter { 
                        val status = it.status?.lowercase()?.trim() ?: ""
                        status != "completed" && status != "evaluated" && status != "finished"
                    }
                    displayUpcoming(upcoming.take(3))
                }
            } catch (e: Exception) {
                // Silent fail
            } finally {
                checkRefreshFinished()
            }
        }
    }

    private fun checkRefreshFinished() {
        // Simple way to stop refresh after some delay or by counting. 
        // Here we just stop it since these are concurrent.
        swipeRefreshLayout.isRefreshing = false
    }

    private fun displayResults(results: List<StudentMyResultsResponse>) {
        resultsContainer.removeAllViews()
        if (results.isEmpty()) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_empty_state, resultsContainer, false)
            itemView.findViewById<TextView>(R.id.tv_empty_message).text = "No recent results."
            resultsContainer.addView(itemView)
            return
        }

        for (result in results.take(3)) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_recent_exam, resultsContainer, false)
            itemView.findViewById<TextView>(R.id.tv_exam_name).text = result.examName
            
            val tvDate = itemView.findViewById<TextView>(R.id.tv_exam_date)
            tvDate.text = result.createdAt?.split("T")?.get(0) ?: "Recent"
            
            val tvPercent = itemView.findViewById<TextView>(R.id.tv_score_percent)
            val progressBar = itemView.findViewById<ProgressBar>(R.id.pb_score)
            
            val percentage = result.percent
            if (percentage != null && percentage >= 0) {
                tvPercent.text = "${percentage.toInt()}%"
                progressBar.progress = percentage.toInt()
            } else {
                tvPercent.text = "View"
                progressBar.progress = 0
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
            resultsContainer.addView(itemView)
        }
    }

    private fun displayUpcoming(exams: List<ExamModel>) {
        upcomingContainer.removeAllViews()
        if (exams.isEmpty()) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_empty_state, upcomingContainer, false)
            itemView.findViewById<TextView>(R.id.tv_empty_message).text = "No upcoming exams."
            upcomingContainer.addView(itemView)
            return
        }

        for (exam in exams) {
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_exam_upcoming, upcomingContainer, false)
            itemView.findViewById<TextView>(R.id.tv_exam_name).text = exam.examName
            itemView.findViewById<TextView>(R.id.tv_course_code).text = exam.subjectCode ?: exam.courseCode ?: "General"
            
            val tvDate = itemView.findViewById<TextView>(R.id.tv_exam_date)
            tvDate.text = exam.createdAt?.split("T")?.get(0) ?: "Upcoming"

            val tvStatus = itemView.findViewById<TextView>(R.id.tv_status)
            tvStatus.text = exam.status ?: "Scheduled"
            
            itemView.setOnClickListener {
                val intent = Intent(this, MyExamsActivity::class.java)
                startActivity(intent)
            }
            upcomingContainer.addView(itemView)
        }
    }
}
