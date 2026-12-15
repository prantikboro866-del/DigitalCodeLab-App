package com.example.data

enum class LabScreen(val title: String, val tag: String) {
    HOME("Lab Hub", "home"),
    ASCII("ASCII Lab", "ascii"),
    BCD("BCD Lab", "bcd"),
    MATRIX("LED Matrix", "matrix"),
    MORSE("Morse Lab", "morse"),
    BINARY("Binary Lab", "binary"),
    PLAYGROUND("Playground", "playground"),
    QUIZ("Quiz System", "quiz"),
    ROADMAP("Roadmap", "roadmap")
}

data class AsciiEntry(
    val decimal: Int,
    val binary: String,
    val hex: String,
    val charLabel: String,
    val description: String,
    val isPrintable: Boolean
)

data class MatrixPreset(
    val name: String,
    val category: String,
    val rows: List<Int>, // integers: for 8x8 (8 bits: 0..255), for 16x16 (16 bits: 0..65535)
    val size: Int = 8
)

data class MorseChar(
    val char: Char,
    val morse: String
)

enum class QuestionType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    FILL_IN_BLANK,
    PATTERN_IDENTIFICATION
}

data class QuizQuestion(
    val id: String,
    val topic: String, // "ASCII", "BCD", "Matrix", "Morse", "Binary", "Digital Logic"
    val questionType: QuestionType = QuestionType.MULTIPLE_CHOICE,
    val question: String,
    val codeSnippet: String? = null,
    val options: List<String> = emptyList(), // For MULTIPLE_CHOICE and TRUE_FALSE
    val correctIndex: Int = 0,               // For MULTIPLE_CHOICE and TRUE_FALSE
    val acceptedAnswers: List<String> = emptyList(), // For FILL_IN_BLANK (case-insensitive matches)
    val matrixPatternRows: List<Int>? = null, // For PATTERN_IDENTIFICATION (8 rows)
    val explanation: String
)

data class ModuleQuizResult(
    val topic: String,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis()
)

data class RoadmapItem(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val keyConcepts: List<String>,
    val targetScreen: LabScreen
)
