package com.example.model

/**
 * Conductor insulation types per NEC Table 5
 */
enum class WireInsulation(val label: String) {
    THHN_THWN2("THHN / THWN-2"),
    XHHW("XHHW / XHHW-2")
}

/**
 * Conductor gauges with cross-sectional areas in square inches (NEC Ch 9 Table 5)
 */
enum class WireGauge(
    val label: String,
    val thhnAreaSqIn: Double,
    val xhhwAreaSqIn: Double,
    val diameterInches: Double,
    val boxVolumeCuIn: Double // NEC 314.16(B) volume allowance in cu. inches
) {
    AWG_14("14 AWG", 0.0097, 0.0139, 0.111, 2.00),
    AWG_12("12 AWG", 0.0133, 0.0181, 0.130, 2.25),
    AWG_10("10 AWG", 0.0211, 0.0243, 0.164, 2.50),
    AWG_8("8 AWG", 0.0366, 0.0437, 0.216, 3.00),
    AWG_6("6 AWG", 0.0507, 0.0590, 0.254, 5.00),
    AWG_4("4 AWG", 0.0824, 0.0814, 0.324, 6.00),
    AWG_3("3 AWG", 0.0973, 0.0962, 0.352, 7.00),
    AWG_2("2 AWG", 0.1158, 0.1146, 0.384, 8.00),
    AWG_1("1 AWG", 0.1562, 0.1399, 0.446, 9.00),
    AWG_1_0("1/0 AWG", 0.1855, 0.1652, 0.486, 10.00),
    AWG_2_0("2/0 AWG", 0.2223, 0.1979, 0.532, 11.50),
    AWG_3_0("3/0 AWG", 0.2679, 0.2376, 0.584, 13.00),
    AWG_4_0("4/0 AWG", 0.3237, 0.2865, 0.642, 15.00),
    KCMIL_250("250 kcmil", 0.3970, 0.3567, 0.711, 18.00),
    KCMIL_350("350 kcmil", 0.5242, 0.4717, 0.817, 22.00),
    KCMIL_500("500 kcmil", 0.7073, 0.6362, 0.949, 28.00);

    fun getArea(insulation: WireInsulation): Double = when (insulation) {
        WireInsulation.THHN_THWN2 -> thhnAreaSqIn
        WireInsulation.XHHW -> xhhwAreaSqIn
    }
}

/**
 * An item in the wire fill list
 */
data class ConductorItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val gauge: WireGauge,
    val count: Int,
    val insulation: WireInsulation = WireInsulation.THHN_THWN2,
    val isGround: Boolean = false,
    val label: String = ""
)

/**
 * Compliance status for wire fill & box fill
 */
enum class FillCompliance(val label: String) {
    COMPLIANT("NEC Compliant"),
    WARNING("Near Capacity (>35%)"),
    OVERFILLED("Violation (Exceeds Limit)")
}

/**
 * Computed Wire Fill Result
 */
data class WireFillResult(
    val conduitType: ConduitType,
    val conduitSize: ConduitSize,
    val totalConduitArea: Double,
    val maxAllowedPercent: Double,
    val allowableArea: Double,
    val totalWireCount: Int,
    val totalConductorArea: Double,
    val actualFillPercent: Double,
    val remainingArea: Double,
    val compliance: FillCompliance,
    val conductorBreakdown: List<ConductorSummary>
)

data class ConductorSummary(
    val description: String,
    val count: Int,
    val unitArea: Double,
    val totalArea: Double,
    val percentageOfAllowed: Double
)

/**
 * Standard Electrical Boxes per NEC 314.16(A)
 */
enum class StandardBoxType(
    val label: String,
    val dimensions: String,
    val volumeCuIn: Double,
    val category: String
) {
    SQ_4_1_5("4\" Square x 1-1/2\"", "4 x 4 x 1-1/2 in", 21.0, "Square (4S)"),
    SQ_4_2_125("4\" Square x 2-1/8\"", "4 x 4 x 2-1/8 in", 30.3, "Square (4S)"),
    SQ_4_11_16_1_5("4-11/16\" Square x 1-1/2\"", "4-11/16 x 4-11/16 x 1-1/2 in", 29.5, "Large Square (5S)"),
    SQ_4_11_16_2_125("4-11/16\" Square x 2-1/8\"", "4-11/16 x 4-11/16 x 2-1/8 in", 42.0, "Large Square (5S)"),
    OCT_4_1_5("4\" Octagonal x 1-1/2\"", "4 x 1-1/2 in Round/Oct", 15.5, "Octagonal"),
    OCT_4_2_125("4\" Octagonal x 2-1/8\"", "4 x 2-1/8 in Round/Oct", 21.5, "Octagonal"),
    DEV_3_2_2_5("Device Box 3\" x 2\" x 2-1/2\"", "3 x 2 x 2-1/2 in", 12.5, "Single Gang"),
    DEV_3_2_3_5("Device Box 3\" x 2\" x 3-1/2\"", "3 x 2 x 3-1/2 in", 18.0, "Single Gang"),
    HANDY_4_2_1_8("Handy Box 4\" x 2-1/8\" x 1-7/8\"", "4 x 2-1/8 x 1-7/8 in", 13.0, "Handy / Utility"),
    CUSTOM("Custom Volume Box", "User Specified", 25.0, "Custom");
}

/**
 * Box Fill Allowance breakdown items per NEC 314.16(B)
 */
data class BoxFillBreakdownItem(
    val title: String,
    val description: String,
    val count: Int,
    val volumeEach: Double,
    val totalVolume: Double
)

data class BoxFillResult(
    val boxType: StandardBoxType,
    val boxCapacityCuIn: Double,
    val mudRingCuIn: Double,
    val totalCapacityCuIn: Double,
    val totalRequiredCuIn: Double,
    val remainingCuIn: Double,
    val fillPercent: Double,
    val compliance: FillCompliance,
    val breakdown: List<BoxFillBreakdownItem>
)
