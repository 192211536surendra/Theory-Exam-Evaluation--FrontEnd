package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.UploadAnswerKeyRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class OMRAnswerKeyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_omr_answer_key)

        val examId = intent.getIntExtra("EXAM_ID", -1)
        val examName = intent.getStringExtra("EXAM_NAME") ?: "Exam"
        val numQuestions = intent.getIntExtra("NUM_QUESTIONS", 10)
        val numOptions = intent.getIntExtra("NUM_OPTIONS", 4)

        findViewById<TextView>(R.id.exam_name_display).text = examName
        findViewById<TextView>(R.id.num_questions_display).text = getString(R.string.num_questions_format, numQuestions)

        val backButton = findViewById<ImageView>(R.id.back_button)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val recyclerView = findViewById<RecyclerView>(R.id.answer_key_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        val questions = List(numQuestions) { i -> 
            QuestionAnswer(i + 1, numOptions)
        }
        val adapter = AnswerKeyAdapter(questions)
        recyclerView.adapter = adapter

        val saveButton = findViewById<AppCompatButton>(R.id.save_answer_key_button)
        saveButton.setOnClickListener {
            val allSelected = questions.all { it.selectedOption != -1 }
            if (allSelected) {
                uploadAnswerKey(examId, questions, examName)
            } else {
                Toast.makeText(this, "Please select answers for all questions", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadAnswerKey(examId: Int, questions: List<QuestionAnswer>, examName: String) {
        val token = UserRepository.authToken ?: return
        val answersMap = questions.associate { it.questionNumber.toString() to it.selectedOption.toString() }
        val request = UploadAnswerKeyRequest(examId, answersMap)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.uploadAnswerKey(token, request)
                if (response.isSuccessful) {
                    Toast.makeText(this@OMRAnswerKeyActivity, "Answer Key Saved Successfully", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@OMRAnswerKeyActivity, OMRStudentUploadActivity::class.java)
                    intent.putExtra("EXAM_ID", examId)
                    intent.putExtra("EXAM_NAME", examName)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@OMRAnswerKeyActivity, "Failed to save answer key", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(this@OMRAnswerKeyActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
