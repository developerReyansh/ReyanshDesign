package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.CanvasElement
import com.example.viewmodel.ProjectViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasWorkspaceScreen(
    viewModel: ProjectViewModel,
    projectId: Int,
    onNavigateBack: () -> Unit
) {
    val project by viewModel.currentProject.collectAsStateWithLifecycle()
    val elements by viewModel.canvasElements.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedElementId.collectAsStateWithLifecycle()

    var showExportDialog by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf("Social Media (Square JPG)") }
    var exportQuality by remember { mutableStateOf("Ultra High (4K)") }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var showExportSuccess by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    val selectedElement = elements.find { it.id == selectedId }

    val density = androidx.compose.ui.platform.LocalDensity.current.density

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = project?.name ?: "Design Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Canva Design Canvas Mode · Multi-Format Export",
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
                    IconButton(onClick = { viewModel.addCanvasElement("TEXT", "Brand Tagline!") }) {
                        Icon(Icons.Default.AddComment, "Add Text Tagline")
                    }
                    Button(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.padding(end = 8.dp).testTag("export_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export")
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
                .background(Color(0xFF1E1E24)) // Modern dark slate designer floor
        ) {
            // Main Creative Canvas Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)))
                    .background(Color(0xFF121214)) // Hard canvas base
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        // Safe click de-select of selected element
                        viewModel.selectElement(null)
                    },
                contentAlignment = Alignment.Center
            ) {
                // Background grid overlay (Simulates transparency grid / alpha map)
                CanvasGridPattern()

                // Render Canvas Elements
                elements.forEach { elem ->
                    val isSelected = elem.id == selectedId
                    
                    Box(
                        modifier = Modifier
                            .offset(x = elem.x.dp, y = elem.y.dp)
                            .size(width = elem.width.dp, height = elem.height.dp)
                            .rotate(elem.rotation)
                            .pointerInput(elem.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        viewModel.selectElement(elem.id)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        viewModel.updateSelectedElement { current ->
                                            current.copy(
                                                x = (current.x + (dragAmount.x / density)).coerceAtLeast(0f),
                                                y = (current.y + (dragAmount.y / density)).coerceAtLeast(0f)
                                            )
                                        }
                                    }
                                )
                            }
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) {
                                viewModel.selectElement(elem.id)
                            }
                            .then(
                                if (isSelected) {
                                    Modifier.border(BorderStroke(2.dp, Color(0xFF2196F3)))
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        // Element visual content switcher
                        when (elem.type) {
                            "TEXT" -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = elem.content,
                                        color = parseColor(elem.colorHex),
                                        fontSize = elem.fontSize.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(4.dp)
                                    )
                                }
                            }
                            "IMAGE" -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.DarkGray)
                                ) {
                                    AsyncImage(
                                        model = elem.content,
                                        contentDescription = "Canvas Image Item",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            "VIDEO" -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Simulated high-end Video editor clip interface
                                    Icon(
                                        imageVector = Icons.Default.PlayCircleFilled,
                                        contentDescription = "Video Asset",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = "[VIDEO LAYER]",
                                        color = Color.White.copy(0.6f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(6.dp)
                                            .background(Color.Black.copy(0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp)
                                    )
                                }
                            }
                            "SHAPE" -> {
                                val resolvedColor = parseColor(elem.colorHex)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            when (elem.content) {
                                                "CIRCLE" -> Modifier.background(resolvedColor, CircleShape)
                                                "TRIANGLE" -> Modifier.background(resolvedColor, RoundedCornerShape(12.dp)) // Soft Triangle representation
                                                "RECTANGLE" -> Modifier.background(resolvedColor)
                                                else -> Modifier.background(resolvedColor)
                                            }
                                        )
                                )
                            }
                            "CLIP" -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = elem.content,
                                        fontSize = (elem.width / 2.5f).coerceAtLeast(16f).sp
                                    )
                                }
                            }
                        }

                        // Boundary Canva blue grab dots (M3 style resize indicators)
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopStart)
                                    .background(Color(0xFF2196F3), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Color(0xFF2196F3), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.BottomStart)
                                    .background(Color(0xFF2196F3), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(Color(0xFF2196F3), CircleShape)
                            )
                        }
                    }
                }
            }

            // Quick Toolbar: Add Elements Pane
            CanvasQuickAdderToolbar(
                onAddText = { viewModel.addCanvasElement("TEXT", "Touch to edit me!") },
                onAddImage = { viewModel.addCanvasElement("IMAGE") },
                onAddVideo = { viewModel.addCanvasElement("VIDEO") },
                onAddShape = { shape -> viewModel.addCanvasElement("SHAPE", shape) },
                onAddClip = { clipEmoji -> viewModel.addCanvasElement("CLIP", clipEmoji) }
            )

            // Contextual properties editing sheet
            AnimatedVisibility(
                visible = selectedElement != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                if (selectedElement != null) {
                    CanvasPropertiesDrawer(
                        element = selectedElement,
                        onUpdate = { viewModel.updateSelectedElement(it) },
                        onDelete = { viewModel.deleteSelectedElement() }
                    )
                }
            }
        }

        // --- Export Package modal dialog ---
        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { if (!isExporting) showExportDialog = false },
                title = { Text("Compile & Export Master Design") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Customize your file specs for multi-format sharing on social platforms, websites, or cinemas.", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text("Format Aspect Ratio:", fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            listOf("Social Media (Square JPG)", "Cinema displays (16:9 MP4)", "Print (Vector PDF)").forEach { format ->
                                FilterChip(
                                    selected = exportFormat == format,
                                    onClick = { exportFormat = format },
                                    label = { Text(format, fontSize = 11.sp) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Target Export Quality:", fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            listOf("Standard (HD)", "High (1080p)", "Ultra High (4K)").forEach { quality ->
                                FilterChip(
                                    selected = exportQuality == quality,
                                    onClick = { exportQuality = quality },
                                    label = { Text(quality, fontSize = 11.sp) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        if (isExporting) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Compiling Assets: ${(exportProgress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                                for (i in 1..10) {
                                    delay(250)
                                    exportProgress = i / 10f
                                }
                                isExporting = false
                                showExportDialog = false
                                showExportSuccess = true
                            }
                        },
                        enabled = !isExporting
                    ) {
                        Text("Build & Export")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportDialog = false }, enabled = !isExporting) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Export Success Showcase
        if (showExportSuccess) {
            AlertDialog(
                onDismissRequest = { showExportSuccess = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, "Success", tint = Color(0xFF00C853))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("High-Quality Export Ready!")
                    }
                },
                text = {
                    Column {
                        Text("Your design portfolio package has compiled successfully with pristine detail:")
                        Spacer(modifier = Modifier.height(12.dp))
                        ListItem(
                            headlineContent = { Text("Format: $exportFormat") },
                            supportingContent = { Text("Profile: $exportQuality Quality") },
                            leadingContent = { Icon(Icons.Default.Backup, null) }
                        )
                        ListItem(
                            headlineContent = { Text("Resolution & Package SIZE") },
                            supportingContent = { Text("Size: 4.8 MB · 300 DPI Rendering") },
                            leadingContent = { Icon(Icons.Default.DataUsage, null) }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showExportSuccess = false }) {
                        Text("Direct Share Link")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportSuccess = false }) {
                        Text("Save to Device")
                    }
                }
            )
        }
    }
}

