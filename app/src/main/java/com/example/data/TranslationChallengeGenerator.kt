package com.example.data

import kotlin.random.Random

object TranslationChallengeGenerator {

    private val asciiTargetChars = (('A'..'Z') + ('0'..'9')).toList()
    private val morseWords = listOf(
        "SOS", "BIT", "CPU", "RAM", "HEX", "LED", "OK", "HI", "GO", "IO", "LAB", "BIN", "ARC", "NET"
    )

    fun generateDeck(
        category: TranslationCategory,
        count: Int = 6,
        seed: Int? = null
    ): List<TranslationChallenge> {
        val rng = if (seed != null) Random(seed) else Random.Default
        val categories = when (category) {
            TranslationCategory.MIXED -> listOf(
                TranslationCategory.ASCII,
                TranslationCategory.BCD,
                TranslationCategory.MORSE
            )
            else -> listOf(category)
        }

        val challenges = mutableListOf<TranslationChallenge>()
        repeat(count) { idx ->
            val cat = categories[idx % categories.size]
            val variant = idx / categories.size
            val challenge = when (cat) {
                TranslationCategory.ASCII -> buildAsciiChallenge(idx, variant, rng)
                TranslationCategory.BCD -> buildBcdChallenge(idx, variant, rng)
                TranslationCategory.MORSE -> buildMorseChallenge(idx, variant, rng)
                TranslationCategory.MIXED -> buildAsciiChallenge(idx, variant, rng)
            }
            challenges.add(challenge)
        }
        return challenges.shuffled(rng)
    }

    private fun buildAsciiChallenge(
        index: Int,
        variant: Int,
        rng: Random
    ): TranslationChallenge {
        val ch = asciiTargetChars[rng.nextInt(asciiTargetChars.size)]
        val entry = CodeRepository.charToAscii(ch)
        val dec = entry.decimal
        val bin = entry.binary
        val hex = entry.hex

        val bitTerms = (7 downTo 0).mapNotNull { bit ->
            val weight = 1 shl bit
            if ((dec and weight) != 0) weight.toString() else null
        }.joinToString(" + ")

        return when (variant % 3) {
            0 -> TranslationChallenge(
                id = "ascii_bin_${index}_${ch.code}",
                category = TranslationCategory.ASCII,
                directionLabel = "CHAR -> 8-BIT ASCII",
                promptTitle = "Toggle the 8-bit switches (or enter binary) to encode character '$ch':",
                sourcePayload = "'$ch'",
                hintText = "Hint: '0' = 48 (00110000), 'A' = 65 (01000001)",
                inputMode = TranslationInputMode.BINARY_BITS,
                acceptedAnswers = listOf(bin),
                canonicalAnswer = bin,
                breakdownSteps = listOf(
                    "Character '$ch' maps to ASCII decimal $dec",
                    "Decompose $dec into powers of 2: $bitTerms",
                    "8-bit binary representation: $bin (Hex: 0x$hex)"
                )
            )

            1 -> TranslationChallenge(
                id = "ascii_decode_${index}_${ch.code}",
                category = TranslationCategory.ASCII,
                directionLabel = "BINARY -> CHAR",
                promptTitle = "Decode this 8-bit ASCII byte into its character:",
                sourcePayload = bin,
                hintText = "Sum the active 1-bits (128..1), then convert decimal to ASCII.",
                inputMode = TranslationInputMode.TEXT_INPUT,
                acceptedAnswers = listOf(ch.toString(), "'$ch'"),
                canonicalAnswer = ch.toString(),
                breakdownSteps = listOf(
                    "Binary $bin has active bit weights: $bitTerms",
                    "Decimal sum = $dec (Hex: 0x$hex)",
                    "ASCII code $dec corresponds to character '$ch'"
                )
            )

            else -> TranslationChallenge(
                id = "ascii_hex_${index}_${ch.code}",
                category = TranslationCategory.ASCII,
                directionLabel = "CHAR -> ASCII HEX",
                promptTitle = "Translate character '$ch' into its 2-digit ASCII Hexadecimal code:",
                sourcePayload = "'$ch' (Dec $dec)",
                hintText = "Divide $dec by 16 for the high nibble, remainder for the low nibble.",
                inputMode = TranslationInputMode.TEXT_INPUT,
                acceptedAnswers = listOf(hex, "0X$hex", hex.lowercase(), "0x${hex.lowercase()}"),
                canonicalAnswer = "0x$hex",
                breakdownSteps = listOf(
                    "'$ch' = Decimal $dec = Binary $bin",
                    "Upper nibble ${bin.substring(0, 4)} = ${hex[0]}, Lower nibble ${bin.substring(4, 8)} = ${hex[1]}",
                    "Hexadecimal ASCII code = 0x$hex"
                )
            )
        }
    }

