package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.GameStrings
import com.example.engine3d.BanglaWorldRenderer
import com.example.model.BanglaLifeUiState
import com.example.model.CameraMode
import com.example.model.PhoneAppTab
import com.example.model.WeatherType
import com.example.ui.components.MiniMapRadar
import com.example.ui.components.PauseSettingsDialog
import com.example.ui.components.SmartphoneOverlay
import com.example.ui.components.VirtualJoystick
import com.example.viewmodel.GameViewModel
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun GamePlayScreen(
  state: BanglaLifeUiState,
  viewModel: GameViewModel,
) {
  BackHandler {
    when {
      state.activeDialogueNpc != null -> viewModel.dismissDialogue()
      state.activePhoneTab != null -> viewModel.openPhoneTab(null)
      else -> viewModel.togglePause()
    }
  }

  val context = LocalContext.current
  val renderer = remember { BanglaWorldRenderer() }
  val glView = remember {
    GLSurfaceView(context).apply {
      setEGLContextClientVersion(2)
      setRenderer(renderer)
      renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
    }
  }

  // Keep renderer snapshot synced with latest ViewModel state
  LaunchedEffect(state) {
    renderer.state = state
  }

  DisposableEffect(glView) {
    onDispose {
      glView.onPause()
    }
  }

  val lang = state.language

  Box(modifier = Modifier.fillMaxSize()) {
    // 1. Real-Time 3D Open World Viewport with Touch-to-Orbit Camera
    AndroidView(
      factory = { glView },
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectDragGestures { change, dragAmount ->
            change.consume()
            viewModel.orbitCamera(
              deltaYawDeg = -dragAmount.x * 0.28f,
              deltaPitchDeg = dragAmount.y * 0.22f,
            )
          }
        },
    )

    // 2. HUD Overlay inside safe drawing insets
    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(12.dp),
    ) {
      // TOP-LEFT: Mini-map + Active Mission Tracker
      Column(
        modifier = Modifier.align(Alignment.TopStart),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        MiniMapRadar(
          state = state,
          onClickMap = { viewModel.openPhoneTab(PhoneAppTab.MAP_REGIONS) },
        )

        state.activeMission?.let { mission ->
          val obj = mission.currentObjective
          if (obj != null) {
            val dist = hypot(state.player.x - obj.targetX, state.player.z - obj.targetZ).toInt()
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xBB0B1714),
              border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
              modifier = Modifier
                .widthIn(max = 190.dp)
                .clickable { viewModel.openPhoneTab(PhoneAppTab.MISSIONS) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Column {
                  Text(
                    text = GameStrings.pick(lang, obj.titleBn, obj.titleEn),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                  )
                  Text(
                    text = GameStrings.distanceMeters(lang, dist),
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 10.sp,
                  )
                }
              }
            }
          }
        }
      }

      // TOP-RIGHT: Stats, Time/Weather, Phone & Pause Buttons
      Column(
        modifier = Modifier.align(Alignment.TopEnd),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Cash & Level Pill
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xBB0B1714),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
              Text(
                text = "৳${state.cash}  •  ${GameStrings.levelLabel(lang)} ${state.level}",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("${GameStrings.healthLabel(lang)} ${state.health.toInt()}%", color = Color(0xFF34D399), fontSize = 10.sp)
                Text("${GameStrings.energyLabel(lang)} ${state.energy.toInt()}%", color = Color(0xFF38BDF8), fontSize = 10.sp)
              }
            }
          }

          // Phone Menu Button
          HudRoundIconButton(
            icon = Icons.Rounded.PhoneAndroid,
            contentDescription = stringResource(R.string.cd_phone_menu),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            testTag = "phone_menu_button",
            onClick = { viewModel.openPhoneTab(PhoneAppTab.MISSIONS) },
          )

          // Pause Button
          HudRoundIconButton(
            icon = Icons.Rounded.Pause,
            contentDescription = stringResource(R.string.cd_pause_menu),
            containerColor = Color(0xCC162420),
            contentColor = Color.White,
            testTag = "pause_menu_button",
            onClick = { viewModel.togglePause() },
          )
        }

        // Time & Weather Badge
        val hourInt = state.timeOfDayHours.toInt().coerceIn(0, 23)
        val minInt = ((state.timeOfDayHours - hourInt) * 60f).toInt().coerceIn(0, 59)
        val timeText = "%02d:%02d • D%d".format(hourInt, minInt, state.dayCount)
        val isNight = state.timeOfDayHours < 6f || state.timeOfDayHours >= 18.5f
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0x990B1714),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = when {
                state.weather == WeatherType.RAIN -> Icons.Rounded.WaterDrop
                isNight -> Icons.Rounded.NightsStay
                else -> Icons.Rounded.WbSunny
              },
              contentDescription = null,
              tint = if (isNight) Color(0xFF93C5FD) else MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Text(timeText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
          }
        }
      }

      // CENTER-TOP: Status Notification Banner
      AnimatedVisibility(
        visible = state.statusBannerEn != null,
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color(0xDD064E3B),
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
          Text(
            text = GameStrings.pick(lang, state.statusBannerBn ?: "", state.statusBannerEn ?: ""),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }

      // CENTER-BOTTOM: Context Interaction Banner OR NPC Dialogue
      Column(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.activeDialogueNpc?.let { npc ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xEE0E1E19),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.widthIn(max = 360.dp),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${GameStrings.pick(lang, npc.nameBn, npc.nameEn)} (${GameStrings.pick(lang, npc.roleBn, npc.roleEn)})",
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                )
                IconButton(onClick = { viewModel.dismissDialogue() }, modifier = Modifier.size(28.dp)) {
                  Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                }
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = GameStrings.pick(lang, npc.dialogueBn, npc.dialogueEn),
                color = Color.White,
                fontSize = 13.sp,
              )
            }
          }
        }

        state.nearbyInteraction?.let { act ->
          Button(
            onClick = { viewModel.triggerInteract() },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondary,
              contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("context_interact_pill"),
          ) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
              text = GameStrings.pick(lang, act.labelBn, act.labelEn),
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
            )
          }
        }
      }

      // BOTTOM-LEFT: Virtual Joystick
      VirtualJoystick(
        onMove = { x, y -> viewModel.setJoystick(x, y) },
        modifier = Modifier.align(Alignment.BottomStart),
      )

      // BOTTOM-RIGHT: Foot Actions OR Vehicle Driving Pedals
      val activeVeh = state.activeVehicle
      if (activeVeh == null) {
        Column(
          modifier = Modifier.align(Alignment.BottomEnd),
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionCircleButton(
              label = if (state.cameraMode == CameraMode.FIRST_PERSON) GameStrings.firstPerson(lang) else GameStrings.thirdPerson(lang),
              icon = Icons.Rounded.Videocam,
              containerColor = Color(0xCC1E293B),
              testTag = "camera_toggle_button",
              onClick = { viewModel.toggleCameraMode() },
            )
            ActionCircleButton(
              label = if (state.player.isRunning) GameStrings.run(lang) else GameStrings.walk(lang),
              icon = Icons.AutoMirrored.Rounded.DirectionsRun,
              containerColor = if (state.player.isRunning) MaterialTheme.colorScheme.primary else Color(0xCC1E293B),
              testTag = "sprint_button",
              onClick = { viewModel.toggleRun() },
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionCircleButton(
              label = GameStrings.interact(lang),
              icon = Icons.Rounded.DirectionsCar,
              containerColor = if (state.nearbyInteraction != null) MaterialTheme.colorScheme.secondary else Color(0x99334155),
              contentColor = if (state.nearbyInteraction != null) MaterialTheme.colorScheme.onSecondary else Color.White,
              testTag = "interact_button",
              onClick = { viewModel.triggerInteract() },
            )
            ActionCircleButton(
              label = GameStrings.jump(lang),
              icon = Icons.Rounded.ArrowUpward,
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              testTag = "jump_button",
              onClick = { viewModel.jump() },
            )
          }
        }
      } else {
        Column(
          modifier = Modifier.align(Alignment.BottomEnd),
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Vehicle Speed & Fuel HUD
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xCC0B1714),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp).width(140.dp)) {
              val kmh = abs(activeVeh.speed * 3.6f).toInt()
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(GameStrings.pick(lang, activeVeh.kind.nameBn, activeVeh.kind.nameEn), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("$kmh ${GameStrings.speedUnit(lang)}", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
              Spacer(Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                LinearProgressIndicator(
                  progress = { (activeVeh.fuel / 100f).coerceIn(0f, 1f) },
                  modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)),
                )
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionCircleButton(
              label = if (state.cameraMode == CameraMode.FIRST_PERSON) GameStrings.firstPerson(lang) else GameStrings.thirdPerson(lang),
              icon = Icons.Rounded.Videocam,
              containerColor = Color(0xCC1E293B),
              testTag = "vehicle_camera_toggle",
              onClick = { viewModel.toggleCameraMode() },
            )
            ActionCircleButton(
              label = GameStrings.exitVehicle(lang),
              icon = Icons.Rounded.ExitToApp,
              containerColor = Color(0xCCDC2626),
              testTag = "exit_vehicle_button",
              onClick = { viewModel.exitVehicle() },
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PedalHoldButton(
              label = GameStrings.brake(lang),
              color = Color(0xCCE11D48),
              testTag = "brake_pedal",
              onPressChanged = { pressed -> viewModel.setPedals(gas = false, brake = pressed) },
            )
            PedalHoldButton(
              label = GameStrings.gas(lang),
              color = Color(0xCC10B981),
              testTag = "gas_pedal",
              onPressChanged = { pressed -> viewModel.setPedals(gas = pressed, brake = false) },
            )
          }
        }
      }
    }

    // 3. Smartphone Menu Overlay
    state.activePhoneTab?.let { tab ->
      SmartphoneOverlay(state = state, activeTab = tab, viewModel = viewModel)
    }

    // 4. Pause & Settings Overlay
    if (state.isPaused) {
      PauseSettingsDialog(state = state, viewModel = viewModel)
    }
  }
}

@Composable
private fun HudRoundIconButton(
  icon: ImageVector,
  contentDescription: String,
  containerColor: Color,
  contentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = containerColor,
    modifier = Modifier.size(48.dp).testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = contentDescription, tint = contentColor)
    }
  }
}

@Composable
private fun ActionCircleButton(
  label: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color = Color.White,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = containerColor,
    modifier = Modifier
      .size(62.dp)
      .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(22.dp))
      Text(label, color = contentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun PedalHoldButton(
  label: String,
  color: Color,
  testTag: String,
  onPressChanged: (Boolean) -> Unit,
) {
  Box(
    modifier = Modifier
      .size(width = 72.dp, height = 64.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(color)
      .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
      .testTag(testTag)
      .pointerInput(Unit) {
        detectTapGestures(
          onPress = {
            onPressChanged(true)
            try {
              awaitRelease()
            } finally {
              onPressChanged(false)
            }
          },
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
  }
}
