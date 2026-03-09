package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class PerformanceAnalyticsActivity : AppCompatActivity() {
    
    private lateinit var tvAvg: TextView
    private lateinit var tvHighest: TextView
    private lateinit var tvLowest: TextView
    private lateinit var tvPerformanceStatus: TextView
    private lateinit var tvInsight: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_performance_analytics)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        initViews()
        fetchAnalytics()

        findViewById<TextView>(R.id.tab_semester).setOnClickListener {
            val intent = Intent(this, SemesterPerformanceActivity::class.java)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.tab_year).setOnClickListener {
            val intent = Intent(this, YearlyPerformanceActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initViews() {
        tvAvg = findViewById(R.id.tv_avg_score)
        tvHighest = findViewById(R.id.tv_highest_score)
        tvLowest = findViewById(R.id.tv_lowest_score)
        tvPerformanceStatus = findViewById(R.id.tv_performance_status)
        tvInsight = findViewById(R.id.tv_ai_insight)
    }

    private fun fetchAnalytics() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentAnalytics(token)
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    tvAvg.text = "${data.average}%"
                    tvHighest.text = "${data.highest}%"
                    tvLowest.text = "${data.lowest}%"
                    tvPerformanceStatus.text = "Performance: ${data.performance}"
                    
                    tvInsight.text = when {
                        data.average >= 80 -> "Excellent work! You are performing above average in most subjects."
                        data.average >= 60 -> "Good progress. Consistent effort will help you reach the top tier."
                        else -> "Focus on your weak areas. Regular practice is needed to improve your scores."
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@PerformanceAnalyticsActivity, "Error loading analytics", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
