package com.simats.app_ai

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.simats.app_ai.models.CreateExamRequest
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class EditExamActivity : AppCompatActivity() {
    private var examId: Int = -1
    
    private lateinit var etExamName: EditText
    private lateinit var etSubjectCode: EditText
    private lateinit var etTotalMarks: EditText
    private lateinit var etType: EditText
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_exam)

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

        findViewById<MaterialButton>(R.id.save_changes_button).setOnClickListener {
            saveChanges()
        }
    }

    private fun initViews() {
        etExamName = findViewById(R.id.edit_exam_name)
        etSubjectCode = findViewById(R.id.edit_course_code)
        etTotalMarks = findViewById(R.id.edit_num_students) // Reusing this field for Marks if layout is limited, or check IDs
        // Actually activity_edit_exam.xml had: edit_exam_name, edit_course_code, edit_exam_date, edit_duration, edit_num_students, edit_status
        // I will map them as best as I can to ExamModel
        
        progressBar = ProgressBar(this) // Should ideally be in XML
    }

    private fun fetchExamDetails() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getExamDetails(token, examId)
                if (response.isSuccessful && response.body() != null) {
                    populateFields(response.body()!!)
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditExamActivity, "Error loading exam", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun populateFields(exam: ExamModel) {
        etExamName.setText(exam.examName)
        etSubjectCode.setText(exam.courseCode ?: exam.subjectCode ?: "")
        findViewById<EditText>(R.id.edit_num_students).setText((exam.totalMarks ?: 0).toString())
        findViewById<EditText>(R.id.edit_status).setText(exam.status ?: "")
        findViewById<EditText>(R.id.edit_exam_date).setText(exam.createdAt?.split("T")?.get(0) ?: "")
    }

    private fun saveChanges() {
        val name = etExamName.text.toString().trim()
        val subjectCode = etSubjectCode.text.toString().trim()
        val marksStr = findViewById<EditText>(R.id.edit_num_students).text.toString().trim()
        val marks = marksStr.toIntOrNull() ?: 0
        
        if (name.isEmpty()) {
            Toast.makeText(this, "Exam name is required", Toast.LENGTH_SHORT).show()
            return
        }

        val request = CreateExamRequest(
            exam_name = name,
            subject_code = subjectCode,
            total_marks = marks,
            exam_type = "THEORY" // Defaulting or fetching from UI if added
        )

        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.updateExam(token, examId, request)
                if (response.isSuccessful) {
                    Toast.makeText(this@EditExamActivity, "Exam updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditExamActivity, "Update failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditExamActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
