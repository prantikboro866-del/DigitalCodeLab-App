package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.LabProgressRepository
import com.example.data.LabScreen
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberBackground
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
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.viewmodel.AiLabViewModel
import com.example.ui.viewmodel.LabViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("digital_code_lab_prefs", Context.MODE_PRIVATE)
    }
    var isDarkThemePref by remember {
        mutableStateOf(prefs.getBoolean("is_dark_theme", true))
    }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        DigitalCodeLabTheme(darkTheme = isDarkThemePref) {
            AuthScreen(
                isDarkTheme = isDarkThemePref,
                onToggleTheme = {
                    val next = !isDarkThemePref
                    isDarkThemePref = next
                    prefs.edit().putBoolean("is_dark_theme", next).apply()
                },
                onAuthSuccess = { /* AuthStateListener drives navigation reactively */ }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedLabShell(
                user = user,
                onThemeUpdated = { nextTheme -> isDarkThemePref = nextTheme }
            )
        }
    }
}

@Composable
private fun AuthenticatedLabShell(
    user: FirebaseUser,
    onThemeUpdated: (Boolean) -> Unit
) {
    val uid = user.uid
    val displayName = user.displayName ?: user.email?.substringBefore('@') ?: "Lab Explorer"
    val photoUrl = user.photoUrl?.toString()

    val viewModel: LabViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val prefs = app.getSharedPreferences("digital_code_lab_prefs", Context.MODE_PRIVATE)
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LabViewModel(
                    prefs = prefs,
                    repository = LabProgressRepository(db),
                    currentUserId = uid,
                    userDisplayName = displayName,
                    userPhotoUrl = photoUrl
                )
            }
        }
    )
    val aiViewModel: AiLabViewModel = viewModel(key = uid)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LabShellContent(
        viewModel = viewModel,
        aiViewModel = aiViewModel,
        displayName = displayName,
        userEmail = user.email,
        onThemeUpdated = onThemeUpdated,
        onSignOut = {
            signOutUser(
                credentialManager = credentialManager,
                scope = scope,
                onBeforeSignOut = { viewModel.cancelCloudSync() }
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LabShellContent(
    viewModel: LabViewModel,
    aiViewModel: AiLabViewModel,
    displayName: String = "Lab Explorer",
    userEmail: String? = null,
    onThemeUpdated: (Boolean) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    var showAccountDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.currentScreen != LabScreen.HOME) {
        viewModel.navigateTo(LabScreen.HOME)
    }

    DigitalCodeLabTheme(darkTheme = uiState.isDarkTheme) {
        CyberBackground(isDarkTheme = uiState.isDarkTheme) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    val topBarBg = if (uiState.isDarkTheme) Color(0x88081020) else Color(0xBAFFFFFF)
                    Column(
                        modifier = Modifier.background(topBarBg)
                    ) {
                        TopAppBar(
                            navigationIcon = {
                                if (uiState.currentScreen != LabScreen.HOME) {
                                    IconButton(
                                        onClick = { viewModel.navigateTo(LabScreen.HOME) },
                                        modifier = Modifier.testTag("top_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to Lab Hub",
                                            tint = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            title = {
                                Text(
                                    text = if (uiState.currentScreen == LabScreen.HOME) {
                                        "Digital Code Lab"
                                    } else {
                                        uiState.currentScreen.title
                                    },
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary
                                )
                            },
                            actions = {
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

                                IconButton(
                                    onClick = {
                                        val nextTheme = !uiState.isDarkTheme
                                        viewModel.toggleTheme()
                                        onThemeUpdated(nextTheme)
                                    },
                                    modifier = Modifier.testTag("theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = if (uiState.isDarkTheme) NeonCyan else MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = { showAccountDialog = true },
                                    modifier = Modifier.testTag("account_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "Account and Sign Out",
                                        tint = if (uiState.cloudSynced) NeonGreen else NeonCyan
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.85.dp)
                                .background(
                                    if (uiState.isDarkTheme) {
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.22f),
                                                NeonCyan.copy(alpha = 0.24f),
                                                Color.Transparent
                                            )
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xFF94A3B8).copy(alpha = 0.45f),
                                                Color.Transparent
                                            )
                                        )
                                    }
                                )
                        )
                    }
                },
                bottomBar = {
                    LabBottomBar(
                        currentScreen = uiState.currentScreen,
                        onNavigate = { viewModel.navigateTo(it) },
                        isDark = uiState.isDarkTheme
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = uiState.currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = androidx.compose.animation.core.tween(140)) togetherWith
                                fadeOut(animationSpec = androidx.compose.animation.core.tween(100))
                        },
                        label = "screenTransition",
                        modifier = Modifier.fillMaxSize()
                    ) { screen ->
                        when (screen) {
                            LabScreen.HOME -> HomeScreen(
                                uiState = uiState,
                                onNavigate = { viewModel.navigateTo(it) },
                                onOpenAiTab = { tab ->
                                    aiViewModel.selectTab(tab)
                                    viewModel.navigateTo(LabScreen.AI_LAB)
                                },
                                onOpenTranslationTest = { category ->
                                    viewModel.openTranslationTest(category)
                                }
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
                                onToggleSound = { viewModel.toggleSound() },
                                onToggleLiveTypingSound = { viewModel.toggleMorseLiveTypingSound() }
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
                            LabScreen.AI_LAB -> AiLabScreen(
                                aiState = aiState,
                                labState = uiState,
                                onSelectTab = { aiViewModel.selectTab(it) },
                                onSelectTier = { aiViewModel.selectModelTier(it) },
                                onSelectRole = { aiViewModel.selectTutorRole(it) },
                                onToggleChatSearchGrounding = { aiViewModel.toggleChatSearchGrounding() },
                                onChatInputChange = { aiViewModel.setChatInput(it) },
                                onSendChat = { aiViewModel.sendChatMessage(it) },
                                onClearChat = { aiViewModel.clearChatHistory() },
                                onSearchInputChange = { aiViewModel.setSearchInput(it) },
                                onPerformSearch = { aiViewModel.performSearchGrounding(it) },
                                onStartLiveVoice = { aiViewModel.startLiveVoice() },
                                onStopLiveVoice = { aiViewModel.stopLiveVoice() },
                                onSendVoiceContext = { aiViewModel.sendVoiceContext(it) },
                                onClearVoiceTranscripts = { aiViewModel.clearVoiceTranscripts() }
                            )
                            LabScreen.QUIZ -> QuizScreen(
                                uiState = uiState,
                                filteredQuestions = viewModel.getFilteredQuizQuestions(),
                                onSelectSectionTab = { viewModel.selectQuizSectionTab(it) },
                                onStartTranslationChallenge = { cat, timed ->
                                    viewModel.startTranslationChallenge(cat, timed)
                                },
                                onTranslationAnswerChange = { viewModel.setTranslationAnswerInput(it) },
                                onToggleTranslationBit = { viewModel.toggleTranslationBit(it) },
                                onToggleTranslationBcdBit = { nIdx, bIdx ->
                                    viewModel.toggleTranslationBcdBit(nIdx, bIdx)
                                },
                                onAppendTranslationMorse = { viewModel.appendTranslationMorse(it) },
                                onBackspaceTranslation = { viewModel.backspaceTranslationInput() },
                                onClearTranslationInput = { viewModel.clearTranslationInput() },
                                onPlayTranslationBeacon = { viewModel.playTranslationMorseBeacon() },
                                onSubmitTranslation = { viewModel.submitTranslationAnswer() },
                                onNextTranslation = { viewModel.nextTranslationChallenge() },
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

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            containerColor = if (uiState.isDarkTheme) Color(0xEC0E172A) else Color(0xF5FFFFFF),
            title = {
                Text(
                    text = stringResource(R.string.account_dialog_title),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = userEmail,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CyberBadge(
                        text = if (uiState.cloudSynced) "CLOUD SYNC ACTIVE" else "SYNCING SESSION",
                        color = if (uiState.cloudSynced) NeonGreen else NeonCyan,
                        icon = if (uiState.cloudSynced) Icons.Default.CloudDone else Icons.Default.CloudOff
                    )
                    Text(
                        text = "Quiz Points: ${uiState.quizScore} pts • Modules: ${uiState.completedTopics.size}/8",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!uiState.cloudSyncError.isNullOrBlank()) {
                        Text(
                            text = uiState.cloudSyncError.orEmpty(),
                            fontSize = 11.sp,
                            color = NeonPink
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAccountDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPink,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.sign_out_label),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAccountDialog = false },
                    modifier = Modifier.testTag("account_dialog_close")
                ) {
                    Text(stringResource(R.string.close_label))
                }
            }
        )
    }
}

@Composable
private fun LabBottomBar(
    currentScreen: LabScreen,
    onNavigate: (LabScreen) -> Unit,
    isDark: Boolean
) {
    val items = remember {
        listOf(
            Triple(LabScreen.HOME, "Hub", Icons.Default.Home),
            Triple(LabScreen.AI_LAB, "AI Lab", Icons.Default.AutoAwesome),
            Triple(LabScreen.MATRIX, "Matrix", Icons.Default.GridOn),
            Triple(LabScreen.PLAYGROUND, "Sandbox", Icons.Default.Tune),
            Triple(LabScreen.QUIZ, "Quiz", Icons.Default.School),
            Triple(LabScreen.ROADMAP, "Roadmap", Icons.Default.Timeline)
        )
    }

    val pillShape = RoundedCornerShape(24.dp)
    val pillBg = if (isDark) Color(0xA60B1325) else Color(0xDEFFFFFF)
    val pillBorder = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                NeonCyan.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White,
                Color(0xFF94A3B8).copy(alpha = 0.45f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = pillShape,
            color = pillBg,
            border = BorderStroke(1.dp, pillBorder),
            tonalElevation = 0.dp,
            shadowElevation = if (isDark) 0.dp else 6.dp
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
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
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                            selectedTextColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                            indicatorColor = if (isDark) NeonCyan.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_${screen.name.lowercase()}")
                    )
                }
            }
        }
    }
}
