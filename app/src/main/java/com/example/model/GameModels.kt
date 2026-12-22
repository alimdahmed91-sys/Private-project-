package com.example.model

enum class AppLanguage {
  BANGLA,
  ENGLISH,
}

enum class ScreenMode {
  TITLE,
  CHARACTER_CREATOR,
  PLAYING,
}

enum class CameraMode {
  THIRD_PERSON,
  FIRST_PERSON,
}

enum class GraphicsQuality(val drawDistance: Float, val treeDensityStep: Int) {
  LOW(110f, 2),
  MEDIUM(165f, 1),
  HIGH(230f, 1),
}

enum class WeatherType {
  CLEAR,
  CLOUDY,
  RAIN,
  FOG,
}

enum class WorldRegion(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val descBn: String,
  val descEn: String,
  val centerX: Float,
  val centerZ: Float,
  val playableNow: Boolean,
) {
  GREEN_VILLAGE(
    id = "green_village",
    nameBn = "সবুজ গ্রাম",
    nameEn = "Green Village",
    descBn = "ধানক্ষেত, বাঁশের সেতু, গ্রামের বাজার, স্কুল ও মসজিদ",
    descEn = "Paddy fields, bamboo bridge, village bazaar, school & mosque",
    centerX = 18f,
    centerZ = 56f,
    playableNow = true,
  ),
  RIVER_SIDE(
    id = "river_side",
    nameBn = "নদীর ঘাট",
    nameEn = "River Side",
    descBn = "নদীর ঘাট, নৌকা, মাছের বাজার ও ফেরিঘাট",
    descEn = "River ghat, wooden boats, fish market & ferry dock",
    centerX = -46f,
    centerZ = 10f,
    playableNow = true,
  ),
  SMALL_TOWN(
    id = "small_town",
    nameBn = "ছোট শহর",
    nameEn = "Small Town",
    descBn = "দোকান, হাসপাতাল, বাসস্ট্যান্ড, রেস্টুরেন্ট ও পেট্রোল পাম্প",
    descEn = "Market shops, hospital, bus stand, restaurant & petrol pump",
    centerX = 24f,
    centerZ = -56f,
    playableNow = true,
  ),
  MODERN_CITY(
    id = "modern_city",
    nameBn = "আধুনিক শহর (সীমান্ত)",
    nameEn = "Modern City (District)",
    descBn = "ব্যাংক, উঁচু ভবন, শপিং মল ও বড় হাইওয়ে",
    descEn = "Bank tower, shopping plaza & grand highway",
    centerX = 82f,
    centerZ = -75f,
    playableNow = true,
  ),
  HILL_FOREST(
    id = "hill_forest",
    nameBn = "পাহাড় ও বন (সীমান্ত)",
    nameEn = "Hill & Forest (Outpost)",
    descBn = "সবুজ টিলা, বন ও ক্যাম্পিং এলাকা",
    descEn = "Green hills, forest trails & camping spot",
    centerX = 95f,
    centerZ = 65f,
    playableNow = true,
  ),
  COASTAL_AREA(
    id = "coastal_area",
    nameBn = "উপকূলীয় সৈকত (সীমান্ত)",
    nameEn = "Coastal Area (Shore)",
    descBn = "বালুকাবেলা, মাছ ধরার নৌকা ও হোটেল",
    descEn = "Sandy shoreline, fishing boat & resort deck",
    centerX = -82f,
    centerZ = -68f,
    playableNow = true,
  ),
}

enum class Gender {
  MALE,
  FEMALE,
}

enum class PlayerPosture {
  STANDING,
  SITTING,
  SLEEPING,
}

enum class AccessoryType(val nameBn: String, val nameEn: String) {
  NONE("কিছু না", "None"),
  SUNGLASSES("সানগ্লাস", "Sunglasses"),
  CAP("টুপি", "Cap"),
  BACKPACK("ব্যাকপ্যাক", "Backpack"),
}

