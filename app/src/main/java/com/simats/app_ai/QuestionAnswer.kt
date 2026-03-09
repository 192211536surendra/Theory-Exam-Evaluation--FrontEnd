package com.simats.app_ai

data class QuestionAnswer(
    val questionNumber: Int,
    val numOptions: Int,
    var selectedOption: Int = -1 // -1 means none selected, 0 for A, 1 for B, etc.
)