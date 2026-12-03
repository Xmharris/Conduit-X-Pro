package com.example

import com.example.calculator.*
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testFractionFormatter() {
        assertEquals("14 3/8\"", FractionFormatter.formatFractionOnly(14.375))
        assertEquals("7 3/16\"", FractionFormatter.formatFractionOnly(7.1875))
        assertEquals("5\"", FractionFormatter.formatFractionOnly(5.0))
        assertEquals("1/2\"", FractionFormatter.formatFractionOnly(0.5))

        // Parser tests
        assertEquals(2.5, FractionFormatter.parseInput("2.5") ?: 0.0, 0.001)
        assertEquals(2.5, FractionFormatter.parseInput("2 1/2") ?: 0.0, 0.001)
        assertEquals(0.75, FractionFormatter.parseInput("3/4") ?: 0.0, 0.001)
    }

    @Test
    fun test3PointSaddleCalculation() {
        val result = ConduitMath.calculate3PointSaddle(
            obstacleHeight = 2.5,
            distanceToCenter = 36.0,
            centerAngle = SaddleCenterAngle.DEG_45_CENTER,
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.HALF
        )

        val expectedShrink = 2.5 * (3.0 / 16.0) // 0.46875
        assertEquals(expectedShrink, result.shrink, 0.001)

        val expectedCenterMark = 36.0 + expectedShrink
        assertEquals(expectedCenterMark, result.mark2Center, 0.001)

        val expectedDistBetween = 2.5 * 2.5 // 6.25
        assertEquals(expectedDistBetween, result.distanceBetweenMarks, 0.001)
        assertEquals(expectedCenterMark - expectedDistBetween, result.mark1Left, 0.001)
        assertEquals(expectedCenterMark + expectedDistBetween, result.mark3Right, 0.001)
    }

    @Test
    fun testOffsetCalculation() {
        val result = ConduitMath.calculateOffset(
            offsetDepth = 4.0,
            distanceToObstruction = 24.0,
            bendAngle = BendAngle.DEG_30,
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.THREE_QUARTERS
        )

        // 30 degrees multiplier is 2.0
        assertEquals(8.0, result.distanceBetweenBends, 0.001)
        // 30 degrees shrink factor is 1/4" per inch of offset
        assertEquals(1.0, result.totalShrink, 0.001)
        assertEquals(23.0, result.mark1, 0.001)
        assertEquals(31.0, result.mark2, 0.001)
    }

    @Test
    fun testKickCalculation() {
        val result = ConduitMath.calculateKick(
            stubHeight = 18.0,
            kickRise = 3.0,
            kickAngle = BendAngle.DEG_30,
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.HALF
        )

        // 1/2" EMT take-up is 5"
        assertEquals(5.0, result.takeUpDeduct, 0.001)
        assertEquals(13.0, result.stubMark, 0.001)
        // 30° kick with 3" rise -> 3 * 2.0 = 6"
        assertEquals(6.0, result.kickDistanceToApex, 0.001)
    }

    @Test
    fun testWireFillCalculation() {
        val conductors = listOf(
            ConductorItem(gauge = WireGauge.AWG_12, count = 3, insulation = WireInsulation.THHN_THWN2, isGround = false),
            ConductorItem(gauge = WireGauge.AWG_12, count = 1, insulation = WireInsulation.THHN_THWN2, isGround = true)
        )

        val result = WireFillMath.calculateWireFill(
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.THREE_QUARTERS,
            conductors = conductors
        )

        // 4 conductors total -> 40% allowed fill
        assertEquals(40.0, result.maxAllowedPercent, 0.001)
        assertEquals(4, result.totalWireCount)
        assertTrue(result.actualFillPercent < 40.0)
        assertEquals(FillCompliance.COMPLIANT, result.compliance)
    }

    @Test
    fun testBoxFillCalculation() {
        val conductors = mapOf(
            WireGauge.AWG_12 to 4
        )

        val result = BoxFillMath.calculateBoxFill(
            boxType = StandardBoxType.SQ_4_1_5, // 21.0 cu in
            customBoxVolume = 0.0,
            mudRingVolume = 0.0,
            conductors = conductors, // 4 * 2.25 = 9.0 cu in
            groundCount = 2, // 1 allowance of largest ground = 2.25 cu in
            largestGroundGauge = WireGauge.AWG_12,
            deviceCount = 1, // 2 allowances of largest conductor = 4.5 cu in
            deviceGauge = WireGauge.AWG_12,
            internalClampsCount = 0,
            supportFittingsCount = 0
        )

        // Total required: 9.0 + 2.25 + 4.5 = 15.75 cu in
        assertEquals(15.75, result.totalRequiredCuIn, 0.01)
        assertEquals(21.0, result.totalCapacityCuIn, 0.01)
        assertEquals(5.25, result.remainingCuIn, 0.01)
        assertEquals(FillCompliance.COMPLIANT, result.compliance)
    }

    @Test
    fun testElectricBenderMath() {
        val result = ElectricBenderMath.calculateElectricBend(
            benderStyle = BenderStyle.ELECTRIC_ROTARY_555,
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.ONE,
            desiredAngle = 90.0
        )

        // 1" EMT on Greenlee 555 has CLR 6.5", Springback 2.5° -> dial target 92.5°
        assertEquals(6.5, result.centerlineRadiusInches, 0.01)
        assertEquals(2.5, result.springbackDegrees, 0.01)
        assertEquals(92.5, result.electricDialTargetDegrees, 0.01)
        assertTrue(result.rollerNotchSetting.isNotBlank())
    }

    @Test
    fun testPanelNumberColours() {
        val comm = PanelSystem.COMMERCIAL_120_208V

        // Circuit 1 and 2: Phase A (Black)
        assertEquals("Black", comm.getCircuitInfo(1).colorName)
        assertEquals("Phase A", comm.getCircuitInfo(1).phase)
        assertEquals("Black", comm.getCircuitInfo(2).colorName)
        assertEquals("Phase A", comm.getCircuitInfo(2).phase)

        // Circuit 3 and 4: Phase B (Red)
        assertEquals("Red", comm.getCircuitInfo(3).colorName)
        assertEquals("Phase B", comm.getCircuitInfo(3).phase)
        assertEquals("Red", comm.getCircuitInfo(4).colorName)
        assertEquals("Phase B", comm.getCircuitInfo(4).phase)

        // Circuit 5 and 6: Phase C (Blue)
        assertEquals("Blue", comm.getCircuitInfo(5).colorName)
        assertEquals("Phase C", comm.getCircuitInfo(5).phase)

        // Circuit 7: Phase A (Black)
        assertEquals("Black", comm.getCircuitInfo(7).colorName)

        // 277/480V BOY system
        val ind = PanelSystem.INDUSTRIAL_277_480V
        assertEquals("Brown", ind.getCircuitInfo(1).colorName)
        assertEquals("Orange", ind.getCircuitInfo(3).colorName)
        assertEquals("Yellow", ind.getCircuitInfo(5).colorName)

        // High-Leg Delta
        val highLeg = PanelSystem.HIGH_LEG_DELTA
        assertEquals("Orange (208V High-Leg)", highLeg.getCircuitInfo(3).colorName)
        assertEquals("208V (High-Leg)", highLeg.getCircuitInfo(3).voltageToNeutral)
    }

    @Test
    fun testCircuitPullingCumulativeDegrees() {
        // Run with 4 x 90° bends = 360° (Allowed)
        val pullUnder360 = CircuitPullingMath.calculatePull(
            conduitLengthFeet = 100.0,
            conduitSize = ConduitSize.THREE_QUARTERS,
            bendsInRunDegrees = listOf(90.0, 90.0, 90.0, 90.0),
            conductorCount = 4,
            conductorGauge = WireGauge.AWG_10
        )
        assertEquals(360.0, pullUnder360.cumulativeDegrees, 0.01)
        assertEquals(0.0, pullUnder360.degreesRemainingTo360, 0.01)
        assertFalse(pullUnder360.isOver360Rule)

        // Run with extra kick = 390° (Violation)
        val pullOver360 = CircuitPullingMath.calculatePull(
            conduitLengthFeet = 100.0,
            conduitSize = ConduitSize.THREE_QUARTERS,
            bendsInRunDegrees = listOf(90.0, 90.0, 90.0, 90.0, 30.0),
            conductorCount = 4,
            conductorGauge = WireGauge.AWG_10
        )
        assertEquals(390.0, pullOver360.cumulativeDegrees, 0.01)
        assertTrue(pullOver360.isOver360Rule)
    }
}
