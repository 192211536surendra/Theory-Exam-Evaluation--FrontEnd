package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView

class TheoryEvaluationStudentUploadActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theory_evaluation_student_upload)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<CardView>(R.id.upload_student_sheets_card).setOnClickListener {
            // In a real app, this would trigger a file picker
            // For now, we'll just simulate that the file is selected and enable the button
            Toast.makeText(this, "Student answer sheets selected", Toast.LENGTH_SHORT).show()
            
            // Enabling the button and changing its color to look "ready"
            val startButton = findViewById<Button>(R.id.start_evaluation_button)
            startButton.isEnabled = true
            startButton.setBackgroundColor(resources.getColor(R.color.primary_blue, theme))
            startButton.setTextColor(resources.getColor(android.R.color.white, theme))
        }

        findViewById<Button>(R.id.start_evaluation_button).setOnClickListener {
            startActivity(Intent(this, TheoryEvaluationCompletedActivity::class.java))
        }
    }
}