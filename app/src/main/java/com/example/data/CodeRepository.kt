package com.example.data

object CodeRepository {

    // --- ASCII TABLE GENERATION ---
    val asciiEntries: List<AsciiEntry> by lazy {
        (0..127).map { dec ->
            val bin = dec.toString(2).padStart(8, '0')
            val hex = dec.toString(16).uppercase().padStart(2, '0')
            val (label, desc, printable) = when (dec) {
                0 -> Triple("NUL", "Null character", false)
                7 -> Triple("BEL", "Bell / Alert", false)
                8 -> Triple("BS", "Backspace", false)
                9 -> Triple("HT", "Horizontal Tab", false)
                10 -> Triple("LF", "Line Feed (newline)", false)
                13 -> Triple("CR", "Carriage Return", false)
                27 -> Triple("ESC", "Escape", false)
                32 -> Triple("SPC", "Space", true)
                in 33..126 -> Triple(dec.toChar().toString(), "Printable symbol '${dec.toChar()}'", true)
                127 -> Triple("DEL", "Delete", false)
                else -> Triple("CTRL-$dec", "Control code", false)
            }
            AsciiEntry(
                decimal = dec,
                binary = bin,
                hex = hex,
                charLabel = label,
                description = desc,
                isPrintable = printable
            )
        }
    }

    fun charToAscii(c: Char): AsciiEntry {
        val dec = c.code.coerceIn(0, 127)
        return asciiEntries[dec]
    }

    // --- BCD LOGIC ---
    data class BcdDigit(
        val digit: Char,
        val bcd4Bit: String,
        val weights: List<Int> // [8, 4, 2, 1] active bits
    )

    fun decimalToBcd(input: String): List<BcdDigit> {
        val sanitized = input.filter { it.isDigit() }
        return sanitized.map { d ->
            val valInt = d.digitToInt()
            val bits = valInt.toString(2).padStart(4, '0')
            val weights = listOf(
                if (bits[0] == '1') 8 else 0,
                if (bits[1] == '1') 4 else 0,
                if (bits[2] == '1') 2 else 0,
                if (bits[3] == '1') 1 else 0
            )
            BcdDigit(d, bits, weights)
        }
    }

    // --- MORSE CODE DICTIONARY ---
    val morseMap = mapOf(
        'A' to ".-",    'B' to "-...",  'C' to "-.-.",  'D' to "-..",
        'E' to ".",     'F' to "..-.",  'G' to "--.",   'H' to "....",
        'I' to "..",    'J' to ".---",  'K' to "-.-",   'L' to ".-..",
        'M' to "--",    'N' to "-.",    'O' to "---",   'P' to ".--.",
        'Q' to "--.-",  'R' to ".-.",   'S' to "...",   'T' to "-",
        'U' to "..-",   'V' to "...-",  'W' to ".--",   'X' to "-..-",
        'Y' to "-.--",  'Z' to "--..",
        '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--",
        '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...",
        '8' to "---..", '9' to "----.",
        ' ' to "/",     '.' to ".-.-.-",',' to "--..--", '?' to "..--.."
    )

    val reverseMorseMap = morseMap.entries.associate { (k, v) -> v to k }

    fun textToMorse(text: String): String {
        return text.uppercase().map { c ->
            morseMap[c] ?: ""
        }.filter { it.isNotEmpty() }.joinToString(" ")
    }

    fun morseToText(morse: String): String {
        if (morse.isBlank()) return ""
        val tokens = morse.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return tokens.joinToString("") { token ->
            if (token == "/") " "
            else reverseMorseMap[token]?.toString() ?: "?"
        }
    }

