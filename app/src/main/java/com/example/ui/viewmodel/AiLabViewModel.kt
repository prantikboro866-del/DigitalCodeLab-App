package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiLabService
import com.example.data.AiLabTab
import com.example.data.AiModelTier
import com.example.data.ChatMessage
import com.example.data.GroundingSource
import com.example.data.LiveTranscriptEntry
import com.example.data.LiveVoiceStatus
import com.example.data.TutorRole
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AiLabViewModel"

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Streaming(
        val query: String,
        val answer: String,
        val modelUsed: String,
        val searchQueries: List<String>,
        val sources: List<GroundingSource>
    ) : SearchUiState
    data class Success(
        val query: String,
        val answer: String,
        val modelUsed: String,
        val searchQueries: List<String>,
        val sources: List<GroundingSource>
    ) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

data class AiLabUiState(
    val activeTab: AiLabTab = AiLabTab.CHAT,

    // Multi-turn Chatbot State
    val selectedTier: AiModelTier = AiModelTier.GENERAL,
    val selectedRole: TutorRole = TutorRole.LAB_PROFESSOR,
    val chatSearchGroundingEnabled: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome_msg",
            isUser = false,
            text = "Welcome to the Digital Code Lab AI Tutor. Select a reasoning tier (Fast, General, Complex, or Deep), customize my role, or toggle Google Search grounding to explore binary, ASCII, BCD, LED matrices, Morse signals, and logic circuits.",
            modelLabel = "4 Hydrogen"
        )
    ),
    val chatInput: String = "",
    val isChatLoading: Boolean = false,
    val chatError: String? = null,

    // Search Grounding State
    val searchInput: String = "",
    val searchState: SearchUiState = SearchUiState.Idle,

    // Gemini Live Voice State
    val voiceStatus: LiveVoiceStatus = LiveVoiceStatus.DISCONNECTED,
    val voiceTranscripts: List<LiveTranscriptEntry> = emptyList(),
    val voiceError: String? = null,
    val voiceInfoBanner: String? = null
)

class AiLabViewModel : ViewModel() {

    private val aiService = GeminiLabService()

    private val _uiState = MutableStateFlow(AiLabUiState())
    val uiState: StateFlow<AiLabUiState> = _uiState.asStateFlow()

    // Explicit SDK conversation history for multi-turn startChat()
    private val sdkChatHistory = mutableListOf<Content>()
    private var chatJob: Job? = null
    private var searchJob: Job? = null
    private var liveConnectJob: Job? = null
    @OptIn(PublicPreviewAPI::class)
    private var liveSession: LiveSession? = null

    fun selectTab(tab: AiLabTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectModelTier(tier: AiModelTier) {
        _uiState.update { it.copy(selectedTier = tier, chatError = null) }
    }

    fun selectTutorRole(role: TutorRole) {
        _uiState.update { it.copy(selectedRole = role, chatError = null) }
    }

    fun toggleChatSearchGrounding() {
        _uiState.update {
            it.copy(chatSearchGroundingEnabled = !it.chatSearchGroundingEnabled, chatError = null)
        }
    }

    fun setChatInput(text: String) {
        _uiState.update { it.copy(chatInput = text) }
    }

    fun clearChatHistory() {
        chatJob?.cancel()
        sdkChatHistory.clear()
        _uiState.update {
            it.copy(
                isChatLoading = false,
                chatError = null,
                chatMessages = listOf(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = "Conversation cleared. Ask me anything about ASCII, BCD, 16×16 matrices, Morse timing, binary arithmetic, or digital logic!",
                        modelLabel = it.selectedTier.fullLabel
                    )
                )
            )
        }
    }

    fun sendChatMessage(overridePrompt: String? = null) {
        val prompt = (overridePrompt ?: _uiState.value.chatInput).trim()
        if (prompt.isEmpty() || _uiState.value.isChatLoading) return

        val stateSnapshot = _uiState.value
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderAssistant = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            modelLabel = stateSnapshot.selectedTier.fullLabel,
            isStreaming = true
        )

