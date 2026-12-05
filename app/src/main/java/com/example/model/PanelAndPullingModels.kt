package com.example.model

import androidx.compose.ui.graphics.Color

/**
 * Electrical Panel System Types & Voltage Configurations
 */
enum class PanelSystem(
    val title: String,
    val voltageString: String,
    val phaseAColorName: String,
    val phaseAColor: Color,
    val phaseBColorName: String,
    val phaseBColor: Color,
    val phaseCColorName: String,
    val phaseCColor: Color,
    val neutralColorName: String,
    val neutralColor: Color,
    val groundColorName: String,
    val groundColor: Color,
    val description: String
) {
    COMMERCIAL_120_208V(
        title = "120/208V 3-Phase",
        voltageString = "120V / 208V Wye",
        phaseAColorName = "Black",
        phaseAColor = Color(0xFF1E293B),
        phaseBColorName = "Red",
        phaseBColor = Color(0xFFEF4444),
        phaseCColorName = "Blue",
        phaseCColor = Color(0xFF38BDF8),
        neutralColorName = "White",
        neutralColor = Color(0xFFF8FAFC),
        groundColorName = "Green",
        groundColor = Color(0xFF10B981),
        description = "Standard commercial light & power (Black / Red / Blue)"
    ),
    INDUSTRIAL_277_480V(
        title = "277/480V 3-Phase",
        voltageString = "277V / 480V Wye",
        phaseAColorName = "Brown",
        phaseAColor = Color(0xFF92400E),
        phaseBColorName = "Orange",
        phaseBColor = Color(0xFFF97316),
        phaseCColorName = "Yellow",
        phaseCColor = Color(0xFFEAB308),
        neutralColorName = "Gray",
        neutralColor = Color(0xFF94A3B8),
        groundColorName = "Green",
        groundColor = Color(0xFF10B981),
        description = "Commercial & industrial high-voltage power (Brown / Orange / Yellow)"
    ),
    RESIDENTIAL_120_240V(
        title = "120/240V 1-Phase",
        voltageString = "120V / 240V Split-Phase",
        phaseAColorName = "Black",
        phaseAColor = Color(0xFF1E293B),
        phaseBColorName = "Red",
        phaseBColor = Color(0xFFEF4444),
        phaseCColorName = "N/A",
        phaseCColor = Color.Transparent,
        neutralColorName = "White",
        neutralColor = Color(0xFFF8FAFC),
        groundColorName = "Bare / Green",
        groundColor = Color(0xFF10B981),
        description = "Single-phase residential & small commercial panels"
    ),
    HIGH_LEG_DELTA(
        title = "120/240V High-Leg Delta",
        voltageString = "120V / 240V / 208V Wild Leg",
        phaseAColorName = "Black",
        phaseAColor = Color(0xFF1E293B),
        phaseBColorName = "Orange (208V High-Leg)",
        phaseBColor = Color(0xFFF97316),
        phaseCColorName = "Blue",
        phaseCColor = Color(0xFF38BDF8),
        neutralColorName = "White",
        neutralColor = Color(0xFFF8FAFC),
        groundColorName = "Green",
        groundColor = Color(0xFF10B981),
        description = "Delta with center-tap (Phase B is mandatory Orange per NEC 110.15)"
    ),
    CANADIAN_CEC_3PHASE(
        title = "Canadian 120/208V (CEC)",
        voltageString = "120V / 208V CEC",
        phaseAColorName = "Red",
        phaseAColor = Color(0xFFEF4444),
        phaseBColorName = "Black",
        phaseBColor = Color(0xFF1E293B),
        phaseCColorName = "Blue",
        phaseCColor = Color(0xFF38BDF8),
        neutralColorName = "White",
        neutralColor = Color(0xFFF8FAFC),
        groundColorName = "Green",
        groundColor = Color(0xFF10B981),
        description = "Canadian Electrical Code standard (Red / Black / Blue)"
    );

    fun getCircuitInfo(circuitNumber: Int): CircuitColorInfo {
        val row = (circuitNumber - 1) / 2
        val isOdd = circuitNumber % 2 != 0
        val side = if (isOdd) "Left Column" else "Right Column"

        return when (this) {
            RESIDENTIAL_120_240V -> {
                val isLine1 = row % 2 == 0
                val phaseLetter = if (isLine1) "Line 1 (A)" else "Line 2 (B)"
                val colorName = if (isLine1) phaseAColorName else phaseBColorName
                val color = if (isLine1) phaseAColor else phaseBColor
                CircuitColorInfo(
                    circuitNumber = circuitNumber,
                    phase = phaseLetter,
                    colorName = colorName,
                    color = color,
                    voltageToNeutral = "120V",
                    voltagePhaseToPhase = "240V",
                    panelSide = side,
                    row = row + 1,
                    pullingLabel = "#$circuitNumber [$colorName] 120V"
                )
            }
            HIGH_LEG_DELTA -> {
                val phaseIdx = row % 3
                val phaseLetter = when (phaseIdx) {
                    0 -> "Phase A"
                    1 -> "Phase B (High-Leg)"
                    else -> "Phase C"
                }
                val colorName = when (phaseIdx) {
                    0 -> phaseAColorName
                    1 -> phaseBColorName
                    else -> phaseCColorName
                }
                val color = when (phaseIdx) {
                    0 -> phaseAColor
                    1 -> phaseBColor
                    else -> phaseCColor
                }
                val vToN = if (phaseIdx == 1) "208V (High-Leg)" else "120V"
                CircuitColorInfo(
                    circuitNumber = circuitNumber,
                    phase = phaseLetter,
                    colorName = colorName,
                    color = color,
                    voltageToNeutral = vToN,
                    voltagePhaseToPhase = "240V",
                    panelSide = side,
                    row = row + 1,
                    pullingLabel = "#$circuitNumber [$colorName] $vToN"
                )
            }
            else -> {
                val phaseIdx = row % 3
                val phaseLetter = when (phaseIdx) {
                    0 -> "Phase A"
                    1 -> "Phase B"
                    else -> "Phase C"
                }
                val colorName = when (phaseIdx) {
                    0 -> phaseAColorName
                    1 -> phaseBColorName
                    else -> phaseCColorName
                }
                val color = when (phaseIdx) {
                    0 -> phaseAColor
                    1 -> phaseBColor
                    else -> phaseCColor
                }
                val vToN = if (this == INDUSTRIAL_277_480V) "277V" else "120V"
                val vToP = if (this == INDUSTRIAL_277_480V) "480V" else "208V"
                CircuitColorInfo(
                    circuitNumber = circuitNumber,
                    phase = phaseLetter,
                    colorName = colorName,
                    color = color,
                    voltageToNeutral = vToN,
                    voltagePhaseToPhase = vToP,
                    panelSide = side,
                    row = row + 1,
                    pullingLabel = "#$circuitNumber [$colorName] $vToN"
                )
            }
        }
    }
}

