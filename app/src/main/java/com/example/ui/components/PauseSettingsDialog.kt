package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameStrings
import com.example.model.AppLanguage
import com.example.model.BanglaLifeUiState
import com.example.model.GraphicsQuality
import com.example.model.WeatherType
import com.example.viewmodel.GameViewModel

@Composable
fun PauseSettingsDialog(
  state: BanglaLifeUiState,
  viewModel: GameViewModel,
) {
  BackHandler { viewModel.togglePause() }
  val lang = state.language

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xBB050B09))
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = GameStrings.pauseMenu(lang),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )

        // Language Toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(GameStrings.languageLabel(lang), style = MaterialTheme.typography.titleSmall)
          OutlinedButton(
            onClick = { viewModel.toggleLanguage() },
            modifier = Modifier.testTag("pause_language_toggle"),
          ) {
            Text(if (lang == AppLanguage.BANGLA) "বাংলা (Switch to English)" else "English (বাংলায় দেখুন)")
          }
        }

        // Graphics Quality
        Text(GameStrings.graphicsQuality(lang), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GraphicsQuality.entries.forEach { q ->
            FilterChip(
              selected = state.graphicsQuality == q,
              onClick = { viewModel.setGraphicsQuality(q) },
              label = { Text(q.name) },
            )
          }
        }

        // Weather Control
        Text(GameStrings.weatherLabel(lang), style = MaterialTheme.typography.titleSmall)
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          WeatherType.entries.forEach { w ->
            val label = when (w) {
              WeatherType.CLEAR -> GameStrings.pick(lang, "রোদ", "Clear")
              WeatherType.CLOUDY -> GameStrings.pick(lang, "মেঘলা", "Cloudy")
              WeatherType.RAIN -> GameStrings.pick(lang, "বৃষ্টি", "Rain")
              WeatherType.FOG -> GameStrings.pick(lang, "কুয়াশা", "Fog")
            }
            FilterChip(
              selected = state.weather == w,
              onClick = { viewModel.setWeather(w) },
              label = { Text(label) },
            )
          }
        }

        // Time Advance
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(GameStrings.timeLabel(lang), style = MaterialTheme.typography.titleSmall)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { viewModel.advanceTimeHours(4f) }) {
              Text("+4h")
            }
            OutlinedButton(onClick = { viewModel.advanceTimeHours(12f) }) {
              Text("+12h")
            }
          }
        }

        Spacer(Modifier.height(4.dp))

        Button(
          onClick = { viewModel.togglePause() },
          modifier = Modifier.fillMaxWidth().testTag("resume_button"),
        ) {
          Text(GameStrings.resumeGame(lang))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { viewModel.saveGameNow() },
            modifier = Modifier.weight(1f).testTag("save_game_button"),
          ) {
            Text(GameStrings.saveGame(lang))
          }
          OutlinedButton(
            onClick = {
              viewModel.saveGameNow(silent = true)
              viewModel.backToTitle()
            },
            modifier = Modifier.weight(1f).testTag("main_menu_button"),
          ) {
            Text(GameStrings.returnTitle(lang))
          }
        }
      }
    }
  }
}
