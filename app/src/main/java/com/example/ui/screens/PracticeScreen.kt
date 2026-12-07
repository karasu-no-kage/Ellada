package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.StudySection
import com.example.ui.PracticeMode
import com.example.ui.StudyUiState

@Composable
fun PracticeScreen(
  uiState: StudyUiState,
  onStartFlashcards: (StudySection?, Boolean, Boolean) -> Unit,
  onFlipFlashcard: () -> Unit,
  onAnswerFlashcard: (Boolean) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
  onToggleMastered: (String, StudySection) -> Unit,
  onStartQuiz: (StudySection?, Int) -> Unit,
  onSelectQuizOption: (Int) -> Unit,
  onNextQuizQuestion: () -> Unit,
  onStartTimelineDrill: (Boolean) -> Unit,
  onToggleTimelinePick: (String) -> Unit,
  onCheckTimelineOrder: () -> Unit,
  onStartEnumDrill: () -> Unit,
  onSelectEnumTopic: (String) -> Unit,
  onExitPracticeMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when (uiState.practiceMode) {
    PracticeMode.HUB -> PracticeHub(
      uiState = uiState,
      onStartFlashcards = onStartFlashcards,
      onStartQuiz = onStartQuiz,
      onStartTimelineDrill = { onStartTimelineDrill(true) },
      onStartEnumDrill = onStartEnumDrill,
      modifier = modifier,
    )

    PracticeMode.FLASHCARDS -> FlashcardsSessionView(
      session = uiState.flashcardSession,
      bookmarkedIds = uiState.bookmarkedIds,
      onFlip = onFlipFlashcard,
      onAnswer = onAnswerFlashcard,
      onToggleBookmark = onToggleBookmark,
      onRestart = {
        onStartFlashcards(
          uiState.flashcardSession.sectionFilter,
          uiState.flashcardSession.onlyBookmarks,
          uiState.flashcardSession.onlyUnmastered,
        )
      },
      onBack = onExitPracticeMode,
      modifier = modifier,
    )

    PracticeMode.QUIZ -> QuizSessionView(
      session = uiState.quizSession,
      onSelectOption = onSelectQuizOption,
      onNext = onNextQuizQuestion,
      onRestart = {
        onStartQuiz(uiState.quizSession.sectionFilter, uiState.quizSession.questions.size.coerceAtLeast(10))
      },
      onBack = onExitPracticeMode,
      modifier = modifier,
    )

    PracticeMode.TIMELINE_ORDER -> TimelineDrillView(
      drill = uiState.timelineDrill,
      onTogglePick = onToggleTimelinePick,
      onCheck = onCheckTimelineOrder,
      onNextRound = { onStartTimelineDrill(false) },
      onBack = onExitPracticeMode,
      modifier = modifier,
    )

    PracticeMode.ENUM_DRILL -> EnumDrillView(
      selectedTopicId = uiState.selectedEnumTopicId,
      masteredIds = uiState.masteredIds,
      onSelectTopic = onSelectEnumTopic,
      onToggleMastered = { topicId ->
        onToggleMastered(topicId, StudySection.ENUMERATIONS)
      },
      onBack = onExitPracticeMode,
      modifier = modifier,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeHub(
  uiState: StudyUiState,
  onStartFlashcards: (StudySection?, Boolean, Boolean) -> Unit,
  onStartQuiz: (StudySection?, Int) -> Unit,
  onStartTimelineDrill: () -> Unit,
  onStartEnumDrill: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column {
          Text(
            text = "Тренажёр подготовки",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Выберите формат проверки знаний по конспекту",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 1. Flashcards card
      item {
        PracticeModeCard(
          title = "Флеш-карточки",
          description = "Переворачивайте карточки и отмечайте, что уже выучили, а что нужно повторить.",
          icon = Icons.Filled.Style,
          accentColor = MaterialTheme.colorScheme.primary,
          primaryActionLabel = "Все неизученные",
          primaryTag = "start_flashcards_unmastered",
          onPrimaryAction = { onStartFlashcards(null, false, true) },
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AssistChip(
              onClick = { onStartFlashcards(StudySection.CHRONOLOGY, false, false) },
              label = { Text("Даты") },
              modifier = Modifier.testTag("fc_dates"),
            )
            AssistChip(
              onClick = { onStartFlashcards(StudySection.DICTIONARY, false, false) },
              label = { Text("Словарь") },
              modifier = Modifier.testTag("fc_dict"),
            )
            AssistChip(
              onClick = { onStartFlashcards(StudySection.HISTORIOGRAPHY, false, false) },
              label = { Text("Историография") },
              modifier = Modifier.testTag("fc_hist"),
            )
            if (uiState.bookmarkedIds.isNotEmpty()) {
              AssistChip(
                onClick = { onStartFlashcards(null, true, false) },
                label = { Text("Закладки (${uiState.bookmarkedIds.size})") },
                modifier = Modifier.testTag("fc_bookmarks"),
              )
            }
          }
        }
      }

      // 2. Quiz card
      item {
        PracticeModeCard(
          title = "Тест по билетам",
          description = "Вопросы с вариантами ответов по датам, терминам, историографии и перечислениям.",
          icon = Icons.Filled.Quiz,
          accentColor = MaterialTheme.colorScheme.secondary,
          primaryActionLabel = "Смешанный тест (10)",
          primaryTag = "start_quiz_mix_10",
          onPrimaryAction = { onStartQuiz(null, 10) },
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AssistChip(
              onClick = { onStartQuiz(null, 20) },
              label = { Text("Большой (20)") },
              modifier = Modifier.testTag("quiz_mix_20"),
            )
            AssistChip(
              onClick = { onStartQuiz(StudySection.CHRONOLOGY, 10) },
              label = { Text("Даты") },
              modifier = Modifier.testTag("quiz_dates"),
            )
            AssistChip(
              onClick = { onStartQuiz(StudySection.DICTIONARY, 10) },
              label = { Text("Термины") },
              modifier = Modifier.testTag("quiz_dict"),
            )
            AssistChip(
              onClick = { onStartQuiz(StudySection.ENUMERATIONS, 10) },
              label = { Text("Списки") },
              modifier = Modifier.testTag("quiz_enum"),
            )
          }
        }
      }

      // 3. Timeline Ordering Drill
      item {
        PracticeModeCard(
          title = "Хронологическая лента",
          description = "Расставьте 4 исторических события в правильном порядке — от древнейшего к позднему.",
          icon = Icons.Filled.Schedule,
          accentColor = MaterialTheme.colorScheme.tertiary,
          primaryActionLabel = "Начать раунд",
          primaryTag = "start_timeline_drill",
          onPrimaryAction = onStartTimelineDrill,
        )
      }

      // 4. Enumeration Active Recall
      item {
        PracticeModeCard(
          title = "Блиц «Перечислите»",
          description = "Тренировка списков из 4-го раздела: племена, законодатели, 9 архонтов, тираны, поэты, полководцы, историки.",
          icon = Icons.Filled.Checklist,
          accentColor = MaterialTheme.colorScheme.primary,
          primaryActionLabel = "Открыть тренажёр",
          primaryTag = "start_enum_drill",
          onPrimaryAction = onStartEnumDrill,
        )
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun PracticeModeCard(
  title: String,
  description: String,
  icon: ImageVector,
  accentColor: androidx.compose.ui.graphics.Color,
  primaryActionLabel: String,
  primaryTag: String,
  onPrimaryAction: () -> Unit,
  extraContent: (@Composable () -> Unit)? = null,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (extraContent != null) {
        extraContent()
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = accentColor,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onPrimaryAction)
          .testTag(primaryTag),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = primaryActionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