    private fun buildBcdChallenge(
        index: Int,
        variant: Int,
        rng: Random
    ): TranslationChallenge {
        val tens = rng.nextInt(1, 10)
        val ones = rng.nextInt(0, 10)
        val decimalStr = "$tens$ones"
        val digits = CodeRepository.decimalToBcd(decimalStr)
        val bcdSpaced = digits.joinToString(" ") { it.bcd4Bit }
        val bcdCompact = digits.joinToString("") { it.bcd4Bit }

        return if (variant % 2 == 0) {
            TranslationChallenge(
                id = "bcd_enc_${index}_$decimalStr",
                category = TranslationCategory.BCD,
                directionLabel = "DECIMAL -> 8421 BCD",
                promptTitle = "Build the 8421 BCD nibbles for decimal number $decimalStr:",
                sourcePayload = decimalStr,
                hintText = "Encode '$tens' (left nibble) and '$ones' (right nibble) separately with weights 8-4-2-1.",
                inputMode = TranslationInputMode.BCD_NIBBLES,
                nibbleCount = 2,
                acceptedAnswers = listOf(bcdSpaced, bcdCompact),
                canonicalAnswer = bcdSpaced,
                breakdownSteps = listOf(
                    "Digit '$tens' -> 4-bit 8421 nibble ${digits[0].bcd4Bit}",
                    "Digit '$ones' -> 4-bit 8421 nibble ${digits[1].bcd4Bit}",
                    "Combined 8421 BCD = $bcdSpaced"
                )
            )
        } else {
            TranslationChallenge(
                id = "bcd_dec_${index}_$decimalStr",
                category = TranslationCategory.BCD,
                directionLabel = "8421 BCD -> DECIMAL",
                promptTitle = "Decode this 8421 Binary-Coded Decimal sequence into a decimal number:",
                sourcePayload = bcdSpaced,
                hintText = "Convert each 4-bit nibble (8-4-2-1) into its decimal digit 0..9.",
                inputMode = TranslationInputMode.TEXT_INPUT,
                acceptedAnswers = listOf(decimalStr),
                canonicalAnswer = decimalStr,
                breakdownSteps = listOf(
                    "Left nibble ${digits[0].bcd4Bit} -> ${digits[0].weights.filter { it > 0 }.joinToString("+").ifEmpty { "0" }} = $tens",
                    "Right nibble ${digits[1].bcd4Bit} -> ${digits[1].weights.filter { it > 0 }.joinToString("+").ifEmpty { "0" }} = $ones",
                    "Decoded Decimal = $decimalStr"
                )
            )
        }
    }

    private fun buildMorseChallenge(
        index: Int,
        variant: Int,
        rng: Random
    ): TranslationChallenge {
        val word = morseWords[rng.nextInt(morseWords.size)]
        val morse = CodeRepository.textToMorse(word)
        val perLetterSteps = word.map { c -> "'$c' = ${CodeRepository.morseMap[c] ?: ""}" }

        return if (variant % 2 == 0) {
            TranslationChallenge(
                id = "morse_enc_${index}_$word",
                category = TranslationCategory.MORSE,
                directionLabel = "TEXT -> MORSE",
                promptTitle = "Key in the Morse code pulses for \"$word\" (use Space between letters):",
                sourcePayload = word,
                hintText = "Tap Dot (•), Dash (—), and Space between each letter.",
                inputMode = TranslationInputMode.MORSE_KEYER,
                morsePreviewSignal = morse,
                acceptedAnswers = listOf(morse),
                canonicalAnswer = morse,
                breakdownSteps = perLetterSteps + "Full transmission: $morse"
            )
        } else {
            TranslationChallenge(
                id = "morse_dec_${index}_$word",
                category = TranslationCategory.MORSE,
                directionLabel = "MORSE -> TEXT",
                promptTitle = "Decode this Morse transmission (tap Play Beacon to watch/hear the pulses):",
                sourcePayload = morse,
                hintText = "Each space separates one letter. Play the signal to hear Dots (short) and Dashes (long).",
                inputMode = TranslationInputMode.TEXT_INPUT,
                morsePreviewSignal = morse,
                acceptedAnswers = listOf(word, word.lowercase()),
                canonicalAnswer = word,
                breakdownSteps = perLetterSteps + "Decoded message: \"$word\""
            )
        }
    }

    fun evaluateAnswer(challenge: TranslationChallenge, rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return false

        return when (challenge.inputMode) {
            TranslationInputMode.BINARY_BITS -> {
                val compact = trimmed.replace(" ", "")
                challenge.acceptedAnswers.any { it.replace(" ", "") == compact }
            }
            TranslationInputMode.BCD_NIBBLES -> {
                val compact = trimmed.replace(" ", "")
                challenge.acceptedAnswers.any { it.replace(" ", "") == compact }
            }
            TranslationInputMode.MORSE_KEYER -> {
                val normalized = trimmed.replace(Regex("\\s+"), " ")
                challenge.acceptedAnswers.any { it == normalized }
            }
            TranslationInputMode.TEXT_INPUT -> {
                if (challenge.category == TranslationCategory.ASCII &&
                    challenge.directionLabel == "BINARY -> CHAR"
                ) {
                    val unquoted = trimmed.removeSurrounding("'")
                    challenge.acceptedAnswers.any { it == trimmed || it == unquoted }
                } else {
                    val upper = trimmed.uppercase()
                    challenge.acceptedAnswers.any { it.uppercase() == upper }
                }
            }
        }
    }
}