        _uiState.update {
            it.copy(
                chatInput = if (overridePrompt == null) "" else it.chatInput,
                chatMessages = it.chatMessages + userMsg + placeholderAssistant,
                isChatLoading = true,
                chatError = null
            )
        }

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                val result = aiService.sendChatStream(
                    history = sdkChatHistory.toList(),
                    userMessage = prompt,
                    tier = stateSnapshot.selectedTier,
                    role = stateSnapshot.selectedRole,
                    useSearchGrounding = stateSnapshot.chatSearchGroundingEnabled
                ) { partialText, queries, sources, modelUsed ->
                    _uiState.update { current ->
                        current.copy(
                            chatMessages = current.chatMessages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(
                                        text = partialText,
                                        modelLabel = modelUsed,
                                        searchQueries = queries,
                                        sources = sources,
                                        isStreaming = true
                                    )
                                } else msg
                            }
                        )
                    }
                }

                if (result.text.isNotBlank()) {
                    sdkChatHistory.add(content("user") { text(prompt) })
                    sdkChatHistory.add(content("model") { text(result.text) })
                    _uiState.update { current ->
                        current.copy(
                            isChatLoading = false,
                            chatMessages = current.chatMessages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(
                                        text = result.text,
                                        modelLabel = result.modelUsed,
                                        searchQueries = result.searchQueries,
                                        sources = result.sources,
                                        isStreaming = false
                                    )
                                } else msg
                            }
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(
                            isChatLoading = false,
                            chatError = "Model returned an empty response.",
                            chatMessages = current.chatMessages.filterNot { it.id == assistantMsgId }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat request timed out after fallback", e)
                _uiState.update { current ->
                    current.copy(
                        isChatLoading = false,
                        chatError = "Request timed out. Please try again or switch to Fast mode.",
                        chatMessages = current.chatMessages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                _uiState.update { current ->
                    current.copy(
                        isChatLoading = false,
                        chatError = e.localizedMessage ?: "Failed to reach Gemini AI.",
                        chatMessages = current.chatMessages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it }
                    )
                }
            }
        }
    }

    // --- GOOGLE SEARCH GROUNDING ACTIONS ---
    fun setSearchInput(query: String) {
        _uiState.update { it.copy(searchInput = query) }
    }

    fun performSearchGrounding(overrideQuery: String? = null) {
        val query = (overrideQuery ?: _uiState.value.searchInput).trim()
        if (query.isEmpty()) return

        _uiState.update {
            it.copy(
                searchInput = query,
                searchState = SearchUiState.Loading
            )
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                val result = aiService.searchGroundedStream(query) { partial, queries, sources, modelUsed ->
                    if (partial.isNotBlank()) {
                        _uiState.update {
                            it.copy(
                                searchState = SearchUiState.Streaming(
                                    query = query,
                                    answer = partial,
                                    modelUsed = modelUsed,
                                    searchQueries = queries,
                                    sources = sources
                                )
                            )
                        }
                    }
                }

                if (result.text.isNotBlank()) {
                    _uiState.update {
                        it.copy(
                            searchState = SearchUiState.Success(
                                query = query,
                                answer = result.text,
                                modelUsed = result.modelUsed,
                                searchQueries = result.searchQueries,
                                sources = result.sources
                            )
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(searchState = SearchUiState.Error("Search grounding returned an empty response."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Search grounding timed out", e)
                _uiState.update {
                    it.copy(searchState = SearchUiState.Error("Search request timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Search grounding failed", e)
                _uiState.update {
                    it.copy(
                        searchState = SearchUiState.Error(
                            e.localizedMessage ?: "Google Search grounding failed."
                        )
                    )
                }
            }
        }
    }

    // --- GEMINI LIVE VOICE CONVERSATION ACTIONS ---
    @OptIn(PublicPreviewAPI::class)
    fun startLiveVoice() {
        val current = _uiState.value.voiceStatus
        if (current == LiveVoiceStatus.CONNECTING || current == LiveVoiceStatus.ACTIVE) return

        _uiState.update {
            it.copy(
                voiceStatus = LiveVoiceStatus.CONNECTING,
                voiceError = null,
                voiceInfoBanner = null
            )
        }

        liveConnectJob?.cancel()
        liveConnectJob = viewModelScope.launch {
            try {
                val session = aiService.startLiveVoiceSession(
                    onTranscription = { userText, modelText ->
                        _uiState.update { state ->
                            val updated = state.voiceTranscripts.toMutableList()
                            if (!userText.isNullOrBlank()) {
                                appendOrMergeTranscript(updated, "You", userText)
                            }
                            if (!modelText.isNullOrBlank()) {
                                appendOrMergeTranscript(updated, "Gemini 4 Live", modelText)
                            }
                            state.copy(voiceTranscripts = updated)
                        }
                    },
                    onGoAway = { warning ->
                        _uiState.update { it.copy(voiceInfoBanner = warning) }
                    }
                )
                liveSession = session
                _uiState.update {
                    it.copy(
                        voiceStatus = LiveVoiceStatus.ACTIVE,
                        voiceInfoBanner = "Connected to gemini-4-live. Speak naturally — interruptions enabled."
                    )
                }
            } catch (e: CancellationException) {
                runCatching { liveSession?.stopAudioConversation() }
                runCatching { liveSession?.close() }
                liveSession = null
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start Gemini Live voice session", e)
                liveSession = null
                _uiState.update {
                    it.copy(
                        voiceStatus = LiveVoiceStatus.ERROR,
                        voiceError = e.localizedMessage ?: "Unable to start Gemini Live voice conversation."
                    )
                }
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun sendVoiceContext(contextMessage: String) {
        val session = liveSession ?: return
        viewModelScope.launch {
            try {
                session.send(contextMessage)
                _uiState.update { state ->
                    val updated = state.voiceTranscripts + LiveTranscriptEntry(
                        id = UUID.randomUUID().toString(),
                        speaker = "Lab Context",
                        text = contextMessage
                    )
                    state.copy(voiceTranscripts = updated)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send context to LiveSession", e)
                _uiState.update { it.copy(voiceError = e.localizedMessage ?: "Failed to send context.") }
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun stopLiveVoice() {
        liveConnectJob?.cancel()
        liveConnectJob = null
        val session = liveSession
        liveSession = null
        viewModelScope.launch {
            try {
                session?.stopAudioConversation()
                session?.close()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping LiveSession", e)
            } finally {
                _uiState.update {
                    it.copy(
                        voiceStatus = LiveVoiceStatus.DISCONNECTED,
                        voiceInfoBanner = null
                    )
                }
            }
        }
    }

    fun clearVoiceTranscripts() {
        _uiState.update { it.copy(voiceTranscripts = emptyList(), voiceError = null) }
    }

    private fun appendOrMergeTranscript(
        list: MutableList<LiveTranscriptEntry>,
        speaker: String,
        chunk: String
    ) {
        val last = list.lastOrNull()
        if (last != null && last.speaker == speaker) {
            list[list.lastIndex] = last.copy(text = (last.text + chunk).trimStart())
        } else {
            list.add(
                LiveTranscriptEntry(
                    id = UUID.randomUUID().toString(),
                    speaker = speaker,
                    text = chunk.trimStart()
                )
            )
        }
    }

    @OptIn(PublicPreviewAPI::class)
    override fun onCleared() {
        super.onCleared()
        chatJob?.cancel()
        searchJob?.cancel()
        liveConnectJob?.cancel()
        val session = liveSession
        liveSession = null
        if (session != null) {
            try {
                session.stopAudioConversation()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to stop LiveSession in onCleared", e)
            }
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                runCatching { session.close() }
            }
        }
    }
}
