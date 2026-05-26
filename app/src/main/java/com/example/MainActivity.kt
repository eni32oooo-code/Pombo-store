package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.StoreViewModel
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.ArcadeScreenContainer
import com.example.ui.screens.SecurityCenterScreen

class MainActivity : ComponentActivity() {
    
    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val games by viewModel.games.collectAsStateWithLifecycle()
                val logs by viewModel.securityLogs.collectAsStateWithLifecycle()
                val selectedGame by viewModel.selectedGame.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    // Dynamic Screen Routing
                    when (viewModel.currentScreen) {
                        "HOME" -> {
                            CatalogScreen(
                                viewModel = viewModel,
                                games = games,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "DETAIL" -> {
                            selectedGame?.let { game ->
                                DetailScreen(
                                    viewModel = viewModel,
                                    game = game,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            } ?: run {
                                // Fallback to home if detail game is not resolved
                                viewModel.navigateToHome()
                            }
                        }
                        "SECURITY_CENTER" -> {
                            SecurityCenterScreen(
                                viewModel = viewModel,
                                logs = logs,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    // Foreground full-screen overlay for arcade games sandbox
                    AnimatedVisibility(
                        visible = viewModel.activeArcadeGame != "NONE",
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        ArcadeScreenContainer(
                            viewModel = viewModel,
                            modifier = Modifier.navigationBarsPadding()
                        )
                    }
                }
            }
        }
    }

    override fun onBackPressed() {
        if (viewModel.activeArcadeGame != "NONE") {
            viewModel.quitArcade()
        } else if (viewModel.currentScreen != "HOME") {
            viewModel.navigateToHome()
        } else {
            super.onBackPressed()
        }
    }
}
