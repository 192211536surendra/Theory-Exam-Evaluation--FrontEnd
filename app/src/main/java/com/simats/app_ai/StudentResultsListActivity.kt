package com.simats.app_ai

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class StudentResultsListActivity : AppCompatActivity() {
    
    private lateinit var adapter: StudentResultAdapter
    private var allStudents = mutableListOf<StudentResult>()
    private var examType = ""
    private var examId = -1
    private var totalMarks = 100.0 // Changed to Double for accurate calculation
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_results_list)

        examType = intent.getStringExtra("EXAM_TYPE") ?: ""
        examId = intent.getIntExtra("EXAM_ID", -1)
        
        // Correctly retrieve Double extra to avoid defaulting to 100
        totalMarks = intent.getDoubleExtra("TOTAL_MARKS", 100.0)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        progressBar = findViewById(R.id.progress_bar)
        
        val recyclerView = findViewById<RecyclerView>(R.id.student_results_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = StudentResultAdapter(allStudents) { student ->
            showDeleteConfirmation(student)
        }
        recyclerView.adapter = adapter

        setupFilters()
        
        if (examId != -1) {
            fetchExamDetailsAndResults()
        } else {
            Toast.makeText(this, "No Exam ID provided", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchExamDetailsAndResults() {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                // 1. Fetch Exam Details to get accurate Total Marks from DB
                val examResponse = RetrofitClient.apiService.getExamDetails(token, examId)
                if (examResponse.isSuccessful && examResponse.body() != null) {
                    val exam = examResponse.body()!!
                    totalMarks = exam.totalMarks ?: totalMarks
                    Log.d("StudentResults", "Detected Total Marks: $totalMarks")
                    
                    findViewById<TextView>(R.id.subtitle_tv).text = "${exam.courseCode ?: ""} • ${exam.examName} (Max: ${totalMarks.toInt()})"
                }

                // 2. Fetch Results
                val response = if (examType == "OMR") {
                    RetrofitClient.apiService.getOMRResults(token, examId)
                } else {
                    RetrofitClient.apiService.getTheoryResults(token, examId)
                }
                
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    
                    if (body is com.simats.app_ai.models.OMRResultsResponse) {
                        updateUIWithOMRData(body)
                    } else if (body is com.simats.app_ai.models.TheoryResultsResponse) {
                        // Check if the results object itself has the total marks
                        val theoryTotalMarks = body.totalMarks ?: totalMarks
                        if (theoryTotalMarks > 0) {
                            totalMarks = theoryTotalMarks
                        }
                        updateUIWithTheoryData(body)
                    }
                } else {
                    Toast.makeText(this@StudentResultsListActivity, "Failed to load results", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@StudentResultsListActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUIWithOMRData(data: com.simats.app_ai.models.OMRResultsResponse) {
        val titleTv = findViewById<TextView>(R.id.title_tv)
        val totalStudentsTv = findViewById<TextView>(R.id.total_students_tv)
        val passedStudentsTv = findViewById<TextView>(R.id.passed_students_tv)
        val failedStudentsTv = findViewById<TextView>(R.id.failed_students_tv)
        val avgScoreTv = findViewById<TextView>(R.id.avg_score_tv)
        
        titleTv.text = "OMR Exam Results"
        totalStudentsTv.text = (data.totalStudents ?: 0).toString()
        
        allStudents.clear()
        data.results?.forEach { res ->
            val score = res.score ?: 0.0
            val percentageValue = res.percentage ?: 0.0
            val isPassed = percentageValue >= 50.0
            val roll = res.studentRoll ?: "N/A"
            val studentName = res.studentName ?: "Unknown"

            val displayName = if (studentName != "Unknown" && studentName.isNotBlank()) studentName else if (roll != "N/A" && roll.isNotBlank()) "Roll: $roll" else "Unknown Student"
            val displayInitials = if (displayName != "Unknown Student" && displayName.substringAfter("Roll: ").isNotBlank()) displayName.substringAfter("Roll: ").take(1).uppercase() else "S"

            allStudents.add(StudentResult(
                name = displayName,
                rollNo = roll,
                score = String.format("%.1f", score),
                status = if (isPassed) "Passed" else "Failed",
                initials = displayInitials,
                grade = res.grade ?: (if (isPassed) "C" else "F"),
                percentage = "${percentageValue.toInt()}%"
            ))
        }

        val passedCount = data.passCount ?: allStudents.count { it.status == "Passed" }
        val failedCount = data.failCount ?: allStudents.count { it.status == "Failed" }
        
        passedStudentsTv.text = passedCount.toString()
        failedStudentsTv.text = failedCount.toString()
        avgScoreTv.text = String.format("%.1f%%", data.averageScore ?: 0.0)
        
        findViewById<MaterialButton>(R.id.btn_filter_passed).text = "Passed ($passedCount)"
        findViewById<MaterialButton>(R.id.btn_filter_failed).text = "Failed ($failedCount)"
        
        adapter.updateList(allStudents)
    }

    private fun updateUIWithTheoryData(data: com.simats.app_ai.models.TheoryResultsResponse) {
        val totalStudentsTv = findViewById<TextView>(R.id.total_students_tv)
        val passedStudentsTv = findViewById<TextView>(R.id.passed_students_tv)
        val failedStudentsTv = findViewById<TextView>(R.id.failed_students_tv)
        val avgScoreTv = findViewById<TextView>(R.id.avg_score_tv)
        
        val results = data.results ?: emptyList()
        val total = data.totalStudents ?: results.size
        
        allStudents.clear()
        var totalMarksSum = 0.0
        
        results.forEach { res ->
            val marks = res.marks ?: 0.0
            val maxMarksValue = res.maxMarks ?: totalMarks
            totalMarksSum += marks
            
            val isPassed = res.status?.equals("Passed", ignoreCase = true) ?: (marks >= (maxMarksValue / 2.0))
            
            // Prefer API percentage if available, otherwise fallback to recalculation
            val percentageValue = res.percentage?.toInt() ?: if (maxMarksValue > 0) (marks / maxMarksValue * 100).toInt() else 0
            
            allStudents.add(StudentResult(
                name = res.studentName ?: "Unknown",
                rollNo = res.rollNumber ?: "N/A",
                score = String.format("%.1f", marks),
                status = if (isPassed) "Passed" else "Failed",
                initials = if (!res.studentName.isNullOrEmpty()) res.studentName.take(1).uppercase() else "S",
                grade = res.grade ?: (if (isPassed) "B" else "F"),
                percentage = "$percentageValue%"
            ))
        }

        val passed = data.passCount ?: allStudents.count { it.status == "Passed" }
        val failed = data.failCount ?: allStudents.count { it.status == "Failed" }
        val avg = data.averageScore ?: (if (total > 0) totalMarksSum / total else 0.0)

        totalStudentsTv.text = total.toString()
        passedStudentsTv.text = passed.toString()
        failedStudentsTv.text = failed.toString()
        avgScoreTv.text = String.format("%.1f", avg)
        
        findViewById<MaterialButton>(R.id.btn_filter_passed).text = "Passed ($passed)"
        findViewById<MaterialButton>(R.id.btn_filter_failed).text = "Failed ($failed)"
        
        adapter.updateList(allStudents)
    }

    private fun showDeleteConfirmation(student: StudentResult) {
        AlertDialog.Builder(this)
            .setTitle("Delete Result")
            .setMessage("Are you sure you want to delete the result for ${student.rollNo}?")
            .setPositiveButton("Delete") { _, _ -> deleteResult(student.rollNo) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteResult(roll: String) {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = if (examType == "OMR") {
                    RetrofitClient.apiService.deleteOmrResult(token, examId, roll)
                } else {
                    RetrofitClient.apiService.deleteTheoryResult(token, examId, roll)
                }
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    Toast.makeText(this@StudentResultsListActivity, "Result deleted", Toast.LENGTH_SHORT).show()
                    fetchExamDetailsAndResults()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@StudentResultsListActivity, "Delete failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFilters() {
        val btnAll = findViewById<MaterialButton>(R.id.btn_filter_all)
        val btnPassed = findViewById<MaterialButton>(R.id.btn_filter_passed)
        val btnFailed = findViewById<MaterialButton>(R.id.btn_filter_failed)
        
        btnAll.setOnClickListener {
            updateFilterButtons(btnAll, btnPassed, btnFailed)
            adapter.updateList(allStudents)
        }
        btnPassed.setOnClickListener {
            updateFilterButtons(btnPassed, btnAll, btnFailed)
            adapter.updateList(allStudents.filter { it.status == "Passed" })
        }
        btnFailed.setOnClickListener {
            updateFilterButtons(btnFailed, btnAll, btnPassed, true)
            adapter.updateList(allStudents.filter { it.status == "Failed" })
        }
    }

    private fun updateFilterButtons(selected: MaterialButton, o1: MaterialButton, o2: MaterialButton, isFailed: Boolean = false) {
        val color = if (isFailed) ContextCompat.getColor(this, android.R.color.holo_red_light) 
                    else ContextCompat.getColor(this, R.color.primary_blue)
        selected.backgroundTintList = ColorStateList.valueOf(color)
        selected.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        selected.strokeWidth = 0
        listOf(o1, o2).forEach { btn ->
            btn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.transparent))
            btn.setTextColor(ContextCompat.getColor(this, R.color.text_grey))
            btn.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_grey))
            btn.strokeWidth = 1
        }
    }
}
