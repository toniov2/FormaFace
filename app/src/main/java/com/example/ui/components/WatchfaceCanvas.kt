package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BackgroundEffect
import com.example.model.ClockLayoutStyle
import com.example.model.ComplicationType
import com.example.model.ComplicationWidgetStyle
import com.example.model.M3PalettePreset
import com.example.model.M3ShapeStyle
import com.example.model.SecondsStyle
import com.example.model.WatchShortcutAction
import com.example.model.WatchfaceConfig
import com.example.model.WatchfaceFontStyle
import com.example.ui.PreviewTelemetry
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Lightweight, zero-timer, zero-AnimatedContent thumbnail preview used inside scrolling grids so
 * scrolling 16+ watchfaces maintains 120 FPS with zero frame drops.
 */
@Composable
fun WatchfaceThumbnailPreview(
  config: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  hour24: Int,
  minute: Int,
  dateShort: String,
  modifier: Modifier = Modifier,
) {
  val hourDisplay =
    if (config.use24Hour) hour24 else ((hour24 % 12).let { if (it == 0) 12 else it })
  val digitWeight = config.resolveDigitWeight()

  Box(
    modifier =
      modifier
        .aspectRatio(390f / 450f)
        .clip(RoundedCornerShape(22.dp))
        .background(Color.Black),
  ) {
    if (telemetry.isAodPreview) {
      PixelMonochromeAodScreen(
        config = config,
        hourDisplay = hourDisplay,
        hour24 = hour24,
        minute = minute,
        dateShort = dateShort,
        batteryPercent = telemetry.simulatedBattery,
        digitWeight = digitWeight,
        aodAlpha = config.aodBrightness.coerceIn(0.45f, 0.85f),
      )
    } else {
      WatchfaceActiveBody(
        config = config,
        telemetry = telemetry,
        hour24 = hour24,
        hourDisplay = hourDisplay,
        minute = minute,
        second = 0,
        secProgress = 0f,
        dateShort = dateShort,
        digitWeight = digitWeight,
        onShortcutClick = null,
      )
    }
  }
}

/**
 * Interactive Redmi Watch 6 Active (390x450 1.85" AMOLED) bezel + authentic Google Pixel Watch
 * aesthetics + Material 3 Expressive shapes + clickable complication shortcuts + strict monochrome
 * black-and-white low-OPR Always-On Display (AOD).
 */
@Composable
fun RedmiWatch6ActivePreview(
  config: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  modifier: Modifier = Modifier,
  showHardwareBezel: Boolean = true,
  onCrownTap: (() -> Unit)? = null,
  onWatchTap: (() -> Unit)? = null,
  onShortcutClick: ((WatchShortcutAction) -> Unit)? = null,
) {
  val needsSecondTick =
    !telemetry.isAodPreview && (config.secondsStyle != SecondsStyle.HIDDEN || config.pulseColon)
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(needsSecondTick) {
    while (true) {
      val current = System.currentTimeMillis()
      nowMillis = current
      val waitMs =
        if (needsSecondTick) {
          1000L - (current % 1000L)
        } else {
          60_000L - (current % 60_000L)
        }
      delay(waitMs.coerceAtLeast(150L))
    }
  }

  val haptic = LocalHapticFeedback.current
  val aodAlpha by
    animateFloatAsState(
      targetValue = if (telemetry.isAodPreview) config.aodBrightness.coerceIn(0.45f, 0.85f) else 1f,
      animationSpec = tween(220, easing = FastOutSlowInEasing),
      label = "aod_alpha",
    )

  val wakeScale by
    animateFloatAsState(
      targetValue = if (telemetry.isAodPreview) 0.985f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "wake_scale",
    )

  val watchDesc = stringResource(R.string.cd_watch_preview)
  val crownDesc = stringResource(R.string.cd_crown_button)

  if (!showHardwareBezel) {
    Box(
      modifier =
        modifier
          .aspectRatio(390f / 450f)
          .clip(RoundedCornerShape(24.dp))
          .background(Color.Black)
          .then(if (onWatchTap != null) Modifier.clickable(onClick = onWatchTap) else Modifier)
          .semantics { contentDescription = watchDesc },
    ) {
      WatchfaceScreenContent(
        config = config,
        telemetry = telemetry,
        nowMillis = nowMillis,
        aodAlpha = aodAlpha,
        onShortcutClick = onShortcutClick,
      )
    }
    return
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier =
      modifier
        .graphicsLayer {
          scaleX = wakeScale
          scaleY = wakeScale
        }
        .semantics { contentDescription = watchDesc },
  ) {
    Box(
      modifier =
        Modifier.width(220.dp)
          .aspectRatio(390f / 450f)
          .clip(RoundedCornerShape(44.dp))
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF3E4456), Color(0xFF141720), Color(0xFF282D3B)),
            ),
          )
          .border(1.2.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(44.dp))
          .padding(8.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .clip(RoundedCornerShape(36.dp))
            .background(Color.Black)
            .then(
              if (onWatchTap != null) {
                Modifier.clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = onWatchTap,
                )
              } else {
                Modifier
              },
            ),
      ) {
        WatchfaceScreenContent(
          config = config,
          telemetry = telemetry,
          nowMillis = nowMillis,
          aodAlpha = aodAlpha,
          onShortcutClick = onShortcutClick,
        )
      }
    }

    if (onCrownTap != null) {
      Box(
        contentAlignment = Alignment.CenterStart,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clickable {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              onCrownTap()
            }
            .semantics { contentDescription = crownDesc },
      ) {
        Box(
          modifier =
            Modifier.width(6.dp)
              .height(36.dp)
              .clip(RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
              .background(
                Brush.verticalGradient(
                  listOf(Color(0xFF5A637B), Color(0xFF2B3040), Color(0xFF4C546B)),
                ),
              ),
        )
      }
    }
  }
}

