package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BugCategory
import com.example.model.BugReport
import com.example.model.BugSeverity
import com.example.model.BugStatus
import com.example.model.DeviceDiagnostics
import com.example.model.buildBugReportCreatePayload
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class BugReportRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeReports(currentUserId: String, isAdmin: Boolean): Flow<List<BugReport>> {
        val query = if (isAdmin) {
            db.collection(COLLECTION_BUG_REPORTS)
        } else {
            db.collection(COLLECTION_BUG_REPORTS)
                .whereEqualTo("reporterUid", currentUserId)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                BugReport::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    suspend fun submitReport(
        title: String,
        description: String,
        stepsToReproduce: String,
        category: BugCategory,
        severity: BugSeverity,
        diagnostics: DeviceDiagnostics,
        attachmentAttached: Boolean
    ): Result<String> {
        val reportId = "bug_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "$COLLECTION_BUG_REPORTS/$reportId"
        return try {
            val user = auth.currentUser
                ?: error("Sign in with Google before submitting a bug report.")
            val cleanTitle = title.trim()
            val cleanDescription = description.trim()
            require(cleanTitle.length in 3..120) {
                "Summary must be between 3 and 120 characters."
            }
            require(cleanDescription.length in 5..2000) {
                "Description must be at least 5 characters."
            }

            val payload = buildBugReportCreatePayload(
                reporterUid = user.uid,
                reporterName = user.displayName ?: user.email?.substringBefore("@") ?: "Release Tester",
                reporterEmail = user.email.orEmpty(),
                title = cleanTitle,
                description = cleanDescription,
                stepsToReproduce = stepsToReproduce,
                category = category,
                severity = severity,
                diagnostics = diagnostics,
                attachmentAttached = attachmentAttached
            )

            db.collection(COLLECTION_BUG_REPORTS)
                .document(reportId)
                .set(payload)
                .await()

            Result.success(reportId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun triageReport(
        reportId: String,
        newStatus: BugStatus,
        triageNote: String
    ): Result<Unit> {
        val docPath = "$COLLECTION_BUG_REPORTS/$reportId"
        return try {
            val user = auth.currentUser
                ?: error("Sign in required to triage bug reports.")
            check(isReleaseAdmin(user)) {
                "Only verified release admins can update ticket status."
            }
            require(reportId.isNotBlank()) { "Ticket ID is required." }

            db.collection(COLLECTION_BUG_REPORTS)
                .document(reportId)
                .update(
                    mapOf(
                        "status" to newStatus.code,
                        "triageNote" to triageNote.trim().take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReport(reportId: String): Result<Unit> {
        val docPath = "$COLLECTION_BUG_REPORTS/$reportId"
        return try {
            auth.currentUser ?: error("Sign in required to withdraw a ticket.")
            require(reportId.isNotBlank()) { "Ticket ID is required." }

            db.collection(COLLECTION_BUG_REPORTS)
                .document(reportId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_BUG_REPORTS = "bugReports"
    }
}
