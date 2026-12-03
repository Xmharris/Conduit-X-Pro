package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.CircuitPullingMath
import com.example.data.ProjectReportGenerator
import com.example.model.ConduitSize
import com.example.model.WireGauge
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullingNotesScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var conduitLengthInput by remember { mutableStateOf("75") } // 75 feet
    var selectedConduitSize by remember { mutableStateOf(ConduitSize.THREE_QUARTERS) }
    var selectedGauge by remember { mutableStateOf(WireGauge.AWG_10) }
    var conductorCountInput by remember { mutableStateOf("4") }
    var startSlackInput by remember { mutableStateOf("3") } // 3 ft at junction box
    var endSlackInput by remember { mutableStateOf("4") } // 4 ft at panel makeup loop
    var pullingNotesInput by remember { mutableStateOf("Pull from 2nd floor J-Box down to Main Distribution Panel A") }

    // List of bends in this conduit run for NEC 360-degree rule
    var bendsList by remember { mutableStateOf(listOf(90.0, 90.0, 30.0, 30.0)) } // 240 degrees initial

    val conduitLength = conduitLengthInput.toDoubleOrNull() ?: 75.0
    val conductorCount = conductorCountInput.toIntOrNull() ?: 4
    val startSlack = startSlackInput.toDoubleOrNull() ?: 3.0
    val endSlack = endSlackInput.toDoubleOrNull() ?: 4.0

    val pullResult = remember(
        conduitLength, selectedConduitSize, bendsList, conductorCount, selectedGauge, startSlack, endSlack
    ) {
        CircuitPullingMath.calculatePull(
            conduitLengthFeet = conduitLength,
            conduitSize = selectedConduitSize,
            bendsInRunDegrees = bendsList,
            conductorCount = conductorCount,
            conductorGauge = selectedGauge,
            startSlackFeet = startSlack,
            endSlackFeet = endSlack
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- 1. Conduit Run & Conductor Setup ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CONDUIT RUN & CABLE SPECIFICATIONS",
                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = conduitLengthInput,
                        onValueChange = { conduitLengthInput = it },
                        label = { Text("Conduit Run Length (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_pull_length"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = conductorCountInput,
                        onValueChange = { conductorCountInput = it },
                        label = { Text("Conductor Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_pull_count"),
                        singleLine = true
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = startSlackInput,
                        onValueChange = { startSlackInput = it },
                        label = { Text("Start Slack (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endSlackInput,
                        onValueChange = { endSlackInput = it },
                        label = { Text("End Panel Loop (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Wire Gauge selection
                Text("Conductor Gauge:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        WireGauge.AWG_14, WireGauge.AWG_12, WireGauge.AWG_10,
                        WireGauge.AWG_8, WireGauge.AWG_6, WireGauge.AWG_4,
                        WireGauge.AWG_2, WireGauge.AWG_1_0, WireGauge.AWG_3_0, WireGauge.AWG_4_0
                    ).forEach { g ->
                        val isSelected = selectedGauge == g
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedGauge = g },
                            label = { Text(g.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ConduitCyan,
                                selectedLabelColor = Color(0xFF0F172A),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) ConduitCyan else MaterialTheme.colorScheme.outline
                            ),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }
                }
            }
        }

        // --- 2. Cumulative Bend Degrees Tracker (NEC 360° Rule) ---
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (pullResult.isOver360Rule) Color(0xFF7F1D1D).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (pullResult.isOver360Rule) DangerCoral else MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (pullResult.isOver360Rule) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (pullResult.isOver360Rule) DangerCoral else PrecisionEmerald
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NEC 360° BEND RULE (NEC 358.26)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = "${pullResult.cumulativeDegrees.toInt()}° / 360°",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (pullResult.isOver360Rule) DangerCoral else PrecisionEmerald,
                        fontSize = 16.sp
                    )
                }

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (pullResult.cumulativeDegrees / 360.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = when {
                        pullResult.isOver360Rule -> DangerCoral
                        pullResult.cumulativeDegrees > 270.0 -> WarningOrange
                        else -> PrecisionEmerald
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (pullResult.isOver360Rule) {
                    Text(
                        text = "⚠️ VIOLATION: Exceeds 360° maximum between pull points. A pull box or conduit body is required before pulling wire.",
                        color = DangerCoral,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                } else {
                    Text(
                        text = "${pullResult.degreesRemainingTo360.toInt()}° remaining allowed bends before pull box required.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                // Bend adder buttons
                Text("Add Bends in This Run:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        90.0 to "+90° Stub",
                        45.0 to "+45° Saddle",
                        30.0 to "+30° Offset",
                        22.5 to "+22.5° Offset",
                        15.0 to "+15° Kick",
                        10.0 to "+10° Offset"
                    ).forEach { (deg, label) ->
                        Button(
                            onClick = { bendsList = bendsList + deg },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(label, fontSize = 11.sp)
                        }
                    }

                    // Reset button
                    OutlinedButton(
                        onClick = { bendsList = emptyList() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Clear", fontSize = 11.sp, color = DangerCoral)
                    }
                }

                // Chips showing current bends in run
                if (bendsList.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        bendsList.forEachIndexed { idx, deg ->
                            InputChip(
                                selected = false,
                                onClick = {
                                    bendsList = bendsList.toMutableList().apply { removeAt(idx) }
                                },
                                label = { Text("#${idx + 1}: ${deg.toInt()}°", fontSize = 11.sp) },
                                trailingIcon = {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(12.dp))
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 3. Wire Order & Pulling Calculations Summary ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PULLING ESTIMATES & TENSION LIMITS",
                    style = MaterialTheme.typography.labelSmall.copy(color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PullStatBox(
                        title = "WIRE PER CONDUCTOR",
                        value = "${String.format("%.1f", pullResult.totalLengthPerConductorFeet)} ft",
                        subtitle = "Conduit + Makeup",
                        color = ConduitCyan,
                        modifier = Modifier.weight(1f)
                    )
                    PullStatBox(
                        title = "TOTAL WIRE TO PULL",
                        value = "${String.format("%.0f", pullResult.totalWireFeetNeeded)} ft",
                        subtitle = "${pullResult.conductorCount} conductors",
                        color = ElectricAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PullStatBox(
                        title = "ESTIMATED LUBRICANT",
                        value = "${String.format("%.2f", pullResult.estimatedLubeGallons)} gal",
                        subtitle = "~${String.format("%.1f", pullResult.estimatedLubeGallons * 4.0)} quarts lube",
                        color = PrecisionEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    PullStatBox(
                        title = "MAX PULL TENSION",
                        value = "${String.format("%.0f", pullResult.maxTensionLbs)} lbs",
                        subtitle = "Safe basket limit",
                        color = WarningOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- 4. Pulling Notes & Field Checklist ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CIRCUIT PULLING FIELD NOTES",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = pullingNotesInput,
                    onValueChange = { pullingNotesInput = it },
                    label = { Text("Jobsite Pulling Instructions / Routing Notes") },
                    modifier = Modifier.fillMaxWidth().testTag("input_pulling_notes"),
                    minLines = 2
                )

                Text("Field Pulling Checklist:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                pullResult.pullingChecklist.forEach { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                    )
                }
            }
        }

        // --- 5. Export / Share Pulling Plan ---
        Button(
            onClick = {
                val report = buildString {
                    appendLine("==========================================")
                    appendLine("       CONDUIT PRO - CIRCUIT PULL REPORT  ")
                    appendLine("==========================================")
                    appendLine("Run Length   : ${pullResult.conduitLengthFeet} ft (${selectedConduitSize.label})")
                    appendLine("Conductors   : ${pullResult.conductorCount}x ${selectedGauge.label}")
                    appendLine("Per Wire Ft  : ${String.format("%.1f", pullResult.totalLengthPerConductorFeet)} ft")
                    appendLine("Total Order  : ${String.format("%.0f", pullResult.totalWireFeetNeeded)} ft")
                    appendLine("Lube Est.    : ${String.format("%.2f", pullResult.estimatedLubeGallons)} gal")
                    appendLine("Max Tension  : ${String.format("%.0f", pullResult.maxTensionLbs)} lbs")
                    appendLine("Total Bends  : ${pullResult.cumulativeDegrees.toInt()}° (${if (pullResult.isOver360Rule) "VIOLATION > 360°" else "Compliant <= 360°"})")
                    if (pullingNotesInput.isNotBlank()) {
                        appendLine("Pull Notes   : $pullingNotesInput")
                    }
                    appendLine("------------------------------------------")
                    appendLine("Jobsite Checklist:")
                    pullResult.pullingChecklist.forEach { appendLine(it) }
                }
                ProjectReportGenerator.shareReport(context, report, "Conduit Circuit Pulling Report")
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_pulling_report"),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(6.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export Circuit Pulling Notes", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PullStatBox(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
