package com.example

import com.example.sql.SqlCurriculum
import com.example.sql.SqlLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculumHasAllFourLevelsAndSixteenLessons() {
        assertEquals(16, SqlCurriculum.allLessons.size)
        assertEquals(16, SqlCurriculum.allLessons.map { it.id }.toSet().size)
        SqlLevel.entries.forEach { level ->
            val count = SqlCurriculum.allLessons.count { it.level == level }
            assertEquals("Level $level should have 4 lessons", 4, count)
        }
    }

    @Test
    fun allLessonsHaveValidQuizzesAndExercises() {
        SqlCurriculum.allLessons.forEach { lesson ->
            assertTrue(lesson.sections.isNotEmpty())
            assertTrue(lesson.examples.isNotEmpty())
            assertTrue(lesson.exercise.prompt.isNotBlank())
            assertTrue(lesson.exercise.solutionQuery.isNotBlank())
            assertTrue(lesson.quiz.correctIndex in lesson.quiz.options.indices)
        }
    }
}
