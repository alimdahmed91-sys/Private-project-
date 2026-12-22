package com.example

import com.example.data.GameStrings
import com.example.data.WorldCatalog
import com.example.model.AppLanguage
import com.example.model.WorldRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun worldRegionsAndBridgesResolveAccurately() {
    assertEquals(WorldRegion.GREEN_VILLAGE, WorldCatalog.regionAt(18f, 56f))
    assertEquals(WorldRegion.SMALL_TOWN, WorldCatalog.regionAt(24f, -56f))
    assertEquals(WorldRegion.RIVER_SIDE, WorldCatalog.regionAt(-46f, 10f))
    assertEquals(WorldRegion.MODERN_CITY, WorldCatalog.regionAt(82f, -75f))
    assertEquals(WorldRegion.HILL_FOREST, WorldCatalog.regionAt(95f, 65f))
    assertEquals(WorldRegion.COASTAL_AREA, WorldCatalog.regionAt(-82f, -68f))

    val riverBridgeX = WorldCatalog.riverCenterX(10.5f)
    assertTrue(WorldCatalog.isOnBridge(riverBridgeX, 10.5f))
    assertFalse(WorldCatalog.isWaterAt(riverBridgeX, 10.5f))

    val openRiverX = WorldCatalog.riverCenterX(22f)
    assertTrue(WorldCatalog.isWaterAt(openRiverX, 22f))
  }

  @Test
  fun catalogContainsAllCoreVehiclesMissionsAndBilingualStrings() {
    assertEquals(7, WorldCatalog.initialVehicles().size)
    assertEquals(5, WorldCatalog.initialMissions().size)
    assertEquals(5, WorldCatalog.initialNpcs().size)
    assertTrue(WorldCatalog.buildings.size >= 15)

    assertEquals("বাংলা লাইফ ৩ডি", GameStrings.gameTitle(AppLanguage.BANGLA))
    assertEquals("BANGLA LIFE 3D", GameStrings.gameTitle(AppLanguage.ENGLISH))
  }
}