    // --- 8x8 MATRIX PRESETS ---
    val matrixPresets = listOf(
        MatrixPreset("Letter A", "Alphabet", listOf(
            0b00011000,
            0b00100100,
            0b01000010,
            0b01111110,
            0b01000010,
            0b01000010,
            0b01000010,
            0b00000000
        )),
        MatrixPreset("Letter B", "Alphabet", listOf(
            0b01111100,
            0b01000010,
            0b01000010,
            0b01111100,
            0b01000010,
            0b01000010,
            0b01111100,
            0b00000000
        )),
        MatrixPreset("Letter C", "Alphabet", listOf(
            0b00111100,
            0b01000010,
            0b01000000,
            0b01000000,
            0b01000000,
            0b01000010,
            0b00111100,
            0b00000000
        )),
        MatrixPreset("Number 0", "Numbers", listOf(
            0b00111100,
            0b01000010,
            0b01000110,
            0b01001010,
            0b01010010,
            0b01100010,
            0b00111100,
            0b00000000
        )),
        MatrixPreset("Number 1", "Numbers", listOf(
            0b00011000,
            0b00111000,
            0b00011000,
            0b00011000,
            0b00011000,
            0b00011000,
            0b01111110,
            0b00000000
        )),
        MatrixPreset("Heart", "Symbols", listOf(
            0b00000000,
            0b01100110,
            0b11111111,
            0b11111111,
            0b01111110,
            0b00111100,
            0b00011000,
            0b00000000
        )),
        MatrixPreset("Smile", "Symbols", listOf(
            0b00111100,
            0b01000010,
            0b10100101,
            0b10000001,
            0b10100101,
            0b10011001,
            0b01000010,
            0b00111100
        )),
        MatrixPreset("Arrow", "Symbols", listOf(
            0b00011000,
            0b00111100,
            0b01111110,
            0b00011000,
            0b00011000,
            0b00011000,
            0b00011000,
            0b00000000
        )),
        MatrixPreset("Alien", "Symbols", listOf(
            0b00100100,
            0b00011000,
            0b01111110,
            0b11011011,
            0b11111111,
            0b01011010,
            0b10000001,
            0b01000010
        )),
        MatrixPreset("Checkmark", "Symbols", listOf(
            0b00000000,
            0b00000001,
            0b00000011,
            0b00000110,
            0b10001100,
            0b11011000,
            0b01110000,
            0b00100000
        ))
    )

