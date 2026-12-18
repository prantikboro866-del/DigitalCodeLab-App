package com.example.ui.viewmodel

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CodeRepository
import com.example.data.LabProgressRepository
import com.example.data.LabScreen
import com.example.data.MatrixPreset
import com.example.data.QuestionType
import com.example.data.QuizAttempt
import com.example.data.QuizQuestion
import com.example.data.QuizSectionTab
import com.example.data.TranslationCategory
import com.example.data.TranslationChallenge
import com.example.data.TranslationChallengeGenerator
import com.example.ui.components.AudioToneGenerator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

private const val TAG = "LabViewModel"

data class PlaygroundState(
    val inputMode: String = "TEXT", // "TEXT", "BINARY", "HEX", "DECIMAL"
    val textInput: String = "A",
    val binaryInput: String = "01000001",
    val hexInput: String = "41",
    val decimalInput: String = "65",
    val activeBitSwitches: List<Int> = listOf(0, 1, 0, 0, 0, 0, 0, 1),
    val logicGateA: Boolean = true,
    val logicGateB: Boolean = false,
    val selectedLogicGate: String = "AND", // "AND", "OR", "XOR", "NAND", "NOR"
    val matrixPatternOverride: List<Int>? = null
)

data class LabUiState(
    val currentScreen: LabScreen = LabScreen.HOME,
    val isDarkTheme: Boolean = true,
    val soundEnabled: Boolean = true,

    // Cloud Sync State
    val cloudSynced: Boolean = false,
    val cloudSyncError: String? = null,
    val recentQuizAttempts: List<QuizAttempt> = emptyList(),

    // ASCII Lab State
    val asciiSingleChar: String = "A",
    val asciiPipelineStep: Int = 4, // 0..4 for step animations
    val asciiMultiText: String = "HELLO",
    val asciiSearchQuery: String = "",

    // BCD Lab State
    val bcdInput: String = "25",
    val bcdPracticeTarget: Int = 42,
    val bcdPracticeSelected: String = "",
    val bcdPracticeResult: Boolean? = null,

    // Matrix Lab State (Supports 16x16 High-Density and 8x8 Standard)
    val matrixSize: Int = 16,
    val matrixGrid: List<BooleanArray> = List(16) { BooleanArray(16) },
    val matrixScanMode: Boolean = false,
    val matrixScanRow: Int = 0,
    val matrixBinaryMode: Boolean = true,
    val selectedMatrixRow: Int = 0,

    // Morse Lab State
    val morseTextInput: String = "HELLO",
    val morsePaddleInput: String = "",
    val morseBeaconActive: Boolean = false,
    val morseSignalType: String = "", // "DOT", "DASH", "PAUSE"
    val isMorsePlaying: Boolean = false,
    val morseLiveTypingSound: Boolean = true,
    val morseTypingChar: String = "",

    // Binary Lab State
    val binaryBits: List<Int> = listOf(0, 1, 0, 0, 0, 0, 0, 1), // 65
    val binarySignedMode: Boolean = false,

    // Enhanced Interactive Quiz State
    val selectedQuizTopic: String = "ALL",
    val currentQuizIndex: Int = 0,
    val quizSelectedOption: Int? = null,
    val quizFillInBlankInput: String = "",
    val quizSubmitted: Boolean = false,
    val quizCorrect: Boolean = false,
    val quizScore: Int = 0,
    val quizTotalAnswered: Int = 0,
    val quizTotalCorrect: Int = 0,
    val quizCurrentSessionScore: Int = 0,
    val quizCurrentSessionTotal: Int = 0,
    val quizSessionCompleted: Boolean = false,
    val topicScores: Map<String, Pair<Int, Int>> = emptyMap(), // topic -> Pair(score, total)

    // Interactive ASCII / BCD / Morse Translation Testing Arena
    val quizSectionTab: QuizSectionTab = QuizSectionTab.TRANSLATION_TEST,
    val translationCategory: TranslationCategory = TranslationCategory.MIXED,
    val translationTimedMode: Boolean = false,
    val translationTimeLeftSec: Int = 60,
    val translationDeck: List<TranslationChallenge> = emptyList(),
    val translationIndex: Int = 0,
    val translationAnswerInput: String = "",
    val translationBitSwitches: List<Int> = List(8) { 0 },
    val translationBcdNibble0: List<Int> = List(4) { 0 },
    val translationBcdNibble1: List<Int> = List(4) { 0 },
    val translationSubmitted: Boolean = false,
    val translationCorrect: Boolean = false,
    val translationSessionScore: Int = 0,
    val translationSessionCorrectCount: Int = 0,
    val translationSessionAnsweredCount: Int = 0,
    val translationStreak: Int = 0,
    val translationBestStreak: Int = 0,
    val translationSessionCompleted: Boolean = false,
    val translationBeaconLit: Boolean = false,
    val translationBeaconPlaying: Boolean = false,

    // Split-Panel Playground State
    val playground: PlaygroundState = PlaygroundState(),

    // Progress & Roadmap
    val completedTopics: Set<String> = setOf("step1"),
    val recentTopics: List<String> = listOf("ASCII Code", "Binary Number Lab")
)

