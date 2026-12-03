package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.calculator.ConduitMath
import com.example.calculator.FractionFormatter
import com.example.data.*
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BendingScreen(
    database: AppDatabase,
    onNavigateToProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // State for selections
    var selectedConduitType by remember { mutableStateOf(ConduitType.EMT) }
    var selectedConduitSize by remember { mutableStateOf(ConduitSize.HALF) }
    var selectedBendType by remember { mutableStateOf(BendType.SADDLE_3_POINT) }
    var selectedBenderStyle by remember { mutableStateOf(BenderStyle.HAND_BENDER) }

    // Inputs for 3-Point Saddle
    var saddleObstacleHeightInput by remember { mutableStateOf("2.5") } // 2 1/2"
    var saddleDistanceToCenterInput by remember { mutableStateOf("36") }
    var selectedSaddleCenterAngle by remember { mutableStateOf(SaddleCenterAngle.DEG_45_CENTER) }

    // Inputs for Offset
    var offsetDepthInput by remember { mutableStateOf("4.0") }
    var offsetDistanceToObstructionInput by remember { mutableStateOf("24.0") }
    var selectedOffsetAngle by remember { mutableStateOf(BendAngle.DEG_30) }

    // Inputs for Kick
    var kickStubHeightInput by remember { mutableStateOf("18.0") }
    var kickRiseInput by remember { mutableStateOf("3.0") }
    var selectedKickAngle by remember { mutableStateOf(BendAngle.DEG_30) }

    // Inputs for 4-Point Saddle
    var saddle4HeightInput by remember { mutableStateOf("3.0") }
    var saddle4WidthInput by remember { mutableStateOf("6.0") }
    var saddle4DistanceInput by remember { mutableStateOf("30.0") }
    var selectedSaddle4Angle by remember { mutableStateOf(BendAngle.DEG_30) }

    // Inputs for 90 Stub
    var stub90HeightInput by remember { mutableStateOf("15.0") }

    // Save to Project dialog state
    var showSaveDialog by remember { mutableStateOf(false) }
    var bendTitleInput by remember { mutableStateOf("") }
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    val projectsList by database.projectDao().getAllProjects().collectAsState(initial = emptyList())
    var saveSuccessSnackbar by remember { mutableStateOf(false) }

    // Auto calculate
    val saddle3Result = remember(
        saddleObstacleHeightInput,
        saddleDistanceToCenterInput,
        selectedSaddleCenterAngle,
        selectedConduitType,
        selectedConduitSize
    ) {
        val h = FractionFormatter.parseInput(saddleObstacleHeightInput) ?: 2.5
        val dist = FractionFormatter.parseInput(saddleDistanceToCenterInput) ?: 36.0
        ConduitMath.calculate3PointSaddle(h, dist, selectedSaddleCenterAngle, selectedConduitType, selectedConduitSize)
    }

    val offsetResult = remember(
        offsetDepthInput,
        offsetDistanceToObstructionInput,
        selectedOffsetAngle,
        selectedConduitType,
        selectedConduitSize
    ) {
        val depth = FractionFormatter.parseInput(offsetDepthInput) ?: 4.0
        val dist = FractionFormatter.parseInput(offsetDistanceToObstructionInput) ?: 24.0
        ConduitMath.calculateOffset(depth, dist, selectedOffsetAngle, selectedConduitType, selectedConduitSize)
    }

    val kickResult = remember(
        kickStubHeightInput,
        kickRiseInput,
        selectedKickAngle,
        selectedConduitType,
        selectedConduitSize
    ) {
        val stub = FractionFormatter.parseInput(kickStubHeightInput) ?: 18.0
        val rise = FractionFormatter.parseInput(kickRiseInput) ?: 3.0
        ConduitMath.calculateKick(stub, rise, selectedKickAngle, selectedConduitType, selectedConduitSize)
    }

    val saddle4Result = remember(
        saddle4HeightInput,
        saddle4WidthInput,
        saddle4DistanceInput,
        selectedSaddle4Angle,
        selectedConduitType,
        selectedConduitSize
    ) {
        val h = FractionFormatter.parseInput(saddle4HeightInput) ?: 3.0
        val w = FractionFormatter.parseInput(saddle4WidthInput) ?: 6.0
        val dist = FractionFormatter.parseInput(saddle4DistanceInput) ?: 30.0
        ConduitMath.calculate4PointSaddle(h, w, dist, selectedSaddle4Angle, selectedConduitType, selectedConduitSize)
    }

    val stub90Result = remember(
        stub90HeightInput,
        selectedConduitType,
        selectedConduitSize
    ) {
        val h = FractionFormatter.parseInput(stub90HeightInput) ?: 15.0
        ConduitMath.calculateStub90(h, selectedConduitType, selectedConduitSize)
    }

    val activeBendAngle = when (selectedBendType) {
        BendType.SADDLE_3_POINT -> selectedSaddleCenterAngle.centerDegrees
        BendType.OFFSET -> selectedOffsetAngle.degrees
        BendType.KICK_90 -> kickResult.kickAngle
        BendType.SADDLE_4_POINT -> selectedSaddle4Angle.degrees
        BendType.STUB_90 -> 90.0
    }

    val electricBenderResult = remember(
        selectedBenderStyle,
        selectedConduitType,
        selectedConduitSize,
        activeBendAngle
    ) {
        com.example.calculator.ElectricBenderMath.calculateElectricBend(
            selectedBenderStyle,
            selectedConduitType,
            selectedConduitSize,
            activeBendAngle
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Conduit Type & Equipment Selector ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "CONDUIT SPECIFICATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Conduit Type Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConduitType.values().forEach { type ->
                        val isSelected = selectedConduitType == type
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable { selectedConduitType = type }
                                .testTag("conduit_type_${type.code.lowercase()}"),
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = type.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Conduit Trade Size Chips (Horizontal scrollable)
                Text(
                    text = "Trade Size: ${selectedConduitSize.label} (Take-up: -${FractionFormatter.formatFractionOnly(selectedConduitSize.getTakeUp(selectedConduitType))})",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ConduitSize.values().forEach { size ->
                        val isSelected = selectedConduitSize == size
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedConduitSize = size },
                            label = { Text(size.label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("size_${size.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bender Equipment Style
                Text(
                    text = "Bender Equipment Style:",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BenderStyle.values().forEach { style ->
                        val isSelected = selectedBenderStyle == style
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBenderStyle = style },
                            label = { Text(style.shortName, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("bender_style_${style.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // --- 1B. Electric / Powered Bender Machine Settings Banner ---
        if (selectedBenderStyle != BenderStyle.HAND_BENDER) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedBenderStyle.shortName.uppercase() + " SETTINGS",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "+${String.format("%.1f", electricBenderResult.springbackDegrees)}° Springback",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarkDisplayBox(
                            title = "DIGITAL DIAL STOP",
                            fraction = "${String.format("%.1f", electricBenderResult.electricDialTargetDegrees)}°",
                            decimal = "${activeBendAngle.toInt()}° + ${String.format("%.1f", electricBenderResult.springbackDegrees)}°",
                            subtitle = "Stop Switch Target",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MarkDisplayBox(
                            title = "SHOE CLR",
                            fraction = FractionFormatter.format(electricBenderResult.centerlineRadiusInches, false),
                            decimal = "${String.format("%.2f", electricBenderResult.centerlineRadiusInches)}\"",
                            subtitle = "Centerline Radius",
                            color = ConduitCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MarkDisplayBox(
                            title = if (selectedBenderStyle == BenderStyle.HYDRAULIC_RAM_881) "RAM STROKE" else "SQUEEZE ROLLER",
                            fraction = if (selectedBenderStyle == BenderStyle.HYDRAULIC_RAM_881) FractionFormatter.format(electricBenderResult.ramStrokeInches, false) else electricBenderResult.rollerNotchSetting,
                            decimal = if (selectedBenderStyle == BenderStyle.HYDRAULIC_RAM_881) "Piston Advance" else "Anti-wrinkle",
                            subtitle = "Machine Setting",
                            color = PrecisionEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // --- 2. Bend Type Selector ---
        ScrollableTabRow(
            selectedTabIndex = selectedBendType.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 0.dp,
            divider = {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            },
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.then(
                        with(TabRowDefaults) {
                            Modifier.tabIndicatorOffset(tabPositions[selectedBendType.ordinal])
                        }
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            BendType.values().forEachIndexed { index, bend ->
                Tab(
                    selected = selectedBendType == bend,
                    onClick = { selectedBendType = bend },
                    text = {
                        Text(
                            text = bend.label,
                            fontWeight = if (selectedBendType == bend) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.testTag("bend_tab_${bend.name.lowercase()}")
                )
            }
        }

        // --- 3. Inputs & Diagram & Results per Bend Type ---
        when (selectedBendType) {
            BendType.SADDLE_3_POINT -> {
                // Inputs Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "3-POINT SADDLE PARAMETERS",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = saddleObstacleHeightInput,
                                onValueChange = { saddleObstacleHeightInput = it },
                                label = { Text("Obstacle Height (in)") },
                                placeholder = { Text("e.g. 2.5 or 2 1/2") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_saddle_height"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = saddleDistanceToCenterInput,
                                onValueChange = { saddleDistanceToCenterInput = it },
                                label = { Text("Distance to Center (in)") },
                                placeholder = { Text("e.g. 36") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_saddle_dist"),
                                singleLine = true
                            )
                        }

                        // Center Angle Options
                        Text("Center Bend Angle:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SaddleCenterAngle.values().forEach { angle ->
                                val isSelected = selectedSaddleCenterAngle == angle
                                OutlinedButton(
                                    onClick = { selectedSaddleCenterAngle = angle },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) ElectricAmber.copy(alpha = 0.15f) else Color.Transparent,
                                        contentColor = if (isSelected) ElectricAmber else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) ElectricAmber else MaterialTheme.colorScheme.outline)
                                    )
                                ) {
                                    Text("${angle.centerDegrees.toInt()}° Center", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Interactive Diagram
                Text(
                    text = "COLOR-CODED BEND DIAGRAM",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )
                Saddle3PointDiagram(
                    result = saddle3Result,
                    conduitType = selectedConduitType,
                    conduitSize = selectedConduitSize
                )

                // Precision Measurements Cut Sheet Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CONTRACTOR CUT MARKS",
                                style = MaterialTheme.typography.labelSmall.copy(color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                            )
                            Badge(containerColor = PrecisionEmerald.copy(alpha = 0.2f)) {
                                Text("Shrink: ${FractionFormatter.format(saddle3Result.shrink, false)}", color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Three Mark Callouts in high contrast
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarkDisplayBox(
                                title = "MARK 1 (LEFT)",
                                fraction = FractionFormatter.formatFractionOnly(saddle3Result.mark1Left),
                                decimal = String.format("%.2f\"", saddle3Result.mark1Left),
                                subtitle = "${saddle3Result.outerAngle.toInt()}° Arrow",
                                color = ConduitCyan,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "MARK 2 (CENTER)",
                                fraction = FractionFormatter.formatFractionOnly(saddle3Result.mark2Center),
                                decimal = String.format("%.2f\"", saddle3Result.mark2Center),
                                subtitle = "${saddle3Result.centerAngle.toInt()}° Rim Notch",
                                color = ElectricAmber,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "MARK 3 (RIGHT)",
                                fraction = FractionFormatter.formatFractionOnly(saddle3Result.mark3Right),
                                decimal = String.format("%.2f\"", saddle3Result.mark3Right),
                                subtitle = "${saddle3Result.outerAngle.toInt()}° Arrow",
                                color = ConduitCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Mark spacing callout
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Distance between marks:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                Text(
                                    FractionFormatter.format(saddle3Result.distanceBetweenMarks),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Step-by-Step Instructions
                InstructionsCard(saddle3Result.instructions)
            }

            BendType.OFFSET -> {
                // Offset Inputs
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "OFFSET PARAMETERS",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = offsetDepthInput,
                                onValueChange = { offsetDepthInput = it },
                                label = { Text("Offset Depth / Rise (in)") },
                                placeholder = { Text("e.g. 4.0 or 4 1/2") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_offset_depth"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = offsetDistanceToObstructionInput,
                                onValueChange = { offsetDistanceToObstructionInput = it },
                                label = { Text("Dist to Obstacle (in)") },
                                placeholder = { Text("e.g. 24") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_offset_dist"),
                                singleLine = true
                            )
                        }

                        // Angle selection chips
                        Text("Bend Angle (Multiplier):", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            BendAngle.values().forEach { angle ->
                                val isSelected = selectedOffsetAngle == angle
                                OutlinedButton(
                                    onClick = { selectedOffsetAngle = angle },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) ElectricAmber.copy(alpha = 0.15f) else Color.Transparent,
                                        contentColor = if (isSelected) ElectricAmber else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) ElectricAmber else MaterialTheme.colorScheme.outline)
                                    )
                                ) {
                                    Text("${angle.degrees.toInt()}°\n(x${angle.multiplier})", fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Diagram
                Text(
                    text = "COLOR-CODED OFFSET DIAGRAM",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )
                OffsetDiagram(
                    result = offsetResult,
                    conduitType = selectedConduitType,
                    conduitSize = selectedConduitSize
                )

                // Measurement Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "OFFSET CUT MARKS",
                                style = MaterialTheme.typography.labelSmall.copy(color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                            )
                            Badge(containerColor = PrecisionEmerald.copy(alpha = 0.2f)) {
                                Text("Total Shrink: ${FractionFormatter.format(offsetResult.totalShrink, false)}", color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarkDisplayBox(
                                title = "MARK 1",
                                fraction = FractionFormatter.formatFractionOnly(offsetResult.mark1),
                                decimal = String.format("%.2f\"", offsetResult.mark1),
                                subtitle = "Arrow @ ${offsetResult.angle.toInt()}°",
                                color = ElectricAmber,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "DISTANCE BETWEEN",
                                fraction = FractionFormatter.formatFractionOnly(offsetResult.distanceBetweenBends),
                                decimal = String.format("%.2f\"", offsetResult.distanceBetweenBends),
                                subtitle = "Depth x ${offsetResult.multiplier}",
                                color = PrecisionEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "MARK 2",
                                fraction = FractionFormatter.formatFractionOnly(offsetResult.mark2),
                                decimal = String.format("%.2f\"", offsetResult.mark2),
                                subtitle = "Arrow @ 180° Flip",
                                color = ConduitCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                InstructionsCard(offsetResult.instructions)
            }

            BendType.KICK_90 -> {
                // Kick Inputs
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "90° STUB WITH KICK PARAMETERS",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = kickStubHeightInput,
                                onValueChange = { kickStubHeightInput = it },
                                label = { Text("Stub Height (in)") },
                                placeholder = { Text("e.g. 18") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_kick_stub"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = kickRiseInput,
                                onValueChange = { kickRiseInput = it },
                                label = { Text("Kick Rise (in)") },
                                placeholder = { Text("e.g. 3") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_kick_rise"),
                                singleLine = true
                            )
                        }

                        // Kick Angle
                        Text("Kick Angle:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            BendAngle.values().forEach { angle ->
                                val isSelected = selectedKickAngle == angle
                                OutlinedButton(
                                    onClick = { selectedKickAngle = angle },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) ElectricAmber.copy(alpha = 0.15f) else Color.Transparent,
                                        contentColor = if (isSelected) ElectricAmber else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) ElectricAmber else MaterialTheme.colorScheme.outline)
                                    )
                                ) {
                                    Text("${angle.degrees.toInt()}°", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Diagram
                Text(
                    text = "COLOR-CODED KICK DIAGRAM",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )
                KickDiagram(
                    result = kickResult,
                    conduitType = selectedConduitType,
                    conduitSize = selectedConduitSize
                )

                // Measurement Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "STUB & KICK MARKS",
                                style = MaterialTheme.typography.labelSmall.copy(color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                            )
                            Badge(containerColor = ConduitCyan.copy(alpha = 0.2f)) {
                                Text("Take-Up: -${FractionFormatter.format(kickResult.takeUpDeduct, false)}", color = ConduitCyan, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarkDisplayBox(
                                title = "MARK 1 (90° STUB)",
                                fraction = FractionFormatter.formatFractionOnly(kickResult.stubMark),
                                decimal = String.format("%.2f\"", kickResult.stubMark),
                                subtitle = "Stub Height - Deduct",
                                color = ElectricAmber,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "KICK DISTANCE",
                                fraction = FractionFormatter.formatFractionOnly(kickResult.kickDistanceToApex),
                                decimal = String.format("%.2f\"", kickResult.kickDistanceToApex),
                                subtitle = "Rise x Multiplier",
                                color = PrecisionEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            MarkDisplayBox(
                                title = "MARK 2 (KICK)",
                                fraction = FractionFormatter.formatFractionOnly(kickResult.kickMark),
                                decimal = String.format("%.2f\"", kickResult.kickMark),
                                subtitle = "${kickResult.kickAngle.toInt()}° Angle",
                                color = ConduitCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                InstructionsCard(kickResult.instructions)
            }

            BendType.SADDLE_4_POINT -> {
                // 4-Point Saddle
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "4-POINT SADDLE (RECTANGULAR DUCT / BARRIER)",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = saddle4HeightInput,
                                onValueChange = { saddle4HeightInput = it },
                                label = { Text("Height (in)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = saddle4WidthInput,
                                onValueChange = { saddle4WidthInput = it },
                                label = { Text("Width (in)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = saddle4DistanceInput,
                                onValueChange = { saddle4DistanceInput = it },
                                label = { Text("Distance (in)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(BendAngle.DEG_22_5, BendAngle.DEG_30, BendAngle.DEG_45).forEach { angle ->
                                val isSelected = selectedSaddle4Angle == angle
                                OutlinedButton(
                                    onClick = { selectedSaddle4Angle = angle },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) ElectricAmber.copy(alpha = 0.15f) else Color.Transparent,
                                        contentColor = if (isSelected) ElectricAmber else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) ElectricAmber else MaterialTheme.colorScheme.outline)
                                    )
                                ) {
                                    Text("${angle.degrees.toInt()}°", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // 4 Marks Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("4-POINT SADDLE CUT MARKS", color = PrecisionEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MarkDisplayBox("MARK 1", FractionFormatter.formatFractionOnly(saddle4Result.mark1), "", "Start Rise", ConduitCyan, Modifier.weight(1f))
                            MarkDisplayBox("MARK 2", FractionFormatter.formatFractionOnly(saddle4Result.mark2), "", "Flat Over", ElectricAmber, Modifier.weight(1f))
                            MarkDisplayBox("MARK 3", FractionFormatter.formatFractionOnly(saddle4Result.mark3), "", "Start Drop", ElectricAmber, Modifier.weight(1f))
                            MarkDisplayBox("MARK 4", FractionFormatter.formatFractionOnly(saddle4Result.mark4), "", "Level Out", ConduitCyan, Modifier.weight(1f))
                        }
                    }
                }

                InstructionsCard(saddle4Result.instructions)
            }

            BendType.STUB_90 -> {
                // 90 Stub-Up
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("90° STUB-UP PARAMETERS", color = ElectricAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)

                        OutlinedTextField(
                            value = stub90HeightInput,
                            onValueChange = { stub90HeightInput = it },
                            label = { Text("Target Stub Height (in)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("STUB CUT MARK", color = PrecisionEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarkDisplayBox("MARK 1 (ARROW)", FractionFormatter.formatFractionOnly(stub90Result.stubMark), String.format("%.2f\"", stub90Result.stubMark), "Bend to 90°", ElectricAmber, Modifier.weight(1f))
                            MarkDisplayBox("TAKE-UP DEDUCT", "-${FractionFormatter.formatFractionOnly(stub90Result.takeUpDeduct)}", "", "${selectedConduitType.title} ${selectedConduitSize.label}", Color(0xFFEF4444), Modifier.weight(1f))
                            MarkDisplayBox("GAIN", "+${FractionFormatter.formatFractionOnly(stub90Result.gain)}", "", "Developed length", PrecisionEmerald, Modifier.weight(1f))
                        }
                    }
                }

                InstructionsCard(stub90Result.instructions)
            }
        }

        // --- 4. Action Buttons (Save to Project Cut Sheet, Share) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    bendTitleInput = "${selectedConduitSize.label} ${selectedBendType.label}"
                    showSaveDialog = true
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("save_to_project_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A))
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save to Cut Sheet", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val shareText = when (selectedBendType) {
                        BendType.SADDLE_3_POINT -> {
                            """
                            CONDUIT PRO - 3-POINT SADDLE
                            Conduit: ${selectedConduitType.title} ${selectedConduitSize.label}
                            Obstacle: ${saddleObstacleHeightInput}" @ ${saddleDistanceToCenterInput}"
                            Mark 1: ${FractionFormatter.format(saddle3Result.mark1Left)}
                            Mark 2 (Center): ${FractionFormatter.format(saddle3Result.mark2Center)} (${saddle3Result.centerAngle.toInt()}°)
                            Mark 3: ${FractionFormatter.format(saddle3Result.mark3Right)}
                            Shrink: ${FractionFormatter.format(saddle3Result.shrink, false)}
                            """.trimIndent()
                        }
                        BendType.OFFSET -> {
                            """
                            CONDUIT PRO - OFFSET
                            Conduit: ${selectedConduitType.title} ${selectedConduitSize.label}
                            Offset Depth: ${offsetDepthInput}" @ ${selectedOffsetAngle.degrees.toInt()}° (x${selectedOffsetAngle.multiplier})
                            Mark 1: ${FractionFormatter.format(offsetResult.mark1)}
                            Distance Between: ${FractionFormatter.format(offsetResult.distanceBetweenBends)}
                            Mark 2: ${FractionFormatter.format(offsetResult.mark2)}
                            Shrink: ${FractionFormatter.format(offsetResult.totalShrink, false)}
                            """.trimIndent()
                        }
                        BendType.KICK_90 -> {
                            """
                            CONDUIT PRO - 90° STUB WITH KICK
                            Conduit: ${selectedConduitType.title} ${selectedConduitSize.label}
                            Stub: ${kickStubHeightInput}" (Take-up: -${FractionFormatter.format(kickResult.takeUpDeduct, false)})
                            Mark 1 (90°): ${FractionFormatter.format(kickResult.stubMark)}
                            Kick Rise: ${kickRiseInput}" @ ${kickResult.kickAngle.toInt()}°
                            Kick Mark 2: ${FractionFormatter.format(kickResult.kickMark)}
                            """.trimIndent()
                        }
                        else -> "Conduit Bend: ${selectedConduitType.title} ${selectedConduitSize.label}"
                    }
                    ProjectReportGenerator.shareReport(context, shareText, "Conduit Cut Sheet")
                },
                modifier = Modifier.height(48.dp).testTag("share_bend_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ConduitCyan)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Save to Project Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Bend to Project Cut Sheet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = bendTitleInput,
                        onValueChange = { bendTitleInput = it },
                        label = { Text("Run / Bend Label") },
                        placeholder = { Text("e.g. Panel A to J-Box 2") },
                        modifier = Modifier.fillMaxWidth().testTag("input_save_title"),
                        singleLine = true
                    )

                    Text("Select Project:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                    if (projectsList.isEmpty()) {
                        Text("No existing projects. A new default project will be created.", fontSize = 12.sp, color = ElectricAmber)
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            projectsList.forEach { proj ->
                                val isChosen = (selectedProjectId ?: projectsList.firstOrNull()?.id) == proj.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedProjectId = proj.id },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isChosen) ElectricAmber.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isChosen) ElectricAmber else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(proj.name, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(proj.defaultConduitType, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val targetProjId: Long = if (selectedProjectId != null) {
                                selectedProjectId!!
                            } else if (projectsList.isNotEmpty()) {
                                projectsList.first().id
                            } else {
                                database.projectDao().insertProject(
                                    ProjectEntity(
                                        name = "General Jobsite",
                                        location = "Site Run #1",
                                        defaultConduitType = selectedConduitType.title,
                                        defaultConduitSize = selectedConduitSize.label
                                    )
                                )
                            }

                            // Build entity according to active bend type
                            val bendEntity = when (selectedBendType) {
                                BendType.SADDLE_3_POINT -> SavedBendEntity(
                                    projectId = targetProjId,
                                    title = bendTitleInput.ifBlank { "3-Point Saddle" },
                                    bendType = selectedBendType.label,
                                    conduitType = selectedConduitType.title,
                                    conduitSize = selectedConduitSize.label,
                                    angleDegrees = saddle3Result.centerAngle,
                                    riseOrDepth = saddle3Result.obstacleHeight,
                                    distanceToObstacle = saddle3Result.distanceToCenter,
                                    mark1 = saddle3Result.mark1Left,
                                    mark2 = saddle3Result.mark2Center,
                                    mark3 = saddle3Result.mark3Right,
                                    shrink = saddle3Result.shrink,
                                    multiplier = selectedSaddleCenterAngle.multiplier
                                )
                                BendType.OFFSET -> SavedBendEntity(
                                    projectId = targetProjId,
                                    title = bendTitleInput.ifBlank { "Offset" },
                                    bendType = selectedBendType.label,
                                    conduitType = selectedConduitType.title,
                                    conduitSize = selectedConduitSize.label,
                                    angleDegrees = offsetResult.angle,
                                    riseOrDepth = offsetResult.offsetDepth,
                                    distanceToObstacle = offsetResult.distanceToObstruction,
                                    mark1 = offsetResult.mark1,
                                    mark2 = offsetResult.mark2,
                                    shrink = offsetResult.totalShrink,
                                    multiplier = offsetResult.multiplier
                                )
                                BendType.KICK_90 -> SavedBendEntity(
                                    projectId = targetProjId,
                                    title = bendTitleInput.ifBlank { "90° Stub with Kick" },
                                    bendType = selectedBendType.label,
                                    conduitType = selectedConduitType.title,
                                    conduitSize = selectedConduitSize.label,
                                    angleDegrees = kickResult.kickAngle,
                                    riseOrDepth = kickResult.kickRise,
                                    distanceToObstacle = 0.0,
                                    mark1 = kickResult.stubMark,
                                    mark2 = kickResult.kickMark,
                                    shrink = 0.0,
                                    takeUp = kickResult.takeUpDeduct,
                                    multiplier = selectedKickAngle.multiplier
                                )
                                BendType.SADDLE_4_POINT -> SavedBendEntity(
                                    projectId = targetProjId,
                                    title = bendTitleInput.ifBlank { "4-Point Saddle" },
                                    bendType = selectedBendType.label,
                                    conduitType = selectedConduitType.title,
                                    conduitSize = selectedConduitSize.label,
                                    angleDegrees = saddle4Result.angle,
                                    riseOrDepth = saddle4Result.obstacleHeight,
                                    distanceToObstacle = saddle4Result.distanceToObstacle,
                                    mark1 = saddle4Result.mark1,
                                    mark2 = saddle4Result.mark2,
                                    mark3 = saddle4Result.mark3,
                                    mark4 = saddle4Result.mark4,
                                    shrink = saddle4Result.totalShrink,
                                    multiplier = saddle4Result.multiplier
                                )
                                BendType.STUB_90 -> SavedBendEntity(
                                    projectId = targetProjId,
                                    title = bendTitleInput.ifBlank { "90° Stub" },
                                    bendType = selectedBendType.label,
                                    conduitType = selectedConduitType.title,
                                    conduitSize = selectedConduitSize.label,
                                    angleDegrees = 90.0,
                                    riseOrDepth = stub90Result.targetHeight,
                                    distanceToObstacle = 0.0,
                                    mark1 = stub90Result.stubMark,
                                    mark2 = 0.0,
                                    shrink = 0.0,
                                    takeUp = stub90Result.takeUpDeduct
                                )
                            }

                            database.savedBendDao().insertBend(bendEntity)
                            showSaveDialog = false
                            saveSuccessSnackbar = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Save Bend", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Box showing individual mark measurements
 */
@Composable
private fun MarkDisplayBox(
    title: String,
    fraction: String,
    decimal: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = fraction,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            )
            if (decimal.isNotBlank()) {
                Text(
                    text = decimal,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                )
            }
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = color.copy(alpha = 0.9f),
                        fontSize = 9.sp
                    )
                )
            }
        }
    }
}

/**
 * Step-by-Step Instructions Card
 */
@Composable
private fun InstructionsCard(instructions: List<String>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Engineering,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FIELD BENDING PROCEDURE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            instructions.forEach { step ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Text(
                        text = "—",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }
    }
}
