package com.example.data

import com.example.model.BuildingKind
import com.example.model.BusinessListing
import com.example.model.MissionCategory
import com.example.model.MissionObjective
import com.example.model.MissionState
import com.example.model.NpcState
import com.example.model.PropertyListing
import com.example.model.TreeInstance
import com.example.model.VehicleKind
import com.example.model.VehicleState
import com.example.model.WorldBuilding
import com.example.model.WorldRegion
import kotlin.math.abs
import kotlin.math.sin

object WorldCatalog {
  const val WORLD_HALF_SIZE = 122f

  val skinTones = listOf(
    0xFFF1C6A5.toInt(),
    0xFFD99E73.toInt(),
    0xFFB67852.toInt(),
    0xFF8C5638.toInt(),
  )

  val hairColors = listOf(
    0xFF18181B.toInt(),
    0xFF3E2723.toInt(),
    0xFF5D4037.toInt(),
    0xFF9E9E9E.toInt(),
  )

  val outfitColors = listOf(
    0xFF10B981.toInt(), // Emerald Panjabi / Kurti
    0xFF2563EB.toInt(), // Royal Blue
    0xFFE11D48.toInt(), // Crimson Red
    0xFFF59E0B.toInt(), // Golden Yellow
    0xFFF8FAFC.toInt(), // Crisp White
    0xFF7C3AED.toInt(), // Deep Violet
  )

  val pantsColors = listOf(
    0xFF1E293B.toInt(),
    0xFF374151.toInt(),
    0xFF5C4033.toInt(),
    0xFFF1F5F9.toInt(),
  )

  val vehiclePaintColors = listOf(
    0xFF059669.toInt(), // Bangla Green (CNG/Default)
    0xFFDC2626.toInt(), // Crimson Red
    0xFF2563EB.toInt(), // Ocean Blue
    0xFFF59E0B.toInt(), // Taxi Amber
    0xFFF8FAFC.toInt(), // Pearl White
    0xFF1E293B.toInt(), // Midnight Slate
  )

  fun riverCenterX(z: Float): Float = -46f + sin(z * 0.045f) * 8.5f

  fun isOnBridge(x: Float, z: Float): Boolean {
    val rc = riverCenterX(z)
    val inRiverSpan = abs(x - rc) <= 13f
    val villageBambooBridge = z in 6f..15f && inRiverSpan
    val townConcreteBridge = z in -42f..-33f && inRiverSpan
    return villageBambooBridge || townConcreteBridge
  }

  fun isWaterAt(x: Float, z: Float): Boolean {
    if (isOnBridge(x, z)) return false
    // Coastal bay in south-west corner
    if (x < -72f && z < -48f) return true
    val rc = riverCenterX(z)
    return abs(x - rc) < 9.5f
  }

  fun isPaddyFieldAt(x: Float, z: Float): Boolean {
    val eastField = x in 18f..68f && z in 62f..96f
    val westField = x in -30f..-9f && z in 62f..92f
    return eastField || westField
  }

  fun isRoadAt(x: Float, z: Float): Boolean {
    val mainHighway = abs(x) <= 5.2f && abs(z) <= 114f
    val villageRoad = z in 45.5f..53.5f && x in -38f..104f
    val bridgeLinkNorth = z in 7f..14f && x in -68f..5f
    val townAve = z in -59.5f..-50.5f && x in -86f..104f
    val bridgeLinkSouth = z in -41f..-34f && x in -64f..5f
    val riverTrack = x in -66f..-59f && z in -42f..36f
    return mainHighway || villageRoad || bridgeLinkNorth || townAve || bridgeLinkSouth || riverTrack
  }

  fun regionAt(x: Float, z: Float): WorldRegion {
    return when {
      x < -68f && z < -45f -> WorldRegion.COASTAL_AREA
      x > 74f && z > 35f -> WorldRegion.HILL_FOREST
      x > 64f && z < -42f -> WorldRegion.MODERN_CITY
      x < -30f -> WorldRegion.RIVER_SIDE
      z >= 0f -> WorldRegion.GREEN_VILLAGE
      else -> WorldRegion.SMALL_TOWN
    }
  }