class LabViewModel(
    private val prefs: SharedPreferences,
    private val repository: LabProgressRepository? = null,
    private val currentUserId: String = "",
    private val userDisplayName: String = "",
    private val userPhotoUrl: String? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(LabUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    private var morseJob: Job? = null
    private var morseTypingJob: Job? = null
    private val morseTypingQueue = ArrayDeque<Pair<Char, String>>()
    private val morseQueueLock = Any()
    private var scanJob: Job? = null
    private var asciiStepJob: Job? = null
    private var translationTimerJob: Job? = null
    private var translationBeaconJob: Job? = null
    private var quizAttemptRecorded: Boolean = false
    private var translationAttemptRecorded: Boolean = false
    private val syncJobs = mutableListOf<Job>()

    init {
        val initialPreset = CodeRepository.matrixPresets16x16.firstOrNull() ?: CodeRepository.matrixPresets[0]
        loadMatrixPreset(initialPreset)

        // Load local cache defaults
        val savedDark = prefs.getBoolean("is_dark_theme", true)
        val savedSound = prefs.getBoolean("sound_enabled", true)
        val savedScore = prefs.getInt("quiz_score", 0)
        val savedAnswered = prefs.getInt("quiz_answered", 0)
        val savedCorrect = prefs.getInt("quiz_correct", (savedScore / 10).coerceIn(0, savedAnswered))
        val savedTopics = prefs.getStringSet("completed_topics", setOf("step1")) ?: setOf("step1")
        val savedPlaygroundText = prefs.getString("playground_text", "A") ?: "A"
        val savedLiveTypingSound = prefs.getBoolean("morse_live_typing_sound", true)

        val topicScoresJson = prefs.getString("topic_scores_json", "{}") ?: "{}"
        val loadedTopicScores = mutableMapOf<String, Pair<Int, Int>>()
        try {
            val json = JSONObject(topicScoresJson)
            json.keys().forEach { key ->
                val arr = json.getJSONArray(key)
                loadedTopicScores[key] = Pair(arr.getInt(0), arr.getInt(1))
            }
        } catch (_: Exception) {
            // fallback to empty map
        }

        _uiState.update {
            it.copy(
                isDarkTheme = savedDark,
                soundEnabled = savedSound,
                morseLiveTypingSound = savedLiveTypingSound,
                quizScore = savedScore,
                quizTotalAnswered = savedAnswered,
                quizTotalCorrect = savedCorrect,
                completedTopics = savedTopics,
                topicScores = loadedTopicScores,
                playground = buildPlaygroundFromText(it.playground, savedPlaygroundText),
                translationDeck = TranslationChallengeGenerator.generateDeck(TranslationCategory.MIXED, count = 6)
            )
        }

        startCloudSync(
            initialScore = savedScore,
            initialAnswered = savedAnswered,
            initialTopics = savedTopics,
            initialPlaygroundText = savedPlaygroundText
        )
    }

    private fun startCloudSync(
        initialScore: Int,
        initialAnswered: Int,
        initialTopics: Set<String>,
        initialPlaygroundText: String
    ) {
        if (currentUserId.isBlank() || repository == null) return

        syncJobs += viewModelScope.launch {
            val ensured = repository.ensureUserProfile(
                userId = currentUserId,
                displayName = userDisplayName,
                photoUrl = userPhotoUrl,
                initialQuizScore = initialScore,
                initialAnswered = initialAnswered,
                initialCompletedTopics = initialTopics,
                initialPlaygroundText = initialPlaygroundText
            )
            ensured.onFailure { error ->
                Log.w(TAG, "Profile sync warning", error)
                _uiState.update { it.copy(cloudSyncError = error.localizedMessage ?: "Cloud sync unavailable") }
            }
        }

        syncJobs += viewModelScope.launch {
            repository.observeUserProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user profile", rootError)
                    _uiState.update {
                        it.copy(cloudSyncError = rootError.message ?: "Failed to sync profile")
                    }
                }
                .collect { profile ->
                    if (profile != null) {
                        val cloudTopics = profile.completedTopics.toSet().ifEmpty { setOf("step1") }
                        val cloudScore = profile.totalQuizScore.toInt()
                        val cloudAnswered = profile.totalAnswered.toInt()
                        val cloudPlayground = profile.playgroundText?.takeIf { it.isNotEmpty() }

                        prefs.edit()
                            .putInt("quiz_score", cloudScore)
                            .putInt("quiz_answered", cloudAnswered)
                            .putStringSet("completed_topics", cloudTopics)
                            .apply()

                        _uiState.update { state ->
                            val restoredCorrect = if (cloudAnswered > state.quizTotalAnswered && state.quizTotalCorrect == 0) {
                                (cloudScore / 10).coerceIn(0, cloudAnswered)
                            } else {
                                state.quizTotalCorrect.coerceAtMost(cloudAnswered)
                            }
                            state.copy(
                                cloudSynced = true,
                                cloudSyncError = null,
                                quizScore = cloudScore,
                                quizTotalAnswered = cloudAnswered,
                                quizTotalCorrect = restoredCorrect,
                                completedTopics = cloudTopics,
                                playground = if (cloudPlayground != null && state.playground.textInput == "A") {
                                    buildPlaygroundFromText(state.playground, cloudPlayground)
                                } else state.playground
                            )
                        }
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeTopicProgress(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing topic progress", rootError)
                }
                .collect { topicsList ->
                    if (topicsList.isNotEmpty()) {
                        val mapped = topicsList.associate {
                            it.topic to Pair(it.score.toInt(), it.answered.toInt())
                        }
                        val topicJson = JSONObject()
                        mapped.forEach { (k, v) ->
                            topicJson.put(k, JSONArray().put(v.first).put(v.second))
                        }
                        prefs.edit().putString("topic_scores_json", topicJson.toString()).apply()
                        _uiState.update { it.copy(topicScores = mapped) }
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeQuizAttempts(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing quiz attempts", firestoreError ?: error)
                }
                .collect { attempts ->
                    _uiState.update { it.copy(recentQuizAttempts = attempts) }
                }
        }
    }

    fun cancelCloudSync() {
        syncJobs.forEach { it.cancel() }
        syncJobs.clear()
    }

    fun navigateTo(screen: LabScreen) {
        _uiState.update {
            val topicName = screen.title
            val updatedRecent = (listOf(topicName) + it.recentTopics.filter { t -> t != topicName }).take(4)
            it.copy(currentScreen = screen, recentTopics = updatedRecent)
        }
    }

    fun toggleTheme() {
        _uiState.update {
            val nextTheme = !it.isDarkTheme
            prefs.edit().putBoolean("is_dark_theme", nextTheme).apply()
            it.copy(isDarkTheme = nextTheme)
        }
    }

    fun toggleSound() {
        _uiState.update {
            val nextSound = !it.soundEnabled
            prefs.edit().putBoolean("sound_enabled", nextSound).apply()
            it.copy(soundEnabled = nextSound)
        }
    }

    // --- ASCII ACTIONS ---
    fun setAsciiSingleChar(charStr: String) {
        val validChar = if (charStr.isNotEmpty()) charStr.takeLast(1) else "A"
        _uiState.update { it.copy(asciiSingleChar = validChar, asciiPipelineStep = 0) }
        asciiStepJob?.cancel()
        asciiStepJob = viewModelScope.launch {
            for (step in 1..4) {
                delay(220)
                _uiState.update { it.copy(asciiPipelineStep = step) }
            }
        }
    }

    fun setAsciiMultiText(text: String) {
        _uiState.update { it.copy(asciiMultiText = text.take(16)) }
    }

    fun setAsciiSearchQuery(query: String) {
        _uiState.update { it.copy(asciiSearchQuery = query) }
    }

    // --- BCD ACTIONS ---
    fun setBcdInput(input: String) {
        val sanitized = input.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(bcdInput = sanitized) }
    }

    fun submitBcdPractice(answer: String) {
        val target = _uiState.value.bcdPracticeTarget
        val targetBcd = CodeRepository.decimalToBcd(target.toString()).joinToString(" ") { it.bcd4Bit }
        val isCorrect = answer.trim() == targetBcd
        _uiState.update {
            it.copy(
                bcdPracticeSelected = answer,
                bcdPracticeResult = isCorrect
            )
        }
    }

    fun nextBcdPractice() {
        val nextTarget = Random.nextInt(10, 99)
        _uiState.update {
            it.copy(
                bcdPracticeTarget = nextTarget,
                bcdPracticeSelected = "",
                bcdPracticeResult = null
            )
        }
    }

    // --- MATRIX ACTIONS ---
    fun setMatrixSize(size: Int) {
        if (size != 8 && size != 16) return
        val currentSize = _uiState.value.matrixSize
        if (currentSize == size) return
        val newGrid = List(size) { BooleanArray(size) }
        _uiState.update {
            it.copy(
                matrixSize = size,
                matrixGrid = newGrid,
                matrixScanRow = 0,
                selectedMatrixRow = 0
            )
        }
        val defaultPreset = if (size == 16) {
            CodeRepository.matrixPresets16x16.firstOrNull()
        } else {
            CodeRepository.matrixPresets.firstOrNull()
        }
        defaultPreset?.let { loadMatrixPreset(it) }
    }

    fun toggleMatrixCell(row: Int, col: Int) {
        val size = _uiState.value.matrixSize
        if (row !in 0 until size || col !in 0 until size) return
        _uiState.update { state ->
            val newGrid = state.matrixGrid.mapIndexed { r, boolArray ->
                val copy = boolArray.copyOf()
                if (r == row) copy[col] = !copy[col]
                copy
            }
            state.copy(matrixGrid = newGrid, selectedMatrixRow = row)
        }
    }

    fun setMatrixCell(row: Int, col: Int, value: Boolean) {
        val size = _uiState.value.matrixSize
        if (row !in 0 until size || col !in 0 until size) return
        _uiState.update { state ->
            if (state.matrixGrid[row][col] == value) return@update state
            val newGrid = state.matrixGrid.mapIndexed { r, boolArray ->
                val copy = boolArray.copyOf()
                if (r == row) copy[col] = value
                copy
            }
            state.copy(matrixGrid = newGrid, selectedMatrixRow = row)
        }
    }

    fun selectMatrixRow(row: Int) {
        val size = _uiState.value.matrixSize
        if (row in 0 until size) {
            _uiState.update { it.copy(selectedMatrixRow = row) }
        }
    }

    fun clearMatrix() {
        val size = _uiState.value.matrixSize
        _uiState.update { it.copy(matrixGrid = List(size) { BooleanArray(size) }) }
    }

    fun randomizeMatrix() {
        val size = _uiState.value.matrixSize
        _uiState.update {
            val randGrid = List(size) {
                BooleanArray(size) { Random.nextBoolean() }
            }
            it.copy(matrixGrid = randGrid)
        }
    }

    fun invertMatrix() {
        val size = _uiState.value.matrixSize
        _uiState.update { state ->
            val invGrid = state.matrixGrid.map { row ->
                BooleanArray(size) { idx -> !row[idx] }
            }
            state.copy(matrixGrid = invGrid)
        }
    }

    fun loadMatrixPreset(preset: MatrixPreset) {
        val size = preset.size
        val grid = preset.rows.take(size).map { rowVal ->
            BooleanArray(size) { bitIndex ->
                ((rowVal shr (size - 1 - bitIndex)) and 1) == 1
            }
        }
        _uiState.update {
            it.copy(
                matrixSize = size,
                matrixGrid = grid,
                matrixScanRow = 0,
                selectedMatrixRow = 0
            )
        }
    }

    fun toggleMatrixScanMode() {
        val newMode = !_uiState.value.matrixScanMode
        _uiState.update { it.copy(matrixScanMode = newMode) }
        scanJob?.cancel()
        if (newMode) {
            scanJob = viewModelScope.launch {
                while (_uiState.value.matrixScanMode) {
                    val size = _uiState.value.matrixSize
                    _uiState.update { it.copy(matrixScanRow = (it.matrixScanRow + 1) % size) }
                    delay(if (size == 16) 75 else 120)
                }
            }
        }
    }

    fun toggleMatrixBinaryMode() {
        _uiState.update { it.copy(matrixBinaryMode = !it.matrixBinaryMode) }
    }

    // --- MORSE ACTIONS ---
    fun toggleMorseLiveTypingSound() {
        val next = !_uiState.value.morseLiveTypingSound
        prefs.edit().putBoolean("morse_live_typing_sound", next).apply()
        _uiState.update { it.copy(morseLiveTypingSound = next) }
        if (!next) {
            stopMorseTypingAudio()
        }
    }

    fun setMorseTextInput(text: String) {
        val previous = _uiState.value.morseTextInput
        val updated = text.take(24)
        _uiState.update { it.copy(morseTextInput = updated) }

        if (!_uiState.value.morseLiveTypingSound || updated == previous) return

        val isDeletion = updated.isEmpty() ||
            (updated.length < previous.length && previous.startsWith(updated))

        if (isDeletion) {
            if (updated.isEmpty()) {
                stopMorseTypingAudio()
            }
            return
        }

        if (_uiState.value.isMorsePlaying) {
            stopMorseTransmission()
        }

        val isAppend = updated.startsWith(previous)
        val newlyEntered: String = when {
            isAppend -> updated.substring(previous.length)
            updated.length == previous.length + 1 -> {
                var diff = updated.length - 1
                for (i in previous.indices) {
                    if (updated[i] != previous[i]) {
                        diff = i
                        break
                    }
                }
                updated[diff].toString()
            }
            else -> updated
        }

        val segments = newlyEntered.mapNotNull { ch ->
            val upper = ch.uppercaseChar()
            CodeRepository.morseMap[upper]?.let { upper to it }
        }
        if (segments.isEmpty()) return

        val replacePendingQueue = !isAppend && newlyEntered.length > 1
        if (replacePendingQueue) {
            morseTypingJob?.cancel()
        }

        synchronized(morseQueueLock) {
            if (replacePendingQueue) {
                morseTypingQueue.clear()
            }
            // Keep typing queue responsive even on large pastes
            while (morseTypingQueue.size + segments.size > 24 && morseTypingQueue.isNotEmpty()) {
                morseTypingQueue.removeFirst()
            }
            segments.forEach { morseTypingQueue.addLast(it) }
        }

        if (morseTypingJob?.isActive != true) {
            startMorseTypingConsumer()
        }
    }

    private fun startMorseTypingConsumer() {
        morseTypingJob = viewModelScope.launch {
            try {
                while (true) {
                    val nextSegment = synchronized(morseQueueLock) {
                        if (morseTypingQueue.isEmpty()) null else morseTypingQueue.removeFirst()
                    } ?: break

                    val (ch, pattern) = nextSegment
                    val charDisplay = if (ch == ' ') "SPACE (/)" else "'$ch' ($pattern)"
                    _uiState.update { it.copy(morseTypingChar = charDisplay) }

                    if (pattern == "/") {
                        _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "SPACE") }
                        delay(160)
                    } else {
                        for (symbol in pattern) {
                            when (symbol) {
                                '.' -> {
                                    _uiState.update { it.copy(morseBeaconActive = true, morseSignalType = "DOT") }
                                    if (_uiState.value.soundEnabled) {
                                        AudioToneGenerator.playTone(65)
                                    } else {
                                        delay(65)
                                    }
                                    _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "PAUSE") }
                                    delay(50)
                                }
                                '-' -> {
                                    _uiState.update { it.copy(morseBeaconActive = true, morseSignalType = "DASH") }
                                    if (_uiState.value.soundEnabled) {
                                        AudioToneGenerator.playTone(195)
                                    } else {
                                        delay(195)
                                    }
                                    _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "PAUSE") }
                                    delay(50)
                                }
                            }
                        }
                        delay(120)
                    }
                }
            } finally {
                if (!_uiState.value.isMorsePlaying) {
                    _uiState.update {
                        it.copy(
                            morseBeaconActive = false,
                            morseSignalType = "",
                            morseTypingChar = ""
                        )
                    }
                }
            }
        }
    }

    private fun stopMorseTypingAudio() {
        synchronized(morseQueueLock) {
            morseTypingQueue.clear()
        }
        morseTypingJob?.cancel()
        morseTypingJob = null
        if (!_uiState.value.isMorsePlaying) {
            _uiState.update {
                it.copy(
                    morseBeaconActive = false,
                    morseSignalType = "",
                    morseTypingChar = ""
                )
            }
        }
    }

    fun addMorseSymbol(symbol: String) {
        _uiState.update { it.copy(morsePaddleInput = (it.morsePaddleInput + symbol).take(64)) }
        if ((symbol == "." || symbol == "-") && !_uiState.value.isMorsePlaying) {
            stopMorseTypingAudio()
            morseTypingJob = viewModelScope.launch {
                try {
                    val isDot = symbol == "."
                    val ms = if (isDot) 65L else 195L
                    _uiState.update {
                        it.copy(
                            morseBeaconActive = true,
                            morseSignalType = if (isDot) "DOT" else "DASH"
                        )
                    }
                    if (_uiState.value.soundEnabled) {
                        AudioToneGenerator.playTone(ms)
                    } else {
                        delay(ms)
                    }
                } finally {
                    if (!_uiState.value.isMorsePlaying) {
                        _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "") }
                    }
                }
            }
        }
    }

    fun clearMorsePaddle() {
        _uiState.update { it.copy(morsePaddleInput = "") }
    }

    fun playMorseTransmission() {
        val morseCode = CodeRepository.textToMorse(_uiState.value.morseTextInput)
        if (morseCode.isEmpty()) return

        stopMorseTypingAudio()
        morseJob?.cancel()
        morseJob = viewModelScope.launch {
            _uiState.update { it.copy(isMorsePlaying = true, morseTypingChar = "") }
            try {
                for (char in morseCode) {
                    when (char) {
                        '.' -> {
                            _uiState.update { it.copy(morseBeaconActive = true, morseSignalType = "DOT") }
                            if (_uiState.value.soundEnabled) AudioToneGenerator.playTone(100) else delay(100)
                            _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "PAUSE") }
                            delay(100)
                        }
                        '-' -> {
                            _uiState.update { it.copy(morseBeaconActive = true, morseSignalType = "DASH") }
                            if (_uiState.value.soundEnabled) AudioToneGenerator.playTone(300) else delay(300)
                            _uiState.update { it.copy(morseBeaconActive = false, morseSignalType = "PAUSE") }
                            delay(100)
                        }
                        ' ' -> delay(250)
                        '/' -> delay(500)
                    }
                }
            } finally {
                _uiState.update { it.copy(isMorsePlaying = false, morseBeaconActive = false, morseSignalType = "") }
            }
        }
    }

    fun stopMorseTransmission() {
        morseJob?.cancel()
        _uiState.update { it.copy(isMorsePlaying = false, morseBeaconActive = false, morseSignalType = "") }
    }

    // --- BINARY ACTIONS ---
    fun toggleBinaryBit(index: Int) {
        if (index !in 0..7) return
        _uiState.update { state ->
            val updated = state.binaryBits.toMutableList()
            updated[index] = if (updated[index] == 1) 0 else 1
            state.copy(binaryBits = updated)
        }
    }

    fun setBinaryFromDecimal(decimal: Int) {
        val clamped = decimal.coerceIn(0, 255)
        val bits = (7 downTo 0).map { (clamped shr it) and 1 }
        _uiState.update { it.copy(binaryBits = bits) }
    }

    fun toggleBinarySignedMode() {
        _uiState.update { it.copy(binarySignedMode = !it.binarySignedMode) }
    }

    // --- ENHANCED QUIZ ACTIONS ---
    fun getFilteredQuizQuestions(): List<QuizQuestion> {
        val topic = _uiState.value.selectedQuizTopic
        return if (topic == "ALL") {
            CodeRepository.quizQuestions
        } else {
            CodeRepository.quizQuestions.filter { it.topic.equals(topic, ignoreCase = true) }
        }
    }

    fun setQuizTopic(topic: String) {
        quizAttemptRecorded = false
        _uiState.update {
            it.copy(
                selectedQuizTopic = topic,
                currentQuizIndex = 0,
                quizSelectedOption = null,
                quizFillInBlankInput = "",
                quizSubmitted = false,
                quizCorrect = false,
                quizCurrentSessionScore = 0,
                quizCurrentSessionTotal = 0,
                quizSessionCompleted = false
            )
        }
    }

    fun selectQuizOption(index: Int) {
        if (_uiState.value.quizSubmitted) return
        _uiState.update { it.copy(quizSelectedOption = index) }
    }

    fun setQuizFillInBlankInput(text: String) {
        if (_uiState.value.quizSubmitted) return
        _uiState.update { it.copy(quizFillInBlankInput = text) }
    }

    fun submitQuizAnswer() {
        val state = _uiState.value
        if (state.quizSubmitted) return

        val questions = getFilteredQuizQuestions()
        if (questions.isEmpty()) return
        val currentQ = questions.getOrElse(state.currentQuizIndex) { questions[0] }

        val isCorrect = when (currentQ.questionType) {
            QuestionType.FILL_IN_BLANK -> {
                val inputTrimmed = state.quizFillInBlankInput.trim().lowercase()
                currentQ.acceptedAnswers.any { it.trim().lowercase() == inputTrimmed }
            }
            QuestionType.MULTIPLE_CHOICE,
            QuestionType.TRUE_FALSE,
            QuestionType.PATTERN_IDENTIFICATION -> {
                state.quizSelectedOption == currentQ.correctIndex
            }
        }

        val newGlobalScore = if (isCorrect) state.quizScore + 10 else state.quizScore
        val newGlobalAnswered = state.quizTotalAnswered + 1
        val newGlobalCorrect = if (isCorrect) state.quizTotalCorrect + 1 else state.quizTotalCorrect
        val newSessionScore = if (isCorrect) state.quizCurrentSessionScore + 10 else state.quizCurrentSessionScore
        val newSessionTotal = state.quizCurrentSessionTotal + 1

        val topic = currentQ.topic
        val currentTopicRecord = state.topicScores[topic] ?: Pair(0, 0)
        val updatedTopicPair = Pair(
            currentTopicRecord.first + (if (isCorrect) 10 else 0),
            currentTopicRecord.second + 1
        )
        val updatedTopicScores = state.topicScores.toMutableMap()
        updatedTopicScores[topic] = updatedTopicPair

        val topicJson = JSONObject()
        updatedTopicScores.forEach { (k, v) ->
            topicJson.put(k, JSONArray().put(v.first).put(v.second))
        }

        prefs.edit()
            .putInt("quiz_score", newGlobalScore)
            .putInt("quiz_answered", newGlobalAnswered)
            .putInt("quiz_correct", newGlobalCorrect)
            .putString("topic_scores_json", topicJson.toString())
            .apply()

        val isLastQuestion = state.currentQuizIndex >= questions.size - 1
        val shouldRecordAttempt = isLastQuestion && !quizAttemptRecorded
        if (shouldRecordAttempt) {
            quizAttemptRecorded = true
        }

        // Keep quizSessionCompleted = false so the user can inspect instant feedback on the last question
        // before advancing via nextQuizQuestion() ("View Final Score").
        _uiState.update {
            it.copy(
                quizSubmitted = true,
                quizCorrect = isCorrect,
                quizScore = newGlobalScore,
                quizTotalAnswered = newGlobalAnswered,
                quizTotalCorrect = newGlobalCorrect,
                quizCurrentSessionScore = newSessionScore,
                quizCurrentSessionTotal = newSessionTotal,
                topicScores = updatedTopicScores
            )
        }

        // Sync updates to Firestore
        if (currentUserId.isNotBlank() && repository != null) {
            viewModelScope.launch {
                repository.syncProgressTotals(
                    userId = currentUserId,
                    totalQuizScore = newGlobalScore,
                    totalAnswered = newGlobalAnswered,
                    completedTopics = state.completedTopics,
                    playgroundText = state.playground.textInput
                )
                repository.upsertTopicProgress(
                    userId = currentUserId,
                    topic = topic,
                    score = updatedTopicPair.first,
                    answered = updatedTopicPair.second
                )
                if (shouldRecordAttempt) {
                    repository.recordQuizAttempt(
                        userId = currentUserId,
                        topic = state.selectedQuizTopic,
                        score = newSessionScore,
                        totalQuestions = newSessionTotal.coerceAtLeast(1)
                    )
                }
            }
        }
    }

    fun nextQuizQuestion() {
        val questions = getFilteredQuizQuestions()
        val nextIndex = _uiState.value.currentQuizIndex + 1

        if (nextIndex < questions.size) {
            _uiState.update {
                it.copy(
                    currentQuizIndex = nextIndex,
                    quizSelectedOption = null,
                    quizFillInBlankInput = "",
                    quizSubmitted = false,
                    quizCorrect = false
                )
            }
        } else {
            _uiState.update { it.copy(quizSessionCompleted = true) }
        }
    }

    fun restartQuizSession() {
        quizAttemptRecorded = false
        _uiState.update {
            it.copy(
                currentQuizIndex = 0,
                quizSelectedOption = null,
                quizFillInBlankInput = "",
                quizSubmitted = false,
                quizCorrect = false,
                quizCurrentSessionScore = 0,
                quizCurrentSessionTotal = 0,
                quizSessionCompleted = false
            )
        }
    }

    // --- INTERACTIVE TRANSLATION TESTING ARENA (ASCII / BCD / MORSE) ---
    fun selectQuizSectionTab(tab: QuizSectionTab) {
        if (tab != QuizSectionTab.TRANSLATION_TEST) {
            translationBeaconJob?.cancel()
        }
        _uiState.update { it.copy(quizSectionTab = tab) }
    }

    fun openTranslationTest(category: TranslationCategory = TranslationCategory.MIXED) {
        navigateTo(LabScreen.QUIZ)
        _uiState.update { it.copy(quizSectionTab = QuizSectionTab.TRANSLATION_TEST) }
        startTranslationChallenge(category = category, timedMode = _uiState.value.translationTimedMode)
    }

    fun startTranslationChallenge(
        category: TranslationCategory = _uiState.value.translationCategory,
        timedMode: Boolean = _uiState.value.translationTimedMode
    ) {
        translationTimerJob?.cancel()
        translationBeaconJob?.cancel()
        translationAttemptRecorded = false
        val deck = TranslationChallengeGenerator.generateDeck(category, count = 6)
        _uiState.update {
            it.copy(
                translationCategory = category,
                translationTimedMode = timedMode,
                translationTimeLeftSec = 60,
                translationDeck = deck,
                translationIndex = 0,
                translationAnswerInput = "",
                translationBitSwitches = List(8) { 0 },
                translationBcdNibble0 = List(4) { 0 },
                translationBcdNibble1 = List(4) { 0 },
                translationSubmitted = false,
                translationCorrect = false,
                translationSessionScore = 0,
                translationSessionCorrectCount = 0,
                translationSessionAnsweredCount = 0,
                translationStreak = 0,
                translationBestStreak = 0,
                translationSessionCompleted = false,
                translationBeaconLit = false,
                translationBeaconPlaying = false
            )
        }
        if (timedMode) {
            translationTimerJob = viewModelScope.launch {
                while (_uiState.value.translationTimeLeftSec > 0 && !_uiState.value.translationSessionCompleted) {
                    delay(1000L)
                    val nextTime = (_uiState.value.translationTimeLeftSec - 1).coerceAtLeast(0)
                    val timedOut = nextTime == 0
                    _uiState.update {
                        it.copy(
                            translationTimeLeftSec = nextTime,
                            translationSessionCompleted = it.translationSessionCompleted || timedOut
                        )
                    }
                    if (timedOut) {
                        val s = _uiState.value
                        if (currentUserId.isNotBlank() && repository != null && s.translationSessionAnsweredCount > 0 && !translationAttemptRecorded) {
                            translationAttemptRecorded = true
                            repository.recordQuizAttempt(
                                userId = currentUserId,
                                topic = s.translationCategory.topicKey,
                                score = s.translationSessionScore.coerceIn(0, 1000),
                                totalQuestions = s.translationSessionAnsweredCount.coerceIn(1, 100)
                            )
                        }
                    }
                }
            }
        }
    }

    fun setTranslationAnswerInput(text: String) {
        if (_uiState.value.translationSubmitted) return
        _uiState.update { it.copy(translationAnswerInput = text.take(48)) }
    }

    fun toggleTranslationBit(bitIndex: Int) {
        if (_uiState.value.translationSubmitted || bitIndex !in 0..7) return
        _uiState.update { state ->
            val updated = state.translationBitSwitches.toMutableList()
            updated[bitIndex] = if (updated[bitIndex] == 1) 0 else 1
            val binaryString = updated.joinToString("")
            state.copy(
                translationBitSwitches = updated,
                translationAnswerInput = binaryString
            )
        }
    }

    fun toggleTranslationBcdBit(nibbleIndex: Int, bitIndex: Int) {
        if (_uiState.value.translationSubmitted || bitIndex !in 0..3) return
        _uiState.update { state ->
            val n0 = state.translationBcdNibble0.toMutableList()
            val n1 = state.translationBcdNibble1.toMutableList()
            if (nibbleIndex == 0) {
                n0[bitIndex] = if (n0[bitIndex] == 1) 0 else 1
            } else {
                n1[bitIndex] = if (n1[bitIndex] == 1) 0 else 1
            }
            val formatted = "${n0.joinToString("")} ${n1.joinToString("")}"
            state.copy(
                translationBcdNibble0 = n0,
                translationBcdNibble1 = n1,
                translationAnswerInput = formatted
            )
        }
    }

    fun appendTranslationMorse(symbol: String) {
        if (_uiState.value.translationSubmitted) return
        _uiState.update { state ->
            val next = (state.translationAnswerInput + symbol).take(48)
            state.copy(translationAnswerInput = next)
        }
        if (symbol == "." || symbol == "-") {
            translationBeaconJob?.cancel()
            translationBeaconJob = viewModelScope.launch {
                try {
                    _uiState.update { it.copy(translationBeaconLit = true) }
                    val ms = if (symbol == ".") 90L else 220L
                    if (_uiState.value.soundEnabled) AudioToneGenerator.playTone(ms) else delay(ms)
                } finally {
                    _uiState.update { it.copy(translationBeaconLit = false, translationBeaconPlaying = false) }
                }
            }
        }
    }

    fun backspaceTranslationInput() {
        if (_uiState.value.translationSubmitted) return
        _uiState.update { state ->
            state.copy(translationAnswerInput = state.translationAnswerInput.dropLast(1))
        }
    }

    fun clearTranslationInput() {
        if (_uiState.value.translationSubmitted) return
        _uiState.update {
            it.copy(
                translationAnswerInput = "",
                translationBitSwitches = List(8) { 0 },
                translationBcdNibble0 = List(4) { 0 },
                translationBcdNibble1 = List(4) { 0 }
            )
        }
    }

    fun playTranslationMorseBeacon() {
        val current = _uiState.value.translationDeck.getOrNull(_uiState.value.translationIndex) ?: return
        val signal = current.morsePreviewSignal ?: return
        if (signal.isEmpty()) return

        translationBeaconJob?.cancel()
        translationBeaconJob = viewModelScope.launch {
            _uiState.update { it.copy(translationBeaconPlaying = true) }
            try {
                for (ch in signal) {
                    when (ch) {
                        '.' -> {
                            _uiState.update { it.copy(translationBeaconLit = true) }
                            if (_uiState.value.soundEnabled) AudioToneGenerator.playTone(100) else delay(100)
                            _uiState.update { it.copy(translationBeaconLit = false) }
                            delay(100)
                        }
                        '-' -> {
                            _uiState.update { it.copy(translationBeaconLit = true) }
                            if (_uiState.value.soundEnabled) AudioToneGenerator.playTone(280) else delay(280)
                            _uiState.update { it.copy(translationBeaconLit = false) }
                            delay(100)
                        }
                        ' ' -> delay(240)
                    }
                }
            } finally {
                _uiState.update { it.copy(translationBeaconPlaying = false, translationBeaconLit = false) }
            }
        }
    }

    fun submitTranslationAnswer() {
        val state = _uiState.value
        if (state.translationSubmitted || state.translationSessionCompleted) return
        val challenge = state.translationDeck.getOrNull(state.translationIndex) ?: return

        val isCorrect = TranslationChallengeGenerator.evaluateAnswer(challenge, state.translationAnswerInput)
        val nextStreak = if (isCorrect) state.translationStreak + 1 else 0
        val nextBestStreak = maxOf(state.translationBestStreak, nextStreak)
        val pointsEarned = if (isCorrect) (15 + ((nextStreak - 1).coerceAtMost(4) * 5)) else 0

        val newSessionScore = state.translationSessionScore + pointsEarned
        val newSessionCorrect = state.translationSessionCorrectCount + (if (isCorrect) 1 else 0)
        val newSessionAnswered = state.translationSessionAnsweredCount + 1

        val newGlobalScore = state.quizScore + pointsEarned
        val newGlobalAnswered = state.quizTotalAnswered + 1
        val newGlobalCorrect = if (isCorrect) state.quizTotalCorrect + 1 else state.quizTotalCorrect

        val topicKey = challenge.category.topicKey
        val existingTopic = state.topicScores[topicKey] ?: Pair(0, 0)
        val updatedTopicPair = Pair(
            existingTopic.first + pointsEarned,
            existingTopic.second + 1
        )
        val updatedTopicScores = state.topicScores.toMutableMap()
        updatedTopicScores[topicKey] = updatedTopicPair

        val topicJson = JSONObject()
        updatedTopicScores.forEach { (k, v) ->
            topicJson.put(k, JSONArray().put(v.first).put(v.second))
        }
        prefs.edit()
            .putInt("quiz_score", newGlobalScore)
            .putInt("quiz_answered", newGlobalAnswered)
            .putInt("quiz_correct", newGlobalCorrect)
            .putString("topic_scores_json", topicJson.toString())
            .apply()

        val isLast = state.translationIndex >= state.translationDeck.size - 1
        if (isLast) {
            translationTimerJob?.cancel()
        }
        val shouldRecordAttempt = isLast && !translationAttemptRecorded
        if (shouldRecordAttempt) {
            translationAttemptRecorded = true
        }

        // Keep translationSessionCompleted = false so the user sees the final breakdown
        // and taps "Finish Test" via nextTranslationChallenge().
        _uiState.update {
            it.copy(
                translationSubmitted = true,
                translationCorrect = isCorrect,
                translationStreak = nextStreak,
                translationBestStreak = nextBestStreak,
                translationSessionScore = newSessionScore,
                translationSessionCorrectCount = newSessionCorrect,
                translationSessionAnsweredCount = newSessionAnswered,
                quizScore = newGlobalScore,
                quizTotalAnswered = newGlobalAnswered,
                quizTotalCorrect = newGlobalCorrect,
                topicScores = updatedTopicScores
            )
        }

        if (currentUserId.isNotBlank() && repository != null) {
            viewModelScope.launch {
                repository.syncProgressTotals(
                    userId = currentUserId,
                    totalQuizScore = newGlobalScore,
                    totalAnswered = newGlobalAnswered,
                    completedTopics = state.completedTopics,
                    playgroundText = state.playground.textInput
                )
                repository.upsertTopicProgress(
                    userId = currentUserId,
                    topic = topicKey,
                    score = updatedTopicPair.first,
                    answered = updatedTopicPair.second
                )
                if (shouldRecordAttempt) {
                    repository.recordQuizAttempt(
                        userId = currentUserId,
                        topic = state.translationCategory.topicKey,
                        score = newSessionScore.coerceIn(0, 1000),
                        totalQuestions = newSessionAnswered.coerceIn(1, 100)
                    )
                }
            }
        }
    }

    fun nextTranslationChallenge() {
        translationBeaconJob?.cancel()
        val state = _uiState.value
        val nextIndex = state.translationIndex + 1
        if (nextIndex < state.translationDeck.size) {
            _uiState.update {
                it.copy(
                    translationIndex = nextIndex,
                    translationAnswerInput = "",
                    translationBitSwitches = List(8) { 0 },
                    translationBcdNibble0 = List(4) { 0 },
                    translationBcdNibble1 = List(4) { 0 },
                    translationSubmitted = false,
                    translationCorrect = false,
                    translationBeaconLit = false,
                    translationBeaconPlaying = false
                )
            }
        } else {
            translationTimerJob?.cancel()
            _uiState.update { it.copy(translationSessionCompleted = true) }
        }
    }

    // --- SPLIT-PANEL PLAYGROUND ACTIONS ---
    private fun buildPlaygroundFromText(base: PlaygroundState, text: String): PlaygroundState {
        val limited = text.take(16)
        val firstChar = if (limited.isNotEmpty()) limited[0] else ' '
        val dec = firstChar.code.coerceIn(0, 255)
        val bin = dec.toString(2).padStart(8, '0')
        val hex = dec.toString(16).uppercase().padStart(2, '0')
        val switches = (7 downTo 0).map { (dec shr it) and 1 }
        return base.copy(
            textInput = limited,
            decimalInput = dec.toString(),
            binaryInput = bin,
            hexInput = hex,
            activeBitSwitches = switches
        )
    }

    fun setPlaygroundInputMode(mode: String) {
        _uiState.update { it.copy(playground = it.playground.copy(inputMode = mode)) }
    }

    fun setPlaygroundTextInput(text: String) {
        val limited = text.take(16)
        prefs.edit().putString("playground_text", limited).apply()
        _uiState.update {
            it.copy(playground = buildPlaygroundFromText(it.playground, limited))
        }
    }

    fun setPlaygroundBinaryInput(binStr: String) {
        val clean = binStr.filter { it == '0' || it == '1' }.take(8)
        val dec = try { clean.toInt(2) } catch (_: Exception) { 0 }
        val hex = dec.toString(16).uppercase().padStart(2, '0')
        val ch = if (dec in 32..126) dec.toChar().toString() else " "
        val padded = clean.padStart(8, '0')
        val switches = padded.map { if (it == '1') 1 else 0 }

        _uiState.update {
            it.copy(
                playground = it.playground.copy(
                    binaryInput = clean,
                    textInput = ch,
                    decimalInput = dec.toString(),
                    hexInput = hex,
                    activeBitSwitches = switches
                )
            )
        }
    }

    fun setPlaygroundHexInput(hexStr: String) {
        val clean = hexStr.filter { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }.take(2)
        val dec = try { clean.toInt(16) } catch (_: Exception) { 0 }
        val bin = dec.toString(2).padStart(8, '0')
        val ch = if (dec in 32..126) dec.toChar().toString() else " "
        val switches = (7 downTo 0).map { (dec shr it) and 1 }

        _uiState.update {
            it.copy(
                playground = it.playground.copy(
                    hexInput = clean,
                    textInput = ch,
                    decimalInput = dec.toString(),
                    binaryInput = bin,
                    activeBitSwitches = switches
                )
            )
        }
    }

    fun setPlaygroundDecimalInput(decStr: String) {
        val clean = decStr.filter { it.isDigit() }.take(3)
        val dec = (clean.toIntOrNull() ?: 0).coerceIn(0, 255)
        val bin = dec.toString(2).padStart(8, '0')
        val hex = dec.toString(16).uppercase().padStart(2, '0')
        val ch = if (dec in 32..126) dec.toChar().toString() else " "
        val switches = (7 downTo 0).map { (dec shr it) and 1 }

        _uiState.update {
            it.copy(
                playground = it.playground.copy(
                    decimalInput = clean,
                    textInput = ch,
                    binaryInput = bin,
                    hexInput = hex,
                    activeBitSwitches = switches
                )
            )
        }
    }

    fun togglePlaygroundBit(index: Int) {
        if (index !in 0..7) return
        val currentSwitches = _uiState.value.playground.activeBitSwitches.toMutableList()
        currentSwitches[index] = if (currentSwitches[index] == 1) 0 else 1

        val dec = currentSwitches.fold(0) { acc, b -> (acc shl 1) or b }
        val bin = dec.toString(2).padStart(8, '0')
        val hex = dec.toString(16).uppercase().padStart(2, '0')
        val ch = if (dec in 32..126) dec.toChar().toString() else " "

        _uiState.update {
            it.copy(
                playground = it.playground.copy(
                    activeBitSwitches = currentSwitches,
                    binaryInput = bin,
                    decimalInput = dec.toString(),
                    hexInput = hex,
                    textInput = ch
                )
            )
        }
    }

    fun togglePlaygroundLogicA() {
        _uiState.update {
            it.copy(playground = it.playground.copy(logicGateA = !it.playground.logicGateA))
        }
    }

    fun togglePlaygroundLogicB() {
        _uiState.update {
            it.copy(playground = it.playground.copy(logicGateB = !it.playground.logicGateB))
        }
    }

    fun setPlaygroundLogicGate(gate: String) {
        _uiState.update {
            it.copy(playground = it.playground.copy(selectedLogicGate = gate))
        }
    }

    // --- ROADMAP & PROGRESS ---
    fun markTopicCompleted(topicId: String) {
        val current = _uiState.value.completedTopics
        val updated = if (current.contains(topicId) && current.size > 1) {
            current - topicId
        } else {
            current + topicId
        }
        prefs.edit().putStringSet("completed_topics", updated).apply()
        _uiState.update { it.copy(completedTopics = updated) }

        if (currentUserId.isNotBlank() && repository != null) {
            viewModelScope.launch {
                repository.syncCompletedTopics(
                    userId = currentUserId,
                    completedTopics = updated
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelCloudSync()
        asciiStepJob?.cancel()
        morseJob?.cancel()
        morseTypingJob?.cancel()
        scanJob?.cancel()
        translationTimerJob?.cancel()
        translationBeaconJob?.cancel()
    }
}
