package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameStrings
import com.example.data.WorldCatalog
import com.example.model.AccessoryType
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import com.example.model.PhoneAppTab
import com.example.model.PlayerPosture
import com.example.model.WorldRegion
import com.example.viewmodel.GameViewModel

@Composable
fun SmartphoneOverlay(
  state: BanglaLifeUiState,
  activeTab: PhoneAppTab,
  viewModel: GameViewModel,
) {
  BackHandler { viewModel.openPhoneTab(null) }
  val lang = state.language

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xAA040A08))
      .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize(0.94f)
        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp)),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Smartphone Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = GameStrings.smartphone(lang),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${GameStrings.cashLabel(lang)}: ৳${state.cash}  •  ${GameStrings.bankLabel(lang)}: ৳${state.bankBalance}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
          IconButton(
            onClick = { viewModel.openPhoneTab(null) },
            modifier = Modifier.testTag("close_phone_button"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }

        // App Tabs Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PhoneTabChip(activeTab == PhoneAppTab.MISSIONS, GameStrings.missionsTab(lang), Icons.Rounded.Flag) {
            viewModel.openPhoneTab(PhoneAppTab.MISSIONS)
          }
          PhoneTabChip(activeTab == PhoneAppTab.GARAGE, GameStrings.garageTab(lang), Icons.Rounded.DirectionsCar) {
            viewModel.openPhoneTab(PhoneAppTab.GARAGE)
          }
          PhoneTabChip(activeTab == PhoneAppTab.PROPERTIES, GameStrings.propertyTab(lang), Icons.Rounded.Home) {
            viewModel.openPhoneTab(PhoneAppTab.PROPERTIES)
          }
          PhoneTabChip(activeTab == PhoneAppTab.BUSINESS, GameStrings.businessTab(lang), Icons.Rounded.Storefront) {
            viewModel.openPhoneTab(PhoneAppTab.BUSINESS)
          }
          PhoneTabChip(activeTab == PhoneAppTab.BANK, GameStrings.bankTab(lang), Icons.Rounded.AccountBalance) {
            viewModel.openPhoneTab(PhoneAppTab.BANK)
          }
          PhoneTabChip(activeTab == PhoneAppTab.WARDROBE, GameStrings.wardrobeTab(lang), Icons.Rounded.Checkroom) {
            viewModel.openPhoneTab(PhoneAppTab.WARDROBE)
          }
          PhoneTabChip(activeTab == PhoneAppTab.MAP_REGIONS, GameStrings.mapTab(lang), Icons.Rounded.Explore) {
            viewModel.openPhoneTab(PhoneAppTab.MAP_REGIONS)
          }
        }

        // App Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          when (activeTab) {
            PhoneAppTab.MISSIONS -> MissionsApp(state, viewModel)
            PhoneAppTab.GARAGE -> GarageApp(state, viewModel)
            PhoneAppTab.PROPERTIES -> PropertyApp(state, viewModel)
            PhoneAppTab.BUSINESS -> BusinessApp(state, viewModel)
            PhoneAppTab.BANK -> BankApp(state, viewModel)
            PhoneAppTab.WARDROBE -> WardrobeApp(state, viewModel)
            PhoneAppTab.MAP_REGIONS -> RegionsMapApp(state, viewModel)
          }
        }
      }
    }
  }
}

@Composable
private fun PhoneTabChip(
  selected: Boolean,
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
    label = { Text(label, fontSize = 12.sp) },
  )
}