    // --- 16x16 HIGH-DENSITY MATRIX PRESETS ---
    val matrixPresets16x16 = listOf(
        MatrixPreset("Space Invader", "Arcade", listOf(
            0b0000001111000000,
            0b0000011111100000,
            0b0000111111110000,
            0b0001101111011000,
            0b0001111111111000,
            0b0000010110100000,
            0b0000100000010000,
            0b0001010000101000,
            0b0011011001101100,
            0b0111011111101110,
            0b0111011111101110,
            0b0101000000001010,
            0b0000110000110000,
            0b0001100000011000,
            0b0011000000001100,
            0b0000000000000000
        ), size = 16),
        MatrixPreset("Big Heart", "Symbols", listOf(
            0b0000000000000000,
            0b0001110000111000,
            0b0011111001111100,
            0b0111111111111110,
            0b1111111111111111,
            0b1111111111111111,
            0b1111111111111111,
            0b0111111111111110,
            0b0011111111111100,
            0b0001111111111000,
            0b0000111111110000,
            0b0000011111100000,
            0b0000001111000000,
            0b0000000110000000,
            0b0000000000000000,
            0b0000000000000000
        ), size = 16),
        MatrixPreset("Retro Smiley", "Icons", listOf(
            0b0000011111100000,
            0b0001100000011000,
            0b0010000000000100,
            0b0100000000000010,
            0b1000110000110001,
            0b1000110000110001,
            0b1000000000000001,
            0b1000000000000001,
            0b1001000000001001,
            0b1000100000010001,
            0b0100011111100010,
            0b0010000000000100,
            0b0001100000011000,
            0b0000011111100000,
            0b0000000000000000,
            0b0000000000000000
        ), size = 16),
        MatrixPreset("Diamond Gem", "Shapes", listOf(
            0b0000000110000000,
            0b0000001111000000,
            0b0000011111100000,
            0b0000111111110000,
            0b0001111111111000,
            0b0011111111111100,
            0b0111111111111110,
            0b1111111111111111,
            0b1111111111111111,
            0b0111111111111110,
            0b0011111111111100,
            0b0001111111111000,
            0b0000111111110000,
            0b0000011111100000,
            0b0000001111000000,
            0b0000000110000000
        ), size = 16),
        MatrixPreset("Music Note", "Icons", listOf(
            0b0000001111111100,
            0b0000001111111100,
            0b0000001100001100,
            0b0000001100001100,
            0b0000001100001100,
            0b0000001100001100,
            0b0000001100001100,
            0b0000001100001100,
            0b0000001100001100,
            0b0001111100001100,
            0b0011111100111110,
            0b0011111101111110,
            0b0001111000111110,
            0b0000000000011110,
            0b0000000000000000,
            0b0000000000000000
        ), size = 16),
        MatrixPreset("Royal Crown", "Symbols", listOf(
            0b0000000000000000,
            0b0100000110000010,
            0b0110001111000110,
            0b0110001111000110,
            0b0111011111101110,
            0b0111111111111110,
            0b0011111111111100,
            0b0011111111111100,
            0b0011111111111100,
            0b0011010110101100,
            0b0011010110101100,
            0b0011111111111100,
            0b0011111111111100,
            0b0000000000000000,
            0b0000000000000000,
            0b0000000000000000
        ), size = 16),
        MatrixPreset("Super Star", "Shapes", listOf(
            0b0000000110000000,
            0b0000000110000000,
            0b0000001111000000,
            0b0000001111000000,
            0b1111111111111111,
            0b0111111111111110,
            0b0011111111111100,
            0b0001111111111000,
            0b0000111111110000,
            0b0001111111111000,
            0b0011110000111100,
            0b0111100000011110,
            0b0111000000001110,
            0b1110000000000111,
            0b1100000000000011,
            0b0000000000000000
        ), size = 16)
    )

    fun getMatrixPresets(size: Int): List<MatrixPreset> {
        return if (size == 16) matrixPresets16x16 else matrixPresets
    }

    // --- MODULE TOPICS ---
    val quizTopics = listOf("ALL", "ASCII", "BCD", "Morse Code", "Binary Numbers", "Matrix Display", "Digital Logic")

