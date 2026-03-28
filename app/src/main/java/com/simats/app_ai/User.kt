package com.simats.app_ai

import java.io.Serializable

data class User(
    var name: String,
    var email: String,
    var details: String,
    val type: UserType,
    var rollNumber: String = "",
    var facultyId: String = "",
    var isActive: Boolean = true,
    var examsCompleted: Int = 0,
    var examsPending: Int = 0,
    var courseCount: Int = 0,
    var password: String = if (type == UserType.STUDENT) "simats" else "fsimats"
) : Serializable

enum class UserType {
    FACULTY, STUDENT
}
