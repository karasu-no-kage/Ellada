package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TopicsAndHistoriographyData
import com.example.model.StudySection
import com.example.ui.FlashcardSessionState
import com.example.ui.QuizSessionState
import com.example.ui.TimelineDrillState
import com.example.ui.components.PillTag

@Composable
private fun SessionTopHeader(
  title: String,
  trailingLabel: String,
  onBack: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onBack,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("practice_back_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = stringResource(R.string.cd_back),
      )
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      modifier = Modifier.weight(1f),
    )
    if (trailingLabel.isNotEmpty()) {
      PillTag(text = trailingLabel)
    }
    Spacer(Modifier.width(8.dp))
  }
}

@Composable
fun FlashcardsSessionView(
  session: FlashcardSessionState,
  bookmarkedIds: Set<String>,
  onFlip: () -> Unit,
  onAnswer: (Boolean) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
  onRestart: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize(),
    ) {
      SessionTopHeader(
        title = "Флеш-карточки",
        trailingLabel = if (session.cards.isEmpty()) {
          "0"
        } else {
          "${(session.currentIndex + 1).coerceAtMost(session.cards.size)} / ${session.cards.size}"
        },
        onBack = onBack,
      )

      if (session.isFinished || session.cards.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (session.cards.isEmpty()) {
              "Подходящих карточек нет"
            } else {
              "Серия завершена!"
            },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = if (session.cards.isEmpty()) {
              "Все карточки в этом наборе уже изучены или список закладок пуст."
            } else {
              "Знаю: ${session.sessionKnownCount}  •  На повторение: ${session.sessionReviewCount}"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(24.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack) {
              Text("К режимам")
            }
            if (session.cards.isNotEmpty()) {
              Button(onClick = onRestart) {
                Text("Повторить")
              }
            }
          }
        }
      } else {
        val card = session.cards[session.currentIndex]
        val isBookmarked = bookmarkedIds.contains(card.id)
        val rotation by animateFloatAsState(
          targetValue = if (session.isFlipped) 180f else 0f,
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
          label = "flashcard_flip",
        )

        LinearProgressIndicator(
          progress = { (session.currentIndex + 1).toFloat() / session.cards.size.toFloat() },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        )

        Spacer(Modifier.height(16.dp))

        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .graphicsLayer {
              rotationY = rotation
              cameraDistance = 14f * density
            }
            .clickable(onClick = onFlip)
            .testTag("flashcard_surface"),
        ) {
          if (rotation <= 90f) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                PillTag(text = card.categoryLabel)
                IconButton(
                  onClick = { onToggleBookmark(card.id, card.section) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark_toggle),
                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Column(
                modifier = Modifier
                  .align(Alignment.Center)
                  .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = card.frontTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                  text = card.frontHint,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }

              Text(
                text = "Нажмите на карточку, чтобы увидеть ответ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomCenter),
              )
            }
          } else {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationY = 180f }
                .padding(22.dp),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                PillTag(
                  text = card.frontTitle,
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                  text = card.backAnswer,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = { onAnswer(false) },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("flashcard_review_btn"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Повторить")
          }
          Button(
            onClick = { onAnswer(true) },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.tertiary,
              contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("flashcard_know_btn"),
          ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Знаю!")
          }
        }
      }
    }
  }
}

@Composable
fun QuizSessionView(
  session: QuizSessionState,
  onSelectOption: (Int) -> Unit,
  onNext: () -> Unit,
  onRestart: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
    ) {
      SessionTopHeader(
        title = session.modeTitle,
        trailingLabel = if (session.questions.isEmpty()) {
          "0"
        } else {
          "${(session.currentIndex + 1).coerceAtMost(session.questions.size)} / ${session.questions.size}"
        },
        onBack = onBack,
      )

      if (session.isFinished || session.questions.isEmpty()) {
        val total = session.questions.size
        val pct = if (total == 0) 0 else (session.correctCount * 100) / total
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "$pct%",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "Результат: ${session.correctCount} из $total",
            style = MaterialTheme.typography.headlineSmall,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = when {
              pct >= 85 -> "Отличная готовность к работе по истории!"
              pct >= 60 -> "Хорошая база! Повторите сложные даты и термины."
              else -> "Рекомендуется пройти карточки и хронологию ещё раз."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(24.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack) {
              Text("К режимам")
            }
            Button(onClick = onRestart) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Новый тест")
            }
          }
        }
      } else {
        val q = session.questions[session.currentIndex]
        val isAnswered = session.selectedOptionIndex != null

        LinearProgressIndicator(
          progress = { (session.currentIndex + 1).toFloat() / session.questions.size.toFloat() },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        )

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PillTag(text = q.categoryLabel)
          Text(
            text = q.prompt,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(Modifier.height(4.dp))

          q.options.forEachIndexed { idx, optionText ->
            val isSelected = session.selectedOptionIndex == idx
            val isCorrectOption = idx == q.correctIndex

            val containerColor = when {
              !isAnswered -> MaterialTheme.colorScheme.surface
              isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
              isSelected -> MaterialTheme.colorScheme.primaryContainer
              else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
              !isAnswered -> MaterialTheme.colorScheme.outlineVariant
              isCorrectOption -> MaterialTheme.colorScheme.tertiary
              isSelected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outlineVariant
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = containerColor,
              border = BorderStroke(1.5.dp, borderColor),
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = !isAnswered) { onSelectOption(idx) }
                .testTag("quiz_option_$idx"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = ('А' + idx).toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = optionText,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }

          if (isAnswered) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = q.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        if (isAnswered) {
          Button(
            onClick = onNext,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .minimumInteractiveComponentSize()
              .testTag("quiz_next_button"),
          ) {
            Text(
              if (session.currentIndex + 1 >= session.questions.size) {
                "Завершить тест"
              } else {
                "Следующий вопрос"
              }
            )
          }
        }
      }
    }
  }
}

