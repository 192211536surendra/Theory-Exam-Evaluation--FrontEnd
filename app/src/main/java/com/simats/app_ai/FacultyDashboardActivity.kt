package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class FacultyDashboardActivity : AppCompatActivity() {

    private lateinit var welcomeText: TextView
    private lateinit var departmentText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faculty_dashboard)

        welcomeText = findViewById(R.id.welcome_text)
        departmentText = findViewById(R.id.department_text)

        val profileCircle = findViewById<CardView>(R.id.profile_circle)
        val profileArrow = findViewById<ImageView>(R.id.profile_arrow)
        val createExamCard = findViewById<LinearLayout>(R.id.create_exam_card)
        val manageExamsCard = findViewById<LinearLayout>(R.id.manage_exams_card)
        val theoryEvaluationCard = findViewById<CardView>(R.id.theory_evaluation_card)
        val omrEvaluationCard = findViewById<CardView>(R.id.omr_evaluation_card)
        val theoryResultsCard = findViewById<CardView>(R.id.theory_results_card)
        val omrResultsCard = findViewById<CardView>(R.id.omr_results_card)

        updateUI()

        // Navigation to Profile Page when clicking the profile circle
        profileCircle.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, ProfileActivity::class.java)
            startActivity(intent)
        }

        // Navigation to Create Exam Page
        createExamCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, CreateExamActivity::class.java)
            startActivity(intent)
        }

        // Navigation to Manage Exams Page
        manageExamsCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, ManageExamsActivity::class.java)
            startActivity(intent)
        }

        // Navigation to Select Exam Page for Theory Evaluation
        theoryEvaluationCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, SelectExamActivity::class.java)
            intent.putExtra("SELECTION_TYPE", "THEORY")
            startActivity(intent)
        }

        // Navigation to Select Exam Page for OMR Evaluation
        omrEvaluationCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, SelectExamActivity::class.java)
            intent.putExtra("SELECTION_TYPE", "OMR")
            startActivity(intent)
        }

        // Navigation to Theory Exam Results Page
        theoryResultsCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, TheoryExamResultsActivity::class.java)
            startActivity(intent)
        }

        // Navigation to OMR Exam Results Page
        omrResultsCard.setOnClickListener {
            val intent = Intent(this@FacultyDashboardActivity, OMRExamResultsActivity::class.java)
            startActivity(intent)
        }

        // Show Logout popup when clicking the down arrow
        profileArrow.setOnClickListener { view ->
            showLogoutMenu(view)
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val user = UserRepository.currentUser
        user?.let {
            welcomeText.text = "Welcome, ${it.name}"
            departmentText.text = it.details
        }
    }

    private fun showLogoutMenu(view: View) {
        val popup = PopupMenu(this, view)
        // Adding Logout menu item programmatically
        popup.menu.add("Logout")
        
        popup.setOnMenuItemClickListener { item: MenuItem ->
            if (item.title == "Logout") {
                logout()
                true
            } else {
                false
            }
        }
        popup.show()
    }

    private fun logout() {
        // Navigate to Login Page (MainActivity) and clear backstack
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}