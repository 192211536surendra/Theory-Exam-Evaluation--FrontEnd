package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.ExamModel
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class ManageExamsActivity : AppCompatActivity() {

    private lateinit var examAdapter: ManageExamsAdapter
    private val examList = mutableListOf<ExamModel>()
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText
    
    private lateinit var tvTotal: TextView
    private lateinit var tvOngoing: TextView
    private lateinit var tvCompleted: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_exams)

        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        progressBar = findViewById(R.id.progress_bar)
        etSearch = findViewById(R.id.search_exams)
        tvTotal = findViewById(R.id.tv_total_exams)
        tvOngoing = findViewById(R.id.tv_ongoing_exams)
        tvCompleted = findViewById(R.id.tv_completed_exams)
        
        val rvExams = findViewById<RecyclerView>(R.id.rv_exams)
        rvExams.layoutManager = LinearLayoutManager(this)
        
        examAdapter = ManageExamsAdapter(examList) { exam, action ->
            when (action) {
                "View Details" -> {
                    val intent = Intent(this, ExamDetailsActivity::class.java)
                    intent.putExtra("EXAM_ID", exam.id)
                    startActivity(intent)
                }
                "Edit" -> {
                    val intent = Intent(this, EditExamActivity::class.java)
                    intent.putExtra("EXAM_ID", exam.id)
                    startActivity(intent)
                }
                "Delete" -> {
                    showDeleteConfirmation(exam)
                }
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

    override fun onResume() {
        super.onResume()
        fetchExams()
    }

    private fun fetchExams() {
        val token = UserRepository.authToken
        if (token == null) {
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                Log.d("ManageExams", "Fetching exams with token: $token")
                val response = RetrofitClient.apiService.getFacultyExams(token)
                progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body() != null) {
                    val exams: List<ExamModel> = response.body()!!
                    Log.d("ManageExams", "Successfully fetched ${exams.size} exams")
                    examList.clear()
                    examList.addAll(exams)
                    examAdapter.updateExams(examList)
                    updateStats(exams)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("ManageExams", "Failed to load exams. Code: ${response.code()}, Error: $errorMsg")
                    Toast.makeText(this@ManageExamsActivity, "Failed to load exams: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Log.e("ManageExams", "Exception fetching exams: ${e.message}", e)
                Toast.makeText(this@ManageExamsActivity, "Connection Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStats(exams: List<ExamModel>) {
        tvTotal.text = exams.size.toString()
        tvOngoing.text = exams.count { it.status?.lowercase() == "ongoing" }.toString()
        tvCompleted.text = exams.count { it.status?.lowercase() == "completed" }.toString()
    }

    private fun showDeleteConfirmation(exam: ExamModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete Exam")
            .setMessage("Are you sure you want to delete ${exam.examName}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteExam(exam.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteExam(examId: Int) {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.deleteExam(token, examId)
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    Toast.makeText(this@ManageExamsActivity, "Exam deleted successfully", Toast.LENGTH_SHORT).show()
                    fetchExams()
                } else {
                    Toast.makeText(this@ManageExamsActivity, "Failed to delete exam: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ManageExamsActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filterExams(query: String) {
        val filtered = examList.filter { 
            val name = it.examName
            val type = it.type ?: ""
            name.contains(query, ignoreCase = true) || 
            type.contains(query, ignoreCase = true)
        }
        examAdapter.updateExams(filtered)
    }
}
