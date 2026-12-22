package com.example.engine3d

import com.example.data.WorldCatalog
import com.example.model.BuildingKind
import com.example.model.VehicleKind
import kotlin.math.cos
import kotlin.math.sin

data class WorldSceneMeshes(
  val terrainMesh: GpuMesh,
  val waterMesh: GpuMesh,
  val buildingsMesh: GpuMesh,
  val foliageMesh: GpuMesh,
  val nightGlowMesh: GpuMesh,
) {
  fun dispose() {
    terrainMesh.dispose()
    waterMesh.dispose()
    buildingsMesh.dispose()
    foliageMesh.dispose()
    nightGlowMesh.dispose()
  }
}

object WorldMeshFactory {

  fun buildWorldMeshes(): WorldSceneMeshes {
    return WorldSceneMeshes(
      terrainMesh = buildTerrainMesh(),
      waterMesh = buildWaterMesh(),
      buildingsMesh = buildBuildingsMesh(),
      foliageMesh = buildFoliageAndLampsMesh(),
      nightGlowMesh = buildNightGlowMesh(),
    )
  }

  private fun buildTerrainMesh(): GpuMesh {
    val mb = MeshBuilder(16384)
    val S = 135f
    // Base lush Bengal meadow ground
    mb.addQuad(-S, 0f, S, S, 0f, S, S, 0f, -S, -S, 0f, -S, 0xFF3E7A38.toInt())

    // Small Town warm urban concrete ground tint
    mb.addQuad(-38f, 0.01f, -20f, 95f, 0.01f, -20f, 95f, 0.01f, -110f, -38f, 0.01f, -110f, 0xFF56605B.toInt())

    // Coastal sandy beach in south-west
    mb.addQuad(-130f, 0.02f, -34f, -66f, 0.02f, -34f, -66f, 0.02f, -125f, -130f, 0.02f, -125f, 0xFFE5C88B.toInt())

    // Green Village Paddy Fields (terraced bright green plots with mud bunds)
    addPaddyPatch(mb, 18f, 62f, 68f, 96f)
    addPaddyPatch(mb, -30f, 62f, -9f, 92f)

    // Hill & Forest scenic green hills in north-east
    mb.addCone(98f, 0f, 88f, 22f, 15f, 12, 0xFF2D6A36.toInt())
    mb.addCone(112f, 0f, 56f, 18f, 12f, 12, 0xFF25592D.toInt())
    mb.addCone(84f, 0f, 102f, 16f, 10f, 10, 0xFF34783E.toInt())

    // Paved Asphalt Roads
    // 1. Main North-South Highway
    addAsphaltRoad(mb, -5f, -114f, 5f, 114f, northSouth = true)
    // 2. Village East-West Road
    addAsphaltRoad(mb, -36f, 45.5f, 104f, 53.5f, northSouth = false)
    // 3. Town Avenue
    addAsphaltRoad(mb, -86f, -59.5f, 104f, -50.5f, northSouth = false)
    // 4. Bridge approach links & River bank track
    addAsphaltRoad(mb, -66f, 7f, 5f, 14f, northSouth = false)
    addAsphaltRoad(mb, -64f, -41f, 5f, -34f, northSouth = false)
    addAsphaltRoad(mb, -66f, -42f, -59f, 36f, northSouth = true)

    // Village Bamboo & Wood Bridge (z in 6..15 across river)
    val rcNorth = WorldCatalog.riverCenterX(10.5f)
    mb.addBox(rcNorth, 0.45f, 10.5f, 26f, 0.5f, 8.2f, 0xFF9C6635.toInt())
    for (px in -11..11 step 4) {
      mb.addBox(rcNorth + px, 1.3f, 6.6f, 0.3f, 1.4f, 0.3f, 0xFF6E4720.toInt())
      mb.addBox(rcNorth + px, 1.3f, 14.4f, 0.3f, 1.4f, 0.3f, 0xFF6E4720.toInt())
    }
    mb.addBox(rcNorth, 1.9f, 6.6f, 26f, 0.22f, 0.22f, 0xFFB8844A.toInt())
    mb.addBox(rcNorth, 1.9f, 14.4f, 26f, 0.22f, 0.22f, 0xFFB8844A.toInt())

    // Town Concrete Bridge (z in -42..-33 across river)
    val rcSouth = WorldCatalog.riverCenterX(-37.5f)
    mb.addBox(rcSouth, 0.5f, -37.5f, 27f, 0.65f, 8.4f, 0xFF94A3B8.toInt())
    mb.addBox(rcSouth, 1.35f, -41.5f, 27f, 1.1f, 0.4f, 0xFFCBD5E1.toInt())
    mb.addBox(rcSouth, 1.35f, -33.5f, 27f, 1.1f, 0.4f, 0xFFCBD5E1.toInt())

    // River Wooden Ghat / Jetty
    mb.addBox(-57f, 0.35f, 18f, 9f, 0.5f, 6f, 0xFF8C5A32.toInt())

    return mb.uploadToGpu()
  }

