package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ADMIN_EMAIL
import com.example.model.CloudExamAttempt
import com.example.model.CloudQuestionSet
import com.example.model.ExamQuestion
import com.example.model.ExamResultSummary
import com.example.model.ExamSection
import com.example.model.questionBankToFirestoreList
import com.google.firebase.Firebase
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

class ExamCloudRepository(private val db: FirebaseFirestore) {

  constructor(
    context: Context
  ) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Please sign in with Google to sync question sets.")
  }

  fun isCurrentUserAdmin(): Boolean {
    val user = auth.currentUser ?: return false
    return user.isEmailVerified && user.email?.equals(ADMIN_EMAIL, ignoreCase = true) == true
  }

  fun currentUserEmail(): String = auth.currentUser?.email.orEmpty()

  fun currentUserDisplayName(): String =
    auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
      ?: auth.currentUser?.email?.substringBefore("@")
      ?: "Candidate"

  fun observePublishedQuestionSets(): Flow<List<CloudQuestionSet>> = flow {
    val uid = requireUserId()
    val path = "question_sets"
    emitAll(
      db.collection(path)
        .whereEqualTo("published", true)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CloudQuestionSet::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun refreshPublishedQuestionSets(): Result<List<CloudQuestionSet>> {
    val path = "question_sets"
    return try {
      requireUserId()
      val snapshot = db.collection(path).whereEqualTo("published", true).get().await()
      val sets =
        snapshot
          .toObjects(
            CloudQuestionSet::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
      Result.success(sets)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  suspend fun publishQuestionSet(
    title: String,
    description: String,
    bank: Map<ExamSection, List<ExamQuestion>>,
    existingSetId: String? = null,
  ): Result<String> {
    var docPath = "question_sets"
    return try {
      val uid = requireUserId()
      if (!isCurrentUserAdmin()) {
        return Result.failure(SecurityException("Only the app admin ($ADMIN_EMAIL) can publish sets."))
      }
      val cleanTitle = title.trim()
      require(cleanTitle.length in 2..100) {
        "Question set title must be between 2 and 100 characters."
      }
      val cleanDesc = description.trim()
      require(cleanDesc.length <= 300) {
        "Description must be 300 characters or fewer."
      }

      val questionMaps = questionBankToFirestoreList(bank)
      require(questionMaps.size in 1..80) {
        "Question set must contain between 1 and 80 questions."
      }

      val colRef = db.collection("question_sets")
      if (existingSetId.isNullOrBlank()) {
        val docRef = colRef.document()
        docPath = docRef.path
        val payload =
          buildMap<String, Any> {
            put("title", cleanTitle)
            if (cleanDesc.isNotBlank()) {
              put("description", cleanDesc)
            }
            put("published", true)
            put("questionCount", questionMaps.size)
            put("createdByUid", uid)
            put("createdByEmail", ADMIN_EMAIL)
            put("questions", questionMaps)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.set(payload).await()
        Result.success(docRef.id)
      } else {
        val docRef = colRef.document(existingSetId)
        docPath = docRef.path
        val updatePayload =
          buildMap<String, Any> {
            put("title", cleanTitle)
            if (cleanDesc.isNotBlank()) {
              put("description", cleanDesc)
            } else {
              put("description", FieldValue.delete())
            }
            put("published", true)
            put("questionCount", questionMaps.size)
            put("questions", questionMaps)
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.update(updatePayload).await()
        Result.success(docRef.id)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteQuestionSet(setId: String): Result<Unit> {
    var docPath = "question_sets/$setId"
    return try {
      requireUserId()
      if (!isCurrentUserAdmin()) {
        return Result.failure(SecurityException("Only the app admin ($ADMIN_EMAIL) can delete sets."))
      }
      require(setId.isNotBlank()) { "Invalid question set ID." }
      val docRef = db.collection("question_sets").document(setId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeUserAttempts(): Flow<List<CloudExamAttempt>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/attempts"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("attempts")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CloudExamAttempt::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
            .take(20)
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveAttempt(
    questionSetId: String,
    questionSetTitle: String,
    summary: ExamResultSummary,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attempts"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("attempts").document()
      docPath = docRef.path
      val safeSetId = questionSetId.trim().take(128).ifBlank { "default_sample" }
      val safeTitle = questionSetTitle.trim().take(120).ifBlank { "SSC CBT Mock Set" }
      val payload =
        mapOf(
          "userId" to uid,
          "questionSetId" to safeSetId,
          "questionSetTitle" to safeTitle,
          "totalQuestions" to summary.totalQuestions.coerceIn(1, 80),
          "attempted" to summary.attempted.coerceIn(0, 80),
          "correct" to summary.correct.coerceIn(0, 80),
          "wrong" to summary.wrong.coerceIn(0, 80),
          "unattempted" to summary.unattempted.coerceIn(0, 80),
          "totalScore" to summary.totalScore.coerceIn(-20.0, 160.0),
          "maxScore" to summary.maxScore.coerceIn(0.0, 160.0),
          "accuracyPercent" to summary.accuracyPercent.coerceIn(0.0, 100.0),
          "totalTimeUsedSeconds" to summary.totalTimeUsedSeconds.coerceIn(0, 7200),
          "createdAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }
}
