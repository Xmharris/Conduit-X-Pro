package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.FractionFormatter
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    database: AppDatabase,
    onNavigateToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val projects by database.projectDao().getAllProjects().collectAsState(initial = emptyList())

    var selectedProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    // Form inputs for new project
    var newProjectName by remember { mutableStateOf("") }
    var newProjectLocation by remember { mutableStateOf("") }
    var newProjectConduitType by remember { mutableStateOf("EMT") }
    var newProjectConduitSize by remember { mutableStateOf("3/4\"") }
    var newProjectNotes by remember { mutableStateOf("") }

    // If selectedProject is set, observe its bends
    val selectedBends by remember(selectedProject) {
        if (selectedProject != null) {
            database.savedBendDao().getBendsForProject(selectedProject!!.id)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }.collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (selectedProject == null) "JOB RUNS & CUT SHEETS" else selectedProject!!.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = if (selectedProject == null) "${projects.size} active projects" else selectedProject!!.location.ifBlank { "Cut Sheet Schedule" },
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            if (selectedProject == null) {
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("create_project_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Project", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Back to all projects
                    IconButton(
                        onClick = { selectedProject = null },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }

                    // Share/Export Cut Sheet
                    Button(
                        onClick = {
                            val proj = selectedProject ?: return@Button
                            val report = ProjectReportGenerator.generateCutSheetReport(
                                project = proj,
                                bends = selectedBends
                            )
                            ProjectReportGenerator.shareReport(
                                context = context,
                                reportText = report,
                                subject = "${selectedProject!!.name} - Conduit Cut Sheet"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ConduitCyan, contentColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("export_cut_sheet_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Cut Sheet", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // --- View 1: Projects List ---
        if (selectedProject == null) {
            if (projects.isEmpty()) {
                // Empty state with quick starter button
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ContentPaste,
                            contentDescription = null,
                            tint = ElectricAmber,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No Project Cut Sheets Yet",
                            style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Create a project to record multiple conduit bend runs, organize cut sheets, and export printable job reports.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        )
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val id = database.projectDao().insertProject(
                                        ProjectEntity(
                                            name = "Hospital Wing B Conduit Runs",
                                            location = "Floor 2 - Electrical Room A",
                                            defaultConduitType = "EMT",
                                            defaultConduitSize = "3/4\"",
                                            notes = "Conduit run from Main Panel to J-Boxes 1-4"
                                        )
                                    )
                                    // Add sample bends for contractor immediate satisfaction
                                    database.savedBendDao().insertBend(
                                        SavedBendEntity(
                                            projectId = id,
                                            title = "Run 1 - 3-Point Saddle over 2\" Water Pipe",
                                            bendType = "3-Point Saddle",
                                            conduitType = "EMT",
                                            conduitSize = "3/4\"",
                                            angleDegrees = 45.0,
                                            riseOrDepth = 2.5,
                                            distanceToObstacle = 36.0,
                                            mark1 = 30.25,
                                            mark2 = 36.47,
                                            mark3 = 42.69,
                                            shrink = 0.47,
                                            multiplier = 2.5,
                                            notes = "Rim notch on Center Mark, 45° center with 22.5° outers"
                                        )
                                    )
                                    database.savedBendDao().insertBend(
                                        SavedBendEntity(
                                            projectId = id,
                                            title = "Run 2 - Offset into Panel A Knockout",
                                            bendType = "Offset",
                                            conduitType = "EMT",
                                            conduitSize = "3/4\"",
                                            angleDegrees = 30.0,
                                            riseOrDepth = 4.0,
                                            distanceToObstacle = 24.0,
                                            mark1 = 23.0,
                                            mark2 = 31.0,
                                            shrink = 1.0,
                                            multiplier = 2.0,
                                            notes = "Arrow on Mark 1, 180° flip to Mark 2"
                                        )
                                    )
                                    database.savedBendDao().insertBend(
                                        SavedBendEntity(
                                            projectId = id,
                                            title = "Run 3 - 90° Stub with 3\" Kick",
                                            bendType = "90° Stub with Kick",
                                            conduitType = "EMT",
                                            conduitSize = "3/4\"",
                                            angleDegrees = 30.0,
                                            riseOrDepth = 3.0,
                                            distanceToObstacle = 0.0,
                                            mark1 = 12.0,
                                            mark2 = 21.25,
                                            shrink = 0.0,
                                            takeUp = 6.0,
                                            multiplier = 2.0,
                                            notes = "Stub Mark @ 12\" (takeup 6\"), Kick @ 21 1/4\""
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Load Sample Project & Cut Sheet", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(projects) { project ->
                        ProjectListItem(
                            project = project,
                            onClick = { selectedProject = project },
                            onDelete = {
                                coroutineScope.launch {
                                    database.projectDao().deleteProject(project)
                                }
                            }
                        )
                    }
                }
            }
        } else {
            // --- View 2: Detailed Cut Sheet for Selected Project ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PROJECT DETAILS",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAmber, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${selectedProject!!.defaultConduitType} ${selectedProject!!.defaultConduitSize}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ConduitCyan
                        )
                    }
                    if (selectedProject!!.notes.isNotBlank()) {
                        Text(
                            text = "Notes: ${selectedProject!!.notes}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Text(
                        text = "Total Bends in Schedule: ${selectedBends.size}",
                        fontSize = 11.sp,
                        color = PrecisionEmerald
                    )
                }
            }

            if (selectedBends.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No bends saved in this cut sheet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Button(
                            onClick = onNavigateToCalculator,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Open Bending Calculator")
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(selectedBends) { bend ->
                        SavedBendCard(
                            bend = bend,
                            onDelete = {
                                coroutineScope.launch {
                                    database.savedBendDao().deleteBend(bend)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Create New Project Dialog
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create New Project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newProjectName,
                        onValueChange = { newProjectName = it },
                        label = { Text("Project Name") },
                        placeholder = { Text("e.g. Office Suite 400 Runs") },
                        modifier = Modifier.fillMaxWidth().testTag("input_new_project_name"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newProjectLocation,
                        onValueChange = { newProjectLocation = it },
                        label = { Text("Location / Area") },
                        placeholder = { Text("e.g. Building 4 - Room 102") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newProjectConduitType,
                            onValueChange = { newProjectConduitType = it },
                            label = { Text("Conduit (EMT/IMC/Rigid)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newProjectConduitSize,
                            onValueChange = { newProjectConduitSize = it },
                            label = { Text("Trade Size") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = newProjectNotes,
                        onValueChange = { newProjectNotes = it },
                        label = { Text("Notes") },
                        placeholder = { Text("Special bend or contractor notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProjectName.isNotBlank()) {
                            coroutineScope.launch {
                                database.projectDao().insertProject(
                                    ProjectEntity(
                                        name = newProjectName.trim(),
                                        location = newProjectLocation.trim(),
                                        defaultConduitType = newProjectConduitType.trim(),
                                        defaultConduitSize = newProjectConduitSize.trim(),
                                        notes = newProjectNotes.trim()
                                    )
                                )
                                newProjectName = ""
                                newProjectLocation = ""
                                newProjectNotes = ""
                                showCreateDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricAmber, contentColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProjectListItem(
    project: ProjectEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("project_item_${project.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (project.location.isNotBlank()) {
                    Text(
                        text = project.location,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = ConduitCyan.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, ConduitCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "${project.defaultConduitType} ${project.defaultConduitSize}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ConduitCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ElectricAmber)
            }
        }
    }
}

@Composable
private fun SavedBendCard(
    bend: SavedBendEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = bend.title,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${bend.bendType} • ${bend.conduitType} ${bend.conduitSize} • ${bend.angleDegrees.toInt()}°",
                        fontSize = 11.sp,
                        color = ElectricAmber
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Marks Row
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MARK 1", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(FractionFormatter.formatFractionOnly(bend.mark1), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MARK 2", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(FractionFormatter.formatFractionOnly(bend.mark2), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ElectricAmber)
                    }
                    if (bend.mark3 > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MARK 3", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(FractionFormatter.formatFractionOnly(bend.mark3), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ConduitCyan)
                        }
                    }
                    if (bend.shrink > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SHRINK", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(FractionFormatter.formatFractionOnly(bend.shrink), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrecisionEmerald)
                        }
                    }
                }
            }

            if (bend.notes.isNotBlank()) {
                Text("Notes: ${bend.notes}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