  val buildings: List<WorldBuilding> = listOf(
    // --- GREEN VILLAGE (z > 0) ---
    WorldBuilding(
      id = "b_starter_cottage",
      kind = BuildingKind.VILLAGE_HOUSE,
      nameBn = "মাটির ও টিনের বাড়ি",
      nameEn = "Village Homestead",
      x = 18f, z = 34f, width = 9f, depth = 7f, height = 4.2f,
      primaryColor = 0xFFEADBC8.toInt(), roofColor = 0xFFB91C1C.toInt(),
      interactableHintBn = "বাড়িতে বিশ্রাম/ঘুম",
      interactableHintEn = "Rest / Sleep at Home",
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_village_bazaar",
      kind = BuildingKind.BAZAAR_STALL,
      nameBn = "সবুজ গ্রাম বাজার",
      nameEn = "Green Village Bazaar",
      x = -16f, z = 36f, width = 12f, depth = 7f, height = 3.8f,
      primaryColor = 0xFFD97706.toInt(), roofColor = 0xFF047857.toInt(),
      interactableHintBn = "নাস্তা ও বাজার (৳৪০)",
      interactableHintEn = "Buy Village Snacks (৳40)",
    ),
    WorldBuilding(
      id = "b_tea_stall",
      kind = BuildingKind.TEA_STALL,
      nameBn = "মামার চায়ের দোকান",
      nameEn = "Mama's Tea Stall",
      x = 14f, z = 58f, width = 6f, depth = 5f, height = 3.2f,
      primaryColor = 0xFFFDE68A.toInt(), roofColor = 0xFF0284C7.toInt(),
      interactableHintBn = "চা-বিস্কুট খান (৳২৫)",
      interactableHintEn = "Have Tea & Snacks (৳25)",
    ),
    WorldBuilding(
      id = "b_village_mosque",
      kind = BuildingKind.MOSQUE,
      nameBn = "গ্রাম জামে মসজিদ",
      nameEn = "Village Jame Mosque",
      x = 34f, z = 34f, width = 12f, depth = 11f, height = 6.2f,
      primaryColor = 0xFFF8FAFC.toInt(), roofColor = 0xFF059669.toInt(),
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_village_school",
      kind = BuildingKind.SCHOOL,
      nameBn = "সবুজ বাংলা বিদ্যালয়",
      nameEn = "Green Bangla School",
      x = 54f, z = 36f, width = 14f, depth = 8f, height = 4.8f,
      primaryColor = 0xFFFEF3C7.toInt(), roofColor = 0xFFDC2626.toInt(),
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_village_plot",
      kind = BuildingKind.PURCHASABLE_PLOT,
      nameBn = "গ্রামের নতুন ভিটা",
      nameEn = "Village Villa Plot",
      x = -18f, z = 20f, width = 10f, depth = 8f, height = 4.4f,
      primaryColor = 0xFFE2E8F0.toInt(), roofColor = 0xFF0F766E.toInt(),
      interactableHintBn = "বাড়ির দরজা / বিশ্রাম",
      interactableHintEn = "House Door / Rest",
      hasDoor = true,
    ),

    // --- RIVER SIDE (x < -30) ---
    WorldBuilding(
      id = "b_fish_market",
      kind = BuildingKind.BAZAAR_STALL,
      nameBn = "নদীর ঘাট মাছের আড়ত",
      nameEn = "River Ghat Fish Market",
      x = -66f, z = 22f, width = 10f, depth = 7f, height = 3.6f,
      primaryColor = 0xFFBAE6FD.toInt(), roofColor = 0xFF1D4ED8.toInt(),
      interactableHintBn = "তাজা মাছ ও খাবার (৳৬০)",
      interactableHintEn = "Fresh Fish Meal (৳60)",
    ),
    WorldBuilding(
      id = "b_ferry_office",
      kind = BuildingKind.BUS_STAND,
      nameBn = "নদী ফেরিঘাট টার্মিনাল",
      nameEn = "River Ferry Terminal",
      x = -65f, z = -4f, width = 9f, depth = 7f, height = 4.0f,
      primaryColor = 0xFFE0F2FE.toInt(), roofColor = 0xFF0369A1.toInt(),
    ),

    // --- SMALL TOWN (z < -18) ---
    WorldBuilding(
      id = "b_petrol_pump",
      kind = BuildingKind.PETROL_PUMP,
      nameBn = "পদ্মা পেট্রোল পাম্প",
      nameEn = "Padma Petrol Pump",
      x = -18f, z = -34f, width = 13f, depth = 9f, height = 5.2f,
      primaryColor = 0xFFFEF08A.toInt(), roofColor = 0xFFDC2626.toInt(),
      interactableHintBn = "জ্বালানি ভরুন (৳১২০)",
      interactableHintEn = "Refuel Vehicle (৳120)",
    ),
    WorldBuilding(
      id = "b_hospital",
      kind = BuildingKind.HOSPITAL,
      nameBn = "টাউন স্বাস্থ্য কমপ্লেক্স",
      nameEn = "Town Medical Hospital",
      x = 20f, z = -34f, width = 14f, depth = 10f, height = 7.5f,
      primaryColor = 0xFFF8FAFC.toInt(), roofColor = 0xFFE11D48.toInt(),
      interactableHintBn = "চিকিৎসা নিন (৳১০০)",
      interactableHintEn = "Hospital Care (৳100)",
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_bus_stand",
      kind = BuildingKind.BUS_STAND,
      nameBn = "ছোট শহর বাসস্ট্যান্ড",
      nameEn = "Small Town Bus Stand",
      x = -18f, z = -72f, width = 15f, depth = 9f, height = 5.0f,
      primaryColor = 0xFFCBD5E1.toInt(), roofColor = 0xFF2563EB.toInt(),
    ),
    WorldBuilding(
      id = "b_restaurant",
      kind = BuildingKind.RESTAURANT,
      nameBn = "সোনার বাংলা রেস্টুরেন্ট",
      nameEn = "Sonar Bangla Restaurant",
      x = 18f, z = -70f, width = 11f, depth = 9f, height = 5.5f,
      primaryColor = 0xFFFED7AA.toInt(), roofColor = 0xFFC2410C.toInt(),
      interactableHintBn = "বিরিয়ানি খান (৳১২০)",
      interactableHintEn = "Eat Biryani (৳120)",
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_town_shop",
      kind = BuildingKind.TOWN_SHOP,
      nameBn = "বিসমিল্লাহ সুপার শপ",
      nameEn = "Bismillah Super Shop",
      x = 38f, z = -70f, width = 11f, depth = 8f, height = 5.2f,
      primaryColor = 0xFFD1FAE5.toInt(), roofColor = 0xFF059669.toInt(),
      interactableHintBn = "পণ্য ও নাস্তা কিনুন",
      interactableHintEn = "Shop Supplies",
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_garage",
      kind = BuildingKind.GARAGE,
      nameBn = "ঢাকা অটো গ্যারেজ",
      nameEn = "Dhaka Auto Garage",
      x = -36f, z = -72f, width = 12f, depth = 9f, height = 5.0f,
      primaryColor = 0xFF475569.toInt(), roofColor = 0xFFF59E0B.toInt(),
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_bank",
      kind = BuildingKind.BANK,
      nameBn = "বাংলাদেশ জনতা ব্যাংক",
      nameEn = "Bangla Janata Bank",
      x = 58f, z = -34f, width = 13f, depth = 10f, height = 9.0f,
      primaryColor = 0xFFE2E8F0.toInt(), roofColor = 0xFF0F766E.toInt(),
      interactableHintBn = "ব্যাংকিং সেবা খুলুন",
      interactableHintEn = "Open Bank Terminal",
      hasDoor = true,
    ),

    // --- OUTER DISTRICT LANDMARKS (Modern City, Hill & Forest, Coastal Area) ---
    WorldBuilding(
      id = "b_city_tower",
      kind = BuildingKind.CITY_TOWER,
      nameBn = "মেট্রো বাণিজ্যিক টাওয়ার",
      nameEn = "Metro Trade Tower",
      x = 84f, z = -76f, width = 14f, depth = 14f, height = 24f,
      primaryColor = 0xFF334155.toInt(), roofColor = 0xFF38BDF8.toInt(),
    ),
    WorldBuilding(
      id = "b_city_mall",
      kind = BuildingKind.CITY_TOWER,
      nameBn = "গ্র্যান্ড শপিং মল",
      nameEn = "Grand Shopping Mall",
      x = 84f, z = -32f, width = 16f, depth = 12f, height = 14f,
      primaryColor = 0xFF64748B.toInt(), roofColor = 0xFFF59E0B.toInt(),
    ),
    WorldBuilding(
      id = "b_coast_hotel",
      kind = BuildingKind.COAST_HOTEL,
      nameBn = "সি-বীচ রিসোর্ট হোটেল",
      nameEn = "Sea Breeze Resort",
      x = -86f, z = -32f, width = 14f, depth = 10f, height = 9.5f,
      primaryColor = 0xFFFEF9C3.toInt(), roofColor = 0xFF0284C7.toInt(),
      hasDoor = true,
    ),
    WorldBuilding(
      id = "b_camp_tent",
      kind = BuildingKind.CAMP_TENT,
      nameBn = "হিল ক্যাম্পিং পয়েন্ট",
      nameEn = "Hill Forest Camp",
      x = 92f, z = 68f, width = 8f, depth = 8f, height = 4.2f,
      primaryColor = 0xFFF97316.toInt(), roofColor = 0xFFEA580C.toInt(),
    ),
  )

