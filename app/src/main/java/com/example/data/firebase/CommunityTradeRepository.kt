package com.example.data.firebase

import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.data.model.TradePost
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CommunityTradeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun buildPrivateChatId(uidA: String, uidB: String): String {
        return listOf(uidA.trim(), uidB.trim())
            .sorted()
            .joinToString("_")
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "")
            .take(128)
    }

    fun observeOpenTradePosts(): Flow<List<TradePost>> = flow {
        val path = "trade_posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "open")
                .limit(80)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradePost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserChats(userId: String): Flow<List<TradeChat>> = flow {
        val path = "trade_chats"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", userId)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeChat::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: Long.MAX_VALUE }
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

    fun observeChatMessages(chatId: String, userId: String): Flow<List<TradeMessage>> = flow {
        val path = "trade_chats/$chatId/messages"
        emitAll(
            db.collection("trade_chats")
                .document(chatId)
                .collection("messages")
                .whereArrayContains("participantUids", userId)
                .limit(150)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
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

    suspend fun publishTradePost(
        authorName: String,
        offeredFruits: List<String>,
        wantedFruits: List<String>,
        note: String
    ): Result<Unit> {
        val path = "trade_posts"
        return try {
            val uid = requireUserId()
            val safeOffered = offeredFruits.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(4)
            val safeWanted = wantedFruits.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(4)
            require(safeOffered.isNotEmpty() && safeWanted.isNotEmpty()) {
                "Both offered and wanted fruits are required."
            }
            val safeAuthor = authorName.trim().take(50).ifBlank { "Pirate" }
            val safeNote = note.trim().take(240)

            val docRef = db.collection(path).document()
            docRef.set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to safeAuthor,
                    "offeredFruits" to safeOffered,
                    "wantedFruits" to safeWanted,
                    "note" to safeNote,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun closeTradePost(postId: String): Result<Unit> {
        val safeId = postId.trim()
        val path = "trade_posts/$safeId"
        return try {
            requireUserId()
            require(safeId.isNotBlank()) { "Post ID must not be blank" }
            db.collection("trade_posts").document(safeId).update(
                mapOf(
                    "status" to "closed",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTradePost(postId: String): Result<Unit> {
        val safeId = postId.trim()
        val path = "trade_posts/$safeId"
        return try {
            requireUserId()
            require(safeId.isNotBlank()) { "Post ID must not be blank" }
            db.collection("trade_posts").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun openOrCreatePrivateChat(
        myName: String,
        otherUid: String,
        otherName: String,
        tradeSummary: String
    ): Result<String> {
        val safeOtherUid = otherUid.trim()
        return try {
            val myUid = requireUserId()
            require(safeOtherUid.isNotBlank() && safeOtherUid != myUid) {
                "Cannot create private chat with empty or same user ID."
            }
            val chatId = buildPrivateChatId(myUid, safeOtherUid)
            val path = "trade_chats/$chatId"
            val chatRef = db.collection("trade_chats").document(chatId)
            val existing = chatRef.get().await()

            val participants = listOf(myUid, safeOtherUid).sorted()
            val safeMyName = myName.trim().take(50).ifBlank { "Pirate" }
            val safeOtherName = otherName.trim().take(50).ifBlank { "Trader" }
            val safeSummary = tradeSummary.trim().take(180)
            val namesMap = mapOf(myUid to safeMyName, safeOtherUid to safeOtherName)

            if (!existing.exists()) {
                chatRef.set(
                    mapOf(
                        "participantUids" to participants,
                        "participantNames" to namesMap,
                        "lastMessage" to "",
                        "lastSenderUid" to myUid,
                        "tradeSummary" to safeSummary,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (safeSummary.isNotBlank()) {
                chatRef.update(
                    mapOf(
                        "participantNames" to namesMap,
                        "lastSenderUid" to myUid,
                        "tradeSummary" to safeSummary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "trade_chats")
            Result.failure(e)
        }
    }

    suspend fun sendPrivateMessage(
        chatId: String,
        otherUid: String,
        myName: String,
        otherName: String,
        text: String,
        tradeSummary: String
    ): Result<Unit> {
        val safeChatId = chatId.trim()
        val path = "trade_chats/$safeChatId/messages"
        return try {
            val myUid = requireUserId()
            val safeText = text.trim().take(500)
            require(safeChatId.isNotBlank() && safeText.isNotBlank()) {
                "Message and chat ID must not be empty."
            }
            val safeOtherUid = otherUid.trim()
            require(safeOtherUid.isNotBlank() && safeOtherUid != myUid) {
                "Invalid recipient UID."
            }

            val participants = listOf(myUid, safeOtherUid).sorted()
            val safeMyName = myName.trim().take(50).ifBlank { "Pirate" }
            val safeOtherName = otherName.trim().take(50).ifBlank { "Trader" }
            val namesMap = mapOf(myUid to safeMyName, safeOtherUid to safeOtherName)
            val safeSummary = tradeSummary.trim().take(180)

            val chatRef = db.collection("trade_chats").document(safeChatId)
            val existingChat = chatRef.get().await()
            val msgRef = chatRef.collection("messages").document()

            val batch = db.batch()
            if (!existingChat.exists()) {
                batch.set(
                    chatRef,
                    mapOf(
                        "participantUids" to participants,
                        "participantNames" to namesMap,
                        "lastMessage" to safeText.take(300),
                        "lastSenderUid" to myUid,
                        "tradeSummary" to safeSummary,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    chatRef,
                    mapOf(
                        "participantNames" to namesMap,
                        "lastMessage" to safeText.take(300),
                        "lastSenderUid" to myUid,
                        "tradeSummary" to safeSummary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                msgRef,
                mapOf(
                    "chatId" to safeChatId,
                    "senderUid" to myUid,
                    "senderName" to safeMyName,
                    "participantUids" to participants,
                    "text" to safeText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
