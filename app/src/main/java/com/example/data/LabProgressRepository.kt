package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LabProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAuthenticatedUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Authenticated user changed; refusing cross-user access." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<UserLabProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val docRef = db.collection("users").document(userId)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserLabProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTopicProgress(userId: String): Flow<List<TopicProgress>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val colRef = db.collection("users").document(userId).collection("topicProgress")
        val path = colRef.path
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopicProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeQuizAttempts(userId: String, limitCount: Long = 10L): Flow<List<QuizAttempt>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val colRef = db.collection("users").document(userId).collection("quizAttempts")
        val path = colRef.path
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        photoUrl: String?,
        initialQuizScore: Int,
        initialAnswered: Int,
        initialCompletedTopics: Set<String>,
        initialPlaygroundText: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireAuthenticatedUserId(userId)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeName = displayName.trim().take(80).ifEmpty { "Lab Explorer" }
            val safePhoto = photoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val existing = docRef.get().await()

            if (!existing.exists()) {
                val createPayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "totalQuizScore" to initialQuizScore.coerceIn(0, 1_000_000).toLong(),
                    "totalAnswered" to initialAnswered.coerceIn(0, 100_000).toLong(),
                    "completedTopics" to initialCompletedTopics.map { it.take(64) }.distinct().take(20),
                    "playgroundText" to initialPlaygroundText.take(32),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf<String, Any?>(
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncProgressTotals(
        userId: String,
        totalQuizScore: Int,
        totalAnswered: Int,
        completedTopics: Set<String>,
        playgroundText: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireAuthenticatedUserId(userId)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updatePayload = mapOf<String, Any>(
                "totalQuizScore" to totalQuizScore.coerceIn(0, 1_000_000).toLong(),
                "totalAnswered" to totalAnswered.coerceIn(0, 100_000).toLong(),
                "completedTopics" to completedTopics.map { it.take(64) }.distinct().take(20),
                "playgroundText" to playgroundText.take(32),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncCompletedTopics(
        userId: String,
        completedTopics: Set<String>
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireAuthenticatedUserId(userId)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completedTopics" to completedTopics.map { it.take(64) }.distinct().take(20),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertTopicProgress(
        userId: String,
        topic: String,
        score: Int,
        answered: Int
    ): Result<Unit> {
        val safeTopic = topic.trim().take(50).ifEmpty { "General" }
        val docId = sanitizeTopicDocId(safeTopic)
        var docPath = "users/$userId/topicProgress/$docId"
        return try {
            val uid = requireAuthenticatedUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("topicProgress").document(docId)
            docPath = docRef.path

            val safeScore = score.coerceIn(0, 100_000).toLong()
            val safeAnswered = answered.coerceIn(0, 10_000).toLong()

            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "topic" to safeTopic,
                        "score" to safeScore,
                        "answered" to safeAnswered,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "score" to safeScore,
                        "answered" to safeAnswered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordQuizAttempt(
        userId: String,
        topic: String,
        score: Int,
        totalQuestions: Int
    ): Result<Unit> {
        var docPath = "users/$userId/quizAttempts"
        return try {
            val uid = requireAuthenticatedUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("quizAttempts").document()
            docPath = docRef.path
            val safeTopic = topic.trim().take(50).ifEmpty { "ALL" }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "topic" to safeTopic,
                    "score" to score.coerceIn(0, 1_000).toLong(),
                    "totalQuestions" to totalQuestions.coerceIn(1, 100).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
