package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LabScreen
import com.example.ui.components.CyberBackground
import com.example.ui.screens.AsciiScreen
import com.example.ui.screens.BcdScreen
import com.example.ui.screens.BinaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.MorseScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.theme.DigitalCodeLabTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.viewmodel.LabViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LabViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Handle Android back button
            BackHandler(enabled = uiState.currentScreen != LabScreen.HOME) {
                viewModel.navigateTo(LabScreen.HOME)
            }

            DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
                CyberBackground(isDarkTheme = uiState.isDarkTheme) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (uiState.isDarkTheme) NeonCyan.copy(alpha = 0.2f)
                                                    else MaterialTheme.colorScheme.primaryContainer
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Science,
                                                contentDescription = null,
                                                tint = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "DIGITAL CODE LAB",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = uiState.currentScreen.title.uppercase(),
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    // Audio Sound Toggle
                                    IconButton(
                                        onClick = { viewModel.toggleSound() },
                                        modifier = Modifier.testTag("sound_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                            contentDescription = "Toggle sound",
                                            tint = if (uiState.soundEnabled) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Theme Toggle Button
                                    IconButton(
                                        onClick = { viewModel.toggleTheme() },
                                        modifier = Modifier.testTag("theme_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = "Toggle theme",
                                            tint = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent
                                )
                            )
                        },
                        bottomBar = {
                            LabBottomBar(
                                currentScreen = uiState.currentScreen,
                                onNavigate = { viewModel.navigateTo(it) },
                                isDark = uiState.isDarkTheme
                            )
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Quick Jump Horizontal Tabs for direct access to all 9 modules
                            LabQuickJumpBar(
                                currentScreen = uiState.currentScreen,
                                onNavigate = { viewModel.navigateTo(it) },
                                isDark = uiState.isDarkTheme
                            )

                            // Main Animated Content Screen
                            AnimatedContent(
                                targetState = uiState.currentScreen,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screenTransition",
                                modifier = Modifier.weight(1f)
                            ) { screen ->
                                when (screen) {
                                    LabScreen.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onNavigate = { viewModel.navigateTo(it) }
                                    )
                                    LabScreen.ASCII -> AsciiScreen(
                                        uiState = uiState,
                                        onSingleCharChange = { viewModel.setAsciiSingleChar(it) },
                                        onMultiTextChange = { viewModel.setAsciiMultiText(it) },
                                        onSearchChange = { viewModel.setAsciiSearchQuery(it) }
                                    )
                                    LabScreen.BCD -> BcdScreen(
                                        uiState = uiState,
                                        onBcdInputChange = { viewModel.setBcdInput(it) },
                                        onSubmitPractice = { viewModel.submitBcdPractice(it) },
                                        onNextPractice = { viewModel.nextBcdPractice() }
                                    )
                                    LabScreen.MATRIX -> MatrixScreen(
                                        uiState = uiState,
                                        onToggleCell = { r, c -> viewModel.toggleMatrixCell(r, c) },
                                        onSetCell = { r, c, v -> viewModel.setMatrixCell(r, c, v) },
                                        onSelectRow = { r -> viewModel.selectMatrixRow(r) },
                                        onSelectSize = { s -> viewModel.setMatrixSize(s) },
                                        onClear = { viewModel.clearMatrix() },
                                        onRandomize = { viewModel.randomizeMatrix() },
                                        onInvert = { viewModel.invertMatrix() },
                                        onPresetSelect = { viewModel.loadMatrixPreset(it) },
                                        onToggleScanMode = { viewModel.toggleMatrixScanMode() },
                                        onToggleBinaryMode = { viewModel.toggleMatrixBinaryMode() }
                                    )
                                    LabScreen.MORSE -> MorseScreen(
                                        uiState = uiState,
                                        onTextInputChange = { viewModel.setMorseTextInput(it) },
                                        onAddMorseSymbol = { viewModel.addMorseSymbol(it) },
                                        onClearPaddle = { viewModel.clearMorsePaddle() },
                                        onPlayTransmission = { viewModel.playMorseTransmission() },
                                        onStopTransmission = { viewModel.stopMorseTransmission() },
                                        onToggleSound = { viewModel.toggleSound() }
                                    )
                                    LabScreen.BINARY -> BinaryScreen(
                                        uiState = uiState,
                                        onToggleBit = { viewModel.toggleBinaryBit(it) },
                                        onSetDecimal = { viewModel.setBinaryFromDecimal(it) },
                                        onToggleSigned = { viewModel.toggleBinarySignedMode() }
                                    )
                                    LabScreen.PLAYGROUND -> PlaygroundScreen(
                                        uiState = uiState,
                                        onInputModeChange = { viewModel.setPlaygroundInputMode(it) },
                                        onTextInputChange = { viewModel.setPlaygroundTextInput(it) },
                                        onBinaryInputChange = { viewModel.setPlaygroundBinaryInput(it) },
                                        onHexInputChange = { viewModel.setPlaygroundHexInput(it) },
                                        onDecimalInputChange = { viewModel.setPlaygroundDecimalInput(it) },
                                        onToggleBit = { viewModel.togglePlaygroundBit(it) },
                                        onToggleLogicA = { viewModel.togglePlaygroundLogicA() },
                                        onToggleLogicB = { viewModel.togglePlaygroundLogicB() },
                                        onSelectLogicGate = { viewModel.setPlaygroundLogicGate(it) }
                                    )
                                    LabScreen.QUIZ -> QuizScreen(
                                        uiState = uiState,
                                        filteredQuestions = viewModel.getFilteredQuizQuestions(),
                                        onSelectTopic = { viewModel.setQuizTopic(it) },
                                        onSelectOption = { viewModel.selectQuizOption(it) },
                                        onFillInBlankChange = { viewModel.setQuizFillInBlankInput(it) },
                                        onSubmitAnswer = { viewModel.submitQuizAnswer() },
                                        onNextQuestion = { viewModel.nextQuizQuestion() },
                                        onRestartSession = { viewModel.restartQuizSession() }
                                    )
                                    LabScreen.ROADMAP -> RoadmapScreen(
                                        uiState = uiState,
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onMarkCompleted = { viewModel.markTopicCompleted(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabQuickJumpBar(
    currentScreen: LabScreen,
    onNavigate: (LabScreen) -> Unit,
    isDark: Boolean
) {
    val screens = listOf(
        LabScreen.HOME,
        LabScreen.ASCII,
        LabScreen.BCD,
        LabScreen.MATRIX,
        LabScreen.MORSE,
        LabScreen.BINARY,
        LabScreen.PLAYGROUND,
        LabScreen.QUIZ,
        LabScreen.ROADMAP
    )
    val selectedIndex = screens.indexOf(currentScreen).coerceAtLeast(0)

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 12.dp,
        containerColor = Color.Transparent,
        contentColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
    ) {
        screens.forEachIndexed { index, screen ->
            val isSelected = selectedIndex == index
            Tab(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                text = {
                    Text(
                        text = screen.title,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                modifier = Modifier.testTag("tab_${screen.tag}")
            )
        }
    }
}

@Composable
private fun LabBottomBar(
    currentScreen: LabScreen,
    onNavigate: (LabScreen) -> Unit,
    isDark: Boolean
) {
    val items = listOf(
        Triple(LabScreen.HOME, "Hub", Icons.Default.Home),
        Triple(LabScreen.ASCII, "ASCII", Icons.Default.Code),
        Triple(LabScreen.MATRIX, "Matrix", Icons.Default.GridOn),
        Triple(LabScreen.PLAYGROUND, "Sandbox", Icons.Default.Tune),
        Triple(LabScreen.QUIZ, "Quiz", Icons.Default.School),
        Triple(LabScreen.ROADMAP, "Roadmap", Icons.Default.Timeline)
    )

    NavigationBar(
        containerColor = if (isDark) Color(0xF0070B14) else Color(0xF0F4F7FC),
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("lab_bottom_bar")
    ) {
        items.forEach { (screen, label, icon) ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                    selectedTextColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                    indicatorColor = if (isDark) NeonCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
