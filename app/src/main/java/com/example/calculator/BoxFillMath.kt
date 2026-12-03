package com.example.calculator

import com.example.model.*
import kotlin.math.max

object BoxFillMath {

    fun calculateBoxFill(
        boxType: StandardBoxType,
        customBoxVolume: Double,
        mudRingVolume: Double,
        conductors: Map<WireGauge, Int>, // Count of insulated wires terminating/spliced
        groundCount: Int,
        largestGroundGauge: WireGauge,
        deviceCount: Int, // Number of switches/receptacle yokes
        deviceGauge: WireGauge,
        internalClampsCount: Int, // Has internal cable clamps (usually 1 allowance if present)
        supportFittingsCount: Int // Fixture studs or hickeys
    ): BoxFillResult {
        val baseCapacity = if (boxType == StandardBoxType.CUSTOM) customBoxVolume else boxType.volumeCuIn
        val totalCapacity = baseCapacity + mudRingVolume

        val breakdown = mutableListOf<BoxFillBreakdownItem>()
        var totalRequiredVolume = 0.0

        // 1. Conductors originating or terminating in box (NEC 314.16(B)(1))
        for ((gauge, count) in conductors) {
            if (count > 0) {
                val volEach = gauge.boxVolumeCuIn
                val subtotal = volEach * count
                totalRequiredVolume += subtotal
                breakdown.add(
                    BoxFillBreakdownItem(
                        title = "Conductors (${gauge.label})",
                        description = "$count conductor(s) terminating or spliced (1 allowance each)",
                        count = count,
                        volumeEach = volEach,
                        totalVolume = subtotal
                    )
                )
            }
        }

        // Find largest conductor for auxiliary deductions
        val activeGauges = conductors.filter { it.value > 0 }.keys
        val largestConductor = activeGauges.maxByOrNull { it.boxVolumeCuIn } ?: WireGauge.AWG_14

        // 2. Internal Clamps (NEC 314.16(B)(2)) - 1 allowance based on largest conductor
        if (internalClampsCount > 0) {
            val vol = largestConductor.boxVolumeCuIn
            totalRequiredVolume += vol
            breakdown.add(
                BoxFillBreakdownItem(
                    title = "Internal Cable Clamps",
                    description = "1 allowance based on largest conductor (${largestConductor.label})",
                    count = 1,
                    volumeEach = vol,
                    totalVolume = vol
                )
            )
        }

        // 3. Support Fittings (NEC 314.16(B)(3)) - 1 allowance per fitting based on largest conductor
        if (supportFittingsCount > 0) {
            val volEach = largestConductor.boxVolumeCuIn
            val subtotal = volEach * supportFittingsCount
            totalRequiredVolume += subtotal
            breakdown.add(
                BoxFillBreakdownItem(
                    title = "Support Fittings / Studs",
                    description = "$supportFittingsCount fitting(s) based on largest conductor (${largestConductor.label})",
                    count = supportFittingsCount,
                    volumeEach = volEach,
                    totalVolume = subtotal
                )
            )
        }

        // 4. Device Yokes (NEC 314.16(B)(4)) - 2 allowances per yoke based on largest conductor connected
        if (deviceCount > 0) {
            val volEach = deviceGauge.boxVolumeCuIn * 2.0
            val subtotal = volEach * deviceCount
            totalRequiredVolume += subtotal
            breakdown.add(
                BoxFillBreakdownItem(
                    title = "Devices (Switches / Receptacles)",
                    description = "$deviceCount device yoke(s) (2 allowances each based on ${deviceGauge.label})",
                    count = deviceCount,
                    volumeEach = volEach,
                    totalVolume = subtotal
                )
            )
        }

        // 5. Equipment Grounding Conductors (NEC 314.16(B)(5))
        // 1 allowance for up to 4 grounds, plus 1/4 allowance for each beyond 4
        if (groundCount > 0) {
            val groundUnitVol = largestGroundGauge.boxVolumeCuIn
            val allowanceCount = if (groundCount <= 4) 1.0 else 1.0 + ((groundCount - 4) * 0.25)
            val subtotal = groundUnitVol * allowanceCount
            totalRequiredVolume += subtotal
            breakdown.add(
                BoxFillBreakdownItem(
                    title = "Equipment Grounding ($groundCount)",
                    description = "$groundCount ground(s) (allowance factor: ${String.format("%.2f", allowanceCount)} based on ${largestGroundGauge.label})",
                    count = groundCount,
                    volumeEach = groundUnitVol,
                    totalVolume = subtotal
                )
            )
        }

        val remainingCuIn = totalCapacity - totalRequiredVolume
        val fillPercent = if (totalCapacity > 0) (totalRequiredVolume / totalCapacity) * 100.0 else 0.0

        val compliance = when {
            totalRequiredVolume > totalCapacity -> FillCompliance.OVERFILLED
            fillPercent >= 90.0 -> FillCompliance.WARNING
            else -> FillCompliance.COMPLIANT
        }

        return BoxFillResult(
            boxType = boxType,
            boxCapacityCuIn = baseCapacity,
            mudRingCuIn = mudRingVolume,
            totalCapacityCuIn = totalCapacity,
            totalRequiredCuIn = totalRequiredVolume,
            remainingCuIn = remainingCuIn,
            fillPercent = fillPercent,
            compliance = compliance,
            breakdown = breakdown
        )
    }
}
