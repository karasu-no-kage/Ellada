package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChronologyData
import com.example.model.ChronologyEvent
import com.example.model.EraFilter
import com.example.model.StudySection
import com.example.ui.StudyUiState
import com.example.ui.components.PillTag
import com.example.ui.components.StudyStatusActions

@Composable
fun TimelineScreen(
  uiState: StudyUiState,
  onSelectEra: (EraFilter) -> Unit,
  onQueryChange: (String) -> Unit,
  onTogglePeriodsOverview: () -> Unit,
  onToggleMastered: (String, StudySection) -> Unit,
  onToggleBookmark: (String, StudySection) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredEvents = remember(uiState.selectedEra, uiState.chronologyQuery) {
    val q = uiState.chronologyQuery.trim().lowercase()
    ChronologyData.events.filter { ev ->
      val eraMatches = uiState.selectedEra == EraFilter.ALL || ev.era == uiState.selectedEra
      val queryMatches = q.isEmpty() ||
        ev.dateDisplay.lowercase().contains(q) ||
        ev.title.lowercase().contains(q) ||
        ev.details.lowercase().contains(q) ||
        ev.subGroup.lowercase().contains(q)
      eraMatches && queryMatches
    }
  }

  val groupedEvents = remember(filteredEvents) {
    filteredEvents.groupBy { it.subGroup }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        OutlinedTextField(
          value = uiState.chronologyQuery,
          onValueChange = onQueryChange,
          placeholder = { Text(stringResource(R.string.search_chronology_hint)) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (uiState.chronologyQuery.isNotEmpty()) {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Close, contentDescription = "Очистить поиск")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chronology_search_input"),
        )
      }

      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(EraFilter.entries) { era ->
            FilterChip(
              selected = uiState.selectedEra == era,
              onClick = { onSelectEra(era) },
              label = { Text(era.shortLabel) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("era_chip_${era.id}"),
            )
          }
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onTogglePeriodsOverview)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("toggle_periods_overview"),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Датировка 5 основных периодов",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "От Эгейского века до Эллинизма",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Icon(
                imageVector = if (uiState.showPeriodsOverview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            AnimatedVisibility(visible = uiState.showPeriodsOverview) {
              Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ChronologyData.mainPeriods.forEach { period ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                      Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Text(
                          text = "${period.number}. ${period.title}",
                          style = MaterialTheme.typography.titleSmall,
                          color = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.weight(1f),
                        )
                      }
                      Spacer(Modifier.height(4.dp))
                      PillTag(
                        text = period.dateRange,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                      Spacer(Modifier.height(6.dp))
                      Text(
                        text = period.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (groupedEvents.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "Ничего не найдено",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "Попробуйте изменить период или запрос поиска.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        groupedEvents.forEach { (groupTitle, events) ->
          item(key = "header_$groupTitle") {
            Text(
              text = groupTitle,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
            )
          }

          items(events, key = { it.id }) { event ->
            TimelineEventCard(
              event = event,
              isMastered = uiState.masteredIds.contains(event.id),
              isBookmarked = uiState.bookmarkedIds.contains(event.id),
              onToggleMastered = { onToggleMastered(event.id, StudySection.CHRONOLOGY) },
              onToggleBookmark = { onToggleBookmark(event.id, StudySection.CHRONOLOGY) },
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun TimelineEventCard(
  event: ChronologyEvent,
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
    border = BorderStroke(
      width = 1.dp,
      color = if (isMastered) {
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .padding(top = 6.dp)
          .size(10.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        PillTag(
          text = event.dateDisplay,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = event.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (event.details.isNotBlank()) {
          Spacer(Modifier.height(4.dp))
          Text(
            text = event.details,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      StudyStatusActions(
        itemId = event.id,
        isMastered = isMastered,
        isBookmarked = isBookmarked,
        onToggleMastered = onToggleMastered,
        onToggleBookmark = onToggleBookmark,
      )
    }
  }
}