data class CharacterAppearance(
  val name: String = "রাফি",
  val gender: Gender = Gender.MALE,
  val skinToneIndex: Int = 1,
  val hairStyleIndex: Int = 0,
  val shirtColorIndex: Int = 0,
  val pantsColorIndex: Int = 0,
  val accessory: AccessoryType = AccessoryType.BACKPACK,
)

enum class VehicleKind(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val maxSpeed: Float,
  val accel: Float,
  val turnRate: Float,
  val price: Int,
  val isWatercraft: Boolean = false,
) {
  MOTORCYCLE("moto", "মোটরসাইকেল", "Motorcycle", 24f, 16f, 2.7f, 0),
  CNG("cng", "সিএনজি অটো", "CNG Auto", 18f, 12f, 2.5f, 1200),
  PRIVATE_CAR("car", "প্রাইভেট কার", "Private Car", 28f, 14f, 2.1f, 3500),
  BUS("bus", "বাস", "City Bus", 21f, 8.5f, 1.5f, 5200),
  TRUCK("truck", "পণ্যবাহী ট্রাক", "Cargo Truck", 20f, 9f, 1.6f, 4500),
  TRACTOR("tractor", "কৃষি ট্র্যাক্টর", "Farm Tractor", 14f, 9.5f, 2.0f, 2200),
  BOAT("boat", "কাঠের নৌকা", "Wooden Boat", 16f, 10f, 1.8f, 900, isWatercraft = true),
}

data class VehicleState(
  val id: String,
  val kind: VehicleKind,
  val x: Float,
  val y: Float,
  val z: Float,
  val yawDeg: Float,
  val speed: Float = 0f,
  val fuel: Float = 100f,
  val colorIndex: Int = 0,
  val owned: Boolean = false,
)

enum class BuildingKind {
  VILLAGE_HOUSE,
  MOSQUE,
  SCHOOL,
  BAZAAR_STALL,
  TEA_STALL,
  TOWN_SHOP,
  HOSPITAL,
  BUS_STAND,
  RESTAURANT,
  PETROL_PUMP,
  BANK,
  GARAGE,
  CITY_TOWER,
  COAST_HOTEL,
  CAMP_TENT,
  PURCHASABLE_PLOT,
}

data class WorldBuilding(
  val id: String,
  val kind: BuildingKind,
  val nameBn: String,
  val nameEn: String,
  val x: Float,
  val z: Float,
  val width: Float,
  val depth: Float,
  val height: Float,
  val yawDeg: Float = 0f,
  val primaryColor: Int,
  val roofColor: Int,
  val interactableHintBn: String? = null,
  val interactableHintEn: String? = null,
  val hasDoor: Boolean = false,
)

data class PropertyListing(
  val id: String,
  val buildingId: String,
  val nameBn: String,
  val nameEn: String,
  val region: WorldRegion,
  val price: Int,
  val dailyRent: Int,
  val owned: Boolean = false,
  val decorLevel: Int = 0,
  val rentedOut: Boolean = false,
)

data class BusinessListing(
  val id: String,
  val buildingId: String,
  val nameBn: String,
  val nameEn: String,
  val typeBn: String,
  val typeEn: String,
  val price: Int,
  val profitPerCycle: Int,
  val owned: Boolean = false,
  val stockPercent: Int = 100,
)

data class NpcState(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val roleBn: String,
  val roleEn: String,
  val x: Float,
  val z: Float,
  val yawDeg: Float,
  val homeX: Float,
  val homeZ: Float,
  val patrolRadius: Float,
  val shirtColor: Int,
  val dialogueBn: String,
  val dialogueEn: String,
  val animPhase: Float = 0f,
)

enum class MissionCategory {
  DELIVERY,
  TAXI,
  FARMING,
  SHOPPING,
  EXPLORATION,
  CONSTRUCTION,
}

data class MissionObjective(
  val titleBn: String,
  val titleEn: String,
  val targetX: Float,
  val targetZ: Float,
  val radius: Float = 7f,
  val requiredVehicle: VehicleKind? = null,
)

