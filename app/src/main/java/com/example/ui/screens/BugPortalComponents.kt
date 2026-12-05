package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BugReport
import com.example.model.BugSeverity
import com.example.model.BugStatus
import com.example.ui.theme.ConduitCyan
import com.example.ui.theme.ElectricAmber
import com.example.ui.theme.PrecisionEmerald
import com.example.ui.viewmodel.BugReportsUiState
import java.text.SimpleDateFormat
import java.util.Locale

internal fun shareBugReportPackage(
    context: Context,
    subject: String,
    body: String,
    screenshotUri: Uri? = null
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        if (screenshotUri != null) {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, screenshotUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }
    context.startActivity(Intent.createChooser(intent, "Share YouConduit Bug Report"))
}

@Composable
internal fun BugTicketsSection(
    reportsState: BugReportsUiState,
    isAdmin: Boolean,
    currentUserId: String,
    onShare: (BugReport) -> Unit,
    onDelete: (String) -> Unit,
    onTriage: (reportId: String, status: BugStatus, note: String) -> Unit
) {
    var triageTarget by remember { mutableStateOf<BugReport?>(null) }

    when (reportsState) {
        is BugReportsUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        is BugReportsUiState.Error -> {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SYNC ERROR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = reportsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is BugReportsUiState.Success -> {
            if (reportsState.reports.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAdmin) "No release tickets logged yet" else "No submitted tickets yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Submit a bug report with automatic build diagnostics from the Report Bug tab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reportsState.reports.forEach { report ->
                        BugTicketCard(
                            report = report,
                            isAdmin = isAdmin,
                            canWithdraw = isAdmin || (report.reporterUid == currentUserId && report.statusEnum() == BugStatus.OPEN),
                            onShare = { onShare(report) },
                            onDelete = { onDelete(report.id) },
                            onOpenTriage = { triageTarget = report }
                        )
                    }
                }
            }
        }
    }

    triageTarget?.let { target ->
        AdminTriageDialog(
            report = target,
            onDismiss = { triageTarget = null },
            onSave = { status, note ->
                onTriage(target.id, status, note)
                triageTarget = null
            }
        )
    }
}

@Composable
private fun BugTicketCard(
    report: BugReport,
    isAdmin: Boolean,
    canWithdraw: Boolean,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onOpenTriage: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }
    val timestampLabel = remember(report.createdAt, report.updatedAt) {
        val ts = report.updatedAt ?: report.createdAt
        ts?.toDate()?.let { dateFormat.format(it) } ?: "Just now"
    }

    val severity = report.severityEnum()
    val status = report.statusEnum()

    val severityColor = when (severity) {
        BugSeverity.LOW -> MaterialTheme.colorScheme.onSurfaceVariant
        BugSeverity.MEDIUM -> ConduitCyan
        BugSeverity.HIGH -> ElectricAmber
        BugSeverity.CRITICAL -> MaterialTheme.colorScheme.error
    }

    val statusColor = when (status) {
        BugStatus.OPEN -> ElectricAmber
        BugStatus.TRIAGED -> ConduitCyan
        BugStatus.RESOLVED -> PrecisionEmerald
        BugStatus.WONT_FIX -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bug_ticket_card_${report.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PortalBadge(text = status.label.uppercase(), accent = statusColor)
                    PortalBadge(text = severity.label.uppercase(), accent = severityColor)
                    PortalBadge(
                        text = report.categoryEnum().label,
                        accent = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = report.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = report.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (report.stepsToReproduce.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "REPRO STEPS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = report.stepsToReproduce,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (report.triageNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PrecisionEmerald.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, PrecisionEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "TRIAGE NOTE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrecisionEmerald
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = report.triageNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "v${report.releaseVersion} (${report.versionCode}) • ${report.deviceModel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${report.activeTab} • ${report.themeMode} • ${report.reporterName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenTriage,
                            modifier = Modifier.testTag("triage_ticket_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = "Triage ticket",
                                tint = ConduitCyan
                            )
                        }
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_ticket_${report.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share bug report",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (canWithdraw) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_ticket_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.bug_portal_delete_ticket),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTriageDialog(
    report: BugReport,
    onDismiss: () -> Unit,
    onSave: (BugStatus, String) -> Unit
) {
    var selectedStatus by remember(report.id) { mutableStateOf(report.statusEnum()) }
    var noteText by remember(report.id) { mutableStateOf(report.triageNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Triage Release Ticket",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BugStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 1000) noteText = it },
                    label = { Text("Triage / Fix Note") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedStatus, noteText) }) {
                Text("Save Status")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
internal fun PortalBadge(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                letterSpacing = 0.4.sp
            )
        )
    }
}

@Composable
internal fun ReleaseAssetsGallery() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_conduit),
                    contentDescription = "YouConduit app icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF09090B))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "YOUCONDUIT APP ICON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricAmber,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "512 × 512 px Play Store & Adaptive Launcher Asset",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Full-bleed obsidian #09090B • High-contrast sky-blue conduit & amber arc",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        AssetPreviewCard(
            title = "PLAY STORE FEATURE GRAPHIC (16:9)",
            subtitle = "YouConduit release banner for Play Console store listing",
            drawableRes = R.drawable.youconduit_feature_graphic_1796453263930,
            aspectRatio = 16f / 9f
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AssetPreviewCard(
                title = "BENDING MATH",
                subtitle = "3-Point Saddle & Multi-Bender",
                drawableRes = R.drawable.youconduit_play_bending_1796453265512,
                aspectRatio = 9f / 16f,
                modifier = Modifier.weight(1f)
            )
            AssetPreviewCard(
                title = "CAD DIAGRAMS",
                subtitle = "Offset Marks & Shrink",
                drawableRes = R.drawable.youconduit_play_diagrams_1796453272330,
                aspectRatio = 9f / 16f,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AssetPreviewCard(
    title: String,
    subtitle: String,
    drawableRes: Int,
    aspectRatio: Float,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ConduitCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = subtitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .clip(RoundedCornerShape(6.dp))
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
