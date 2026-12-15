package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CodeRepository
import com.example.data.LabScreen
import com.example.data.MatrixPreset
import com.example.data.QuestionType
import com.example.data.QuizQuestion
import com.example.ui.components.AudioToneGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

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
    val quizCurrentSessionScore: Int = 0,
    val quizCurrentSessionTotal: Int = 0,
    val quizSessionCompleted: Boolean = false,
    val topicScores: Map<String, Pair<Int, Int>> = emptyMap(), // topic -> Pair(score, total)

    // Split-Panel Playground State
    val playground: PlaygroundState = PlaygroundState(),

    // Progress & Roadmap
    val completedTopics: Set<String> = setOf("step1"),
    val recentTopics: List<String> = listOf("ASCII Code", "Binary Number Lab")
)

class LabViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("digital_code_lab_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(LabUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    private var morseJob: Job? = null
    private var scanJob: Job? = null

    init {
        // Load initial preset into matrix: Space Invader 16x16
        val initialPreset = CodeRepository.matrixPresets16x16.firstOrNull() ?: CodeRepository.matrixPresets[0]
        loadMatrixPreset(initialPreset)

        // Load saved preferences from local storage
        val savedDark = prefs.getBoolean("is_dark_theme", true)
        val savedSound = prefs.getBoolean("sound_enabled", true)
        val savedScore = prefs.getInt("quiz_score", 0)
        val savedAnswered = prefs.getInt("quiz_answered", 0)
        val savedTopics = prefs.getStringSet("completed_topics", setOf("step1")) ?: setOf("step1")
        val savedPlaygroundText = prefs.getString("playground_text", "A") ?: "A"

        // Load saved topic scores
        val topicScoresJson = prefs.getString("topic_scores_json", "{}") ?: "{}"
        val loadedTopicScores = mutableMapOf<String, Pair<Int, Int>>()
        try {
            val json = JSONObject(topicScoresJson)
            json.keys().forEach { key ->
                val arr = json.getJSONArray(key)
                loadedTopicScores[key] = Pair(arr.getInt(0), arr.getInt(1))
            }
        } catch (e: Exception) {
            // fallback
        }

        _uiState.update {
            it.copy(
                isDarkTheme = savedDark,
                soundEnabled = savedSound,
                quizScore = savedScore,
                quizTotalAnswered = savedAnswered,
                completedTopics = savedTopics,
                topicScores = loadedTopicScores,
                playground = it.playground.copy(textInput = savedPlaygroundText)
            )
        }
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
        viewModelScope.launch {
            for (step in 1..4) {
                delay(300)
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
    fun setMorseTextInput(text: String) {
        _uiState.update { it.copy(morseTextInput = text.take(24)) }
    }

    fun addMorseSymbol(symbol: String) {
        _uiState.update { it.copy(morsePaddleInput = it.morsePaddleInput + symbol) }
    }

    fun clearMorsePaddle() {
        _uiState.update { it.copy(morsePaddleInput = "") }
    }

    fun playMorseTransmission() {
        val morseCode = CodeRepository.textToMorse(_uiState.value.morseTextInput)
        if (morseCode.isEmpty()) return

        morseJob?.cancel()
        morseJob = viewModelScope.launch {
            _uiState.update { it.copy(isMorsePlaying = true) }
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
            _uiState.update { it.copy(isMorsePlaying = false, morseBeaconActive = false, morseSignalType = "") }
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
        val newSessionScore = if (isCorrect) state.quizCurrentSessionScore + 10 else state.quizCurrentSessionScore
        val newSessionTotal = state.quizCurrentSessionTotal + 1

        // Update topic score record
        val topic = currentQ.topic
        val currentTopicRecord = state.topicScores[topic] ?: Pair(0, 0)
        val updatedTopicScores = state.topicScores.toMutableMap()
        updatedTopicScores[topic] = Pair(
            currentTopicRecord.first + (if (isCorrect) 10 else 0),
            currentTopicRecord.second + 1
        )

        // Save to SharedPreferences (local storage)
        val topicJson = JSONObject()
        updatedTopicScores.forEach { (k, v) ->
            topicJson.put(k, JSONArray().put(v.first).put(v.second))
        }

        prefs.edit()
            .putInt("quiz_score", newGlobalScore)
            .putInt("quiz_answered", newGlobalAnswered)
            .putString("topic_scores_json", topicJson.toString())
            .apply()

        val isLastQuestion = state.currentQuizIndex >= questions.size - 1

        _uiState.update {
            it.copy(
                quizSubmitted = true,
                quizCorrect = isCorrect,
                quizScore = newGlobalScore,
                quizTotalAnswered = newGlobalAnswered,
                quizCurrentSessionScore = newSessionScore,
                quizCurrentSessionTotal = newSessionTotal,
                quizSessionCompleted = isLastQuestion,
                topicScores = updatedTopicScores
            )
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
            // Completed current session
            _uiState.update { it.copy(quizSessionCompleted = true) }
        }
    }

    fun restartQuizSession() {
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

    // --- SPLIT-PANEL PLAYGROUND ACTIONS ---
    fun setPlaygroundInputMode(mode: String) {
        _uiState.update { it.copy(playground = it.playground.copy(inputMode = mode)) }
    }

    fun setPlaygroundTextInput(text: String) {
        val limited = text.take(16)
        prefs.edit().putString("playground_text", limited).apply()

        val firstChar = if (limited.isNotEmpty()) limited[0] else ' '
        val dec = firstChar.code.coerceIn(0, 255)
        val bin = dec.toString(2).padStart(8, '0')
        val hex = dec.toString(16).uppercase().padStart(2, '0')
        val switches = (7 downTo 0).map { (dec shr it) and 1 }

        _uiState.update {
            it.copy(
                playground = it.playground.copy(
                    textInput = limited,
                    decimalInput = dec.toString(),
                    binaryInput = bin,
                    hexInput = hex,
                    activeBitSwitches = switches
                )
            )
        }
    }

    fun setPlaygroundBinaryInput(binStr: String) {
        val clean = binStr.filter { it == '0' || it == '1' }.take(8)
        val dec = try { clean.toInt(2) } catch (e: Exception) { 0 }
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
        val dec = try { clean.toInt(16) } catch (e: Exception) { 0 }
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
        _uiState.update {
            val updated = it.completedTopics + topicId
            prefs.edit().putStringSet("completed_topics", updated).apply()
            it.copy(completedTopics = updated)
        }
    }
}