  private fun addPaddyPatch(mb: MeshBuilder, x0: Float, z0: Float, x1: Float, z1: Float) {
    mb.addQuad(x0, 0.03f, z1, x1, 0.03f, z1, x1, 0.03f, z0, x0, 0.03f, z0, 0xFF65A30D.toInt())
    // Mud bund borders
    mb.addBox((x0 + x1) * 0.5f, 0.14f, z0, x1 - x0, 0.22f, 0.6f, 0xFF785A3A.toInt())
    mb.addBox((x0 + x1) * 0.5f, 0.14f, z1, x1 - x0, 0.22f, 0.6f, 0xFF785A3A.toInt())
    mb.addBox(x0, 0.14f, (z0 + z1) * 0.5f, 0.6f, 0.22f, z1 - z0, 0xFF785A3A.toInt())
    mb.addBox(x1, 0.14f, (z0 + z1) * 0.5f, 0.6f, 0.22f, z1 - z0, 0xFF785A3A.toInt())
  }

  private fun addAsphaltRoad(mb: MeshBuilder, x0: Float, z0: Float, x1: Float, z1: Float, northSouth: Boolean) {
    val y = 0.04f
    mb.addQuad(x0, y, z1, x1, y, z1, x1, y, z0, x0, y, z0, 0xFF2B303A.toInt())
    val stripeColor = 0xFFF1F5F9.toInt()
    if (northSouth) {
      val cx = (x0 + x1) * 0.5f
      var z = z0 + 2f
      while (z < z1 - 2f) {
        mb.addQuad(cx - 0.18f, y + 0.015f, z + 2.2f, cx + 0.18f, y + 0.015f, z + 2.2f, cx + 0.18f, y + 0.015f, z, cx - 0.18f, y + 0.015f, z, stripeColor)
        z += 6f
      }
    } else {
      val cz = (z0 + z1) * 0.5f
      var x = x0 + 2f
      while (x < x1 - 2f) {
        mb.addQuad(x, y + 0.015f, cz + 0.18f, x + 2.2f, y + 0.015f, cz + 0.18f, x + 2.2f, y + 0.015f, cz - 0.18f, x, y + 0.015f, cz - 0.18f, stripeColor)
        x += 6f
      }
    }
  }

  private fun buildWaterMesh(): GpuMesh {
    val mb = MeshBuilder(4096)
    val waterColor = 0xFF0E7490.toInt()
    // Winding river segments along z from -125 to 125
    var z = -125f
    val step = 10f
    while (z < 125f) {
      val zNext = z + step
      val c0 = WorldCatalog.riverCenterX(z)
      val c1 = WorldCatalog.riverCenterX(zNext)
      val hw = 10.5f
      mb.addQuad(
        c1 - hw, 0.06f, zNext,
        c1 + hw, 0.06f, zNext,
        c0 + hw, 0.06f, z,
        c0 - hw, 0.06f, z,
        waterColor,
      )
      z = zNext
    }
    // Coastal sea bay in south-west corner
    mb.addQuad(-135f, 0.06f, -48f, -70f, 0.06f, -48f, -70f, 0.06f, -135f, -135f, 0.06f, -135f, 0xFF0284C7.toInt())
    return mb.uploadToGpu()
  }

