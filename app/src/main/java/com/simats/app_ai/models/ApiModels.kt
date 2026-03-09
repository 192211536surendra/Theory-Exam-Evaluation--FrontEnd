package com.simats.app_ai.models

import com.google.gson.annotations.SerializedName

data class MessageResponse(
    @SerializedName("message") val message: String
)

data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String,
    @SerializedName("role") val role: String,
    @SerializedName("first_login") val isFirstLogin: Boolean
)

data class UserResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name", alternate = ["name"]) val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("department") val department: String?,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("roll_number", alternate = ["roll_no", "student_roll", "rollNumber"]) val rollNumber: String?,
    @SerializedName("faculty_id") val facultyId: String?,
    @SerializedName("semester") val semester: String?,
    @SerializedName("cgpa") val cgpa: Double?,
    @SerializedName("student_rank", alternate = ["rank"]) val studentRank: Int?,
    @SerializedName("designation") val designation: String?,
    @SerializedName("experience_years") val experienceYears: Int?,
    @SerializedName("qualification") val qualification: String?,
    @SerializedName("exams_completed", alternate = ["completed_exams", "examsCompleted"]) val examsCompleted: Int = 0,
    @SerializedName("exams_pending", alternate = ["pending_exams", "examsPending"]) val examsPending: Int = 0
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class CreateUserRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("department_code") val departmentCode: String,
    @SerializedName("roll_number") val rollNumber: String? = null,
    @SerializedName("semester") val semester: Int? = null,
    @SerializedName("cgpa") val cgpa: Double? = null,
    @SerializedName("designation") val designation: String? = null,
    @SerializedName("experience_years") val experienceYears: Int? = null,
    @SerializedName("qualification") val qualification: String? = null
)

// --- Unified Faculty Exam Models ---
data class CreateExamRequest(
    @SerializedName("exam_name") val exam_name: String,
    @SerializedName("exam_type") val exam_type: String,
    @SerializedName("total_questions") val total_questions: Int? = null,
    @SerializedName("options_per_question") val options_per_question: Int? = null,
    @SerializedName("marks_per_question") val marksPerQuestion: Int? = null,
    @SerializedName("subject_code") val subject_code: String? = null,
    @SerializedName("total_marks") val total_marks: Int? = null
)

data class CreateExamResponse(
    @SerializedName("message") val message: String,
    @SerializedName("exam_id") val exam_id: Int,
    @SerializedName("type") val type: String?
)

data class ExamModel(
    @SerializedName("exam_id", alternate = ["examId", "id"]) val id: Int,
    @SerializedName("exam_name", alternate = ["examName", "exam_title"]) val examName: String,
    @SerializedName("type") val type: String? = "THEORY",
    @SerializedName("course_code", alternate = ["courseCode", "subject_code"]) val courseCode: String? = null,
    @SerializedName("created_at", alternate = ["createdAt", "date"]) val createdAt: String? = null,
    @SerializedName("status") val status: String? = "Upcoming",
    @SerializedName("total_marks", alternate = ["totalMarks", "max_score"]) val totalMarks: Int? = null,
    @SerializedName("subject_code", alternate = ["subjectCode", "course_code"]) val subjectCode: String? = null
)

// --- OMR Models ---
data class CreateOMRExamRequest(
    @SerializedName("exam_name") val examName: String,
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("options_per_question") val optionsPerQuestion: Int,
    @SerializedName("marks_per_question") val marks_per_question: Int
)

data class CreateOMRExamResponse(
    @SerializedName("message") val message: String,
    @SerializedName("exam_id") val examId: Int
)

data class CreateTheoryExamRequest(
    @SerializedName("exam_name") val examName: String,
    @SerializedName("subject_code") val subjectCode: String,
    @SerializedName("total_marks") val totalMarks: Int
)

data class CreateTheoryExamResponse(
    @SerializedName("message") val message: String,
    @SerializedName("exam_id") val examId: Int
)

data class TheoryExamResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("exam_title") val examTitle: String,
    @SerializedName("subject_code") val subjectCode: String,
    @SerializedName("total_marks") val totalMarks: Int,
    @SerializedName("created_at") val createdAt: String?
)

// --- Admin Models ---
data class AdminDashboardResponse(
    @SerializedName("total_faculty") val totalFaculty: Int,
    @SerializedName("total_students") val totalStudents: Int,
    @SerializedName("total_departments") val totalDepartments: Int,
    @SerializedName("active_users") val activeUsers: Int
)

data class CreateDepartmentRequest(
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("head") val head: String,
    @SerializedName("facultyCount") val facultyCount: Int,
    @SerializedName("studentCount") val studentCount: Int,
    @SerializedName("courseCount") val courseCount: Int
)

