package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChronologyData
import com.example.data.CurriculumQuizGenerator
import com.example.data.DictionaryData
import com.example.data.StudyRepository
import com.example.data.TopicsAndHistoriographyData
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyDatabase
import com.example.data.local.StudyProgressEntity
import com.example.model.ChronologyEvent
import com.example.model.EraFilter
import com.example.model.FlashcardItem
import com.example.model.QuizQuestion
import com.example.model.StudySection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
  HOME("Обзор"),
  TIMELINE("Хронология"),
  REFERENCE("Справочник"),
  PRACTICE("Тренажёр"),
}

enum class ReferenceSubTab(val label: String) {
  DICTIONARY("Словарь"),
  HISTORIOGRAPHY("Историография"),
  ENUMERATIONS("Перечисления"),
}

enum class PracticeMode {
  HUB,
  FLASHCARDS,
  QUIZ,
  TIMELINE_ORDER,
  ENUM_DRILL,
}

data class FlashcardSessionState(
  val sectionFilter: StudySection? = null,
  val onlyBookmarks: Boolean = false,
  val onlyUnmastered: Boolean = false,
  val cards: List<FlashcardItem> = emptyList(),
  val currentIndex: Int = 0,
  val isFlipped: Boolean = false,
  val sessionKnownCount: Int = 0,
  val sessionReviewCount: Int = 0,
  val isFinished: Boolean = false,
)

data class QuizSessionState(
  val sectionFilter: StudySection? = null,
  val modeTitle: String = "Смешанный тест",
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val correctCount: Int = 0,
  val isFinished: Boolean = false,
)

data class TimelineDrillState(
  val events: List<ChronologyEvent> = emptyList(),
  val userOrderIds: List<String> = emptyList(),
  val isChecked: Boolean = false,
  val isCorrectOrder: Boolean = false,
  val roundsPlayed: Int = 0,
  val roundsWon: Int = 0,
)