  private fun buildBuildingsMesh(): GpuMesh {
    val mb = MeshBuilder(16384)
    WorldCatalog.buildings.forEach { b ->
      when (b.kind) {
        BuildingKind.MOSQUE -> {
          // Main prayer hall
          mb.addBox(b.x, b.height * 0.5f, b.z, b.width, b.height, b.depth, b.primaryColor)
          // Green Dome
          mb.addSphere(b.x, b.height + 1.2f, b.z, 3.3f, 8, 12, b.roofColor)
          // Tall Minaret
          mb.addCylinder(b.x + b.width * 0.42f, 0f, b.z + b.depth * 0.42f, 1.1f, 0.85f, b.height + 6.5f, 10, b.primaryColor)
          mb.addCone(b.x + b.width * 0.42f, b.height + 6.5f, b.z + b.depth * 0.42f, 1.15f, 2.8f, 10, 0xFFF59E0B.toInt())
          // Arched Door
          mb.addBox(b.x, 1.6f, b.z + b.depth * 0.5f + 0.08f, 2.4f, 3.2f, 0.2f, 0xFF065F46.toInt())
        }
        BuildingKind.PETROL_PUMP -> {
          // Canopy roof on 4 pillars
          mb.addBox(b.x, b.height - 0.5f, b.z, b.width, 1.0f, b.depth, b.roofColor)
          mb.addBox(b.x, b.height - 0.05f, b.z, b.width + 0.3f, 0.35f, b.depth + 0.3f, b.primaryColor)
          val px = b.width * 0.4f
          val pz = b.depth * 0.38f
          mb.addBox(b.x - px, b.height * 0.5f, b.z - pz, 0.6f, b.height, 0.6f, 0xFFE2E8F0.toInt())
          mb.addBox(b.x + px, b.height * 0.5f, b.z - pz, 0.6f, b.height, 0.6f, 0xFFE2E8F0.toInt())
          mb.addBox(b.x - px, b.height * 0.5f, b.z + pz, 0.6f, b.height, 0.6f, 0xFFE2E8F0.toInt())
          mb.addBox(b.x + px, b.height * 0.5f, b.z + pz, 0.6f, b.height, 0.6f, 0xFFE2E8F0.toInt())
          // Dispenser islands
          mb.addBox(b.x - 2.2f, 1.1f, b.z, 1.2f, 2.2f, 1.1f, 0xFFDC2626.toInt())
          mb.addBox(b.x + 2.2f, 1.1f, b.z, 1.2f, 2.2f, 1.1f, 0xFF10B981.toInt())
        }
        BuildingKind.HOSPITAL -> {
          mb.addBox(b.x, b.height * 0.5f, b.z, b.width, b.height, b.depth, b.primaryColor)
          mb.addBox(b.x, b.height + 0.35f, b.z, b.width + 0.4f, 0.7f, b.depth + 0.4f, b.roofColor)
          // Medical Cross on front
          mb.addBox(b.x, b.height * 0.68f, b.z + b.depth * 0.5f + 0.1f, 3.0f, 0.8f, 0.2f, 0xFFE11D48.toInt())
          mb.addBox(b.x, b.height * 0.68f, b.z + b.depth * 0.5f + 0.1f, 0.8f, 3.0f, 0.2f, 0xFFE11D48.toInt())
          mb.addBox(b.x, 1.5f, b.z + b.depth * 0.5f + 0.08f, 2.8f, 3.0f, 0.2f, 0xFF0284C7.toInt())
        }
        BuildingKind.CITY_TOWER -> {
          mb.addBox(b.x, b.height * 0.5f, b.z, b.width, b.height, b.depth, b.primaryColor)
          mb.addBox(b.x, b.height + 0.6f, b.z, b.width * 0.75f, 1.2f, b.depth * 0.75f, b.roofColor)
          // Glass band accents
          var fy = 4f
          while (fy < b.height - 1f) {
            mb.addBox(b.x, fy, b.z, b.width + 0.15f, 1.1f, b.depth + 0.15f, 0xFF38BDF8.toInt())
            fy += 4.2f
          }
        }
        BuildingKind.CAMP_TENT -> {
          mb.addCone(b.x, 0f, b.z, b.width * 0.55f, b.height, 4, b.primaryColor)
        }
        else -> {
          // Standard Bangladeshi village house, shop, school, restaurant, bank, garage
          mb.addBox(b.x, b.height * 0.5f, b.z, b.width, b.height, b.depth, b.primaryColor)
          if (b.kind == BuildingKind.VILLAGE_HOUSE || b.kind == BuildingKind.SCHOOL || b.kind == BuildingKind.PURCHASABLE_PLOT) {
            mb.addGableRoof(b.x, b.height, b.z, b.width + 0.9f, 2.0f, b.depth + 0.9f, b.roofColor)
          } else {
            mb.addBox(b.x, b.height + 0.35f, b.z, b.width + 0.7f, 0.7f, b.depth + 0.7f, b.roofColor)
          }
          // Door on front face
          mb.addBox(b.x, 1.35f, b.z + b.depth * 0.5f + 0.06f, 1.8f, 2.7f, 0.16f, 0xFF78350F.toInt())
        }
      }
    }
    return mb.uploadToGpu()
  }

