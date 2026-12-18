package com.example.ai

import android.util.Log
import com.example.data.AiModelTier
import com.example.data.GroundingSource
import com.example.data.TutorRole
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.LiveGenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.liveAudioConversationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "GeminiLabService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GroundedStreamResult(
    val text: String,
    val modelUsed: String,
    val searchQueries: List<String>,
    val sources: List<GroundingSource>
)

class GeminiLabService {

    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()

    // Dedicated Search-Grounding models lazily initialized on first inference
    private val searchPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            tools = listOf(Tool.googleSearch()),
            systemInstruction = content {
                text(
                    "You are the Digital Code Lab Live Research Engine. Use Google Search to verify up-to-date standards, technical specifications, ASCII/Unicode updates, digital logic protocols, BCD financial uses, LED matrix hardware, and modern Morse code applications. Provide clear, structured answers grounded in current facts."
                )
            }
        )
    }

    private val searchFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            tools = listOf(Tool.googleSearch()),
            systemInstruction = content {
                text(
                    "You are the Digital Code Lab Live Research Engine. Use Google Search to verify up-to-date standards, technical specifications, ASCII/Unicode updates, digital logic protocols, BCD financial uses, LED matrix hardware, and modern Morse code applications. Provide clear, structured answers grounded in current facts."
                )
            }
        )
    }

    @OptIn(PublicPreviewAPI::class)
    private val liveVoiceModel: LiveGenerativeModel by lazy {
        Firebase.ai.liveModel(
            modelName = "gemini-4-live",
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
                inputAudioTranscription = AudioTranscriptionConfig()
                outputAudioTranscription = AudioTranscriptionConfig()
                speechConfig = SpeechConfig(voice = Voice("Aoede"))
            },
            systemInstruction = content {
                text(
                    "You are the real-time Voice Tutor inside Digital Code Lab, an interactive computer science and digital signal laboratory. Speak clearly, concisely, and conversationally. Help the student understand binary numbers, ASCII character encoding, Binary-Coded Decimal (BCD), 16x16 LED matrix multiplexing, Morse code timing, and digital logic gates."
                )
            }
        )
    }

    private fun getOrCreateChatModel(
        modelName: String,
        level: ThinkingLevel,
        role: TutorRole,
        useSearchGrounding: Boolean
    ): GenerativeModel {
        val cacheKey = "${modelName}_${level.ordinal}_${role.name}_$useSearchGrounding"
        return modelCache.getOrPut(cacheKey) {
            val toolsList = if (useSearchGrounding) listOf(Tool.googleSearch()) else emptyList()
            Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                },
                tools = toolsList,
                systemInstruction = content {
                    text(role.systemPrompt)
                }
            )
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        onFallbackTriggered: () -> Unit = {},
        block: suspend (GenerativeModel, Boolean) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, false) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over to 3.5 Flash-Lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over to 3.5 Flash-Lite", e)
        }
        onFallbackTriggered()
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, true) }
    }

    suspend fun sendChatStream(
        history: List<Content>,
        userMessage: String,
        tier: AiModelTier,
        role: TutorRole,
        useSearchGrounding: Boolean,
        onChunk: (partialText: String, queries: List<String>, sources: List<GroundingSource>, modelUsed: String) -> Unit
    ): GroundedStreamResult {
        val primaryLevel = if (tier == AiModelTier.FAST) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
        val primary = getOrCreateChatModel(tier.modelName, primaryLevel, role, useSearchGrounding)
        val fallback = getOrCreateChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, role, useSearchGrounding)

        return runWithFallback(
            primary = primary,
            fallback = fallback
        ) { model, isFallback ->
            val modelLabel = if (isFallback) AiModelTier.FAST.fullLabel else tier.fullLabel
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            val collectedQueries = linkedSetOf<String>()
            val collectedSources = linkedMapOf<String, GroundingSource>()

            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
                val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
                if (grounding != null) {
                    collectedQueries.addAll(grounding.webSearchQueries)
                    grounding.groundingChunks.forEach { gc ->
                        val web = gc.web
                        val uri = web?.uri
                        if (!uri.isNullOrBlank()) {
                            val domain = web.domain.orEmpty()
                            val title = web.title?.takeIf { it.isNotBlank() } ?: domain.ifBlank { uri }
                            collectedSources[uri] = GroundingSource(
                                title = title,
                                domain = domain,
                                uri = uri
                            )
                        }
                    }
                }
                if (accumulated.isNotEmpty() || collectedSources.isNotEmpty()) {
                    onChunk(
                        accumulated.toString(),
                        collectedQueries.toList(),
                        collectedSources.values.toList(),
                        modelLabel
                    )
                }
            }

            GroundedStreamResult(
                text = accumulated.toString(),
                modelUsed = modelLabel,
                searchQueries = collectedQueries.toList(),
                sources = collectedSources.values.toList()
            )
        }
    }

    suspend fun searchGroundedStream(
        query: String,
        onChunk: (partialText: String, queries: List<String>, sources: List<GroundingSource>, modelUsed: String) -> Unit
    ): GroundedStreamResult {
        return runWithFallback(
            primary = searchPrimaryModel,
            fallback = searchFallbackModel
        ) { model, isFallback ->
            val modelLabel = if (isFallback) "3.5 Flash-Lite (Fallback)" else "4 Hydrogen + Google Search"
            val accumulated = StringBuilder()
            val collectedQueries = linkedSetOf<String>()
            val collectedSources = linkedMapOf<String, GroundingSource>()

            model.generateContentStream(query).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
                val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
                if (grounding != null) {
                    collectedQueries.addAll(grounding.webSearchQueries)
                    grounding.groundingChunks.forEach { gc ->
                        val web = gc.web
                        val uri = web?.uri
                        if (!uri.isNullOrBlank()) {
                            val domain = web.domain.orEmpty()
                            val title = web.title?.takeIf { it.isNotBlank() } ?: domain.ifBlank { uri }
                            collectedSources[uri] = GroundingSource(
                                title = title,
                                domain = domain,
                                uri = uri
                            )
                        }
                    }
                }
                if (accumulated.isNotEmpty() || collectedSources.isNotEmpty()) {
                    onChunk(
                        accumulated.toString(),
                        collectedQueries.toList(),
                        collectedSources.values.toList(),
                        modelLabel
                    )
                }
            }

            GroundedStreamResult(
                text = accumulated.toString(),
                modelUsed = modelLabel,
                searchQueries = collectedQueries.toList(),
                sources = collectedSources.values.toList()
            )
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun startLiveVoiceSession(
        onTranscription: (userText: String?, modelText: String?) -> Unit,
        onGoAway: (String) -> Unit
    ): LiveSession {
        val session = liveVoiceModel.connect()
        val config = liveAudioConversationConfig {
            enableInterruptions = true
            transcriptHandler = { inputTranscription, outputTranscription ->
                val inText = inputTranscription?.text?.takeIf { it.isNotBlank() }
                val outText = outputTranscription?.text?.takeIf { it.isNotBlank() }
                if (inText != null || outText != null) {
                    onTranscription(inText, outText)
                }
            }
            goAwayHandler = { goAway ->
                onGoAway("Live session closing soon (${goAway.timeLeft}).")
            }
        }
        session.startAudioConversation(config)
        return session
    }
}
