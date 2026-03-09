package com.simats.app_ai

data class User(
    var name: String,
    var email: String,
    var details: String,
    val type: UserType,
    var rollNumber: String = "",
    var isActive: Boolean = true,
    var examsCompleted: Int = 0,
    var examsPending: Int = 0,
    var password: String = if (type == UserType.STUDENT) "simats" else "fsimats"
)

enum class UserType {
    FACULTY, STUDENT
}
