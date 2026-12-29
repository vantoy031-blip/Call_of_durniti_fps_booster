package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FrameStabilitySnapshot
import com.example.ui.i18n.appString
import com.example.ui.theme.ChakraPetchFont
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.formatHz
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GamingCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  cornerRadius: Dp = 20.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val borderBrush = if (highlighted) {
    Brush.linearGradient(
      colors = listOf(
        NeonCyan.copy(alpha = 0.65f),
        ElectricBlue.copy(alpha = 0.45f),
        ObsidianBorder.copy(alpha = 0.5f),
      )
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        ObsidianBorder.copy(alpha = 0.9f),
        ObsidianBorder.copy(alpha = 0.45f),
      )
    )
  }

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .border(1.dp, borderBrush, RoundedCornerShape(cornerRadius)),
    color = if (highlighted) ObsidianCardElevated else ObsidianCard,
    shape = RoundedCornerShape(cornerRadius),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      content = content,
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(accentColor.copy(alpha = 0.14f))
      .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)), RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(13.dp),
      )
    } else {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(accentColor)
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
      ),
      color = accentColor,
      maxLines = 1,
    )
  }
}

@Composable
fun RefreshRateHeroGauge(
  currentHz: Float,
  maxHz: Int,
  availableTiers: List<Int>,
  resolutionText: String,
  modifier: Modifier = Modifier,
) {
  val cd = appString(R.string.cd_refresh_gauge)
  val scaleMax = maxOf(120, maxHz).toFloat()
  val targetSweepFraction = (currentHz / scaleMax).coerceIn(0.08f, 1f)
  val animatedSweep by animateFloatAsState(
    targetValue = targetSweepFraction,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "hz_gauge_sweep",
  )

  val pulse = rememberInfiniteTransition(label = "gauge_pulse")
  val glowAlpha by pulse.animateFloat(
    initialValue = 0.18f,
    targetValue = 0.40f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "glow_alpha",
  )

  Box(
    modifier = modifier
      .size(216.dp)
      .semantics { contentDescription = cd },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 14.dp.toPx()
      val innerPad = 20.dp.toPx()
      val arcSize = Size(size.width - innerPad * 2, size.height - innerPad * 2)
      val topLeft = Offset(innerPad, innerPad)
      val startAngle = 140f
      val maxSweep = 260f
      val center = Offset(size.width / 2f, size.height / 2f)

      // Subtle ambient radial glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(NeonCyan.copy(alpha = glowAlpha * 0.65f), Color.Transparent),
          center = center,
          radius = size.minDimension * 0.48f,
        ),
        radius = size.minDimension * 0.48f,
        center = center,
      )

      // Outer tactical dashed ring
      drawArc(
        color = ObsidianBorder.copy(alpha = 0.7f),
        startAngle = startAngle - 6f,
        sweepAngle = maxSweep + 12f,
        useCenter = false,
        topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
        size = Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()),
        style = Stroke(
          width = 1.5.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)),
        ),
      )

      // Track arc
      drawArc(
        color = Color(0xFF132033),
        startAngle = startAngle,
        sweepAngle = maxSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      // Soft neon bloom behind active arc
      drawArc(
        color = NeonCyan.copy(alpha = glowAlpha),
        startAngle = startAngle,
        sweepAngle = maxSweep * animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth + 10.dp.toPx(), cap = StrokeCap.Round),
      )

      // Active gradient sweep arc
      drawArc(
        brush = Brush.sweepGradient(
          colors = listOf(ElectricBlue, NeonCyan, Color(0xFF7CFFFF), ElectricBlue),
          center = center,
        ),
        startAngle = startAngle,
        sweepAngle = maxSweep * animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      // Precision tick marks for 0..maxHz
      val tickRadiusOuter = arcSize.width / 2f - strokeWidth * 0.85f
      val tickRadiusInner = tickRadiusOuter - 7.dp.toPx()
      val totalTicks = 24
      for (i in 0..totalTicks) {
        val frac = i.toFloat() / totalTicks
        val angleDeg = startAngle + maxSweep * frac
        val rad = Math.toRadians(angleDeg.toDouble())
        val isMajor = i % 6 == 0
        val start = Offset(
          center.x + (cos(rad) * (if (isMajor) tickRadiusInner - 3.dp.toPx() else tickRadiusInner)).toFloat(),
          center.y + (sin(rad) * (if (isMajor) tickRadiusInner - 3.dp.toPx() else tickRadiusInner)).toFloat(),
        )
        val end = Offset(
          center.x + (cos(rad) * tickRadiusOuter).toFloat(),
          center.y + (sin(rad) * tickRadiusOuter).toFloat(),
        )
        drawLine(
          color = if (frac <= animatedSweep) NeonCyan.copy(alpha = if (isMajor) 0.95f else 0.55f)
          else ObsidianBorder.copy(alpha = if (isMajor) 0.85f else 0.35f),
          start = start,
          end = end,
          strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
    }

    // Center digital readout
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = appString(R.string.dashboard_refresh_label),
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 9.sp,
          letterSpacing = 1.2.sp,
        ),
        color = TextMuted,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = formatHz(currentHz),
          fontFamily = ChakraPetchFont,
          fontWeight = FontWeight.Bold,
          fontSize = 52.sp,
          lineHeight = 52.sp,
          color = TextPrimary,
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = "Hz",
          fontFamily = ChakraPetchFont,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = NeonCyan,
          modifier = Modifier.padding(bottom = 8.dp),
        )
      }
      if (resolutionText.isNotBlank()) {
        Text(
          text = resolutionText,
          fontFamily = JetBrainsMonoFont,
          fontSize = 10.sp,
          color = TextSecondary,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      val tiersText = availableTiers.joinToString(" • ") { "${it}Hz" }
      Text(
        text = tiersText,
        fontFamily = JetBrainsMonoFont,
        fontSize = 9.5.sp,
        color = NeonCyan.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
fun LinearTelemetryBar(
  progress: Float,
  color: Color,
  modifier: Modifier = Modifier,
  height: Dp = 8.dp,
) {
  val animated by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
    label = "bar_progress",
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(RoundedCornerShape(50))
      .background(Color(0xFF132033))
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(animated)
        .height(height)
        .clip(RoundedCornerShape(50))
        .background(
          Brush.horizontalGradient(
            colors = listOf(ElectricBlue, color)
          )
        )
    )
  }
}

@Composable
fun FrameStabilityGraph(
  snapshot: FrameStabilitySnapshot,
  modifier: Modifier = Modifier,
) {
  val cd = appString(R.string.cd_frame_graph)
  val samples = snapshot.frameTimesMs
  val budgetMs = snapshot.targetBudgetMs.coerceAtLeast(4f)

  if (samples.isEmpty()) {
    Box(
      modifier = modifier
        .fillMaxWidth()
        .height(148.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF070C15))
        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = appString(R.string.monitor_frame_empty),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 24.dp),
      )
    }
    return
  }

  val maxDisplayMs = maxOf(budgetMs * 2.4f, samples.maxOrNull() ?: 24f, 20f).coerceAtMost(80f)

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(156.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(Color(0xFF060B14))
      .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
      .padding(horizontal = 10.dp, vertical = 12.dp)
      .semantics { contentDescription = cd }
  ) {
    val w = size.width
    val h = size.height

    // Subtle horizontal grid lines
    val gridLines = 3
    for (i in 0..gridLines) {
      val y = h * (i.toFloat() / gridLines)
      drawLine(
        color = ObsidianBorder.copy(alpha = 0.35f),
        start = Offset(0f, y),
        end = Offset(w, y),
        strokeWidth = 1.dp.toPx(),
      )
    }

    // Target VSYNC budget dashed reference line
    val budgetY = h - ((budgetMs / maxDisplayMs).coerceIn(0f, 1f) * h)
    drawLine(
      color = StatusOptimal.copy(alpha = 0.75f),
      start = Offset(0f, budgetY),
      end = Offset(w, budgetY),
      strokeWidth = 1.5.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
    )

    // Area + line path
    val stepX = if (samples.size > 1) w / (samples.size - 1) else w
    val linePath = Path()
    val fillPath = Path()

    samples.forEachIndexed { index, frameMs ->
      val x = index * stepX
      val y = h - ((frameMs / maxDisplayMs).coerceIn(0f, 1f) * h)
      if (index == 0) {
        linePath.moveTo(x, y)
        fillPath.moveTo(x, h)
        fillPath.lineTo(x, y)
      } else {
        linePath.lineTo(x, y)
        fillPath.lineTo(x, y)
      }
    }
    fillPath.lineTo((samples.size - 1) * stepX, h)
    fillPath.close()

    drawPath(
      path = fillPath,
      brush = Brush.verticalGradient(
        colors = listOf(NeonCyan.copy(alpha = 0.28f), Color.Transparent),
        startY = 0f,
        endY = h,
      ),
    )

    drawPath(
      path = linePath,
      color = NeonCyan,
      style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )

    // Highlight over-budget points
    samples.forEachIndexed { index, frameMs ->
      if (frameMs > budgetMs * 1.35f) {
        val x = index * stepX
        val y = h - ((frameMs / maxDisplayMs).coerceIn(0f, 1f) * h)
        val dotColor = if (frameMs > budgetMs * 2f) StatusCritical else StatusWarning
        drawCircle(
          color = dotColor,
          radius = 3.2.dp.toPx(),
          center = Offset(x, y),
        )
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .width(3.dp)
          .height(16.dp)
          .clip(RoundedCornerShape(50))
          .background(Brush.verticalGradient(listOf(NeonCyan, ElectricBlue)))
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
    }
    trailing?.invoke()
  }
}