  val trees: List<TreeInstance> = buildList {
    val coords = listOf(
      Triple(-24f, 58f, true), Triple(-10f, 64f, false), Triple(8f, 68f, true),
      Triple(28f, 58f, false), Triple(46f, 56f, true), Triple(68f, 44f, false),
      Triple(72f, 22f, true), Triple(34f, 18f, false), Triple(16f, 20f, true),
      Triple(-28f, 22f, true), Triple(-30f, 44f, false), Triple(-62f, 42f, true),
      Triple(-64f, 12f, true), Triple(-62f, -20f, false), Triple(10f, -20f, true),
      Triple(40f, -22f, false), Triple(42f, -46f, true), Triple(-10f, -46f, false),
      Triple(66f, -66f, true), Triple(78f, 52f, false), Triple(86f, 40f, true),
      Triple(98f, 52f, false), Triple(104f, 78f, true), Triple(76f, 84f, false),
      Triple(-78f, 62f, true), Triple(-86f, 34f, false), Triple(-82f, -14f, true),
      Triple(-30f, -92f, false), Triple(18f, -96f, true), Triple(52f, -94f, false),
    )
    coords.forEachIndexed { idx, (x, z, palm) ->
      add(TreeInstance(x, z, 0.9f + (idx % 4) * 0.18f, palm))
    }
  }

