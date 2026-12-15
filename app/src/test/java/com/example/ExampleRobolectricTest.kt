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
}
