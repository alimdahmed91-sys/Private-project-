package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.WorldCatalog
import com.example.model.AccessoryType
import com.example.model.BanglaLifeUiState
import com.example.model.CameraMode
import com.example.model.Gender
import com.example.model.PlayerPosture
import com.example.model.VehicleKind
import com.example.model.WeatherType
import java.util.concurrent.atomic.AtomicInteger
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class BanglaWorldRenderer : GLSurfaceView.Renderer {

  @Volatile
  var state: BanglaLifeUiState = BanglaLifeUiState()

  val measuredFps = AtomicInteger(60)

  private lateinit var shader: ShaderProgram
  private lateinit var worldMeshes: WorldSceneMeshes
  private lateinit var unitBoxMesh: GpuMesh
  private lateinit var beaconMesh: GpuMesh
  private val vehicleMeshes = mutableMapOf<VehicleKind, GpuMesh>()

  private val projMatrix = FloatArray(16)
  private val viewMatrix = FloatArray(16)
  private val modelMatrix = FloatArray(16)
  private val vpMatrix = FloatArray(16)
  private val mvpMatrix = FloatArray(16)

  private var frameCounter = 0
  private var lastFpsTimeNs = System.nanoTime()
  private var animTimeSec = 0f
  private var lastFrameNs = System.nanoTime()

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glEnable(GLES20.GL_BLEND)
    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

    shader = ShaderProgram()
    worldMeshes = WorldMeshFactory.buildWorldMeshes()
    unitBoxMesh = WorldMeshFactory.buildUnitBoxMesh()
    beaconMesh = WorldMeshFactory.buildBeaconMesh()
    VehicleKind.entries.forEach { kind ->
      vehicleMeshes[kind] = WorldMeshFactory.buildVehicleMesh(kind)
    }
    lastFrameNs = System.nanoTime()
    lastFpsTimeNs = lastFrameNs
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    GLES20.glViewport(0, 0, width, height)
    val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
    Matrix.perspectiveM(projMatrix, 0, 58f, aspect, 0.25f, 320f)
  }

  override fun onDrawFrame(gl: GL10?) {
    val now = System.nanoTime()
    val dt = ((now - lastFrameNs) / 1_000_000_000f).coerceIn(0f, 0.1f)
    lastFrameNs = now
    animTimeSec += dt

    frameCounter++
    if (now - lastFpsTimeNs >= 1_000_000_000L) {
      measuredFps.set(frameCounter)
      frameCounter = 0
      lastFpsTimeNs = now
    }

    val s = state
    val atmo = computeAtmosphere(s.timeOfDayHours, s.weather)

    GLES20.glClearColor(atmo.skyR, atmo.skyG, atmo.skyB, 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

    shader.use()

    // Fog distance adjusted by GraphicsQuality & Weather
    val baseFogEnd = s.graphicsQuality.drawDistance
    val fogEnd = when (s.weather) {
      WeatherType.FOG -> baseFogEnd * 0.42f
      WeatherType.RAIN -> baseFogEnd * 0.68f
      WeatherType.CLOUDY -> baseFogEnd * 0.85f
      WeatherType.CLEAR -> baseFogEnd
    }
    val fogStart = fogEnd * 0.38f

    GLES20.glUniform3f(shader.uSunDirLoc, atmo.sunX, atmo.sunY, atmo.sunZ)
    GLES20.glUniform3f(shader.uSunColorLoc, atmo.sunR, atmo.sunG, atmo.sunB)
    GLES20.glUniform3f(shader.uAmbientColorLoc, atmo.ambR, atmo.ambG, atmo.ambB)
    GLES20.glUniform3f(shader.uFogColorLoc, atmo.skyR, atmo.skyG, atmo.skyB)
    GLES20.glUniform1f(shader.uFogStartLoc, fogStart)
    GLES20.glUniform1f(shader.uFogEndLoc, fogEnd)

    setupCamera(s)
    Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

    // 1. Draw Static World Geometry
    Matrix.setIdentityM(modelMatrix, 0)
    setModelUniforms(tintArgb = 0xFFFFFFFF.toInt(), emissive = 0f, alpha = 1f)
    worldMeshes.terrainMesh.draw(shader)
    worldMeshes.buildingsMesh.draw(shader)
    worldMeshes.foliageMesh.draw(shader)

    // 2. Water with gentle shimmer
    val shimmer = 0.06f * sin(animTimeSec * 2.2f)
    GLES20.glUniform3f(shader.uTintColorLoc, 0.92f + shimmer, 0.98f + shimmer, 1f)
    GLES20.glUniform1f(shader.uAlphaLoc, 0.88f)
    worldMeshes.waterMesh.draw(shader)

    // 3. Night Lights (Lamps & Building Windows)
    val nightGlow = atmo.nightGlowFactor
    if (nightGlow > 0.05f) {
      setModelUniforms(tintArgb = 0xFFFFFFFF.toInt(), emissive = nightGlow, alpha = 1f)
      worldMeshes.nightGlowMesh.draw(shader)
    }

    // 4. Vehicles
    s.vehicles.forEach { v ->
      val paint = WorldCatalog.vehiclePaintColors.getOrElse(v.colorIndex) { 0xFF059669.toInt() }
      Matrix.setIdentityM(modelMatrix, 0)
      Matrix.translateM(modelMatrix, 0, v.x, v.y, v.z)
      Matrix.rotateM(modelMatrix, 0, v.yawDeg, 0f, 1f, 0f)
      setModelUniforms(tintArgb = paint, emissive = 0.08f, alpha = 1f)
      vehicleMeshes[v.kind]?.draw(shader)
    }

    // 5. NPCs
    s.npcs.forEach { npc ->
      drawHumanCharacter(
        x = npc.x,
        y = 0f,
        z = npc.z,
        yawDeg = npc.yawDeg,
        walkPhase = npc.animPhase,
        skinArgb = 0xFFD99E73.toInt(),
        hairArgb = 0xFF1F2937.toInt(),
        shirtArgb = npc.shirtColor,
        pantsArgb = 0xFF334155.toInt(),
        isFemale = npc.id == "npc_halima" || npc.id == "npc_nadia",
        accessory = AccessoryType.NONE,
        posture = PlayerPosture.STANDING,
      )
    }

    // 6. Player Character (rendered in Third Person when on foot)
    if (s.cameraMode == CameraMode.THIRD_PERSON && s.player.activeVehicleId == null) {
      val skin = WorldCatalog.skinTones.getOrElse(s.appearance.skinToneIndex) { 0xFFD99E73.toInt() }
      val hair = WorldCatalog.hairColors.getOrElse(s.appearance.hairStyleIndex) { 0xFF18181B.toInt() }
      val shirt = WorldCatalog.outfitColors.getOrElse(s.appearance.shirtColorIndex) { 0xFF10B981.toInt() }
      val pants = WorldCatalog.pantsColors.getOrElse(s.appearance.pantsColorIndex) { 0xFF1E293B.toInt() }

      drawHumanCharacter(
        x = s.player.x,
        y = s.player.y,
        z = s.player.z,
        yawDeg = s.player.yawDeg,
        walkPhase = s.player.walkPhase,
        skinArgb = skin,
        hairArgb = hair,
        shirtArgb = shirt,
        pantsArgb = pants,
        isFemale = s.appearance.gender == Gender.FEMALE,
        accessory = s.appearance.accessory,
        posture = s.player.posture,
      )
    }

    // 7. Active Mission Beacon
    s.activeMission?.currentObjective?.let { obj ->
      Matrix.setIdentityM(modelMatrix, 0)
      Matrix.translateM(modelMatrix, 0, obj.targetX, 0.2f, obj.targetZ)
      Matrix.rotateM(modelMatrix, 0, animTimeSec * 70f, 0f, 1f, 0f)
      val pulse = 0.85f + 0.15f * sin(animTimeSec * 4f)
      Matrix.scaleM(modelMatrix, 0, pulse, 1f, pulse)
      setModelUniforms(tintArgb = 0xFFFFFFFF.toInt(), emissive = 0.9f, alpha = 0.55f)
      beaconMesh.draw(shader)
    }

    // 8. Rain Particles
    if (s.weather == WeatherType.RAIN) {
      drawRainDrops(s)
    }
  }

  private fun setupCamera(s: BanglaLifeUiState) {
    val activeVeh = s.activeVehicle
    val targetX = activeVeh?.x ?: s.player.x
    val targetY = activeVeh?.y ?: s.player.y
    val targetZ = activeVeh?.z ?: s.player.z
    val headingDeg = activeVeh?.yawDeg ?: s.player.yawDeg

    if (s.cameraMode == CameraMode.FIRST_PERSON) {
      val yawRad = Math.toRadians((headingDeg + s.cameraYawOffsetDeg).toDouble()).toFloat()
      val pitchRad = Math.toRadians(s.cameraPitchDeg.coerceIn(-25f, 35f).toDouble()).toFloat()
      val eyeHeight = if (activeVeh != null) 1.45f else if (s.player.posture == PlayerPosture.SITTING) 1.1f else 1.68f
      val eyeX = targetX + sin(yawRad) * (if (activeVeh != null) 0.4f else 0.15f)
      val eyeY = targetY + eyeHeight
      val eyeZ = targetZ + cos(yawRad) * (if (activeVeh != null) 0.4f else 0.15f)

      val lookX = eyeX + sin(yawRad) * cos(pitchRad) * 10f
      val lookY = eyeY - sin(pitchRad) * 5f
      val lookZ = eyeZ + cos(yawRad) * cos(pitchRad) * 10f
      Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, lookX, lookY, lookZ, 0f, 1f, 0f)
    } else {
      val orbitDeg = headingDeg + s.cameraYawOffsetDeg
      val yawRad = Math.toRadians(orbitDeg.toDouble()).toFloat()
      val pitchRad = Math.toRadians(s.cameraPitchDeg.coerceIn(6f, 52f).toDouble()).toFloat()
      val dist = if (activeVeh != null) {
        if (activeVeh.kind == VehicleKind.BUS || activeVeh.kind == VehicleKind.TRUCK) 11.5f else 8.2f
      } else {
        5.8f
      }

      val camX = targetX - sin(yawRad) * cos(pitchRad) * dist
      val camY = targetY + 1.5f + sin(pitchRad) * dist
      val camZ = targetZ - cos(yawRad) * cos(pitchRad) * dist
      Matrix.setLookAtM(viewMatrix, 0, camX, camY.coerceAtLeast(0.8f), camZ, targetX, targetY + 1.35f, targetZ, 0f, 1f, 0f)
    }
  }

  private fun drawHumanCharacter(
    x: Float,
    y: Float,
    z: Float,
    yawDeg: Float,
    walkPhase: Float,
    skinArgb: Int,
    hairArgb: Int,
    shirtArgb: Int,
    pantsArgb: Int,
    isFemale: Boolean,
    accessory: AccessoryType,
    posture: PlayerPosture,
  ) {
    val legSwing = sin(walkPhase) * 28f
    val yLift = if (posture == PlayerPosture.SLEEPING) 0.25f else if (posture == PlayerPosture.SITTING) -0.32f else 0f
    val sleepRoll = if (posture == PlayerPosture.SLEEPING) 90f else 0f

    // Legs
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, -0.14f, 0f, 0f, legSwing, 0.22f, 0.78f, 0.24f, pantsArgb)
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0.14f, 0f, 0f, -legSwing, 0.22f, 0.78f, 0.24f, pantsArgb)

    // Torso
    val torsoW = if (isFemale) 0.50f else 0.56f
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 0.78f, 0f, 0f, torsoW, 0.66f, 0.30f, shirtArgb)

    // Arms
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, -(torsoW * 0.5f + 0.11f), 0.80f, 0f, -legSwing * 0.8f, 0.18f, 0.60f, 0.20f, shirtArgb)
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, torsoW * 0.5f + 0.11f, 0.80f, 0f, legSwing * 0.8f, 0.18f, 0.60f, 0.20f, shirtArgb)

    // Head
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 1.46f, 0f, 0f, 0.34f, 0.34f, 0.34f, skinArgb)
    // Hair
    drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 1.72f, -0.02f, 0f, 0.36f, if (isFemale) 0.22f else 0.13f, 0.37f, hairArgb)

    // Optional Accessories
    when (accessory) {
      AccessoryType.BACKPACK -> {
        drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 0.90f, -0.22f, 0f, 0.42f, 0.48f, 0.18f, 0xFF92400E.toInt())
      }
      AccessoryType.CAP -> {
        drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 1.80f, 0.06f, 0f, 0.38f, 0.10f, 0.46f, 0xFFDC2626.toInt())
      }
      AccessoryType.SUNGLASSES -> {
        drawPart(x, y + yLift, z, yawDeg, sleepRoll, 0f, 1.62f, 0.18f, 0f, 0.30f, 0.08f, 0.06f, 0xFF09090B.toInt())
      }
      AccessoryType.NONE -> Unit
    }
  }

  private fun drawPart(
    wx: Float,
    wy: Float,
    wz: Float,
    yawDeg: Float,
    sleepRoll: Float,
    lx: Float,
    ly: Float,
    lz: Float,
    swingDeg: Float,
    sx: Float,
    sy: Float,
    sz: Float,
    colorArgb: Int,
  ) {
    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.translateM(modelMatrix, 0, wx, wy, wz)
    Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
    if (sleepRoll != 0f) {
      Matrix.rotateM(modelMatrix, 0, sleepRoll, 1f, 0f, 0f)
    }
    Matrix.translateM(modelMatrix, 0, lx, ly, lz)
    if (swingDeg != 0f) {
      Matrix.rotateM(modelMatrix, 0, swingDeg, 1f, 0f, 0f)
    }
    Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
    setModelUniforms(tintArgb = colorArgb, emissive = 0.08f, alpha = 1f)
    unitBoxMesh.draw(shader)
  }

  private fun drawRainDrops(s: BanglaLifeUiState) {
    val cx = s.activeVehicle?.x ?: s.player.x
    val cz = s.activeVehicle?.z ?: s.player.z
    for (i in 0 until 26) {
      val rx = cx + ((i * 37) % 24 - 12) * 1.1f
      val rz = cz + ((i * 53) % 24 - 12) * 1.1f
      val ry = 12f - ((animTimeSec * 18f + i * 1.3f) % 12f)
      Matrix.setIdentityM(modelMatrix, 0)
      Matrix.translateM(modelMatrix, 0, rx, ry, rz)
      Matrix.scaleM(modelMatrix, 0, 0.03f, 0.85f, 0.03f)
      setModelUniforms(tintArgb = 0xFFBAE6FD.toInt(), emissive = 0.65f, alpha = 0.55f)
      unitBoxMesh.draw(shader)
    }
  }

  private fun setModelUniforms(tintArgb: Int, emissive: Float, alpha: Float) {
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(shader.uMvpMatrixLoc, 1, false, mvpMatrix, 0)
    GLES20.glUniformMatrix4fv(shader.uModelMatrixLoc, 1, false, modelMatrix, 0)

    val r = ((tintArgb shr 16) and 0xFF) / 255f
    val g = ((tintArgb shr 8) and 0xFF) / 255f
    val b = (tintArgb and 0xFF) / 255f
    GLES20.glUniform3f(shader.uTintColorLoc, r, g, b)
    GLES20.glUniform1f(shader.uEmissiveLoc, emissive)
    GLES20.glUniform1f(shader.uAlphaLoc, alpha)
  }

  private data class Atmosphere(
    val skyR: Float,
    val skyG: Float,
    val skyB: Float,
    val sunX: Float,
    val sunY: Float,
    val sunZ: Float,
    val sunR: Float,
    val sunG: Float,
    val sunB: Float,
    val ambR: Float,
    val ambG: Float,
    val ambB: Float,
    val nightGlowFactor: Float,
  )

  private fun computeAtmosphere(hour: Float, weather: WeatherType): Atmosphere {
    val h = ((hour % 24f) + 24f) % 24f
    val sunAngle = ((h - 6f) / 12f) * PI.toFloat()
    val sunY = sin(sunAngle)
    val sunX = cos(sunAngle)
    val sunZ = 0.35f

    // Base sky & lighting by time of day
    var skyR: Float
    var skyG: Float
    var skyB: Float
    var sunR: Float
    var sunG: Float
    var sunB: Float
    var ambR: Float
    var ambG: Float
    var ambB: Float
    val nightGlow: Float

    when {
      h in 5.5f..7.5f -> {
        val t = (h - 5.5f) / 2f
        skyR = lerp(0.08f, 0.94f, t)
        skyG = lerp(0.10f, 0.64f, t)
        skyB = lerp(0.22f, 0.52f, t)
        sunR = 1.0f; sunG = 0.72f; sunB = 0.45f
        ambR = lerp(0.24f, 0.55f, t); ambG = lerp(0.26f, 0.50f, t); ambB = lerp(0.35f, 0.52f, t)
        nightGlow = 1f - t
      }
      h in 7.5f..16.5f -> {
        skyR = 0.44f; skyG = 0.78f; skyB = 0.95f
        sunR = 1.0f; sunG = 0.96f; sunB = 0.86f
        ambR = 0.56f; ambG = 0.62f; ambB = 0.66f
        nightGlow = 0f
      }
      h in 16.5f..19.0f -> {
        val t = (h - 16.5f) / 2.5f
        skyR = lerp(0.95f, 0.08f, t)
        skyG = lerp(0.54f, 0.10f, t)
        skyB = lerp(0.32f, 0.22f, t)
        sunR = 1.0f; sunG = lerp(0.65f, 0.25f, t); sunB = lerp(0.35f, 0.20f, t)
        ambR = lerp(0.55f, 0.22f, t); ambG = lerp(0.45f, 0.24f, t); ambB = lerp(0.42f, 0.34f, t)
        nightGlow = t
      }
      else -> {
        skyR = 0.05f; skyG = 0.08f; skyB = 0.16f
        sunR = 0.20f; sunG = 0.25f; sunB = 0.42f
        ambR = 0.22f; ambG = 0.26f; ambB = 0.38f
        nightGlow = 1f
      }
    }

    // Weather modifier
    when (weather) {
      WeatherType.CLOUDY -> {
        skyR *= 0.80f; skyG *= 0.84f; skyB *= 0.88f
        sunR *= 0.62f; sunG *= 0.64f; sunB *= 0.68f
      }
      WeatherType.RAIN -> {
        skyR = skyR * 0.55f + 0.12f
        skyG = skyG * 0.58f + 0.15f
        skyB = skyB * 0.68f + 0.20f
        sunR *= 0.45f; sunG *= 0.48f; sunB *= 0.55f
      }
      WeatherType.FOG -> {
        skyR = skyR * 0.50f + 0.36f
        skyG = skyG * 0.50f + 0.39f
        skyB = skyB * 0.50f + 0.42f
        sunR *= 0.55f; sunG *= 0.55f; sunB *= 0.55f
      }
      WeatherType.CLEAR -> Unit
    }

    return Atmosphere(
      skyR = skyR.coerceIn(0f, 1f),
      skyG = skyG.coerceIn(0f, 1f),
      skyB = skyB.coerceIn(0f, 1f),
      sunX = sunX,
      sunY = abs(sunY).coerceAtLeast(0.22f),
      sunZ = sunZ,
      sunR = sunR,
      sunG = sunG,
      sunB = sunB,
      ambR = ambR,
      ambG = ambG,
      ambB = ambB,
      nightGlowFactor = nightGlow,
    )
  }

  private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)
}