  fun initialVehicles(): List<VehicleState> = listOf(
    VehicleState("v_moto", VehicleKind.MOTORCYCLE, x = 8f, y = 0f, z = 40f, yawDeg = 180f, owned = true, colorIndex = 1),
    VehicleState("v_cng", VehicleKind.CNG, x = -6f, y = 0f, z = 48f, yawDeg = 90f, owned = false, colorIndex = 0),
    VehicleState("v_car", VehicleKind.PRIVATE_CAR, x = 8f, y = 0f, z = -44f, yawDeg = 0f, owned = false, colorIndex = 4),
    VehicleState("v_bus", VehicleKind.BUS, x = -12f, y = 0f, z = -64f, yawDeg = 90f, owned = false, colorIndex = 2),
    VehicleState("v_truck", VehicleKind.TRUCK, x = -28f, y = 0f, z = -62f, yawDeg = 0f, owned = false, colorIndex = 3),
    VehicleState("v_tractor", VehicleKind.TRACTOR, x = 26f, y = 0f, z = 64f, yawDeg = 90f, owned = false, colorIndex = 0),
    VehicleState("v_boat", VehicleKind.BOAT, x = -50f, y = 0f, z = 22f, yawDeg = 180f, owned = false, colorIndex = 3),
  )

  fun initialNpcs(): List<NpcState> = listOf(
    NpcState(
      id = "npc_karim",
      nameBn = "করিম চাচা",
      nameEn = "Uncle Karim",
      roleBn = "গ্রামের কৃষক",
      roleEn = "Village Farmer",
      x = 14f, z = 48f, yawDeg = 0f, homeX = 14f, homeZ = 48f, patrolRadius = 8f,
      shirtColor = 0xFF10B981.toInt(),
      dialogueBn = "আসসালামু আলাইকুম! ধানক্ষেতে ট্র্যাক্টর চালিয়ে কাজ করলে ভালো আয় হবে।",
      dialogueEn = "Assalamu Alaikum! Try driving the tractor in the paddy fields for extra income.",
    ),
    NpcState(
      id = "npc_halima",
      nameBn = "হালিমা বেগম",
      nameEn = "Halima Begum",
      roleBn = "বাজার ব্যবসায়ী",
      roleEn = "Bazaar Vendor",
      x = -10f, z = 42f, yawDeg = 90f, homeX = -10f, homeZ = 42f, patrolRadius = 6f,
      shirtColor = 0xFFE11D48.toInt(),
      dialogueBn = "সবুজ গ্রাম বাজার থেকে টাটকা পণ্য কিনে শহরে ডেলিভারি দিতে পারো!",
      dialogueEn = "You can pick up fresh goods from Green Village Bazaar and deliver them to Town!",
    ),
    NpcState(
      id = "npc_rafiq",
      nameBn = "রফিক ড্রাইভার",
      nameEn = "Driver Rafiq",
      roleBn = "সিএনজি চালক",
      roleEn = "CNG Driver",
      x = -8f, z = -52f, yawDeg = 180f, homeX = -8f, homeZ = -52f, patrolRadius = 10f,
      shirtColor = 0xFFF59E0B.toInt(),
      dialogueBn = "গাড়ির তেল কমে গেলে পদ্মা পেট্রোল পাম্পে গিয়ে রিফুয়েল করে নাও।",
      dialogueEn = "Whenever fuel runs low, swing by Padma Petrol Pump to refuel.",
    ),
    NpcState(
      id = "npc_nadia",
      nameBn = "ডাঃ নাদিয়া",
      nameEn = "Dr. Nadia",
      roleBn = "চিকিৎসক",
      roleEn = "Hospital Doctor",
      x = 12f, z = -38f, yawDeg = 270f, homeX = 12f, homeZ = -38f, patrolRadius = 5f,
      shirtColor = 0xFFF8FAFC.toInt(),
      dialogueBn = "শহরের হাসপাতালে স্বাস্থ্য পরীক্ষা আর বিশ্রাম শরীর ভালো রাখে।",
      dialogueEn = "Regular rest and checkups at the Town Hospital keep your health at 100%.",
    ),
    NpcState(
      id = "npc_majhi",
      nameBn = "সোবহান মাঝি",
      nameEn = "Boatman Sobhan",
      roleBn = "নৌকার মাঝি",
      roleEn = "River Boatman",
      x = -58f, z = 14f, yawDeg = 90f, homeX = -58f, homeZ = 14f, patrolRadius = 6f,
      shirtColor = 0xFF38BDF8.toInt(),
      dialogueBn = "নদীর ঘাটে কাঠের নৌকা বাঁধা আছে—নদীপথে ঘুরে আসতে পারো!",
      dialogueEn = "The wooden boat is docked right at the ghat—hop in and cruise the river!",
    ),
  )

