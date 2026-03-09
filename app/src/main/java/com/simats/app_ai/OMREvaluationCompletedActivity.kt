package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton

class OMREvaluationCompletedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_omr_evaluation_completed)

        val examId = intent.getIntExtra("EXAM_ID", -1)
        val examName = intent.getStringExtra("EXAM_NAME") ?: "OMR Exam"

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            // Go back to dashboard to refresh status
            val intent = Intent(this, FacultyDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<MaterialButton>(R.id.view_omr_results_button).setOnClickListener {
            val intent = Intent(this, StudentResultsListActivity::class.java)
            intent.putExtra("EXAM_ID", examId)
            intent.putExtra("EXAM_NAME", examName)
            intent.putExtra("EXAM_TYPE", "OMR_RESULT")
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.publish_omr_results_button).setOnClickListener {
            // In a real app, this would call an API to make results visible to students
            Toast.makeText(this, "Results published successfully", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.download_omr_report_button).setOnClickListener {
            Toast.makeText(this, "Downloading report...", Toast.LENGTH_SHORT).show()
        }
    }
}
