package com.example.data

import android.content.Context
import android.content.Intent
import com.example.calculator.FractionFormatter
import com.example.model.*
import java.text.SimpleDateFormat
import java.util.*

object ProjectReportGenerator {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    /**
     * Generates a formatted cut sheet report for a project and its saved bends,
     * with optional wire fill, box fill, panel schedule, and circuit pulling notes.
     */
    fun generateCutSheetReport(
        project: ProjectEntity,
        bends: List<SavedBendEntity>,
        wireFillResult: WireFillResult? = null,
        boxFillResult: BoxFillResult? = null,
        panelCircuits: List<CircuitColorInfo>? = null,
        pullingCalc: CircuitPullCalculation? = null
    ): String {
        val sb = StringBuilder()
        val dateStr = dateFormat.format(Date(project.createdTimestamp))

        sb.appendLine("==================================================")
        sb.appendLine("            CONDUIT PRO - CUT SHEET REPORT        ")
        sb.appendLine("==================================================")
        sb.appendLine("PROJECT : ${project.name.uppercase()}")
        if (project.location.isNotBlank()) {
            sb.appendLine("LOCATION: ${project.location}")
        }
        sb.appendLine("DATE    : $dateStr")
        sb.appendLine("CONDUIT : ${project.defaultConduitType} ${project.defaultConduitSize}")
        if (project.notes.isNotBlank()) {
            sb.appendLine("NOTES   : ${project.notes}")
        }
        sb.appendLine("--------------------------------------------------")
        sb.appendLine()
        sb.appendLine("--- BEND SCHEDULE & MEASUREMENTS ---")
        sb.appendLine()

        if (bends.isEmpty()) {
            sb.appendLine("No bend records saved for this project.")
        } else {
            bends.forEachIndexed { index, bend ->
                sb.appendLine("[#${index + 1}] ${bend.title.ifBlank { bend.bendType }}")
                sb.appendLine("  Type       : ${bend.bendType} (${bend.conduitType} ${bend.conduitSize})")
                sb.appendLine("  Angle      : ${bend.angleDegrees.toInt()}°")
                sb.appendLine("  Rise/Depth : ${FractionFormatter.format(bend.riseOrDepth)}")
                if (bend.distanceToObstacle > 0) {
                    sb.appendLine("  Obstacle At: ${FractionFormatter.format(bend.distanceToObstacle)}")
                }
                sb.appendLine("  Mark 1     : ${FractionFormatter.format(bend.mark1)}")
                sb.appendLine("  Mark 2     : ${FractionFormatter.format(bend.mark2)}")
                if (bend.mark3 > 0) {
                    sb.appendLine("  Mark 3     : ${FractionFormatter.format(bend.mark3)}")
                }
                if (bend.mark4 > 0) {
                    sb.appendLine("  Mark 4     : ${FractionFormatter.format(bend.mark4)}")
                }
                sb.appendLine("  Shrink     : ${FractionFormatter.format(bend.shrink, false)}")
                if (bend.takeUp > 0) {
                    sb.appendLine("  Take-Up    : ${FractionFormatter.format(bend.takeUp, false)}")
                }
                if (bend.notes.isNotBlank()) {
                    sb.appendLine("  Notes      : ${bend.notes}")
                }
                sb.appendLine()
            }
        }

        if (panelCircuits != null && panelCircuits.isNotEmpty()) {
            sb.appendLine("--------------------------------------------------")
            sb.appendLine("--- PANEL CIRCUIT NUMBER & WIRE COLORS ---")
            panelCircuits.forEach { ckt ->
                sb.appendLine("  Circuit #${ckt.circuitNumber}: ${ckt.colorName.uppercase()} wire (${ckt.phase}) • ${ckt.voltageToNeutral} [${ckt.panelSide}]")
            }
            sb.appendLine()
        }

        if (pullingCalc != null) {
            sb.appendLine("--------------------------------------------------")
            sb.appendLine("--- CIRCUIT PULLING & TENSION NOTES ---")
            sb.appendLine("  Run Length  : ${pullingCalc.conduitLengthFeet} ft")
            sb.appendLine("  Total Bends : ${pullingCalc.cumulativeDegrees.toInt()}° (${if (pullingCalc.isOver360Rule) "VIOLATION > 360°" else "NEC Compliant <= 360°"})")
            sb.appendLine("  Wire/Ckt    : ${String.format("%.1f", pullingCalc.totalLengthPerConductorFeet)} ft")
            sb.appendLine("  Total Spool : ${String.format("%.0f", pullingCalc.totalWireFeetNeeded)} ft")
            sb.appendLine("  Lube Est.   : ~${String.format("%.2f", pullingCalc.estimatedLubeGallons)} gal")
            sb.appendLine("  Max Tension : ${String.format("%.0f", pullingCalc.maxTensionLbs)} lbs")
            sb.appendLine()
        }

        if (wireFillResult != null) {
            sb.appendLine("--------------------------------------------------")
            sb.appendLine("--- WIRE FILL CALCULATION (NEC CH 9) ---")
            sb.appendLine("  Conduit    : ${wireFillResult.conduitType.title} ${wireFillResult.conduitSize.label}")
            sb.appendLine("  Total Area : ${String.format("%.4f", wireFillResult.totalConduitArea)} sq in")
            sb.appendLine("  Total Wires: ${wireFillResult.totalWireCount}")
            sb.appendLine("  Wires Area : ${String.format("%.4f", wireFillResult.totalConductorArea)} sq in")
            sb.appendLine("  Allowable  : ${String.format("%.4f", wireFillResult.allowableArea)} sq in (${wireFillResult.maxAllowedPercent.toInt()}%)")
            sb.appendLine("  Fill Pct   : ${String.format("%.1f", wireFillResult.actualFillPercent)}%")
            sb.appendLine("  Status     : ${wireFillResult.compliance.label}")
            sb.appendLine()
        }

        if (boxFillResult != null) {
            sb.appendLine("--------------------------------------------------")
            sb.appendLine("--- BOX FILL CALCULATION (NEC 314.16) ---")
            sb.appendLine("  Box Type   : ${boxFillResult.boxType.label}")
            sb.appendLine("  Capacity   : ${String.format("%.1f", boxFillResult.totalCapacityCuIn)} cu in")
            sb.appendLine("  Required   : ${String.format("%.1f", boxFillResult.totalRequiredCuIn)} cu in")
            sb.appendLine("  Margin     : ${String.format("%.1f", boxFillResult.remainingCuIn)} cu in")
            sb.appendLine("  Status     : ${boxFillResult.compliance.label}")
            sb.appendLine()
        }

        sb.appendLine("==================================================")
        sb.appendLine("Report generated by Conduit Pro Calculator")
        sb.appendLine("==================================================")

        return sb.toString()
    }

    /**
     * Share report using Android Intent
     */
    fun shareReport(context: Context, reportText: String, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        val chooser = Intent.createChooser(intent, "Share Conduit Cut Sheet")
        context.startActivity(chooser)
    }
}
