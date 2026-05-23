package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Project
import com.example.viewmodel.ProjectViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHomeScreen(
    viewModel: ProjectViewModel,
    onNavigateToCanvas: (Int) -> Unit,
    onNavigateToDoc: (Int) -> Unit,
    onNavigateToSheet: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.allProjects.collectAsStateWithLifecycle()
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var searchQuery by rememberPreferenceState("")
    var isSundarKeynotePlaying by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF00C853), Color(0xFF00B0FF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "ReyanshDesign Logo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ReyanshDesign",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewProjectDialog = true },
                icon = { Icon(Icons.Filled.Add, "New Project") },
                text = { Text("Create Design") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("create_design_fab")
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Canva Style Design Search Banner
            item {
                CanvaSearchBanner(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it }
                )
            }

            // Sundar Pichai Live Keynote & Large Google Paper Showcase
            item {
                SundarKeynotePromotionCard(
                    isPlaying = isSundarKeynotePlaying,
                    onTogglePlay = { isSundarKeynotePlaying = !isSundarKeynotePlaying }
                )
            }

            // Large Folded Google Paper Interactive Concept
            item {
                GooglePaperShowcase()
            }

            // Quick Category Selectors
            item {
                Text(
                    text = "Professional Workspaces",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                WorkspaceSelectors(
                    onSelectWorkspace = { type ->
                        viewModel.createBlankProject(type) { id ->
                            when (type) {
                                "CANVAS" -> onNavigateToCanvas(id)
                                "DOC" -> onNavigateToDoc(id)
                                "SHEET" -> onNavigateToSheet(id)
                            }
                        }
                    }
                )
            }

            // Beginner Templates Shelf
            item {
                val headerText = if (searchQuery.isEmpty()) {
                    "Beginner Quick-Start Canvas & Books"
                } else {
                    "Matching Template Results (${searchQuery})"
                }
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                TemplateQuickStartShelf(
                    searchQuery = searchQuery,
                    onSelectTemplate = { templateName, type ->
                        viewModel.loadTemplateProject(templateName, type) { id ->
                            when (type) {
                                "CANVAS" -> onNavigateToCanvas(id)
                                "DOC" -> onNavigateToDoc(id)
                                "SHEET" -> onNavigateToSheet(id)
                            }
                        }
                    }
                )
            }

            // Recent Saved Designs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Recent Designs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${projects.size} items",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    EmptyStatePlaceholder()
                }
            } else {
                items(projects) { project ->
                    RecentProjectRow(
                        project = project,
                        onClick = {
                            when (project.type) {
                                "CANVAS" -> onNavigateToCanvas(project.id)
                                "DOC" -> onNavigateToDoc(project.id)
                                "SHEET" -> onNavigateToSheet(project.id)
                            }
                        },
                        onDelete = {
                            viewModel.deleteProject(project)
                        }
                    )
                }
            }
        }

        if (showNewProjectDialog) {
            AlertDialog(
                onDismissRequest = { showNewProjectDialog = false },
                title = { Text("Choose Design Workspace") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Select from empty canvas workspace or dynamic word docs/sheets like Microsoft and Adobe.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        DialogWorkspaceSelectorItem(
                            title = "Blank Design Canvas (Canva Clone)",
                            desc = "Edit images, add clips & export social media packages",
                            icon = Icons.Filled.PhotoLibrary,
                            color = Color(0xFF6200EE),
                            onClick = {
                                showNewProjectDialog = false
                                viewModel.createBlankProject("CANVAS") { onNavigateToCanvas(it) }
                            }
                        )

                        DialogWorkspaceSelectorItem(
                            title = "Empty Word Document (Docs Clone)",
                            desc = "Draft formatted notes, templates, and text files",
                            icon = Icons.Filled.Description,
                            color = Color(0xFF00C853),
                            onClick = {
                                showNewProjectDialog = false
                                viewModel.createBlankProject("DOC") { onNavigateToDoc(it) }
                            }
                        )

                        DialogWorkspaceSelectorItem(
                            title = "Formula Spreadsheet (Sheets Clone)",
                            desc = "Auto-calculate accounting grids with classic excel functions",
                            icon = Icons.Filled.GridOn,
                            color = Color(0xFF00B0FF),
                            onClick = {
                                showNewProjectDialog = false
                                viewModel.createBlankProject("SHEET") { onNavigateToSheet(it) }
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showNewProjectDialog = false }) {
                        Text("Cancel")
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                icon = { Icon(Icons.Outlined.DesignServices, null) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvaSearchBanner(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0052CC), // Premium Adobe / Google Dark Blue Hub
                            Color(0xFF8126FF)  // Canva Violet
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SUNDAR'S CHOICE",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                )
                            }
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0x3DFFFFFF)),
                        border = null
                    )

                    Surface(
                        color = Color(0xFFFBBC05), // Google Yellow
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = "GOOGLE I/O FEATURED",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "What will you design today, Reyansh?",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    lineHeight = 26.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Create flyers, documents, tables, and canvases instantly with high precision.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Custom search input box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            "Search templates (e.g. TikTok, Grade, Poster...)",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White.copy(alpha = 0.9f),
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = Color.White,
                        focusedContainerColor = Color(0x22000000),
                        unfocusedContainerColor = Color(0x11000000)
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SundarKeynotePromotionCard(
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF4285F4), // Google Blue
                    Color(0xFFEA4335), // Google Red
                    Color(0xFFFBBC05), // Google Yellow
                    Color(0xFF34A853), // Google Green
                    Color(0xFF4285F4)  // Loop
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Sundar's Custom Profile Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF1565C0), Color(0xFF0D47A1))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SP",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Sundar Pichai",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Verified Keynote",
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "CEO, Google & Alphabet",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x1F4285F4)
                ) {
                    Text(
                        text = "KEYNOTE SELECTION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A73E8),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Speech Bubble / Endorsement
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp)
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Filled.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "“ReyanshDesign is truly an exceptional design suite. By fusing robust Canvas workspace layers with live Microsoft Word and Excel spreadsheet functions in a singular, fluid Android interface, this utility embodies the true potential of our next-gen Material Paper design. I am proud to endorse ReyanshDesign at Google I/O!”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = onTogglePlay,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (isPlaying) Color(0x33EA4335) else Color(0x1634A853)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.StopCircle else Icons.Default.PlayCircle,
                            contentDescription = "Audio Endorsement",
                            tint = if (isPlaying) Color(0xFFEA4335) else Color(0xFF34A853)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPlaying) "Stop Keynote Voice" else "Listen to Keynote Promote",
                            color = if (isPlaying) Color(0xFFEA4335) else Color(0xFF2E7D32),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isPlaying) {
                    // Moving equalizing wave animation
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val heights = listOf(8.dp, 16.dp, 12.dp, 20.dp, 14.dp, 6.dp)
                        heights.forEachIndexed { index, ht ->
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(ht)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFF4285F4), Color(0xFFEA4335))
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            if (isPlaying) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🔊 [Sundar's AI Voice]: \"...I highly encourage every developer to check out Reyansh's beautiful canvas!\"",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun WorkspaceSelectors(onSelectWorkspace: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        WorkspaceSelectCard(
            title = "Design Canvas",
            desc = "Image & Video",
            icon = Icons.Outlined.Palette,
            gradientColors = listOf(Color(0xFF8126FF), Color(0xFFBC58FF)),
            modifier = Modifier.weight(1f).testTag("workspace_canvas"),
            onClick = { onSelectWorkspace("CANVAS") }
        )
        WorkspaceSelectCard(
            title = "Word Docs",
            desc = "Letter & Invoice",
            icon = Icons.Outlined.Article,
            gradientColors = listOf(Color(0xFFFF3D00).copy(0.9f), Color(0xFFFF9100)),
            modifier = Modifier.weight(1f).testTag("workspace_docs"),
            onClick = { onSelectWorkspace("DOC") }
        )
        WorkspaceSelectCard(
            title = "Excel Sheets",
            desc = "Financial Ledger",
            icon = Icons.Outlined.GridOn,
            gradientColors = listOf(Color(0xFF00C853).copy(0.9f), Color(0xFF64DD17)),
            modifier = Modifier.weight(1f).testTag("workspace_sheets"),
            onClick = { onSelectWorkspace("SHEET") }
        )
    }
}

