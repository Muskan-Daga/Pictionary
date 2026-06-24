package com.pictionary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pictionary.app.model.GameState
import com.pictionary.app.model.Team
import com.pictionary.app.ui.components.GradientBackground
import com.pictionary.app.ui.theme.AccentCoral
import com.pictionary.app.ui.theme.AccentMint
import com.pictionary.app.ui.theme.AccentYellow
import com.pictionary.app.ui.theme.PrimaryViolet
import com.pictionary.app.ui.theme.SurfaceWhite
import com.pictionary.app.ui.theme.TextDark
import com.pictionary.app.ui.theme.TextLight

@Composable
fun ResultsScreen(
    gameState: GameState,
    onPlayAgain: () -> Unit,
    onNewGame: () -> Unit,
    onHome: () -> Unit,
) {
    val ranked = gameState.rankedTeams()
    val winners = gameState.winners()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = AccentYellow,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = winnerMessage(winners),
                style = MaterialTheme.typography.headlineLarge,
                color = TextLight,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Final Scores",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryViolet,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ranked.forEachIndexed { index, (team, score) ->
                        ScoreRow(
                            rank = index + 1,
                            team = team,
                            score = score,
                            isWinner = team in winners,
                        )
                        if (index < ranked.lastIndex) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCoral,
                    contentColor = TextLight,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text("Play Again", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMint,
                    contentColor = TextDark,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text("New Game", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text("Home", color = TextLight)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ScoreRow(
    rank: Int,
    team: Team,
    score: Int,
    isWinner: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isWinner) AccentYellow.copy(alpha = 0.3f)
                else SurfaceWhite,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark.copy(alpha = 0.5f),
                modifier = Modifier.padding(end = 12.dp),
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(team.color),
            )
            Text(
                text = "  ${team.name}",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark,
            )
        }
        Text(
            text = "$score",
            style = MaterialTheme.typography.headlineMedium,
            color = if (isWinner) PrimaryViolet else TextDark,
        )
    }
}

private fun winnerMessage(winners: List<Team>): String {
    return when {
        winners.isEmpty() -> "Game Over!"
        winners.size == 1 -> "${winners.first().name} wins!"
        else -> "It's a tie!\n${winners.joinToString(" & ") { it.name }}"
    }
}
