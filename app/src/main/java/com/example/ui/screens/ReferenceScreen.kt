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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DictionaryData
import com.example.data.TopicsAndHistoriographyData
import com.example.model.DictionaryTerm
import com.example.model.EnumerationTopic
import com.example.model.HistoriographyConcept
import com.example.model.StudySection
import com.example.ui.ReferenceSubTab
import com.example.ui.StudyUiState
import com.example.ui.components.PillTag
import com.example.ui.components.StudyStatusActions

@Composable
fun ReferenceScreen(
  uiState: StudyUiState,
  onSelectSubTab: (ReferenceSubTab) -> Unit,
  onDictionaryQueryChange: (String) -> Unit,
  onToggleBookmarksOnly: () -> Unit,
  onToggleUnmasteredOnly: () -> Unit,
  onToggleEnumQuizMode: () -> Unit,
  onToggleMastered: (String, StudySection) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
    ) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        ReferenceSubTab.entries.forEachIndexed { index, subTab ->
          SegmentedButton(
            selected = uiState.referenceSubTab == subTab,
            onClick = { onSelectSubTab(subTab) },
            shape = SegmentedButtonDefaults.itemShape(
              index = index,
              count = ReferenceSubTab.entries.size,
            ),
            modifier = Modifier.testTag("ref_tab_${subTab.name.lowercase()}"),
          ) {
            Text(
              text = subTab.label,
              maxLines = 1,
            )
          }
        }
      }

      when (uiState.referenceSubTab) {
        ReferenceSubTab.DICTIONARY -> DictionarySubScreen(
          uiState = uiState,
          onQueryChange = onDictionaryQueryChange,
          onToggleBookmarksOnly = onToggleBookmarksOnly,
          onToggleUnmasteredOnly = onToggleUnmasteredOnly,
          onToggleMastered = onToggleMastered,
          onToggleBookmark = onToggleBookmark,
        )

        ReferenceSubTab.HISTORIOGRAPHY -> HistoriographySubScreen(
          uiState = uiState,
          onToggleMastered = onToggleMastered,
          onToggleBookmark = onToggleBookmark,
        )

        ReferenceSubTab.ENUMERATIONS -> EnumerationsSubScreen(
          uiState = uiState,
          onToggleQuizMode = onToggleEnumQuizMode,
          onToggleMastered = onToggleMastered,
          onToggleBookmark = onToggleBookmark,
        )
      }
    }
  }
}

