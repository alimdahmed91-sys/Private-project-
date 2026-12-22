package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccessoryType
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import com.example.model.BankTransaction
import com.example.model.BusinessListing
import com.example.model.CameraMode
import com.example.model.CharacterAppearance
import com.example.model.Gender
import com.example.model.GraphicsQuality
import com.example.model.PlayerPhysicsState
import com.example.model.PropertyListing
import com.example.model.VehicleState
import com.example.model.WeatherType
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.banglaLifeDataStore by preferencesDataStore(name = "bangla_life_save")

class SaveRepository(private val context: Context) {

  private val saveKey = stringPreferencesKey("save_state_json_v1")

  suspend fun hasSavedGame(): Boolean {
    val prefs = context.banglaLifeDataStore.data.first()
    return !prefs[saveKey].isNullOrBlank()
  }

  suspend fun saveGame(state: BanglaLifeUiState) {
    val root = JSONObject().apply {
      put("language", state.language.name)
      put("cash", state.cash)
      put("bankBalance", state.bankBalance)
      put("xp", state.xp)
      put("level", state.level)
      put("health", state.health.toDouble())
      put("energy", state.energy.toDouble())
      put("timeOfDayHours", state.timeOfDayHours.toDouble())
      put("dayCount", state.dayCount)
      put("weather", state.weather.name)
      put("graphicsQuality", state.graphicsQuality.name)
      put("cameraMode", state.cameraMode.name)
      put("activeMissionId", state.activeMissionId ?: "")
      put("totalEarnings", state.totalEarnings)
      put("inventorySnacks", state.inventorySnacks)
      put("inventorySupplies", state.inventorySupplies)

      put(
        "appearance",
        JSONObject().apply {
          put("name", state.appearance.name)
          put("gender", state.appearance.gender.name)
          put("skinToneIndex", state.appearance.skinToneIndex)
          put("hairStyleIndex", state.appearance.hairStyleIndex)
          put("shirtColorIndex", state.appearance.shirtColorIndex)
          put("pantsColorIndex", state.appearance.pantsColorIndex)
          put("accessory", state.appearance.accessory.name)
        },
      )

      put(
        "player",
        JSONObject().apply {
          put("x", state.player.x.toDouble())
          put("y", state.player.y.toDouble())
          put("z", state.player.z.toDouble())
          put("yawDeg", state.player.yawDeg.toDouble())
        },
      )

      val vehiclesArr = JSONArray()
      state.vehicles.forEach { v ->
        vehiclesArr.put(
          JSONObject().apply {
            put("id", v.id)
            put("x", v.x.toDouble())
            put("z", v.z.toDouble())
            put("yawDeg", v.yawDeg.toDouble())
            put("fuel", v.fuel.toDouble())
            put("colorIndex", v.colorIndex)
            put("owned", v.owned)
          },
        )
      }
      put("vehicles", vehiclesArr)

      val propsArr = JSONArray()
      state.properties.forEach { p ->
        propsArr.put(
          JSONObject().apply {
            put("id", p.id)
            put("owned", p.owned)
            put("decorLevel", p.decorLevel)
            put("rentedOut", p.rentedOut)
          },
        )
      }
      put("properties", propsArr)

      val bizArr = JSONArray()
      state.businesses.forEach { b ->
        bizArr.put(
          JSONObject().apply {
            put("id", b.id)
            put("owned", b.owned)
            put("stockPercent", b.stockPercent)
          },
        )
      }
      put("businesses", bizArr)

      val missionArr = JSONArray()
      state.missions.forEach { m ->
        missionArr.put(
          JSONObject().apply {
            put("id", m.id)
            put("step", m.currentStepIndex)
            put("completedCount", m.completedCount)
          },
        )
      }
      put("missions", missionArr)

      val txArr = JSONArray()
      state.transactions.take(15).forEach { t ->
        txArr.put(
          JSONObject().apply {
            put("id", t.id)
            put("titleBn", t.titleBn)
            put("titleEn", t.titleEn)
            put("amount", t.amount)
            put("isCredit", t.isCredit)
            put("timeLabel", t.timeLabel)
          },
        )
      }
      put("transactions", txArr)
    }

    context.banglaLifeDataStore.edit { prefs ->
      prefs[saveKey] = root.toString()
    }
  }

