package com.simats.app_ai.remote

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("admin/login")
    suspend fun adminLogin(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("admin/dashboard")
    suspend fun getDashboard(
        @Header("Authorization") token: String
    ): Response<DashboardResponse>

    @POST("admin/create_user")
    suspend fun createUser(
        @Header("Authorization") token: String,
        @Body request: CreateUserRequest
    ): Response<ApiResponse>

    @GET("admin/users")
    suspend fun getUsers(
        @Header("Authorization") token: String,
        @Query("role") role: String
    ): Response<List<UserResponse>>
}