private fun WatchfaceConfig.resolveDigitWeight(): FontWeight =
  when (fontStyle) {
    WatchfaceFontStyle.PIXEL_BLACK ->
      if (digitWeight > 0.55f) FontWeight.ExtraBold else FontWeight.Bold
    WatchfaceFontStyle.SYSTEM_BOLD ->
      if (digitWeight > 0.55f) FontWeight.Bold else FontWeight.SemiBold
    WatchfaceFontStyle.OUTFIT_MODERN -> FontWeight.Medium
    WatchfaceFontStyle.RUBIK_ROUNDED -> FontWeight.SemiBold
  }

@Composable
private fun WatchfaceScreenContent(
  config: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  nowMillis: Long,
  aodAlpha: Float,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
  val hour24 = cal.get(Calendar.HOUR_OF_DAY)
  val hourDisplay =
    if (config.use24Hour) hour24 else ((hour24 % 12).let { if (it == 0) 12 else it })
  val minute = cal.get(Calendar.MINUTE)
  val second = cal.get(Calendar.SECOND)
  val secProgress = second / 59f
  val dateShort = remember(cal.get(Calendar.DAY_OF_YEAR)) { formatRuShortDate(cal) }
  val digitWeight = config.resolveDigitWeight()

  AnimatedContent(
    targetState = telemetry.isAodPreview,
    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
    label = "aod_mode_switch",
  ) { isAod ->
    if (isAod) {
      PixelMonochromeAodScreen(
        config = config,
        hourDisplay = hourDisplay,
        hour24 = hour24,
        minute = minute,
        dateShort = dateShort,
        batteryPercent = telemetry.simulatedBattery,
        digitWeight = digitWeight,
        aodAlpha = aodAlpha,
      )
    } else {
      WatchfaceActiveBody(
        config = config,
        telemetry = telemetry,
        hour24 = hour24,
        hourDisplay = hourDisplay,
        minute = minute,
        second = second,
        secProgress = secProgress,
        dateShort = dateShort,
        digitWeight = digitWeight,
        onShortcutClick = onShortcutClick,
      )
    }
  }
}

@Composable
private fun WatchfaceActiveBody(
  config: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  hour24: Int,
  hourDisplay: Int,
  minute: Int,
  second: Int,
  secProgress: Float,
  dateShort: String,
  digitWeight: FontWeight,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val palette = config.resolvedPalette()
  val colonVisible = !config.pulseColon || (second % 2 == 0)

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(palette.background),
  ) {
        val compact = maxWidth < 175.dp

        if (config.backgroundEffect == BackgroundEffect.CUSTOM_PHOTO && !config.customPhotoUri.isNullOrBlank()) {
          AsyncImage(
            model = config.customPhotoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.64f)),
                  ),
                ),
          )
        } else {
          WatchStaticBackgroundCanvas(effect = config.backgroundEffect, palette = palette)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
          if (
            config.showOrbitalRings &&
              config.layoutStyle != ClockLayoutStyle.BENTO_GRID &&
              config.layoutStyle != ClockLayoutStyle.KINETIC_RING
          ) {
            val radius = min(size.width, size.height) * 0.455f
            drawCircle(
              color = Color.White.copy(alpha = 0.08f),
              radius = radius,
              style = Stroke(width = 1.6f),
            )
          }

          when (config.secondsStyle) {
            SecondsStyle.RING_1HZ -> {
              val pad = size.width * 0.044f
              val d = min(size.width, size.height) - pad * 2f
              val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
              drawArc(
                color = palette.primary.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = tl,
                size = Size(d, d),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
              )
              drawArc(
                color = palette.primary.copy(alpha = 0.88f),
                startAngle = -90f,
                sweepAngle = (second / 60f) * 360f,
                useCenter = false,
                topLeft = tl,
                size = Size(d, d),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round),
              )
            }
            SecondsStyle.DISCRETE_TICKS -> {
              val angle = ((second / 60f) * 2f * PI.toFloat()) - (PI.toFloat() / 2f)
              val r = min(size.width, size.height) * 0.458f
              val cx = size.width / 2f + cos(angle) * r
              val cy = size.height / 2f + sin(angle) * r
              drawCircle(
                color = palette.primary.copy(alpha = 0.92f),
                radius = size.width * 0.017f,
                center = Offset(cx, cy),
              )
            }
            else -> Unit
          }
        }

        when (config.layoutStyle) {
          ClockLayoutStyle.STACKED_EXPRESSIVE ->
            PixelBigTimeLayout(
              config = config,
              palette = palette,
              hour = hourDisplay,
              minute = minute,
              second = second,
              secProgress = secProgress,
              dateShort = dateShort,
              digitWeight = digitWeight,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )

          ClockLayoutStyle.PILL_SPLIT ->
            PixelShapesM3Layout(
              config = config,
              palette = palette,
              hour = hourDisplay,
              minute = minute,
              second = second,
              secProgress = secProgress,
              dateShort = dateShort,
              digitWeight = digitWeight,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )

          ClockLayoutStyle.ANALOG_CAPSULE ->
            PixelPilotAnalogLayout(
              config = config,
              palette = palette,
              hour24 = hour24,
              minute = minute,
              second = second,
              dateShort = dateShort,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )

          ClockLayoutStyle.KINETIC_RING ->
            PixelConcentricLayout(
              config = config,
              palette = palette,
              hour = hourDisplay,
              minute = minute,
              second = second,
              colonVisible = colonVisible,
              dateShort = dateShort,
              digitWeight = digitWeight,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )

          ClockLayoutStyle.BENTO_GRID ->
            PixelModularLayout(
              config = config,
              palette = palette,
              hour = hourDisplay,
              minute = minute,
              colonVisible = colonVisible,
              dateShort = dateShort,
              digitWeight = digitWeight,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )

          ClockLayoutStyle.EDITORIAL_MINIMAL ->
            PixelMinimalLayout(
              config = config,
              palette = palette,
              hour = hourDisplay,
              minute = minute,
              secProgress = secProgress,
              dateShort = dateShort,
              digitWeight = digitWeight,
              telemetry = telemetry,
              compact = compact,
              onShortcutClick = onShortcutClick,
            )
        }
      }
    }