data class DepartmentResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("head") val head: String?,
    @SerializedName("facultyCount") val facultyCount: Int,
    @SerializedName("studentCount") val studentCount: Int,
    @SerializedName("courseCount") val courseCount: Int
)

// --- Student Models ---
data class StudentDashboardResponse(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("roll_number") val rollNumber: String,
    @SerializedName("department") val department: String,
    @SerializedName("semester") val semester: Int,
    @SerializedName("cgpa") val cgpa: Double,
    @SerializedName("rank") val rank: Int,
    @SerializedName("attendance") val attendance: Double,
    @SerializedName("exams_completed") val examsCompleted: Int,
    @SerializedName("exams_pending") val examsPending: Int,
    @SerializedName("recent_results") val recentResults: List<RecentResult>
)

data class RecentResult(
    @SerializedName("exam_name") val examName: String,
    @SerializedName("subject") val subject: String,
    @SerializedName("score") val score: Double,
    @SerializedName("grade") val grade: String,
    @SerializedName("date") val date: String
)

data class StudentTheoryResultDetail(
    @SerializedName("exam_name", alternate = ["examName", "exam_title"]) val examName: String,
    @SerializedName("subject", alternate = ["subject_code", "course_code"]) val subject: String,
    @SerializedName("max_score", alternate = ["total_marks"]) val totalMarks: Int,
    @SerializedName("total_score", alternate = ["obtained_marks"]) val obtainedMarks: Double,
    @SerializedName("grade", alternate = ["result_grade"]) val grade: String,
    @SerializedName("overall_comment", alternate = ["feedback", "ai_feedback", "aiFeedback", "comment"]) val feedback: String?,
    @SerializedName("answers", alternate = ["question_results", "results", "questions"]) val answers: List<TheoryAnswerDetail>?
)

data class TheoryAnswerDetail(
    @SerializedName("question_number", alternate = ["q_no", "question_no"]) val questionNumber: Int,
    @SerializedName("marks", alternate = ["score", "obtained_marks"]) val marks: Double,
    @SerializedName("feedback", alternate = ["comment", "ai_feedback", "aiFeedback"]) val feedback: String
)

data class StudentMyResultsResponse(
    @SerializedName("exam_id", alternate = ["examId", "id"]) val examId: Int,
    @SerializedName("exam_name", alternate = ["examName", "exam_title"]) val examName: String,
    @SerializedName("percent", alternate = ["percentage", "score_percent"]) val percent: Double?,
    @SerializedName("overall_comment", alternate = ["aiFeedback", "feedback", "comment"]) val aiFeedback: String?,
    @SerializedName("performance", alternate = ["performance_level"]) val performance: String?,
    @SerializedName("created_at", alternate = ["createdAt", "date"]) val createdAt: String?
)

data class StudentAnalyticsResponse(
    @SerializedName("average") val average: Double,
    @SerializedName("highest") val highest: Double,
    @SerializedName("lowest") val lowest: Double,
    @SerializedName("performance") val performance: String
)

// --- Evaluation Models ---
data class EvaluateTheoryResponse(
    @SerializedName("message") val message: String,
    @SerializedName("evaluated_successfully") val evaluatedSuccessfully: Int,
    @SerializedName("failed") val failed: Int
)

data class TheoryResultsResponse(
    @SerializedName("exam_id") val examId: Int,
    @SerializedName("results") val results: List<TheoryResultItem>
)

data class TheoryResultItem(
    @SerializedName("student_id") val studentId: Int,
    @SerializedName("student_name") val studentName: String,
    @SerializedName("roll_number") val rollNumber: String,
    @SerializedName("marks") val marks: Double,
    @SerializedName("grade") val grade: String
)

data class UploadAnswerKeyRequest(
    @SerializedName("exam_id") val examId: Int,
    @SerializedName("answers") val answers: Map<String, String>
)

data class UploadOMRSheetsResponse(
    @SerializedName("message") val message: String,
    @SerializedName("uploaded_count") val uploadedCount: Int
)

data class EvaluateOMRRequest(
    @SerializedName("exam_id") val examId: Int
)

data class EvaluateOMRResponse(
    @SerializedName("message") val message: String,
    @SerializedName("processed_count") val processedCount: Int
)

data class OMRResultsResponse(
    @SerializedName("total_students") val totalStudents: Int,
    @SerializedName("pass_count") val passCount: Int,
    @SerializedName("fail_count") val failCount: Int,
    @SerializedName("average_score") val averageScore: Double,
    @SerializedName("results") val results: List<OMRResultItem>
)

data class OMRResultItem(
    @SerializedName("student_roll") val studentRoll: String,
    @SerializedName("score") val score: Double,
    @SerializedName("grade") val grade: String,
    @SerializedName("percentage") val percentage: Double
)
