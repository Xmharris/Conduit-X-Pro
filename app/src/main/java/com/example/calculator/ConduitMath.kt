package com.example.calculator

import com.example.model.*
import kotlin.math.max

object ConduitMath {

    /**
     * Calculate 3-Point Saddle:
     * - Obstacle Height (depth of obstacle / rise required)
     * - Distance to Center of Obstacle from reference end
     * - Saddle Center Angle (45° center with 22.5° outers, 30° center with 15° outers, or 60° center with 30° outers)
     */
    fun calculate3PointSaddle(
        obstacleHeight: Double,
        distanceToCenter: Double,
        centerAngle: SaddleCenterAngle,
        conduitType: ConduitType,
        conduitSize: ConduitSize
    ): Saddle3PointResult {
        val shrink = obstacleHeight * centerAngle.shrinkPerInch
        val centerMark = distanceToCenter + shrink
        val distanceBetweenMarks = obstacleHeight * centerAngle.multiplier
        val mark1Left = max(0.0, centerMark - distanceBetweenMarks)
        val mark3Right = centerMark + distanceBetweenMarks

        val instructions = listOf(
            "1. Measure from end of conduit: Mark 1 at ${FractionFormatter.format(mark1Left)}, Center (Mark 2) at ${FractionFormatter.format(centerMark)}, and Mark 3 at ${FractionFormatter.format(mark3Right)}.",
            "2. Align Center Mark (Mark 2) with the Rim Notch / Center of Bend mark on the bender shoe.",
            "3. Bend center mark to ${centerAngle.centerDegrees.toInt()}°.",
            "4. Rotate conduit 180° on axis. Align Mark 1 with the Arrow symbol on the bender shoe and bend to ${centerAngle.outerDegrees}° in opposite direction.",
            "5. Push conduit forward, keep orientation, align Mark 3 with the Arrow symbol, and bend to ${centerAngle.outerDegrees}° in same direction as Mark 1.",
            "Conduit will clear a ${FractionFormatter.format(obstacleHeight, false)} obstacle with exact ${FractionFormatter.format(shrink, false)} shrink compensation."
        )

        return Saddle3PointResult(
            obstacleHeight = obstacleHeight,
            distanceToCenter = distanceToCenter,
            centerAngle = centerAngle.centerDegrees,
            outerAngle = centerAngle.outerDegrees,
            shrink = shrink,
            distanceBetweenMarks = distanceBetweenMarks,
            mark1Left = mark1Left,
            mark2Center = centerMark,
            mark3Right = mark3Right,
            instructions = instructions
        )
    }

    /**
     * Calculate Offset:
     * - Offset Depth (rise / shift in inches)
     * - Distance to Obstruction (where second bend must land)
     * - Bend Angle (10°, 22.5°, 30°, 45°, 60°)
     */
    fun calculateOffset(
        offsetDepth: Double,
        distanceToObstruction: Double,
        bendAngle: BendAngle,
        conduitType: ConduitType,
        conduitSize: ConduitSize
    ): OffsetResult {
        val distanceBetweenBends = offsetDepth * bendAngle.multiplier
        val totalShrink = offsetDepth * bendAngle.shrinkPerInch
        val mark1 = if (distanceToObstruction > 0) {
            max(0.0, distanceToObstruction - totalShrink)
        } else {
            2.0 // Minimum 2" margin from conduit edge
        }
        val mark2 = mark1 + distanceBetweenBends

        val instructions = listOf(
            "1. Measure from conduit end: Mark 1 at ${FractionFormatter.format(mark1)} and Mark 2 at ${FractionFormatter.format(mark2)}.",
            "2. Distance between marks is ${FractionFormatter.format(distanceBetweenBends)} using multiplier ${bendAngle.multiplier}.",
            "3. Align Arrow on bender shoe with Mark 1 and bend to ${bendAngle.degrees.toInt()}°.",
            "4. Rotate conduit exactly 180° on its longitudinal axis (sight down pipe to prevent doglegs).",
            "5. Align Arrow on bender shoe with Mark 2 and bend to ${bendAngle.degrees.toInt()}° in reverse direction.",
            "Total shrink consumed is ${FractionFormatter.format(totalShrink, false)}."
        )

        return OffsetResult(
            offsetDepth = offsetDepth,
            distanceToObstruction = distanceToObstruction,
            angle = bendAngle.degrees,
            multiplier = bendAngle.multiplier,
            distanceBetweenBends = distanceBetweenBends,
            totalShrink = totalShrink,
            mark1 = mark1,
            mark2 = mark2,
            instructions = instructions
        )
    }

