package com.pictionary.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pictionary.app.ui.screens.GameScreen
import com.pictionary.app.ui.screens.HomeScreen
import com.pictionary.app.ui.screens.ResultsScreen
import com.pictionary.app.ui.screens.SetupScreen
import com.pictionary.app.viewmodel.GameViewModel

object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val GAME = "game"
    const val RESULTS = "results"
}

@Composable
fun PictionaryNavGraph(
    viewModel: GameViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val gameState by viewModel.gameState.collectAsState()
    val setupDraft by viewModel.setupDraft.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onStartGame = { navController.navigate(Routes.SETUP) },
            )
        }

        composable(Routes.SETUP) {
            SetupScreen(
                draft = setupDraft,
                onTeamCountChange = viewModel::setTeamCount,
                onTeamNameChange = viewModel::setTeamName,
                onTeamColorChange = viewModel::setTeamColor,
                onDifficultyToggle = viewModel::toggleDifficulty,
                onTimerChange = viewModel::setTimerSeconds,
                onRoundsChange = viewModel::setTotalRounds,
                onBonusRoundsChange = viewModel::setBonusRoundsEnabled,
                onStartGame = {
                    if (viewModel.startGame()) {
                        navController.navigate(Routes.GAME) {
                            popUpTo(Routes.HOME)
                        }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.GAME) {
            GameScreen(
                gameState = gameState,
                onSelectWord = viewModel::selectWord,
                onCorrect = viewModel::onCorrect,
                onSkip = viewModel::onSkip,
                onDismissTurnEnded = viewModel::onDismissTurnEnded,
                onTeamReady = viewModel::onTeamReady,
                onStartBonusRound = viewModel::onStartBonusRound,
                onBonusWinner = viewModel::onBonusWinner,
                onBonusEndedContinue = viewModel::onBonusEndedContinue,
                onPause = viewModel::pauseTimer,
                onResume = viewModel::resumeTimer,
                onQuit = {
                    viewModel.quitGame()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onGameFinished = {
                    navController.navigate(Routes.RESULTS) {
                        popUpTo(Routes.GAME) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.RESULTS) {
            ResultsScreen(
                gameState = gameState,
                onPlayAgain = {
                    viewModel.playAgain()
                    navController.navigate(Routes.GAME) {
                        popUpTo(Routes.RESULTS) { inclusive = true }
                    }
                },
                onNewGame = {
                    viewModel.resetSetupFromSavedConfig()
                    navController.navigate(Routes.SETUP) {
                        popUpTo(Routes.HOME)
                    }
                },
                onHome = {
                    viewModel.quitGame()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }
    }
}