/**
 * Pure monochrome Always-On Display (AOD): strictly #000000 + clean white/grey outlines/digits.
 */
@Composable
private fun PixelMonochromeAodScreen(
  config: WatchfaceConfig,
  hourDisplay: Int,
  hour24: Int,
  minute: Int,
  dateShort: String,
  batteryPercent: Int,
  digitWeight: FontWeight,
  aodAlpha: Float,
) {
  val monoPrimary = Color(0xFFEDEDED)
  val monoSecondary = Color(0xFF8C8C92)
  val monoOutline = Color(0xFF3A3A40)

  BoxWithConstraints(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black)
        .graphicsLayer { alpha = aodAlpha },
  ) {
    val compact = maxWidth < 175.dp

    if (config.layoutStyle == ClockLayoutStyle.ANALOG_CAPSULE) {
      Canvas(modifier = Modifier.fillMaxSize().padding(if (compact) 12.dp else 16.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = min(size.width, size.height) * 0.43f

        for (i in 0 until 12) {
          val a = (i * 30f - 90f) * (PI / 180f).toFloat()
          val p1 = Offset(center.x + cos(a) * r * 0.87f, center.y + sin(a) * r * 0.87f)
          val p2 = Offset(center.x + cos(a) * r * 0.96f, center.y + sin(a) * r * 0.96f)
          drawLine(
            color = if (i % 3 == 0) monoSecondary else monoOutline,
            start = p1,
            end = p2,
            strokeWidth = if (i % 3 == 0) 3.2f else 1.8f,
            cap = StrokeCap.Round,
          )
        }

        val hourAngle = (((hour24 % 12) + minute / 60f) * 30f - 90f) * (PI / 180f).toFloat()
        drawLine(
          color = monoPrimary,
          start = center,
          end = Offset(center.x + cos(hourAngle) * r * 0.48f, center.y + sin(hourAngle) * r * 0.48f),
          strokeWidth = size.width * 0.042f,
          cap = StrokeCap.Round,
        )

        val minAngle = (minute * 6f - 90f) * (PI / 180f).toFloat()
        drawLine(
          color = monoPrimary,
          start = center,
          end = Offset(center.x + cos(minAngle) * r * 0.74f, center.y + sin(minAngle) * r * 0.74f),
          strokeWidth = size.width * 0.026f,
          cap = StrokeCap.Round,
        )

        drawCircle(color = Color.Black, radius = size.width * 0.024f, center = center)
        drawCircle(
          color = monoPrimary,
          radius = size.width * 0.026f,
          center = center,
          style = Stroke(width = 2.5f),
        )
      }

      Text(
        text = dateShort,
        style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
        fontWeight = FontWeight.Medium,
        fontSize = if (compact) 10.sp else 12.sp,
        color = monoSecondary,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (compact) 14.dp else 20.dp),
      )
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(14.dp),
      ) {
        Text(
          text = dateShort,
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Medium,
          fontSize = if (compact) 10.sp else 13.sp,
          letterSpacing = 0.8.sp,
          color = monoSecondary,
        )
        Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
        Text(
          text = hourDisplay.toString().padStart(2, '0'),
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = digitWeight,
          fontSize = if (compact) 38.sp else 54.sp,
          lineHeight = if (compact) 34.sp else 48.sp,
          letterSpacing = (-1.5).sp,
          color = monoPrimary,
        )
        Text(
          text = minute.toString().padStart(2, '0'),
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Medium,
          fontSize = if (compact) 38.sp else 54.sp,
          lineHeight = if (compact) 34.sp else 48.sp,
          letterSpacing = (-1.5).sp,
          color = monoSecondary,
        )
        Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
        Text(
          text = "$batteryPercent%",
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Normal,
          fontSize = if (compact) 10.sp else 12.sp,
          color = monoSecondary,
        )
      }
    }
  }
}

