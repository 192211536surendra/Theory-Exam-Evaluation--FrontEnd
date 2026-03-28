package com.simats.app_ai

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.CreateExamRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class CreateExamActivity : AppCompatActivity() {

    private lateinit var etExamTitle: EditText
    private lateinit var spinnerCategory: Spinner
    
    private lateinit var theorySection: LinearLayout
    private lateinit var etSubjectCode: EditText
    private lateinit var etTotalMarks: EditText
    
    private lateinit var omrSection: LinearLayout
    private lateinit var etTotalQuestions: EditText
    private lateinit var etOptionsPerQuestion: EditText
    private lateinit var etMarksPerQuestion: EditText
    
    private lateinit var createButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_exam)

        setupViews()
        setupCategorySpinner()
        
        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        createButton.setOnClickListener {
            validateAndCreateExam()
        }
    }

    private fun setupViews() {
        etExamTitle = findViewById(R.id.et_exam_title)
        spinnerCategory = findViewById(R.id.spinner_exam_category)
        
        theorySection = findViewById(R.id.theory_section)
        etSubjectCode = findViewById(R.id.et_subject_code)
        etTotalMarks = findViewById(R.id.et_total_marks)
        
        omrSection = findViewById(R.id.omr_section)
        etTotalQuestions = findViewById(R.id.et_total_questions)
        etOptionsPerQuestion = findViewById(R.id.et_options_per_question)
        etMarksPerQuestion = findViewById(R.id.et_marks_per_question)
        
        createButton = findViewById(R.id.create_button)
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("THEORY", "OMR")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position == 0) { // THEORY
                    theorySection.visibility = View.VISIBLE
                    omrSection.visibility = View.GONE
                } else { // OMR
                    theorySection.visibility = View.GONE
                    omrSection.visibility = View.VISIBLE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun validateAndCreateExam() {
        val title = etExamTitle.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        if (title.isEmpty()) {
            etExamTitle.error = "Title required"
            return
        }

        val request: CreateExamRequest = if (category == "THEORY") {
            val subjectCode = etSubjectCode.text.toString().trim()
            val totalMarks = etTotalMarks.text.toString().toIntOrNull()
            
            if (subjectCode.isEmpty() || totalMarks == null) {
                Toast.makeText(this, "Fill theory details", Toast.LENGTH_SHORT).show()
                return
            }
            
            CreateExamRequest(
                exam_name = title,
                exam_type = "THEORY",
                subject_code = subjectCode,
                total_marks = totalMarks
            )
        } else {
            val totalQuestions = etTotalQuestions.text.toString().toIntOrNull()
            val options = etOptionsPerQuestion.text.toString().toIntOrNull() ?: 4
            val marksPerQ = etMarksPerQuestion.text.toString().toIntOrNull()
            
            if (totalQuestions == null || marksPerQ == null) {
                Toast.makeText(this, "Fill OMR details", Toast.LENGTH_SHORT).show()
                return
            }
            
            CreateExamRequest(
                exam_name = title,
                exam_type = "OMR",
                total_questions = totalQuestions,
                options_per_question = options,
                marksPerQuestion = marksPerQ
            )
        }

        sendCreateRequest(request)
    }

    private fun sendCreateRequest(request: CreateExamRequest) {
        val token = UserRepository.authToken
        if (token == null) {
            Toast.makeText(this, "Authentication error. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }
        
        createButton.isEnabled = false
        createButton.text = "Creating..."
        
        lifecycleScope.launch {
            try {
                Log.d("CreateExam", "Sending request: $request")
                val response = RetrofitClient.apiService.createExam(token, request)
                if (response.isSuccessful) {
                    Toast.makeText(this@CreateExamActivity, "Exam created successfully", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("CreateExam", "Failed. Code: ${response.code()}, Error: $errorBody")
                    Toast.makeText(this@CreateExamActivity, "Error ${response.code()}: $errorBody", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("CreateExam", "Exception: ${e.message}", e)
                Toast.makeText(this@CreateExamActivity, "Connection Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                createButton.isEnabled = true
                createButton.text = "Create Exam"
            }
        }
    }
}
