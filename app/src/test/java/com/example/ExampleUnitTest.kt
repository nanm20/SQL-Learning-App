package com.example

import com.example.sql.ChallengeDifficulty
import com.example.sql.SqlChallengesCatalog
import com.example.sql.SqlCurriculum
import com.example.sql.SqlLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculumHasAllFourLevelsAndTwentyLessons() {
        assertEquals(20, SqlCurriculum.allLessons.size)
        assertEquals(20, SqlCurriculum.allLessons.map { it.id }.toSet().size)
        SqlLevel.entries.forEach { level ->
            val count = SqlCurriculum.allLessons.count { it.level == level }
            assertEquals("Level $level should have 5 lessons", 5, count)
        }
    }

    @Test
    fun allLessonsHaveValidMultiQuizzesAndExercises() {
        SqlCurriculum.allLessons.forEach { lesson ->
            assertTrue(lesson.sections.isNotEmpty())
            assertTrue(lesson.examples.isNotEmpty())
            assertTrue(lesson.exercise.prompt.isNotBlank())
            assertTrue(lesson.exercise.solutionQuery.isNotBlank())
            assertEquals(3, lesson.quizzes.size)
            lesson.quizzes.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
            }
        }
    }

    @Test
    fun businessChallengesCoverAllDifficultyTiers() {
        assertEquals(6, SqlChallengesCatalog.challenges.size)
        ChallengeDifficulty.entries.forEach { diff ->
            assertEquals(2, SqlChallengesCatalog.challenges.count { it.difficulty == diff })
        }
    }
}