  fun initialProperties(): List<PropertyListing> = listOf(
    PropertyListing(
      id = "prop_village_homestead",
      buildingId = "b_starter_cottage",
      nameBn = "পৈতৃক টিনের বাড়ি",
      nameEn = "Family Village Cottage",
      region = WorldRegion.GREEN_VILLAGE,
      price = 0,
      dailyRent = 150,
      owned = true,
      decorLevel = 1,
    ),
    PropertyListing(
      id = "prop_village_villa",
      buildingId = "b_village_plot",
      nameBn = "সবুজ ভিটা ডুপ্লেক্স",
      nameEn = "Green Meadow Villa",
      region = WorldRegion.GREEN_VILLAGE,
      price = 3200,
      dailyRent = 420,
      owned = false,
    ),
    PropertyListing(
      id = "prop_coast_resort",
      buildingId = "b_coast_hotel",
      nameBn = "সী-ভিউ কটেজ",
      nameEn = "Sea-View Cottage",
      region = WorldRegion.COASTAL_AREA,
      price = 6500,
      dailyRent = 850,
      owned = false,
    ),
  )

  fun initialBusinesses(): List<BusinessListing> = listOf(
    BusinessListing(
      id = "biz_tea_stall",
      buildingId = "b_tea_stall",
      nameBn = "মামার চায়ের দোকান",
      nameEn = "Mama's Tea Stall",
      typeBn = "চা ও নাস্তা",
      typeEn = "Tea & Snacks",
      price = 1400,
      profitPerCycle = 240,
    ),
    BusinessListing(
      id = "biz_grocery",
      buildingId = "b_town_shop",
      nameBn = "বিসমিল্লাহ মুদি দোকান",
      nameEn = "Bismillah Grocery Shop",
      typeBn = "মুদি ও নিত্যপণ্য",
      typeEn = "Grocery Store",
      price = 3600,
      profitPerCycle = 560,
    ),
    BusinessListing(
      id = "biz_restaurant",
      buildingId = "b_restaurant",
      nameBn = "সোনার বাংলা রেস্টুরেন্ট",
      nameEn = "Sonar Bangla Restaurant",
      typeBn = "খাবার ও বিরিয়ানি",
      typeEn = "Restaurant",
      price = 5500,
      profitPerCycle = 880,
    ),
    BusinessListing(
      id = "biz_garage",
      buildingId = "b_garage",
      nameBn = "ঢাকা অটো গ্যারেজ",
      nameEn = "Dhaka Auto Garage",
      typeBn = "গাড়ি সার্ভিসিং",
      typeEn = "Auto Garage",
      price = 7200,
      profitPerCycle = 1150,
    ),
  )

