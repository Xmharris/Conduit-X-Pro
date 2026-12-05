package com.example

import com.example.calculator.CircuitPullingMath
import com.example.calculator.ConduitMath
import com.example.calculator.ElectricBenderMath
import com.example.calculator.FractionFormatter
import com.example.model.BendAngle
import com.example.model.BenderStyle
import com.example.model.BugCategory
import com.example.model.BugSeverity
import com.example.model.BugStatus
import com.example.model.ConduitSize
import com.example.model.ConduitType
import com.example.model.DeviceDiagnostics
import com.example.model.PanelSystem
import com.example.model.SaddleCenterAngle
import com.example.model.WireGauge
import com.example.model.buildBugReportCreatePayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testFractionFormatter() {
        assertEquals("14 3/8\"", FractionFormatter.formatFractionOnly(14.375))
        assertEquals("7 3/16\"", FractionFormatter.formatFractionOnly(7.1875))
        assertEquals("5\"", FractionFormatter.formatFractionOnly(5.0))
        assertEquals("1/2\"", FractionFormatter.formatFractionOnly(0.5))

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

        val expectedShrink = 2.5 * (3.0 / 16.0)
        assertEquals(expectedShrink, result.shrink, 0.001)
        val expectedCenterMark = 36.0 + expectedShrink
        assertEquals(expectedCenterMark, result.mark2Center, 0.001)
        val expectedDistBetween = 2.5 * 2.5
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

        assertEquals(8.0, result.distanceBetweenBends, 0.001)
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

        assertEquals(5.0, result.takeUpDeduct, 0.001)
        assertEquals(13.0, result.stubMark, 0.001)
        assertEquals(6.0, result.kickDistanceToApex, 0.001)
    }

    @Test
    fun testElectricBenderMath() {
        val result = ElectricBenderMath.calculateElectricBend(
            benderStyle = BenderStyle.ELECTRIC_ROTARY_555,
            conduitType = ConduitType.EMT,
            conduitSize = ConduitSize.ONE,
            desiredAngle = 90.0
        )

        assertEquals(6.5, result.centerlineRadiusInches, 0.01)
        assertEquals(2.5, result.springbackDegrees, 0.01)
        assertEquals(92.5, result.electricDialTargetDegrees, 0.01)
        assertTrue(result.rollerNotchSetting.isNotBlank())
    }

    @Test
    fun testPanelNumberColours() {
        val comm = PanelSystem.COMMERCIAL_120_208V
        assertEquals("Black", comm.getCircuitInfo(1).colorName)
        assertEquals("Phase A", comm.getCircuitInfo(1).phase)
        assertEquals("Red", comm.getCircuitInfo(3).colorName)
        assertEquals("Blue", comm.getCircuitInfo(5).colorName)

        val ind = PanelSystem.INDUSTRIAL_277_480V
        assertEquals("Brown", ind.getCircuitInfo(1).colorName)
        assertEquals("Orange", ind.getCircuitInfo(3).colorName)
        assertEquals("Yellow", ind.getCircuitInfo(5).colorName)

        val highLeg = PanelSystem.HIGH_LEG_DELTA
        assertEquals("Orange (208V High-Leg)", highLeg.getCircuitInfo(3).colorName)
        assertEquals("208V (High-Leg)", highLeg.getCircuitInfo(3).voltageToNeutral)
    }

    @Test
    fun testCircuitPullingCumulativeDegrees() {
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

    @Test
    fun testBugReportCreatePayloadMatchesSchema() {
        val diagnostics = DeviceDiagnostics(
            releaseVersion = "3.0",
            versionCode = 3,
            deviceModel = "Pixel 8",
            androidVersion = "Android 15 (SDK 35)",
            activeTab = "Bending",
            themeMode = "DARK"
        )
        val payload = buildBugReportCreatePayload(
            reporterUid = "tester_123",
            reporterName = "Field Tester",
            reporterEmail = "tester@example.com",
            title = "Offset diagram label clips on compact width",
            description = "Mark 2 label slightly overlaps right grid edge.",
            stepsToReproduce = "1. Open Offset\n2. Enter 6 in rise",
            category = BugCategory.DIAGRAMS,
            severity = BugSeverity.MEDIUM,
            diagnostics = diagnostics,
            attachmentAttached = false
        )

        assertFalse(payload.containsKey("id"))
        assertFalse(payload.containsKey("triageNote"))
        assertEquals(BugStatus.OPEN.code, payload["status"])
        assertEquals("tester_123", payload["reporterUid"])
        assertEquals(3, payload["versionCode"])
        assertEquals("DARK", payload["themeMode"])
        assertEquals(false, payload["attachmentAttached"])
    }
}
