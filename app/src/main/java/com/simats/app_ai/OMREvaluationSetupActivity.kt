package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.CreateOMRExamRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class OMREvaluationSetupActivity : AppCompatActivity() {

    private var examId: Int = -1
    private var examName: String? = null
    private var courseCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_omr_evaluation_setup)

        examId = intent.getIntExtra("EXAM_ID", -1)
        examName = intent.getStringExtra("EXAM_NAME")
        courseCode = intent.getStringExtra("COURSE_CODE")

        val backButton = findViewById<ImageView>(R.id.back_button)
        backButton.setOnClickListener {
            finish()
        }

        val examNameEdit = findViewById<EditText>(R.id.exam_name_edit)
        val numQuestionsEdit = findViewById<EditText>(R.id.num_questions_edit)
        val optionsPerQuestionEdit = findViewById<EditText>(R.id.options_per_question_edit)
        val marksPerQuestionEdit = findViewById<EditText>(R.id.marks_per_question_edit)
        
        val totalQuestionsText = findViewById<TextView>(R.id.total_questions_text)
        val totalMarksText = findViewById<TextView>(R.id.total_marks_text)

        // Automatically fill exam name if passed from selection
        examName?.let {
            examNameEdit.setText(it)
            examNameEdit.isEnabled = false // Disable editing if it's a pre-selected exam
        }

        fun updateSummary() {
            val numQuestions = numQuestionsEdit.text.toString().toIntOrNull() ?: 0
            val marksPerQuestion = marksPerQuestionEdit.text.toString().toDoubleOrNull() ?: 0.0
            totalQuestionsText.text = numQuestions.toString()
            totalMarksText.text = (numQuestions * marksPerQuestion).toString()
        }

        numQuestionsEdit.doAfterTextChanged { updateSummary() }
        marksPerQuestionEdit.doAfterTextChanged { updateSummary() }

        val generateButton = findViewById<AppCompatButton>(R.id.generate_answer_key_button)
        generateButton.setOnClickListener {
            val name = examNameEdit.text.toString().trim()
            val numQuestions = numQuestionsEdit.text.toString().toIntOrNull() ?: 10
            val numOptions = optionsPerQuestionEdit.text.toString().toIntOrNull() ?: 4
            val marksPerQuestion = marksPerQuestionEdit.text.toString().toIntOrNull() ?: 1

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter exam name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // If we already have an examId, we might just want to update or proceed
            // But based on current flow, we create an OMR config for it
            createOMRExam(name, numQuestions, numOptions, marksPerQuestion)
        }
    }

    private fun createOMRExam(name: String, questions: Int, options: Int, marks: Int) {
        val token = UserRepository.authToken ?: return
        val request = CreateOMRExamRequest(name, questions, options, marks)

        lifecycleScope.launch {
            try {
                // We use the existing examId if available, or create a new one
                val response = RetrofitClient.apiService.createOMRExam(token, request)
                if (response.isSuccessful && response.body() != null) {
                    val newExamId = response.body()!!.examId
                    val intent = Intent(this@OMREvaluationSetupActivity, OMRAnswerKeyActivity::class.java).apply {
                        putExtra("EXAM_ID", newExamId)
                        putExtra("EXAM_NAME", name)
                        putExtra("NUM_QUESTIONS", questions)
                        putExtra("NUM_OPTIONS", options)
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(this@OMREvaluationSetupActivity, "Failed to create exam", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OMREvaluationSetupActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}