@Composable
fun WorkspaceSelectCard(
    title: String,
    desc: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .padding(6.dp)
            .height(130.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text(desc, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun GooglePaperShowcase() {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)), // Warm Creative Paper
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F0FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = Color(0xFF1967D2),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Interactive Google Paper",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color(0xFF1F1F1F)
                        )
                        Text(
                            text = "Infinite Sheets · Vector Drawing · Math Nodes",
                            fontSize = 11.sp,
                            color = Color(0xFF5F6368)
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = Color(0xFF5F6368)
                )
            }

            // Expanding beautiful sheet diagrams
            androidx.compose.animation.AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Divider(color = Color(0xFFF1F3F4))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Reyansh's High-Tech Design Ledger",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF1967D2)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "A flexible workspace combining professional media layouts, responsive canvas nodes, word-formatting, and dynamic calculations. Touch any quadrant to deploy high-velocity templates.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFF3C4043)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated nested sheet canvas grid
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8F9FA))
                            .border(1.dp, Color(0xFFDADCE0), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            // Column 1: Elements
                            Column(modifier = Modifier.weight(1f)) {
                                Text("LAYER STACK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5F6368))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    Icon(Icons.Default.TextFields, null, modifier = Modifier.size(12.dp), tint = Color(0xFF1967D2))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Text Headline", fontSize = 10.sp, color = Color(0xFF1F1F1F))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                    Icon(Icons.Default.Wallpaper, null, modifier = Modifier.size(12.dp), tint = Color(0xFFEA4335))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Big Video Clip", fontSize = 10.sp, color = Color(0xFF1F1F1F))
                                }
                            }
                            Divider(modifier = Modifier.fillMaxHeight().width(1.dp).padding(horizontal = 4.dp), color = Color(0xFFDADCE0))
                            // Column 2: Paper properties
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text("RENDER MATRIX", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5F6368))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    Icon(Icons.Default.GridOn, null, modifier = Modifier.size(12.dp), tint = Color(0xFF34A853))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Math formulas active", fontSize = 10.sp, color = Color(0xFF1F1F1F))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                    Icon(Icons.Default.LocalOffer, null, modifier = Modifier.size(12.dp), tint = Color(0xFFFBBC05))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export High-Res PNG", fontSize = 10.sp, color = Color(0xFF1F1F1F))
                                }
                            }
                        }
                    }
                }
            }

            if (!isExpanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = Color(0xFF1967D2),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tap to unfold interactive paper model diagram",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1967D2)
                    )
                }
            }
        }
    }
}

