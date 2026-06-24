package com.pictionary.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pictionary.app.model.GamePhase
import com.pictionary.app.model.GameState
import com.pictionary.app.model.Team
import com.pictionary.app.model.TurnOutcome
import com.pictionary.app.ui.components.GradientBackground
import com.pictionary.app.ui.theme.AccentCoral
import com.pictionary.app.ui.theme.AccentMint
import com.pictionary.app.ui.theme.AccentYellow
import com.pictionary.app.ui.theme.CorrectGreen
import com.pictionary.app.ui.theme.PrimaryViolet
import com.pictionary.app.ui.theme.SkipGray
import com.pictionary.app.ui.theme.SurfaceWhite
import com.pictionary.app.ui.theme.TextDark
import com.pictionary.app.ui.theme.TextLight
import com.pictionary.app.ui.theme.TimerCritical
import com.pictionary.app.ui.theme.TimerNormal
import com.pictionary.app.ui.theme.TimerWarning

@Composable
fun GameScreen(
    gameState: GameState,
    onSelectWord: (String) -> Unit,
    onCorrect: () -> Unit,
    onSkip: () -> Unit,
    onDismissTurnEnded: () -> Unit,
    onTeamReady: () -> Unit,
    onStartBonusRound: () -> Unit,
    onBonusWinner: (Int) -> Unit,
    onBonusEndedContinue: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    onGameFinished: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var showPauseDialog by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(gameState.phase) {
        if (gameState.phase == GamePhase.Finished) {
            onGameFinished()
        }
    }

    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                onResume()
            },
            title = { Text("Game Paused") },
            text = { Text("Take a breather! Resume when ready.") },
            confirmButton = {
                TextButton(onClick = {
                    showPauseDialog = false
                    onResume()
                }) {
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPauseDialog = false
                    showQuitConfirm = true
                }) {
                    Text("Quit Game")
                }
            },
        )
    }

    if (showQuitConfirm) {
        AlertDialog(
            onDismissRequest = { showQuitConfirm = false },
            title = { Text("Quit Game?") },
            text = { Text("Your progress will be lost.") },
            confirmButton = {
                TextButton(onClick = {
                    showQuitConfirm = false
                    onQuit()
                }) {
                    Text("Quit", color = AccentCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    GradientBackground {
        when (gameState.phase) {
            GamePhase.ChoosingWord -> {
                ChoosingWordContent(
                    gameState = gameState,
                    onPause = {
                        onPause()
                        showPauseDialog = true
                    },
                    onSelectWord = { word ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectWord(word)
                    },
                    onSkip = onSkip,
                )
            }
            GamePhase.Playing -> {
                DrawingContent(
                    gameState = gameState,
                    onPause = {
                        onPause()
                        showPauseDialog = true
                    },
                    onCorrect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCorrect()
                    },
                    onSkip = onSkip,
                )
            }
            GamePhase.TurnEnded -> {
                TurnEndedOverlay(
                    gameState = gameState,
                    onContinue = onDismissTurnEnded,
                )
            }
            GamePhase.WaitingToStart -> {
                WaitingToStartContent(
                    gameState = gameState,
                    onTeamReady = onTeamReady,
                    onStartBonusRound = onStartBonusRound,
                )
            }
            GamePhase.BonusPlaying -> {
                BonusRoundContent(
                    gameState = gameState,
                    onPause = {
                        onPause()
                        showPauseDialog = true
                    },
                    onBonusWinner = { teamId ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBonusWinner(teamId)
                    },
                )
            }
            GamePhase.BonusEnded -> {
                BonusEndedOverlay(
                    gameState = gameState,
                    onContinue = onBonusEndedContinue,
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun GameHeader(
    gameState: GameState,
    onPause: () -> Unit,
) {
    val config = gameState.config ?: return

    val headerText = when {
        gameState.isBonusRound || gameState.phase == GamePhase.BonusPlaying -> "Bonus Round!"
        gameState.currentRound > 0 -> "Round ${gameState.currentRound}/${config.totalRounds}"
        else -> "Get ready!"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = headerText,
            style = MaterialTheme.typography.titleMedium,
            color = if (gameState.phase == GamePhase.BonusPlaying) AccentYellow else TextLight,
        )
        if (gameState.phase == GamePhase.ChoosingWord ||
            gameState.phase == GamePhase.Playing ||
            gameState.phase == GamePhase.BonusPlaying
        ) {
            IconButton(onClick = onPause) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = TextLight,
                )
            }
        }
    }
}

@Composable
private fun ChoosingWordContent(
    gameState: GameState,
    onPause: () -> Unit,
    onSelectWord: (String) -> Unit,
    onSkip: () -> Unit,
) {
    val team = gameState.currentTeam ?: return
    val choices = gameState.wordChoices
    if (choices.isEmpty()) return

    val cardColors = listOf(AccentCoral, AccentMint, AccentYellow, PrimaryViolet)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
    ) {
        GameHeader(gameState = gameState, onPause = onPause)
        ScoreStrip(gameState = gameState)
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(team.color),
                    )
                    Text(
                        text = "  ${team.name} draws",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Pick a word to draw!",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    choices.chunked(2).forEachIndexed { rowIndex, rowWords ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowWords.forEachIndexed { colIndex, word ->
                                val colorIndex = rowIndex * 2 + colIndex
                                WordChoiceCard(
                                    word = word,
                                    accentColor = cardColors[colorIndex % cardColors.size],
                                    teamColor = team.color,
                                    onClick = { onSelectWord(word) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowWords.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSkip,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SkipGray,
                contentColor = TextDark,
            ),
            shape = RoundedCornerShape(20.dp),
        ) {
            Icon(Icons.Default.Close, contentDescription = null)
            Text("  Skip turn", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun WordChoiceCard(
    word: String,
    accentColor: androidx.compose.ui.graphics.Color,
    teamColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .border(2.dp, teamColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = word.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = TextDark,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DrawingContent(
    gameState: GameState,
    onPause: () -> Unit,
    onCorrect: () -> Unit,
    onSkip: () -> Unit,
) {
    val config = gameState.config ?: return
    val team = gameState.currentTeam ?: return
    val word = gameState.currentWord ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
    ) {
        GameHeader(gameState = gameState, onPause = onPause)
        ScoreStrip(gameState = gameState)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(team.color),
                    )
                    Text(
                        text = "  ${team.name} draws",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark,
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = word.uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    color = PrimaryViolet,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Draw on paper — others guess!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark.copy(alpha = 0.6f),
                )
                Spacer(modifier = Modifier.height(32.dp))
                TimerDisplay(
                    remainingSeconds = gameState.remainingSeconds,
                    totalSeconds = config.timerSeconds,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onCorrect,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CorrectGreen,
                    contentColor = TextLight,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Text("  Correct", style = MaterialTheme.typography.titleMedium)
            }
            Button(
                onClick = onSkip,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkipGray,
                    contentColor = TextDark,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Text("  Skip", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ScoreStrip(gameState: GameState) {
    val teams = gameState.config?.teams ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        teams.forEach { team ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(team.color),
                )
                Text(
                    text = " ${gameState.scores[team.id] ?: 0}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark,
                )
            }
        }
    }
}

@Composable
private fun TimerDisplay(
    remainingSeconds: Int,
    totalSeconds: Int,
) {
    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()
    val timerColor = when {
        remainingSeconds <= 10 -> TimerCritical
        remainingSeconds <= 20 -> TimerWarning
        else -> TimerNormal
    }

    val infiniteTransition = rememberInfiniteTransition(label = "timerPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (remainingSeconds <= 10) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.scale(if (remainingSeconds <= 10) pulseScale else 1f),
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(120.dp),
            color = timerColor,
            trackColor = timerColor.copy(alpha = 0.2f),
            strokeWidth = 8.dp,
            strokeCap = StrokeCap.Round,
        )
        Text(
            text = formatTime(remainingSeconds),
            style = MaterialTheme.typography.headlineLarge,
            color = timerColor,
        )
    }
}

@Composable
private fun TurnEndedOverlay(
    gameState: GameState,
    onContinue: () -> Unit,
) {
    val summary = gameState.lastTurnSummary ?: return
    val config = gameState.config ?: return

    val message = when (summary.outcome) {
        TurnOutcome.Correct -> "${summary.team.name} scores!"
        TurnOutcome.Skipped -> "Skipped — no point"
        TurnOutcome.Timeout -> "Time's up — no point"
    }

    val nextRound = gameState.currentRound + 1
    val isLastTurn = nextRound > config.totalRounds
    val nextTeamIndex = (gameState.currentTeamIndex + 1) % config.teams.size
    val endOfCycle = nextTeamIndex == 0 && !isLastTurn
    val showBonusNext = endOfCycle && config.enableBonusRounds
    val nextTeam = when {
        isLastTurn -> null
        showBonusNext -> null
        else -> config.teams[nextTeamIndex]
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (summary.outcome == TurnOutcome.Correct) CorrectGreen else AccentCoral,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (summary.word != null) {
                    Text(
                        text = "Word: ${summary.word}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDark.copy(alpha = 0.7f),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                when {
                    isLastTurn -> {
                        Text(
                            text = "Game over!",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryViolet,
                        )
                    }
                    showBonusNext -> {
                        Text(
                            text = "Cycle complete — bonus round next!",
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentYellow,
                            textAlign = TextAlign.Center,
                        )
                    }
                    nextTeam != null -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(nextTeam.color),
                            )
                            Text(
                                text = "  Next up: ${nextTeam.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextDark,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryViolet,
                        contentColor = TextLight,
                    ),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text(if (isLastTurn) "See Results" else "Continue")
                }
            }
        }
    }
}

@Composable
private fun WaitingToStartContent(
    gameState: GameState,
    onTeamReady: () -> Unit,
    onStartBonusRound: () -> Unit,
) {
    val config = gameState.config ?: return
    val pendingTeam = gameState.pendingTeam

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameHeader(gameState = gameState, onPause = {})
        ScoreStrip(gameState = gameState)
        Spacer(modifier = Modifier.weight(1f))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (gameState.awaitingBonusStart) {
                    Text(
                        text = "Bonus Round!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = AccentYellow,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "All teams draw the same word.\nTap the team that guessed first!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDark.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onStartBonusRound,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentYellow,
                            contentColor = TextDark,
                        ),
                        shape = RoundedCornerShape(28.dp),
                    ) {
                        Text("Start Bonus Round", style = MaterialTheme.typography.titleLarge)
                    }
                } else if (pendingTeam != null) {
                    Text(
                        text = "Pass the phone",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark.copy(alpha = 0.6f),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(pendingTeam.color),
                        )
                        Text(
                            text = "  ${pendingTeam.name}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextDark,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap when ready to start your turn",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDark.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    TeamActionButton(
                        team = pendingTeam,
                        label = "${pendingTeam.name} — Start turn",
                        onClick = onTeamReady,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BonusRoundContent(
    gameState: GameState,
    onPause: () -> Unit,
    onBonusWinner: (Int) -> Unit,
) {
    val config = gameState.config ?: return
    val word = gameState.currentWord ?: return
    val teams = config.teams

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
    ) {
        GameHeader(gameState = gameState, onPause = onPause)
        ScoreStrip(gameState = gameState)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "All teams draw!",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextDark,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = word.uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    color = AccentYellow,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "First correct guess wins!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark.copy(alpha = 0.6f),
                )
                Spacer(modifier = Modifier.height(32.dp))
                TimerDisplay(
                    remainingSeconds = gameState.remainingSeconds,
                    totalSeconds = config.timerSeconds,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Who guessed first?",
            style = MaterialTheme.typography.titleMedium,
            color = TextLight,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            teams.forEach { team ->
                TeamActionButton(
                    team = team,
                    label = team.name,
                    onClick = { onBonusWinner(team.id) },
                )
            }
        }
    }
}

@Composable
private fun BonusEndedOverlay(
    gameState: GameState,
    onContinue: () -> Unit,
) {
    val config = gameState.config ?: return
    val firstTeam = config.teams.firstOrNull() ?: return
    val winner = config.teams.find { it.id == gameState.bonusWinnerId }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (winner != null) "${winner.name} wins bonus!" else "No bonus point",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (winner != null) CorrectGreen else AccentCoral,
                    textAlign = TextAlign.Center,
                )
                if (gameState.currentWord != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Word: ${gameState.currentWord}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDark.copy(alpha = 0.7f),
                    )
                }
                if (winner == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Time's up — no one guessed in time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDark.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                TeamActionButton(
                    team = firstTeam,
                    label = "${firstTeam.name} — Start next round",
                    onClick = onContinue,
                )
            }
        }
    }
}

@Composable
private fun TeamActionButton(
    team: Team,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = team.color,
            contentColor = TextLight,
        ),
        shape = RoundedCornerShape(28.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) {
        "$mins:${secs.toString().padStart(2, '0')}"
    } else {
        "0:${secs.toString().padStart(2, '0')}"
    }
}