@Composable
fun CanvasGridPattern() {
    Column(Modifier.fillMaxSize()) {
        for (i in 0..15) {
            Row(Modifier.weight(1f)) {
                for (j in 0..10) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.03f)))
                    )
                }
            }
        }
    }
}

@Composable
fun CanvasQuickAdderToolbar(
    onAddText: () -> Unit,
    onAddImage: () -> Unit,
    onAddVideo: () -> Unit,
    onAddShape: (String) -> Unit,
    onAddClip: (String) -> Unit
) {
    var showShapesSelector by remember { mutableStateOf(false) }
    var showClipsSelector by remember { mutableStateOf(false) }

    val sampleClips = listOf("⭐", "🔥", "🚀", "🎨", "📍", "💎", "🦖", "🌻", "💡", "🎉")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(0.4f))
            .padding(vertical = 8.dp)
    ) {
        if (showShapesSelector) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { onAddShape("RECTANGLE"); showShapesSelector = false }) { Text("Rectangle") }
                Button(onClick = { onAddShape("CIRCLE"); showShapesSelector = false }) { Text("Circle") }
                Button(onClick = { onAddShape("TRIANGLE"); showShapesSelector = false }) { Text("Triangle") }
            }
        }

        if (showClipsSelector) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(sampleClips) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(0.15f), CircleShape)
                            .clickable { onAddClip(emoji); showClipsSelector = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 20.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Add:", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onAddText) {
                    Icon(Icons.Default.TextFields, "Text", tint = Color.White)
                }
                IconButton(onClick = onAddImage) {
                    Icon(Icons.Default.Image, "Image", tint = Color.White)
                }
                IconButton(onClick = onAddVideo) {
                    Icon(Icons.Default.VideoLibrary, "Video Clip", tint = Color.White)
                }
                IconButton(onClick = {
                    showShapesSelector = !showShapesSelector
                    showClipsSelector = false
                }) {
                    Icon(Icons.Default.Category, "Shapes", tint = Color.White)
                }
                IconButton(onClick = {
                    showClipsSelector = !showClipsSelector
                    showShapesSelector = false
                }) {
                    Icon(Icons.Default.InsertEmoticon, "Clips", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun CanvasPropertiesDrawer(
    element: CanvasElement,
    onUpdate: ((CanvasElement) -> CanvasElement) -> Unit,
    onDelete: () -> Unit
) {
    val scrollState = rememberScrollState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Editing standard ${element.type} element",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteForever, "Remove Element", tint = MaterialTheme.colorScheme.error)
                }
            }

            // Editable Input content for text elements
            if (element.type == "TEXT") {
                OutlinedTextField(
                    value = element.content,
                    onValueChange = { newTxt -> onUpdate { it.copy(content = newTxt) } },
                    label = { Text("Display Canvas Text") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )
            } else if (element.type == "IMAGE") {
                OutlinedTextField(
                    value = element.content,
                    onValueChange = { newUrl -> onUpdate { it.copy(content = newUrl) } },
                    label = { Text("Image URL link") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    supportingText = { Text("Edit this web image placeholder link dynamically") }
                )
            }

            // Dimension Sliders: Width and Height
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text("Scale Width: ${element.width.toInt()} dp", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Slider(
                        value = element.width,
                        onValueChange = { newVal -> onUpdate { it.copy(width = newVal) } },
                        valueRange = 50f..1000f,
                        steps = 0
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                    Text("Scale Height: ${element.height.toInt()} dp", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Slider(
                        value = element.height,
                        onValueChange = { newVal -> onUpdate { it.copy(height = newVal) } },
                        valueRange = 50f..1000f,
                        steps = 0
                    )
                }
            }

            // Slider: Font Size or Rotations
            Row(modifier = Modifier.fillMaxWidth()) {
                if (element.type == "TEXT") {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Text("Font Size: ${element.fontSize.toInt()} sp", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Slider(
                            value = element.fontSize,
                            onValueChange = { newVal -> onUpdate { it.copy(fontSize = newVal) } },
                            valueRange = 10f..48f,
                            steps = 0
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rotation: ${element.rotation.toInt()}°", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Slider(
                        value = element.rotation,
                        onValueChange = { newVal -> onUpdate { it.copy(rotation = newVal) } },
                        valueRange = 0f..360f,
                        steps = 0
                    )
                }
            }

            if (element.type == "TEXT" || element.type == "SHAPE") {
                Text("Theme Color Swatches:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        "#F44336", "#E91E63", "#9C27B0", "#673AB7",
                        "#3F51B5", "#2196F3", "#009688", "#4CAF50",
                        "#FFEB3B", "#FF9800", "#795548", "#000000", "#FFFFFF"
                    ).forEach { colorCode ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(parseColor(colorCode), CircleShape)
                                .border(
                                    BorderStroke(
                                        width = if (element.colorHex == colorCode) 2.dp else 1.dp,
                                        color = if (element.colorHex == colorCode) MaterialTheme.colorScheme.outline else Color.Transparent
                                    ),
                                    CircleShape
                                )
                                .clickable { onUpdate { it.copy(colorHex = colorCode) } }
                        )
                    }
                }
            }
        }
    }
}

// Convert Hex string safely to Jetpack Compose Color object
fun parseColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color(0xFF6200EE)
    }
}