  suspend fun loadGame(baseState: BanglaLifeUiState): BanglaLifeUiState? {
    val raw = context.banglaLifeDataStore.data.first()[saveKey] ?: return null
    return runCatching {
      val json = JSONObject(raw)
      val appJson = json.optJSONObject("appearance")
      val appearance = if (appJson != null) {
        CharacterAppearance(
          name = appJson.optString("name", "রাফি"),
          gender = runCatching { Gender.valueOf(appJson.optString("gender")) }.getOrDefault(Gender.MALE),
          skinToneIndex = appJson.optInt("skinToneIndex", 1),
          hairStyleIndex = appJson.optInt("hairStyleIndex", 0),
          shirtColorIndex = appJson.optInt("shirtColorIndex", 0),
          pantsColorIndex = appJson.optInt("pantsColorIndex", 0),
          accessory = runCatching { AccessoryType.valueOf(appJson.optString("accessory")) }
            .getOrDefault(AccessoryType.BACKPACK),
        )
      } else {
        baseState.appearance
      }

      val playerJson = json.optJSONObject("player")
      val player = if (playerJson != null) {
        PlayerPhysicsState(
          x = playerJson.optDouble("x", 10.0).toFloat(),
          y = playerJson.optDouble("y", 0.0).toFloat(),
          z = playerJson.optDouble("z", 44.0).toFloat(),
          yawDeg = playerJson.optDouble("yawDeg", 180.0).toFloat(),
        )
      } else {
        baseState.player
      }

      val savedVehicles = json.optJSONArray("vehicles")?.let { arr ->
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          map[obj.getString("id")] = obj
        }
        baseState.vehicles.map { v ->
          val o = map[v.id] ?: return@map v
          v.copy(
            x = o.optDouble("x", v.x.toDouble()).toFloat(),
            z = o.optDouble("z", v.z.toDouble()).toFloat(),
            yawDeg = o.optDouble("yawDeg", v.yawDeg.toDouble()).toFloat(),
            fuel = o.optDouble("fuel", v.fuel.toDouble()).toFloat(),
            colorIndex = o.optInt("colorIndex", v.colorIndex),
            owned = o.optBoolean("owned", v.owned),
          )
        }
      } ?: baseState.vehicles

      val savedProps = json.optJSONArray("properties")?.let { arr ->
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          map[o.getString("id")] = o
        }
        baseState.properties.map { p ->
          val o = map[p.id] ?: return@map p
          p.copy(
            owned = o.optBoolean("owned", p.owned),
            decorLevel = o.optInt("decorLevel", p.decorLevel),
            rentedOut = o.optBoolean("rentedOut", p.rentedOut),
          )
        }
      } ?: baseState.properties

      val savedBiz = json.optJSONArray("businesses")?.let { arr ->
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          map[o.getString("id")] = o
        }
        baseState.businesses.map { b ->
          val o = map[b.id] ?: return@map b
          b.copy(
            owned = o.optBoolean("owned", b.owned),
            stockPercent = o.optInt("stockPercent", b.stockPercent),
          )
        }
      } ?: baseState.businesses

      val savedMissions = json.optJSONArray("missions")?.let { arr ->
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          map[o.getString("id")] = o
        }
        baseState.missions.map { m ->
          val o = map[m.id] ?: return@map m
          m.copy(
            currentStepIndex = o.optInt("step", m.currentStepIndex).coerceIn(0, (m.steps.size - 1).coerceAtLeast(0)),
            completedCount = o.optInt("completedCount", m.completedCount),
          )
        }
      } ?: baseState.missions

      val savedTx = json.optJSONArray("transactions")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            add(
              BankTransaction(
                id = o.getString("id"),
                titleBn = o.getString("titleBn"),
                titleEn = o.getString("titleEn"),
                amount = o.getInt("amount"),
                isCredit = o.getBoolean("isCredit"),
                timeLabel = o.getString("timeLabel"),
              ),
            )
          }
        }
      } ?: baseState.transactions

      val activeMission = json.optString("activeMissionId", "").ifBlank { null }

      baseState.copy(
        hasSavedGame = true,
        language = runCatching { AppLanguage.valueOf(json.optString("language")) }.getOrDefault(AppLanguage.BANGLA),
        appearance = appearance,
        player = player,
        cash = json.optInt("cash", 1500),
        bankBalance = json.optInt("bankBalance", 2500),
        xp = json.optInt("xp", 0),
        level = json.optInt("level", 1),
        health = json.optDouble("health", 100.0).toFloat(),
        energy = json.optDouble("energy", 100.0).toFloat(),
        timeOfDayHours = json.optDouble("timeOfDayHours", 8.5).toFloat(),
        dayCount = json.optInt("dayCount", 1),
        weather = runCatching { WeatherType.valueOf(json.optString("weather")) }.getOrDefault(WeatherType.CLEAR),
        graphicsQuality = runCatching { GraphicsQuality.valueOf(json.optString("graphicsQuality")) }
          .getOrDefault(GraphicsQuality.MEDIUM),
        cameraMode = runCatching { CameraMode.valueOf(json.optString("cameraMode")) }
          .getOrDefault(CameraMode.THIRD_PERSON),
        vehicles = savedVehicles,
        properties = savedProps,
        businesses = savedBiz,
        missions = savedMissions,
        activeMissionId = activeMission,
        transactions = savedTx,
        totalEarnings = json.optInt("totalEarnings", 0),
        inventorySnacks = json.optInt("inventorySnacks", 2),
        inventorySupplies = json.optInt("inventorySupplies", 0),
        currentRegion = WorldCatalog.regionAt(player.x, player.z),
      )
    }.getOrNull()
  }
}
