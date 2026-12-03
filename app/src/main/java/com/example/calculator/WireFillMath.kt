package com.example.calculator

import com.example.model.*
import kotlin.math.max

object WireFillMath {

    fun calculateWireFill(
        conduitType: ConduitType,
        conduitSize: ConduitSize,
        conductors: List<ConductorItem>
    ): WireFillResult {
        val totalConduitArea = conduitSize.getTotalAreaSqIn(conduitType)
        val totalWireCount = conductors.sumOf { it.count }

        // NEC Chapter 9, Table 1
        val maxAllowedPercent = when {
            totalWireCount <= 0 -> 40.0
            totalWireCount == 1 -> 53.0
            totalWireCount == 2 -> 31.0
            else -> 40.0
        }

        val allowableArea = totalConduitArea * (maxAllowedPercent / 100.0)

        var totalConductorArea = 0.0
        val breakdown = mutableListOf<ConductorSummary>()

        for (item in conductors) {
            if (item.count <= 0) continue
            val unitArea = item.gauge.getArea(item.insulation)
            val subtotalArea = unitArea * item.count
            totalConductorArea += subtotalArea

            val pct = if (allowableArea > 0) (subtotalArea / allowableArea) * 100.0 else 0.0
            val desc = "${item.count}x ${item.gauge.label} ${item.insulation.label}${if (item.isGround) " (Ground)" else ""}"

            breakdown.add(
                ConductorSummary(
                    description = desc,
                    count = item.count,
                    unitArea = unitArea,
                    totalArea = subtotalArea,
                    percentageOfAllowed = pct
                )
            )
        }

        val actualFillPercent = if (totalConduitArea > 0) {
            (totalConductorArea / totalConduitArea) * 100.0
        } else 0.0

        val remainingArea = max(0.0, allowableArea - totalConductorArea)

        val compliance = when {
            totalConductorArea > allowableArea -> FillCompliance.OVERFILLED
            actualFillPercent >= (maxAllowedPercent - 5.0) -> FillCompliance.WARNING
            else -> FillCompliance.COMPLIANT
        }

        return WireFillResult(
            conduitType = conduitType,
            conduitSize = conduitSize,
            totalConduitArea = totalConduitArea,
            maxAllowedPercent = maxAllowedPercent,
            allowableArea = allowableArea,
            totalWireCount = totalWireCount,
            totalConductorArea = totalConductorArea,
            actualFillPercent = actualFillPercent,
            remainingArea = remainingArea,
            compliance = compliance,
            conductorBreakdown = breakdown
        )
    }
}
