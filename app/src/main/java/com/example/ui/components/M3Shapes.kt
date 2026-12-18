package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.model.M3ShapeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Builds a pre-computed Path once per geometry change for Material 3 Expressive shapes so Canvas
 * draw passes never allocate Path objects or run trigonometry per frame.
 */
fun buildM3ExpressivePath(
  shape: M3ShapeStyle,
  width: Float,
  height: Float,
  cornerRoundness: Float,
): Path {
  val cx = width / 2f
  val cy = height / 2f
  val r = min(width, height) * 0.47f
  val path = Path()

  when (shape) {
    M3ShapeStyle.CIRCLE -> {
      path.addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
    }

    M3ShapeStyle.PILL -> {
      path.addRoundRect(
        RoundRect(
          left = cx - r,
          top = cy - r * 0.76f,
          right = cx + r,
          bottom = cy + r * 0.76f,
          cornerRadius = CornerRadius(r, r),
        ),
      )
    }

    M3ShapeStyle.SQUIRCLE -> {
      val rad = r * (0.24f + 0.52f * cornerRoundness)
      path.addRoundRect(
        RoundRect(
          left = cx - r,
          top = cy - r,
          right = cx + r,
          bottom = cy + r,
          cornerRadius = CornerRadius(rad, rad),
        ),
      )
    }

    M3ShapeStyle.CLOVER -> {
      val lobeR = r * 0.54f
      val d = r * 0.42f
      path.addOval(androidx.compose.ui.geometry.Rect(cx - d - lobeR, cy - d - lobeR, cx - d + lobeR, cy - d + lobeR))
      path.addOval(androidx.compose.ui.geometry.Rect(cx + d - lobeR, cy - d - lobeR, cx + d + lobeR, cy - d + lobeR))
      path.addOval(androidx.compose.ui.geometry.Rect(cx - d - lobeR, cy + d - lobeR, cx - d + lobeR, cy + d + lobeR))
      path.addOval(androidx.compose.ui.geometry.Rect(cx + d - lobeR, cy + d - lobeR, cx + d + lobeR, cy + d + lobeR))
      val centerR = r * 0.60f
      path.addOval(androidx.compose.ui.geometry.Rect(cx - centerR, cy - centerR, cx + centerR, cy + centerR))
    }

    M3ShapeStyle.CLOVER_8 -> addPolarLobePath(path, cx, cy, r, lobes = 8, amplitude = 0.14f)
    M3ShapeStyle.COOKIE_6 -> addPolarLobePath(path, cx, cy, r, lobes = 6, amplitude = 0.16f)
    M3ShapeStyle.COOKIE_9 -> addPolarLobePath(path, cx, cy, r, lobes = 9, amplitude = 0.11f)
    M3ShapeStyle.SCALLOP_STAR -> addPolarLobePath(path, cx, cy, r, lobes = 12, amplitude = 0.12f)
    M3ShapeStyle.SOFT_BURST -> addPolarLobePath(path, cx, cy, r, lobes = 16, amplitude = 0.09f)
    M3ShapeStyle.FLOWER_SLANTED ->
      addPolarLobePath(path, cx, cy, r, lobes = 5, amplitude = 0.18f, rotationOffsetRad = 0.38f)

    M3ShapeStyle.ARCH -> {
      path.addRoundRect(
        RoundRect(
          left = cx - r * 0.90f,
          top = cy - r * 0.96f,
          right = cx + r * 0.90f,
          bottom = cy + r * 0.92f,
          topLeftCornerRadius = CornerRadius(r, r),
          topRightCornerRadius = CornerRadius(r, r),
          bottomLeftCornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
          bottomRightCornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
        ),
      )
    }

    M3ShapeStyle.GEM ->
      addRoundedPolygonPath(path, cx, cy, r, sides = 4, rotationDeg = 45f, roundFactor = 0.22f)

    M3ShapeStyle.PENTAGON ->
      addRoundedPolygonPath(path, cx, cy, r, sides = 5, rotationDeg = -90f, roundFactor = 0.24f)

    M3ShapeStyle.OVAL_TILTED -> {
      // Sample smooth tilted ellipse directly into path so no Canvas save/rotate needed
      val rx = r * 0.78f
      val ry = r * 1.04f
      val rot = -24f * (PI / 180f).toFloat()
      val cosR = cos(rot)
      val sinR = sin(rot)
      val steps = 56
      for (i in 0..steps) {
        val t = (i / steps.toFloat()) * 2f * PI.toFloat()
        val lx = cos(t) * rx
        val ly = sin(t) * ry
        val px = cx + lx * cosR - ly * sinR
        val py = cy + lx * sinR + ly * cosR
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
    }

    M3ShapeStyle.SHIELD -> {
      path.moveTo(cx, cy - r)
      path.lineTo(cx + r * 0.90f, cy - r * 0.65f)
      path.quadraticTo(cx + r * 0.95f, cy + r * 0.45f, cx, cy + r)
      path.quadraticTo(cx - r * 0.95f, cy + r * 0.45f, cx - r * 0.90f, cy - r * 0.65f)
      path.close()
    }
  }
  return path
}

/**
 * DrawScope convenience retained for direct canvas callers; for Compose UI prefer [CachedM3ShapeBox]
 * or `Modifier.drawWithCache { val p = buildM3ExpressivePath(...); onDrawBehind { drawPath(p, ...) } }`.
 */
fun DrawScope.drawM3ExpressiveShape(
  shape: M3ShapeStyle,
  color: Color,
  cornerRoundness: Float,
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = min(size.width, size.height) * 0.47f

  when (shape) {
    M3ShapeStyle.CIRCLE -> drawCircle(color = color, radius = r)
    M3ShapeStyle.PILL ->
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - r, cy - r * 0.76f),
        size = Size(r * 2f, r * 1.52f),
        cornerRadius = CornerRadius(r, r),
      )
    M3ShapeStyle.SQUIRCLE -> {
      val rad = r * (0.24f + 0.52f * cornerRoundness)
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        cornerRadius = CornerRadius(rad, rad),
      )
    }
    M3ShapeStyle.OVAL_TILTED ->
      rotate(degrees = -24f, pivot = Offset(cx, cy)) {
        drawOval(
          color = color,
          topLeft = Offset(cx - r * 0.78f, cy - r * 1.04f),
          size = Size(r * 1.56f, r * 2.08f),
        )
      }
    else -> drawPath(buildM3ExpressivePath(shape, size.width, size.height, cornerRoundness), color = color)
  }
}

