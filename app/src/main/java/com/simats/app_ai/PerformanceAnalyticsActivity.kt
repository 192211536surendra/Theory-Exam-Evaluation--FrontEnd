package com.simats.app_ai

import android.content.res.ColorStateList
import android.graphics.Color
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class PerformanceAnalyticsActivity : AppCompatActivity() {

    private lateinit var tvAvg: TextView
    private lateinit var tvHighest: TextView
    private lateinit var tvLowest: TextView
    private lateinit var tvPerformanceStatus: TextView
    private lateinit var tvInsight: TextView
    private lateinit var rvTrend: RecyclerView
    
    private var analyticsData: com.simats.app_ai.models.StudentAnalyticsResponse? = null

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
        setupTabs()
        fetchAnalytics()
    }

    private fun initViews() {
        tvAvg = findViewById(R.id.tv_avg_score)
        tvHighest = findViewById(R.id.tv_highest_score)
        tvLowest = findViewById(R.id.tv_lowest_score)
        tvPerformanceStatus = findViewById(R.id.tv_performance_status)
        tvInsight = findViewById(R.id.tv_ai_insight)
        rvTrend = findViewById(R.id.rv_performance_trend)
    }

    private fun setupTabs() {
        val tabMonth = findViewById<TextView>(R.id.tab_month)
        val tabSemester = findViewById<TextView>(R.id.tab_semester)
        val tabYear = findViewById<TextView>(R.id.tab_year)

        val tabs = listOf(tabMonth, tabSemester, tabYear)

        tabMonth.setOnClickListener {
            updateTabSelection(tabMonth, tabs)
            analyticsData?.month?.let { updateDashboard(it, "Month") }
        }

        tabSemester.setOnClickListener {
            updateTabSelection(tabSemester, tabs)
            analyticsData?.semester?.let { updateDashboard(it, "Semester") }
        }

        tabYear.setOnClickListener {
            updateTabSelection(tabYear, tabs)
            analyticsData?.year?.let { updateDashboard(it, "Year") }
        }
    }

    private fun updateTabSelection(selected: TextView, all: List<TextView>) {
        all.forEach {
            it.setBackgroundResource(R.drawable.role_button_background)
            it.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            it.setTextColor(getColor(R.color.text_grey))
        }
        selected.setBackgroundResource(R.drawable.button_background)
        selected.backgroundTintList = null 
        selected.setTextColor(Color.WHITE)
    }

    private fun updateDashboard(detail: com.simats.app_ai.models.AnalyticsDetail, period: String) {
        tvAvg.text = "${detail.average}%"
        tvHighest.text = "${detail.highest}%"
        tvLowest.text = "${detail.lowest}%"
        tvPerformanceStatus.text = "Performance: $period"
    }

    private fun fetchAnalytics() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getStudentAnalytics(token)
                if (response.isSuccessful && response.body() != null) {
                    analyticsData = response.body()!!
                    val data = analyticsData!!
                    
                    tvAvg.text = "${data.average}%"
                    tvHighest.text = "${data.highest}%"
                    tvLowest.text = "${data.lowest}%"
                    tvPerformanceStatus.text = "Overall Performance"
                    
                    // Populate Trend
                    if (!data.trend.isNullOrEmpty()) {
                        findViewById<View>(R.id.tv_no_trend).visibility = View.GONE
                        rvTrend.visibility = View.VISIBLE
                        rvTrend.layoutManager = LinearLayoutManager(this@PerformanceAnalyticsActivity, LinearLayoutManager.HORIZONTAL, false)
                        rvTrend.adapter = TrendAdapter(data.trend)
                    } else {
                        findViewById<View>(R.id.tv_no_trend).visibility = View.VISIBLE
                        rvTrend.visibility = View.GONE
                    }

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