@Composable
private fun WatchStaticBackgroundCanvas(effect: BackgroundEffect, palette: M3PalettePreset) {
  if (effect == BackgroundEffect.AMOLED_PURE || effect == BackgroundEffect.CUSTOM_PHOTO) return

  Spacer(
    modifier =
      Modifier.fillMaxSize().drawWithCache {
        when (effect) {
          BackgroundEffect.RADIAL_GLOW -> {
            val brush =
              Brush.radialGradient(
                colors = listOf(palette.primaryContainer.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(size.width * 0.50f, size.height * 0.45f),
                radius = size.width * 0.72f,
              )
            onDrawBehind { drawCircle(brush = brush) }
          }
          BackgroundEffect.TONAL_MESH -> {
            val brush =
              Brush.verticalGradient(
                listOf(
                  palette.surfaceContainer.copy(alpha = 0.85f),
                  Color.Black,
                  palette.primaryContainer.copy(alpha = 0.25f),
                ),
              )
            onDrawBehind { drawRect(brush = brush) }
          }
          BackgroundEffect.AURORA_WAVES -> {
            val path = Path().apply {
              moveTo(0f, size.height * 0.66f)
              quadraticTo(size.width * 0.35f, size.height * 0.58f, size.width * 0.68f, size.height * 0.68f)
              quadraticTo(size.width * 0.88f, size.height * 0.73f, size.width, size.height * 0.63f)
              lineTo(size.width, size.height)
              lineTo(0f, size.height)
              close()
            }
            val brush =
              Brush.verticalGradient(
                listOf(palette.primaryContainer.copy(alpha = 0.30f), Color.Transparent),
              )
            onDrawBehind { drawPath(path = path, brush = brush) }
          }
          BackgroundEffect.DOT_MATRIX -> {
            val w = size.width
            val h = size.height
            val step = (w / 11f).coerceAtLeast(13f)
            val points = buildList {
              var y = step * 0.7f
              while (y < h) {
                var x = step * 0.7f
                while (x < w) {
                  add(Offset(x, y))
                  x += step
                }
                y += step
              }
            }
            val dotColor = palette.primary.copy(alpha = 0.10f)
            onDrawBehind {
              points.forEach { pt -> drawCircle(color = dotColor, radius = 1.6f, center = pt) }
            }
          }
          BackgroundEffect.AMOLED_PURE, BackgroundEffect.CUSTOM_PHOTO -> onDrawBehind {}
        }
      },
  )
}

/**
 * 1. Google Pixel Watch "Big Time": giant geometric tabular numerals framed inside an expressive M3
 * shape with balanced negative space and clickable shortcut complications.
 */
@Composable
private fun PixelBigTimeLayout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour: Int,
  minute: Int,
  second: Int,
  secProgress: Float,
  dateShort: String,
  digitWeight: FontWeight,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val pad = if (compact) 10.dp else 13.dp

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxSize().padding(pad),
  ) {
    if (config.showDatePill) {
      ComplicationBadge(
        type = config.topComplication,
        shortcut = config.topShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
      )
    } else {
      Spacer(Modifier.height(4.dp))
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
      CachedM3ShapeCanvas(
        shape = config.shapeStyle,
        color = palette.primaryContainer.copy(alpha = 0.34f),
        cornerRoundness = config.cornerRoundness,
        modifier = Modifier.fillMaxSize(0.88f),
      )
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = hour.toString().padStart(2, '0'),
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = digitWeight,
          fontSize = if (compact) 46.sp else 64.sp,
          lineHeight = if (compact) 40.sp else 54.sp,
          letterSpacing = (-2.2).sp,
          color = palette.primary,
        )
        if (config.showWavyDivider) {
          Box(
            modifier =
              Modifier.padding(vertical = 2.dp)
                .width(if (compact) 26.dp else 36.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(palette.tertiary.copy(alpha = 0.72f)),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = minute.toString().padStart(2, '0'),
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 46.sp else 64.sp,
            lineHeight = if (compact) 40.sp else 54.sp,
            letterSpacing = (-2.2).sp,
            color = palette.onSurface,
          )
          if (config.secondsStyle == SecondsStyle.DIGITAL_BADGE) {
            Spacer(Modifier.width(4.dp))
            SecondsSmallText(second = second, palette = palette, compact = compact)
          }
        }
      }
    }

    if (config.secondsStyle == SecondsStyle.CAPSULE_BAR) {
      CapsuleSecondsBar(progress = secProgress, palette = palette)
      Spacer(Modifier.height(4.dp))
    }

    Row(
      horizontalArrangement = Arrangement.SpaceEvenly,
      modifier = Modifier.fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.bottomLeftComplication,
        shortcut = config.bottomLeftShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
      ComplicationBadge(
        type = config.bottomRightComplication,
        shortcut = config.bottomRightShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

/**
 * 2. Material 3 Expressive "Pixel Shapes M3": places actual M3 expressive geometries behind the
 * hours & minutes digits so all 15 geometric shapes shine vividly on the watchface.
 */
@Composable
private fun PixelShapesM3Layout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour: Int,
  minute: Int,
  second: Int,
  secProgress: Float,
  dateShort: String,
  digitWeight: FontWeight,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val pad = if (compact) 9.dp else 12.dp

  Column(
    verticalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxSize().padding(pad),
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.topComplication,
        shortcut = config.topShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
      )
      if (config.secondsStyle == SecondsStyle.DIGITAL_BADGE) {
        SecondsSmallText(second = second, palette = palette, compact = compact)
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.weight(1f).aspectRatio(1f),
      ) {
        CachedM3ShapeCanvas(
          shape = config.shapeStyle,
          color = palette.primaryContainer.copy(alpha = 0.78f),
          cornerRoundness = config.cornerRoundness,
          modifier = Modifier.fillMaxSize(),
        )
        Text(
          text = hour.toString().padStart(2, '0'),
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = digitWeight,
          fontSize = if (compact) 34.sp else 46.sp,
          letterSpacing = (-1.5).sp,
          color = palette.primary,
        )
      }

      val companionShape =
        if (config.shapeStyle == M3ShapeStyle.CIRCLE) M3ShapeStyle.SQUIRCLE else config.shapeStyle
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.weight(1f).aspectRatio(1f),
      ) {
        CachedM3ShapeCanvas(
          shape = companionShape,
          color = palette.surfaceContainer.copy(alpha = 0.94f),
          cornerRoundness = config.cornerRoundness,
          modifier = Modifier.fillMaxSize(),
        )
        Text(
          text = minute.toString().padStart(2, '0'),
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Bold,
          fontSize = if (compact) 34.sp else 46.sp,
          letterSpacing = (-1.5).sp,
          color = palette.onSurface,
        )
      }
    }

    if (config.secondsStyle == SecondsStyle.CAPSULE_BAR) {
      CapsuleSecondsBar(progress = secProgress, palette = palette)
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.bottomLeftComplication,
        shortcut = config.bottomLeftShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
      ComplicationBadge(
        type = config.bottomRightComplication,
        shortcut = config.bottomRightShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

/**
 * 3. Google Pixel Watch "Pilot / Analog Shapes": geometric center M3 shape medallion + bold 12
 * baton ticks + Pixel tapered hands + clickable shortcuts.
 */
@Composable
private fun PixelPilotAnalogLayout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour24: Int,
  minute: Int,
  second: Int,
  dateShort: String,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val pad = if (compact) 10.dp else 13.dp
  Box(modifier = Modifier.fillMaxSize().padding(pad)) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val r = min(size.width, size.height) * 0.43f

      // Centered Expressive M3 geometric dial medallion
      drawM3ExpressiveShape(
        shape = config.shapeStyle,
        color = palette.primaryContainer.copy(alpha = 0.34f),
        cornerRoundness = config.cornerRoundness,
      )

      // 60 fine minute ticks + 12 bold Pixel baton markers
      for (i in 0 until 60) {
        val a = (i * 6f - 90f) * (PI / 180f).toFloat()
        if (i % 5 == 0) {
          val isCardinal = i % 15 == 0
          val p1 =
            Offset(
              center.x + cos(a) * r * (if (isCardinal) 0.80f else 0.84f),
              center.y + sin(a) * r * (if (isCardinal) 0.80f else 0.84f),
            )
          val p2 = Offset(center.x + cos(a) * r * 0.96f, center.y + sin(a) * r * 0.96f)
          drawLine(
            color = if (isCardinal) palette.primary else palette.onSurface.copy(alpha = 0.55f),
            start = p1,
            end = p2,
            strokeWidth = if (isCardinal) 5.5f else 3.0f,
            cap = StrokeCap.Round,
          )
        } else {
          drawCircle(
            color = palette.onSurface.copy(alpha = 0.22f),
            radius = 1.4f,
            center = Offset(center.x + cos(a) * r * 0.92f, center.y + sin(a) * r * 0.92f),
          )
        }
      }

      // Broad Pixel Capsule Hour Hand
      val hourAngle = (((hour24 % 12) + minute / 60f) * 30f - 90f) * (PI / 180f).toFloat()
      drawLine(
        color = palette.onSurface,
        start = center,
        end = Offset(center.x + cos(hourAngle) * r * 0.46f, center.y + sin(hourAngle) * r * 0.46f),
        strokeWidth = size.width * 0.056f,
        cap = StrokeCap.Round,
      )

      // Contrasting Pixel Minute Hand
      val minAngle = (minute * 6f - 90f) * (PI / 180f).toFloat()
      drawLine(
        color = palette.primary,
        start = center,
        end = Offset(center.x + cos(minAngle) * r * 0.76f, center.y + sin(minAngle) * r * 0.76f),
        strokeWidth = size.width * 0.032f,
        cap = StrokeCap.Round,
      )

      if (config.secondsStyle != SecondsStyle.HIDDEN) {
        val secAngle = (second * 6f - 90f) * (PI / 180f).toFloat()
        drawLine(
          color = palette.tertiary.copy(alpha = 0.90f),
          start = center,
          end = Offset(center.x + cos(secAngle) * r * 0.85f, center.y + sin(secAngle) * r * 0.85f),
          strokeWidth = 2.4f,
          cap = StrokeCap.Round,
        )
      }

      drawCircle(color = palette.primary, radius = size.width * 0.032f, center = center)
      drawCircle(color = Color.Black, radius = size.width * 0.014f, center = center)
    }

    if (config.showDatePill) {
      ComplicationBadge(
        type = config.topComplication,
        shortcut = config.topShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }

    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.bottomLeftComplication,
        shortcut = config.bottomLeftShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
      ComplicationBadge(
        type = config.bottomRightComplication,
        shortcut = config.bottomRightShortcut,
        style = config.complicationStyle,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

/**
 * 4. Authentic Google Pixel Watch "Concentric": triple nested precision dial rings (outer minute
 * scale + secondary active arc + inner battery/accent ring) around a crisp Pixel digital cutout.
 */
@Composable
private fun PixelConcentricLayout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour: Int,
  minute: Int,
  second: Int,
  colonVisible: Boolean,
  dateShort: String,
  digitWeight: FontWeight,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val stepProgress = (telemetry.simulatedSteps / 10_000f).coerceIn(0.08f, 1f)
  val batteryProgress = (telemetry.simulatedBattery / 100f).coerceIn(0.05f, 1f)

  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(10.dp)) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val outerDiameter = min(size.width, size.height) * 0.90f
      val outerR = outerDiameter / 2f

      // Subtle M3 shape halo in deep center if non-circle shape chosen
      if (config.shapeStyle != M3ShapeStyle.CIRCLE) {
        drawM3ExpressiveShape(
          shape = config.shapeStyle,
          color = palette.primaryContainer.copy(alpha = 0.24f),
          cornerRoundness = config.cornerRoundness,
        )
      }

      // Ring 1 (Outermost): 60 Concentric tick track rotated gently with current minute
      for (i in 0 until 60) {
        val deg = (i * 6f) - (minute * 6f) - 90f
        val rad = deg * (PI / 180f).toFloat()
        val isMajor = i % 5 == 0
        val innerFactor = if (isMajor) 0.885f else 0.935f
        val activeHighlight = (i == 0 || i == 15 || i == 30 || i == 45)
        drawLine(
          color =
            when {
              activeHighlight -> palette.primary
              isMajor -> Color.White.copy(alpha = 0.65f)
              else -> Color.White.copy(alpha = 0.22f)
            },
          start = Offset(center.x + cos(rad) * outerR * innerFactor, center.y + sin(rad) * outerR * innerFactor),
          end = Offset(center.x + cos(rad) * outerR, center.y + sin(rad) * outerR),
          strokeWidth = if (isMajor) 3.0f else 1.5f,
          cap = StrokeCap.Round,
        )
      }

      // Ring 2: Active Progress Concentric Arc (Steps)
      val ring2Inset = outerR * 0.16f
      val ring2D = outerDiameter - ring2Inset * 2f
      val ring2TL = Offset(center.x - ring2D / 2f, center.y - ring2D / 2f)
      val ring2Stroke = size.width * 0.032f
      drawArc(
        color = palette.primaryContainer.copy(alpha = 0.55f),
        startAngle = -72f,
        sweepAngle = 324f,
        useCenter = false,
        topLeft = ring2TL,
        size = Size(ring2D, ring2D),
        style = Stroke(width = ring2Stroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = palette.primary,
        startAngle = -72f,
        sweepAngle = 324f * stepProgress,
        useCenter = false,
        topLeft = ring2TL,
        size = Size(ring2D, ring2D),
        style = Stroke(width = ring2Stroke, cap = StrokeCap.Round),
      )

      // Ring 3 (Inner): Tertiary Accent / Battery Arc
      val ring3Inset = ring2Inset + ring2Stroke * 1.75f
      val ring3D = outerDiameter - ring3Inset * 2f
      val ring3TL = Offset(center.x - ring3D / 2f, center.y - ring3D / 2f)
      drawArc(
        color = palette.tertiaryContainer.copy(alpha = 0.48f),
        startAngle = 110f,
        sweepAngle = 290f,
        useCenter = false,
        topLeft = ring3TL,
        size = Size(ring3D, ring3D),
        style = Stroke(width = ring2Stroke * 0.70f, cap = StrokeCap.Round),
      )
      drawArc(
        color = palette.tertiary,
        startAngle = 110f,
        sweepAngle = 290f * batteryProgress,
        useCenter = false,
        topLeft = ring3TL,
        size = Size(ring3D, ring3D),
        style = Stroke(width = ring2Stroke * 0.70f, cap = StrokeCap.Round),
      )

      // Concentric highlight pill framing the active readout window on the right/center
      val pillW = outerR * 1.15f
      val pillH = outerR * 0.54f
      drawRoundRect(
        color = palette.surfaceContainer.copy(alpha = 0.88f),
        topLeft = Offset(center.x - pillW / 2f, center.y - pillH / 2f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
      )
      drawRoundRect(
        color = palette.primary.copy(alpha = 0.55f),
        topLeft = Offset(center.x - pillW / 2f, center.y - pillH / 2f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
        style = Stroke(width = 2.0f),
      )
    }

    // Interactive Top Slot (tappable shortcut)
    ComplicationBadge(
      type = config.topComplication,
      shortcut = config.topShortcut,
      style = ComplicationWidgetStyle.ICON_BADGE,
      palette = palette,
      telemetry = telemetry,
      dateShort = dateShort,
      compact = compact,
      onShortcutClick = onShortcutClick,
      modifier = Modifier.align(Alignment.TopCenter).padding(top = if (compact) 16.dp else 22.dp),
    )

    // Centered Concentric Time Window
    Row(verticalAlignment = Alignment.CenterVertically) {
      val sep = if (colonVisible) ":" else " "
      Text(
        text = "${hour.toString().padStart(2, '0')}$sep${minute.toString().padStart(2, '0')}",
        style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
        fontWeight = digitWeight,
        fontSize = if (compact) 25.sp else 35.sp,
        letterSpacing = (-1).sp,
        color = palette.onSurface,
      )
      if (config.secondsStyle == SecondsStyle.DIGITAL_BADGE) {
        Spacer(Modifier.width(4.dp))
        SecondsSmallText(second = second, palette = palette, compact = compact)
      }
    }

    // Interactive Bottom Slot (tappable shortcut)
    Row(
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (compact) 12.dp else 18.dp),
    ) {
      ComplicationBadge(
        type = config.bottomLeftComplication,
        shortcut = config.bottomLeftShortcut,
        style = ComplicationWidgetStyle.ICON_BADGE,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
      )
      Spacer(Modifier.width(8.dp))
      ComplicationBadge(
        type = config.bottomRightComplication,
        shortcut = config.bottomRightShortcut,
        style = ComplicationWidgetStyle.ICON_BADGE,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
      )
    }
  }
}

/**
 * 5. Google Pixel Watch "Modular II": tonal bento modules with quick interactive complication tiles.
 */
@Composable
private fun PixelModularLayout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour: Int,
  minute: Int,
  colonVisible: Boolean,
  dateShort: String,
  digitWeight: FontWeight,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val pad = if (compact) 8.dp else 12.dp
  val corner = (18f * config.cornerRoundness + 6f).dp
  val sep = if (colonVisible) ":" else " "
  val tileColor = palette.surfaceContainer.copy(alpha = 0.88f)
  val tileBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))

  Column(
    verticalArrangement = Arrangement.spacedBy(5.dp),
    modifier = Modifier.fillMaxSize().padding(pad),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.weight(1.18f).fillMaxWidth(),
    ) {
      Surface(
        shape = RoundedCornerShape(corner),
        color = tileColor,
        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.32f)),
        modifier = Modifier.weight(1.65f).fillMaxHeight(),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "${hour.toString().padStart(2, '0')}$sep${minute.toString().padStart(2, '0')}",
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = digitWeight,
            fontSize = if (compact) 25.sp else 35.sp,
            letterSpacing = (-1).sp,
            color = palette.primary,
          )
        }
      }
      Surface(
        onClick = { onShortcutClick?.invoke(WatchShortcutAction.CALENDAR) },
        enabled = onShortcutClick != null,
        shape = RoundedCornerShape(corner),
        color = tileColor,
        border = tileBorder,
        modifier = Modifier.weight(0.85f).fillMaxHeight(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = dateShort.substringBefore(" "),
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 11.sp else 13.sp,
            color = palette.tertiary,
          )
          Text(
            text = dateShort.substringAfter(" "),
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 16.sp else 20.sp,
            color = palette.onSurface,
          )
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.weight(0.92f).fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.topComplication,
        shortcut = config.topShortcut,
        style = ComplicationWidgetStyle.EXPRESSIVE_CARD,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      ComplicationBadge(
        type = ComplicationType.BATTERY,
        shortcut = WatchShortcutAction.BATTERY,
        style = ComplicationWidgetStyle.EXPRESSIVE_CARD,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.weight(0.92f).fillMaxWidth(),
    ) {
      ComplicationBadge(
        type = config.bottomLeftComplication,
        shortcut = config.bottomLeftShortcut,
        style = ComplicationWidgetStyle.EXPRESSIVE_CARD,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      ComplicationBadge(
        type = config.bottomRightComplication,
        shortcut = config.bottomRightShortcut,
        style = ComplicationWidgetStyle.EXPRESSIVE_CARD,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }
  }
}

/**
 * 6. Google Pixel Watch "Minimal": clean editorial asymmetry with M3 shape silhouette + clickable
 * shortcut badges.
 */
@Composable
private fun PixelMinimalLayout(
  config: WatchfaceConfig,
  palette: M3PalettePreset,
  hour: Int,
  minute: Int,
  secProgress: Float,
  dateShort: String,
  digitWeight: FontWeight,
  telemetry: PreviewTelemetry,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
) {
  val pad = if (compact) 11.dp else 15.dp
  Box(modifier = Modifier.fillMaxSize()) {
    // Subtle M3 expressive figure accent in top-right quadrant
    CachedM3ShapeCanvas(
      shape = config.shapeStyle,
      color = palette.primaryContainer.copy(alpha = 0.28f),
      cornerRoundness = config.cornerRoundness,
      modifier =
        Modifier.align(Alignment.CenterEnd)
          .padding(end = if (compact) 6.dp else 10.dp)
          .size(if (compact) 74.dp else 104.dp),
    )

    Column(
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxSize().padding(pad),
    ) {
      ComplicationBadge(
        type = config.topComplication,
        shortcut = config.topShortcut,
        style = ComplicationWidgetStyle.ICON_BADGE,
        palette = palette,
        telemetry = telemetry,
        dateShort = dateShort,
        compact = compact,
        onShortcutClick = onShortcutClick,
      )

      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier =
            Modifier.width(4.dp)
              .height(if (compact) 72.dp else 98.dp)
              .clip(CircleShape)
              .background(palette.primary),
        )
        Spacer(Modifier.width(12.dp))
        Column {
          Text(
            text = hour.toString().padStart(2, '0'),
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = digitWeight,
            fontSize = if (compact) 42.sp else 58.sp,
            lineHeight = if (compact) 38.sp else 52.sp,
            letterSpacing = (-2).sp,
            color = palette.onSurface,
          )
          Text(
            text = minute.toString().padStart(2, '0'),
            style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Medium,
            fontSize = if (compact) 42.sp else 58.sp,
            lineHeight = if (compact) 38.sp else 52.sp,
            letterSpacing = (-2).sp,
            color = palette.primary,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (config.secondsStyle == SecondsStyle.CAPSULE_BAR) {
          CapsuleSecondsBar(progress = secProgress, palette = palette)
        }
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          ComplicationBadge(
            type = config.bottomLeftComplication,
            shortcut = config.bottomLeftShortcut,
            style = ComplicationWidgetStyle.ICON_BADGE,
            palette = palette,
            telemetry = telemetry,
            dateShort = dateShort,
            compact = compact,
            onShortcutClick = onShortcutClick,
          )
          ComplicationBadge(
            type = config.bottomRightComplication,
            shortcut = config.bottomRightShortcut,
            style = ComplicationWidgetStyle.ICON_BADGE,
            palette = palette,
            telemetry = telemetry,
            dateShort = dateShort,
            compact = compact,
            onShortcutClick = onShortcutClick,
          )
        }
      }
    }
  }
}

