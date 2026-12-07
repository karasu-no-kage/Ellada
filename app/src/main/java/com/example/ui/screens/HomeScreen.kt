package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChronologyData
import com.example.data.DictionaryData
import com.example.data.TopicsAndHistoriographyData
import com.example.model.StudySection
import com.example.ui.AppTab
import com.example.ui.ReferenceSubTab
import com.example.ui.StudyUiState
import com.example.ui.components.GreekMeanderStrip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: StudyUiState,
  onNavigateTab: (AppTab) -> Unit,
  onOpenReference: (ReferenceSubTab) -> Unit,
  onStartFlashcards: (StudySection?, Boolean, Boolean) -> Unit,
  onStartQuiz: (StudySection?, Int) -> Unit,
  onStartTimelineDrill: () -> Unit,
  onResetProgress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showResetDialog by remember { mutableStateOf(false) }

  val chronoMastered = remember(uiState.progressById) {
    ChronologyData.events.count { uiState.masteredIds.contains(it.id) }
  }
  val histMastered = remember(uiState.progressById) {
    TopicsAndHistoriographyData.historiographyConcepts.count { uiState.masteredIds.contains(it.id) }
  }
  val dictMastered = remember(uiState.progressById) {
    DictionaryData.terms.count { uiState.masteredIds.contains(it.id) }
  }
  val enumMastered = remember(uiState.progressById) {
    TopicsAndHistoriographyData.enumerationTopics.count { uiState.masteredIds.contains(it.id) }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        HeroReadinessCard(
          masteredCount = uiState.masteredCount,
          totalCount = uiState.totalStudyItems,
          masteryPercent = uiState.masteryPercent,
          bookmarksCount = uiState.bookmarkedIds.size,
        )
      }

      item {
        Text(
          text = "Быстрый старт",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              title = stringResource(R.string.action_flashcards),
              subtitle = "Неизученное",
              icon = Icons.Filled.Style,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              tag = "quick_flashcards",
              onClick = { onStartFlashcards(null, false, true) },
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              title = stringResource(R.string.action_exam_quiz),
              subtitle = "10 вопросов",
              icon = Icons.Filled.Quiz,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              tag = "quick_quiz",
              onClick = { onStartQuiz(null, 10) },
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              title = stringResource(R.string.action_timeline_drill),
              subtitle = "Порядок событий",
              icon = Icons.Filled.Schedule,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              tag = "quick_timeline",
              onClick = onStartTimelineDrill,
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              title = stringResource(R.string.action_review_bookmarks),
              subtitle = "${uiState.bookmarkedIds.size} в закладках",
              icon = Icons.Filled.Bookmark,
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              tag = "quick_bookmarks",
              onClick = {
                if (uiState.bookmarkedIds.isNotEmpty()) {
                  onStartFlashcards(null, true, false)
                } else {
                  onOpenReference(ReferenceSubTab.DICTIONARY)
                }
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        Text(
          text = stringResource(R.string.section_curriculum_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          CurriculumSectionCard(
            numberLabel = "01",
            title = "Хронология и периодизация",
            subtitle = "5 основных эпох и ${ChronologyData.events.size} ключевых дат",
            mastered = chronoMastered,
            total = ChronologyData.events.size,
            icon = Icons.Filled.AccountBalance,
            tag = "section_chronology_card",
            onClick = { onNavigateTab(AppTab.TIMELINE) },
          )
          CurriculumSectionCard(
            numberLabel = "02",
            title = "Почему так называется?",
            subtitle = "Историографические понятия (${TopicsAndHistoriographyData.historiographyConcepts.size})",
            mastered = histMastered,
            total = TopicsAndHistoriographyData.historiographyConcepts.size,
            icon = Icons.Filled.HistoryEdu,
            tag = "section_historiography_card",
            onClick = { onOpenReference(ReferenceSubTab.HISTORIOGRAPHY) },
          )
          CurriculumSectionCard(
            numberLabel = "03",
            title = "Что такое? Кто такой?",
            subtitle = "Словарь терминов (${DictionaryData.terms.size} понятий)",
            mastered = dictMastered,
            total = DictionaryData.terms.size,
            icon = Icons.Filled.MenuBook,
            tag = "section_dictionary_card",
            onClick = { onOpenReference(ReferenceSubTab.DICTIONARY) },
          )
          CurriculumSectionCard(
            numberLabel = "04",
            title = "Перечислите (назовите)",
            subtitle = "Племена, архонты, тираны, поэты, полководцы, историки",
            mastered = enumMastered,
            total = TopicsAndHistoriographyData.enumerationTopics.size,
            icon = Icons.Filled.Checklist,
            tag = "section_enumerations_card",
            onClick = { onOpenReference(ReferenceSubTab.ENUMERATIONS) },
          )
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.section_recent_attempts),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          if (uiState.masteredCount > 0 || uiState.bookmarkedIds.isNotEmpty()) {
            TextButton(
              onClick = { showResetDialog = true },
              modifier = Modifier.testTag("reset_progress_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Replay,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.reset_progress_button))
            }
          }
        }
      }

      if (uiState.recentAttempts.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.EmojiEvents,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.empty_attempts_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.empty_attempts_desc),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      } else {
        items(uiState.recentAttempts.take(5), key = { it.id }) { attempt ->
          val dateText = remember(attempt.timestamp) {
            SimpleDateFormat("dd MMM, HH:mm", Locale("ru")).format(Date(attempt.timestamp))
          }
          val pct = if (attempt.total == 0) 0 else (attempt.score * 100) / attempt.total
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = attempt.modeLabel,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = dateText,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (pct >= 70) {
                  MaterialTheme.colorScheme.tertiaryContainer
                } else {
                  MaterialTheme.colorScheme.primaryContainer
                },
              ) {
                Text(
                  text = "${attempt.score}/${attempt.total} ($pct%)",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (pct >= 70) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                  } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                  },
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text(stringResource(R.string.reset_progress_button)) },
      text = { Text(stringResource(R.string.reset_progress_confirm)) },
      confirmButton = {
        TextButton(
          onClick = {
            onResetProgress()
            showResetDialog = false
          },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text("Сбросить", color = MaterialTheme.colorScheme.primary)
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showResetDialog = false }) {
          Text("Отмена")
        }
      },
    )
  }
}

@Composable
private fun HeroReadinessCard(
  masteredCount: Int,
  totalCount: Int,
  masteryPercent: Int,
  bookmarksCount: Int,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(
              MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
              MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f),
              MaterialTheme.colorScheme.surface,
            )
          )
        )
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        GreekMeanderStrip(
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
          modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp),
        )
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
          Text(
            text = stringResource(R.string.hero_badge),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.hero_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Конспект: даты, историография, словарь, списки",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Column {
              Text(
                text = stringResource(R.string.hero_readiness_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "$masteredCount из $totalCount",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (bookmarksCount > 0) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = "★ $bookmarksCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
              Text(
                text = "$masteryPercent%",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          Spacer(Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { (masteryPercent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(24.dp),
      )
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = contentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = contentColor.copy(alpha = 0.82f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CurriculumSectionCard(
  numberLabel: String,
  title: String,
  subtitle: String,
  mastered: Int,
  total: Int,
  icon: ImageVector,
  tag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = numberLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LinearProgressIndicator(
            progress = { if (total == 0) 0f else mastered.toFloat() / total.toFloat() },
            modifier = Modifier
              .weight(1f)
              .height(5.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
          Text(
            text = "$mastered/$total",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
