package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConduitSize
import com.example.ui.theme.*

@Composable
fun QuickRefScreen(
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "CONTRACTOR FIELD REFERENCE",
            style = MaterialTheme.typography.titleMedium.copy(
                color = ElectricAmber,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        )

        // 1. Bender Markings Guide
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "HAND BENDER SHOE MARKINGS",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )

                BenderMarkingItem(
                    name = "Arrow (▶)",
                    usage = "Starting mark alignment for 90° stubs, both offset marks, and outer marks of 3-point & 4-point saddles."
                )
                BenderMarkingItem(
                    name = "Rim Notch (▲)",
                    usage = "Center mark alignment for 45° 3-point saddles. Eliminates math guesswork for the center obstruction apex."
                )
                BenderMarkingItem(
                    name = "Star (★)",
                    usage = "Back-of-90° alignment. Used when measuring from the opposite end of conduit to land a 90° stub at a specific back length."
                )
                BenderMarkingItem(
                    name = "Angle Degree Lines (10°, 22.5°, 30°, 45°, 60°)",
                    usage = "Sight lines on the shoe cheek. Align conduit handle parallel with these lines to achieve exact bend angles."
                )
            }
        }

        // 2. Multiplier & Shrink Table
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "OFFSET MULTIPLIERS & SHRINK FACTORS",
                    style = MaterialTheme.typography.labelSmall.copy(color = PrecisionEmerald, fontWeight = FontWeight.Bold)
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Angle", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Multiplier", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Shrink / Inch", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                listOf(
                    Triple("10°", "6.0", "1/16\" (0.0625\")"),
                    Triple("22.5°", "2.6", "3/16\" (0.1875\")"),
                    Triple("30°", "2.0", "1/4\" (0.250\")"),
                    Triple("45°", "1.4", "3/8\" (0.375\")"),
                    Triple("60°", "1.2", "1/2\" (0.500\")")
                ).forEach { (angle, mult, shrink) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(angle, fontWeight = FontWeight.Bold, color = ElectricAmber, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(mult, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(shrink, fontWeight = FontWeight.Medium, color = ConduitCyan, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Take-Up Deducts Table (EMT vs IMC vs Rigid)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "90° STUB TAKE-UP DEDUCTS BY CONDUIT TYPE",
                    style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Size", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("EMT Deduct", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("IMC Deduct", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Rigid Deduct", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                listOf(
                    ConduitSize.HALF,
                    ConduitSize.THREE_QUARTERS,
                    ConduitSize.ONE,
                    ConduitSize.ONE_AND_ONE_FOURTH,
                    ConduitSize.ONE_AND_HALF,
                    ConduitSize.TWO
                ).forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(size.label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("${size.emtTakeUp.toInt()}\"", color = ConduitCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("${size.imcTakeUp.toInt()}\"", color = ElectricAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("${size.rigidTakeUp.toInt()}\"", color = PrecisionEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 4. Tape Measure Fraction-to-Decimal Cheat Sheet
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TAPE MEASURE FRACTIONS TO DECIMALS (1/16\" PRECISION)",
                    style = MaterialTheme.typography.labelSmall.copy(color = ConduitCyan, fontWeight = FontWeight.Bold)
                )

                val fractions = listOf(
                    "1/16\"" to "0.0625\"", "1/8\"" to "0.1250\"", "3/16\"" to "0.1875\"", "1/4\"" to "0.2500\"",
                    "5/16\"" to "0.3125\"", "3/8\"" to "0.3750\"", "7/16\"" to "0.4375\"", "1/2\"" to "0.5000\"",
                    "9/16\"" to "0.5625\"", "5/8\"" to "0.6250\"", "11/16\"" to "0.6875\"", "3/4\"" to "0.7500\"",
                    "13/16\"" to "0.8125\"", "7/8\"" to "0.8750\"", "15/16\"" to "0.9375\"", "1\"" to "1.0000\""
                )

                // Render in a 2-column grid
                fractions.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (frac, dec) ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(frac, fontWeight = FontWeight.Bold, color = ElectricAmber, fontSize = 12.sp)
                                    Text(dec, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BenderMarkingItem(name: String, usage: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(usage, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
        }
    }
}
