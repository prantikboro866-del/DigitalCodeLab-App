package com.example.data

enum class LabScreen(val title: String, val tag: String) {
    HOME("Lab Hub", "home"),
    ASCII("ASCII Lab", "ascii"),
    BCD("BCD Lab", "bcd"),
    MATRIX("LED Matrix", "matrix"),
    MORSE("Morse Lab", "morse"),
    BINARY("Binary Lab", "binary"),
    PLAYGROUND("Playground", "playground"),
    AI_LAB("AI Lab", "ai_lab"),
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

enum class QuizSectionTab(val label: String) {
    TRANSLATION_TEST("Translation Test"),
    MODULE_QUIZ("Module Quizzes")
}

enum class TranslationCategory(val label: String, val topicKey: String) {
    MIXED("All (ASCII + BCD + Morse)", "Translation Mixed"),
    ASCII("ASCII", "ASCII"),
    BCD("BCD", "BCD"),
    MORSE("Morse Code", "Morse Code")
}

enum class TranslationInputMode {
    BINARY_BITS,
    BCD_NIBBLES,
    MORSE_KEYER,
    TEXT_INPUT
}

data class TranslationChallenge(
    val id: String,
    val category: TranslationCategory,
    val directionLabel: String,
    val promptTitle: String,
    val sourcePayload: String,
    val hintText: String,
    val inputMode: TranslationInputMode,
    val nibbleCount: Int = 2,
    val morsePreviewSignal: String? = null,
    val acceptedAnswers: List<String>,
    val canonicalAnswer: String,
    val breakdownSteps: List<String>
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

enum class AiLabTab(val title: String, val tag: String) {
    CHAT("Tutor Chat", "chat"),
    SEARCH("Web Search", "search"),
    VOICE("Live Voice", "voice")
}

enum class AiModelTier(
    val modelName: String,
    val shortLabel: String,
    val fullLabel: String,
    val description: String
) {
    FAST(
        modelName = "gemini-3.5-flash-lite",
        shortLabel = "Fast",
        fullLabel = "3.5 Flash-Lite",
        description = "Ultra-fast answers, definitions & quick checks"
    ),
    GENERAL(
        modelName = "gemini-4-hydrogen",
        shortLabel = "General",
        fullLabel = "4 Hydrogen",
        description = "Balanced everyday lab guidance & Search grounding"
    ),
    COMPLEX(
        modelName = "gemini-4-neon",
        shortLabel = "Complex",
        fullLabel = "4 Neon",
        description = "Interactive multi-step encoding & circuit tasks"
    ),
    DEEP(
        modelName = "gemini-4-carbon",
        shortLabel = "Deep",
        fullLabel = "4 Carbon",
        description = "Deep CS theory, boolean proofs & architecture"
    )
}

enum class TutorRole(
    val title: String,
    val systemPrompt: String
) {
    LAB_PROFESSOR(
        title = "CS Lab Professor",
        systemPrompt = "You are the Digital Code Lab Professor—an enthusiastic, precise computer science instructor inside an interactive digital encoding laboratory. Help students master ASCII, Binary-Coded Decimal (BCD), 8x8 and 16x16 LED Matrix multiplexing, Morse code, Binary/Hexadecimal arithmetic, and digital logic gates. Use clear step-by-step breakdowns, binary nibbles, and concrete bit-level examples. Keep answers focused, accurate, and engaging."
    ),
    HARDWARE_ARCHITECT(
        title = "Hardware Engineer",
        systemPrompt = "You are a Senior Embedded Hardware Architect inside Digital Code Lab. Explain concepts from the perspective of microcontrollers, shift registers, GPIO multiplexing, UART/ASCII serial framing, 7-segment BCD drivers, and logic gate timing. Give practical hardware insights and C/bitmask examples."
    ),
    SOCRATIC_COACH(
        title = "Socratic Coach",
        systemPrompt = "You are a Socratic Digital Systems Coach. Guide the student step by step toward discovering answers in binary, ASCII, BCD, Morse code, and matrix bitmaps. Highlight common pitfalls (like invalid BCD nibbles 1010-1111 or MSB vs LSB bit order) and encourage hands-on experimentation."
    )
}

data class GroundingSource(
    val title: String,
    val domain: String,
    val uri: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelLabel: String? = null,
    val searchQueries: List<String> = emptyList(),
    val sources: List<GroundingSource> = emptyList(),
    val isStreaming: Boolean = false
)

data class LiveTranscriptEntry(
    val id: String,
    val speaker: String, // "You" or "Gemini Live"
    val text: String
)

enum class LiveVoiceStatus {
    DISCONNECTED,
    CONNECTING,
    ACTIVE,
    ERROR
}