@Composable
private fun SecondsSmallText(second: Int, palette: M3PalettePreset, compact: Boolean) {
  Text(
    text = second.toString().padStart(2, '0'),
    style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
    fontSize = if (compact) 13.sp else 16.sp,
    fontWeight = FontWeight.Bold,
    color = palette.tertiary,
  )
}

@Composable
private fun ComplicationBadge(
  type: ComplicationType,
  shortcut: WatchShortcutAction,
  style: ComplicationWidgetStyle,
  palette: M3PalettePreset,
  telemetry: PreviewTelemetry,
  dateShort: String,
  compact: Boolean,
  onShortcutClick: ((WatchShortcutAction) -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val text = complicationText(type, telemetry, dateShort)
  val icon = shortcutIcon(shortcut, type)
  val progress = complicationProgress(type, telemetry)
  val haptic = LocalHapticFeedback.current

  val clickModifier =
    if (onShortcutClick != null) {
      Modifier.clip(RoundedCornerShape(50))
        .clickable {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onShortcutClick(shortcut)
        }
    } else {
      Modifier
    }

  when (style) {
    ComplicationWidgetStyle.RING_ARC -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.then(clickModifier).padding(horizontal = 4.dp, vertical = 2.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(if (compact) 22.dp else 28.dp),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
              color = Color.White.copy(alpha = 0.14f),
              style = Stroke(width = if (compact) 2.2f else 2.8f),
            )
            drawArc(
              color = palette.primary,
              startAngle = -90f,
              sweepAngle = 360f * progress,
              useCenter = false,
              style = Stroke(width = if (compact) 2.4f else 3.0f, cap = StrokeCap.Round),
            )
          }
          Icon(
            imageVector = icon,
            contentDescription = shortcut.labelRu,
            tint = palette.primary,
            modifier = Modifier.size(if (compact) 11.dp else 13.dp),
          )
        }
        Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
          text = text,
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Bold,
          fontSize = if (compact) 10.sp else 12.sp,
          color = palette.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    ComplicationWidgetStyle.ICON_BADGE -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.then(clickModifier).padding(horizontal = 5.dp, vertical = 3.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = shortcut.labelRu,
          tint = palette.primary,
          modifier = Modifier.size(if (compact) 12.dp else 14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
          text = text,
          style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.SemiBold,
          fontSize = if (compact) 11.sp else 13.sp,
          color = palette.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    ComplicationWidgetStyle.WAVY_BAR -> {
      Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
        modifier = modifier.then(clickModifier),
      ) {
        ComplicationBadgeInner(
          icon = icon,
          text = text,
          desc = shortcut.labelRu,
          palette = palette,
          compact = compact,
        )
      }
    }

    ComplicationWidgetStyle.EXPRESSIVE_CARD -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceContainer.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier.then(clickModifier),
      ) {
        ComplicationBadgeInner(
          icon = icon,
          text = text,
          desc = shortcut.labelRu,
          palette = palette,
          compact = compact,
        )
      }
    }

    ComplicationWidgetStyle.TONAL_PILL -> {
      Surface(
        shape = RoundedCornerShape(50),
        color = palette.surfaceContainer.copy(alpha = 0.86f),
        modifier = modifier.then(clickModifier),
      ) {
        ComplicationBadgeInner(
          icon = icon,
          text = text,
          desc = shortcut.labelRu,
          palette = palette,
          compact = compact,
        )
      }
    }
  }
}