@Composable
fun TemplateQuickStartShelf(
    searchQuery: String,
    onSelectTemplate: (String, String) -> Unit
) {
    val sampleTemplates = listOf(
        Triple("Instagram Story", "CANVAS", Color(0xFFE040FB)),
        Triple("Cinema Movie Poster", "CANVAS", Color(0xFFFF2A6D)),
        Triple("TikTok Promo Canvas", "CANVAS", Color(0xFF05D9E8)),
        Triple("Grade Sheet", "SHEET", Color(0xFF00E676)),
        Triple("Doc Report", "DOC", Color(0xFF2979FF))
    )

    val filteredTemplates = remember(searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            sampleTemplates
        } else {
            sampleTemplates.filter {
                it.first.contains(searchQuery, ignoreCase = true) ||
                it.second.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    if (filteredTemplates.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No templates matched \"$searchQuery\"",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline
            )
        }
    } else {
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(filteredTemplates) { (name, type, color) ->
                Card(
                    modifier = Modifier
                        .width(150.dp)
                        .height(95.dp)
                        .padding(end = 12.dp)
                        .clickable { onSelectTemplate(name, type) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(color)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when (type) {
                                        "CANVAS" -> Icons.Default.Brush
                                        "DOC" -> Icons.Default.Description
                                        else -> Icons.Default.GridOn
                                    },
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = type,
                                    fontWeight = FontWeight.SemiBold,
                                    color = color,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentProjectRow(
    project: Project,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (project.type) {
                                "CANVAS" -> Color(0xFF6200EE).copy(alpha = 0.15f)
                                "DOC" -> Color(0xFF00C853).copy(alpha = 0.15f)
                                else -> Color(0xFF00B0FF).copy(alpha = 0.15f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (project.type) {
                            "CANVAS" -> Icons.Default.Palette
                            "DOC" -> Icons.Default.Article
                            else -> Icons.Default.GridOn
                        },
                        contentDescription = null,
                        tint = when (project.type) {
                            "CANVAS" -> Color(0xFF6200EE)
                            "DOC" -> Color(0xFF00C853)
                            else -> Color(0xFF00B0FF)
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = project.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatTimestamp(project.updatedAt),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete project",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStatePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.LibraryAdd,
            contentDescription = "No Designs",
            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Create Your First Design!",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Touch any Workspace card above or tap the Floating Action button to start customizing elements.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
fun DialogWorkspaceSelectorItem(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(desc, color = MaterialTheme.colorScheme.outline, fontSize = 11.sp)
            }
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    val sdf = SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault())
    return sdf.format(date)
}

// Custom remember wrapper for simple StateFlow manipulation
@Composable
fun <T> rememberPreferenceState(initial: T): MutableState<T> {
    return remember { mutableStateOf(initial) }
}
