package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class SelectExamActivity : AppCompatActivity() {

    private lateinit var examAdapter: ExamSelectionAdapter
    private val examList = mutableListOf<ExamModel>()
    private val fullFilteredList = mutableListOf<ExamModel>()
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText
    private lateinit var tvNoExams: TextView
    private lateinit var rvExams: RecyclerView
    private var selectionType: String = "THEORY"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_exam)

        selectionType = intent.getStringExtra("SELECTION_TYPE") ?: "THEORY"

        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val titleTv = findViewById<TextView>(R.id.toolbar_title)
        if (selectionType == "OMR") {
            titleTv?.text = "Select Exam for OMR"
        } else {
            titleTv?.text = "Select Exam for Theory"
        }

        progressBar = findViewById(R.id.progress_bar)
        etSearch = findViewById(R.id.search_exams)
        tvNoExams = findViewById(R.id.tv_no_exams)
        rvExams = findViewById(R.id.rv_exams)
        
        rvExams.layoutManager = LinearLayoutManager(this)
        examAdapter = ExamSelectionAdapter(fullFilteredList) { exam ->
            if (selectionType == "OMR") {
                val intent = Intent(this, OMREvaluationSetupActivity::class.java)
                intent.putExtra("EXAM_ID", exam.id)
                intent.putExtra("EXAM_NAME", exam.examName)
                intent.putExtra("COURSE_CODE", exam.courseCode ?: "")
                startActivity(intent)
            } else {
                val intent = Intent(this, TheoryEvaluationSetupActivity::class.java)
                intent.putExtra("EXAM_ID", exam.id)
                intent.putExtra("EXAM_NAME", exam.examName)
                intent.putExtra("COURSE_CODE", exam.courseCode ?: "")
                startActivity(intent)
            }
        }
        rvExams.adapter = examAdapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterExams(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        fetchExams()
    }

    private fun fetchExams() {
        val token = UserRepository.authToken
        if (token == null) {
            Toast.makeText(this, "Authentication error. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        tvNoExams.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getFacultyExams(token)
                progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body() != null) {
                    val exams: List<ExamModel> = response.body()!!
                    examList.clear()
                    
                    // Filter based on the requested evaluation type (Theory vs OMR)
                    val categoryExams = exams.filter { 
                        it.type.equals(selectionType, ignoreCase = true) 
                    }
                    
                    examList.addAll(categoryExams)
                    
                    if (examList.isEmpty()) {
                        tvNoExams.text = "No $selectionType exams found"
                        tvNoExams.visibility = View.VISIBLE
                        rvExams.visibility = View.GONE
                    } else {
                        tvNoExams.visibility = View.GONE
                        rvExams.visibility = View.VISIBLE
                        filterExams(etSearch.text.toString())
                    }
                } else {
                    Toast.makeText(this@SelectExamActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    tvNoExams.text = "Failed to load exams"
                    tvNoExams.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@SelectExamActivity, "Connection Error", Toast.LENGTH_SHORT).show()
                tvNoExams.text = "Connection Error"
                tvNoExams.visibility = View.VISIBLE
            }
        }
    }

    private fun filterExams(query: String) {
        val filtered = if (query.isEmpty()) {
            examList
        } else {
            examList.filter { 
                it.examName.contains(query, ignoreCase = true) || 
                (it.courseCode?.contains(query, ignoreCase = true) == true)
            }
        }
        
        fullFilteredList.clear()
        fullFilteredList.addAll(filtered)
        
        if (fullFilteredList.isEmpty()) {
            tvNoExams.text = if (query.isEmpty()) "No $selectionType exams found" else "No matching exams found"
            tvNoExams.visibility = View.VISIBLE
            rvExams.visibility = View.GONE
        } else {
            tvNoExams.visibility = View.GONE
            rvExams.visibility = View.VISIBLE
            examAdapter.updateExams(fullFilteredList)
        }
    }
}