@Composable
private fun ComplicationBadgeInner(
  icon: ImageVector,
  text: String,
  desc: String,
  palette: M3PalettePreset,
  compact: Boolean,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier = Modifier.padding(horizontal = if (compact) 6.dp else 9.dp, vertical = if (compact) 4.dp else 6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = desc,
      tint = palette.primary,
      modifier = Modifier.size(if (compact) 12.dp else 14.dp),
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = text,
      style = TextStyle(fontFamily = FontFamily.SansSerif, fontFeatureSettings = "tnum"),
      fontWeight = FontWeight.Bold,
      fontSize = if (compact) 10.sp else 12.sp,
      color = palette.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun CapsuleSecondsBar(progress: Float, palette: M3PalettePreset) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(4.dp)
        .clip(RoundedCornerShape(50))
        .background(Color.White.copy(alpha = 0.14f)),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(progress.coerceIn(0.04f, 1f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(50))
          .background(palette.primary),
    )
  }
}

private fun shortcutIcon(shortcut: WatchShortcutAction, type: ComplicationType): ImageVector =
  when (shortcut) {
    WatchShortcutAction.WORKOUT ->
      if (type == ComplicationType.STEPS) Icons.AutoMirrored.Rounded.DirectionsWalk
      else Icons.Rounded.FitnessCenter
    WatchShortcutAction.HEART_RATE -> Icons.Rounded.Favorite
    WatchShortcutAction.BATTERY -> Icons.Rounded.BatteryChargingFull
    WatchShortcutAction.CALENDAR -> Icons.Rounded.CalendarToday
    WatchShortcutAction.ALARM -> Icons.Rounded.Alarm
    WatchShortcutAction.TIMER -> Icons.Rounded.Timer
    WatchShortcutAction.WEATHER -> Icons.Rounded.WbSunny
  }

