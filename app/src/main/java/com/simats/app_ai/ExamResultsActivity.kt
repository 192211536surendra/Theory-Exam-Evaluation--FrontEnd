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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.StudentTheoryResultDetail
import com.simats.app_ai.models.TheoryAnswerDetail
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class ExamResultsActivity : AppCompatActivity() {

    private var examId: Int = -1
    private var intentObtainedMarks: Double = 0.0
    private var intentTotalMarks: Double = 0.0
    private var intentPercentage: Double = 0.0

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
        intentObtainedMarks = intent.getDoubleExtra("OBTAINED_MARKS", 0.0)
        intentTotalMarks = intent.getDoubleExtra("TOTAL_MARKS", 0.0)
        intentPercentage = intent.getDoubleExtra("PERCENTAGE", 0.0)

        // Debug Toast to confirm intent data flow
        // Toast.makeText(this, "Intent: P=$intentPercentage, T=$intentTotalMarks, O=$intentObtainedMarks", Toast.LENGTH_SHORT).show()

        if (examId != -1) {
            fetchTheoryResult(examId)
        } else {
            setupUI()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchTheoryResult(id: Int) {
        val token = UserRepository.authToken ?: return
        
        // Initial population from Intent Data (Safety Net)
        // This ensures that even if API fails, the basic score is visible
        var initialMarks = intentObtainedMarks.toInt()
        
        // Calculate marks if obtainedMarks is 0 but percentage exists
        if (initialMarks <= 0 && intentPercentage > 0 && intentTotalMarks > 0) {
            initialMarks = (intentPercentage * intentTotalMarks / 100.0).toInt()
        }
        
        findViewById<TextView>(R.id.total_score).text = "$initialMarks / ${intentTotalMarks.toInt()}"
        if (intentPercentage >= 0) {
            findViewById<TextView>(R.id.total_percentage).text = "${intentPercentage.toInt()}%"
            findViewById<TextView>(R.id.accuracy_val).text = "${intentPercentage.toInt()}%"
            findViewById<ProgressBar>(R.id.accuracy_progress).progress = intentPercentage.toInt()
        }
        
        findViewById<TextView>(R.id.exam_title).text = intent.getStringExtra("EXAM_NAME") ?: "Loading..."
        findViewById<TextView>(R.id.toolbar_subtitle).text = "Loading details..."
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentTheoryResult(token, id)
                if (response.isSuccessful && response.body() != null) {
                    populateUI(response.body()!!)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    android.util.Log.e("ExamResults", "API Error: $errorMsg")
                    Toast.makeText(this@ExamResultsActivity, "Error ${response.code()}: $errorMsg", Toast.LENGTH_LONG).show()
                    
                    // Fallback to minimal state if title is still "Loading..."
                    if (findViewById<TextView>(R.id.exam_title).text == "Loading...") {
                        findViewById<TextView>(R.id.exam_title).text = intent.getStringExtra("EXAM_NAME") ?: "Theory Result"
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ExamResults", "Exception: ${e.message}", e)
                // Show the ACTUAL error message to the user for debugging
                Toast.makeText(this@ExamResultsActivity, "Connect Error: ${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
                
                if (findViewById<TextView>(R.id.exam_title).text == "Loading...") {
                    findViewById<TextView>(R.id.exam_title).text = intent.getStringExtra("EXAM_NAME") ?: "Theory Result"
                }
            }
        }
    }

    private fun populateUI(detail: StudentTheoryResultDetail) {
        android.util.Log.d("ExamResults", "Populating UI with: $detail")
        
        findViewById<TextView>(R.id.toolbar_subtitle).text = detail.subject ?: "Theory Exam"
        findViewById<TextView>(R.id.exam_title).text = detail.examName ?: intent.getStringExtra("EXAM_NAME") ?: "Unnamed Exam"
        
        if (!detail.date.isNullOrEmpty()) {
            findViewById<TextView>(R.id.exam_date).text = detail.date?.split("T")?.get(0) ?: "-"
        } else {
            findViewById<TextView>(R.id.exam_date).text = ""
        }
        
        var total = detail.totalMarks ?: intentTotalMarks ?: 0.0
        var marks = detail.obtainedMarks ?: intentObtainedMarks ?: 0.0
        
        // Final fallback for marks/total calculation
        if (marks <= 0 && (detail.percentage ?: intentPercentage) > 0 && total > 0) {
            marks = ((detail.percentage ?: intentPercentage) * total / 100.0)
        }
        
        if (total <= 0) {
            val calcPercent = if (detail.percentage != null && detail.percentage!! > 0) detail.percentage!! else intentPercentage
            if (calcPercent > 0 && marks > 0) {
                total = (marks * 100.0) / calcPercent
            } else if (calcPercent > 0) {
                // If we ONLY have percentage, we can't show "marks / total" 
                // but at least we can show the percentage
                findViewById<TextView>(R.id.total_score).text = "- / -"
                findViewById<TextView>(R.id.total_percentage).text = "${calcPercent.toInt()}%"
                return
            }
        }
        
        if (total > 0) {
            findViewById<TextView>(R.id.total_score).text = "${marks.toInt()} / ${total.toInt()}"
        } else {
            findViewById<TextView>(R.id.total_score).text = "- / -"
        }
        
        val percent = if (total > 0) (marks / total * 100).toInt() else {
             if (detail.percentage != null && detail.percentage!! > 0) detail.percentage!!.toInt() else intentPercentage.toInt()
        }
        findViewById<TextView>(R.id.total_percentage).text = "$percent%"
        
        val grade = detail.grade ?: "N/A"
        findViewById<TextView>(R.id.grade_text).text = grade
        val gradeColor = when(grade.uppercase()) {
            "A+", "A" -> "#4CAF50"
            "B" -> "#2196F3"
            "C" -> "#FF9800"
            else -> "#F44336"
        }
        findViewById<FrameLayout>(R.id.grade_background).backgroundTintList = ColorStateList.valueOf(Color.parseColor(gradeColor))

        // Set Rank and Percentile
        findViewById<TextView>(R.id.rank_text).text = detail.rank ?: "---"
        findViewById<TextView>(R.id.percentile_text).text = detail.percentile ?: "---"

        // Populate Overall Feedback and Results (Sync with User Provided Models)
        var overallFeedback = detail.feedback
        var answersList = detail.answers
        
        android.util.Log.d("ExamResults", "Direct Mapping: feedback=$overallFeedback, answersCount=${answersList?.size ?: 0}")

        // DEEP DEBUG: Parse nested result_json if top-level fields are missing
        if ((overallFeedback.isNullOrEmpty() || answersList.isNullOrEmpty()) && detail.resultJson != null) {
            val rawJson = detail.resultJson.toString()
            android.util.Log.d("ExamResults", "Top-level missing. Extracting from result_json: $rawJson")
            val gson = com.google.gson.Gson()
            try {
                // Try Case 1: ResultJsonData mapping
                val resultData: com.simats.app_ai.models.ResultJsonData? = when {
                    detail.resultJson.isJsonPrimitive && detail.resultJson.asJsonPrimitive.isString -> {
                        val innerJson = detail.resultJson.asString
                        if (innerJson.trim().startsWith("[")) {
                            val listType = object : com.google.gson.reflect.TypeToken<List<com.simats.app_ai.models.ResultJsonData>>() {}.type
                            val list: List<com.simats.app_ai.models.ResultJsonData> = gson.fromJson(innerJson, listType)
                            list.firstOrNull()
                        } else {
                            gson.fromJson(innerJson, com.simats.app_ai.models.ResultJsonData::class.java)
                        }
                    }
                    detail.resultJson.isJsonArray -> {
                        val array = detail.resultJson.asJsonArray
                        if (array.size() > 0 && array[0].isJsonObject) {
                            gson.fromJson(array[0], com.simats.app_ai.models.ResultJsonData::class.java)
                        } else null
                    }
                    detail.resultJson.isJsonObject -> {
                        gson.fromJson(detail.resultJson, com.simats.app_ai.models.ResultJsonData::class.java)
                    }
                    else -> null
                }
                
                if (overallFeedback.isNullOrEmpty()) {
                    overallFeedback = resultData?.overallComment
                }
                if (answersList.isNullOrEmpty()) {
                    answersList = resultData?.perQuestion
                }
                
                // Try Case 2: Direct List of TheoryAnswerDetail
                if (answersList.isNullOrEmpty()) {
                    val listType = object : com.google.gson.reflect.TypeToken<List<com.simats.app_ai.models.TheoryAnswerDetail>>() {}.type
                    val directList: List<com.simats.app_ai.models.TheoryAnswerDetail> = when {
                        detail.resultJson.isJsonPrimitive && detail.resultJson.asJsonPrimitive.isString -> 
                            gson.fromJson(detail.resultJson.asString, listType)
                        detail.resultJson.isJsonArray -> 
                            gson.fromJson(detail.resultJson, listType)
                        else -> emptyList()
                    }
                    if (directList.isNotEmpty()) answersList = directList
                }
            } catch (e: Exception) {
                android.util.Log.e("ExamResults", "JSON Fallback Error: ${e.message}")
            }
        }

        // Display Overall Feedback
        if (!overallFeedback.isNullOrEmpty()) {
            findViewById<CardView>(R.id.overall_feedback_card).visibility = View.VISIBLE
            findViewById<TextView>(R.id.tv_overall_feedback).text = overallFeedback
        } else {
            findViewById<CardView>(R.id.overall_feedback_card).visibility = View.GONE
        }

        // Display Question-wise marks
        if (answersList != null && answersList.isNotEmpty()) {
            val rvQuestions = findViewById<RecyclerView>(R.id.rv_questions)
            rvQuestions.visibility = View.VISIBLE
            rvQuestions.layoutManager = LinearLayoutManager(this)
            rvQuestions.adapter = QuestionResultAdapter(answersList)
            Toast.makeText(this, "Displaying ${answersList.size} question analysis results", Toast.LENGTH_SHORT).show()
        } else {
            android.util.Log.w("ExamResults", "Final answer list is empty. Detail: $detail")
            Toast.makeText(this, "Question analysis not found in response", Toast.LENGTH_LONG).show()
        }
        
        // Performance Analysis (Accuracy)
        findViewById<TextView>(R.id.accuracy_val).text = "$percent%"
        findViewById<ProgressBar>(R.id.accuracy_progress).progress = percent
    }

    private fun setupUI() {
        // No-op for now as dynamic loading handles everything
        // Legacy demo code removed for clean production build
    }
}
