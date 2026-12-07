package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Draws a crisp classical Greek Meander (key pattern) border strip.
 */
@Composable
fun GreekMeanderStrip(
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
) {
  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(14.dp)
  ) {
    val unit = size.height
    val step = unit * 1.4f
    val count = (size.width / step).toInt().coerceAtLeast(1)
    val strokeWidth = 1.6.dp.toPx()

    val path = Path()
    for (i in 0 until count) {
      val x0 = i * step
      val y0 = strokeWidth
      val yBot = size.height - strokeWidth
      val midX = x0 + step * 0.55f
      val innerX = x0 + step * 0.25f
      val midY = size.height * 0.52f

      path.moveTo(x0, yBot)
      path.lineTo(x0, y0)
      path.lineTo(x0 + step * 0.85f, y0)
      path.lineTo(x0 + step * 0.85f, yBot * 0.72f)
      path.lineTo(midX, yBot * 0.72f)
      path.lineTo(midX, midY)
      path.lineTo(innerX, midY)
      path.lineTo(innerX, yBot)
    }

    drawPath(
      path = path,
      color = color,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Square, join = StrokeJoin.Miter),
    )
    drawLine(
      color = color.copy(alpha = color.alpha * 0.5f),
      start = Offset(0f, size.height - strokeWidth / 2f),
      end = Offset(size.width, size.height - strokeWidth / 2f),
      strokeWidth = strokeWidth * 0.7f,
    )
  }
}

@Composable
fun StudyStatusActions(
  itemId: String,
  isMastered: Boolean,
  isBookmarked: Boolean,
  onToggleMastered: () -> Unit,
  onToggleBookmark: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onToggleBookmark,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("bookmark_$itemId"),
    ) {
      Icon(
        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
        contentDescription = stringResource(R.string.cd_bookmark_toggle),
        tint = if (isBookmarked) {
          MaterialTheme.colorScheme.secondary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(22.dp),
      )
    }

    IconButton(
      onClick = onToggleMastered,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("master_$itemId"),
    ) {
      Icon(
        imageVector = if (isMastered) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline,
        contentDescription = stringResource(R.string.cd_mastered_toggle),
        tint = if (isMastered) {
          MaterialTheme.colorScheme.tertiary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
fun PillTag(
  text: String,
  containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = containerColor,
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
      )
    }
  }
}