  fun initialMissions(): List<MissionState> = listOf(
    MissionState(
      id = "m_delivery",
      category = MissionCategory.DELIVERY,
      titleBn = "বাজার ডেলিভারি মিশন",
      titleEn = "Bazaar Delivery Run",
      descBn = "সবুজ গ্রাম বাজার থেকে তাজা পণ্য নিয়ে শহরের রেস্টুরেন্টে পৌঁছে দিন।",
      descEn = "Pick up fresh produce from Green Village Bazaar and deliver to Town Restaurant.",
      rewardMoney = 450,
      rewardXp = 80,
      steps = listOf(
        MissionObjective("গ্রাম বাজারে যান", "Go to Village Bazaar", -16f, 42f),
        MissionObjective("শহরের রেস্টুরেন্টে পৌঁছে দিন", "Deliver to Town Restaurant", 18f, -62f),
      ),
    ),
    MissionState(
      id = "m_taxi",
      category = MissionCategory.TAXI,
      titleBn = "যাত্রী পরিবহন মিশন",
      titleEn = "CNG / Passenger Taxi",
      descBn = "গ্রামের রাস্তায় যাত্রী তুলে ছোট শহর বাসস্ট্যান্ডে পৌঁছে দিন।",
      descEn = "Pick up a passenger in Green Village and drop them off at Small Town Bus Stand.",
      rewardMoney = 520,
      rewardXp = 95,
      steps = listOf(
        MissionObjective("মসজিদ মোড়ে যাত্রী তুলুন", "Pick up passenger near Mosque", 26f, 48f),
        MissionObjective("বাসস্ট্যান্ডে নামিয়ে দিন", "Drop off at Town Bus Stand", -18f, -62f),
      ),
    ),
    MissionState(
      id = "m_farming",
      category = MissionCategory.FARMING,
      titleBn = "ধানক্ষেতে কৃষিকাজ",
      titleEn = "Paddy Field Farming",
      descBn = "সবুজ গ্রামের ধানক্ষেতে চাষাবাদের কাজ সম্পন্ন করুন।",
      descEn = "Work across the Green Village paddy field checkpoints (bonus with Tractor!).",
      rewardMoney = 480,
      rewardXp = 90,
      steps = listOf(
        MissionObjective("পূর্ব ধানক্ষেত পয়েন্ট ১", "East Paddy Field Point 1", 28f, 70f),
        MissionObjective("পূর্ব ধানক্ষেত পয়েন্ট ২", "East Paddy Field Point 2", 52f, 82f),
      ),
    ),
    MissionState(
      id = "m_explore",
      category = MissionCategory.EXPLORATION,
      titleBn = "বাংলাদেশ ভ্রমণ মিশন",
      titleEn = "Explore Bangla Regions",
      descBn = "নদীর ঘাট, পদ্মা পেট্রোল পাম্প এবং মেট্রো টাওয়ার ঘুরে দেখুন।",
      descEn = "Visit River Ghat, Padma Petrol Pump, and Metro Trade Tower.",
      rewardMoney = 600,
      rewardXp = 120,
      steps = listOf(
        MissionObjective("নদীর ফেরিঘাট ভ্রমণ", "Visit River Ferry Ghat", -60f, -4f),
        MissionObjective("পদ্মা পেট্রোল পাম্প", "Visit Padma Petrol Pump", -18f, -44f),
        MissionObjective("মেট্রো টাওয়ার সীমান্ত", "Visit Metro Trade Tower", 72f, -68f),
      ),
    ),
    MissionState(
      id = "m_construction",
      category = MissionCategory.CONSTRUCTION,
      titleBn = "বাজার ও নির্মাণ সহায়তা",
      titleEn = "Shopping & Construction",
      descBn = "সুপার শপ থেকে নির্মাণ সামগ্রী নিয়ে গ্রামের নতুন ভিটায় পৌঁছে দিন।",
      descEn = "Buy supplies at Bismillah Super Shop and bring them to the Village Villa Plot.",
      rewardMoney = 650,
      rewardXp = 130,
      steps = listOf(
        MissionObjective("সুপার শপ থেকে সামগ্রী নিন", "Collect supplies at Super Shop", 38f, -60f),
        MissionObjective("গ্রামের নতুন ভিটায় পৌঁছে দিন", "Deliver to Village Villa Plot", -18f, 28f),
      ),
    ),
  )
}