  private fun buildFoliageAndLampsMesh(): GpuMesh {
    val mb = MeshBuilder(16384)
    WorldCatalog.trees.forEach { t ->
      if (t.isPalm) {
        // Coconut / Palm tree
        mb.addCylinder(t.x, 0f, t.z, 0.42f * t.scale, 0.24f * t.scale, 6.2f * t.scale, 8, 0xFF7C4A2D.toInt())
        val topY = 6.0f * t.scale
        mb.addCone(t.x, topY, t.z, 2.8f * t.scale, 1.4f * t.scale, 7, 0xFF15803D.toInt())
        mb.addCone(t.x, topY + 0.7f * t.scale, t.z, 2.0f * t.scale, 1.3f * t.scale, 7, 0xFF22C55E.toInt())
      } else {
        // Mango / Banyan leafy tree
        mb.addCylinder(t.x, 0f, t.z, 0.55f * t.scale, 0.38f * t.scale, 3.2f * t.scale, 8, 0xFF6B3E26.toInt())
        mb.addSphere(t.x, 4.4f * t.scale, t.z, 2.35f * t.scale, 6, 10, 0xFF16A34A.toInt())
      }
    }

    // Street Lamp Poles along main road & town avenue
    val lampPositions = listOf(
      6.2f to 42f, -6.2f to 24f, 6.2f to -12f, -6.2f to -28f,
      6.2f to -48f, -24f to -49f, 24f to -49f, 48f to -49f,
    )
    lampPositions.forEach { (lx, lz) ->
      mb.addCylinder(lx, 0f, lz, 0.16f, 0.11f, 5.2f, 6, 0xFF475569.toInt())
      mb.addBox(lx, 5.2f, lz, 0.65f, 0.25f, 0.45f, 0xFF334155.toInt())
    }
    return mb.uploadToGpu()
  }

  private fun buildNightGlowMesh(): GpuMesh {
    val mb = MeshBuilder(2048)
    val lampPositions = listOf(
      6.2f to 42f, -6.2f to 24f, 6.2f to -12f, -6.2f to -28f,
      6.2f to -48f, -24f to -49f, 24f to -49f, 48f to -49f,
    )
    lampPositions.forEach { (lx, lz) ->
      mb.addSphere(lx, 4.95f, lz, 0.34f, 4, 6, 0xFFFDE047.toInt())
    }

    // Lit building windows
    WorldCatalog.buildings.forEach { b ->
      if (b.width >= 8f) {
        val wy = (b.height * 0.52f).coerceAtMost(3.2f)
        mb.addBox(b.x - b.width * 0.25f, wy, b.z + b.depth * 0.5f + 0.05f, 1.3f, 1.1f, 0.12f, 0xFFFDE68A.toInt())
        mb.addBox(b.x + b.width * 0.25f, wy, b.z + b.depth * 0.5f + 0.05f, 1.3f, 1.1f, 0.12f, 0xFFFDE68A.toInt())
      }
    }
    return mb.uploadToGpu()
  }

