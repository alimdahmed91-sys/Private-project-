package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

@Composable
fun VirtualJoystick(
  onMove: (x: Float, y: Float) -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 128.dp,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier = modifier
      .size(size)
      .testTag("virtual_joystick")
      .pointerInput(Unit) {
        val maxRadius = (this.size.width * 0.34f).coerceAtLeast(24f)
        detectDragGestures(
          onDragStart = { start ->
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val delta = start - center
            val dist = hypot(delta.x, delta.y)
            val clamped = if (dist > maxRadius) delta * (maxRadius / dist) else delta
            knobOffset = clamped
            onMove(clamped.x / maxRadius, -clamped.y / maxRadius)
          },
          onDragEnd = {
            knobOffset = Offset.Zero
            onMove(0f, 0f)
          },
          onDragCancel = {
            knobOffset = Offset.Zero
            onMove(0f, 0f)
          },
          onDrag = { change, dragAmount ->
            change.consume()
            val candidate = knobOffset + dragAmount
            val dist = hypot(candidate.x, candidate.y)
            val clamped = if (dist > maxRadius) candidate * (maxRadius / dist) else candidate
            knobOffset = clamped
            onMove(clamped.x / maxRadius, -clamped.y / maxRadius)
          },
        )
      },
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val center = Offset(this.size.width / 2f, this.size.height / 2f)
      val outerRadius = this.size.minDimension * 0.45f
      val knobRadius = this.size.minDimension * 0.19f

      drawCircle(
        color = Color(0x660B1512),
        radius = outerRadius,
        center = center,
      )
      drawCircle(
        color = Color(0x8810B981),
        radius = outerRadius,
        center = center,
        style = Stroke(width = 3f),
      )
      drawCircle(
        color = Color(0xCCFFFFFF),
        radius = knobRadius,
        center = center + knobOffset,
      )
      drawCircle(
        color = Color(0xFF10B981),
        radius = knobRadius * 0.62f,
        center = center + knobOffset,
      )
    }
  }
}
