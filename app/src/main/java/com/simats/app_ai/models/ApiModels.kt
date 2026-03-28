package com.simats.app_ai.models

import com.google.gson.JsonElement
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
    @SerializedName("exams_completed", alternate = ["completed_exams", "examsCompleted", "total_exams"]) val examsCompleted: Int = 0,
    @SerializedName("exams_pending", alternate = ["pending_exams", "examsPending", "active_exams"]) val examsPending: Int = 0,
    @SerializedName("course_count", alternate = ["courseCount", "total_courses"]) val courseCount: Int = 0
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
    @SerializedName("faculty_id") val facultyId: String? = null,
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
    @SerializedName("exam_name", alternate = ["examName", "exam_title", "name"]) val examName: String,
    @SerializedName("type") val type: String? = "THEORY",
    @SerializedName("course_code", alternate = ["courseCode", "subject_code", "subjectCode"]) val courseCode: String? = null,
    @SerializedName("created_at", alternate = ["createdAt", "date"]) val createdAt: String? = null,
    @SerializedName("status") val status: String? = "Upcoming",
    @SerializedName("total_marks", alternate = [
        "totalMarks", "max_score", "max_marks", "exam_total", "marks", 
        "total_score", "exam_marks", "exam_marks_total", "full_marks", 
        "total_points", "total_marks_theory"
    ]) val totalMarks: Double? = null
) {
    val subjectCode: String? get() = courseCode
}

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
    @SerializedName("faculty_count", alternate = ["facultyCount"]) val facultyCount: Int,
    @SerializedName("student_count", alternate = ["studentCount"]) val studentCount: Int,
    @SerializedName("course_count", alternate = ["courseCount"]) val courseCount: Int
)

data class DepartmentResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("head") val head: String?,
    @SerializedName("faculty_count", alternate = ["facultyCount", "total_faculty"]) val facultyCount: Int,
    @SerializedName("student_count", alternate = ["studentCount", "total_students"]) val studentCount: Int,
    @SerializedName("course_count", alternate = ["courseCount", "total_courses"]) val courseCount: Int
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
    @SerializedName("exam_name", alternate = ["examName", "exam_title", "title"]) val examName: String? = null,
    @SerializedName("subject", alternate = ["subject_code", "course_code", "subject_name"]) val subject: String? = null,
    @SerializedName("student_name", alternate = ["studentName", "name"]) val studentName: String? = null,
    @SerializedName("student_roll", alternate = ["studentRoll", "roll_number", "roll"]) val studentRoll: String? = null,
    @SerializedName("score", alternate = ["obtained_marks", "marks", "total_score", "marks_obtained", "marksObtained", "obtainedMarks"]) val obtainedMarks: Double? = null,
    @SerializedName("total_marks", alternate = ["max_score", "totalMarks", "max_marks", "exam_total", "exam_marks", "full_marks"]) val totalMarks: Double? = null,
    @SerializedName("grade", alternate = ["result_grade", "final_grade"]) val grade: String? = null,
    @SerializedName("overall_comment", alternate = ["comment", "feedback", "ai_feedback", "aiFeedback", "overall_feedback"]) val feedback: String? = null,
    @SerializedName("analysis", alternate = ["per_question", "results_per_question", "answers", "questions", "answer_details", "theory_answers", "perQuestion", "results", "question_wise_marks", "detailed_results", "evaluation", "data"]) val answers: List<TheoryAnswerDetail>? = null,
    @SerializedName("rank", alternate = ["student_rank", "overall_rank"]) val rank: String? = null,
    @SerializedName("percentile", alternate = ["student_percentile"]) val percentile: String? = null,
    @SerializedName("date", alternate = ["created_at", "exam_date", "createdAt"]) val date: String? = null,
    @SerializedName("percent", alternate = ["percentage", "score_percent", "obtained_percent", "score_percentage"]) val percentage: Double? = null,
    @SerializedName("result_json") val resultJson: JsonElement? = null
)

data class ResultJsonData(
    @SerializedName("analysis", alternate = ["results_per_question", "per_question", "answers", "questions", "question_results", "perQuestion", "results"]) val perQuestion: List<TheoryAnswerDetail>? = null,
    @SerializedName("overall_comment", alternate = ["comment", "feedback", "overall_feedback"]) val overallComment: String? = null,
    @SerializedName("score", alternate = ["total_score", "obtained_marks", "marks"]) val totalScore: Double? = null,
    @SerializedName("max_score", alternate = ["total_marks"]) val maxScore: Double? = null,
    @SerializedName("percent", alternate = ["percentage"]) val percent: Double? = null
)

data class TheoryAnswerDetail(
    @SerializedName("question_number", alternate = ["q_no", "question_no", "number", "questionNo"]) val questionNumber: Int? = null,
    @SerializedName("score", alternate = ["marks", "obtained_marks", "points", "marks_obtained"]) val marks: Double? = null,
    @SerializedName("max_score", alternate = ["max_marks", "total_marks", "full_marks"]) val maxScore: Double? = null,
    @SerializedName("comment", alternate = ["feedback", "ai_feedback", "aiFeedback", "feedback_text", "ai_comment", "question_feedback", "evaluation_feedback", "ai_feedback_text", "aiComment"]) val feedback: String? = null,
    @SerializedName("question_text", alternate = ["question", "text", "q_text", "questionTitle"]) val questionText: String? = null,
    @SerializedName("student_answer", alternate = ["answer", "studentAnswer", "response"]) val studentAnswer: String? = null,
    @SerializedName("answer_key", alternate = ["correct_answer", "model_answer", "answerKey"]) val answerKey: String? = null
)

