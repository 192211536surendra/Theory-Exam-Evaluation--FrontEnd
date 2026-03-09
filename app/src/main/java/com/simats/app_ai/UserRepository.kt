package com.simats.app_ai

object UserRepository {
    // These lists will be populated from the backend
    val facultyList = mutableListOf<User>()
    val studentList = mutableListOf<User>()

    var currentUser: User? = null
    var authToken: String? = null

    fun clearData() {
        facultyList.clear()
        studentList.clear()
        currentUser = null
        authToken = null
    }

    fun findUser(email: String, userType: UserType): User? {
        return if (userType == UserType.STUDENT) {
            studentList.find { it.email == email }
        } else {
            facultyList.find { it.email == email }
        }
    }
}
