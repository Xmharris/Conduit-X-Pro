package com.example.model

/**
 * Conduit types supported by contractors:
 * - EMT: Electrical Metallic Tubing (thin-wall)
 * - IMC: Intermediate Metal Conduit (medium-wall)
 * - RIGID: Rigid Metal Conduit (heavy-wall, threaded)
 */
enum class ConduitType(
    val title: String,
    val fullName: String,
    val code: String,
    val description: String
) {
    EMT("EMT", "Electrical Metallic Tubing", "EMT", "Lightweight thin-wall conduit, standard hand bender"),
    IMC("IMC", "Intermediate Metal Conduit", "IMC", "Heavier wall than EMT, galvanized steel"),
    RIGID("Rigid (RMC)", "Rigid Metal Conduit", "RMC", "Thickest threaded heavy-wall steel or aluminum")
}

/**
 * Standard trade sizes and internal diameters per NEC Chapter 9, Table 4.
 */
enum class ConduitSize(
    val label: String,
    val nominalInches: Double,
    val emtInternalDiameter: Double,
    val imcInternalDiameter: Double,
    val rigidInternalDiameter: Double,
    // 90-degree Take-up (stub deduct) in inches
    val emtTakeUp: Double,
    val imcTakeUp: Double,
    val rigidTakeUp: Double
) {
    HALF("1/2\"", 0.5, 0.622, 0.660, 0.632, 5.0, 6.0, 6.0),
    THREE_QUARTERS("3/4\"", 0.75, 0.824, 0.869, 0.836, 6.0, 8.0, 8.0),
    ONE("1\"", 1.0, 1.049, 1.105, 1.063, 8.0, 10.0, 10.0),
    ONE_AND_ONE_FOURTH("1-1/4\"", 1.25, 1.380, 1.448, 1.394, 11.0, 12.5, 13.0),
    ONE_AND_HALF("1-1/2\"", 1.5, 1.610, 1.683, 1.624, 13.0, 14.5, 15.0),
    TWO("2\"", 2.0, 2.067, 2.150, 2.083, 15.0, 17.0, 18.0),
    TWO_AND_HALF("2-1/2\"", 2.5, 2.731, 2.557, 2.469, 18.0, 20.0, 21.0),
    THREE("3\"", 3.0, 3.356, 3.176, 3.068, 21.0, 24.0, 25.0),
    FOUR("4\"", 4.0, 4.334, 4.166, 4.026, 28.0, 30.0, 32.0);

    fun getInternalDiameter(type: ConduitType): Double = when (type) {
        ConduitType.EMT -> emtInternalDiameter
        ConduitType.IMC -> imcInternalDiameter
        ConduitType.RIGID -> rigidInternalDiameter
    }

    fun getTotalAreaSqIn(type: ConduitType): Double {
        val radius = getInternalDiameter(type) / 2.0
        return Math.PI * radius * radius
    }

    fun getTakeUp(type: ConduitType): Double = when (type) {
        ConduitType.EMT -> emtTakeUp
        ConduitType.IMC -> imcTakeUp
        ConduitType.RIGID -> rigidTakeUp
    }

    /**
     * Approximate gain per 90 degree bend (in inches)
     * Gain = (2 * Radius) - (PI/2 * Radius)
     */
    fun getGain(type: ConduitType): Double = when (type) {
        ConduitType.EMT -> when (this) {
            HALF -> 2.625
            THREE_QUARTERS -> 3.25
            ONE -> 4.0
            ONE_AND_ONE_FOURTH -> 5.5
            ONE_AND_HALF -> 6.5
            TWO -> 7.5
            else -> 9.0
        }
        ConduitType.IMC, ConduitType.RIGID -> when (this) {
            HALF -> 3.0
            THREE_QUARTERS -> 4.0
            ONE -> 5.0
            ONE_AND_ONE_FOURTH -> 6.5
            ONE_AND_HALF -> 7.5
            TWO -> 9.0
            else -> 11.0
        }
    }
}

/**
 * Conduit bending operations supported
 */
enum class BendType(val label: String, val shortDesc: String) {
    SADDLE_3_POINT("3-Point Saddle", "Bridge over round pipes or obstacles"),
    OFFSET("Offset", "Shift elevation or clear structural steps"),
    KICK_90("90° Stub with Kick", "Stub-up with directional elevation change"),
    SADDLE_4_POINT("4-Point Saddle", "Bridge over wide rectangular obstacles or ducts"),
    STUB_90("90° Stub-Up", "Standard 90° turn into boxes or panels")
}

/**
 * Standard bend angles with contractor multipliers and shrink per inch of offset
 */
enum class BendAngle(
    val degrees: Double,
    val multiplier: Double,
    val shrinkPerInch: Double,
    val label: String
) {
    DEG_10(10.0, 6.0, 1.0 / 16.0, "10° (x6.0)"),
    DEG_22_5(22.5, 2.613, 3.0 / 16.0, "22.5° (x2.6)"),
    DEG_30(30.0, 2.0, 1.0 / 4.0, "30° (x2.0)"),
    DEG_45(45.0, 1.414, 3.0 / 8.0, "45° (x1.4)"),
    DEG_60(60.0, 1.155, 1.0 / 2.0, "60° (x1.2)");

    companion object {
        fun fromDegrees(deg: Double): BendAngle =
            values().minByOrNull { Math.abs(it.degrees - deg) } ?: DEG_30
    }
}

/**
 * 3-Point Saddle center angle options
 */
enum class SaddleCenterAngle(
    val centerDegrees: Double,
    val outerDegrees: Double,
    val multiplier: Double,
    val shrinkPerInch: Double,
    val label: String
) {
    DEG_45_CENTER(45.0, 22.5, 2.5, 3.0 / 16.0, "45° Center (22.5° Outer) - Standard"),
    DEG_30_CENTER(30.0, 15.0, 3.864, 1.0 / 8.0, "30° Center (15° Outer) - Low Profile"),
    DEG_60_CENTER(60.0, 30.0, 2.0, 1.0 / 4.0, "60° Center (30° Outer) - Tight Clearance");
}

/**
 * Result data classes for each bend calculation
 */
data class Saddle3PointResult(
    val obstacleHeight: Double,
    val distanceToCenter: Double,
    val centerAngle: Double,
    val outerAngle: Double,
    val shrink: Double,
    val distanceBetweenMarks: Double,
    val mark1Left: Double,
    val mark2Center: Double,
    val mark3Right: Double,
    val instructions: List<String>
)

data class OffsetResult(
    val offsetDepth: Double,
    val distanceToObstruction: Double,
    val angle: Double,
    val multiplier: Double,
    val distanceBetweenBends: Double,
    val totalShrink: Double,
    val mark1: Double,
    val mark2: Double,
    val instructions: List<String>
)

data class KickResult(
    val stubHeight: Double,
    val kickRise: Double,
    val kickAngle: Double,
    val takeUpDeduct: Double,
    val stubMark: Double,
    val kickDistanceToApex: Double,
    val kickMark: Double,
    val totalDevelopedLength: Double,
    val instructions: List<String>
)

data class Saddle4PointResult(
    val obstacleHeight: Double,
    val obstacleWidth: Double,
    val distanceToObstacle: Double,
    val angle: Double,
    val multiplier: Double,
    val distanceBetweenBends: Double,
    val totalShrink: Double,
    val mark1: Double,
    val mark2: Double,
    val mark3: Double,
    val mark4: Double,
    val instructions: List<String>
)

data class Stub90Result(
    val targetHeight: Double,
    val takeUpDeduct: Double,
    val stubMark: Double,
    val gain: Double,
    val instructions: List<String>
)
