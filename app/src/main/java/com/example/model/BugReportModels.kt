package com.example.model

import android.os.Build
import androidx.annotation.Keep
import com.example.BuildConfig
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BugCategory(val code: String, val label: String) {
    BENDING_CALC("BENDING_CALC", "Bending Math"),
    DIAGRAMS("DIAGRAMS", "CAD Diagrams"),
    PANELS("PANELS", "Panel Colors"),
    PULLING("PULLING", "Pulling Notes"),
    PROJECTS("PROJECTS", "Projects"),
    THEME_UI("THEME_UI", "Light / Dark UI"),
    CRASH_PERF("CRASH_PERF", "Crash / Perf"),
    OTHER("OTHER", "Other");

    companion object {
        fun fromCode(raw: String): BugCategory =
            entries.firstOrNull { it.code == raw } ?: OTHER
    }
}

enum class BugSeverity(val code: String, val label: String) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High"),
    CRITICAL("CRITICAL", "Critical");

    companion object {
        fun fromCode(raw: String): BugSeverity =
            entries.firstOrNull { it.code == raw } ?: MEDIUM
    }
}

enum class BugStatus(val code: String, val label: String) {
    OPEN("OPEN", "Open"),
    TRIAGED("TRIAGED", "Triaged"),
    RESOLVED("RESOLVED", "Resolved"),
    WONT_FIX("WONT_FIX", "Won't Fix");

    fun isTerminal(): Boolean = this == RESOLVED || this == WONT_FIX

    companion object {
        fun fromCode(raw: String): BugStatus =
            entries.firstOrNull { it.code == raw } ?: OPEN
    }
}

data class DeviceDiagnostics(
    val releaseVersion: String,
    val versionCode: Int,
    val deviceModel: String,
    val androidVersion: String,
    val activeTab: String,
    val themeMode: String
) {
    companion object {
        fun capture(activeTab: String, isDarkTheme: Boolean): DeviceDiagnostics {
            val manufacturer = Build.MANUFACTURER.orEmpty().trim()
            val model = Build.MODEL.orEmpty().trim()
            val fullModel = when {
                manufacturer.isEmpty() && model.isEmpty() -> "Unknown Android Device"
                model.startsWith(manufacturer, ignoreCase = true) -> model
                else -> "$manufacturer $model".trim()
            }.take(120)

            val osRelease = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" }
            val androidSummary = "Android $osRelease (SDK ${Build.VERSION.SDK_INT})".take(64)

            return DeviceDiagnostics(
                releaseVersion = BuildConfig.VERSION_NAME.ifBlank { "3.0" }.take(32),
                versionCode = BuildConfig.VERSION_CODE.coerceAtLeast(1),
                deviceModel = fullModel,
                androidVersion = androidSummary,
                activeTab = activeTab.ifBlank { "Bending" }.take(64),
                themeMode = if (isDarkTheme) "DARK" else "LIGHT"
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class BugReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reporterEmail: String = "",
    val title: String = "",
    val description: String = "",
    val stepsToReproduce: String = "",
    val category: String = BugCategory.BENDING_CALC.code,
    val severity: String = BugSeverity.MEDIUM.code,
    val status: String = BugStatus.OPEN.code,
    val releaseVersion: String = "3.0",
    val versionCode: Long = 3L,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val activeTab: String = "Bending",
    val themeMode: String = "DARK",
    val attachmentAttached: Boolean = false,
    val triageNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): BugCategory = BugCategory.fromCode(category)
    fun severityEnum(): BugSeverity = BugSeverity.fromCode(severity)
    fun statusEnum(): BugStatus = BugStatus.fromCode(status)

    fun toShareableSummary(): String = buildString {
        appendLine("YOUCONDUIT — TESTER BUG REPORT")
        appendLine("====================================")
        if (id.isNotBlank()) appendLine("Ticket ID: $id")
        appendLine("Status: ${statusEnum().label} | Severity: ${severityEnum().label}")
        appendLine("Category: ${categoryEnum().label}")
        appendLine("Title: $title")
        appendLine()
        appendLine("Description:")
        appendLine(description)
        if (stepsToReproduce.isNotBlank()) {
            appendLine()
            appendLine("Steps to Reproduce:")
            appendLine(stepsToReproduce)
        }
        if (triageNote.isNotBlank()) {
            appendLine()
            appendLine("Engineering Triage Note:")
            appendLine(triageNote)
        }
        appendLine()
        appendLine("Release & Device Diagnostics:")
        appendLine("- Release: v$releaseVersion (Build $versionCode)")
        appendLine("- Device: $deviceModel")
        appendLine("- OS: $androidVersion")
        appendLine("- Active Tab: $activeTab | Theme: $themeMode")
        appendLine("- Reporter: $reporterName")
    }
}

fun buildBugReportCreatePayload(
    reporterUid: String,
    reporterName: String,
    reporterEmail: String,
    title: String,
    description: String,
    stepsToReproduce: String,
    category: BugCategory,
    severity: BugSeverity,
    diagnostics: DeviceDiagnostics,
    attachmentAttached: Boolean
): Map<String, Any> {
    return mapOf(
        "reporterUid" to reporterUid,
        "reporterName" to reporterName.trim().ifBlank { "Release Tester" }.take(100),
        "reporterEmail" to reporterEmail.trim().take(254),
        "title" to title.trim().take(120),
        "description" to description.trim().take(2000),
        "stepsToReproduce" to stepsToReproduce.trim().take(2000),
        "category" to category.code,
        "severity" to severity.code,
        "status" to BugStatus.OPEN.code,
        "releaseVersion" to diagnostics.releaseVersion,
        "versionCode" to diagnostics.versionCode,
        "deviceModel" to diagnostics.deviceModel,
        "androidVersion" to diagnostics.androidVersion,
        "activeTab" to diagnostics.activeTab,
        "themeMode" to diagnostics.themeMode,
        "attachmentAttached" to attachmentAttached,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
