package com.simats.app_ai

import java.io.Serializable

data class Department(
    val id: Int? = null,
    val name: String,
    val code: String,
    val head: String,
    val facultyCount: Int,
    val studentCount: Int,
    val courseCount: Int
) : Serializable