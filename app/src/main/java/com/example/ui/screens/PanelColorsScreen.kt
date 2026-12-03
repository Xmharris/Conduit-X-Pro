package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.data.ProjectReportGenerator
import com.example.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelColorsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedSystem by remember { mutableStateOf(PanelSystem.COMMERCIAL_120_208V) }
    var circuitSearchInput by remember { mutableStateOf("1") }
    var multiCircuitInput by remember { mutableStateOf("1, 3, 5") }

    // Tab for view: "Quick Lookup" vs "42-Circuit Panel Schedule"
    var selectedViewMode by remember { mutableStateOf(0) } // 0: Quick Lookup, 1: 42-Ckt Schedule

    val searchedCktNumber = circuitSearchInput.toIntOrNull() ?: 1
    val singleCircuitInfo = remember(selectedSystem, searchedCktNumber) {
        selectedSystem.getCircuitInfo(searchedCktNumber.coerceIn(1, 84))
    }

    val multiCircuitsInfo = remember(selectedSystem, multiCircuitInput) {
        val numbers = multiCircuitInput.split(",", " ", ";")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..84 }
        numbers.map { selectedSystem.getCircuitInfo(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- 1. System Selection Header ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "PANEL VOLTAGE & COLOR SYSTEM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ElectricAmber,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PanelSystem.values().forEach { sys ->
                        val isSelected = selectedSystem == sys
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedSystem = sys },
                            label = { Text(sys.title, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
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
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("panel_sys_${sys.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                // Color Legend Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ColorPill("Phase A", selectedSystem.phaseAColorName, selectedSystem.phaseAColor)
                    ColorPill("Phase B", selectedSystem.phaseBColorName, selectedSystem.phaseBColor)
                    if (selectedSystem.phaseCColor != Color.Transparent) {
                        ColorPill("Phase C", selectedSystem.phaseCColorName, selectedSystem.phaseCColor)
                    }
                    ColorPill("Neutral", selectedSystem.neutralColorName, selectedSystem.neutralColor)
                    ColorPill("Ground", selectedSystem.groundColorName, selectedSystem.groundColor)
                }
            }
        }

        // View Mode Switcher
        TabRow(
            selectedTabIndex = selectedViewMode,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ElectricAmber,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.then(
                        with(TabRowDefaults) {
                            Modifier.tabIndicatorOffset(tabPositions[selectedViewMode])
                        }
                    ),
                    color = ElectricAmber
                )
            }
        ) {
            Tab(
                selected = selectedViewMode == 0,
                onClick = { selectedViewMode = 0 },
                text = { Text("Circuit Color Lookup", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedViewMode == 1,
                onClick = { selectedViewMode = 1 },
                text = { Text("42-Circuit Panel Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedViewMode == 0) {
            // --- View A: Quick Circuit Lookup ---
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    // Single Circuit Direct Finder
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "FIND CIRCUIT WIRE COLOR",
                                style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = circuitSearchInput,
                                    onValueChange = { circuitSearchInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Circuit # (1-84)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f).testTag("input_circuit_search"),
                                    singleLine = true
                                )

                                // Quick stepper buttons
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            val c = (circuitSearchInput.toIntOrNull() ?: 1)
                                            if (c > 1) circuitSearchInput = (c - 1).toString()
                                        },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Prev", tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                    IconButton(
                                        onClick = {
                                            val c = (circuitSearchInput.toIntOrNull() ?: 1)
                                            if (c < 84) circuitSearchInput = (c + 1).toString()
                                        },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }

                            // Big Color Result Card
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, singleCircuitInfo.color),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(singleCircuitInfo.color, CircleShape)
                                                .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${singleCircuitInfo.circuitNumber}",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                color = if (singleCircuitInfo.colorName == "White" || singleCircuitInfo.colorName == "Yellow") Color.Black else Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "${singleCircuitInfo.colorName.uppercase()} WIRE",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 17.sp,
                                                color = singleCircuitInfo.color
                                            )
                                            Text(
                                                text = "${singleCircuitInfo.phase} • ${singleCircuitInfo.panelSide} (Row ${singleCircuitInfo.row})",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = singleCircuitInfo.voltageToNeutral,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "to Neutral",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    // Multi-Circuit Pulling Batch Generator
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "MULTI-CIRCUIT WIRE PULL BATCH",
                                style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                            )

                            OutlinedTextField(
                                value = multiCircuitInput,
                                onValueChange = { multiCircuitInput = it },
                                label = { Text("Circuits to pull in this conduit") },
                                placeholder = { Text("e.g. 1, 3, 5, 7 or 12, 14, 16") },
                                modifier = Modifier.fillMaxWidth().testTag("input_multi_circuit"),
                                singleLine = true
                            )

                            // Quick sets
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SuggestionChip(
                                    onClick = { multiCircuitInput = "1, 3, 5" },
                                    label = { Text("3-Phase #1, 3, 5", fontSize = 11.sp) },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                SuggestionChip(
                                    onClick = { multiCircuitInput = "2, 4, 6" },
                                    label = { Text("3-Phase #2, 4, 6", fontSize = 11.sp) },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                SuggestionChip(
                                    onClick = { multiCircuitInput = "7, 9, 11" },
                                    label = { Text("3-Phase #7, 9, 11", fontSize = 11.sp) },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                SuggestionChip(
                                    onClick = { multiCircuitInput = "1, 2" },
                                    label = { Text("Single Phase #1, 2", fontSize = 11.sp) },
                                    shape = RoundedCornerShape(6.dp)
                                )
                            }

                            // Render wire color pull list
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                multiCircuitsInfo.forEach { info ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .background(info.color, CircleShape)
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "Ckt #${info.circuitNumber} — ${info.colorName} (${info.phase})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Text(
                                                text = info.voltageToNeutral,
                                                fontSize = 11.sp,
                                                color = ElectricAmber,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            // Share / Export Wire Pull Markers
                            Button(
                                onClick = {
                                    val report = buildString {
                                        appendLine("CONDUIT PRO - WIRE PULLING SCHEDULE")
                                        appendLine("Panel System: ${selectedSystem.title}")
                                        appendLine("--------------------------------------")
                                        multiCircuitsInfo.forEach { ckt ->
                                            appendLine("Circuit #${ckt.circuitNumber}: ${ckt.colorName.uppercase()} wire • ${ckt.phase} • ${ckt.voltageToNeutral} (${ckt.panelSide})")
                                        }
                                        appendLine("Neutral: ${selectedSystem.neutralColorName} wire")
                                        appendLine("Ground: ${selectedSystem.groundColorName} wire")
                                    }
                                    ProjectReportGenerator.shareReport(context, report, "Wire Pulling Colors")
                                },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export Pulling Wire Colors", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // --- View B: 42-Circuit Visual Panel Schedule ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "42-CIRCUIT BREAKER PANEL BOARD",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = selectedSystem.voltageString,
                            fontSize = 10.sp,
                            color = ConduitCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // 21 Rows (Circuits 1-42: Left odd 1,3,5... Right even 2,4,6...)
                        items(21) { rowIndex ->
                            val leftCkt = (rowIndex * 2) + 1
                            val rightCkt = (rowIndex * 2) + 2
                            val leftInfo = selectedSystem.getCircuitInfo(leftCkt)
                            val rightInfo = selectedSystem.getCircuitInfo(rightCkt)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Breaker
                                BreakerSlot(
                                    info = leftInfo,
                                    modifier = Modifier.weight(1f)
                                )

                                // Center Bus Divider
                                Surface(
                                    shape = RoundedCornerShape(2.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = leftInfo.phase.takeLast(1),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = leftInfo.color
                                        )
                                    }
                                }

                                // Right Breaker
                                BreakerSlot(
                                    info = rightInfo,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPill(label: String, colorName: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(colorName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(label, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BreakerSlot(
    info: CircuitColorInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, info.color.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(info.color, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "#${info.circuitNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = info.colorName,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = info.color
            )
        }
    }
}