    /**
     * Calculate 90° Stub with Kick:
     * - Stub-Up Height (vertical rise from floor/box to horizontal run)
     * - Kick Rise (elevation change needed on the kick leg)
     * - Kick Angle (10°, 15°, 22.5°, 30°, 45°)
     */
    fun calculateKick(
        stubHeight: Double,
        kickRise: Double,
        kickAngle: BendAngle,
        conduitType: ConduitType,
        conduitSize: ConduitSize
    ): KickResult {
        val takeUpDeduct = conduitSize.getTakeUp(conduitType)
        val stubMark = max(1.0, stubHeight - takeUpDeduct)
        val kickDistanceToApex = kickRise * kickAngle.multiplier
        val gain = conduitSize.getGain(conduitType)
        val kickMark = stubMark + gain + kickDistanceToApex
        val totalDevelopedLength = stubHeight + kickDistanceToApex + 12.0 // Suggested cut length

        val instructions = listOf(
            "1. 90° Stub: Subtract take-up of ${FractionFormatter.format(takeUpDeduct, false)} (${conduitType.title} ${conduitSize.label}) from stub height ${FractionFormatter.format(stubHeight, false)} -> Mark 1 at ${FractionFormatter.format(stubMark)}.",
            "2. Align Arrow with Mark 1 and bend a crisp 90° stub.",
            "3. For the Kick: Measure ${FractionFormatter.format(kickDistanceToApex)} along the conduit from the back of the 90° bend to establish Kick Mark 2.",
            "4. Place Arrow on Kick Mark 2, rotate conduit to align kick direction (in-plane or off-plane), and bend to ${kickAngle.degrees.toInt()}°.",
            "This produces a 90° stub at ${FractionFormatter.format(stubHeight, false)} with an integrated ${FractionFormatter.format(kickRise, false)} kick elevation."
        )

        return KickResult(
            stubHeight = stubHeight,
            kickRise = kickRise,
            kickAngle = kickAngle.degrees,
            takeUpDeduct = takeUpDeduct,
            stubMark = stubMark,
            kickDistanceToApex = kickDistanceToApex,
            kickMark = kickMark,
            totalDevelopedLength = totalDevelopedLength,
            instructions = instructions
        )
    }

    /**
     * Calculate 4-Point Saddle:
     * - Obstacle Height
     * - Obstacle Width (span of rectangular duct/barrier)
     * - Distance to Obstacle
     * - Bend Angle (typically 30° or 22.5°)
     */
    fun calculate4PointSaddle(
        obstacleHeight: Double,
        obstacleWidth: Double,
        distanceToObstacle: Double,
        bendAngle: BendAngle,
        conduitType: ConduitType,
        conduitSize: ConduitSize
    ): Saddle4PointResult {
        val distanceBetweenBends = obstacleHeight * bendAngle.multiplier
        val shrinkPerSide = obstacleHeight * bendAngle.shrinkPerInch
        val totalShrink = shrinkPerSide * 2.0

        val mark1 = max(0.0, distanceToObstacle - shrinkPerSide)
        val mark2 = mark1 + distanceBetweenBends
        val mark3 = mark2 + obstacleWidth
        val mark4 = mark3 + distanceBetweenBends

        val instructions = listOf(
            "1. Mark 1 at ${FractionFormatter.format(mark1)}, Mark 2 at ${FractionFormatter.format(mark2)} (Rise offset).",
            "2. Flat span across obstruction is ${FractionFormatter.format(obstacleWidth, false)}: Mark 3 at ${FractionFormatter.format(mark3)} and Mark 4 at ${FractionFormatter.format(mark4)} (Return offset).",
            "3. First Offset: Align Arrow at Mark 1, bend to ${bendAngle.degrees.toInt()}°. Rotate 180°, align Arrow at Mark 2, bend ${bendAngle.degrees.toInt()}°.",
            "4. Second Offset: Align Arrow at Mark 3, bend to ${bendAngle.degrees.toInt()}°. Rotate 180°, align Arrow at Mark 4, bend ${bendAngle.degrees.toInt()}° back parallel.",
            "Span will clear a ${FractionFormatter.format(obstacleWidth, false)} wide x ${FractionFormatter.format(obstacleHeight, false)} tall obstruction."
        )

        return Saddle4PointResult(
            obstacleHeight = obstacleHeight,
            obstacleWidth = obstacleWidth,
            distanceToObstacle = distanceToObstacle,
            angle = bendAngle.degrees,
            multiplier = bendAngle.multiplier,
            distanceBetweenBends = distanceBetweenBends,
            totalShrink = totalShrink,
            mark1 = mark1,
            mark2 = mark2,
            mark3 = mark3,
            mark4 = mark4,
            instructions = instructions
        )
    }

    /**
     * Standard 90° Stub-Up
     */
    fun calculateStub90(
        targetHeight: Double,
        conduitType: ConduitType,
        conduitSize: ConduitSize
    ): Stub90Result {
        val takeUpDeduct = conduitSize.getTakeUp(conduitType)
        val stubMark = max(0.0, targetHeight - takeUpDeduct)
        val gain = conduitSize.getGain(conduitType)

        val instructions = listOf(
            "1. Take-Up deduct for ${conduitType.title} ${conduitSize.label} is ${FractionFormatter.format(takeUpDeduct, false)}.",
            "2. Mark stub at: ${FractionFormatter.format(targetHeight, false)} - ${FractionFormatter.format(takeUpDeduct, false)} = ${FractionFormatter.format(stubMark)} from conduit end.",
            "3. Align bender Arrow with this mark and bend until the conduit reaches 90° on the level.",
            "4. Approximate gain is ${FractionFormatter.format(gain, false)}."
        )

        return Stub90Result(
            targetHeight = targetHeight,
            takeUpDeduct = takeUpDeduct,
            stubMark = stubMark,
            gain = gain,
            instructions = instructions
        )
    }
}
