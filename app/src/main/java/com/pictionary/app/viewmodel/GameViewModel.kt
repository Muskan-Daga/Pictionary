package com.pictionary.app.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pictionary.app.data.WordRepository
import com.pictionary.app.model.Difficulty
import com.pictionary.app.model.GameConfig
import com.pictionary.app.model.GamePhase
import com.pictionary.app.model.GameState
import com.pictionary.app.model.SetupDraft
import com.pictionary.app.model.Team
import com.pictionary.app.model.TurnOutcome
import com.pictionary.app.model.TurnSummary
import com.pictionary.app.ui.theme.TeamColorSwatches
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val wordRepository: WordRepository,
) : ViewModel() {

    private val _setupDraft = MutableStateFlow(SetupDraft())
    val setupDraft: StateFlow<SetupDraft> = _setupDraft.asStateFlow()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var timerJob: Job? = null
    private var savedConfig: GameConfig? = null

    fun setTeamCount(count: Int) {
        _setupDraft.update { draft ->
            val names = (0 until count).map { i ->
                draft.teamNames.getOrElse(i) { "Team ${i + 1}" }
            }
            val colors = (0 until count).map { i ->
                draft.teamColors.getOrElse(i) { TeamColorSwatches[i % TeamColorSwatches.size] }
            }
            draft.copy(teamCount = count, teamNames = names, teamColors = colors)
        }
    }

    fun setTeamName(index: Int, name: String) {
        _setupDraft.update { draft ->
            val names = draft.teamNames.toMutableList()
            if (index in names.indices) {
                names[index] = name
            }
            draft.copy(teamNames = names, validationError = null)
        }
    }

    fun setTeamColor(index: Int, color: Color) {
        _setupDraft.update { draft ->
            val colors = draft.teamColors.toMutableList()
            if (index in colors.indices) {
                colors[index] = color
            }
            draft.copy(teamColors = colors)
        }
    }

    fun toggleDifficulty(difficulty: Difficulty) {
        _setupDraft.update { draft ->
            val updated = draft.selectedDifficulties.toMutableSet()
            if (difficulty in updated) {
                updated.remove(difficulty)
            } else {
                updated.add(difficulty)
            }
            draft.copy(selectedDifficulties = updated, validationError = null)
        }
    }

    fun setTimerSeconds(seconds: Int) {
        _setupDraft.update { it.copy(timerSeconds = seconds) }
    }

    fun setTotalRounds(rounds: Int) {
        _setupDraft.update { it.copy(totalRounds = rounds.coerceIn(6, 30)) }
    }

    fun setBonusRoundsEnabled(enabled: Boolean) {
        _setupDraft.update { it.copy(enableBonusRounds = enabled) }
    }

    fun startGame(): Boolean {
        val draft = _setupDraft.value
        if (draft.selectedDifficulties.isEmpty()) {
            _setupDraft.update { it.copy(validationError = "Select at least one difficulty") }
            return false
        }

        val teams = (0 until draft.teamCount).map { i ->
            Team(
                id = i,
                name = draft.teamNames.getOrElse(i) { "Team ${i + 1}" }.ifBlank { "Team ${i + 1}" },
                color = draft.teamColors.getOrElse(i) { TeamColorSwatches[i % TeamColorSwatches.size] },
            )
        }

        val config = GameConfig(
            teams = teams,
            difficulties = draft.selectedDifficulties,
            timerSeconds = draft.timerSeconds,
            totalRounds = draft.totalRounds,
            enableBonusRounds = draft.enableBonusRounds,
        )
        savedConfig = config

        _gameState.value = GameState(
            config = config,
            currentRound = 0,
            currentTeamIndex = 0,
            scores = teams.associate { it.id to 0 },
            phase = GamePhase.WaitingToStart,
            pendingTeamIndex = 0,
            awaitingBonusStart = false,
        )
        return true
    }

    fun playAgain() {
        val config = savedConfig ?: return

        _gameState.value = GameState(
            config = config,
            currentRound = 0,
            currentTeamIndex = 0,
            scores = config.teams.associate { it.id to 0 },
            phase = GamePhase.WaitingToStart,
            pendingTeamIndex = 0,
            awaitingBonusStart = false,
        )
    }

    fun selectWord(word: String) {
        val state = _gameState.value
        if (state.phase != GamePhase.ChoosingWord) return
        if (word !in state.wordChoices) return

        val config = state.config ?: return

        _gameState.update {
            it.copy(
                currentWord = word,
                usedWords = state.usedWords + word,
                phase = GamePhase.Playing,
                remainingSeconds = config.timerSeconds,
                isTimerRunning = true,
            )
        }
        startTimer()
    }

    fun onCorrect() {
        endTurn(TurnOutcome.Correct, awardPoint = true)
    }

    fun onSkip() {
        val state = _gameState.value
        when (state.phase) {
            GamePhase.ChoosingWord -> endTurn(TurnOutcome.Skipped, awardPoint = false, word = null)
            GamePhase.Playing -> endTurn(TurnOutcome.Skipped, awardPoint = false)
            else -> Unit
        }
    }

    fun onDismissTurnEnded() {
        val state = _gameState.value
        if (state.phase != GamePhase.TurnEnded) return

        val config = state.config ?: return
        val nextTeamIndex = (state.currentTeamIndex + 1) % config.teams.size
        val nextRound = state.currentRound + 1

        if (nextRound > config.totalRounds) {
            _gameState.update {
                it.copy(
                    phase = GamePhase.Finished,
                    isTimerRunning = false,
                    lastTurnSummary = null,
                )
            }
            return
        }

        val endOfCycle = nextTeamIndex == 0
        val showBonus = endOfCycle && config.enableBonusRounds

        _gameState.update {
            it.copy(
                phase = GamePhase.WaitingToStart,
                lastTurnSummary = null,
                pendingTeamIndex = if (showBonus) null else nextTeamIndex,
                awaitingBonusStart = showBonus,
            )
        }
    }

    fun onTeamReady() {
        val state = _gameState.value
        if (state.phase != GamePhase.WaitingToStart || state.awaitingBonusStart) return

        val teamIndex = state.pendingTeamIndex ?: return
        beginRegularTurn(teamIndex)
    }

    fun onStartBonusRound() {
        val state = _gameState.value
        if (state.phase != GamePhase.WaitingToStart || !state.awaitingBonusStart) return

        val config = state.config ?: return
        val word = fetchBonusWord(config, state.usedWords) ?: run {
            _gameState.update { it.copy(phase = GamePhase.Finished) }
            return
        }

        _gameState.update {
            it.copy(
                currentWord = word,
                usedWords = state.usedWords + word,
                phase = GamePhase.BonusPlaying,
                isBonusRound = true,
                awaitingBonusStart = false,
                remainingSeconds = config.timerSeconds,
                isTimerRunning = true,
                bonusWinnerId = null,
            )
        }
        startTimer()
    }

    fun onBonusWinner(teamId: Int) {
        val state = _gameState.value
        if (state.phase != GamePhase.BonusPlaying) return
        val config = state.config ?: return
        if (config.teams.none { it.id == teamId }) return

        timerJob?.cancel()
        val updatedScores = state.scores.toMutableMap().apply {
            this[teamId] = (this[teamId] ?: 0) + 1
        }

        _gameState.update {
            it.copy(
                scores = updatedScores,
                phase = GamePhase.BonusEnded,
                isTimerRunning = false,
                bonusWinnerId = teamId,
            )
        }
    }

    fun onBonusEndedContinue() {
        val state = _gameState.value
        if (state.phase != GamePhase.BonusEnded) return

        _gameState.update {
            it.copy(
                isBonusRound = false,
                bonusWinnerId = null,
                currentWord = null,
            )
        }
        beginRegularTurn(teamIndex = 0)
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _gameState.update { it.copy(isTimerRunning = false) }
    }

    fun resumeTimer() {
        val state = _gameState.value
        if ((state.phase == GamePhase.Playing || state.phase == GamePhase.BonusPlaying) &&
            state.remainingSeconds > 0
        ) {
            _gameState.update { it.copy(isTimerRunning = true) }
            startTimer()
        }
    }

    fun quitGame() {
        timerJob?.cancel()
        _gameState.value = GameState()
    }

    fun resetSetupFromSavedConfig() {
        val config = savedConfig
        if (config != null) {
            _setupDraft.value = SetupDraft(
                teamCount = config.teams.size,
                teamNames = config.teams.map { it.name },
                teamColors = config.teams.map { it.color },
                selectedDifficulties = config.difficulties,
                timerSeconds = config.timerSeconds,
                totalRounds = config.totalRounds,
                enableBonusRounds = config.enableBonusRounds,
            )
        }
    }

    private fun fetchWordChoices(config: GameConfig, usedWords: Set<String>): List<String> {
        var exclude = usedWords
        var choices = wordRepository.getRandomWords(WORD_CHOICE_COUNT, config.difficulties, exclude)
        if (choices.isEmpty() && usedWords.isNotEmpty()) {
            exclude = emptySet()
            choices = wordRepository.getRandomWords(WORD_CHOICE_COUNT, config.difficulties, exclude)
        }
        return choices
    }

    private fun fetchBonusWord(config: GameConfig, usedWords: Set<String>): String? {
        var word = wordRepository.getRandomWord(config.difficulties, usedWords)
        if (word == null && usedWords.isNotEmpty()) {
            word = wordRepository.getRandomWord(config.difficulties, emptySet())
        }
        return word
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _gameState.value
                val isTimedPhase = state.phase == GamePhase.Playing ||
                    state.phase == GamePhase.BonusPlaying
                if (!isTimedPhase || !state.isTimerRunning) break

                val next = state.remainingSeconds - 1
                if (next <= 0) {
                    _gameState.update { it.copy(remainingSeconds = 0, isTimerRunning = false) }
                    when (state.phase) {
                        GamePhase.Playing -> endTurn(TurnOutcome.Timeout, awardPoint = false)
                        GamePhase.BonusPlaying -> onBonusTimeout()
                        else -> Unit
                    }
                    break
                } else {
                    _gameState.update { it.copy(remainingSeconds = next) }
                }
            }
        }
    }

    private fun onBonusTimeout() {
        val state = _gameState.value
        if (state.phase != GamePhase.BonusPlaying) return

        _gameState.update {
            it.copy(
                phase = GamePhase.BonusEnded,
                isTimerRunning = false,
                bonusWinnerId = null,
            )
        }
    }

    private fun endTurn(
        outcome: TurnOutcome,
        awardPoint: Boolean,
        word: String? = _gameState.value.currentWord,
    ) {
        val state = _gameState.value
        if (state.phase != GamePhase.Playing && state.phase != GamePhase.ChoosingWord) return

        timerJob?.cancel()
        val team = state.currentTeam ?: return

        val updatedScores = if (awardPoint) {
            state.scores.toMutableMap().apply {
                this[team.id] = (this[team.id] ?: 0) + 1
            }
        } else {
            state.scores
        }

        _gameState.update {
            it.copy(
                scores = updatedScores,
                phase = GamePhase.TurnEnded,
                isTimerRunning = false,
                lastTurnSummary = TurnSummary(team = team, outcome = outcome, word = word),
            )
        }
    }

    private fun beginRegularTurn(teamIndex: Int) {
        val state = _gameState.value
        val config = state.config ?: return

        val nextRound = state.currentRound + 1
        if (nextRound > config.totalRounds) {
            _gameState.update { it.copy(phase = GamePhase.Finished) }
            return
        }

        val wordChoices = fetchWordChoices(config, state.usedWords)
        if (wordChoices.isEmpty()) {
            _gameState.update { it.copy(phase = GamePhase.Finished) }
            return
        }

        _gameState.update {
            it.copy(
                currentRound = nextRound,
                currentTeamIndex = teamIndex,
                wordChoices = wordChoices,
                currentWord = null,
                remainingSeconds = config.timerSeconds,
                phase = GamePhase.ChoosingWord,
                lastTurnSummary = null,
                pendingTeamIndex = null,
                awaitingBonusStart = false,
                isTimerRunning = false,
            )
        }
    }

    companion object {
        private const val WORD_CHOICE_COUNT = 4
    }

    class Factory(
        private val wordRepository: WordRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(wordRepository) as T
        }
    }
}