data class MissionState(
  val id: String,
  val category: MissionCategory,
  val titleBn: String,
  val titleEn: String,
  val descBn: String,
  val descEn: String,
  val rewardMoney: Int,
  val rewardXp: Int,
  val steps: List<MissionObjective>,
  val currentStepIndex: Int = 0,
  val completedCount: Int = 0,
) {
  val currentObjective: MissionObjective?
    get() = steps.getOrNull(currentStepIndex)
}

data class BankTransaction(
  val id: String,
  val titleBn: String,
  val titleEn: String,
  val amount: Int,
  val isCredit: Boolean,
  val timeLabel: String,
)

data class TreeInstance(
  val x: Float,
  val z: Float,
  val scale: Float,
  val isPalm: Boolean,
)

data class PlayerPhysicsState(
  val x: Float = 10f,
  val y: Float = 0f,
  val z: Float = 44f,
  val vy: Float = 0f,
  val yawDeg: Float = 180f,
  val isGrounded: Boolean = true,
  val isRunning: Boolean = false,
  val walkPhase: Float = 0f,
  val posture: PlayerPosture = PlayerPosture.STANDING,
  val activeVehicleId: String? = null,
)

data class ActiveInteraction(
  val labelBn: String,
  val labelEn: String,
  val actionType: InteractionType,
  val targetId: String,
)

enum class InteractionType {
  ENTER_VEHICLE,
  TALK_NPC,
  REFUEL_VEHICLE,
  SHOP_BUY_FOOD,
  BANK_TERMINAL,
  SLEEP_HOME,
  OPEN_DOOR,
  MISSION_CHECKPOINT,
}

enum class PhoneAppTab {
  MISSIONS,
  GARAGE,
  PROPERTIES,
  BUSINESS,
  BANK,
  WARDROBE,
  MAP_REGIONS,
}

data class BanglaLifeUiState(
  val screenMode: ScreenMode = ScreenMode.TITLE,
  val language: AppLanguage = AppLanguage.BANGLA,
  val hasSavedGame: Boolean = false,
  val appearance: CharacterAppearance = CharacterAppearance(),
  val player: PlayerPhysicsState = PlayerPhysicsState(),
  val cameraMode: CameraMode = CameraMode.THIRD_PERSON,
  val cameraYawOffsetDeg: Float = 0f,
  val cameraPitchDeg: Float = 18f,
  val health: Float = 100f,
  val energy: Float = 100f,
  val cash: Int = 1500,
  val bankBalance: Int = 2500,
  val xp: Int = 0,
  val level: Int = 1,
  val timeOfDayHours: Float = 8.5f, // 0..24
  val dayCount: Int = 1,
  val weather: WeatherType = WeatherType.CLEAR,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
  val currentRegion: WorldRegion = WorldRegion.GREEN_VILLAGE,
  val vehicles: List<VehicleState> = emptyList(),
  val npcs: List<NpcState> = emptyList(),
  val properties: List<PropertyListing> = emptyList(),
  val businesses: List<BusinessListing> = emptyList(),
  val missions: List<MissionState> = emptyList(),
  val activeMissionId: String? = null,
  val transactions: List<BankTransaction> = emptyList(),
  val unlockedDoors: Set<String> = emptySet(),
  val nearbyInteraction: ActiveInteraction? = null,
  val activeDialogueNpc: NpcState? = null,
  val activePhoneTab: PhoneAppTab? = null,
  val isPaused: Boolean = false,
  val statusBannerBn: String? = null,
  val statusBannerEn: String? = null,
  val fpsEstimate: Int = 60,
  val totalEarnings: Int = 0,
  val inventorySnacks: Int = 2,
  val inventorySupplies: Int = 0,
) {
  val activeMission: MissionState?
    get() = missions.firstOrNull { it.id == activeMissionId }

  val activeVehicle: VehicleState?
    get() = player.activeVehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
}
