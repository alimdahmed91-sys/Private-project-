package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameStrings
import com.example.data.SaveRepository
import com.example.data.WorldCatalog
import com.example.model.AccessoryType
import com.example.model.ActiveInteraction
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import com.example.model.BankTransaction
import com.example.model.BuildingKind
import com.example.model.CameraMode
import com.example.model.Gender
import com.example.model.GraphicsQuality
import com.example.model.InteractionType
import com.example.model.NpcState
import com.example.model.PhoneAppTab
import com.example.model.PlayerPhysicsState
import com.example.model.PlayerPosture
import com.example.model.ScreenMode
import com.example.model.VehicleKind
import com.example.model.VehicleState
import com.example.model.WeatherType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class GameViewModel(application: Application) : AndroidViewModel(application) {

  private val saveRepo = SaveRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(createFreshState())
  val uiState: StateFlow<BanglaLifeUiState> = _uiState.asStateFlow()

  // Live input state (updated from Compose touch controls without triggering extra layout passes)
  @Volatile
  private var joyX = 0f

  @Volatile
  private var joyY = 0f

  @Volatile
  private var throttlePressed = false

  @Volatile
  private var brakePressed = false

  private var bannerTimerSec = 0f
  private var autoSaveAccumSec = 0f
  private var weatherTimerSec = 0f

  init {
    viewModelScope.launch {
      val hasSave = saveRepo.hasSavedGame()
      _uiState.update { it.copy(hasSavedGame = hasSave) }
    }
    startSimulationLoop()
  }

  private fun createFreshState(): BanglaLifeUiState {
    return BanglaLifeUiState(
      vehicles = WorldCatalog.initialVehicles(),
      npcs = WorldCatalog.initialNpcs(),
      properties = WorldCatalog.initialProperties(),
      businesses = WorldCatalog.initialBusinesses(),
      missions = WorldCatalog.initialMissions(),
      activeMissionId = "m_delivery",
      transactions = listOf(
        BankTransaction(
          id = "tx_init",
          titleBn = "প্রারম্ভিক সঞ্চয়",
          titleEn = "Starter Savings",
          amount = 2500,
          isCredit = true,
          timeLabel = "Day 1",
        ),
      ),
    )
  }

  fun setJoystick(x: Float, y: Float) {
    joyX = x.coerceIn(-1f, 1f)
    joyY = y.coerceIn(-1f, 1f)
  }

  fun setPedals(gas: Boolean, brake: Boolean) {
    throttlePressed = gas
    brakePressed = brake
  }

  fun orbitCamera(deltaYawDeg: Float, deltaPitchDeg: Float) {
    _uiState.update { s ->
      s.copy(
        cameraYawOffsetDeg = (s.cameraYawOffsetDeg + deltaYawDeg) % 360f,
        cameraPitchDeg = (s.cameraPitchDeg + deltaPitchDeg).coerceIn(
          if (s.cameraMode == CameraMode.FIRST_PERSON) -22f else 8f,
          if (s.cameraMode == CameraMode.FIRST_PERSON) 28f else 50f,
        ),
      )
    }
  }

  fun toggleLanguage() {
    _uiState.update {
      it.copy(
        language = if (it.language == AppLanguage.BANGLA) AppLanguage.ENGLISH else AppLanguage.BANGLA,
      )
    }
  }

  fun openCharacterCreator() {
    _uiState.update { it.copy(screenMode = ScreenMode.CHARACTER_CREATOR) }
  }

  fun backToTitle() {
    _uiState.update { it.copy(screenMode = ScreenMode.TITLE, isPaused = false, activePhoneTab = null) }
  }

  fun continueSavedGame() {
    viewModelScope.launch {
      val loaded = saveRepo.loadGame(createFreshState())
      if (loaded != null) {
        _uiState.value = loaded.copy(screenMode = ScreenMode.PLAYING, isPaused = false)
        postBanner("স্বাগতম ${loaded.appearance.name}!", "Welcome back, ${loaded.appearance.name}!")
      } else {
        _uiState.update { it.copy(screenMode = ScreenMode.CHARACTER_CREATOR) }
      }
    }
  }

  fun startNewWorld() {
    val currentApp = _uiState.value.appearance
    val currentLang = _uiState.value.language
    val fresh = createFreshState().copy(
      screenMode = ScreenMode.PLAYING,
      language = currentLang,
      appearance = currentApp,
      hasSavedGame = _uiState.value.hasSavedGame,
    )
    _uiState.value = fresh
    postBanner("সবুজ গ্রামে স্বাগতম! রাস্তায় গিয়ে মোটরসাইকেলে উঠুন।", "Welcome to Green Village! Walk to the road and hop on your motorcycle.")
    saveGameNow(silent = true)
  }

  fun updateAppearance(
    name: String? = null,
    gender: Gender? = null,
    skinToneIndex: Int? = null,
    hairStyleIndex: Int? = null,
    shirtColorIndex: Int? = null,
    pantsColorIndex: Int? = null,
    accessory: AccessoryType? = null,
  ) {
    _uiState.update { s ->
      val a = s.appearance
      s.copy(
        appearance = a.copy(
          name = name ?: a.name,
          gender = gender ?: a.gender,
          skinToneIndex = skinToneIndex ?: a.skinToneIndex,
          hairStyleIndex = hairStyleIndex ?: a.hairStyleIndex,
          shirtColorIndex = shirtColorIndex ?: a.shirtColorIndex,
          pantsColorIndex = pantsColorIndex ?: a.pantsColorIndex,
          accessory = accessory ?: a.accessory,
        ),
      )
    }
  }

  fun toggleRun() {
    _uiState.update { s ->
      s.copy(
        player = s.player.copy(
          isRunning = !s.player.isRunning,
          posture = PlayerPosture.STANDING,
        ),
      )
    }
  }

  fun jump() {
    _uiState.update { s ->
      if (s.player.activeVehicleId != null || !s.player.isGrounded) return@update s
      s.copy(
        player = s.player.copy(
          vy = 7.5f,
          isGrounded = false,
          posture = PlayerPosture.STANDING,
        ),
      )
    }
  }

  fun setPosture(posture: PlayerPosture) {
    _uiState.update { s ->
      if (s.player.activeVehicleId != null) return@update s
      val newEnergy = if (posture == PlayerPosture.SLEEPING) 100f else s.energy
      val newHealth = if (posture == PlayerPosture.SLEEPING) (s.health + 20f).coerceAtMost(100f) else s.health
      val newTime = if (posture == PlayerPosture.SLEEPING) (s.timeOfDayHours + 6f) % 24f else s.timeOfDayHours
      s.copy(
        player = s.player.copy(posture = posture),
        energy = newEnergy,
        health = newHealth,
        timeOfDayHours = newTime,
      )
    }
    if (posture == PlayerPosture.SLEEPING) {
      postBanner("ভালো ঘুম হয়েছে! শক্তি ১০০% পূর্ণ।", "Rested well! Energy restored to 100%.")
    }
  }

  fun toggleCameraMode() {
    _uiState.update { s ->
      val next = if (s.cameraMode == CameraMode.THIRD_PERSON) CameraMode.FIRST_PERSON else CameraMode.THIRD_PERSON
      s.copy(
        cameraMode = next,
        cameraYawOffsetDeg = 0f,
        cameraPitchDeg = if (next == CameraMode.FIRST_PERSON) 4f else 18f,
      )
    }
  }

  fun togglePause() {
    _uiState.update { it.copy(isPaused = !it.isPaused, activePhoneTab = null) }
  }

  fun openPhoneTab(tab: PhoneAppTab?) {
    _uiState.update { it.copy(activePhoneTab = tab, isPaused = false, activeDialogueNpc = null) }
  }

  fun dismissDialogue() {
    _uiState.update { it.copy(activeDialogueNpc = null) }
  }

  fun setGraphicsQuality(q: GraphicsQuality) {
    _uiState.update { it.copy(graphicsQuality = q) }
  }

  fun setWeather(w: WeatherType) {
    _uiState.update { it.copy(weather = w) }
  }

  fun advanceTimeHours(hours: Float) {
    _uiState.update { s ->
      val total = s.timeOfDayHours + hours
      val newDay = s.dayCount + (total / 24f).toInt()
      s.copy(timeOfDayHours = total % 24f, dayCount = newDay)
    }
  }

  fun saveGameNow(silent: Boolean = false) {
    val snapshot = _uiState.value
    viewModelScope.launch {
      saveRepo.saveGame(snapshot)
      _uiState.update { it.copy(hasSavedGame = true) }
      if (!silent) {
        postBanner(
          GameStrings.savedNotice(AppLanguage.BANGLA),
          GameStrings.savedNotice(AppLanguage.ENGLISH),
        )
      }
    }
  }

  fun triggerInteract() {
    val s = _uiState.value
    if (s.player.activeVehicleId != null) {
      // If near petrol pump while driving, refuel first if fuel < 95, else exit
      val pump = WorldCatalog.buildings.firstOrNull { it.kind == BuildingKind.PETROL_PUMP }
      if (pump != null && hypot(s.player.x - pump.x, s.player.z - pump.z) < 12f && (s.activeVehicle?.fuel ?: 100f) < 95f) {
        refuelActiveVehicle()
        return
      }
      exitVehicle()
      return
    }

    val act = s.nearbyInteraction ?: return
    when (act.actionType) {
      InteractionType.ENTER_VEHICLE -> enterVehicle(act.targetId)
      InteractionType.TALK_NPC -> {
        val npc = s.npcs.firstOrNull { it.id == act.targetId }
        if (npc != null) {
          _uiState.update { it.copy(activeDialogueNpc = npc) }
        }
      }
      InteractionType.REFUEL_VEHICLE -> refuelActiveVehicle()
      InteractionType.BANK_TERMINAL -> openPhoneTab(PhoneAppTab.BANK)
      InteractionType.SLEEP_HOME -> setPosture(PlayerPosture.SLEEPING)
      InteractionType.OPEN_DOOR -> {
        val b = WorldCatalog.buildings.firstOrNull { it.id == act.targetId }
        postBanner(
          "${b?.nameBn ?: "বাড়ি"} — দরজা খোলা হয়েছে ও বিশ্রাম নেওয়া হয়েছে।",
          "${b?.nameEn ?: "Building"} — Door opened & rested inside.",
        )
        _uiState.update { st -> st.copy(energy = (st.energy + 35f).coerceAtMost(100f)) }
      }
      InteractionType.SHOP_BUY_FOOD -> {
        val b = WorldCatalog.buildings.firstOrNull { it.id == act.targetId }
        val cost = when (b?.kind) {
          BuildingKind.HOSPITAL -> 100
          BuildingKind.RESTAURANT -> 120
          else -> 40
        }
        if (s.cash >= cost) {
          _uiState.update { st ->
            st.copy(
              cash = st.cash - cost,
              health = 100f,
              energy = 100f,
              inventorySnacks = st.inventorySnacks + 1,
            )
          }
          postBanner("স্বাস্থ্য ও শক্তি ১০০% হয়েছে (-৳$cost)", "Health & Energy restored to 100% (-৳$cost)")
        } else {
          postBanner("পর্যাপ্ত নগদ টাকা নেই!", "Not enough cash!")
        }
      }
      InteractionType.MISSION_CHECKPOINT -> Unit
    }
  }

  fun enterVehicle(vehicleId: String) {
    _uiState.update { s ->
      val v = s.vehicles.firstOrNull { it.id == vehicleId } ?: return@update s
      s.copy(
        player = s.player.copy(
          activeVehicleId = v.id,
          x = v.x,
          y = v.y,
          z = v.z,
          posture = PlayerPosture.STANDING,
        ),
        cameraYawOffsetDeg = 0f,
      )
    }
    val vName = _uiState.value.activeVehicle?.kind
    if (vName != null) {
      postBanner("${vName.nameBn} চালাচ্ছেন", "Driving ${vName.nameEn}")
    }
  }

  fun exitVehicle() {
    _uiState.update { s ->
      val v = s.activeVehicle ?: return@update s
      val sideRad = Math.toRadians((v.yawDeg + 90f).toDouble()).toFloat()
      var exitX = v.x + sin(sideRad) * 2.2f
      var exitZ = v.z + cos(sideRad) * 2.2f
      if (v.kind.isWatercraft && WorldCatalog.isWaterAt(exitX, exitZ)) {
        // Snap onto nearest dry riverbank/ghat
        exitX = -57f
        exitZ = 18f
      }
      s.copy(
        player = s.player.copy(
          activeVehicleId = null,
          x = exitX,
          y = 0f,
          z = exitZ,
          yawDeg = v.yawDeg,
        ),
        vehicles = s.vehicles.map { if (it.id == v.id) it.copy(speed = 0f) else it },
      )
    }
    throttlePressed = false
    brakePressed = false
  }

  fun refuelActiveVehicle() {
    val s = _uiState.value
    val target = s.activeVehicle ?: s.vehicles.minByOrNull { hypot(it.x - s.player.x, it.z - s.player.z) } ?: return
    val cost = 120
    if (s.cash < cost) {
      postBanner("জ্বালানি ভরতে ৳$cost প্রয়োজন", "Need ৳$cost cash to refuel")
      return
    }
    _uiState.update { st ->
      st.copy(
        cash = st.cash - cost,
        vehicles = st.vehicles.map { if (it.id == target.id) it.copy(fuel = 100f) else it },
      )
    }
    postBanner("ট্যাংক পূর্ণ হয়েছে (-৳$cost)", "Fuel tank filled (-৳$cost)")
  }

  fun selectMission(missionId: String?) {
    _uiState.update { it.copy(activeMissionId = missionId, activePhoneTab = null) }
    val m = _uiState.value.activeMission
    if (m != null) {
      postBanner("মিশন শুরু: ${m.titleBn}", "Mission started: ${m.titleEn}")
    }
  }

  fun buyOrSummonVehicle(vehicleId: String) {
    val s = _uiState.value
    val v = s.vehicles.firstOrNull { it.id == vehicleId } ?: return
    if (v.owned) {
      // Summon near player!
      val px = s.player.x
      val pz = s.player.z
      val spawnX = if (v.kind.isWatercraft) -50f else (px + 4.5f).coerceIn(-115f, 115f)
      val spawnZ = if (v.kind.isWatercraft) 22f else (pz + 3.5f).coerceIn(-115f, 115f)
      _uiState.update { st ->
        st.copy(
          vehicles = st.vehicles.map {
            if (it.id == v.id) it.copy(x = spawnX, z = spawnZ, fuel = it.fuel.coerceAtLeast(35f)) else it
          },
          activePhoneTab = null,
        )
      }
      postBanner("${v.kind.nameBn} আপনার কাছে আনা হয়েছে!", "${v.kind.nameEn} delivered nearby!")
    } else {
      if (s.cash < v.kind.price) {
        postBanner("কিনতে ৳${v.kind.price} নগদ প্রয়োজন", "Need ৳${v.kind.price} cash to buy")
        return
      }
      _uiState.update { st ->
        st.copy(
          cash = st.cash - v.kind.price,
          vehicles = st.vehicles.map { if (it.id == v.id) it.copy(owned = true, fuel = 100f) else it },
        )
      }
      postBanner("অভিনন্দন! ${v.kind.nameBn} কেনা হয়েছে!", "Bought ${v.kind.nameEn}!")
    }
  }

  fun cycleVehicleColor(vehicleId: String) {
    _uiState.update { s ->
      s.copy(
        vehicles = s.vehicles.map {
          if (it.id == vehicleId) {
            it.copy(colorIndex = (it.colorIndex + 1) % WorldCatalog.vehiclePaintColors.size)
          } else {
            it
          }
        },
      )
    }
  }

  fun buyOrManageProperty(propertyId: String) {
    val s = _uiState.value
    val p = s.properties.firstOrNull { it.id == propertyId } ?: return
    if (!p.owned) {
      if (s.cash < p.price) {
        postBanner("কিনতে ৳${p.price} নগদ প্রয়োজন", "Need ৳${p.price} cash to buy property")
        return
      }
      _uiState.update { st ->
        st.copy(
          cash = st.cash - p.price,
          properties = st.properties.map { if (it.id == p.id) it.copy(owned = true, decorLevel = 1) else it },
        )
      }
      postBanner("নতুন বাড়ি/জমি কেনা সম্পন্ন!", "Property purchased!")
    } else {
      // Upgrade decor level
      val upgradeCost = 400 * (p.decorLevel + 1)
      if (p.decorLevel >= 3) {
        // Toggle rent out
        _uiState.update { st ->
          st.copy(
            properties = st.properties.map { if (it.id == p.id) it.copy(rentedOut = !it.rentedOut) else it },
          )
        }
      } else if (s.cash >= upgradeCost) {
        _uiState.update { st ->
          st.copy(
            cash = st.cash - upgradeCost,
            properties = st.properties.map {
              if (it.id == p.id) it.copy(decorLevel = it.decorLevel + 1) else it
            },
          )
        }
        postBanner("বাড়ি সাজানো হয়েছে (লেভেল ${p.decorLevel + 1})", "Home upgraded to Level ${p.decorLevel + 1}")
      } else {
        postBanner("সাজাতে ৳$upgradeCost প্রয়োজন", "Need ৳$upgradeCost to furnish")
      }
    }
  }

  fun togglePropertyRent(propertyId: String) {
    _uiState.update { st ->
      st.copy(
        properties = st.properties.map {
          if (it.id == propertyId && it.owned) it.copy(rentedOut = !it.rentedOut) else it
        },
      )
    }
  }

  fun buyOrCollectBusiness(bizId: String) {
    val s = _uiState.value
    val b = s.businesses.firstOrNull { it.id == bizId } ?: return
    if (!b.owned) {
      if (s.cash < b.price) {
        postBanner("ব্যবসা কিনতে ৳${b.price} প্রয়োজন", "Need ৳${b.price} cash to buy business")
        return
      }
      _uiState.update { st ->
        st.copy(
          cash = st.cash - b.price,
          businesses = st.businesses.map { if (it.id == b.id) it.copy(owned = true, stockPercent = 100) else it },
        )
      }
      postBanner("${b.nameBn} এখন আপনার!", "You now own ${b.nameEn}!")
    } else if (b.stockPercent < 30) {
      val restockCost = 180
      if (s.cash >= restockCost) {
        _uiState.update { st ->
          st.copy(
            cash = st.cash - restockCost,
            businesses = st.businesses.map { if (it.id == b.id) it.copy(stockPercent = 100) else it },
          )
        }
        postBanner("দোকানের মালামাল ভরা হয়েছে (-৳$restockCost)", "Business restocked (-৳$restockCost)")
      }
    } else {
      val earned = (b.profitPerCycle * (b.stockPercent / 100f)).toInt().coerceAtLeast(80)
      _uiState.update { st ->
        st.copy(
          cash = st.cash + earned,
          totalEarnings = st.totalEarnings + earned,
          businesses = st.businesses.map {
            if (it.id == b.id) it.copy(stockPercent = (it.stockPercent - 25).coerceAtLeast(10)) else it
          },
        )
      }
      postBanner("ব্যবসা থেকে আয়: +৳$earned", "Business profit collected: +৳$earned")
    }
  }

  fun bankDeposit(amount: Int) {
    val s = _uiState.value
    val actual = amount.coerceAtMost(s.cash)
    if (actual <= 0) return
    val tx = BankTransaction("tx_${System.currentTimeMillis()}", "টাকা জমা", "Cash Deposit", actual, true, "Day ${s.dayCount}")
    _uiState.update {
      it.copy(
        cash = it.cash - actual,
        bankBalance = it.bankBalance + actual,
        transactions = listOf(tx) + it.transactions.take(14),
      )
    }
  }

  fun bankWithdraw(amount: Int) {
    val s = _uiState.value
    val actual = amount.coerceAtMost(s.bankBalance)
    if (actual <= 0) return
    val tx = BankTransaction("tx_${System.currentTimeMillis()}", "টাকা উত্তোলন", "Cash Withdrawal", actual, false, "Day ${s.dayCount}")
    _uiState.update {
      it.copy(
        cash = it.cash + actual,
        bankBalance = it.bankBalance - actual,
        transactions = listOf(tx) + it.transactions.take(14),
      )
    }
  }

  fun eatSnack() {
    _uiState.update { s ->
      if (s.inventorySnacks <= 0) return@update s
      s.copy(
        inventorySnacks = s.inventorySnacks - 1,
        health = (s.health + 25f).coerceAtMost(100f),
        energy = (s.energy + 35f).coerceAtMost(100f),
      )
    }
  }

  fun teleportToRegion(x: Float, z: Float) {
    _uiState.update { s ->
      s.copy(
        player = s.player.copy(x = x, y = 0f, z = z, activeVehicleId = null),
        currentRegion = WorldCatalog.regionAt(x, z),
        activePhoneTab = null,
      )
    }
  }

  private fun postBanner(bn: String, en: String) {
    bannerTimerSec = 4.0f
    _uiState.update { it.copy(statusBannerBn = bn, statusBannerEn = en) }
  }

  private fun startSimulationLoop() {
    viewModelScope.launch {
      var lastNs = System.nanoTime()
      while (isActive) {
        delay(16L) // ~60 Hz
        val now = System.nanoTime()
        val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
        lastNs = now

        val cur = _uiState.value
        if (cur.screenMode == ScreenMode.PLAYING && !cur.isPaused) {
          stepWorld(dt)
        }
      }
    }
  }

  private fun stepWorld(dt: Float) {
    if (bannerTimerSec > 0f) {
      bannerTimerSec -= dt
      if (bannerTimerSec <= 0f) {
        _uiState.update { it.copy(statusBannerBn = null, statusBannerEn = null) }
      }
    }

    autoSaveAccumSec += dt
    if (autoSaveAccumSec >= 18f) {
      autoSaveAccumSec = 0f
      saveGameNow(silent = true)
    }

    weatherTimerSec += dt
    if (weatherTimerSec >= 95f) {
      weatherTimerSec = 0f
      val nextW = WeatherType.entries[(WeatherType.entries.indexOf(_uiState.value.weather) + 1) % WeatherType.entries.size]
      _uiState.update { it.copy(weather = nextW) }
    }

    _uiState.update { s ->
      var nextState = s

      // 1. Day/Night clock (1 hour every ~25 seconds)
      val prevHour = s.timeOfDayHours
      val newHour = prevHour + dt * 0.04f
      if (newHour >= 24f) {
        // New day payout from owned properties & businesses!
        val rentIncome = s.properties.filter { it.owned && it.rentedOut }.sumOf { it.dailyRent * (1 + it.decorLevel / 2) }
        val bizIncome = s.businesses.filter { it.owned }.sumOf { (it.profitPerCycle * (it.stockPercent / 100f)).toInt() }
        val totalPassive = rentIncome + bizIncome
        val newTx = if (totalPassive > 0) {
          listOf(
            BankTransaction(
              id = "tx_day_${s.dayCount + 1}",
              titleBn = "দৈনিক ভাড়া ও ব্যবসা আয়",
              titleEn = "Daily Rent & Business Profit",
              amount = totalPassive,
              isCredit = true,
              timeLabel = "Day ${s.dayCount + 1}",
            ),
          ) + s.transactions.take(14)
        } else {
          s.transactions
        }
        nextState = nextState.copy(
          timeOfDayHours = newHour - 24f,
          dayCount = s.dayCount + 1,
          bankBalance = s.bankBalance + totalPassive,
          totalEarnings = s.totalEarnings + totalPassive,
          transactions = newTx,
        )
      } else {
        nextState = nextState.copy(timeOfDayHours = newHour)
      }

      // 2. Player or Vehicle Physics
      val activeVeh = nextState.activeVehicle
      if (activeVeh != null) {
        nextState = stepVehiclePhysics(nextState, activeVeh, dt)
      } else {
        nextState = stepPlayerOnFoot(nextState, dt)
      }

      // 3. NPC Patrol AI
      val updatedNpcs = nextState.npcs.mapIndexed { idx, npc ->
        stepNpc(npc, idx, dt)
      }
      nextState = nextState.copy(npcs = updatedNpcs)

      // 4. Region & Context Interaction
      val px = nextState.player.x
      val pz = nextState.player.z
      val region = WorldCatalog.regionAt(px, pz)
      val interaction = findNearbyInteraction(nextState)

      nextState = nextState.copy(
        currentRegion = region,
        nearbyInteraction = interaction,
      )

      // 5. Check Active Mission Waypoint Completion
      nextState = checkMissionProgress(nextState)

      nextState
    }
  }

  private fun stepPlayerOnFoot(s: BanglaLifeUiState, dt: Float): BanglaLifeUiState {
    var p = s.player
    val mag = hypot(joyX, joyY)
    var nx = p.x
    var nz = p.z
    var yaw = p.yawDeg
    var phase = p.walkPhase
    var posture = p.posture
    var energy = s.energy

    if (mag > 0.08f) {
      posture = PlayerPosture.STANDING
      val moveSpeed = if (p.isRunning || mag > 0.88f) 9.4f else 5.4f
      val camYawRad = Math.toRadians((p.yawDeg + s.cameraYawOffsetDeg).toDouble()).toFloat()
      // Forward vector from camera view, Right vector perpendicular
      val fwdX = sin(camYawRad)
      val fwdZ = cos(camYawRad)
      val rightX = -cos(camYawRad)
      val rightZ = sin(camYawRad)

      // joyY > 0 is stick pushed UP (forward)
      val dirX = fwdX * joyY + rightX * joyX
      val dirZ = fwdZ * joyY + rightZ * joyX
      val dLen = hypot(dirX, dirZ).coerceAtLeast(1e-4f)
      val vx = (dirX / dLen) * moveSpeed * mag.coerceAtMost(1f)
      val vz = (dirZ / dLen) * moveSpeed * mag.coerceAtMost(1f)

      val candX = (p.x + vx * dt).coerceIn(-WorldCatalog.WORLD_HALF_SIZE, WorldCatalog.WORLD_HALF_SIZE)
      val candZ = (p.z + vz * dt).coerceIn(-WorldCatalog.WORLD_HALF_SIZE, WorldCatalog.WORLD_HALF_SIZE)

      if (!isBlockedForFoot(candX, p.z)) nx = candX
      if (!isBlockedForFoot(nx, candZ)) nz = candZ

      if (abs(vx) > 0.1f || abs(vz) > 0.1f) {
        val targetYaw = Math.toDegrees(atan2(vx.toDouble(), vz.toDouble())).toFloat()
        yaw = lerpAngleDeg(p.yawDeg, targetYaw, (dt * 9f).coerceAtMost(1f))
      }

      phase += dt * moveSpeed * 1.8f
      if (moveSpeed > 7f) {
        energy = (energy - dt * 0.45f).coerceAtLeast(5f)
      }
    }

    // Vertical Jump & Gravity
    var py = p.y
    var vy = p.vy
    var grounded = p.isGrounded
    if (!grounded || vy != 0f) {
      vy -= 20f * dt
      py += vy * dt
      if (py <= 0f) {
        py = 0f
        vy = 0f
        grounded = true
      }
    }

    p = p.copy(
      x = nx,
      y = py,
      z = nz,
      vy = vy,
      yawDeg = yaw,
      isGrounded = grounded,
      walkPhase = phase,
      posture = posture,
    )
    return s.copy(player = p, energy = energy)
  }

  private fun stepVehiclePhysics(s: BanglaLifeUiState, v: VehicleState, dt: Float): BanglaLifeUiState {
    val kind = v.kind
    var speed = v.speed
    var fuel = v.fuel
    val hasFuel = fuel > 0.1f

    val accelInput = when {
      throttlePressed || joyY > 0.25f -> 1f
      brakePressed || joyY < -0.25f -> -1f
      else -> 0f
    }

    if (accelInput > 0f && hasFuel) {
      speed = (speed + kind.accel * dt).coerceAtMost(kind.maxSpeed)
      fuel = (fuel - dt * 0.45f).coerceAtLeast(0f)
    } else if (accelInput < 0f) {
      if (speed > 0.5f) {
        speed = (speed - kind.accel * 1.9f * dt).coerceAtLeast(0f)
      } else if (hasFuel) {
        speed = (speed - kind.accel * 0.65f * dt).coerceAtLeast(-kind.maxSpeed * 0.35f)
      }
    } else {
      // Natural rolling drag
      speed *= (1f - dt * 2.2f).coerceAtLeast(0f)
      if (abs(speed) < 0.15f) speed = 0f
    }

    var yaw = v.yawDeg
    if (abs(speed) > 0.4f && abs(joyX) > 0.08f) {
      val steerSign = if (speed >= 0f) -1f else 1f
      yaw = (yaw + steerSign * joyX * kind.turnRate * 48f * dt) % 360f
    }

    val rad = Math.toRadians(yaw.toDouble()).toFloat()
    val vx = sin(rad) * speed
    val vz = cos(rad) * speed

    val candX = (v.x + vx * dt).coerceIn(-WorldCatalog.WORLD_HALF_SIZE, WorldCatalog.WORLD_HALF_SIZE)
    val candZ = (v.z + vz * dt).coerceIn(-WorldCatalog.WORLD_HALF_SIZE, WorldCatalog.WORLD_HALF_SIZE)

    var nx = v.x
    var nz = v.z
    if (kind.isWatercraft) {
      // Boat stays in river/coastal water
      if (WorldCatalog.isWaterAt(candX, v.z)) nx = candX
      if (WorldCatalog.isWaterAt(nx, candZ)) nz = candZ
    } else {
      if (!isBlockedForVehicle(candX, v.z)) nx = candX else speed *= 0.2f
      if (!isBlockedForVehicle(nx, candZ)) nz = candZ else speed *= 0.2f
    }

    val updatedV = v.copy(x = nx, z = nz, yawDeg = yaw, speed = speed, fuel = fuel)
    val updatedPlayer = s.player.copy(x = nx, y = v.y, z = nz, yawDeg = yaw)
    return s.copy(
      player = updatedPlayer,
      vehicles = s.vehicles.map { if (it.id == v.id) updatedV else it },
    )
  }

  private fun isBlockedForFoot(x: Float, z: Float): Boolean {
    if (WorldCatalog.isWaterAt(x, z)) return true
    return WorldCatalog.buildings.any { b ->
      abs(x - b.x) < b.width * 0.5f + 0.55f && abs(z - b.z) < b.depth * 0.5f + 0.55f
    }
  }

  private fun isBlockedForVehicle(x: Float, z: Float): Boolean {
    if (WorldCatalog.isWaterAt(x, z)) return true
    return WorldCatalog.buildings.any { b ->
      // Petrol pump canopy allows driving underneath around the central islands!
      if (b.kind == BuildingKind.PETROL_PUMP) return@any false
      abs(x - b.x) < b.width * 0.5f + 1.15f && abs(z - b.z) < b.depth * 0.5f + 1.15f
    }
  }

  private fun stepNpc(npc: NpcState, index: Int, dt: Float): NpcState {
    val speed = 1.6f
    val phase = npc.animPhase + dt * 3.2f
    val targetAngle = (phase * 0.14f) + index * 1.4f
    val tx = npc.homeX + cos(targetAngle) * npc.patrolRadius
    val tz = npc.homeZ + sin(targetAngle) * npc.patrolRadius
    val dx = tx - npc.x
    val dz = tz - npc.z
    val dist = hypot(dx, dz).coerceAtLeast(1e-4f)
    val step = (speed * dt).coerceAtMost(dist)
    val nx = npc.x + (dx / dist) * step
    val nz = npc.z + (dz / dist) * step
    val yaw = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
    return npc.copy(x = nx, z = nz, yawDeg = yaw, animPhase = phase)
  }

  private fun findNearbyInteraction(s: BanglaLifeUiState): ActiveInteraction? {
    val px = s.player.x
    val pz = s.player.z

    if (s.player.activeVehicleId != null) {
      val pump = WorldCatalog.buildings.firstOrNull { it.kind == BuildingKind.PETROL_PUMP }
      if (pump != null && hypot(px - pump.x, pz - pump.z) < 12f && (s.activeVehicle?.fuel ?: 100f) < 95f) {
        return ActiveInteraction("জ্বালানি ভরুন (৳১২০)", "Refuel Vehicle (৳120)", InteractionType.REFUEL_VEHICLE, pump.id)
      }
      return null
    }

    // 1. Closest vehicle within 4.8m
    val nearVeh = s.vehicles
      .map { it to hypot(px - it.x, pz - it.z) }
      .filter { it.second < 4.8f }
      .minByOrNull { it.second }
      ?.first
    if (nearVeh != null) {
      return ActiveInteraction(
        "${nearVeh.kind.nameBn} চালান",
        "Drive ${nearVeh.kind.nameEn}",
        InteractionType.ENTER_VEHICLE,
        nearVeh.id,
      )
    }

    // 2. Closest NPC within 4.6m
    val nearNpc = s.npcs
      .map { it to hypot(px - it.x, pz - it.z) }
      .filter { it.second < 4.6f }
      .minByOrNull { it.second }
      ?.first
    if (nearNpc != null) {
      return ActiveInteraction(
        "${nearNpc.nameBn}-এর সাথে কথা বলুন",
        "Talk to ${nearNpc.nameEn}",
        InteractionType.TALK_NPC,
        nearNpc.id,
      )
    }

    // 3. Closest Building interaction within 7.5m
    val nearBld = WorldCatalog.buildings
      .map { it to hypot(px - it.x, pz - it.z) }
      .filter { it.second < (it.first.width.coerceAtLeast(it.first.depth) * 0.5f + 4.0f) }
      .minByOrNull { it.second }
      ?.first
    if (nearBld != null) {
      return when (nearBld.kind) {
        BuildingKind.PETROL_PUMP -> ActiveInteraction("জ্বালানি ভরুন (৳১২০)", "Refuel Nearest Vehicle (৳120)", InteractionType.REFUEL_VEHICLE, nearBld.id)
        BuildingKind.BANK -> ActiveInteraction("ব্যাংক সেবা খুলুন", "Open Bank Terminal", InteractionType.BANK_TERMINAL, nearBld.id)
        BuildingKind.VILLAGE_HOUSE -> ActiveInteraction("বাড়িতে ঘুমান ও বিশ্রাম", "Sleep & Rest at Home", InteractionType.SLEEP_HOME, nearBld.id)
        BuildingKind.BAZAAR_STALL, BuildingKind.TEA_STALL, BuildingKind.RESTAURANT, BuildingKind.TOWN_SHOP, BuildingKind.HOSPITAL ->
          ActiveInteraction(nearBld.interactableHintBn ?: "কেনাকাটা", nearBld.interactableHintEn ?: "Buy / Service", InteractionType.SHOP_BUY_FOOD, nearBld.id)
        else -> if (nearBld.hasDoor) {
          ActiveInteraction("${nearBld.nameBn} দরজা খুলুন", "Open ${nearBld.nameEn} Door", InteractionType.OPEN_DOOR, nearBld.id)
        } else null
      }
    }
    return null
  }

  private fun checkMissionProgress(s: BanglaLifeUiState): BanglaLifeUiState {
    val active = s.activeMission ?: return s
    val obj = active.currentObjective ?: return s
    val dist = hypot(s.player.x - obj.targetX, s.player.z - obj.targetZ)
    if (dist > obj.radius) return s

    val nextStep = active.currentStepIndex + 1
    if (nextStep < active.steps.size) {
      val updatedMissions = s.missions.map {
        if (it.id == active.id) it.copy(currentStepIndex = nextStep) else it
      }
      val nextObj = active.steps[nextStep]
      postBanner("পরবর্তী ধাপ: ${nextObj.titleBn}", "Next Objective: ${nextObj.titleEn}")
      return s.copy(missions = updatedMissions)
    } else {
      // Mission Complete!
      val bonus = if (active.id == "m_farming" && s.activeVehicle?.kind == VehicleKind.TRACTOR) 150 else 0
      val rewardCash = active.rewardMoney + bonus
      val totalXp = s.xp + active.rewardXp
      val levelUps = totalXp / (200 * s.level)
      val newLevel = s.level + levelUps
      val remXp = if (levelUps > 0) totalXp % (200 * s.level) else totalXp

      val updatedMissions = s.missions.map {
        if (it.id == active.id) it.copy(currentStepIndex = 0, completedCount = it.completedCount + 1) else it
      }
      val nextMission = updatedMissions.firstOrNull { it.completedCount == 0 }?.id

      val tx = BankTransaction(
        id = "tx_m_${System.currentTimeMillis()}",
        titleBn = "মিশন সম্পন্ন: ${active.titleBn}",
        titleEn = "Mission: ${active.titleEn}",
        amount = rewardCash,
        isCredit = true,
        timeLabel = "Day ${s.dayCount}",
      )
      postBanner(
        "মিশন সম্পন্ন! +৳$rewardCash এবং +${active.rewardXp} XP",
        "Mission Complete! +৳$rewardCash & +${active.rewardXp} XP",
      )
      return s.copy(
        cash = s.cash + rewardCash,
        xp = remXp,
        level = newLevel,
        totalEarnings = s.totalEarnings + rewardCash,
        missions = updatedMissions,
        activeMissionId = nextMission,
        transactions = listOf(tx) + s.transactions.take(14),
      )
    }
  }

  private fun lerpAngleDeg(from: Float, to: Float, t: Float): Float {
    var diff = ((to - from + 540f) % 360f) - 180f
    return from + diff * t
  }
}
