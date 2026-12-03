package com.example.model

/**
 * Electric & Mechanical Bender Styles used by electrical contractors
 */
enum class BenderStyle(
    val title: String,
    val shortName: String,
    val description: String,
    val isElectricOrPowered: Boolean
) {
    HAND_BENDER(
        "Hand Bender (Manual)",
        "Hand Bender",
        "Manual shoe bender (Klein, Ideal, Greenlee) with Arrow, Rim Notch & Star",
        false
    ),
    ELECTRIC_ROTARY_555(
        "Electric Rotary (Greenlee 555 / Triple Nickel)",
        "Electric 555",
        "Motorized powered shoe bender with digital angle dial and springback dial",
        true
    ),
    HYDRAULIC_RAM_881(
        "Hydraulic Ram (Greenlee 881 / One-Shot)",
        "Hydraulic 881",
        "Hydraulic cylinder with piston ram stroke and calibrated scale for large conduit",
        true
    ),
    MECHANICAL_RATCHET(
        "Mechanical Ratchet (Chicago 1800)",
        "Ratchet Bender",
        "Heavy-duty mechanical ratchet drive with angle pointer and roller support",
        false
    );

    /**
     * Approximate springback in degrees for this bender style by conduit type
     */
    fun getSpringback(conduitType: ConduitType): Double = when (this) {
        HAND_BENDER -> when (conduitType) {
            ConduitType.EMT -> 1.5
            ConduitType.IMC -> 2.5
            ConduitType.RIGID -> 3.0
        }
        ELECTRIC_ROTARY_555 -> when (conduitType) {
            ConduitType.EMT -> 2.5
            ConduitType.IMC -> 3.5
            ConduitType.RIGID -> 4.0
        }
        HYDRAULIC_RAM_881 -> when (conduitType) {
            ConduitType.EMT -> 3.0
            ConduitType.IMC -> 4.0
            ConduitType.RIGID -> 4.5
        }
        MECHANICAL_RATCHET -> when (conduitType) {
            ConduitType.EMT -> 2.0
            ConduitType.IMC -> 3.0
            ConduitType.RIGID -> 3.5
        }
    }

    /**
     * Centerline radius (CLR) in inches for powered shoes by size
     */
    fun getCenterlineRadius(size: ConduitSize): Double = when (size) {
        ConduitSize.HALF -> 4.3125 // 4-5/16"
        ConduitSize.THREE_QUARTERS -> 5.375 // 5-3/8"
        ConduitSize.ONE -> 6.500 // 6-1/2"
        ConduitSize.ONE_AND_ONE_FOURTH -> 8.750 // 8-3/4"
        ConduitSize.ONE_AND_HALF -> 10.000 // 10"
        ConduitSize.TWO -> 12.000 // 12"
        ConduitSize.TWO_AND_HALF -> 15.000
        ConduitSize.THREE -> 18.000
        ConduitSize.FOUR -> 24.000
    }

    /**
     * Electric 555 roller adjustment notch (prevents conduit wrinkling / flattening)
     */
    fun getRollerNotchSetting(size: ConduitSize, conduitType: ConduitType): String = when (this) {
        ELECTRIC_ROTARY_555 -> when (size) {
            ConduitSize.HALF -> "Notch 1 (Tight Roller)"
            ConduitSize.THREE_QUARTERS -> "Notch 2"
            ConduitSize.ONE -> "Notch 3"
            ConduitSize.ONE_AND_ONE_FOURTH -> "Notch 3 - Medium Support"
            ConduitSize.ONE_AND_HALF -> "Notch 4"
            ConduitSize.TWO -> "Notch 5 (Wide Shoe)"
            else -> "Notch 5"
        }
        HYDRAULIC_RAM_881 -> "Pin hole position: ${size.label} shoe"
        MECHANICAL_RATCHET -> "Support pin: Slot ${size.label}"
        HAND_BENDER -> "Foot pedal pressure on heel"
    }
}

/**
 * Electric bender calculation result
 */
data class ElectricBenderResult(
    val benderStyle: BenderStyle,
    val desiredAngle: Double,
    val springbackDegrees: Double,
    val electricDialTargetDegrees: Double,
    val centerlineRadiusInches: Double,
    val ramStrokeInches: Double,
    val rollerNotchSetting: String,
    val advanceTravelInches: Double,
    val instructions: List<String>
)