/**
 * Result of circuit lookup
 */
data class CircuitColorInfo(
    val circuitNumber: Int,
    val phase: String,
    val colorName: String,
    val color: Color,
    val voltageToNeutral: String,
    val voltagePhaseToPhase: String,
    val panelSide: String,
    val row: Int,
    val pullingLabel: String
)

/**
 * Circuit Pulling Notes & Calculations
 */
data class CircuitPullCalculation(
    val conduitLengthFeet: Double,
    val startSlackFeet: Double,
    val endSlackFeet: Double,
    val pullingTailFeet: Double,
    val conductorCount: Int,
    val conductorGauge: WireGauge,
    val totalLengthPerConductorFeet: Double,
    val totalWireFeetNeeded: Double,
    val estimatedLubeGallons: Double,
    val maxTensionLbs: Double,
    val cumulativeDegrees: Double,
    val degreesRemainingTo360: Double,
    val isOver360Rule: Boolean,
    val pullingChecklist: List<String>
)

/**
 * Conductor gauges and THHN cross-sectional area (sq in) used for pulling tension estimates
 */
enum class WireGauge(
    val label: String,
    val thhnAreaSqIn: Double
) {
    AWG_14("14 AWG", 0.0097),
    AWG_12("12 AWG", 0.0133),
    AWG_10("10 AWG", 0.0211),
    AWG_8("8 AWG", 0.0366),
    AWG_6("6 AWG", 0.0507),
    AWG_4("4 AWG", 0.0824),
    AWG_3("3 AWG", 0.0973),
    AWG_2("2 AWG", 0.1158),
    AWG_1("1 AWG", 0.1562),
    AWG_1_0("1/0 AWG", 0.1855),
    AWG_2_0("2/0 AWG", 0.2223),
    AWG_3_0("3/0 AWG", 0.2679),
    AWG_4_0("4/0 AWG", 0.3237),
    KCMIL_250("250 kcmil", 0.3970),
    KCMIL_350("350 kcmil", 0.5242),
    KCMIL_500("500 kcmil", 0.7073)
}