data class StudyUiState(
  val currentTab: AppTab = AppTab.HOME,
  val referenceSubTab: ReferenceSubTab = ReferenceSubTab.DICTIONARY,
  val selectedEra: EraFilter = EraFilter.ALL,
  val chronologyQuery: String = "",
  val showPeriodsOverview: Boolean = true,
  val dictionaryQuery: String = "",
  val dictionaryBookmarksOnly: Boolean = false,
  val dictionaryUnmasteredOnly: Boolean = false,
  val enumerationRevealQuizMode: Boolean = false,
  val practiceMode: PracticeMode = PracticeMode.HUB,
  val flashcardSession: FlashcardSessionState = FlashcardSessionState(),
  val quizSession: QuizSessionState = QuizSessionState(),
  val timelineDrill: TimelineDrillState = TimelineDrillState(),
  val selectedEnumTopicId: String = TopicsAndHistoriographyData.enumerationTopics.first().id,
  val progressById: Map<String, StudyProgressEntity> = emptyMap(),
  val recentAttempts: List<QuizAttemptEntity> = emptyList(),
) {
  val masteredIds: Set<String>
    get() = progressById.filterValues { it.isMastered }.keys

  val bookmarkedIds: Set<String>
    get() = progressById.filterValues { it.isBookmarked }.keys

  val totalStudyItems: Int
    get() = ChronologyData.events.size +
      TopicsAndHistoriographyData.historiographyConcepts.size +
      DictionaryData.terms.size +
      TopicsAndHistoriographyData.enumerationTopics.size

  val masteredCount: Int
    get() = masteredIds.size

  val masteryPercent: Int
    get() = if (totalStudyItems == 0) 0 else ((masteredCount * 100f) / totalStudyItems).toInt().coerceIn(0, 100)
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: StudyRepository by lazy {
    StudyRepository(StudyDatabase.getInstance(application).studyDao())
  }

  private val _uiState = MutableStateFlow(StudyUiState())

  val uiState: StateFlow<StudyUiState> = combine(
    _uiState,
    repository.allProgress,
    repository.recentAttempts,
  ) { localState, progressList, attempts ->
    localState.copy(
      progressById = progressList.associateBy { it.itemId },
      recentAttempts = attempts,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = StudyUiState(),
  )

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(currentTab = tab) }
  }

  fun openReference(subTab: ReferenceSubTab) {
    _uiState.update {
      it.copy(currentTab = AppTab.REFERENCE, referenceSubTab = subTab)
    }
  }

  fun selectReferenceSubTab(subTab: ReferenceSubTab) {
    _uiState.update { it.copy(referenceSubTab = subTab) }
  }

  fun selectEra(era: EraFilter) {
    _uiState.update { it.copy(selectedEra = era) }
  }

  fun updateChronologyQuery(query: String) {
    _uiState.update { it.copy(chronologyQuery = query) }
  }

  fun togglePeriodsOverview() {
    _uiState.update { it.copy(showPeriodsOverview = !it.showPeriodsOverview) }
  }

  fun updateDictionaryQuery(query: String) {
    _uiState.update { it.copy(dictionaryQuery = query) }
  }

  fun toggleDictionaryBookmarksOnly() {
    _uiState.update { it.copy(dictionaryBookmarksOnly = !it.dictionaryBookmarksOnly) }
  }

  fun toggleDictionaryUnmasteredOnly() {
    _uiState.update { it.copy(dictionaryUnmasteredOnly = !it.dictionaryUnmasteredOnly) }
  }

  fun toggleEnumerationRevealQuizMode() {
    _uiState.update { it.copy(enumerationRevealQuizMode = !it.enumerationRevealQuizMode) }
  }

  fun toggleMastered(itemId: String, section: StudySection) {
    viewModelScope.launch {
      repository.toggleMastered(itemId, section)
    }
  }

  fun toggleBookmark(itemId: String, section: StudySection) {
    viewModelScope.launch {
      repository.toggleBookmark(itemId, section)
    }
  }

  fun exitPracticeMode() {
    _uiState.update { it.copy(practiceMode = PracticeMode.HUB) }
  }

  fun startFlashcards(
    sectionFilter: StudySection? = null,
    onlyBookmarks: Boolean = false,
    onlyUnmastered: Boolean = false,
  ) {
    val current = uiState.value
    val cards = CurriculumQuizGenerator.flashcardsFor(
      sectionFilter = sectionFilter,
      onlyBookmarks = onlyBookmarks,
      onlyUnmastered = onlyUnmastered,
      bookmarkedIds = current.bookmarkedIds,
      masteredIds = current.masteredIds,
    ).shuffled()

    _uiState.update {
      it.copy(
        currentTab = AppTab.PRACTICE,
        practiceMode = PracticeMode.FLASHCARDS,
        flashcardSession = FlashcardSessionState(
          sectionFilter = sectionFilter,
          onlyBookmarks = onlyBookmarks,
          onlyUnmastered = onlyUnmastered,
          cards = cards,
          currentIndex = 0,
          isFlipped = false,
          sessionKnownCount = 0,
          sessionReviewCount = 0,
          isFinished = cards.isEmpty(),
        ),
      )
    }
  }

  fun flipFlashcard() {
    _uiState.update { state ->
      val session = state.flashcardSession
      state.copy(flashcardSession = session.copy(isFlipped = !session.isFlipped))
    }
  }

  fun answerFlashcard(known: Boolean) {
    val session = _uiState.value.flashcardSession
    val card = session.cards.getOrNull(session.currentIndex) ?: return

    viewModelScope.launch {
      repository.setMastered(card.id, card.section, known)
    }

    val nextIndex = session.currentIndex + 1
    val finished = nextIndex >= session.cards.size
    _uiState.update { state ->
      state.copy(
        flashcardSession = session.copy(
          currentIndex = if (finished) session.currentIndex else nextIndex,
          isFlipped = false,
          sessionKnownCount = session.sessionKnownCount + if (known) 1 else 0,
          sessionReviewCount = session.sessionReviewCount + if (!known) 1 else 0,
          isFinished = finished,
        )
      )
    }
  }

  fun startQuiz(sectionFilter: StudySection? = null, count: Int = 10) {
    val modeTitle = when (sectionFilter) {
      null -> "Экзаменационный микс"
      StudySection.CHRONOLOGY -> "Тест: Хронология и даты"
      StudySection.HISTORIOGRAPHY -> "Тест: Историография"
      StudySection.DICTIONARY -> "Тест: Словарь понятий"
      StudySection.ENUMERATIONS -> "Тест: Перечисления"
    }
    val questions = CurriculumQuizGenerator.generateQuiz(sectionFilter, count)
    _uiState.update {
      it.copy(
        currentTab = AppTab.PRACTICE,
        practiceMode = PracticeMode.QUIZ,
        quizSession = QuizSessionState(
          sectionFilter = sectionFilter,
          modeTitle = modeTitle,
          questions = questions,
          currentIndex = 0,
          selectedOptionIndex = null,
          correctCount = 0,
          isFinished = questions.isEmpty(),
        ),
      )
    }
  }

  fun selectQuizOption(optionIndex: Int) {
    val session = _uiState.value.quizSession
    if (session.selectedOptionIndex != null) return
    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val isCorrect = optionIndex == question.correctIndex

    viewModelScope.launch {
      repository.recordQuizAnswer(question.itemId, question.section, isCorrect)
    }

    _uiState.update { state ->
      state.copy(
        quizSession = session.copy(
          selectedOptionIndex = optionIndex,
          correctCount = session.correctCount + if (isCorrect) 1 else 0,
        )
      )
    }
  }

  fun nextQuizQuestion() {
    val session = _uiState.value.quizSession
    val nextIdx = session.currentIndex + 1
    val finished = nextIdx >= session.questions.size
    if (finished) {
      viewModelScope.launch {
        repository.saveQuizAttempt(
          modeLabel = session.modeTitle,
          score = session.correctCount,
          total = session.questions.size,
        )
      }
    }
    _uiState.update { state ->
      state.copy(
        quizSession = session.copy(
          currentIndex = if (finished) session.currentIndex else nextIdx,
          selectedOptionIndex = null,
          isFinished = finished,
        )
      )
    }
  }

  fun startTimelineDrill(resetScore: Boolean = false) {
    val events = CurriculumQuizGenerator.generateTimelineRound()
    _uiState.update { state ->
      val prev = state.timelineDrill
      state.copy(
        currentTab = AppTab.PRACTICE,
        practiceMode = PracticeMode.TIMELINE_ORDER,
        timelineDrill = TimelineDrillState(
          events = events,
          userOrderIds = emptyList(),
          isChecked = false,
          isCorrectOrder = false,
          roundsPlayed = if (resetScore) 0 else prev.roundsPlayed,
          roundsWon = if (resetScore) 0 else prev.roundsWon,
        ),
      )
    }
  }

  fun toggleTimelinePick(eventId: String) {
    _uiState.update { state ->
      val drill = state.timelineDrill
      if (drill.isChecked) return@update state
      val updatedOrder = if (drill.userOrderIds.contains(eventId)) {
        drill.userOrderIds - eventId
      } else {
        drill.userOrderIds + eventId
      }
      state.copy(timelineDrill = drill.copy(userOrderIds = updatedOrder))
    }
  }

  fun checkTimelineOrder() {
    val drill = _uiState.value.timelineDrill
    if (drill.userOrderIds.size < drill.events.size || drill.isChecked) return
    val expectedOrder = drill.events.sortedByDescending { it.sortYearBce }.map { it.id }
    val isCorrect = drill.userOrderIds == expectedOrder

    if (isCorrect) {
      viewModelScope.launch {
        repository.saveQuizAttempt("Хронологическая лента", 1, 1)
      }
    } else {
      viewModelScope.launch {
        repository.saveQuizAttempt("Хронологическая лента", 0, 1)
      }
    }

    _uiState.update { state ->
      state.copy(
        timelineDrill = drill.copy(
          isChecked = true,
          isCorrectOrder = isCorrect,
          roundsPlayed = drill.roundsPlayed + 1,
          roundsWon = drill.roundsWon + if (isCorrect) 1 else 0,
        )
      )
    }
  }

  fun startEnumDrill(topicId: String = TopicsAndHistoriographyData.enumerationTopics.first().id) {
    _uiState.update {
      it.copy(
        currentTab = AppTab.PRACTICE,
        practiceMode = PracticeMode.ENUM_DRILL,
        selectedEnumTopicId = topicId,
      )
    }
  }

  fun selectEnumDrillTopic(topicId: String) {
    _uiState.update { it.copy(selectedEnumTopicId = topicId) }
  }

  fun resetAllProgress() {
    viewModelScope.launch {
      repository.resetAllProgress()
    }
  }
}