@Composable
fun TimelineDrillView(
  drill: TimelineDrillState,
  onTogglePick: (String) -> Unit,
  onCheck: () -> Unit,
  onNextRound: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val sortedAnswer = remember(drill.events) {
    drill.events.sortedByDescending { it.sortYearBce }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
    ) {
      SessionTopHeader(
        title = "Хронологическая лента",
        trailingLabel = if (drill.roundsPlayed > 0) "${drill.roundsWon}/${drill.roundsPlayed}" else "",
        onBack = onBack,
      )

      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Нажимайте на события от самого раннего (древнего) к более позднему:",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        drill.events.forEachIndexed { idx, event ->
          val orderNumber = drill.userOrderIds.indexOf(event.id).let { if (it >= 0) it + 1 else null }
          val correctPos = sortedAnswer.indexOfFirst { it.id == event.id } + 1
          val isPosMatch = drill.isChecked && orderNumber == correctPos

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = when {
              !drill.isChecked && orderNumber != null -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
              drill.isChecked && isPosMatch -> MaterialTheme.colorScheme.tertiaryContainer
              drill.isChecked -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              else -> MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable(enabled = !drill.isChecked) { onTogglePick(event.id) }
              .testTag("timeline_item_$idx"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(
                    if (orderNumber != null) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant
                    }
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = orderNumber?.toString() ?: "?",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (orderNumber != null) {
                    MaterialTheme.colorScheme.onPrimary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = event.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (drill.isChecked) {
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "${event.dateDisplay}  •  Место в ленте: $correctPos",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }

        if (drill.isChecked) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (drill.isCorrectOrder) {
              MaterialTheme.colorScheme.tertiaryContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = if (drill.isCorrectOrder) {
                "Точно! Все 4 события расставлены в верном хронологическом порядке."
              } else {
                "Порядок отличается — посмотрите даты и правильные позиции выше."
              },
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        if (!drill.isChecked) {
          Button(
            onClick = onCheck,
            enabled = drill.userOrderIds.size == drill.events.size,
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("check_timeline_button"),
          ) {
            Text("Проверить порядок (${drill.userOrderIds.size}/${drill.events.size})")
          }
        } else {
          Button(
            onClick = onNextRound,
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("next_timeline_button"),
          ) {
            Text("Следующие 4 события")
          }
        }
      }
    }
  }
}

@Composable
fun EnumDrillView(
  selectedTopicId: String,
  masteredIds: Set<String>,
  onSelectTopic: (String) -> Unit,
  onToggleMastered: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val topics = TopicsAndHistoriographyData.enumerationTopics
  val currentTopic = topics.find { it.id == selectedTopicId } ?: topics.first()
  val revealedGroups = remember(selectedTopicId) { mutableStateMapOf<Int, Boolean>() }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
    ) {
      SessionTopHeader(
        title = "Блиц «Перечислите»",
        trailingLabel = "${topics.indexOf(currentTopic) + 1}/${topics.size}",
        onBack = onBack,
      )

      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(topics, key = { it.id }) { t ->
          val selected = t.id == currentTopic.id
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTopic(t.id) },
          ) {
            Text(
              text = t.title.take(22) + if (t.title.length > 22) "…" else "",
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Column {
            Text(
              text = currentTopic.title,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = currentTopic.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        currentTopic.groups.forEachIndexed { idx, group ->
          val revealed = revealedGroups[idx] == true
          item(key = "${currentTopic.id}_$idx") {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { revealedGroups[idx] = !revealed },
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${group.heading} (${group.items.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Spacer(Modifier.height(8.dp))
                if (!revealed) {
                  Text(
                    text = "Попробуйте назвать по памяти, затем нажмите для проверки",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    group.items.forEach { itemText ->
                      Text(
                        text = "• $itemText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      val isMastered = masteredIds.contains(currentTopic.id)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        if (isMastered) {
          OutlinedButton(
            onClick = { onToggleMastered(currentTopic.id) },
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("enum_master_toggle"),
          ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Тема изучена (снять отметку)")
          }
        } else {
          Button(
            onClick = { onToggleMastered(currentTopic.id) },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.tertiary,
              contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("enum_master_toggle"),
          ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Отметить тему изученной")
          }
        }
      }
    }
  }
}
