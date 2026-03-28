package com.simats.app_ai

import org.junit.Assert.assertEquals
import org.junit.Test

class ResultCalculationTest {

    @Test
    fun testPercentageCalculation() {
        val marks = 19.5
        val totalMarks = 25.0
        val percentage = (marks / totalMarks * 100)
        assertEquals(78.0, percentage, 0.01)
        assertEquals(78, percentage.toInt())
    }

    @Test
    fun testPassFailLogic() {
        val totalMarks = 25.0
        
        // 19.5 / 25 = 78% (Pass)
        val score1 = 19.5
        val percentage1 = (score1 / totalMarks * 100)
        val isPassed1 = percentage1 >= 50.0
        assertEquals(true, isPassed1)
        
        // 12.0 / 25 = 48% (Fail)
        val score2 = 12.0
        val percentage2 = (score2 / totalMarks * 100)
        val isPassed2 = percentage2 >= 50.0
        assertEquals(false, isPassed2)
    }
    
    @Test
    fun testStandardDefaultBackwardsCompatibility() {
        // Ensuring if it was 100, it still works
        val marks = 19.5
        val totalMarks = 100
        val percentage = (marks / totalMarks * 100)
        assertEquals(19.5, percentage, 0.01)
        assertEquals(19, percentage.toInt())
    }
}
