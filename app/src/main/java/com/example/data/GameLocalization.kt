package com.example.data

import com.example.model.AppLanguage

object GameStrings {
  fun pick(lang: AppLanguage, bn: String, en: String): String =
    if (lang == AppLanguage.BANGLA) bn else en

  fun gameTitle(lang: AppLanguage) = pick(lang, "বাংলা লাইফ ৩ডি", "BANGLA LIFE 3D")
  fun gameSubtitle(lang: AppLanguage) = pick(
    lang,
    "ওপেন ওয়ার্ল্ড বাংলাদেশ লাইফ সিমুলেটর",
    "Open World Bangladesh Life Simulator",
  )

  fun continueLife(lang: AppLanguage) = pick(lang, "খেলা চালিয়ে যান", "Continue Life")
  fun newLife(lang: AppLanguage) = pick(lang, "নতুন জীবন শুরু করুন", "Start New Life")
  fun createCharacter(lang: AppLanguage) = pick(lang, "চরিত্র তৈরি করুন", "Customize Character")
  fun startWorld(lang: AppLanguage) = pick(lang, "জগতে প্রবেশ করুন", "Enter Open World")
  fun back(lang: AppLanguage) = pick(lang, "পিছনে", "Back")

  fun playerName(lang: AppLanguage) = pick(lang, "আপনার নাম", "Character Name")
  fun gender(lang: AppLanguage) = pick(lang, "লিঙ্গ", "Gender")
  fun male(lang: AppLanguage) = pick(lang, "পুরুষ", "Male")
  fun female(lang: AppLanguage) = pick(lang, "নারী", "Female")
  fun skinTone(lang: AppLanguage) = pick(lang, "গায়ের রং", "Skin Tone")
  fun hairStyle(lang: AppLanguage) = pick(lang, "চুলের স্টাইল", "Hair Style")
  fun shirtColor(lang: AppLanguage) = pick(lang, "পোশাকের রং", "Outfit Color")
  fun pantsColor(lang: AppLanguage) = pick(lang, "প্যান্টের রং", "Pants Color")
  fun accessories(lang: AppLanguage) = pick(lang, "আনুষঙ্গিক", "Accessories")

  fun cashLabel(lang: AppLanguage) = pick(lang, "নগদ", "Cash")
  fun bankLabel(lang: AppLanguage) = pick(lang, "ব্যাংক", "Bank")
  fun levelLabel(lang: AppLanguage) = pick(lang, "লেভেল", "LVL")
  fun healthLabel(lang: AppLanguage) = pick(lang, "স্বাস্থ্য", "HP")
  fun energyLabel(lang: AppLanguage) = pick(lang, "শক্তি", "Energy")
  fun fuelLabel(lang: AppLanguage) = pick(lang, "জ্বালানি", "Fuel")
  fun speedUnit(lang: AppLanguage) = pick(lang, "কিমি/ঘঃ", "km/h")

  fun jump(lang: AppLanguage) = pick(lang, "লাফ", "JUMP")
  fun run(lang: AppLanguage) = pick(lang, "দৌড়", "RUN")
  fun walk(lang: AppLanguage) = pick(lang, "হাঁটা", "WALK")
  fun interact(lang: AppLanguage) = pick(lang, "কাজ", "ACT")
  fun exitVehicle(lang: AppLanguage) = pick(lang, "নামুন", "EXIT")
  fun gas(lang: AppLanguage) = pick(lang, "গ্যাস", "GAS")
  fun brake(lang: AppLanguage) = pick(lang, "ব্রেক", "BRAKE")
  fun firstPerson(lang: AppLanguage) = pick(lang, "১ম ব্যক্তি", "1P")
  fun thirdPerson(lang: AppLanguage) = pick(lang, "৩য় ব্যক্তি", "3P")

  fun smartphone(lang: AppLanguage) = pick(lang, "স্মার্টফোন মেনু", "Smartphone")
  fun pauseMenu(lang: AppLanguage) = pick(lang, "বিরতি মেনু", "Pause Menu")
  fun resumeGame(lang: AppLanguage) = pick(lang, "খেলা চালিয়ে যান", "Resume")
  fun saveGame(lang: AppLanguage) = pick(lang, "গেম সেভ করুন", "Save Game")
  fun savedNotice(lang: AppLanguage) = pick(lang, "গেম সফলভাবে সেভ হয়েছে!", "Game saved offline!")
  fun returnTitle(lang: AppLanguage) = pick(lang, "মূল মেনুতে ফিরুন", "Main Menu")

  fun graphicsQuality(lang: AppLanguage) = pick(lang, "গ্রাফিক্স মান", "Graphics Quality")
  fun weatherLabel(lang: AppLanguage) = pick(lang, "আবহাওয়া", "Weather")
  fun timeLabel(lang: AppLanguage) = pick(lang, "সময়", "Time")
  fun languageLabel(lang: AppLanguage) = pick(lang, "ভাষা", "Language")

  fun missionsTab(lang: AppLanguage) = pick(lang, "মিশন", "Missions")
  fun garageTab(lang: AppLanguage) = pick(lang, "গাড়ি", "Garage")
  fun propertyTab(lang: AppLanguage) = pick(lang, "বাড়ি", "Property")
  fun businessTab(lang: AppLanguage) = pick(lang, "ব্যবসা", "Business")
  fun bankTab(lang: AppLanguage) = pick(lang, "ব্যাংক", "Bank")
  fun wardrobeTab(lang: AppLanguage) = pick(lang, "পোশাক", "Style")
  fun mapTab(lang: AppLanguage) = pick(lang, "ম্যাপ", "Regions")

  fun activeMission(lang: AppLanguage) = pick(lang, "চলমান মিশন", "Active Mission")
  fun acceptMission(lang: AppLanguage) = pick(lang, "শুরু করুন", "Start")
  fun cancelMission(lang: AppLanguage) = pick(lang, "বাতিল", "Abort")
  fun distanceMeters(lang: AppLanguage, meters: Int) =
    if (lang == AppLanguage.BANGLA) "${meters}মি দূরে" else "${meters}m away"

  fun sitAction(lang: AppLanguage) = pick(lang, "বসুন", "Sit")
  fun sleepAction(lang: AppLanguage) = pick(lang, "ঘুমান (শক্তি পূর্ণ)", "Sleep (Rest)")
  fun standAction(lang: AppLanguage) = pick(lang, "দাঁড়ান", "Stand Up")
  fun eatSnack(lang: AppLanguage) = pick(lang, "নাস্তা খান", "Eat Snack")
}
