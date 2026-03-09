package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class TheoryExamResultsActivity : AppCompatActivity() {
    
    private lateinit var examAdapter: ManageExamsAdapter
    private val examList = mutableListOf<ExamModel>()
    private lateinit var progressBar: ProgressBar
    
    private lateinit var tvTotal: TextView
    private lateinit var tvEvaluated: TextView
    private lateinit var tvPublished: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theory_exam_results)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        progressBar = findViewById(R.id.progress_bar)
        tvTotal = findViewById(R.id.tv_total_count)
        tvEvaluated = findViewById(R.id.tv_evaluated_count)
        tvPublished = findViewById(R.id.tv_published_count)

        val rvExams = findViewById<RecyclerView>(R.id.rv_theory_exams)
        rvExams.layoutManager = LinearLayoutManager(this)
        
        examAdapter = ManageExamsAdapter(examList) { exam, _ ->
            val intent = Intent(this, StudentResultsListActivity::class.java)
            intent.putExtra("EXAM_ID", exam.id)
            intent.putExtra("EXAM_NAME", exam.examName)
            intent.putExtra("COURSE_CODE", exam.courseCode ?: "")
            startActivity(intent)
        }
        rvExams.adapter = examAdapter

        fetchExams()
    }

    private fun fetchExams() {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getFacultyExams(token)
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val exams = body.filter { it.type.equals("THEORY", ignoreCase = true) }
                    examList.clear()
                    examList.addAll(exams)
                    examAdapter.updateExams(examList)
                    updateStats(exams)
                } else {
                    Toast.makeText(this@TheoryExamResultsActivity, "Failed to load exams", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@TheoryExamResultsActivity, "Connection Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStats(exams: List<ExamModel>) {
        tvTotal.text = exams.size.toString()
        val completedCount = exams.count { it.status?.equals("completed", ignoreCase = true) == true }
        tvEvaluated.text = completedCount.toString()
        tvPublished.text = completedCount.toString()
    }
}
