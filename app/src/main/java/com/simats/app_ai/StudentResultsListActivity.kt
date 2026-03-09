package com.simats.app_ai

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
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
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_results_list)

        examType = intent.getStringExtra("EXAM_TYPE") ?: ""
        examId = intent.getIntExtra("EXAM_ID", -1)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        progressBar = findViewById(R.id.progress_bar)
        
        val recyclerView = findViewById<RecyclerView>(R.id.student_results_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = StudentResultAdapter(allStudents)
        recyclerView.adapter = adapter

        setupFilters()
        
        if (examId != -1) {
            fetchResults()
        } else {
            Toast.makeText(this, "No Exam ID provided", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchResults() {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                // Determine which API to call based on type or just try OMR first as requested
                // Based on user request "re-integrate with studentresultlist", I'll check OMR and Theory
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
        val subtitleTv = findViewById<TextView>(R.id.subtitle_tv)
        val totalStudentsTv = findViewById<TextView>(R.id.total_students_tv)
        val passedStudentsTv = findViewById<TextView>(R.id.passed_students_tv)
        val failedStudentsTv = findViewById<TextView>(R.id.failed_students_tv)
        val avgScoreTv = findViewById<TextView>(R.id.avg_score_tv)
        
        titleTv.text = "OMR Exam Results"
        subtitleTv.text = intent.getStringExtra("EXAM_NAME") ?: "OMR Exam"
        
        totalStudentsTv.text = data.totalStudents.toString()
        passedStudentsTv.text = data.passCount.toString()
        failedStudentsTv.text = data.failCount.toString()
        avgScoreTv.text = String.format("%.1f%%", data.averageScore)

        allStudents.clear()
        data.results.forEach { res ->
            allStudents.add(StudentResult(
                name = "Roll: ${res.studentRoll}",
                rollNo = res.studentRoll,
                score = "${res.score.toInt()}",
                status = if (res.grade == "F") "Failed" else "Passed",
                initials = res.studentRoll.takeLast(2),
                grade = res.grade,
                percentage = "${res.percentage.toInt()}%"
            ))
        }
        
        findViewById<MaterialButton>(R.id.btn_filter_passed).text = "Passed (${data.passCount})"
        findViewById<MaterialButton>(R.id.btn_filter_failed).text = "Failed (${data.failCount})"
        
        adapter.updateList(allStudents)
    }

    private fun updateUIWithTheoryData(data: com.simats.app_ai.models.TheoryResultsResponse) {
        val titleTv = findViewById<TextView>(R.id.title_tv)
        val totalStudentsTv = findViewById<TextView>(R.id.total_students_tv)
        val passedStudentsTv = findViewById<TextView>(R.id.passed_students_tv)
        val failedStudentsTv = findViewById<TextView>(R.id.failed_students_tv)
        val avgScoreTv = findViewById<TextView>(R.id.avg_score_tv)
        
        titleTv.text = "Theory Exam Results"
        
        val total = data.results.size
        val passed = data.results.count { it.grade != "F" }
        val failed = total - passed
        val avg = if (total > 0) data.results.map { it.marks }.average() else 0.0

        totalStudentsTv.text = total.toString()
        passedStudentsTv.text = passed.toString()
        failedStudentsTv.text = failed.toString()
        avgScoreTv.text = String.format("%.1f", avg)

        allStudents.clear()
        data.results.forEach { res ->
            allStudents.add(StudentResult(
                name = res.studentName,
                rollNo = res.rollNumber,
                score = "${res.marks.toInt()}",
                status = if (res.grade == "F") "Failed" else "Passed",
                initials = res.studentName.take(1),
                grade = res.grade,
                percentage = "" // Percent not in theory item usually
            ))
        }
        
        findViewById<MaterialButton>(R.id.btn_filter_passed).text = "Passed ($passed)"
        findViewById<MaterialButton>(R.id.btn_filter_failed).text = "Failed ($failed)"
        
        adapter.updateList(allStudents)
    }

    private fun setupFilters() {
        val btnAll = findViewById<MaterialButton>(R.id.btn_filter_all)
        val btnPassed = findViewById<MaterialButton>(R.id.btn_filter_passed)
        val btnFailed = findViewById<MaterialButton>(R.id.btn_filter_failed)
        
        val cardPassed = findViewById<CardView>(R.id.card_passed)
        val cardFailed = findViewById<CardView>(R.id.card_failed)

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
        
        cardPassed.setOnClickListener {
            updateFilterButtons(btnPassed, btnAll, btnFailed)
            adapter.updateList(allStudents.filter { it.status == "Passed" })
        }
        
        cardFailed.setOnClickListener {
            updateFilterButtons(btnFailed, btnAll, btnPassed, true)
            adapter.updateList(allStudents.filter { it.status == "Failed" })
        }
    }

    private fun updateFilterButtons(selected: MaterialButton, other1: MaterialButton, other2: MaterialButton, isFailed: Boolean = false) {
        val color = if (isFailed) ContextCompat.getColor(this, android.R.color.holo_red_light) 
                    else ContextCompat.getColor(this, R.color.primary_blue)
        
        selected.backgroundTintList = ColorStateList.valueOf(color)
        selected.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        selected.strokeWidth = 0
        
        val greyColor = ContextCompat.getColor(this, R.color.text_grey)
        val transparent = ContextCompat.getColor(this, android.R.color.transparent)
        
        listOf(other1, other2).forEach { btn ->
            btn.backgroundTintList = ColorStateList.valueOf(transparent)
            btn.setTextColor(greyColor)
            btn.strokeColor = ColorStateList.valueOf(greyColor)
            btn.strokeWidth = 1
        }
    }
}
