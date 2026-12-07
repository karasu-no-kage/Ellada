package com.example

import com.example.data.ChronologyData
import com.example.data.CurriculumQuizGenerator
import com.example.data.DictionaryData
import com.example.data.TopicsAndHistoriographyData
import com.example.model.StudySection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumDataTest {

  @Test
  fun curriculumContainsAllSectionsFromPdf() {
    assertEquals(5, ChronologyData.mainPeriods.size)
    assertTrue(ChronologyData.events.size >= 40)
    assertEquals(11, TopicsAndHistoriographyData.historiographyConcepts.size)
    assertEquals(103, DictionaryData.terms.size)
    assertEquals(9, TopicsAndHistoriographyData.enumerationTopics.size)
  }

  @Test
  fun allStudyIdsAreUnique() {
    val allIds = ChronologyData.events.map { it.id } +
      TopicsAndHistoriographyData.historiographyConcepts.map { it.id } +
      DictionaryData.terms.map { it.id } +
      TopicsAndHistoriographyData.enumerationTopics.map { it.id }
    assertEquals(allIds.size, allIds.toSet().size)
  }

  @Test
  fun quizGeneratorProducesValidQuestionsForEverySection() {
    StudySection.entries.forEach { section ->
      val questions = CurriculumQuizGenerator.generateQuiz(sectionFilter = section, questionCount = 10, seed = 42)
      assertTrue("Expected questions for $section", questions.isNotEmpty())
      questions.forEach { q ->
        assertEquals(4, q.options.size)
        assertTrue(q.correctIndex in 0..3)
      }
    }
  }

  @Test
  fun timelineRoundHasFourDistinctYears() {
    val round = CurriculumQuizGenerator.generateTimelineRound(seed = 123)
    assertEquals(4, round.size)
    assertEquals(4, round.map { it.sortYearBce }.toSet().size)
  }
}
