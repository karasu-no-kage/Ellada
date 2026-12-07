package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ReferenceScreen
import com.example.ui.screens.TimelineScreen

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
  NavDestination(
    tab = AppTab.HOME,
    labelRes = R.string.tab_home,
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
  ),
  NavDestination(
    tab = AppTab.TIMELINE,
    labelRes = R.string.tab_timeline,
    selectedIcon = Icons.Filled.AccountBalance,
    unselectedIcon = Icons.Outlined.AccountBalance,
  ),
  NavDestination(
    tab = AppTab.REFERENCE,
    labelRes = R.string.tab_reference,
    selectedIcon = Icons.Filled.MenuBook,
    unselectedIcon = Icons.Outlined.MenuBook,
  ),
  NavDestination(
    tab = AppTab.PRACTICE,
    labelRes = R.string.tab_practice,
    selectedIcon = Icons.Filled.Psychology,
    unselectedIcon = Icons.Outlined.Psychology,
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElladaApp(viewModel: StudyViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  if (uiState.currentTab != AppTab.HOME && uiState.practiceMode == PracticeMode.HUB) {
    BackHandler { viewModel.selectTab(AppTab.HOME) }
  }

  val showMainBar = !(uiState.currentTab == AppTab.PRACTICE && uiState.practiceMode != PracticeMode.HUB)

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        if (showMainBar) {
          CenterAlignedTopAppBar(
            title = {
              Column {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
          )
        }
      },
      bottomBar = {
        if (!useNavRail && showMainBar) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navDestinations.forEach { dest ->
              val selected = uiState.currentTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail && showMainBar) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .fillMaxHeight()
              .statusBarsPadding(),
          ) {
            Spacer(Modifier.weight(1f))
            navDestinations.forEach { dest ->
              val selected = uiState.currentTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}"),
              )
            }
            Spacer(Modifier.weight(1f))
          }
        }

        when (uiState.currentTab) {
          AppTab.HOME -> HomeScreen(
            uiState = uiState,
            onNavigateTab = viewModel::selectTab,
            onOpenReference = viewModel::openReference,
            onStartFlashcards = viewModel::startFlashcards,
            onStartQuiz = viewModel::startQuiz,
            onStartTimelineDrill = { viewModel.startTimelineDrill(true) },
            onResetProgress = viewModel::resetAllProgress,
          )

          AppTab.TIMELINE -> TimelineScreen(
            uiState = uiState,
            onSelectEra = viewModel::selectEra,
            onQueryChange = viewModel::updateChronologyQuery,
            onTogglePeriodsOverview = viewModel::togglePeriodsOverview,
            onToggleMastered = viewModel::toggleMastered,
            onToggleBookmark = viewModel::toggleBookmark,
          )

          AppTab.REFERENCE -> ReferenceScreen(
            uiState = uiState,
            onSelectSubTab = viewModel::selectReferenceSubTab,
            onDictionaryQueryChange = viewModel::updateDictionaryQuery,
            onToggleBookmarksOnly = viewModel::toggleDictionaryBookmarksOnly,
            onToggleUnmasteredOnly = viewModel::toggleDictionaryUnmasteredOnly,
            onToggleEnumQuizMode = viewModel::toggleEnumerationRevealQuizMode,
            onToggleMastered = viewModel::toggleMastered,
            onToggleBookmark = viewModel::toggleBookmark,
          )

          AppTab.PRACTICE -> PracticeScreen(
            uiState = uiState,
            onStartFlashcards = viewModel::startFlashcards,
            onFlipFlashcard = viewModel::flipFlashcard,
            onAnswerFlashcard = viewModel::answerFlashcard,
            onToggleBookmark = viewModel::toggleBookmark,
            onToggleMastered = viewModel::toggleMastered,
            onStartQuiz = viewModel::startQuiz,
            onSelectQuizOption = viewModel::selectQuizOption,
            onNextQuizQuestion = viewModel::nextQuizQuestion,
            onStartTimelineDrill = viewModel::startTimelineDrill,
            onToggleTimelinePick = viewModel::toggleTimelinePick,
            onCheckTimelineOrder = viewModel::checkTimelineOrder,
            onStartEnumDrill = { viewModel.startEnumDrill() },
            onSelectEnumTopic = viewModel::selectEnumDrillTopic,
            onExitPracticeMode = viewModel::exitPracticeMode,
          )
        }
      }
    }
  }
}
