package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WorldCatalog
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MiniMapRadar(
  state: BanglaLifeUiState,
  onClickMap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val regionName = if (state.language == AppLanguage.BANGLA) {
    state.currentRegion.nameBn
  } else {
    state.currentRegion.nameEn
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier,
  ) {
    Box(
      modifier = Modifier
        .size(96.dp)
        .clip(CircleShape)
        .background(Color(0xCC0A1814))
        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.85f), CircleShape)
        .clickable(onClick = onClickMap)
        .testTag("minimap_radar"),
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val px = state.player.x
        val pz = state.player.z
        val scale = size.width / 135f // ~67m radius visible

        fun toMap(wx: Float, wz: Float): Offset {
          // +X right, +Z down or up; let's orient -Z (Town) up and +Z (Village) down or match camera
          val dx = (wx - px) * scale
          val dz = (wz - pz) * scale
          return Offset(cx + dx, cy - dz)
        }

        // River segments
        var rz = -120f
        while (rz < 120f) {
          val rx = WorldCatalog.riverCenterX(rz)
          val pt = toMap(rx, rz)
          drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.6f), radius = 6f * scale, center = pt)
          rz += 8f
        }

        // Main North-South highway & East-West roads
        val hwTop = toMap(0f, 115f)
        val hwBot = toMap(0f, -115f)
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.65f), hwTop, hwBot, strokeWidth = 4f)

        val vLeft = toMap(-36f, 49.5f)
        val vRight = toMap(104f, 49.5f)
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.65f), vLeft, vRight, strokeWidth = 3.5f)

        val tLeft = toMap(-86f, -55f)
        val tRight = toMap(104f, -55f)
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.65f), tLeft, tRight, strokeWidth = 3.5f)

        // Buildings
        WorldCatalog.buildings.forEach { b ->
          val pos = toMap(b.x, b.z)
          drawRect(
            color = Color(0xFFE2E8F0).copy(alpha = 0.72f),
            topLeft = Offset(pos.x - 3f, pos.y - 3f),
            size = Size(6f, 6f),
          )
        }

        // Vehicles
        state.vehicles.forEach { v ->
          val pos = toMap(v.x, v.z)
          drawCircle(
            color = if (v.owned) Color(0xFF10B981) else Color(0xFFF59E0B),
            radius = 3.2f,
            center = pos,
          )
        }

        // Active Mission Waypoint Beacon
        state.activeMission?.currentObjective?.let { obj ->
          val mPos = toMap(obj.targetX, obj.targetZ)
          val clamped = Offset(
            mPos.x.coerceIn(10f, size.width - 10f),
            mPos.y.coerceIn(10f, size.height - 10f),
          )
          drawCircle(Color(0xFFF59E0B).copy(alpha = 0.38f), radius = 8f, center = clamped)
          drawCircle(Color(0xFFFACC15), radius = 4.5f, center = clamped)
        }

        // Player Heading Arrow at center
        val yaw = state.activeVehicle?.yawDeg ?: state.player.yawDeg
        rotate(degrees = yaw, pivot = Offset(cx, cy)) {
          val arrow = Path().apply {
            moveTo(cx, cy - 8f)
            lineTo(cx + 6f, cy + 6f)
            lineTo(cx, cy + 3f)
            lineTo(cx - 6f, cy + 6f)
            close()
          }
          drawPath(arrow, color = Color.White)
        }
      }
    }

    Text(
      text = regionName,
      color = Color.White,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier
        .padding(top = 3.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xAA0B1411))
        .padding(horizontal = 7.dp, vertical = 2.dp),
    )
  }
}
