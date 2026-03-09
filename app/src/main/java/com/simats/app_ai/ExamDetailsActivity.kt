package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class ExamDetailsActivity : AppCompatActivity() {
    private var examId: Int = -1
    
    private lateinit var tvTitle: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvCourseCode: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvType: TextView
    private lateinit var tvMarks: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exam_details)

        examId = intent.getIntExtra("EXAM_ID", -1)
        if (examId == -1) {
            Toast.makeText(this, "Invalid Exam ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        fetchExamDetails()

        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<CardView>(R.id.edit_exam_action).setOnClickListener {
            val intent = Intent(this, EditExamActivity::class.java)
            intent.putExtra("EXAM_ID", examId)
            startActivity(intent)
        }
    }

    private fun initViews() {
        tvTitle = findViewById(R.id.exam_title)
        tvStatus = findViewById(R.id.status_badge)
        tvCourseCode = findViewById(R.id.tv_course_code)
        tvDate = findViewById(R.id.tv_exam_date)
        tvType = findViewById(R.id.tv_exam_type)
        tvMarks = findViewById(R.id.tv_total_marks)
    }

    override fun onResume() {
        super.onResume()
        fetchExamDetails()
    }

    private fun fetchExamDetails() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getExamDetails(token, examId)
                if (response.isSuccessful && response.body() != null) {
                    displayDetails(response.body()!!)
                } else {
                    Toast.makeText(this@ExamDetailsActivity, "Failed to load details", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ExamDetailsActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayDetails(exam: ExamModel) {
        tvTitle.text = exam.examName
        tvStatus.text = exam.status ?: "Upcoming"
        tvCourseCode.text = exam.courseCode ?: exam.subjectCode ?: "N/A"
        tvDate.text = exam.createdAt?.split("T")?.get(0) ?: "N/A"
        tvType.text = exam.type ?: "THEORY"
        tvMarks.text = (exam.totalMarks ?: 0).toString()
    }
}
