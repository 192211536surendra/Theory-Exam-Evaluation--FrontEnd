package com.simats.app_ai.remote

import com.simats.app_ai.models.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- Authentication ---
    @POST("admin/login")
    suspend fun adminLogin(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("student/login")
    suspend fun studentLogin(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("faculty/login")
    suspend fun facultyLogin(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("change_password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body passwordData: Map<String, String>
    ): Response<MessageResponse>

    // --- Admin Profile & Dashboard ---
    @GET("profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<UserResponse>

    @GET("admin/dashboard")
    suspend fun getAdminDashboard(@Header("Authorization") token: String): Response<AdminDashboardResponse>

    @GET("admin/dashboard_stats")
    suspend fun getAdminDashboardStats(@Header("Authorization") token: String): Response<AdminDashboardResponse>

    // --- Admin User Management ---
    @POST("admin/create_user")
    suspend fun createUser(
        @Header("Authorization") token: String,
        @Body user: CreateUserRequest
    ): Response<MessageResponse>

    @GET("admin/users")
    suspend fun getUsers(
        @Header("Authorization") token: String,
        @Query("role") role: String
    ): Response<List<UserResponse>>

    @PUT("admin/toggle_user_status/{user_id}")
    suspend fun toggleUserStatus(
        @Header("Authorization") token: String,
        @Path("user_id") userId: Int
    ): Response<MessageResponse>

    @DELETE("admin/delete_user/{user_id}")
    suspend fun deleteUser(
        @Header("Authorization") token: String,
        @Path("user_id") userId: Int
    ): Response<MessageResponse>

    // --- Admin Department Management ---
    @GET("admin/departments")
    suspend fun getDepartments(@Header("Authorization") token: String): Response<List<DepartmentResponse>>

    @POST("admin/create_department")
    suspend fun createDepartment(
        @Header("Authorization") token: String,
        @Body department: CreateDepartmentRequest
    ): Response<MessageResponse>

    @PUT("admin/update_department/{dept_id}")
    suspend fun updateDepartment(
        @Header("Authorization") token: String,
        @Path("dept_id") deptId: Int,
        @Body department: CreateDepartmentRequest
    ): Response<MessageResponse>

    @DELETE("admin/delete_department/{dept_id}")
    suspend fun deleteDepartment(
        @Header("Authorization") token: String,
        @Path("dept_id") deptId: Int
    ): Response<MessageResponse>

    // --- Student Dashboard & Results ---
    @GET("student/dashboard")
    suspend fun getStudentDashboard(@Header("Authorization") token: String): Response<StudentDashboardResponse>

    @GET("student/my_results")
    suspend fun getStudentMyResults(@Header("Authorization") token: String): Response<List<StudentMyResultsResponse>>

    @GET("student/performance_analytics")
    suspend fun getStudentAnalytics(@Header("Authorization") token: String): Response<StudentAnalyticsResponse>

    @GET("student/exams")
    suspend fun getStudentExams(@Header("Authorization") token: String): Response<StudentExamsWrapper>

    @GET("student/theory_result/{exam_id}")
    suspend fun getStudentTheoryResult(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int
    ): Response<StudentTheoryResultDetail>

    // --- Faculty General Exam Management ---
    @GET("faculty/exams")
    suspend fun getFacultyExams(@Header("Authorization") token: String): Response<List<ExamModel>>

    @GET("faculty/exam/{exam_id}")
    suspend fun getExamDetails(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int
    ): Response<ExamModel>

    @POST("faculty/create_exam")
    suspend fun createExam(
        @Header("Authorization") token: String,
        @Body request: CreateExamRequest
    ): Response<CreateExamResponse>

    @PUT("faculty/update_exam/{exam_id}")
    suspend fun updateExam(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int,
        @Body request: CreateExamRequest
    ): Response<MessageResponse>

    @DELETE("faculty/delete_exam/{exam_id}")
    suspend fun deleteExam(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int
    ): Response<MessageResponse>

    // --- Faculty Theory Exam Management ---
    @POST("faculty/create_theory_exam")
    suspend fun createTheoryExam(
        @Header("Authorization") token: String,
        @Body exam: CreateTheoryExamRequest
    ): Response<CreateTheoryExamResponse>

    @GET("faculty/theory_exams")
    suspend fun getTheoryExams(@Header("Authorization") token: String): Response<List<TheoryExamResponse>>

    @Multipart
    @POST("faculty/upload_theory_files/{exam_id}")
    suspend fun uploadTheoryFiles(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int,
        @Part answerKey: MultipartBody.Part?,
        @Part questionPaper: MultipartBody.Part?
    ): Response<MessageResponse>

    @Multipart
    @POST("faculty/upload_theory_sheets/{exam_id}")
    suspend fun uploadTheorySheets(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int,
        @Part files: List<MultipartBody.Part>
    ): Response<MessageResponse>

    @Multipart
    @POST("faculty/evaluate_theory_combined")
    suspend fun evaluateTheoryBulk(
        @Header("Authorization") token: String,
        @Part("exam_id") examId: RequestBody,
        @Part qpPdf: MultipartBody.Part?,
        @Part maPdf: MultipartBody.Part,
        @Part studentPdfs: List<MultipartBody.Part>
    ): Response<EvaluateTheoryResponse>

    @GET("faculty/theory_results/{exam_id}")
    suspend fun getTheoryResults(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int
    ): Response<TheoryResultsResponse>

    @DELETE("faculty/delete_theory_result/{exam_id}/{roll}")
    suspend fun deleteTheoryResult(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int,
        @Path("roll") roll: String
    ): Response<ResponseBody>

    // --- Faculty OMR Exam Management ---
    @POST("faculty/create_omr_exam")
    suspend fun createOMRExam(
        @Header("Authorization") token: String,
        @Body exam: CreateOMRExamRequest
    ): Response<CreateOMRExamResponse>

    @POST("faculty/upload_answer_key")
    suspend fun uploadAnswerKey(
        @Header("Authorization") token: String,
        @Body answerKey: UploadAnswerKeyRequest
    ): Response<MessageResponse>

    @Multipart
    @POST("faculty/upload_omr_sheets")
    suspend fun uploadOMRSheets(
        @Header("Authorization") token: String,
        @Part("exam_id") examId: RequestBody,
        @Part sheets: List<MultipartBody.Part>
    ): Response<UploadOMRSheetsResponse>

    @POST("faculty/evaluate_omr")
    suspend fun evaluateOMR(
        @Header("Authorization") token: String,
        @Body request: EvaluateOMRRequest
    ): Response<EvaluateOMRResponse>

    @GET("faculty/omr_results/{exam_id}")
    suspend fun getOMRResults(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int
    ): Response<OMRResultsResponse>

    @DELETE("faculty/delete_omr_result/{exam_id}/{roll}")
    suspend fun deleteOmrResult(
        @Header("Authorization") token: String,
        @Path("exam_id") examId: Int,
        @Path("roll") roll: String
    ): Response<ResponseBody>
}
