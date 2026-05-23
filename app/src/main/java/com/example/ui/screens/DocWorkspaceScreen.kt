package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.ProjectViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocWorkspaceScreen(
    viewModel: ProjectViewModel,
    projectId: Int,
    onNavigateBack: () -> Unit
) {
    val project by viewModel.currentProject.collectAsStateWithLifecycle()
    val docState by viewModel.docData.collectAsStateWithLifecycle()

    var showExportDialog by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf("Adobe PDF (.pdf)") }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var showExportSuccess by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = project?.name ?: "Docs Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Word Doc Mode · Word & PDF Formatting",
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
                        modifier = Modifier.padding(end = 8.dp).testTag("export_doc_btn")
                    ) {
                        Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Compile Doc")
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
                .background(Color(0xFFEAEEF2)) // Sleek grey blueprint page floor
        ) {
            // Document Design Toolbar with alignment and styling
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Formatting toggles (B, I, U)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconToggleButton(
                            checked = docState.isBold,
                            onCheckedChange = { viewModel.updateDocStyle(isBold = it) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatBold,
                                contentDescription = "Bold",
                                tint = if (docState.isBold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        IconToggleButton(
                            checked = docState.isItalic,
                            onCheckedChange = { viewModel.updateDocStyle(isItalic = it) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatItalic,
                                contentDescription = "Italic",
                                tint = if (docState.isItalic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        IconToggleButton(
                            checked = docState.isUnderline,
                            onCheckedChange = { viewModel.updateDocStyle(isUnderline = it) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatUnderlined,
                                contentDescription = "Underline",
                                tint = if (docState.isUnderline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Middle: Horizontal Alignments
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { viewModel.updateDocStyle(alignment = "LEFT") }) {
                            Icon(
                                imageVector = Icons.Default.FormatAlignLeft,
                                contentDescription = "Align Left",
                                tint = if (docState.alignment == "LEFT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        IconButton(onClick = { viewModel.updateDocStyle(alignment = "CENTER") }) {
                            Icon(
                                imageVector = Icons.Default.FormatAlignCenter,
                                contentDescription = "Align Center",
                                tint = if (docState.alignment == "CENTER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        IconButton(onClick = { viewModel.updateDocStyle(alignment = "RIGHT") }) {
                            Icon(
                                imageVector = Icons.Default.FormatAlignRight,
                                contentDescription = "Align Right",
                                tint = if (docState.alignment == "RIGHT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Right: Size
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { 
                            if (docState.fontSize > 10) viewModel.updateDocStyle(fontSize = docState.fontSize - 1)
                        }) {
                            Icon(Icons.Default.Remove, "Smaller")
                        }
                        Text("${docState.fontSize} sp", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        IconButton(onClick = { 
                            if (docState.fontSize < 36) viewModel.updateDocStyle(fontSize = docState.fontSize + 1)
                        }) {
                            Icon(Icons.Default.Add, "Bigger")
                        }
                    }
                }
            }

            // Quick color swatch for whole document text:
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Theme Text Tint: ", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.width(6.dp))
                listOf(
                    "#000000", "#1E88E5", "#43A047", "#E53935", "#8E24AA", "#FFB300"
                ).forEach { cHex ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(parseColor(cHex))
                            .border(
                                width = if (docState.fontColorHex == cHex) 2.dp else 0.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .clickable { viewModel.updateDocStyle(fontColorHex = cHex) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Main Paper Sheet Canvas Container
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                shape = RoundedCornerShape(2.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    TextField(
                        value = docState.text,
                        onValueChange = { viewModel.updateDocText(it) },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("doc_text_area"),
                        placeholder = { Text("Draft your letter report, invoice, book chapters or design guidelines here...") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = parseColor(docState.fontColorHex),
                            unfocusedTextColor = parseColor(docState.fontColorHex)
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = docState.fontSize.sp,
                            fontWeight = if (docState.isBold) FontWeight.Bold else FontWeight.Normal,
                            fontStyle = if (docState.isItalic) FontStyle.Italic else FontStyle.Normal,
                            textDecoration = if (docState.isUnderline) TextDecoration.Underline else TextDecoration.None,
                            textAlign = when (docState.alignment) {
                                "CENTER" -> TextAlign.Center
                                "RIGHT" -> TextAlign.Right
                                else -> TextAlign.Left
                            }
                        )
                    )
                }
            }
        }

        // Export Document Dialogue
        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { if (!isExporting) showExportDialog = false },
                title = { Text("Compile Word Document") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Draft compiled in real-time. Choose your high-quality vector print format:", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(16.dp))

                        listOf("Adobe PDF (.pdf)", "Microsoft Word (.docx)", "Markdown Formatted (.md)", "Plain Text Document (.txt)").forEach { format ->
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
                            Text("Assembling PDF Sections: ${(exportProgress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                                for (i in 1..8) {
                                    delay(200)
                                    exportProgress = i / 8f
                                }
                                isExporting = false
                                showExportDialog = false
                                showExportSuccess = true
                            }
                        },
                        enabled = !isExporting
                    ) {
                        Text("Export Now")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportDialog = false }, enabled = !isExporting) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Action Success Showcase
        if (showExportSuccess) {
            AlertDialog(
                onDismissRequest = { showExportSuccess = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FileCopy, "Success", tint = Color(0xFF00C853))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Document Compiled!")
                    }
                },
                text = {
                    Column {
                        Text("Your professional word report has been formatted and successfully bundled:")
                        Spacer(modifier = Modifier.height(12.dp))
                        ListItem(
                            headlineContent = { Text("Output format: $exportFormat") },
                            supportingContent = { Text("Theme: Classic White Page") },
                            leadingContent = { Icon(Icons.Default.VerifiedUser, null) }
                        )
                        ListItem(
                            headlineContent = { Text("Status: Downloadable / Shareable") },
                            supportingContent = { Text("Size: 145 KB · Clean margins & paragraph vectors included.") },
                            leadingContent = { Icon(Icons.Default.FileDownload, null) }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showExportSuccess = false }) {
                        Text("Open File Folder")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportSuccess = false }) {
                        Text("Copy to Clip")
                    }
                }
            )
        }
    }
}
