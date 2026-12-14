package com.example.data.firebase

import com.example.data.model.CustomTradeValue
import com.example.data.model.StockHistoryEntry
import com.example.data.model.StockSnapshot
import com.example.data.model.UserPreferences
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

class UserPreferencesRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePreferences(userId: String): Flow<UserPreferences> = flow {
        val path = "users/$userId/preferences/settings"
        emitAll(
            db.collection("users").document(userId)
                .collection("preferences").document("settings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserPreferences::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: UserPreferences(userId = userId)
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

    suspend fun savePreferences(userId: String, prefs: UserPreferences): Result<Unit> {
        val path = "users/$userId/preferences/settings"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }

            val docRef = db.collection("users").document(userId)
                .collection("preferences").document("settings")

            val existing = docRef.get().await()
            val sanitizedFavorites = prefs.favoriteFruits.distinct().take(100)
            val sanitizedAlerts = prefs.alertFruits.distinct().take(100)
            val sanitizedLang = if (prefs.language == "en") "en" else "es"
            val sanitizedNormalHours = prefs.normalIntervalHours.coerceIn(1L, 24L)
            val sanitizedMirageHours = prefs.mirageIntervalHours.coerceIn(1L, 24L)
            val sanitizedEmail = prefs.alertEmail.trim().take(120)
            val sanitizedEventLabel = prefs.eventLabel.trim().take(60)
            val sanitizedStockUrl = prefs.stockApiUrl.trim().take(500)
            val sanitizedAllFruitsUrl = prefs.allFruitsApiUrl.trim().take(500)
            val sanitizedValuesUrl = prefs.tradingValuesUrl.trim().take(500)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "language" to sanitizedLang,
                        "notificationsEnabled" to prefs.notificationsEnabled,
                        "alarmSoundEnabled" to prefs.alarmSoundEnabled,
                        "notifyAllUpdates" to prefs.notifyAllUpdates,
                        "alertEmail" to sanitizedEmail,
                        "normalIntervalHours" to sanitizedNormalHours,
                        "mirageIntervalHours" to sanitizedMirageHours,
                        "eventLabel" to sanitizedEventLabel,
                        "eventTargetEpochMs" to prefs.eventTargetEpochMs.coerceAtLeast(0L),
                        "stockApiUrl" to sanitizedStockUrl,
                        "allFruitsApiUrl" to sanitizedAllFruitsUrl,
                        "tradingValuesUrl" to sanitizedValuesUrl,
                        "favoriteFruits" to sanitizedFavorites,
                        "alertFruits" to sanitizedAlerts,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "language" to sanitizedLang,
                        "notificationsEnabled" to prefs.notificationsEnabled,
                        "alarmSoundEnabled" to prefs.alarmSoundEnabled,
                        "notifyAllUpdates" to prefs.notifyAllUpdates,
                        "alertEmail" to sanitizedEmail,
                        "normalIntervalHours" to sanitizedNormalHours,
                        "mirageIntervalHours" to sanitizedMirageHours,
                        "eventLabel" to sanitizedEventLabel,
                        "eventTargetEpochMs" to prefs.eventTargetEpochMs.coerceAtLeast(0L),
                        "stockApiUrl" to sanitizedStockUrl,
                        "allFruitsApiUrl" to sanitizedAllFruitsUrl,
                        "tradingValuesUrl" to sanitizedValuesUrl,
                        "favoriteFruits" to sanitizedFavorites,
                        "alertFruits" to sanitizedAlerts,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeStockHistory(userId: String): Flow<List<StockHistoryEntry>> = flow {
        val path = "users/$userId/stock_history"
        emitAll(
            db.collection("users").document(userId)
                .collection("stock_history")
                .orderBy("recordedAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StockHistoryEntry::class.java,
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

    suspend fun recordStockHistory(userId: String, snapshot: StockSnapshot): Result<Unit> {
        val path = "users/$userId/stock_history"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val normalList = snapshot.normalStockNames.sorted().take(50)
            val mirageList = snapshot.mirageStockNames.sorted().take(50)
            if (normalList.isEmpty() && mirageList.isEmpty()) {
                return Result.success(Unit)
            }
            val docRef = db.collection("users").document(uid)
                .collection("stock_history").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "sourceStatus" to snapshot.status.name.lowercase(),
                    "normalFruits" to normalList,
                    "mirageFruits" to mirageList,
                    "apiUpdatedAt" to (snapshot.apiStockTimestamp ?: "").take(100),
                    "recordedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp()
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

    fun observeCustomValues(userId: String): Flow<List<CustomTradeValue>> = flow {
        val path = "users/$userId/custom_values"
        emitAll(
            db.collection("users").document(userId)
                .collection("custom_values")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomTradeValue::class.java,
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

    suspend fun saveCustomTradeValue(
        userId: String,
        fruitKey: String,
        fruitName: String,
        tradeValue: Long,
        demand: String,
        trend: String
    ): Result<Unit> {
        val sanitizedKey = fruitKey.replace(Regex("[^a-zA-Z0-9_-]"), "").take(60)
        val path = "users/$userId/custom_values/$sanitizedKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(sanitizedKey.isNotBlank()) { "Fruit key must not be blank" }
            val safeName = fruitName.trim().take(60)
            require(safeName.isNotBlank()) { "Fruit name must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("custom_values").document(sanitizedKey)
            val existing = docRef.get().await()
            val safeDemand = demand.trim().take(30).ifBlank { "Medium" }
            val safeTrend = trend.trim().take(30).ifBlank { "Stable" }
            val safeValue = tradeValue.coerceAtLeast(0L)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "fruitName" to safeName,
                        "tradeValue" to safeValue,
                        "demand" to safeDemand,
                        "trend" to safeTrend,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fruitName" to safeName,
                        "tradeValue" to safeValue,
                        "demand" to safeDemand,
                        "trend" to safeTrend,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
