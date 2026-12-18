package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CodeRepository
import com.example.data.QuestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Digital Code Lab", appName)
  }

  @Test
  fun `test ASCII conversions`() {
    val asciiA = CodeRepository.charToAscii('A')
    assertEquals(65, asciiA.decimal)
    assertEquals("01000001", asciiA.binary)
    assertEquals("41", asciiA.hex)
  }

  @Test
  fun `test BCD conversions`() {
    val bcd25 = CodeRepository.decimalToBcd("25")
    assertEquals(2, bcd25.size)
    assertEquals("0010", bcd25[0].bcd4Bit)
    assertEquals("0101", bcd25[1].bcd4Bit)
  }

  @Test
  fun `test Morse code encoding and decoding`() {
    val morseHello = CodeRepository.textToMorse("HELLO")
    assertEquals(".... . .-.. .-.. ---", morseHello)
    val textDecoded = CodeRepository.morseToText(".... . .-.. .-.. ---")
    assertEquals("HELLO", textDecoded)
    assertEquals("", CodeRepository.morseToText(""))
    assertEquals("", CodeRepository.morseToText("   "))
  }

  @Test
  fun `test LabViewModel last question preserves feedback until next step`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("test_lab_prefs", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()

    val vm = com.example.ui.viewmodel.LabViewModel(prefs = prefs)
    vm.setQuizTopic("ASCII")
    val totalAscii = vm.getFilteredQuizQuestions().size
    assertTrue(totalAscii >= 2)

    for (i in 0 until totalAscii - 1) {
      vm.selectQuizOption(0)
      vm.setQuizFillInBlankInput("B")
      vm.submitQuizAnswer()
      assertTrue(vm.uiState.value.quizSubmitted)
      assertTrue(!vm.uiState.value.quizSessionCompleted)
      vm.nextQuizQuestion()
    }

    // Submit the last question: feedback must stay visible before nextQuizQuestion()
    vm.selectQuizOption(0)
    vm.setQuizFillInBlankInput("B")
    vm.submitQuizAnswer()
    assertTrue(vm.uiState.value.quizSubmitted)
    assertTrue(!vm.uiState.value.quizSessionCompleted)

    vm.nextQuizQuestion()
    assertTrue(vm.uiState.value.quizSessionCompleted)
  }

  @Test
  fun `test LabViewModel translation test last challenge feedback and playground restore`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("test_lab_prefs_2", Context.MODE_PRIVATE)
    prefs.edit().clear().putString("playground_text", "B").commit()

    val vm = com.example.ui.viewmodel.LabViewModel(prefs = prefs)
    assertEquals("66", vm.uiState.value.playground.decimalInput)
    assertEquals("42", vm.uiState.value.playground.hexInput)
    assertEquals("01000010", vm.uiState.value.playground.binaryInput)

    vm.startTranslationChallenge(com.example.data.TranslationCategory.ASCII, timedMode = false)
    val deck = vm.uiState.value.translationDeck
    assertEquals(6, deck.size)

    for (i in 0 until deck.size - 1) {
      vm.setTranslationAnswerInput(deck[i].canonicalAnswer)
      vm.submitTranslationAnswer()
      assertTrue(vm.uiState.value.translationSubmitted)
      assertTrue(!vm.uiState.value.translationSessionCompleted)
      vm.nextTranslationChallenge()
    }

    // Final challenge must stay visible for instant breakdown feedback
    vm.setTranslationAnswerInput(deck.last().canonicalAnswer)
    vm.submitTranslationAnswer()
    assertTrue(vm.uiState.value.translationSubmitted)
    assertTrue(!vm.uiState.value.translationSessionCompleted)
    assertEquals(6, vm.uiState.value.quizTotalCorrect)

    vm.nextTranslationChallenge()
    assertTrue(vm.uiState.value.translationSessionCompleted)
  }

  @Test
  fun `test Quiz questions coverage across all modules`() {
    val topics = CodeRepository.quizTopics.filter { it != "ALL" }
    assertTrue(topics.isNotEmpty())
    topics.forEach { topic ->
      val qs = CodeRepository.quizQuestions.filter { it.topic.equals(topic, ignoreCase = true) }
      assertTrue("Topic $topic should have quiz questions", qs.isNotEmpty())
    }

    // Check presence of all 4 question types
    val types = CodeRepository.quizQuestions.map { it.questionType }.toSet()
    assertTrue(types.contains(QuestionType.MULTIPLE_CHOICE))
    assertTrue(types.contains(QuestionType.TRUE_FALSE))
    assertTrue(types.contains(QuestionType.FILL_IN_BLANK))
    assertTrue(types.contains(QuestionType.PATTERN_IDENTIFICATION))
  }

  @Test
  fun `test 8x8 and 16x16 matrix presets`() {
    val presets8 = CodeRepository.getMatrixPresets(8)
    assertTrue("Should have 8x8 presets", presets8.isNotEmpty())
    presets8.forEach { preset ->
      assertEquals(8, preset.size)
      assertEquals(8, preset.rows.size)
    }

    val presets16 = CodeRepository.getMatrixPresets(16)
    assertTrue("Should have 16x16 presets", presets16.isNotEmpty())
    presets16.forEach { preset ->
      assertEquals(16, preset.size)
      assertEquals(16, preset.rows.size)
    }
  }

  @Test
  fun `test AI Lab model tiers and tutor roles`() {
    assertEquals("gemini-3.5-flash-lite", com.example.data.AiModelTier.FAST.modelName)
    assertEquals("gemini-4-hydrogen", com.example.data.AiModelTier.GENERAL.modelName)
    assertEquals("gemini-4-neon", com.example.data.AiModelTier.COMPLEX.modelName)
    assertEquals("gemini-4-carbon", com.example.data.AiModelTier.DEEP.modelName)

    com.example.data.TutorRole.entries.forEach { role ->
      assertTrue("TutorRole ${role.name} should have system prompt", role.systemPrompt.isNotBlank())
    }
  }

  @Test
  fun `test interactive ASCII BCD and Morse translation challenges`() {
    val mixedDeck = com.example.data.TranslationChallengeGenerator.generateDeck(
      category = com.example.data.TranslationCategory.MIXED,
      count = 6,
      seed = 42
    )
    assertEquals(6, mixedDeck.size)
    val categories = mixedDeck.map { it.category }.toSet()
    assertTrue(categories.contains(com.example.data.TranslationCategory.ASCII))
    assertTrue(categories.contains(com.example.data.TranslationCategory.BCD))
    assertTrue(categories.contains(com.example.data.TranslationCategory.MORSE))

    mixedDeck.forEach { challenge ->
      assertTrue(challenge.breakdownSteps.isNotEmpty())
      val validAnswer = challenge.acceptedAnswers.first()
      assertTrue(
        "Canonical/accepted answer should evaluate true for ${challenge.id}",
        com.example.data.TranslationChallengeGenerator.evaluateAnswer(challenge, validAnswer)
      )
      assertTrue(
        "Blank answer should evaluate false",
        !com.example.data.TranslationChallengeGenerator.evaluateAnswer(challenge, "   ")
      )
    }

    val bcdDeck = com.example.data.TranslationChallengeGenerator.generateDeck(
      category = com.example.data.TranslationCategory.BCD,
      count = 4,
      seed = 7
    )
    val bcdEncode = bcdDeck.first { it.inputMode == com.example.data.TranslationInputMode.BCD_NIBBLES }
    val compactBcd = bcdEncode.canonicalAnswer.replace(" ", "")
    assertTrue(com.example.data.TranslationChallengeGenerator.evaluateAnswer(bcdEncode, compactBcd))

    val morseDeck = com.example.data.TranslationChallengeGenerator.generateDeck(
      category = com.example.data.TranslationCategory.MORSE,
      count = 4,
      seed = 9
    )
    val morseEncode = morseDeck.first { it.inputMode == com.example.data.TranslationInputMode.MORSE_KEYER }
    assertTrue(
      com.example.data.TranslationChallengeGenerator.evaluateAnswer(
        morseEncode,
        "  ${morseEncode.canonicalAnswer.replace(" ", "   ")}  "
      )
    )
  }
}
