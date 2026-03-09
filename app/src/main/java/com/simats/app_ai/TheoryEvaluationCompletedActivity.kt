package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton

class TheoryEvaluationCompletedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theory_evaluation_completed)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<MaterialButton>(R.id.view_results_button).setOnClickListener {
            val intent = Intent(this, TheoryExamResultsActivity::class.java)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.publish_results_button).setOnClickListener {
            val intent = Intent(this, TheoryExamResultsActivity::class.java)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.download_report_button).setOnClickListener {
            Toast.makeText(this, "Downloading report...", Toast.LENGTH_SHORT).show()
        }
    }
}