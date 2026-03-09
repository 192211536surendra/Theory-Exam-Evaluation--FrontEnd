package com.simats.app_ai

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.StudentTheoryResultDetail
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class ExamResultsActivity : AppCompatActivity() {

    private var examId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exam_results)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        examId = intent.getIntExtra("EXAM_ID", -1)
        val examType = intent.getStringExtra("EXAM_TYPE") ?: "THEORY"
        val examName = intent.getStringExtra("EXAM_NAME")

        if (examId != -1) {
            fetchTheoryResult(examId)
        } else {
            setupUI(examType)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchTheoryResult(id: Int) {
        val token = UserRepository.authToken ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentTheoryResult(token, id)
                if (response.isSuccessful && response.body() != null) {
                    populateUI(response.body()!!)
                } else {
                    Toast.makeText(this@ExamResultsActivity, "Unable to fetch detailed results", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ExamResultsActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun populateUI(detail: StudentTheoryResultDetail) {
        findViewById<TextView>(R.id.toolbar_subtitle).text = detail.subject
        findViewById<TextView>(R.id.exam_title).text = detail.examName
        findViewById<TextView>(R.id.total_score).text = "${detail.obtainedMarks.toInt()} / ${detail.totalMarks}"
        
        val percent = if (detail.totalMarks > 0) (detail.obtainedMarks / detail.totalMarks * 100).toInt() else 0
        findViewById<TextView>(R.id.total_percentage).text = "$percent%"
        
        findViewById<TextView>(R.id.grade_text).text = detail.grade
        val gradeColor = when(detail.grade) {
            "A+", "A" -> "#4CAF50"
            "B" -> "#2196F3"
            "C" -> "#FF9800"
            else -> "#F44336"
        }
        findViewById<FrameLayout>(R.id.grade_background).backgroundTintList = ColorStateList.valueOf(Color.parseColor(gradeColor))

        // Populate Overall Feedback
        if (!detail.feedback.isNullOrEmpty()) {
            findViewById<CardView>(R.id.overall_feedback_card).visibility = View.VISIBLE
            findViewById<TextView>(R.id.tv_overall_feedback).text = detail.feedback
        }

        // Populating answers
        val answers = detail.answers
        if (answers != null && answers.isNotEmpty()) {
            for (i in 1..5) {
                val qIndex = i - 1
                if (qIndex < answers.size) {
                    val ans = answers[qIndex]
                    val qId = resources.getIdentifier("q${i}_text", "id", packageName)
                    val sId = resources.getIdentifier("score${i}", "id", packageName)
                    val pId = resources.getIdentifier("progress${i}", "id", packageName)
                    val fId = resources.getIdentifier("feedback${i}", "id", packageName)
                    
                    if (qId != 0) findViewById<TextView>(qId).text = "Question $i"
                    if (sId != 0) findViewById<TextView>(sId).text = "${ans.marks.toInt()} Marks"
                    if (pId != 0) findViewById<ProgressBar>(pId).progress = (ans.marks * 10).toInt() // Assuming 10 is max per q
                    if (fId != 0) findViewById<TextView>(fId).text = ans.feedback
                }
            }
        }
        
        // Performance Analysis
        findViewById<TextView>(R.id.accuracy_val).text = "$percent%"
        findViewById<ProgressBar>(R.id.accuracy_progress).progress = percent
    }

    private fun setupUI(examType: String) {
        if (examType == "MIDTERM") {
            findViewById<TextView>(R.id.toolbar_subtitle).text = "CS301 • Object Oriented Programming"
            findViewById<TextView>(R.id.exam_title).text = "Midterm Exam - CS301"
            findViewById<TextView>(R.id.total_score).text = "52 / 60"
            findViewById<TextView>(R.id.total_percentage).text = "87%"
            findViewById<TextView>(R.id.grade_text).text = "A"
        }
    }
}