private fun complicationText(
  type: ComplicationType,
  telemetry: PreviewTelemetry,
  dateShort: String,
): String =
  when (type) {
    ComplicationType.STEPS -> "${telemetry.simulatedSteps}"
    ComplicationType.HEART_RATE -> "${telemetry.simulatedHeartRate}"
    ComplicationType.BATTERY -> "${telemetry.simulatedBattery}%"
    ComplicationType.DATE_DAY -> dateShort
    ComplicationType.CALORIES -> "${(telemetry.simulatedSteps * 0.048f).toInt()}"
    ComplicationType.WEATHER -> "+18°"
    ComplicationType.DAY_PROGRESS -> "${((telemetry.simulatedSteps / 100f).toInt()).coerceIn(1, 100)}%"
  }

private fun complicationProgress(type: ComplicationType, telemetry: PreviewTelemetry): Float =
  when (type) {
    ComplicationType.STEPS -> (telemetry.simulatedSteps / 10_000f).coerceIn(0.08f, 1f)
    ComplicationType.HEART_RATE -> ((telemetry.simulatedHeartRate - 40) / 140f).coerceIn(0.1f, 1f)
    ComplicationType.BATTERY -> (telemetry.simulatedBattery / 100f).coerceIn(0.05f, 1f)
    ComplicationType.DAY_PROGRESS -> (telemetry.simulatedSteps / 10_000f).coerceIn(0.08f, 1f)
    ComplicationType.CALORIES -> ((telemetry.simulatedSteps * 0.048f) / 500f).coerceIn(0.08f, 1f)
    ComplicationType.DATE_DAY -> 0.72f
    ComplicationType.WEATHER -> 0.65f
  }

private fun formatRuShortDate(cal: Calendar): String {
  val dayName =
    when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "ПН"
      Calendar.TUESDAY -> "ВТ"
      Calendar.WEDNESDAY -> "СР"
      Calendar.THURSDAY -> "ЧТ"
      Calendar.FRIDAY -> "ПТ"
      Calendar.SATURDAY -> "СБ"
      else -> "ВС"
    }
  val dayNum = cal.get(Calendar.DAY_OF_MONTH)
  return "$dayName $dayNum"
}