data class StudentMyResultsResponse(
    @SerializedName("exam_id", alternate = ["examId", "id"]) val examId: Int,
    @SerializedName("exam_name", alternate = ["examName", "exam_title"]) val examName: String,
    @SerializedName("percent", alternate = ["percentage", "score_percent", "percent_score", "score_percentage"]) val percent: Double?,
    @SerializedName("marks", alternate = ["obtained_marks", "score", "total_score", "marks_obtained", "obtainedMarks"]) var obtainedMarks: Double? = null,
    @SerializedName("total_marks", alternate = [
        "totalMarks", "max_score", "max_marks", "exam_total", "full_marks", "exam_marks"
    ]) var totalMarks: Double? = null,
    @SerializedName("overall_comment", alternate = ["aiFeedback", "feedback", "comment"]) val aiFeedback: String?,
    @SerializedName("performance", alternate = ["performance_level"]) val performance: String?,
    @SerializedName("created_at", alternate = ["createdAt", "date"]) val createdAt: String?
)

data class StudentExamsWrapper(
    @SerializedName("exams", alternate = ["data", "all_exams"]) val theoryExams: List<ExamModel>? = null,
    @SerializedName("omr_exams") val omrExams: List<ExamModel>? = null
) {
    val allExams: List<ExamModel> get() = (theoryExams ?: emptyList()) + (omrExams ?: emptyList())
}

data class StudentAnalyticsResponse(
    @SerializedName("average") val average: Double,
    @SerializedName("highest") val highest: Double,
    @SerializedName("lowest") val lowest: Double,
    @SerializedName("performance") val performance: String,
    @SerializedName("month") val month: AnalyticsDetail? = null,
    @SerializedName("semester") val semester: AnalyticsDetail? = null,
    @SerializedName("year") val year: AnalyticsDetail? = null,
    @SerializedName("trend") val trend: List<TrendItem>? = null
)

data class AnalyticsDetail(
    @SerializedName("average") val average: Double,
    @SerializedName("highest") val highest: Double,
    @SerializedName("lowest") val lowest: Double
)

data class TrendItem(
    @SerializedName("month") val month: Int,
    @SerializedName("percent") val percent: Double
)

// --- Evaluation Models ---
data class EvaluateTheoryResponse(
    @SerializedName("message") val message: String,
    @SerializedName("evaluated_successfully") val evaluatedSuccessfully: Int,
    @SerializedName("failed") val failed: Int
)

data class TheoryResultsResponse(
    @SerializedName("exam_id") val examId: Int?,
    @SerializedName("total_students", alternate = ["totalStudents"]) val totalStudents: Int? = null,
    @SerializedName("pass_count", alternate = ["passCount"]) val passCount: Int? = null,
    @SerializedName("fail_count", alternate = ["failCount"]) val failCount: Int? = null,
    @SerializedName("average_score", alternate = ["averageScore", "avg_score"]) val averageScore: Double? = null,
    @SerializedName("total_marks", alternate = [
        "totalMarks", "max_score", "max_marks", "exam_total", "marks", 
        "total_score", "exam_marks", "exam_marks_total", "full_marks", 
        "total_points", "total_marks_theory"
    ]) val totalMarks: Double? = null,
    @SerializedName("results") val results: List<TheoryResultItem>?
)

data class TheoryResultItem(
    @SerializedName("student_id") val studentId: Int?,
    @SerializedName("student_name", alternate = ["name", "full_name", "studentName"]) val studentName: String?,
    @SerializedName("roll_number", alternate = ["roll_no", "student_roll", "rollNumber"]) val rollNumber: String?,
    @SerializedName("marks", alternate = ["total_score", "score", "obtained_marks", "obtainedMarks"]) val marks: Double?,
    @SerializedName("max_marks", alternate = ["max_score", "maxMarks"]) val maxMarks: Double?,
    @SerializedName("percentage", alternate = ["percent"]) val percentage: Double?,
    @SerializedName("grade", alternate = ["result_grade"]) val grade: String?,
    @SerializedName("status") val status: String?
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
    @SerializedName("total_students", alternate = ["totalStudents"]) val totalStudents: Int?,
    @SerializedName("pass_count", alternate = ["passCount", "passed_count"]) val passCount: Int?,
    @SerializedName("fail_count", alternate = ["failCount", "failed_count"]) val failCount: Int?,
    @SerializedName("average_score", alternate = ["averageScore", "avg_score"]) val averageScore: Double?,
    @SerializedName("results") val results: List<OMRResultItem>?
)

data class OMRResultItem(
    @SerializedName("student_name", alternate = ["name", "full_name", "studentName", "fullName"]) val studentName: String?,
    @SerializedName("student_roll", alternate = ["roll_no", "rollNumber", "roll", "roll_number", "studentRoll"]) val studentRoll: String?,
    @SerializedName("score", alternate = ["marks", "total_score", "obtained_marks"]) val score: Double?,
    @SerializedName("grade", alternate = ["result_grade"]) val grade: String?,
    @SerializedName("percentage", alternate = ["percent", "score_percent"]) val percentage: Double?
)
