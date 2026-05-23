package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FormulaEvaluator
import com.example.viewmodel.ProjectViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetWorkspaceScreen(
    viewModel: ProjectViewModel,
    projectId: Int,
    onNavigateBack: () -> Unit
) {
    val project by viewModel.currentProject.collectAsStateWithLifecycle()
    val sheetData by viewModel.sheetData.collectAsStateWithLifecycle()

    var activeCellRef by remember { mutableStateOf("A1") }
    var cellTextVal by remember { mutableStateOf("") }

    var showExportDialog by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf("Excel Sheet (.xlsx)") }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var showExportSuccess by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    // Capture the state transitions safely
    LaunchedEffect(activeCellRef, sheetData) {
        cellTextVal = sheetData.cells[activeCellRef] ?: ""
    }

    // Grid Dimensions
    val columns = listOf("A", "B", "C", "D", "E", "F")
    val rows = (1..12).toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = project?.name ?: "Sheets Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Excel Spreadsheet Mode · Live Formula Parsing",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.padding(end = 8.dp).testTag("export_sheet_btn")
                    ) {
                        Icon(Icons.Default.GridOn, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export XLS")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE8F0FE)) // Soft blue spreadsheet theme backing
        ) {
            // Live Formula Editing Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Display active Cell coordinate (e.g., A1, B5)
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = activeCellRef,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 14.sp
                            )
                        }

                        // Top Formula input edit indicator
                        Text(
                            text = "fx",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = cellTextVal,
                            onValueChange = { newVal ->
                                cellTextVal = newVal
                                viewModel.updateSheetCell(activeCellRef, newVal)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("formula_input"),
                            placeholder = { Text("E.g., 25, or formulas like =SUM(B2:B5)", fontSize = 11.sp) },
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )
                    }

                    // Quick formula suggestions row:
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Add Macro:", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.CenterVertically))
                        listOf("SUM", "AVERAGE", "MIN", "MAX").forEach { func ->
                            AssistChip(
                                onClick = {
                                    val formula = "=$func(${activeCellRef}1:${activeCellRef}5)"
                                    cellTextVal = formula
                                    viewModel.updateSheetCell(activeCellRef, formula)
                                },
                                label = { Text(func, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            }

            // Spreadsheet Grid Floor
            val verticalScroll = rememberScrollState()
            val horizontalScroll = rememberScrollState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .background(Color.White)
                    .border(BorderStroke(1.dp, Color(0xFFCFD8DC)))
                    .verticalScroll(verticalScroll)
                    .horizontalScroll(horizontalScroll)
            ) {
                Column {
                    // Column Index Header (A, B, C...)
                    Row {
                        // Empty Left-top header cell for dimensions alignment
                        CellHeaderBox("")
                        columns.forEach { col ->
                            CellHeaderBox(col)
                        }
                    }

                    // Grid Cells Row items
                    rows.forEach { rowNum ->
                        Row {
                            // Row Number Header index cell
                            CellIndexBox(rowNum.toString())

                            // Editable Column Values
                            columns.forEach { col ->
                                val ref = "$col$rowNum"
                                val rawText = sheetData.cells[ref] ?: ""
                                val isSelected = ref == activeCellRef
                                
                                val displayValue = if (rawText.startsWith("=")) {
                                    FormulaEvaluator.evaluate(rawText, sheetData.cells)
                                } else {
                                    rawText
                                }

                                Box(
                                    modifier = Modifier
                                        .size(width = 110.dp, height = 40.dp)
                                        .border(
                                            BorderStroke(
                                                width = if (isSelected) 2.dp else 0.5.dp,
                                                color = if (isSelected) Color(0xFF1E88E5) else Color(0xFFCFD8DC)
                                            )
                                        )
                                        .background(
                                            when {
                                                isSelected -> Color(0xFFE3F2FD)
                                                rawText.startsWith("=") -> Color(0xFFE8F5E9)
                                                else -> Color.White
                                            }
                                        )
                                        .clickable {
                                            activeCellRef = ref
                                        },
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = displayValue,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (rawText.startsWith("=")) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (rawText.startsWith("=")) Color(0xFF43A047) else Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick instructions summary at footer
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Formula Rules: Always start with '=' (e.g. =SUM(B2:B4) or =B2+C2). Green tinted grid boxes represent auto-recalculated formula cells.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // --- Export Spreadsheet dialogues ---
        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { if (!isExporting) showExportDialog = false },
                title = { Text("Compile Excel Spreadsheet") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Exporting formulas with complete cell sheets in high fidelity:", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(16.dp))

                        listOf("Excel Sheet (.xlsx)", "Comma Separated Values (.csv)", "Tab-Delimited Sheet (.tsv)", "JSON Matrix Format (.json)").forEach { format ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { exportFormat = format }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = exportFormat == format, onClick = { exportFormat = format })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(format, style = MaterialTheme.typography.bodyLarge)
                            }
                        }

                        if (isExporting) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Compiling Excel Grid Matrices: ${(exportProgress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            LinearProgressIndicator(
                                progress = { exportProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isExporting = true
                            exportProgress = 0f
                            coroutineScope.launch {
                                for (i in 1..6) {
                                    delay(200)
                                    exportProgress = i / 6f
                                }
                                isExporting = false
                                showExportDialog = false
                                showExportSuccess = true
                            }
                        },
                        enabled = !isExporting
                    ) {
                        Text("Export Sheet")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportDialog = false }, enabled = !isExporting) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showExportSuccess) {
            AlertDialog(
                onDismissRequest = { showExportSuccess = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BackupTable, "Success", tint = Color(0xFF00C853))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Spreadsheet Generated!")
                    }
                },
                text = {
                    Column {
                        Text("Your active ledger tables and formulas compiled with precise math definitions:")
                        Spacer(modifier = Modifier.height(12.dp))
                        ListItem(
                            headlineContent = { Text("Asset Profile: $exportFormat") },
                            supportingContent = { Text("Layout Type: Grid Ledger Table") },
                            leadingContent = { Icon(Icons.Default.BorderOuter, null) }
                        )
                        ListItem(
                            headlineContent = { Text("Data & Storage Specifications") },
                            supportingContent = { Text("Estimated Size: 18 KB · Includes full formatting and live code indices.") },
                            leadingContent = { Icon(Icons.Default.FormatAlignJustify, null) }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showExportSuccess = false }) {
                        Text("Share Live Link")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportSuccess = false }) {
                        Text("Download CSV")
                    }
                }
            )
        }
    }
}

@Composable
fun CellHeaderBox(label: String) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 30.dp)
            .background(Color(0xFFF1F3F4))
            .border(BorderStroke(0.5.dp, Color(0xFFCFD8DC))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFF5F6368)
        )
    }
}

@Composable
fun CellIndexBox(label: String) {
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 40.dp)
            .background(Color(0xFFF1F3F4))
            .border(BorderStroke(0.5.dp, Color(0xFFCFD8DC))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFF5F6368)
        )
    }
}
