package com.example.data

import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyDao
import com.example.data.local.StudyProgressEntity
import com.example.model.StudySection
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val dao: StudyDao) {

  val allProgress: Flow<List<StudyProgressEntity>> = dao.observeAllProgress()
  val recentAttempts: Flow<List<QuizAttemptEntity>> = dao.observeRecentAttempts()

  suspend fun toggleMastered(itemId: String, section: StudySection) {
    val existing = dao.getProgress(itemId)
    val updated = if (existing == null) {
      StudyProgressEntity(
        itemId = itemId,
        sectionId = section.id,
        isMastered = true,
      )
    } else {
      existing.copy(
        isMastered = !existing.isMastered,
        updatedAt = System.currentTimeMillis(),
      )
    }
    dao.upsertProgress(updated)
  }

  suspend fun setMastered(itemId: String, section: StudySection, mastered: Boolean) {
    val existing = dao.getProgress(itemId)
    val updated = (existing ?: StudyProgressEntity(itemId = itemId, sectionId = section.id)).copy(
      isMastered = mastered,
      timesCorrect = if (mastered) (existing?.timesCorrect ?: 0) + 1 else (existing?.timesCorrect ?: 0),
      timesWrong = if (!mastered) (existing?.timesWrong ?: 0) + 1 else (existing?.timesWrong ?: 0),
      updatedAt = System.currentTimeMillis(),
    )
    dao.upsertProgress(updated)
  }

  suspend fun toggleBookmark(itemId: String, section: StudySection) {
    val existing = dao.getProgress(itemId)
    val updated = if (existing == null) {
      StudyProgressEntity(
        itemId = itemId,
        sectionId = section.id,
        isBookmarked = true,
      )
    } else {
      existing.copy(
        isBookmarked = !existing.isBookmarked,
        updatedAt = System.currentTimeMillis(),
      )
    }
    dao.upsertProgress(updated)
  }

  suspend fun recordQuizAnswer(itemId: String, section: StudySection, isCorrect: Boolean) {
    val existing = dao.getProgress(itemId)
    val updated = (existing ?: StudyProgressEntity(itemId = itemId, sectionId = section.id)).copy(
      timesCorrect = (existing?.timesCorrect ?: 0) + if (isCorrect) 1 else 0,
      timesWrong = (existing?.timesWrong ?: 0) + if (!isCorrect) 1 else 0,
      isMastered = if (isCorrect && (existing?.timesCorrect ?: 0) >= 1) true else (existing?.isMastered ?: false),
      updatedAt = System.currentTimeMillis(),
    )
    dao.upsertProgress(updated)
  }

  suspend fun saveQuizAttempt(modeLabel: String, score: Int, total: Int) {
    dao.insertAttempt(
      QuizAttemptEntity(
        modeLabel = modeLabel,
        score = score,
        total = total,
      )
    )
  }

  suspend fun resetAllProgress() {
    dao.clearProgress()
  }
}
