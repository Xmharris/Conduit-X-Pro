package com.example.calculator

import com.example.model.*
import kotlin.math.*

object ElectricBenderMath {

    fun calculateElectricBend(
        benderStyle: BenderStyle,
        conduitType: ConduitType,
        conduitSize: ConduitSize,
        desiredAngle: Double
    ): ElectricBenderResult {
        val springback = benderStyle.getSpringback(conduitType)
        val dialTarget = desiredAngle + springback
        val clr = benderStyle.getCenterlineRadius(conduitSize)
        val rollerSetting = benderStyle.getRollerNotchSetting(conduitSize, conduitType)

        // Arc travel along shoe
        val advanceTravel = 2.0 * Math.PI * clr * (desiredAngle / 360.0)

        // Ram stroke for hydraulic cylinder: R * (1 - cos(theta)) + 1.25" base advance
        val rad = Math.toRadians(desiredAngle)
        val ramStroke = (clr * (1.0 - cos(rad))) + 1.25

        val instructions = when (benderStyle) {
            BenderStyle.ELECTRIC_ROTARY_555 -> listOf(
                "1. Mount ${conduitType.title} ${conduitSize.label} shoe on electric power bender drive spindle.",
                "2. Adjust squeeze roller to '$rollerSetting' to maintain circular profile without wrinkling.",
                "3. Set digital angle stop dial to ${String.format("%.1f", dialTarget)}° (programmed for ${String.format("%.1f", springback)}° springback overbend).",
                "4. Align conduit reference mark with the Hook of the shoe.",
                "5. Depress foot pedal until the auto-limit switch stops rotation at exactly ${desiredAngle.toInt()}° true bend.",
                "Shoe Centerline Radius is ${FractionFormatter.format(clr, false)}. Developed arc travel is ${FractionFormatter.format(advanceTravel, false)}."
            )
            BenderStyle.HYDRAULIC_RAM_881 -> listOf(
                "1. Install ${conduitSize.label} one-shot bending shoe and corresponding support rollers in frame.",
                "2. Set scale pointer to zero with conduit loaded snugly against shoe.",
                "3. Advance hydraulic pump until cylinder ram extends ${FractionFormatter.format(ramStroke, false)} on scale.",
                "4. Allow ${String.format("%.1f", springback)}° springback relaxation upon pressure release.",
                "5. Ensure hydraulic pressure stays below 6,000 PSI to protect pipe integrity."
            )
            BenderStyle.MECHANICAL_RATCHET -> listOf(
                "1. Lock conduit into shoe hook and adjust roller support pin to '$rollerSetting'.",
                "2. Ratchet handle forward, monitoring angle protractor on cheek.",
                "3. Overbend to ${String.format("%.1f", dialTarget)}° to compensate for ${String.format("%.1f", springback)}° springback.",
                "4. Release ratchet pawl and check true angle with magnetic digital level."
            )
            BenderStyle.HAND_BENDER -> listOf(
                "1. Align Arrow or Rim Notch with designated mark.",
                "2. Apply steady downward foot pressure directly on bender shoe heel.",
                "3. Overbend approximately ${String.format("%.1f", springback)}° past target line to account for springback."
            )
        }

        return ElectricBenderResult(
            benderStyle = benderStyle,
            desiredAngle = desiredAngle,
            springbackDegrees = springback,
            electricDialTargetDegrees = dialTarget,
            centerlineRadiusInches = clr,
            ramStrokeInches = ramStroke,
            rollerNotchSetting = rollerSetting,
            advanceTravelInches = advanceTravel,
            instructions = instructions
        )
    }
}
