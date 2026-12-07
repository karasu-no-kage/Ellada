package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
  primary = TerracottaDarkPrimary,
  onPrimary = OnTerracottaDark,
  primaryContainer = TerracottaDarkContainer,
  onPrimaryContainer = OnTerracottaDarkContainer,
  secondary = AegeanDarkSecondary,
  onSecondary = OnAegeanDark,
  secondaryContainer = AegeanDarkContainer,
  onSecondaryContainer = OnAegeanDarkContainer,
  tertiary = OliveDarkTertiary,
  onTertiary = OnOliveDark,
  tertiaryContainer = OliveDarkContainer,
  onTertiaryContainer = OnOliveDarkContainer,
  background = ObsidianBackground,
  onBackground = IvoryOnObsidian,
  surface = ClaySurface,
  onSurface = IvoryOnObsidian,
  surfaceVariant = ClaySurfaceVariant,
  onSurfaceVariant = WarmTaupeOnVariant,
  outline = ClayOutline,
  outlineVariant = ClayOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
  primary = TerracottaPrimary,
  onPrimary = OnTerracotta,
  primaryContainer = TerracottaContainer,
  onPrimaryContainer = OnTerracottaContainer,
  secondary = AegeanSecondary,
  onSecondary = OnAegean,
  secondaryContainer = AegeanContainer,
  onSecondaryContainer = OnAegeanContainer,
  tertiary = OliveTertiary,
  onTertiary = OnOlive,
  tertiaryContainer = OliveContainer,
  onTertiaryContainer = OnOliveContainer,
  background = WarmLimestoneBackground,
  onBackground = InkOnLimestone,
  surface = PapyrusSurface,
  onSurface = InkOnLimestone,
  surfaceVariant = WarmSandSurfaceVariant,
  onSurfaceVariant = MutedBronzeOnVariant,
  outline = HairlineOutline,
  outlineVariant = SubtleOutlineVariant,
)

@Composable
fun ElladaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
