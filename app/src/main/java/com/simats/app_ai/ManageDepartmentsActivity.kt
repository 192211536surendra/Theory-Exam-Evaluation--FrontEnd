package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.simats.app_ai.models.CreateDepartmentRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch
import org.json.JSONObject

class ManageDepartmentsActivity : AppCompatActivity() {
    
    private lateinit var adapter: DepartmentAdapter
    private val departmentList = mutableListOf<Department>()
    
    private lateinit var tvTotalDepartments: TextView
    private lateinit var tvSummaryFaculty: TextView
    private lateinit var tvSummaryStudents: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manage_departments)
        
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        tvTotalDepartments = findViewById(R.id.tv_total_departments)
        tvSummaryFaculty = findViewById(R.id.tv_summary_faculty)
        tvSummaryStudents = findViewById(R.id.tv_summary_students)

        setupRecyclerView()
        fetchDepartments()

        findViewById<CardView>(R.id.btn_add_department).setOnClickListener {
            showAddDepartmentDialog(null)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }

    private fun setupRecyclerView() {
        val rvDepartments = findViewById<RecyclerView>(R.id.rv_departments)
        adapter = DepartmentAdapter(departmentList) { department, action ->
            when (action) {
                "View Details" -> {
                    val intent = Intent(this, DepartmentDetailsActivity::class.java)
                    intent.putExtra("department", department)
                    startActivity(intent)
                }
                "Edit" -> {
                    showAddDepartmentDialog(department)
                }
                "Delete" -> {
                    if (department.id != null) {
                        deleteDepartmentFromBackend(department.id)
                    }
                }
            }
        }
        rvDepartments.layoutManager = LinearLayoutManager(this)
        rvDepartments.adapter = adapter
    }

    private fun fetchDepartments() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getDepartments(token)
                if (response.isSuccessful && response.body() != null) {
                    val apiDepts = response.body()!!
                    departmentList.clear()
                    apiDepts.forEach { deptResponse ->
                        departmentList.add(Department(
                            id = deptResponse.id,
                            name = deptResponse.name,
                            code = deptResponse.code,
                            head = deptResponse.head ?: "N/A",
                            facultyCount = deptResponse.facultyCount,
                            studentCount = deptResponse.studentCount,
                            courseCount = deptResponse.courseCount
                        ))
                    }
                    adapter.notifyDataSetChanged()
                    updateSummary()
                } else {
                    Toast.makeText(this@ManageDepartmentsActivity, "Failed to load departments", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ManageDepartmentsActivity, "Connection Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createDepartmentOnBackend(request: CreateDepartmentRequest, dialog: BottomSheetDialog) {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.createDepartment(token, request)
                if (response.isSuccessful) {
                    Toast.makeText(this@ManageDepartmentsActivity, "Department added successfully", Toast.LENGTH_SHORT).show()
                    fetchDepartments()
                    dialog.dismiss()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val userFriendlyMsg = parseErrorMessage(errorBody, response.code())
                    Toast.makeText(this@ManageDepartmentsActivity, userFriendlyMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ManageDepartmentsActivity, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateDepartmentOnBackend(id: Int, request: CreateDepartmentRequest, dialog: BottomSheetDialog) {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.updateDepartment(token, id, request)
                if (response.isSuccessful) {
                    Toast.makeText(this@ManageDepartmentsActivity, "Department updated successfully", Toast.LENGTH_SHORT).show()
                    fetchDepartments()
                    dialog.dismiss()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val userFriendlyMsg = parseErrorMessage(errorBody, response.code())
                    Toast.makeText(this@ManageDepartmentsActivity, userFriendlyMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ManageDepartmentsActivity, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteDepartmentFromBackend(id: Int) {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.deleteDepartment(token, id)
                if (response.isSuccessful) {
                    Toast.makeText(this@ManageDepartmentsActivity, "Department deleted", Toast.LENGTH_SHORT).show()
                    fetchDepartments()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val userFriendlyMsg = parseErrorMessage(errorBody, response.code())
                    Toast.makeText(this@ManageDepartmentsActivity, userFriendlyMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ManageDepartmentsActivity, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun parseErrorMessage(errorBody: String?, errorCode: Int): String {
        if (errorBody.isNullOrEmpty()) return "Error: $errorCode"
        
        return try {
            val json = JSONObject(errorBody)
            val details = json.optString("details", "")
            val message = json.optString("message", "")
            
            when {
                details.contains("Duplicate entry") || details.contains("1062") -> {
                    if (details.contains("code")) "A department with this code already exists."
                    else if (details.contains("name")) "A department with this name already exists."
                    else "This department already exists."
                }
                message.isNotEmpty() -> message
                details.isNotEmpty() -> details
                else -> "An unexpected error occurred (Code: $errorCode)"
            }
        } catch (e: Exception) {
            "Error: $errorCode"
        }
    }

    private fun updateSummary() {
        tvTotalDepartments.text = departmentList.size.toString()
        tvSummaryFaculty.text = departmentList.sumOf { it.facultyCount }.toString()
        tvSummaryStudents.text = departmentList.sumOf { it.studentCount }.toString()
    }

    private fun showAddDepartmentDialog(departmentToEdit: Department?) {
        val dialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_department, null)
        
        val tvTitle = view.findViewById<TextView>(R.id.tv_dialog_title)
        val etName = view.findViewById<EditText>(R.id.et_dept_name)
        val etCode = view.findViewById<EditText>(R.id.et_dept_code)
        val etHead = view.findViewById<EditText>(R.id.et_dept_head)
        val etFaculty = view.findViewById<EditText>(R.id.et_faculty_count)
        val etStudents = view.findViewById<EditText>(R.id.et_student_count)
        val etCourses = view.findViewById<EditText>(R.id.et_course_count)
        val btnAdd = view.findViewById<AppCompatButton>(R.id.btn_add)

        if (departmentToEdit != null) {
            tvTitle?.text = "Edit Department"
            etName.setText(departmentToEdit.name)
            etCode.setText(departmentToEdit.code)
            etHead.setText(departmentToEdit.head)
            etFaculty.setText(departmentToEdit.facultyCount.toString())
            etStudents.setText(departmentToEdit.studentCount.toString())
            etCourses.setText(departmentToEdit.courseCount.toString())
            btnAdd.text = "Save Changes"
        }

        view.findViewById<ImageView>(R.id.btn_close).setOnClickListener {
            dialog.dismiss()
        }
        
        view.findViewById<AppCompatButton>(R.id.btn_cancel).setOnClickListener {
            dialog.dismiss()
        }
        
        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val code = etCode.text.toString().trim()
            val head = etHead.text.toString().trim()
            val faculty = etFaculty.text.toString().toIntOrNull() ?: 0
            val students = etStudents.text.toString().toIntOrNull() ?: 0
            val courses = etCourses.text.toString().toIntOrNull() ?: 0

            if (name.isNotEmpty() && code.isNotEmpty()) {
                val request = CreateDepartmentRequest(
                    name = name,
                    code = code,
                    head = head,
                    facultyCount = faculty,
                    studentCount = students,
                    courseCount = courses
                )
                
                if (departmentToEdit?.id != null) {
                    updateDepartmentOnBackend(departmentToEdit.id, request, dialog)
                } else {
                    createDepartmentOnBackend(request, dialog)
                }
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.setContentView(view)
        dialog.show()
    }
}
