package com.pictionary.app.model

import androidx.compose.ui.graphics.Color

enum class Difficulty(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    DIFFICULT("Difficult");

    companion object {
        val all = entries.toList()
    }
}

data class Team(
    val id: Int,
    val name: String,
    val color: Color,
)

data class GameConfig(
    val teams: List<Team>,
    val difficulties: Set<Difficulty>,
    val timerSeconds: Int,
    val totalRounds: Int,
    val enableBonusRounds: Boolean = true,
)

enum class GamePhase {
    Setup,
    ChoosingWord,
    Playing,
    TurnEnded,
    WaitingToStart,
    BonusPlaying,
    BonusEnded,
    Finished,
}

enum class TurnOutcome {
    Correct,
    Skipped,
    Timeout,
}

data class TurnSummary(
    val team: Team,
    val outcome: TurnOutcome,
    val word: String? = null,
)

data class GameState(
    val config: GameConfig? = null,
    val currentRound: Int = 0,
    val currentTeamIndex: Int = 0,
    val scores: Map<Int, Int> = emptyMap(),
    val usedWords: Set<String> = emptySet(),
    val wordChoices: List<String> = emptyList(),
    val currentWord: String? = null,
    val remainingSeconds: Int = 0,
    val phase: GamePhase = GamePhase.Setup,
    val lastTurnSummary: TurnSummary? = null,
    val isTimerRunning: Boolean = false,
    val pendingTeamIndex: Int? = null,
    val awaitingBonusStart: Boolean = false,
    val isBonusRound: Boolean = false,
    val bonusWinnerId: Int? = null,
) {
    val currentTeam: Team?
        get() = config?.teams?.getOrNull(currentTeamIndex)

    val pendingTeam: Team?
        get() = config?.teams?.getOrNull(pendingTeamIndex ?: -1)

    val isGameComplete: Boolean
        get() = config != null && currentRound >= config.totalRounds

    fun rankedTeams(): List<Pair<Team, Int>> {
        val teams = config?.teams ?: return emptyList()
        return teams
            .map { it to (scores[it.id] ?: 0) }
            .sortedByDescending { it.second }
    }

    fun winners(): List<Team> {
        val ranked = rankedTeams()
        if (ranked.isEmpty()) return emptyList()
        val topScore = ranked.first().second
        return ranked.filter { it.second == topScore }.map { it.first }
    }
}

data class SetupDraft(
    val teamCount: Int = 2,
    val teamNames: List<String> = listOf("Team 1", "Team 2"),
    val teamColors: List<Color> = listOf(
        com.pictionary.app.ui.theme.TeamRed,
        com.pictionary.app.ui.theme.TeamBlue,
    ),
    val selectedDifficulties: Set<Difficulty> = Difficulty.all.toSet(),
    val timerSeconds: Int = 60,
    val totalRounds: Int = 12,
    val enableBonusRounds: Boolean = true,
    val validationError: String? = null,
)
