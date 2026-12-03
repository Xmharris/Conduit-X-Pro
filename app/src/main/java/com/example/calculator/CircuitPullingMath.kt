package com.example.calculator

import com.example.model.CircuitPullCalculation
import com.example.model.ConduitSize
import com.example.model.WireGauge
import kotlin.math.max
import kotlin.math.min

object CircuitPullingMath {

    fun calculatePull(
        conduitLengthFeet: Double,
        conduitSize: ConduitSize,
        bendsInRunDegrees: List<Double>,
        conductorCount: Int,
        conductorGauge: WireGauge,
        startSlackFeet: Double = 3.0,
        endSlackFeet: Double = 3.0,
        pullingTailFeet: Double = 1.5
    ): CircuitPullCalculation {
        // 1. Cumulative Bend Degrees (NEC 360° Rule)
        val cumulativeDegrees = bendsInRunDegrees.sum()
        val degreesRemaining = max(0.0, 360.0 - cumulativeDegrees)
        val isOver360 = cumulativeDegrees > 360.0

        // 2. Wire Length Estimator with wave/slack factor (3%)
        val singleConductorLength = (conduitLengthFeet * 1.03) + startSlackFeet + endSlackFeet + pullingTailFeet
        val totalWireFeet = singleConductorLength * conductorCount

        // 3. Pulling Lubricant estimate (Gallons = 0.0015 * L * D)
        val estimatedLubeGallons = max(0.1, 0.0015 * conduitLengthFeet * conduitSize.nominalInches)

        // 4. Maximum Allowable Tension (Copper with pulling eye: ~10,000 lbs per sq in conductor area)
        // Basket grip on insulation limit: approx 1,000 lbs
        val maxTensionEye = conductorCount * (conductorGauge.thhnAreaSqIn * 12000.0)
        val maxTensionLbs = max(500.0, min(maxTensionEye, 2500.0))

        val checklist = mutableListOf<String>()

        if (isOver360) {
            checklist.add("⚠️ NEC VIOLATION (NEC 358.26 / 344.26): Run has ${cumulativeDegrees.toInt()}° of bends. Maximum allowed is 360° between pull points. Add a C, LB, or 4x4 junction box.")
        } else {
            checklist.add("✅ NEC 360° Rule Passed: ${cumulativeDegrees.toInt()}° total bends (${degreesRemaining.toInt()}° remaining allowable).")
        }

        checklist.add("• Total wire per conductor: ${String.format("%.1f", singleConductorLength)} ft (includes ${startSlackFeet.toInt()} ft start makeup, ${endSlackFeet.toInt()} ft end panel loop, and ${pullingTailFeet} ft pulling tail).")
        checklist.add("• Total wire order for $conductorCount conductors: ${String.format("%.0f", totalWireFeet)} ft.")
        checklist.add("• Recommended pulling lubricant: ~${String.format("%.2f", estimatedLubeGallons)} gallons (${String.format("%.1f", estimatedLubeGallons * 4.0)} quarts) of polymer-based wire lube.")
        checklist.add("• Maximum safe tension limit: ${String.format("%.0f", maxTensionLbs)} lbs. Use an anti-twist ball-bearing swivel between pulling rope and grip.")
        checklist.add("• Feed from highest or furthest box toward panel to minimize sidewall bearing friction on bends.")
        checklist.add("• Clearly phase-tape or number-label conductors at both feeding and pulling ends before cutting.")

        return CircuitPullCalculation(
            conduitLengthFeet = conduitLengthFeet,
            startSlackFeet = startSlackFeet,
            endSlackFeet = endSlackFeet,
            pullingTailFeet = pullingTailFeet,
            conductorCount = conductorCount,
            conductorGauge = conductorGauge,
            totalLengthPerConductorFeet = singleConductorLength,
            totalWireFeetNeeded = totalWireFeet,
            estimatedLubeGallons = estimatedLubeGallons,
            maxTensionLbs = maxTensionLbs,
            cumulativeDegrees = cumulativeDegrees,
            degreesRemainingTo360 = degreesRemaining,
            isOver360Rule = isOver360,
            pullingChecklist = checklist
        )
    }
}