@Composable
private fun DictionarySubScreen(
  uiState: StudyUiState,
  onQueryChange: (String) -> Unit,
  onToggleBookmarksOnly: () -> Unit,
  onToggleUnmasteredOnly: () -> Unit,
  onToggleMastered: (String, StudySection) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
) {
  val filteredTerms = remember(
    uiState.dictionaryQuery,
    uiState.dictionaryBookmarksOnly,
    uiState.dictionaryUnmasteredOnly,
    uiState.progressById,
  ) {
    val q = uiState.dictionaryQuery.trim().lowercase()
    DictionaryData.terms.filter { t ->
      val queryMatch = q.isEmpty() ||
        t.term.lowercase().contains(q) ||
        t.definition.lowercase().contains(q)
      val bookmarkMatch = !uiState.dictionaryBookmarksOnly || uiState.bookmarkedIds.contains(t.id)
      val unmasteredMatch = !uiState.dictionaryUnmasteredOnly || !uiState.masteredIds.contains(t.id)
      queryMatch && bookmarkMatch && unmasteredMatch
    }
  }

  val groupedByLetter = remember(filteredTerms) {
    filteredTerms.groupBy { it.firstLetter }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = uiState.dictionaryQuery,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_dictionary_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (uiState.dictionaryQuery.isNotEmpty()) {
            IconButton(
              onClick = { onQueryChange("") },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Очистить")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dictionary_search_input"),
      )
    }

    item {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilterChip(
          selected = uiState.dictionaryBookmarksOnly,
          onClick = onToggleBookmarksOnly,
          label = { Text("Закладки") },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("filter_dict_bookmarks"),
        )
        FilterChip(
          selected = uiState.dictionaryUnmasteredOnly,
          onClick = onToggleUnmasteredOnly,
          label = { Text("Не изучено") },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("filter_dict_unmastered"),
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = "${filteredTerms.size} терм.",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (groupedByLetter.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "По выбранным фильтрам термины не найдены.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp),
          )
        }
      }
    } else {
      groupedByLetter.forEach { (letter, terms) ->
        item(key = "letter_$letter") {
          Text(
            text = letter.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
          )
        }
        items(terms, key = { it.id }) { term ->
          DictionaryTermCard(
            term = term,
            isMastered = uiState.masteredIds.contains(term.id),
            isBookmarked = uiState.bookmarkedIds.contains(term.id),
            onToggleMastered = { onToggleMastered(term.id, StudySection.DICTIONARY) },
            onToggleBookmark = { onToggleBookmark(term.id, StudySection.DICTIONARY) },
          )
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun DictionaryTermCard(
  term: DictionaryTerm,
  isMastered: Boolean,
  isBookmarked: Boolean,
  onToggleMastered: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isMastered) {
      MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = term.term,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = term.definition,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      StudyStatusActions(
        itemId = term.id,
        isMastered = isMastered,
        isBookmarked = isBookmarked,
        onToggleMastered = onToggleMastered,
        onToggleBookmark = onToggleBookmark,
      )
    }
  }
}

@Composable
private fun HistoriographySubScreen(
  uiState: StudyUiState,
  onToggleMastered: (String, StudySection) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Text(
          text = "Почему так называется?",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Ключевые понятия историографии и их происхождение",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    items(TopicsAndHistoriographyData.historiographyConcepts, key = { it.id }) { concept ->
      HistoriographyCard(
        concept = concept,
        isMastered = uiState.masteredIds.contains(concept.id),
        isBookmarked = uiState.bookmarkedIds.contains(concept.id),
        onToggleMastered = { onToggleMastered(concept.id, StudySection.HISTORIOGRAPHY) },
        onToggleBookmark = { onToggleBookmark(concept.id, StudySection.HISTORIOGRAPHY) },
      )
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun HistoriographyCard(
  concept: HistoriographyConcept,
  isMastered: Boolean,
  isBookmarked: Boolean,
  onToggleMastered: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isMastered) {
      MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PillTag(
          text = concept.term,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.weight(1f))
        StudyStatusActions(
          itemId = concept.id,
          isMastered = isMastered,
          isBookmarked = isBookmarked,
          onToggleMastered = onToggleMastered,
          onToggleBookmark = onToggleBookmark,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = concept.explanation,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(end = 8.dp),
      )
    }
  }
}

@Composable
private fun EnumerationsSubScreen(
  uiState: StudyUiState,
  onToggleQuizMode: () -> Unit,
  onToggleMastered: (String, StudySection) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
) {
  val revealedTopics = remember { mutableStateMapOf<String, Boolean>() }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = if (uiState.enumerationRevealQuizMode) {
                Icons.Filled.VisibilityOff
              } else {
                Icons.Filled.Visibility
              },
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Column {
              Text(
                text = "Режим самопроверки",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = "Скрывать ответы, чтобы проверить память",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
              )
            }
          }
          Switch(
            checked = uiState.enumerationRevealQuizMode,
            onCheckedChange = {
              revealedTopics.clear()
              onToggleQuizMode()
            },
            modifier = Modifier.testTag("enum_self_check_switch"),
          )
        }
      }
    }

    items(TopicsAndHistoriographyData.enumerationTopics, key = { it.id }) { topic ->
      val isRevealed = !uiState.enumerationRevealQuizMode || (revealedTopics[topic.id] == true)
      EnumerationTopicCard(
        topic = topic,
        isRevealed = isRevealed,
        isMastered = uiState.masteredIds.contains(topic.id),
        isBookmarked = uiState.bookmarkedIds.contains(topic.id),
        onToggleReveal = {
          revealedTopics[topic.id] = !(revealedTopics[topic.id] ?: false)
        },
        onToggleMastered = { onToggleMastered(topic.id, StudySection.ENUMERATIONS) },
        onToggleBookmark = { onToggleBookmark(topic.id, StudySection.ENUMERATIONS) },
      )
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun EnumerationTopicCard(
  topic: EnumerationTopic,
  isRevealed: Boolean,
  isMastered: Boolean,
  isBookmarked: Boolean,
  onToggleReveal: () -> Unit,
  onToggleMastered: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isMastered) {
      MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = topic.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StudyStatusActions(
          itemId = topic.id,
          isMastered = isMastered,
          isBookmarked = isBookmarked,
          onToggleMastered = onToggleMastered,
          onToggleBookmark = onToggleBookmark,
        )
      }

      Spacer(Modifier.height(10.dp))

      if (!isRevealed) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .padding(end = 8.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleReveal)
            .testTag("reveal_${topic.id}"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Visibility,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Назовите по памяти и нажмите, чтобы проверить",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      } else {
        Column(
          modifier = Modifier.padding(end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          topic.groups.forEach { group ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = group.heading,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
              )
              group.items.forEach { item ->
                Text(
                  text = "• $item",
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
