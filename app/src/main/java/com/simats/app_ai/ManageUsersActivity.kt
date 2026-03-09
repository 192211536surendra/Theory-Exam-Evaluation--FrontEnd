package com.simats.app_ai

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.simats.app_ai.models.CreateUserRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var userAdapter: UserAdapter
    private var isFacultyTabSelected = true
    
    private val facultyList = mutableListOf<User>()
    private val studentList = mutableListOf<User>()

    private lateinit var tvTotalCount: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manage_users)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        progressBar = findViewById(R.id.progress_bar)
        etSearch = findViewById(R.id.search_users)
        val rvUsers = findViewById<RecyclerView>(R.id.rv_users)
        rvUsers.layoutManager = LinearLayoutManager(this)
        
        userAdapter = UserAdapter(if (isFacultyTabSelected) facultyList else studentList) {
            updateCounts()
        }
        rvUsers.adapter = userAdapter

        val tabFaculty = findViewById<TextView>(R.id.tab_faculty)
        val tabStudents = findViewById<TextView>(R.id.tab_students)
        val tvTotalLabel = findViewById<TextView>(R.id.tv_total_label)
        tvTotalCount = findViewById(R.id.tv_total_count)
        tvActiveCount = findViewById(R.id.tv_active_count)
        val btnAddUser = findViewById<MaterialButton>(R.id.btn_add_user)

        tvTotalLabel.text = "Total Faculty"

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterUsers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        tabFaculty.setOnClickListener {
            isFacultyTabSelected = true
            updateTabs(tabFaculty, tabStudents, true)
            tvTotalLabel.text = "Total Faculty"
            fetchUsers("faculty")
        }

        tabStudents.setOnClickListener {
            isFacultyTabSelected = false
            updateTabs(tabFaculty, tabStudents, false)
            tvTotalLabel.text = "Total Students"
            fetchUsers("student")
        }

        btnAddUser.setOnClickListener {
            showAddUserBottomSheet()
        }

        // Initial fetch
        fetchUsers("faculty")
    }

    private fun filterUsers(query: String) {
        val currentList = if (isFacultyTabSelected) facultyList else studentList
        if (query.isEmpty()) {
            userAdapter.updateUsers(currentList)
        } else {
            val filtered = currentList.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.email.contains(query, ignoreCase = true) 
            }
            userAdapter.updateUsers(filtered)
        }
    }

    private fun fetchUsers(role: String) {
        val token = UserRepository.authToken ?: return
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getUsers(token, role)
                progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body() != null) {
                    val apiUsers = response.body()!!
                    val mappedUsers = apiUsers.map { profile ->
                        User(
                            name = profile.fullName,
                            email = profile.email,
                            details = profile.department ?: role.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                            type = if (role == "faculty") UserType.FACULTY else UserType.STUDENT,
                            isActive = profile.isActive,
                            examsCompleted = profile.examsCompleted,
                            examsPending = profile.examsPending
                        )
                    }

                    if (role == "faculty") {
                        facultyList.clear()
                        facultyList.addAll(mappedUsers)
                        if (isFacultyTabSelected) {
                            filterUsers(etSearch.text.toString())
                        }
                    } else {
                        studentList.clear()
                        studentList.addAll(mappedUsers)
                        if (!isFacultyTabSelected) {
                            filterUsers(etSearch.text.toString())
                        }
                    }
                    updateCounts()
                } else {
                    Toast.makeText(this@ManageUsersActivity, "Failed to fetch users", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ManageUsersActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateCounts() {
        if (isFacultyTabSelected) {
            tvTotalCount.text = facultyList.size.toString()
            tvActiveCount.text = facultyList.count { it.isActive }.toString()
        } else {
            tvTotalCount.text = studentList.size.toString()
            tvActiveCount.text = studentList.count { it.isActive }.toString()
        }
    }

    private fun updateTabs(facultyTab: TextView, studentsTab: TextView, isFacultySelected: Boolean) {
        etSearch.text.clear()
        if (isFacultySelected) {
            facultyTab.setBackgroundResource(R.drawable.tab_selected)
            facultyTab.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            studentsTab.setBackgroundResource(R.drawable.tab_unselected)
            studentsTab.setTextColor(ContextCompat.getColor(this, R.color.text_grey))
        } else {
            facultyTab.setBackgroundResource(R.drawable.tab_unselected)
            facultyTab.setTextColor(ContextCompat.getColor(this, R.color.text_grey))
            studentsTab.setBackgroundResource(R.drawable.tab_selected)
            studentsTab.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        }
    }

    private fun showAddUserBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val view = layoutInflater.inflate(R.layout.layout_add_user_bottom_sheet, null)
        
        val tvTitle = view.findViewById<TextView>(R.id.tv_dialog_title)
        val layoutFacultyFields = view.findViewById<LinearLayout>(R.id.layout_faculty_only_fields)
        val layoutStudentFields = view.findViewById<LinearLayout>(R.id.layout_student_only_fields)
        val btnClose = view.findViewById<ImageView>(R.id.btn_close)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btn_cancel)
        val btnAdd = view.findViewById<MaterialButton>(R.id.btn_add_user_submit)

        val etFullName = view.findViewById<EditText>(R.id.et_full_name)
        val etEmail = view.findViewById<EditText>(R.id.et_email)
        val etDepartment = view.findViewById<EditText>(R.id.et_department)
        val etDesignation = view.findViewById<EditText>(R.id.et_designation)
        val etQualification = view.findViewById<EditText>(R.id.et_qualification)
        val etExperience = view.findViewById<EditText>(R.id.et_experience)
        val etRollNumber = view.findViewById<EditText>(R.id.et_roll_number)
        val etSemester = view.findViewById<EditText>(R.id.et_semester)

        if (isFacultyTabSelected) {
            tvTitle.text = "Add Faculty"
            layoutFacultyFields.visibility = View.VISIBLE
            layoutStudentFields.visibility = View.GONE
        } else {
            tvTitle.text = "Add Student"
            layoutFacultyFields.visibility = View.GONE
            layoutStudentFields.visibility = View.VISIBLE
        }

        btnClose.setOnClickListener { dialog.dismiss() }
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnAdd.setOnClickListener { 
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val dept = etDepartment.text.toString().trim()
            val role = if (isFacultyTabSelected) "faculty" else "student"
            
            var designation: String? = null
            var qualification: String? = null
            var experience: Int? = null
            var rollNumber: String? = null
            var semester: Int? = null

            if (isFacultyTabSelected) {
                designation = etDesignation.text.toString().trim()
                qualification = etQualification.text.toString().trim()
                experience = etExperience.text.toString().trim().toIntOrNull()
                
                if (designation.isEmpty() || qualification.isEmpty() || experience == null) {
                    Toast.makeText(this, "Please fill designation, qualification and experience", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            } else {
                rollNumber = etRollNumber.text.toString().trim()
                semester = etSemester.text.toString().trim().toIntOrNull()
                
                if (rollNumber.isEmpty() || semester == null) {
                    Toast.makeText(this, "Please enter roll number and valid semester", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }
            
            if (name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = CreateUserRequest(
                fullName = name, 
                email = email, 
                role = role, 
                departmentCode = dept, 
                rollNumber = rollNumber,
                semester = semester,
                designation = designation,
                qualification = qualification,
                experienceYears = experience
            )
            createUserOnBackend(request, dialog)
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun createUserOnBackend(request: CreateUserRequest, dialog: BottomSheetDialog) {
        lifecycleScope.launch {
            try {
                val token = UserRepository.authToken
                if (token == null) {
                    Toast.makeText(this@ManageUsersActivity, "Not authenticated", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val response = RetrofitClient.apiService.createUser(token, request)
                if (response.isSuccessful) {
                    val msg = response.body()?.message ?: "User created successfully"
                    Toast.makeText(this@ManageUsersActivity, msg, Toast.LENGTH_SHORT).show()
                    
                    // Always refresh from server after creating a user
                    fetchUsers(if (isFacultyTabSelected) "faculty" else "student")
                    dialog.dismiss()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val userFriendlyMsg = parseErrorMessage(errorBody, response.code())
                    Toast.makeText(this@ManageUsersActivity, userFriendlyMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ManageUsersActivity, "Failed to connect: ${e.message}", Toast.LENGTH_SHORT).show()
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
                    if (details.contains("roll_number")) "A user with this Roll Number already exists."
                    else if (details.contains("email")) "A user with this Email Address already exists."
                    else "This user already exists in the system."
                }
                message.isNotEmpty() -> message
                details.isNotEmpty() -> details
                else -> "An unexpected error occurred (Code: $errorCode)"
            }
        } catch (e: Exception) {
            "Error: $errorCode"
        }
    }
}
