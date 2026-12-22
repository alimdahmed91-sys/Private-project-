package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameStrings
import com.example.data.WorldCatalog
import com.example.model.AccessoryType
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import com.example.model.Gender
import com.example.model.WorldRegion
import com.example.viewmodel.GameViewModel

@Composable
fun TitleScreen(
  state: BanglaLifeUiState,
  viewModel: GameViewModel,
) {
  val lang = state.language
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // Full-bleed hero artwork
    Image(
      painter = painterResource(id = R.drawable.img_title_banner),
      contentDescription = "Bangla Life 3D Scenic Vista",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Atmospheric gradient scrim
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x9906100D),
              Color(0x4406100D),
              Color(0xEE081310),
            ),
          ),
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Bar: Offline badge + Language Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color(0xAA0C1E18),
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text(
              text = GameStrings.pick(lang, "অফলাইন ৩ডি ওপেন ওয়ার্ল্ড", "Offline 3D Open World"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        OutlinedButton(
          onClick = { viewModel.toggleLanguage() },
          colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xAA0C1E18)),
          modifier = Modifier.testTag("title_language_toggle"),
        ) {
          Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (lang == AppLanguage.BANGLA) "English" else "বাংলা")
        }
      }

      // Bottom Title & Action Panel
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .align(Alignment.CenterHorizontally)
          .fillMaxWidth(),
      ) {
        Text(
          text = GameStrings.gameTitle(lang),
          style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = GameStrings.gameSubtitle(lang),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.secondary,
        )

        Spacer(Modifier.height(14.dp))

        // 6 Region Chips Preview
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          WorldRegion.entries.forEach { reg ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0x9912241E),
            ) {
              Text(
                text = GameStrings.pick(lang, reg.nameBn, reg.nameEn),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(18.dp))

        if (state.hasSavedGame) {
          Button(
            onClick = { viewModel.continueSavedGame() },
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("continue_game_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(GameStrings.continueLife(lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }
          Spacer(Modifier.height(10.dp))
        }

        Button(
          onClick = { viewModel.openCharacterCreator() },
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("new_life_button"),
        ) {
          Icon(Icons.Rounded.DirectionsCar, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(GameStrings.newLife(lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
      }
    }
  }
}

@Composable
fun CharacterCreatorScreen(
  state: BanglaLifeUiState,
  viewModel: GameViewModel,
) {
  BackHandler { viewModel.backToTitle() }
  val lang = state.language
  val app = state.appearance

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .padding(16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { viewModel.backToTitle() }, modifier = Modifier.testTag("creator_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = GameStrings.back(lang))
        }
        Text(
          text = GameStrings.createCharacter(lang),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      OutlinedButton(onClick = { viewModel.toggleLanguage() }) {
        Text(if (lang == AppLanguage.BANGLA) "EN" else "বাংলা")
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .widthIn(max = 580.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Character Preview Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // Stylized Avatar Preview
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(Color(WorldCatalog.outfitColors[app.shirtColorIndex]))
              .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(WorldCatalog.skinTones[app.skinToneIndex])),
            ) {
              Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                tint = Color(WorldCatalog.hairColors[app.hairStyleIndex]),
                modifier = Modifier.align(Alignment.Center).size(26.dp),
              )
            }
          }
          Column {
            Text(app.name.ifBlank { "রাফি" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              text = "${if (app.gender == Gender.MALE) GameStrings.male(lang) else GameStrings.female(lang)} • ${GameStrings.pick(lang, app.accessory.nameBn, app.accessory.nameEn)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      OutlinedTextField(
        value = app.name,
        onValueChange = { viewModel.updateAppearance(name = it.take(18)) },
        label = { Text(GameStrings.playerName(lang)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("player_name_input"),
      )

      // Gender
      Text(GameStrings.gender(lang), style = MaterialTheme.typography.titleSmall)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
          selected = app.gender == Gender.MALE,
          onClick = { viewModel.updateAppearance(gender = Gender.MALE) },
          label = { Text(GameStrings.male(lang)) },
          modifier = Modifier.testTag("gender_male_chip"),
        )
        FilterChip(
          selected = app.gender == Gender.FEMALE,
          onClick = { viewModel.updateAppearance(gender = Gender.FEMALE) },
          label = { Text(GameStrings.female(lang)) },
          modifier = Modifier.testTag("gender_female_chip"),
        )
      }

      // Skin Tone
      ColorSwatchRow(
        title = GameStrings.skinTone(lang),
        colors = WorldCatalog.skinTones,
        selectedIndex = app.skinToneIndex,
        onSelect = { viewModel.updateAppearance(skinToneIndex = it) },
      )

      // Hair Style/Color
      ColorSwatchRow(
        title = GameStrings.hairStyle(lang),
        colors = WorldCatalog.hairColors,
        selectedIndex = app.hairStyleIndex,
        onSelect = { viewModel.updateAppearance(hairStyleIndex = it) },
      )

      // Outfit Color
      ColorSwatchRow(
        title = GameStrings.shirtColor(lang),
        colors = WorldCatalog.outfitColors,
        selectedIndex = app.shirtColorIndex,
        onSelect = { viewModel.updateAppearance(shirtColorIndex = it) },
      )

      // Pants Color
      ColorSwatchRow(
        title = GameStrings.pantsColor(lang),
        colors = WorldCatalog.pantsColors,
        selectedIndex = app.pantsColorIndex,
        onSelect = { viewModel.updateAppearance(pantsColorIndex = it) },
      )

      // Accessories
      Text(GameStrings.accessories(lang), style = MaterialTheme.typography.titleSmall)
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
      ) {
        AccessoryType.entries.forEach { acc ->
          FilterChip(
            selected = app.accessory == acc,
            onClick = { viewModel.updateAppearance(accessory = acc) },
            label = { Text(GameStrings.pick(lang, acc.nameBn, acc.nameEn)) },
          )
        }
      }
    }

    Spacer(Modifier.height(12.dp))

    Button(
      onClick = { viewModel.startNewWorld() },
      modifier = Modifier
        .widthIn(max = 580.dp)
        .align(Alignment.CenterHorizontally)
        .fillMaxWidth()
        .height(54.dp)
        .testTag("enter_world_button"),
    ) {
      Icon(Icons.Rounded.PlayArrow, contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text(GameStrings.startWorld(lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
  }
}

@Composable
private fun ColorSwatchRow(
  title: String,
  colors: List<Int>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
) {
  Column {
    Text(title, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      colors.forEachIndexed { index, argb ->
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(argb))
            .border(
              width = if (selectedIndex == index) 3.dp else 1.dp,
              color = if (selectedIndex == index) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f),
              shape = CircleShape,
            )
            .clickable { onSelect(index) },
        )
      }
    }
  }
}
