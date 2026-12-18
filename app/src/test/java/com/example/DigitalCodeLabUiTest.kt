package com.example

import android.content.Context
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiLabTab
import com.example.data.AiModelTier
import com.example.data.LabScreen
import com.example.data.QuizSectionTab
import com.example.data.TranslationCategory
import com.example.data.TranslationInputMode
import com.example.data.TutorRole
import com.example.ui.screens.AiLabScreen
import com.example.ui.screens.AsciiScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BcdScreen
import com.example.ui.screens.BinaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.MorseScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.theme.DigitalCodeLabTheme
import com.example.ui.viewmodel.AiLabViewModel
import com.example.ui.viewmodel.LabViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class DigitalCodeLabUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createFreshLabViewModel(prefsName: String): LabViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return LabViewModel(prefs = prefs)
    }

    @Test
    fun shellNavigation_bottomBarAndTopBarActions_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_shell")
        val aiVm = AiLabViewModel()
        var lastUpdatedTheme: Boolean? = null
        var signedOut = false

        composeTestRule.setContent {
            LabShellContent(
                viewModel = labVm,
                aiViewModel = aiVm,
                displayName = "Ada Lovelace",
                userEmail = "ada@codelab.dev",
                onThemeUpdated = { lastUpdatedTheme = it },
                onSignOut = { signedOut = true }
            )
        }
        composeTestRule.waitForIdle()

        // Home hub rendered with liquid glass bottom bar
        composeTestRule.onNodeWithTag("hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lab_bottom_bar").assertIsDisplayed()

        // Navigate across all bottom bar destinations
        composeTestRule.onNodeWithTag("nav_ai_lab").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.AI_LAB, labVm.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("ai_lab_tab_row").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_matrix").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.MATRIX, labVm.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("matrix_led_canvas").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_playground").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.PLAYGROUND, labVm.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("playground_input_panel").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_quiz").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.QUIZ, labVm.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("translation_arena_controls").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_roadmap").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.ROADMAP, labVm.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("roadmap_progress_card").assertIsDisplayed()

        // Top back button navigates cleanly back to Hub
        composeTestRule.onNodeWithTag("top_back_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.HOME, labVm.uiState.value.currentScreen)

        // Sound toggle
        val initialSound = labVm.uiState.value.soundEnabled
        composeTestRule.onNodeWithTag("sound_toggle").performClick()
        composeTestRule.waitForIdle()
        assertEquals(!initialSound, labVm.uiState.value.soundEnabled)

        // Theme toggle
        val initialDark = labVm.uiState.value.isDarkTheme
        composeTestRule.onNodeWithTag("theme_toggle").performClick()
        composeTestRule.waitForIdle()
        assertEquals(!initialDark, labVm.uiState.value.isDarkTheme)
        assertEquals(!initialDark, lastUpdatedTheme)

        // Account dialog open & sign out
        composeTestRule.onNodeWithTag("account_menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Ada Lovelace").assertIsDisplayed()
        composeTestRule.onNodeWithText("ada@codelab.dev").assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_dialog_close").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("account_menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sign_out_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(signedOut)
    }

    @Test
    fun homeScreen_heroQuickChipsAndModuleCards_routeCorrectly() {
        val labVm = createFreshLabViewModel("ui_test_home")
        val aiVm = AiLabViewModel()

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                HomeScreen(
                    uiState = uiState,
                    onNavigate = { labVm.navigateTo(it) },
                    onOpenAiTab = { tab ->
                        aiVm.selectTab(tab)
                        labVm.navigateTo(LabScreen.AI_LAB)
                    },
                    onOpenTranslationTest = { category ->
                        labVm.openTranslationTest(category)
                    },
                    modifier = Modifier.testTag("home_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Hero action buttons
        composeTestRule.onNodeWithTag("start_learning_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.ROADMAP, labVm.uiState.value.currentScreen)

        composeTestRule.onNodeWithTag("explore_simulations_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.PLAYGROUND, labVm.uiState.value.currentScreen)

        // Metrics card
        composeTestRule.onNodeWithTag("dashboard_metrics").assertIsDisplayed()

        // Translation test chips
        composeTestRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("translation_quiz_featured_card"))
        composeTestRule.onNodeWithTag("home_test_bcd_chip").performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.QUIZ, labVm.uiState.value.currentScreen)
        assertEquals(QuizSectionTab.TRANSLATION_TEST, labVm.uiState.value.quizSectionTab)
        assertEquals(TranslationCategory.BCD, labVm.uiState.value.translationCategory)

        composeTestRule.onNodeWithTag("home_test_morse_chip").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TranslationCategory.MORSE, labVm.uiState.value.translationCategory)

        // AI Lab quick chips
        composeTestRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("ai_lab_featured_card"))
        composeTestRule.onNodeWithTag("home_ai_search_chip").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AiLabTab.SEARCH, aiVm.uiState.value.activeTab)
        assertEquals(LabScreen.AI_LAB, labVm.uiState.value.currentScreen)

        composeTestRule.onNodeWithTag("home_ai_voice_chip").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AiLabTab.VOICE, aiVm.uiState.value.activeTab)

        // Simulator module row cards
        val moduleExpectations = listOf(
            "module_card_7-bit_encoding" to LabScreen.ASCII,
            "module_card_4-bit_nibbles" to LabScreen.BCD,
            "module_card_16x16_&_8x8_led_matrix" to LabScreen.MATRIX,
            "module_card_pulse_modulation" to LabScreen.MORSE,
            "module_card_base-2_calculator" to LabScreen.BINARY,
            "module_card_multi-view_sandbox" to LabScreen.PLAYGROUND
        )
        moduleExpectations.forEach { (tag, expectedScreen) ->
            composeTestRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag(tag))
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(tag).performClick()
            composeTestRule.waitForIdle()
            assertEquals(expectedScreen, labVm.uiState.value.currentScreen)
        }
    }

    @Test
    fun asciiScreen_pipelineMessageStreamAndSearchTable_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_ascii")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                AsciiScreen(
                    uiState = uiState,
                    onSingleCharChange = { labVm.setAsciiSingleChar(it) },
                    onMultiTextChange = { labVm.setAsciiMultiText(it) },
                    onSearchChange = { labVm.setAsciiSearchQuery(it) },
                    modifier = Modifier.testTag("ascii_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Single character conversion pipeline
        composeTestRule.onNodeWithTag("ascii_char_input").performTextReplacement("Z")
        org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        composeTestRule.waitForIdle()
        assertEquals(4, labVm.uiState.value.asciiPipelineStep)
        composeTestRule.onNodeWithText("Code 90").assertIsDisplayed()
        composeTestRule.onNodeWithText("01011010").assertIsDisplayed()
        composeTestRule.onNodeWithText("0x5A").assertIsDisplayed()

        // Multi-character message stream
        composeTestRule.onNodeWithTag("ascii_list").performScrollToNode(hasTestTag("ascii_multi_encoder_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ascii_message_input").performTextReplacement("OK")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("'O'").assertIsDisplayed()
        composeTestRule.onNodeWithText("'K'").assertIsDisplayed()
        composeTestRule.onNodeWithText("0x4F").assertIsDisplayed()

        // Searchable ASCII table + filter tabs + click row
        composeTestRule.onNodeWithTag("ascii_list").performScrollToNode(hasTestTag("ascii_table_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ascii_filter_control").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ascii_list").performScrollToNode(hasTestTag("ascii_row_0"))
        composeTestRule.onNodeWithTag("ascii_row_0").assertIsDisplayed()

        composeTestRule.onNodeWithTag("ascii_list").performScrollToNode(hasTestTag("ascii_table_card"))
        composeTestRule.onNodeWithTag("ascii_filter_printable").performClick()
        composeTestRule.onNodeWithTag("ascii_search_input").performTextReplacement("64")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ascii_list").performScrollToNode(hasTestTag("ascii_row_64"))
        composeTestRule.onNodeWithTag("ascii_row_64").performClick()
        composeTestRule.waitForIdle()
        assertEquals("@", labVm.uiState.value.asciiSingleChar)
    }

    @Test
    fun bcdScreen_nibbleDecompositionAndPractice_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_bcd")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                BcdScreen(
                    uiState = uiState,
                    onBcdInputChange = { labVm.setBcdInput(it) },
                    onSubmitPractice = { labVm.submitBcdPractice(it) },
                    onNextPractice = { labVm.nextBcdPractice() },
                    modifier = Modifier.testTag("bcd_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Enter decimal "49" -> Nibbles 0100 and 1001
        composeTestRule.onNodeWithTag("bcd_list").performScrollToNode(hasTestTag("bcd_converter_card"))
        composeTestRule.onNodeWithTag("bcd_number_input").performScrollTo().performTextReplacement("49")
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("0100 1001").onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Bits count: 8 bits (2 nibbles)").performScrollTo().assertIsDisplayed()

        // Comparison card shows pure binary too
        composeTestRule.onNodeWithTag("bcd_list").performScrollToNode(hasTestTag("bcd_vs_binary_card"))
        composeTestRule.onNodeWithText("00110001").performScrollTo().assertIsDisplayed()

        // Interactive BCD practice question + refresh
        composeTestRule.onNodeWithTag("bcd_list").performScrollToNode(hasTestTag("bcd_practice_card"))
        composeTestRule.waitForIdle()
        val initialTarget = labVm.uiState.value.bcdPracticeTarget
        composeTestRule.onNodeWithTag("bcd_practice_option_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bcd_list").performScrollToNode(hasTestTag("bcd_practice_feedback"))
        composeTestRule.onNodeWithTag("bcd_practice_feedback").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bcd_practice_refresh").performClick()
        composeTestRule.waitForIdle()
        assertEquals(null, labVm.uiState.value.bcdPracticeResult)
        assertEquals("", labVm.uiState.value.bcdPracticeSelected)
    }

    @Test
    fun matrixScreen_gridSizePresetsActionsAndRowInspector_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_matrix")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                MatrixScreen(
                    uiState = uiState,
                    onToggleCell = { r, c -> labVm.toggleMatrixCell(r, c) },
                    onSetCell = { r, c, v -> labVm.setMatrixCell(r, c, v) },
                    onSelectRow = { r -> labVm.selectMatrixRow(r) },
                    onSelectSize = { s -> labVm.setMatrixSize(s) },
                    onClear = { labVm.clearMatrix() },
                    onRandomize = { labVm.randomizeMatrix() },
                    onInvert = { labVm.invertMatrix() },
                    onPresetSelect = { labVm.loadMatrixPreset(it) },
                    onToggleScanMode = { labVm.toggleMatrixScanMode() },
                    onToggleBinaryMode = { labVm.toggleMatrixBinaryMode() },
                    modifier = Modifier.testTag("matrix_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Default is 16x16 grid (256 LEDs)
        composeTestRule.onNodeWithText("16×16 LED MATRIX").assertIsDisplayed()
        composeTestRule.onNodeWithText("256 LEDS").assertIsDisplayed()

        // Clear, Invert, Randomize, Preset buttons
        composeTestRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("matrix_canvas_card"))
        composeTestRule.onNodeWithTag("matrix_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(labVm.uiState.value.matrixGrid.all { row -> row.none { it } })

        composeTestRule.onNodeWithTag("matrix_invert_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(labVm.uiState.value.matrixGrid.all { row -> row.all { it } })

        composeTestRule.onNodeWithTag("matrix_clear_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matrix_random_button").performClick()
        composeTestRule.waitForIdle()

        // Toggle Scan mode on & off
        composeTestRule.onNodeWithTag("matrix_scan_toggle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(labVm.uiState.value.matrixScanMode)
        composeTestRule.onNodeWithTag("matrix_scan_toggle").performClick()
        composeTestRule.waitForIdle()
        assertFalse(labVm.uiState.value.matrixScanMode)

        // Switch to 8x8 Grid + load preset + inspect Row 3 + verify C/Arduino export
        composeTestRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("matrix_size_selector_card"))
        composeTestRule.onNodeWithTag("matrix_size_8").performClick()
        composeTestRule.waitForIdle()
        assertEquals(8, labVm.uiState.value.matrixSize)
        composeTestRule.onNodeWithTag("matrix_preset_0").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("matrix_row_inspector_card"))
        composeTestRule.onNodeWithTag("matrix_row_chip_3").performClick()
        composeTestRule.waitForIdle()
        assertEquals(3, labVm.uiState.value.selectedMatrixRow)

        composeTestRule.onNodeWithTag("matrix_list").performScrollToNode(hasTestTag("matrix_export_card"))
        composeTestRule.onNodeWithText("C/ARDUINO BITMAP").assertIsDisplayed()
    }

    @Test
    fun morseScreen_encoderSignalToggleAndPaddleDecoder_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_morse")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                MorseScreen(
                    uiState = uiState,
                    onTextInputChange = { labVm.setMorseTextInput(it) },
                    onAddMorseSymbol = { labVm.addMorseSymbol(it) },
                    onClearPaddle = { labVm.clearMorsePaddle() },
                    onPlayTransmission = { labVm.playMorseTransmission() },
                    onStopTransmission = { labVm.stopMorseTransmission() },
                    onToggleSound = { labVm.toggleSound() },
                    onToggleLiveTypingSound = { labVm.toggleMorseLiveTypingSound() },
                    modifier = Modifier.testTag("morse_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Beacon audio toggle
        composeTestRule.onNodeWithTag("morse_sound_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("AUDIO: MUTED").assertIsDisplayed()
        composeTestRule.onNodeWithTag("morse_sound_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("AUDIO: 750Hz ON").assertIsDisplayed()

        // Live Key sound toggle + texting a name ("ADA") triggers live keying & beacon
        composeTestRule.onNodeWithTag("morse_list").performScrollToNode(hasTestTag("text_to_morse_card"))
        composeTestRule.onNodeWithText("LIVE KEY: ON").assertIsDisplayed()
        composeTestRule.onNodeWithTag("morse_live_typing_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("LIVE KEY: OFF").assertIsDisplayed()
        assertFalse(labVm.uiState.value.morseLiveTypingSound)

        composeTestRule.onNodeWithTag("morse_live_typing_toggle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(labVm.uiState.value.morseLiveTypingSound)

        // Mute audio track creation for fast JVM verification while keeping live typing beacon active
        composeTestRule.onNodeWithTag("morse_text_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("", labVm.uiState.value.morseTextInput)

        composeTestRule.onNodeWithTag("morse_text_input").performTextReplacement("ADA")
        composeTestRule.waitForIdle()
        assertEquals("'A' (.-)", labVm.uiState.value.morseTypingChar)
        assertTrue(labVm.uiState.value.morseBeaconActive)
        composeTestRule.onNodeWithText(".- -.. .-").assertIsDisplayed()

        // Drain delayed typing pulses and verify full-message Play/Stop still toggles independently
        org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("morse_text_input").performTextReplacement("AB")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(".- -...").assertIsDisplayed()

        composeTestRule.onNodeWithTag("play_morse_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Stop Signal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_morse_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Transmit Signal").assertIsDisplayed()

        // Paddle Decoder: clear, tap DOT + DASH ("A"), then Space
        composeTestRule.onNodeWithTag("morse_list").performScrollToNode(hasTestTag("morse_paddle_card"))
        composeTestRule.onNodeWithTag("morse_clear_button").performClick()
        composeTestRule.onNodeWithTag("morse_dot_button").performClick()
        composeTestRule.onNodeWithTag("morse_dash_button").performClick()
        composeTestRule.onNodeWithTag("morse_space_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("DECODED TEXT: A").assertIsDisplayed()
    }

    @Test
    fun binaryScreen_bitSwitchesSignedModeAndPresets_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_binary")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                BinaryScreen(
                    uiState = uiState,
                    onToggleBit = { labVm.toggleBinaryBit(it) },
                    onSetDecimal = { labVm.setBinaryFromDecimal(it) },
                    onToggleSigned = { labVm.toggleBinarySignedMode() },
                    modifier = Modifier.testTag("binary_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Quick preset 255 -> 0xFF and all bits 1
        composeTestRule.onNodeWithTag("binary_list").performScrollToNode(hasTestTag("binary_presets_card"))
        composeTestRule.onNodeWithTag("binary_preset_255").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("binary_list").performScrollToNode(hasTestTag("multi_base_card"))
        composeTestRule.onNodeWithText("0xFF").assertIsDisplayed()
        composeTestRule.onNodeWithText("11111111").assertIsDisplayed()

        // Toggle Signed 2's Complement mode -> 11111111 becomes -1
        composeTestRule.onNodeWithTag("binary_list").performScrollToNode(hasTestTag("binary_switchboard_card"))
        composeTestRule.onNodeWithTag("binary_signed_switch").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("-128 + 64 + 32 + 16 + 8 + 4 + 2 + 1 = -1").assertIsDisplayed()

        // Flip MSB off -> 127
        composeTestRule.onNodeWithTag("bit_toggle_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("binary_list").performScrollToNode(hasTestTag("multi_base_card"))
        composeTestRule.onNodeWithText("0x7F").assertIsDisplayed()
    }

    @Test
    fun playgroundScreen_inputModesBitSwitchesAndLogicGates_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_playground")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                PlaygroundScreen(
                    uiState = uiState,
                    onInputModeChange = { labVm.setPlaygroundInputMode(it) },
                    onTextInputChange = { labVm.setPlaygroundTextInput(it) },
                    onBinaryInputChange = { labVm.setPlaygroundBinaryInput(it) },
                    onHexInputChange = { labVm.setPlaygroundHexInput(it) },
                    onDecimalInputChange = { labVm.setPlaygroundDecimalInput(it) },
                    onToggleBit = { labVm.togglePlaygroundBit(it) },
                    onToggleLogicA = { labVm.togglePlaygroundLogicA() },
                    onToggleLogicB = { labVm.togglePlaygroundLogicB() },
                    onSelectLogicGate = { labVm.setPlaygroundLogicGate(it) }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to HEX mode and enter 43 ('C', decimal 67)
        composeTestRule.onNodeWithTag("playground_mode_HEX").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("playground_hex_field").performTextReplacement("43")
        composeTestRule.waitForIdle()
        assertEquals("67", labVm.uiState.value.playground.decimalInput)
        assertEquals("01000011", labVm.uiState.value.playground.binaryInput)

        // Toggle least-significant bit -> 66 ('B', 0x42)
        composeTestRule.onNodeWithTag("playground_bit_7").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("42", labVm.uiState.value.playground.hexInput)

        // Logic gate experiment: XOR(1, 0) -> 1 (HIGH - TRUE), then XOR(1, 1) -> 0 (LOW - FALSE)
        composeTestRule.onNodeWithTag("playground_gate_XOR").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("playground_logic_a").performScrollTo().performClick() // A = true (if initially false)
        composeTestRule.waitForIdle()
        // Ensure A is true and B is false
        if (!labVm.uiState.value.playground.logicGateA) {
            composeTestRule.onNodeWithTag("playground_logic_a").performClick()
        }
        if (labVm.uiState.value.playground.logicGateB) {
            composeTestRule.onNodeWithTag("playground_logic_b").performClick()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("playground_results_panel"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("OUTPUT: 1 (HIGH - TRUE)").assertIsDisplayed()

        // Now flip B -> true so XOR(1,1) = 0
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("playground_logic_panel"))
        composeTestRule.onNodeWithTag("playground_logic_b").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("playground_results_panel"))
        composeTestRule.onNodeWithText("OUTPUT: 0 (LOW - FALSE)").assertIsDisplayed()
    }

    @Test
    fun quizScreen_translationTestAllModesFeedbackAndCompletion_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_translation_quiz")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                QuizScreen(
                    uiState = uiState,
                    filteredQuestions = labVm.getFilteredQuizQuestions(),
                    onSelectSectionTab = { labVm.selectQuizSectionTab(it) },
                    onStartTranslationChallenge = { cat, timed -> labVm.startTranslationChallenge(cat, timed) },
                    onTranslationAnswerChange = { labVm.setTranslationAnswerInput(it) },
                    onToggleTranslationBit = { labVm.toggleTranslationBit(it) },
                    onToggleTranslationBcdBit = { nIdx, bIdx -> labVm.toggleTranslationBcdBit(nIdx, bIdx) },
                    onAppendTranslationMorse = { labVm.appendTranslationMorse(it) },
                    onBackspaceTranslation = { labVm.backspaceTranslationInput() },
                    onClearTranslationInput = { labVm.clearTranslationInput() },
                    onPlayTranslationBeacon = { labVm.playTranslationMorseBeacon() },
                    onSubmitTranslation = { labVm.submitTranslationAnswer() },
                    onNextTranslation = { labVm.nextTranslationChallenge() },
                    onSelectTopic = { labVm.setQuizTopic(it) },
                    onSelectOption = { labVm.selectQuizOption(it) },
                    onFillInBlankChange = { labVm.setQuizFillInBlankInput(it) },
                    onSubmitAnswer = { labVm.submitQuizAnswer() },
                    onNextQuestion = { labVm.nextQuizQuestion() },
                    onRestartSession = { labVm.restartQuizSession() },
                    modifier = Modifier.testTag("quiz_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Filter to BCD and verify interactive nibble switches appear cleanly
        composeTestRule.onNodeWithTag("translation_filter_bcd").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val bcdChallenge = labVm.uiState.value.translationDeck.first()
        if (bcdChallenge.inputMode == TranslationInputMode.BCD_NIBBLES) {
            composeTestRule.onNodeWithTag("translation_bcd_0_3").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("translation_bcd_1_3").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            assertEquals("0001 0001", labVm.uiState.value.translationAnswerInput)
        }

        // Filter to Morse and verify Morse keyer / beacon buttons + Hint toggle work
        composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("translation_arena_controls"))
        composeTestRule.onNodeWithTag("translation_filter_morse").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val morseChallenge = labVm.uiState.value.translationDeck.first()
        composeTestRule.onNodeWithTag("translation_hint_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        if (morseChallenge.inputMode == TranslationInputMode.MORSE_KEYER) {
            composeTestRule.onNodeWithTag("morse_key_dot").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("morse_key_dash").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("morse_key_backspace").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            assertEquals(".", labVm.uiState.value.translationAnswerInput)
            composeTestRule.onNodeWithTag("translation_clear_keyer_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            assertEquals("", labVm.uiState.value.translationAnswerInput)
        }

        // Switch to ASCII deck and complete every challenge to verify last-question feedback & completion card
        composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("translation_arena_controls"))
        composeTestRule.onNodeWithTag("translation_filter_ascii").performClick()
        composeTestRule.waitForIdle()

        val deckSize = labVm.uiState.value.translationDeck.size
        assertTrue(deckSize >= 2)

        for (i in 0 until deckSize) {
            val ch = labVm.uiState.value.translationDeck[i]
            when (ch.inputMode) {
                TranslationInputMode.BINARY_BITS -> {
                    ch.canonicalAnswer.forEachIndexed { bitIdx, bitChar ->
                        if (bitChar == '1') {
                            composeTestRule.onNodeWithTag("translation_bit_$bitIdx").performScrollTo().performClick()
                        }
                    }
                }
                TranslationInputMode.TEXT_INPUT -> {
                    composeTestRule.onNodeWithTag("translation_text_input")
                        .performScrollTo()
                        .performTextReplacement(ch.canonicalAnswer)
                }
                else -> labVm.setTranslationAnswerInput(ch.canonicalAnswer)
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("translation_submit_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Even on the final challenge, feedback card must appear before Finish Test!
            composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("translation_feedback_card"))
            composeTestRule.onNodeWithTag("translation_feedback_card").assertIsDisplayed()
            assertFalse(labVm.uiState.value.translationSessionCompleted)

            composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("translation_challenge_card"))
            composeTestRule.onNodeWithTag("translation_next_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }

        // Summary card is displayed and restart resets cleanly
        composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("translation_completed_card"))
        composeTestRule.onNodeWithTag("translation_completed_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("translation_restart_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(labVm.uiState.value.translationSessionCompleted)
    }

    @Test
    fun quizScreen_moduleQuizzes_multipleChoiceFillBlankFeedbackAndCompletion() {
        val labVm = createFreshLabViewModel("ui_test_module_quiz")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                QuizScreen(
                    uiState = uiState,
                    filteredQuestions = labVm.getFilteredQuizQuestions(),
                    onSelectSectionTab = { labVm.selectQuizSectionTab(it) },
                    onStartTranslationChallenge = { cat, timed -> labVm.startTranslationChallenge(cat, timed) },
                    onTranslationAnswerChange = { labVm.setTranslationAnswerInput(it) },
                    onToggleTranslationBit = { labVm.toggleTranslationBit(it) },
                    onToggleTranslationBcdBit = { nIdx, bIdx -> labVm.toggleTranslationBcdBit(nIdx, bIdx) },
                    onAppendTranslationMorse = { labVm.appendTranslationMorse(it) },
                    onBackspaceTranslation = { labVm.backspaceTranslationInput() },
                    onClearTranslationInput = { labVm.clearTranslationInput() },
                    onPlayTranslationBeacon = { labVm.playTranslationMorseBeacon() },
                    onSubmitTranslation = { labVm.submitTranslationAnswer() },
                    onNextTranslation = { labVm.nextTranslationChallenge() },
                    onSelectTopic = { labVm.setQuizTopic(it) },
                    onSelectOption = { labVm.selectQuizOption(it) },
                    onFillInBlankChange = { labVm.setQuizFillInBlankInput(it) },
                    onSubmitAnswer = { labVm.submitQuizAnswer() },
                    onNextQuestion = { labVm.nextQuizQuestion() },
                    onRestartSession = { labVm.restartQuizSession() },
                    modifier = Modifier.testTag("quiz_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to Module Quizzes tab and pick BCD topic
        composeTestRule.onNodeWithTag("quiz_mode_module_quiz").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quiz_topic_bcd").performClick()
        composeTestRule.waitForIdle()

        val questions = labVm.getFilteredQuizQuestions()
        assertTrue(questions.isNotEmpty())

        questions.forEachIndexed { idx, q ->
            composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("quiz_question_card"))
            if (q.questionType == com.example.data.QuestionType.FILL_IN_BLANK) {
                composeTestRule.onNodeWithTag("quiz_fill_in_blank_input")
                    .performScrollTo()
                    .performTextReplacement(q.acceptedAnswers.first())
            } else {
                composeTestRule.onNodeWithTag("quiz_option_${q.correctIndex}")
                    .performScrollTo()
                    .performClick()
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("submit_quiz_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Verify immediate explanation card shows even on the final question
            composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("quiz_feedback_card"))
            composeTestRule.onNodeWithTag("quiz_feedback_card").assertIsDisplayed()

            composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("quiz_question_card"))
            if (idx == questions.lastIndex) {
                composeTestRule.onNodeWithText("View Final Score").assertIsDisplayed()
            }
            composeTestRule.onNodeWithTag("next_quiz_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }

        composeTestRule.onNodeWithTag("quiz_list").performScrollToNode(hasTestTag("quiz_completed_card"))
        composeTestRule.onNodeWithTag("quiz_completed_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("restart_quiz_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(labVm.uiState.value.quizSessionCompleted)
    }

    @Test
    fun roadmapScreen_markCompletedAndOpenSimulator_workEndToEnd() {
        val labVm = createFreshLabViewModel("ui_test_roadmap")

        composeTestRule.setContent {
            val uiState = labVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                RoadmapScreen(
                    uiState = uiState,
                    onNavigate = { labVm.navigateTo(it) },
                    onMarkCompleted = { labVm.markTopicCompleted(it) },
                    modifier = Modifier.testTag("roadmap_list")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("roadmap_list").performScrollToNode(hasTestTag("roadmap_step_2"))
        composeTestRule.onNodeWithTag("roadmap_complete_2").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(labVm.uiState.value.completedTopics.contains("step2"))

        composeTestRule.onNodeWithTag("roadmap_open_2").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LabScreen.BINARY, labVm.uiState.value.currentScreen)
    }

    @Test
    fun aiLabScreen_tabsModelTiersRolesSearchGroundingAndVoiceUi_workWithoutNetwork() {
        val labVm = createFreshLabViewModel("ui_test_ai")
        val aiVm = AiLabViewModel()

        composeTestRule.setContent {
            val labState = labVm.uiState.collectAsStateWithLifecycle().value
            val aiState = aiVm.uiState.collectAsStateWithLifecycle().value
            DigitalCodeLabTheme(darkTheme = labState.isDarkTheme) {
                AiLabScreen(
                    aiState = aiState,
                    labState = labState,
                    onSelectTab = { aiVm.selectTab(it) },
                    onSelectTier = { aiVm.selectModelTier(it) },
                    onSelectRole = { aiVm.selectTutorRole(it) },
                    onToggleChatSearchGrounding = { aiVm.toggleChatSearchGrounding() },
                    onChatInputChange = { aiVm.setChatInput(it) },
                    onSendChat = { aiVm.sendChatMessage(it) },
                    onClearChat = { aiVm.clearChatHistory() },
                    onSearchInputChange = { aiVm.setSearchInput(it) },
                    onPerformSearch = { aiVm.performSearchGrounding(it) },
                    onStartLiveVoice = { aiVm.startLiveVoice() },
                    onStopLiveVoice = { aiVm.stopLiveVoice() },
                    onSendVoiceContext = { aiVm.sendVoiceContext(it) },
                    onClearVoiceTranscripts = { aiVm.clearVoiceTranscripts() }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Tutor Chat tab controls: model tiers, roles, search grounding, input & clear
        composeTestRule.onNodeWithTag("chat_config_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tier_complex").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AiModelTier.COMPLEX, aiVm.uiState.value.selectedTier)

        composeTestRule.onNodeWithTag("tier_deep").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AiModelTier.DEEP, aiVm.uiState.value.selectedTier)

        composeTestRule.onNodeWithTag("role_socratic_coach").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(TutorRole.SOCRATIC_COACH, aiVm.uiState.value.selectedRole)

        composeTestRule.onNodeWithTag("chat_search_toggle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(aiVm.uiState.value.chatSearchGroundingEnabled)

        composeTestRule.onNodeWithTag("chat_input_field").performTextInput("What is ASCII 65?")
        composeTestRule.waitForIdle()
        assertEquals("What is ASCII 65?", aiVm.uiState.value.chatInput)

        composeTestRule.onNodeWithTag("clear_chat_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, aiVm.uiState.value.chatMessages.size)

        // Web Search tab controls
        composeTestRule.onNodeWithTag("ai_tab_search").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_grounding_input_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("search_grounding_input").performTextInput("Unicode 16")
        composeTestRule.waitForIdle()
        assertEquals("Unicode 16", aiVm.uiState.value.searchInput)
        composeTestRule.onNodeWithTag("search_suggestion_0").assertIsDisplayed()

        // Live Voice tab controls
        composeTestRule.onNodeWithTag("ai_tab_voice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_voice_control_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_voice_orb_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_voice_primary_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_voice_transcript_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_voice_clear_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun authScreen_rendersHeroCardSignInButtonAndThemeToggle() {
        var toggled = false

        composeTestRule.setContent {
            DigitalCodeLabTheme(darkTheme = true) {
                AuthScreen(
                    isDarkTheme = true,
                    onToggleTheme = { toggled = true },
                    onAuthSuccess = {},
                    enableAutoSignIn = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("auth_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_theme_toggle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(toggled)
    }
}
