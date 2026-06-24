package com.pictionary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pictionary.app.model.Difficulty
import com.pictionary.app.model.SetupDraft
import com.pictionary.app.ui.components.GradientBackground
import com.pictionary.app.ui.theme.AccentCoral
import com.pictionary.app.ui.theme.AccentMint
import com.pictionary.app.ui.theme.AccentOrange
import com.pictionary.app.ui.theme.CorrectGreen
import com.pictionary.app.ui.theme.PrimaryViolet
import com.pictionary.app.ui.theme.SurfaceWhite
import com.pictionary.app.ui.theme.TeamColorSwatches
import com.pictionary.app.ui.theme.TextDark
import com.pictionary.app.ui.theme.TextLight
import com.pictionary.app.ui.theme.TextMuted

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    draft: SetupDraft,
    onTeamCountChange: (Int) -> Unit,
    onTeamNameChange: (Int, String) -> Unit,
    onTeamColorChange: (Int, Color) -> Unit,
    onDifficultyToggle: (Difficulty) -> Unit,
    onTimerChange: (Int) -> Unit,
    onRoundsChange: (Int) -> Unit,
    onBonusRoundsChange: (Boolean) -> Unit,
    onStartGame: () -> Unit,
    onBack: () -> Unit,
) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextLight,
                    )
                }
                Text(
                    text = "Game Setup",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextLight,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SetupCard(title = "Number of Teams") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(2, 3, 4).forEachIndexed { index, count ->
                        SegmentedButton(
                            selected = draft.teamCount == count,
                            onClick = { onTeamCountChange(count) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = 3,
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = PrimaryViolet,
                                activeContentColor = TextLight,
                                inactiveContainerColor = SurfaceWhite,
                                inactiveContentColor = TextDark,
                            ),
                        ) {
                            Text("$count")
                        }
                    }
                }
            }

            draft.teamNames.indices.forEach { index ->
                SetupCard(title = "Team ${index + 1}") {
                    OutlinedTextField(
                        value = draft.teamNames[index],
                        onValueChange = { onTeamNameChange(index, it) },
                        label = { Text("Team name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryViolet,
                            focusedLabelColor = PrimaryViolet,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Team colour",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TeamColorSwatches.forEach { color ->
                            val selected = draft.teamColors.getOrNull(index) == color
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) TextDark else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { onTeamColorChange(index, color) },
                            )
                        }
                    }
                }
            }

            SetupCard(title = "Difficulty") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Difficulty.all.forEach { difficulty ->
                        val chipColor = when (difficulty) {
                            Difficulty.EASY -> CorrectGreen
                            Difficulty.MEDIUM -> AccentOrange
                            Difficulty.DIFFICULT -> AccentCoral
                        }
                        FilterChip(
                            selected = difficulty in draft.selectedDifficulties,
                            onClick = { onDifficultyToggle(difficulty) },
                            label = { Text(difficulty.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor,
                                selectedLabelColor = TextLight,
                            ),
                        )
                    }
                }
            }

            SetupCard(title = "Timer") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(30, 60, 90).forEach { seconds ->
                        val selected = draft.timerSeconds == seconds
                        Button(
                            onClick = { onTimerChange(seconds) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) PrimaryViolet else SurfaceWhite,
                                contentColor = if (selected) TextLight else TextDark,
                            ),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("${seconds}s")
                        }
                    }
                }
            }

            SetupCard(title = "Bonus Rounds") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bonus round after each cycle",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextDark,
                        )
                        Text(
                            text = "All teams draw the same word; tap the team that guessed first",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                    Switch(
                        checked = draft.enableBonusRounds,
                        onCheckedChange = onBonusRoundsChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextLight,
                            checkedTrackColor = PrimaryViolet,
                        ),
                    )
                }
            }

            SetupCard(title = "Total Rounds") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconButton(
                        onClick = { onRoundsChange(draft.totalRounds - 1) },
                        enabled = draft.totalRounds > 6,
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease rounds")
                    }
                    Text(
                        text = "${draft.totalRounds}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextDark,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                    IconButton(
                        onClick = { onRoundsChange(draft.totalRounds + 1) },
                        enabled = draft.totalRounds < 30,
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase rounds")
                    }
                }
                Text(
                    text = "6 – 30 rounds for the whole game",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }

            if (draft.validationError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = draft.validationError,
                    color = AccentCoral,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCoral,
                    contentColor = TextLight,
                ),
                shape = RoundedCornerShape(28.dp),
            ) {
                Text("Start Game", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SetupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Spacer(modifier = Modifier.height(12.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryViolet,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