@Composable
private fun MissionsApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(state.missions, key = { it.id }) { m ->
      val isActive = state.activeMissionId == m.id
      Card(
        colors = CardDefaults.cardColors(
          containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = GameStrings.pick(lang, m.titleBn, m.titleEn),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "+৳${m.rewardMoney} • +${m.rewardXp}XP",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
          Spacer(Modifier.height(4.dp))
          Text(
            text = GameStrings.pick(lang, m.descBn, m.descEn),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (lang == AppLanguage.BANGLA) "সম্পন্ন: ${m.completedCount} বার" else "Completed: ${m.completedCount}x",
              style = MaterialTheme.typography.labelSmall,
            )
            if (isActive) {
              OutlinedButton(onClick = { viewModel.selectMission(null) }) {
                Text(GameStrings.cancelMission(lang))
              }
            } else {
              Button(onClick = { viewModel.selectMission(m.id) }) {
                Text(GameStrings.acceptMission(lang))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GarageApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(state.vehicles, key = { it.id }) { v ->
      Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = GameStrings.pick(lang, v.kind.nameBn, v.kind.nameEn),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${GameStrings.fuelLabel(lang)}: ${v.fuel.toInt()}% • Max ${(v.kind.maxSpeed * 3.6f).toInt()} ${GameStrings.speedUnit(lang)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color(WorldCatalog.vehiclePaintColors[v.colorIndex]))
                .border(1.5.dp, Color.White, CircleShape)
                .clickable { viewModel.cycleVehicleColor(v.id) },
            )
          }
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { viewModel.buyOrSummonVehicle(v.id) },
              modifier = Modifier.weight(1f),
            ) {
              Text(
                if (v.owned) GameStrings.pick(lang, "কাছে আনুন", "Summon")
                else GameStrings.pick(lang, "কিনুন (৳${v.kind.price})", "Buy (৳${v.kind.price})"),
              )
            }
            OutlinedButton(onClick = { viewModel.cycleVehicleColor(v.id) }) {
              Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(GameStrings.pick(lang, "রং", "Paint"))
            }
            if (v.fuel < 95f) {
              OutlinedButton(onClick = { viewModel.refuelActiveVehicle() }) {
                Icon(Icons.Rounded.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PropertyApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(state.properties, key = { it.id }) { p ->
      Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = GameStrings.pick(lang, p.nameBn, p.nameEn),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (p.owned) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
          }
          Text(
            text = "${GameStrings.pick(lang, p.region.nameBn, p.region.nameEn)} • ${GameStrings.pick(lang, "দৈনিক ভাড়া", "Daily Rent")}: ৳${p.dailyRent}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (p.owned) {
            Text(
              text = GameStrings.pick(lang, "সাজসজ্জা লেভেল: ${p.decorLevel}/3", "Interior Decor: Lv.${p.decorLevel}/3"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { viewModel.buyOrManageProperty(p.id) },
              modifier = Modifier.weight(1f),
            ) {
              val label = when {
                !p.owned -> GameStrings.pick(lang, "কিনুন (৳${p.price})", "Buy (৳${p.price})")
                p.decorLevel < 3 -> GameStrings.pick(lang, "সাজান (৳${400 * (p.decorLevel + 1)})", "Furnish (৳${400 * (p.decorLevel + 1)})")
                else -> GameStrings.pick(lang, "পূর্ণ সজ্জিত", "Max Decor")
              }
              Text(label)
            }
            if (p.owned) {
              OutlinedButton(onClick = { viewModel.togglePropertyRent(p.id) }) {
                Text(
                  if (p.rentedOut) GameStrings.pick(lang, "ভাড়া চলছে", "Rented")
                  else GameStrings.pick(lang, "ভাড়া দিন", "Rent Out"),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BusinessApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(state.businesses, key = { it.id }) { b ->
      Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(GameStrings.pick(lang, b.nameBn, b.nameEn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                text = "${GameStrings.pick(lang, b.typeBn, b.typeEn)} • +৳${b.profitPerCycle}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (b.owned) {
              Text("${b.stockPercent}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
          }
          if (b.owned) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { b.stockPercent / 100f },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            )
          }
          Spacer(Modifier.height(10.dp))
          Button(
            onClick = { viewModel.buyOrCollectBusiness(b.id) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            val txt = when {
              !b.owned -> GameStrings.pick(lang, "ব্যবসা কিনুন (৳${b.price})", "Buy Business (৳${b.price})")
              b.stockPercent < 30 -> GameStrings.pick(lang, "মালামাল ভরুন (৳১৮০)", "Restock (৳180)")
              else -> GameStrings.pick(lang, "মুনাফা সংগ্রহ করুন", "Collect Profit")
            }
            Text(txt)
          }
        }
      }
    }
  }
}

@Composable
private fun BankApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(GameStrings.pick(lang, "বাংলাদেশ জনতা ব্যাংক", "Bangla Janata Bank"), style = MaterialTheme.typography.titleMedium)
          Spacer(Modifier.height(6.dp))
          Text("৳${state.bankBalance}", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.secondary)
          Text(
            text = "${GameStrings.cashLabel(lang)}: ৳${state.cash}  •  ${GameStrings.pick(lang, "মোট আয়", "Total Earned")}: ৳${state.totalEarnings}",
            style = MaterialTheme.typography.bodyMedium,
          )
          Spacer(Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.bankDeposit(500) }, modifier = Modifier.weight(1f)) {
              Text(GameStrings.pick(lang, "জমা ৳৫০০", "Deposit ৳500"))
            }
            OutlinedButton(onClick = { viewModel.bankWithdraw(500) }, modifier = Modifier.weight(1f)) {
              Text(GameStrings.pick(lang, "তুলুন ৳৫০০", "Withdraw ৳500"))
            }
          }
        }
      }
    }
    items(state.transactions, key = { it.id }) { tx ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(GameStrings.pick(lang, tx.titleBn, tx.titleEn), style = MaterialTheme.typography.bodyLarge)
          Text(tx.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
          text = (if (tx.isCredit) "+" else "-") + "৳${tx.amount}",
          style = MaterialTheme.typography.titleSmall,
          color = if (tx.isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun WardrobeApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(GameStrings.pick(lang, "জীবনধারা ও অ্যাকশন", "Life Actions & Posture"), style = MaterialTheme.typography.titleMedium)
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = {
            viewModel.setPosture(if (state.player.posture == PlayerPosture.SITTING) PlayerPosture.STANDING else PlayerPosture.SITTING)
            viewModel.openPhoneTab(null)
          },
          modifier = Modifier.weight(1f),
        ) {
          Text(if (state.player.posture == PlayerPosture.SITTING) GameStrings.standAction(lang) else GameStrings.sitAction(lang))
        }
        Button(
          onClick = {
            viewModel.setPosture(PlayerPosture.SLEEPING)
            viewModel.openPhoneTab(null)
          },
          modifier = Modifier.weight(1f),
        ) {
          Text(GameStrings.sleepAction(lang))
        }
      }
      Spacer(Modifier.height(8.dp))
      Button(
        onClick = { viewModel.eatSnack() },
        enabled = state.inventorySnacks > 0,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
      ) {
        Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("${GameStrings.eatSnack(lang)} (${state.inventorySnacks})")
      }
    }

    item {
      Text(GameStrings.shirtColor(lang), style = MaterialTheme.typography.titleSmall)
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WorldCatalog.outfitColors.forEachIndexed { idx, argb ->
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Color(argb))
              .border(if (state.appearance.shirtColorIndex == idx) 3.dp else 1.dp, Color.White, CircleShape)
              .clickable { viewModel.updateAppearance(shirtColorIndex = idx) },
          )
        }
      }
    }

    item {
      Text(GameStrings.pantsColor(lang), style = MaterialTheme.typography.titleSmall)
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WorldCatalog.pantsColors.forEachIndexed { idx, argb ->
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Color(argb))
              .border(if (state.appearance.pantsColorIndex == idx) 3.dp else 1.dp, Color.White, CircleShape)
              .clickable { viewModel.updateAppearance(pantsColorIndex = idx) },
          )
        }
      }
    }

    item {
      Text(GameStrings.accessories(lang), style = MaterialTheme.typography.titleSmall)
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        AccessoryType.entries.forEach { acc ->
          FilterChip(
            selected = state.appearance.accessory == acc,
            onClick = { viewModel.updateAppearance(accessory = acc) },
            label = { Text(GameStrings.pick(lang, acc.nameBn, acc.nameEn)) },
          )
        }
      }
    }
  }
}

@Composable
private fun RegionsMapApp(state: BanglaLifeUiState, viewModel: GameViewModel) {
  val lang = state.language
  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(WorldRegion.entries) { reg ->
      val isHere = state.currentRegion == reg
      Card(
        colors = CardDefaults.cardColors(
          containerColor = if (isHere) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(GameStrings.pick(lang, reg.nameBn, reg.nameEn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(GameStrings.pick(lang, reg.descBn, reg.descEn), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Spacer(Modifier.width(8.dp))
          Button(onClick = { viewModel.teleportToRegion(reg.centerX, reg.centerZ) }) {
            Text(GameStrings.pick(lang, "যান", "Go"))
          }
        }
      }
    }
  }
}
