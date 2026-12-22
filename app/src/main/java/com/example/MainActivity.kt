package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ScreenMode
import com.example.ui.screens.CharacterCreatorScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.BanglaLifeTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BanglaLifeTheme {
        val viewModel: GameViewModel = viewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()

        when (state.screenMode) {
          ScreenMode.TITLE -> TitleScreen(state = state, viewModel = viewModel)
          ScreenMode.CHARACTER_CREATOR -> CharacterCreatorScreen(state = state, viewModel = viewModel)
          ScreenMode.PLAYING -> GamePlayScreen(state = state, viewModel = viewModel)
        }
      }
    }
  }
}
