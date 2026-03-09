package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var tvTotalFaculty: TextView
    private lateinit var tvTotalStudents: TextView
    private lateinit var tvTotalDepartments: TextView
    private lateinit var tvActiveExams: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_dashboard)
        
        tvTotalFaculty = findViewById(R.id.tv_total_faculty)
        tvTotalStudents = findViewById(R.id.tv_total_students)
        tvTotalDepartments = findViewById(R.id.tv_total_departments)
        tvActiveExams = findViewById(R.id.tv_active_exams)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        findViewById<CardView>(R.id.profile_circle).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.manage_users_layout).setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.manage_departments_layout).setOnClickListener {
            startActivity(Intent(this, ManageDepartmentsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.system_settings_layout).setOnClickListener {
            startActivity(Intent(this, SystemSettingsActivity::class.java))
        }

        findViewById<ImageView>(R.id.menu_more).setOnClickListener { v: View ->
            val popup = PopupMenu(this, v)
            popup.menuInflater.inflate(R.menu.admin_dashboard_more, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                if (menuItem.itemId == R.id.action_logout) {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                } else false
            }
            popup.show()
        }
    }

    override fun onResume() {
        super.onResume()
        fetchDashboardStats()
    }

    private fun fetchDashboardStats() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getAdminDashboard(token)
                if (response.isSuccessful && response.body() != null) {
                    val stats = response.body()!!
                    tvTotalFaculty.text = stats.totalFaculty.toString()
                    tvTotalStudents.text = stats.totalStudents.toString()
                    tvTotalDepartments.text = stats.totalDepartments.toString()
                    
                    // Note: Your backend dashboard route currently returns 'active_users' 
                    // instead of 'active_exams'. Showing 'active_users' here for now.
                    tvActiveExams.text = stats.activeUsers.toString()
                } else {
                    Toast.makeText(this@AdminDashboardActivity, "Failed to load stats", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminDashboardActivity, "Connection Error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