    // --- COMPREHENSIVE QUIZZES WITH ALL QUESTION TYPES ---
    val quizQuestions = listOf(
        // === ASCII MODULE ===
        QuizQuestion(
            id = "ascii_mc_1",
            topic = "ASCII",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "What is the 7-bit ASCII decimal value for the uppercase letter 'A'?",
            codeSnippet = "Char 'A' -> Decimal ?",
            options = listOf("65", "97", "48", "32"),
            correctIndex = 0,
            explanation = "Uppercase 'A' is 65 in ASCII. Lowercase 'a' is 97 (65 + 32). In binary, 'A' is 01000001."
        ),
        QuizQuestion(
            id = "ascii_tf_1",
            topic = "ASCII",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: Standard ASCII uses 7 bits, allowing it to define exactly 128 unique character codes (0 through 127).",
            options = listOf("True", "False"),
            correctIndex = 0,
            explanation = "True! Standard ASCII is a 7-bit character set with 2^7 = 128 code points. Extended ASCII later utilized the 8th bit for 256 characters."
        ),
        QuizQuestion(
            id = "ascii_fib_1",
            topic = "ASCII",
            questionType = QuestionType.FILL_IN_BLANK,
            question = "Convert ASCII decimal code 66 into its corresponding uppercase character:",
            codeSnippet = "Decimal 66 -> Char ?",
            acceptedAnswers = listOf("B", "'B'"),
            explanation = "Since 'A' is 65, the next sequential character 'B' has the decimal value 66 (binary 01000010, hex 0x42)."
        ),
        QuizQuestion(
            id = "ascii_mc_2",
            topic = "ASCII",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "In binary, ASCII 'A' is 01000001. Flipping the 6th bit (bit weight 32) turns it into:",
            codeSnippet = "01000001 (65) + 00100000 (32) = 01100001 (?)",
            options = listOf("Lowercase 'a'", "Uppercase 'B'", "Digit '0'", "Space"),
            correctIndex = 0,
            explanation = "In ASCII, the difference between uppercase and lowercase letters is exactly 32 (bit 5 in 0-indexed representation). 65 ('A') + 32 = 97 ('a')."
        ),

        // === BCD MODULE ===
        QuizQuestion(
            id = "bcd_mc_1",
            topic = "BCD",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "How is the decimal number 25 represented in 8421 Binary-Coded Decimal (BCD)?",
            codeSnippet = "Decimal 25 -> 2 | 5 -> ?",
            options = listOf("0010 0101", "0001 1001", "11001", "0010 1010"),
            correctIndex = 0,
            explanation = "In BCD, each decimal digit is encoded independently into 4 bits: '2' is 0010 and '5' is 0101, yielding '0010 0101'."
        ),
        QuizQuestion(
            id = "bcd_fib_1",
            topic = "BCD",
            questionType = QuestionType.FILL_IN_BLANK,
            question = "Enter the 4-bit BCD nibble for the single decimal digit 9:",
            codeSnippet = "Decimal 9 -> 4-bit BCD (8421)?",
            acceptedAnswers = listOf("1001"),
            explanation = "Using weights 8-4-2-1: 8 + 0 + 0 + 1 = 9. Therefore, 9 in BCD is 1001."
        ),
        QuizQuestion(
            id = "bcd_tf_1",
            topic = "BCD",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: In 8421 BCD, the binary sequence 1010 is considered a valid decimal digit representation.",
            options = listOf("True", "False"),
            correctIndex = 1, // False
            explanation = "False! BCD only allows 4-bit values from 0000 (0) to 1001 (9). Values 1010 (10) through 1111 (15) are invalid states in BCD."
        ),
        QuizQuestion(
            id = "bcd_mc_2",
            topic = "BCD",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "Why do financial systems and electronic digital clocks frequently use BCD instead of pure binary?",
            options = listOf(
                "To eliminate decimal rounding errors and simplify driving 7-segment displays",
                "Because BCD takes up 50% less memory than binary",
                "Because BCD works faster in modern CPU ALU registers",
                "Because BCD can store negative numbers without a sign bit"
            ),
            correctIndex = 0,
            explanation = "BCD maps directly to human base-10 digits, eliminating base-2 floating-point rounding artifacts and making it straightforward to drive 7-segment digital displays."
        ),

        // === MORSE CODE MODULE ===
        QuizQuestion(
            id = "morse_mc_1",
            topic = "Morse Code",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "What international distress signal is represented by: '... --- ...'?",
            codeSnippet = "... --- ...",
            options = listOf("SOS", "MAYDAY", "HELP", "STOP"),
            correctIndex = 0,
            explanation = "'...' is S, '---' is O, and '...' is S. Together, '... --- ...' spells the universal SOS distress call."
        ),
        QuizQuestion(
            id = "morse_fib_1",
            topic = "Morse Code",
            questionType = QuestionType.FILL_IN_BLANK,
            question = "Decode the following Morse code sequence into English letters: '.- .--. .--.'",
            codeSnippet = ".- (A)  .--. (P)  .--. (P)",
            acceptedAnswers = listOf("APP"),
            explanation = ".- is 'A', and .--. is 'P'. Repeating gives APP!"
        ),
        QuizQuestion(
            id = "morse_tf_1",
            topic = "Morse Code",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: In Morse code, the duration of a standard Dash (-) is equal to three Dots (.).",
            options = listOf("True", "False"),
            correctIndex = 0, // True
            explanation = "True! Standard Morse timing specifies: 1 Dash = 3 Dot units. Space between elements = 1 dot, space between characters = 3 dots, space between words = 7 dots."
        ),
        QuizQuestion(
            id = "morse_mc_2",
            topic = "Morse Code",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "Why is the letter 'E' represented by just a single dot (.) in Morse code?",
            options = listOf(
                "Because 'E' is the most frequently occurring letter in the English language",
                "It was selected randomly by Samuel Morse",
                "Because 'E' corresponds to binary 1",
                "To distinguish it from punctuation marks"
            ),
            correctIndex = 0,
            explanation = "Morse code was an early form of data compression / variable-length entropy coding: frequent letters (like 'E' and 'T') were given the shortest codes."
        ),

        // === BINARY NUMBERS MODULE ===
        QuizQuestion(
            id = "binary_fib_1",
            topic = "Binary Numbers",
            questionType = QuestionType.FILL_IN_BLANK,
            question = "Convert the decimal number 13 into an 8-bit binary representation:",
            codeSnippet = "Decimal 13 = 8 + 4 + 1 -> 8-bit Binary?",
            acceptedAnswers = listOf("00001101", "1101"),
            explanation = "13 in powers of 2 is: 8 + 4 + 1. In 8 bits, that is 00001101."
        ),
        QuizQuestion(
            id = "binary_mc_1",
            topic = "Binary Numbers",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "What is the decimal equivalent of the 8-bit binary number 01000101?",
            codeSnippet = "0*128 + 1*64 + 0*32 + 0*16 + 0*8 + 1*4 + 0*2 + 1*1",
            options = listOf("69", "65", "73", "137"),
            correctIndex = 0,
            explanation = "64 + 4 + 1 = 69. In ASCII, decimal 69 corresponds to the uppercase character 'E'."
        ),
        QuizQuestion(
            id = "binary_tf_1",
            topic = "Binary Numbers",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: Shifting an unsigned binary number to the left by 1 bit position (<< 1) effectively multiplies its value by 2.",
            options = listOf("True", "False"),
            correctIndex = 0, // True
            explanation = "True! Just like adding a zero at the end of a base-10 number multiplies it by 10, left-shifting binary by one place doubles it (multiplies by 2)."
        ),
        QuizQuestion(
            id = "binary_mc_2",
            topic = "Binary Numbers",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "What is the Hexadecimal representation of binary byte 11111111 (Decimal 255)?",
            options = listOf("0xFF", "0xFE", "0xAA", "0x100"),
            correctIndex = 0,
            explanation = "1111 in binary is 15 (hex 'F'). Thus 1111 1111 is 0xFF."
        ),

        // === MATRIX DISPLAY MODULE ===
        QuizQuestion(
            id = "matrix_pat_1",
            topic = "Matrix Display",
            questionType = QuestionType.PATTERN_IDENTIFICATION,
            question = "Identify which visual symbol or character is formed by this 8x8 LED matrix pattern:",
            matrixPatternRows = listOf(
                0b00000000,
                0b01100110,
                0b11111111,
                0b11111111,
                0b01111110,
                0b00111100,
                0b00011000,
                0b00000000
            ),
            options = listOf("Heart", "Letter A", "Arrow", "Checkmark"),
            correctIndex = 0,
            explanation = "The two rounded upper lobes and tapering lower tip form a classic 8x8 pixel Heart symbol!"
        ),
        QuizQuestion(
            id = "matrix_pat_2",
            topic = "Matrix Display",
            questionType = QuestionType.PATTERN_IDENTIFICATION,
            question = "Examine the glowing rows in this LED matrix. What direction does this arrow glyph point?",
            matrixPatternRows = listOf(
                0b00011000,
                0b00111100,
                0b01111110,
                0b00011000,
                0b00011000,
                0b00011000,
                0b00011000,
                0b00000000
            ),
            options = listOf("Arrow Pointing Up", "Arrow Pointing Down", "Letter T", "Smiley Face"),
            correctIndex = 0,
            explanation = "The wide arrowhead at rows 1-2 with a vertical stem down the center forms an Upward Arrow glyph."
        ),
        QuizQuestion(
            id = "matrix_mc_1",
            topic = "Matrix Display",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "An 8x8 LED matrix row with binary pattern 10000001 has which LEDs lit?",
            codeSnippet = "Row = 10000001 (0x81)",
            options = listOf("Only the first and last LEDs", "All 8 LEDs", "The middle two LEDs", "No LEDs"),
            correctIndex = 0,
            explanation = "Binary 1 represents an illuminated LED; 0 represents an off LED. 10000001 has bit 7 and bit 0 set, lighting the edges."
        ),
        QuizQuestion(
            id = "matrix_tf_1",
            topic = "Matrix Display",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: In matrix multiplexing, all 64 LEDs are powered on continuously at the exact same instant.",
            options = listOf("True", "False"),
            correctIndex = 1, // False
            explanation = "False! In multiplexing displays, rows (or columns) are energized one at a time sequentially. The human eye blends them together due to Persistence of Vision (POV)."
        ),

        // === DIGITAL LOGIC BASICS ===
        QuizQuestion(
            id = "logic_mc_1",
            topic = "Digital Logic",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "Which basic logic gate produces an output of '1' ONLY when BOTH inputs are '1'?",
            codeSnippet = "A=1, B=1 -> Q=1 | A=1, B=0 -> Q=0",
            options = listOf("AND Gate", "OR Gate", "XOR Gate", "NOT Gate"),
            correctIndex = 0,
            explanation = "An AND gate requires all of its inputs to be High (1) to produce a High output. If any input is Low (0), the output is 0."
        ),
        QuizQuestion(
            id = "logic_tf_1",
            topic = "Digital Logic",
            questionType = QuestionType.TRUE_FALSE,
            question = "True or False: An XOR (Exclusive OR) gate outputs '1' when its two inputs are different (one 0 and one 1).",
            codeSnippet = "0 XOR 1 = 1 | 1 XOR 1 = 0",
            options = listOf("True", "False"),
            correctIndex = 0, // True
            explanation = "True! An XOR gate produces a 1 if and only if exactly one input is 1. If both are 1 or both are 0, it outputs 0. It is the core of binary half-adders."
        ),
        QuizQuestion(
            id = "logic_fib_1",
            topic = "Digital Logic",
            questionType = QuestionType.FILL_IN_BLANK,
            question = "Evaluate the logic expression: NOT (1 AND 0). Enter 0 or 1:",
            codeSnippet = "Q = NOT (1 AND 0) = ?",
            acceptedAnswers = listOf("1"),
            explanation = "1 AND 0 evaluates to 0. Inverting 0 with NOT produces 1 (NAND logic)!"
        ),
        QuizQuestion(
            id = "logic_mc_2",
            topic = "Digital Logic",
            questionType = QuestionType.MULTIPLE_CHOICE,
            question = "Why are NAND and NOR gates called 'universal gates' in computer engineering?",
            options = listOf(
                "Any other digital logic gate (AND, OR, NOT, XOR) can be constructed using solely NAND or NOR gates",
                "They operate at universal AC and DC voltage levels",
                "They are the only gates compatible with quantum computers",
                "They do not require transistors to fabricate"
            ),
            correctIndex = 0,
            explanation = "NAND and NOR gates are functionally complete: any boolean logic function or computer processor can theoretically be built using only NAND (or only NOR) gates."
        )
    )