private fun addPolarLobePath(
  path: Path,
  cx: Float,
  cy: Float,
  r: Float,
  lobes: Int,
  amplitude: Float,
  rotationOffsetRad: Float = 0f,
) {
  val steps = 64
  val baseScale = 1f - amplitude
  for (i in 0..steps) {
    val a = (i / steps.toFloat()) * 2f * PI.toFloat()
    val modR = r * (baseScale + amplitude * cos(lobes * a))
    val rotA = a + rotationOffsetRad
    val px = cx + cos(rotA) * modR
    val py = cy + sin(rotA) * modR
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
}

private fun addRoundedPolygonPath(
  path: Path,
  cx: Float,
  cy: Float,
  r: Float,
  sides: Int,
  rotationDeg: Float,
  roundFactor: Float,
) {
  val vertices =
    List(sides) { i ->
      val a = ((i * 360f / sides) + rotationDeg) * (PI / 180f).toFloat()
      Offset(cx + cos(a) * r, cy + sin(a) * r)
    }
  for (i in 0 until sides) {
    val prev = vertices[(i - 1 + sides) % sides]
    val curr = vertices[i]
    val next = vertices[(i + 1) % sides]
    val p1 = Offset(curr.x + (prev.x - curr.x) * roundFactor, curr.y + (prev.y - curr.y) * roundFactor)
    val p2 = Offset(curr.x + (next.x - curr.x) * roundFactor, curr.y + (next.y - curr.y) * roundFactor)
    if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
    path.quadraticTo(curr.x, curr.y, p2.x, p2.y)
  }
  path.close()
}

@Composable
fun CachedM3ShapeCanvas(
  shape: M3ShapeStyle,
  color: Color,
  cornerRoundness: Float,
  modifier: Modifier = Modifier,
) {
  Spacer(
    modifier =
      modifier.drawWithCache {
        if (size.width <= 0f || size.height <= 0f) {
          onDrawBehind {}
        } else {
          val cachedPath = buildM3ExpressivePath(shape, size.width, size.height, cornerRoundness)
          onDrawBehind { drawPath(cachedPath, color = color) }
        }
      },
  )
}

@Composable
fun M3ShapePreviewIcon(
  shape: M3ShapeStyle,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Spacer(
    modifier =
      modifier.size(28.dp).drawWithCache {
        if (size.width <= 0f || size.height <= 0f) {
          onDrawBehind {}
        } else {
          val cachedPath = buildM3ExpressivePath(shape, size.width, size.height, cornerRoundness = 0.80f)
          onDrawBehind { drawPath(cachedPath, color = color) }
        }
      },
  )
}
