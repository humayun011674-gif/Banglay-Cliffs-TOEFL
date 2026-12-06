package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Cloud persistence repository backed by the provisioned named Firestore database.
 * Enforces owner-scoped paths and strict alignment with firestore.rules.
 */
class FirestoreRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in to access Neural Web cloud data.")

    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun notesCollection(uid: String) = userDocRef(uid).collection("notes")
    private fun errorLogsCollection(uid: String) = userDocRef(uid).collection("errorLogs")
    private fun mnemonicsCollection(uid: String) = userDocRef(uid).collection("mnemonics")

    private fun generateSafeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    fun observeProfile(uid: String): Flow<Result<UserProfile?>> =
        userDocRef(uid)
            .snapshots()
            .map { snapshot ->
                Result.success(if (snapshot.exists()) snapshot.toUserProfileOrNull() else null)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val wrapped = handleFirestoreError(
                    e as? Exception ?: Exception(e),
                    OperationType.GET,
                    "users/$uid"
                )
                emit(Result.failure(wrapped))
            }

    fun observeNotes(uid: String): Flow<Result<List<StudyNote>>> =
        notesCollection(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toStudyNoteOrNull() }
                Result.success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val wrapped = handleFirestoreError(
                    e as? Exception ?: Exception(e),
                    OperationType.LIST,
                    "users/$uid/notes"
                )
                emit(Result.failure(wrapped))
            }

    fun observeErrorLogs(uid: String): Flow<Result<List<ErrorLogEntry>>> =
        errorLogsCollection(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toErrorLogOrNull() }
                Result.success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val wrapped = handleFirestoreError(
                    e as? Exception ?: Exception(e),
                    OperationType.LIST,
                    "users/$uid/errorLogs"
                )
                emit(Result.failure(wrapped))
            }

    fun observeMnemonics(uid: String): Flow<Result<List<MnemonicRegisterEntry>>> =
        mnemonicsCollection(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toMnemonicEntryOrNull() }
                Result.success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val wrapped = handleFirestoreError(
                    e as? Exception ?: Exception(e),
                    OperationType.LIST,
                    "users/$uid/mnemonics"
                )
                emit(Result.failure(wrapped))
            }

    /**
     * Initializes the user's Learner Anchor Profile and seeds the two flagship BCS starter
     * chapters on first sign-in so the library is immediately rich and interactive.
     */
    suspend fun ensureStarterSeeded(): Result<Unit> = runCatching {
        val uid = requireUserId()
        val profileRef = userDocRef(uid)
        val snap = profileRef.get().await()
        if (snap.exists() && snap.getBoolean("starterSeeded") == true) {
            return@runCatching
        }

        val nowMs = System.currentTimeMillis()
        val langNote = StarterNotes.buildLanguageMovementNote(uid, nowMs)
        val bloodNote = StarterNotes.buildBloodGroupsNote(uid, nowMs)
        val starterMnemonics = StarterNotes.starterMnemonics(uid)

        val batch = db.batch()
        if (!snap.exists()) {
            val defaultProfile = StarterNotes.defaultProfile(uid)
            batch.set(profileRef, defaultProfile.toCreateMap(uid))
        } else {
            batch.update(
                profileRef,
                mapOf(
                    "starterSeeded" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        val existingNotes = notesCollection(uid).limit(1).get().await()
        if (existingNotes.isEmpty) {
            batch.set(
                notesCollection(uid).document(StarterNotes.LANGUAGE_MOVEMENT_ID),
                langNote.toCreateMap(uid)
            )
            batch.set(
                notesCollection(uid).document(StarterNotes.BLOOD_GROUPS_ID),
                bloodNote.toCreateMap(uid)
            )
            starterMnemonics.forEach { (mnId, entry) ->
                batch.set(
                    mnemonicsCollection(uid).document(mnId),
                    entry.toCreateMap(uid)
                )
            }
        }

        batch.commit().await()
        Log.d("FirestoreRepository", "Starter BCS chapters & profile seeded for $uid")
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.WRITE, "users/starterSeed")
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = userDocRef(uid)
        val exists = ref.get().await().exists()
        if (exists) {
            ref.update(profile.copy(starterSeeded = true).toUpdateMap()).await()
        } else {
            ref.set(profile.copy(starterSeeded = true).toCreateMap(uid)).await()
        }
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.UPDATE, "users/profile")
    }

    suspend fun saveGeneratedNote(note: StudyNote, daysLeft: Int): Result<String> = runCatching {
        val uid = requireUserId()
        val noteId = generateSafeId("note")
        val nextReview = SpacedRevisionCalculator.computeNextReviewEpochMs(
            reviewCount = 0,
            daysLeft = daysLeft
        )
        val noteWithSchedule = note.copy(
            id = noteId,
            userId = uid,
            reviewCount = 0,
            nextReviewEpochMs = nextReview
        )

        val batch = db.batch()
        batch.set(notesCollection(uid).document(noteId), noteWithSchedule.toCreateMap(uid))

        // Auto-register extracted mnemonics in the user's cross-topic Mnemonic Register
        noteWithSchedule.mnemonics.take(6).forEachIndexed { idx, mn ->
            if (mn.device.isNotBlank() && mn.encodes.isNotBlank()) {
                val mnId = "${noteId}_mn_$idx"
                val entry = MnemonicRegisterEntry(
                    id = mnId,
                    userId = uid,
                    noteId = noteId,
                    subjectId = noteWithSchedule.subjectId,
                    topicTitle = noteWithSchedule.topicTitle,
                    device = mn.device,
                    encodes = mn.encodes,
                    score = mn.score
                )
                batch.set(mnemonicsCollection(uid).document(mnId), entry.toCreateMap(uid))
            }
        }

        batch.commit().await()
        noteId
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.CREATE, "users/notes")
    }

    suspend fun completeNoteReview(note: StudyNote, daysLeft: Int): Result<Unit> = runCatching {
        val uid = requireUserId()
        val nextCount = (note.reviewCount + 1).coerceAtMost(50)
        val nextDue = SpacedRevisionCalculator.computeNextReviewEpochMs(
            reviewCount = nextCount,
            daysLeft = daysLeft
        )
        notesCollection(uid).document(note.id).update(
            mapOf(
                "reviewCount" to nextCount,
                "nextReviewEpochMs" to nextDue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.UPDATE, "users/notes/${note.id}")
    }

    suspend fun deleteNote(noteId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        notesCollection(uid).document(noteId).delete().await()
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.DELETE, "users/notes/$noteId")
    }

    suspend fun addErrorLog(entry: ErrorLogEntry): Result<String> = runCatching {
        val uid = requireUserId()
        val errorId = generateSafeId("err")
        errorLogsCollection(uid).document(errorId).set(entry.toCreateMap(uid)).await()
        errorId
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.CREATE, "users/errorLogs")
    }

    suspend fun updateErrorLogProgress(
        errorId: String,
        reasonCode: String,
        consecutiveCorrect: Int
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        errorLogsCollection(uid).document(errorId).update(
            mapOf(
                "reasonCode" to ErrorReasonCode.fromCode(reasonCode).code,
                "consecutiveCorrect" to consecutiveCorrect.coerceIn(0, 10),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.UPDATE, "users/errorLogs/$errorId")
    }

    suspend fun deleteErrorLog(errorId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        errorLogsCollection(uid).document(errorId).delete().await()
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.DELETE, "users/errorLogs/$errorId")
    }

    suspend fun deleteMnemonic(mnemonicId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        mnemonicsCollection(uid).document(mnemonicId).delete().await()
        Unit
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e as? Exception ?: Exception(e), OperationType.DELETE, "users/mnemonics/$mnemonicId")
    }
}