  fun buildVehicleMesh(kind: VehicleKind): GpuMesh {
    val mb = MeshBuilder(2048)
    when (kind) {
      VehicleKind.MOTORCYCLE -> {
        mb.addBox(0f, 0.72f, 0f, 0.55f, 0.5f, 1.75f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.05f, 0.5f, 0.85f, 0.18f, 0.2f, 0xFF1E293B.toInt())
        mb.addCylinder(0f, 0.15f, 0.68f, 0.32f, 0.32f, 0.2f, 8, 0xFF111827.toInt())
        mb.addCylinder(0f, 0.15f, -0.68f, 0.32f, 0.32f, 0.2f, 8, 0xFF111827.toInt())
      }
      VehicleKind.CNG -> {
        // Iconic Green body + Yellow canopy
        mb.addBox(0f, 0.75f, -0.1f, 1.55f, 0.85f, 2.35f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.58f, -0.15f, 1.5f, 0.85f, 2.0f, 0xFFFACC15.toInt())
        mb.addBox(0f, 1.25f, 0.9f, 1.35f, 0.55f, 0.15f, 0xFF7DD3FC.toInt())
        addWheelPair(mb, 0.8f, 0.34f, -0.8f)
        mb.addBox(0f, 0.34f, 0.95f, 0.26f, 0.55f, 0.55f, 0xFF111827.toInt())
      }
      VehicleKind.PRIVATE_CAR -> {
        mb.addBox(0f, 0.65f, 0f, 1.9f, 0.68f, 3.8f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.25f, -0.2f, 1.68f, 0.65f, 2.1f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.25f, -0.2f, 1.72f, 0.45f, 1.85f, 0xFFBAE6FD.toInt())
        addWheelPair(mb, 0.95f, 0.38f, 1.15f)
        addWheelPair(mb, 0.95f, 0.38f, -1.15f)
      }
      VehicleKind.BUS -> {
        mb.addBox(0f, 1.45f, 0f, 2.4f, 2.1f, 6.4f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.85f, 0f, 2.45f, 0.75f, 5.8f, 0xFFBAE6FD.toInt())
        addWheelPair(mb, 1.18f, 0.48f, 2.0f)
        addWheelPair(mb, 1.18f, 0.48f, -2.0f)
      }
      VehicleKind.TRUCK -> {
        mb.addBox(0f, 1.15f, 1.6f, 2.15f, 1.55f, 1.85f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.35f, 2.45f, 1.9f, 0.7f, 0.15f, 0xFFBAE6FD.toInt())
        mb.addBox(0f, 1.25f, -1.0f, 2.25f, 1.65f, 3.4f, 0xFFD97706.toInt())
        addWheelPair(mb, 1.1f, 0.46f, 1.6f)
        addWheelPair(mb, 1.1f, 0.46f, -1.6f)
      }
      VehicleKind.TRACTOR -> {
        mb.addBox(0f, 0.95f, 0.4f, 1.5f, 0.95f, 2.5f, 0xFFFFFFFF.toInt())
        mb.addBox(0f, 1.75f, -0.55f, 1.45f, 0.9f, 1.15f, 0xFF334155.toInt())
        addWheelPair(mb, 0.92f, 0.62f, -0.75f, radius = 0.62f)
        addWheelPair(mb, 0.78f, 0.38f, 1.2f, radius = 0.38f)
      }
      VehicleKind.BOAT -> {
        mb.addBox(0f, 0.35f, 0f, 1.75f, 0.65f, 4.6f, 0xFFFFFFFF.toInt())
        mb.addCone(0f, 0.35f, 2.3f, 0.9f, 1.0f, 4, 0xFF78350F.toInt())
        mb.addBox(0f, 1.25f, -0.3f, 1.55f, 0.18f, 2.4f, 0xFFD97706.toInt())
      }
    }
    return mb.uploadToGpu()
  }

  private fun addWheelPair(mb: MeshBuilder, halfTrack: Float, y: Float, z: Float, radius: Float = 0.38f) {
    mb.addBox(-halfTrack, y, z, 0.28f, radius * 2f, radius * 2f, 0xFF111827.toInt())
    mb.addBox(halfTrack, y, z, 0.28f, radius * 2f, radius * 2f, 0xFF111827.toInt())
  }

  fun buildUnitBoxMesh(): GpuMesh {
    val mb = MeshBuilder(128)
    mb.addBox(0f, 0.5f, 0f, 1f, 1f, 1f, 0xFFFFFFFF.toInt())
    return mb.uploadToGpu()
  }

  fun buildBeaconMesh(): GpuMesh {
    val mb = MeshBuilder(256)
    mb.addCylinder(0f, 0f, 0f, 1.3f, 0.5f, 18f, 10, 0xFF10B981.toInt())
    mb.addCone(0f, 2.5f, 0f, 1.1f, 2.0f, 6, 0xFFF59E0B.toInt())
    return mb.uploadToGpu()
  }
}