    // --- ROADMAP STEPS ---
    val roadmapSteps = listOf(
        RoadmapItem(
            id = "step1",
            stepNumber = 1,
            title = "Number Systems",
            subtitle = "Positional notation & Base-2 foundation",
            description = "Explore how positional numeral systems work (Base 10, Base 2, Base 16) and why digital electronics rely on switches that have only two stable states: 0 (Low) and 1 (High).",
            keyConcepts = listOf("Base-10 vs Base-2", "Bit Weights (2^n)", "Byte = 8 bits", "Nibble = 4 bits"),
            targetScreen = LabScreen.BINARY
        ),
        RoadmapItem(
            id = "step2",
            stepNumber = 2,
            title = "Binary Numbers & Arithmetic",
            subtitle = "Switch logic & Bitwise representation",
            description = "Learn to toggle individual bits, compute binary sums, convert between Hexadecimal, Octal and Decimal, and see how memory represents integers.",
            keyConcepts = listOf("Bitwise switches", "Hexadecimal shorthand", "Two's complement", "Overflow"),
            targetScreen = LabScreen.BINARY
        ),
        RoadmapItem(
            id = "step3",
            stepNumber = 3,
            title = "ASCII Character Encoding",
            subtitle = "Mapping human symbols to digital bytes",
            description = "Discover the American Standard Code for Information Interchange (ASCII). See how letters, numbers, and teleprinter control codes are assigned unique 7-bit numbers.",
            keyConcepts = listOf("Control Codes", "Printable ASCII", "Uppercase to Lowercase (+32)", "Character tables"),
            targetScreen = LabScreen.ASCII
        ),
        RoadmapItem(
            id = "step4",
            stepNumber = 4,
            title = "BCD (Binary-Coded Decimal)",
            subtitle = "Digit-by-digit decimal storage",
            description = "Understand why early computers, calculators, digital wristwatches, and seven-segment displays use 4 bits per decimal digit to avoid binary rounding artifacts.",
            keyConcepts = listOf("8421 Weights", "Packed vs Unpacked BCD", "Invalid states (10..15)", "BCD vs Binary"),
            targetScreen = LabScreen.BCD
        ),
        RoadmapItem(
            id = "step5",
            stepNumber = 5,
            title = "Matrix Displays & Multiplexing",
            subtitle = "2D bit arrays & Persistence of Vision",
            description = "Examine how 2D graphical characters and glyphs are rendered on 8x8 LED displays by scanning rows sequentially faster than the human eye can notice.",
            keyConcepts = listOf("Row scanning", "Multiplexing", "Row byte vectors", "Bitmaps & Glyphs"),
            targetScreen = LabScreen.MATRIX
        ),
        RoadmapItem(
            id = "step6",
            stepNumber = 6,
            title = "Morse Code & Digital Transmission",
            subtitle = "Serial pulse-width modulation over wire and radio",
            description = "Trace the roots of digital communication back to Samuel Morse. Learn how variable-length dots and dashes pioneered serial data transmission.",
            keyConcepts = listOf("Dots & Dashes", "Information entropy", "Serial transmission", "Carrier wave modulation"),
            targetScreen = LabScreen.MORSE
        ),
        RoadmapItem(
            id = "step7",
            stepNumber = 7,
            title = "Digital Logic Gates",
            subtitle = "Boolean logic, Truth tables & Universal gates",
            description = "Learn the electronic building blocks that compute binary values: AND, OR, NOT, XOR, and NAND gates forming ALUs and flip-flop registers.",
            keyConcepts = listOf("Truth tables", "NAND universality", "Half-adder", "Boolean algebra"),
            targetScreen = LabScreen.PLAYGROUND
        ),
        RoadmapItem(
            id = "step8",
            stepNumber = 8,
            title = "Digital Communication & Signals",
            subtitle = "Baud rate, parity bits, and packet protocols",
            description = "Synthesize all concepts: from physical high/low voltages to framing bits, parity error detection, packetization, and the modern internet protocol stack.",
            keyConcepts = listOf("Baud rate", "Parity checking", "Start/Stop framing", "Digital packets"),
            targetScreen = LabScreen.PLAYGROUND
        )
    )
}
