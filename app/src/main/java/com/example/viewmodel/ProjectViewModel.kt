package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val allProjects: StateFlow<List<Project>>

    // Current active project details
    private val _currentProject = MutableStateFlow<Project?>(null)
    val currentProject: StateFlow<Project?> = _currentProject.asStateFlow()

    // Sub-states based on project type
    private val _canvasElements = MutableStateFlow<List<CanvasElement>>(emptyList())
    val canvasElements: StateFlow<List<CanvasElement>> = _canvasElements.asStateFlow()

    private val _docData = MutableStateFlow(DocData())
    val docData: StateFlow<DocData> = _docData.asStateFlow()

    private val _sheetData = MutableStateFlow(SheetData())
    val sheetData: StateFlow<SheetData> = _sheetData.asStateFlow()

    // Screen navigation/selection states
    private val _selectedElementId = MutableStateFlow<String?>(null)
    val selectedElementId: StateFlow<String?> = _selectedElementId.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())
        
        allProjects = repository.allProjects
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Load active project
    fun loadProject(id: Int) {
        _currentProject.value = null
        _canvasElements.value = emptyList()
        _docData.value = DocData()
        _sheetData.value = SheetData()
        _selectedElementId.value = null

        viewModelScope.launch {
            val project = repository.getProjectById(id)
            if (project != null) {
                _currentProject.value = project
                when (project.type) {
                    "CANVAS" -> {
                        _canvasElements.value = CanvasSerializer.deserialize(project.data)
                        _selectedElementId.value = null
                    }
                    "DOC" -> {
                        _docData.value = DocData.fromJsonString(project.data)
                    }
                    "SHEET" -> {
                        _sheetData.value = SheetData.fromJsonString(project.data)
                    }
                }
            }
        }
    }

    private var saveJob: kotlinx.coroutines.Job? = null

    // Real-time operations call this to debounce disk I/O and avoid main-thread congestion
    fun saveCurrentProjectStateDebounced() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(800) // Debounce delay 800ms
            val proj = _currentProject.value ?: return@launch
            val updatedData = when (proj.type) {
                "CANVAS" -> CanvasSerializer.serialize(_canvasElements.value)
                "DOC" -> _docData.value.toJsonString()
                "SHEET" -> _sheetData.value.toJsonString()
                else -> proj.data
            }
            val updatedProj = proj.copy(
                data = updatedData,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateProject(updatedProj)
            _currentProject.value = updatedProj
        }
    }

    // Save/Sync current state to database immediately and safely on Dispatchers.IO
    fun saveCurrentProjectState() {
        saveJob?.cancel()
        val proj = _currentProject.value ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val updatedData = when (proj.type) {
                "CANVAS" -> CanvasSerializer.serialize(_canvasElements.value)
                "DOC" -> _docData.value.toJsonString()
                "SHEET" -> _sheetData.value.toJsonString()
                else -> proj.data
            }
            
            val updatedProj = proj.copy(
                data = updatedData,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateProject(updatedProj)
            _currentProject.value = updatedProj
        }
    }

    // Create a new blank project
    fun createBlankProject(type: String, onLoaded: (Int) -> Unit) {
        viewModelScope.launch {
            val name = when (type) {
                "CANVAS" -> "New Canvas " + System.currentTimeMillis().toString().takeLast(3)
                "DOC" -> "New Document " + System.currentTimeMillis().toString().takeLast(3)
                "SHEET" -> "New Sheet " + System.currentTimeMillis().toString().takeLast(3)
                else -> "Untitled Studio"
            }
            
            val initialData = when (type) {
                "CANVAS" -> "[]"
                "DOC" -> DocData("Start writing here...").toJsonString()
                "SHEET" -> SheetData().toJsonString()
                else -> ""
            }

            val newProj = Project(
                name = name,
                type = type,
                data = initialData,
                thumbnail = getCategoryThumbnail(type),
                updatedAt = System.currentTimeMillis()
            )
            
            val insertedId = repository.insertProject(newProj)
            loadProject(insertedId.toInt())
            onLoaded(insertedId.toInt())
        }
    }

    // Create a project preload from templates (Beginner Templates)
    fun loadTemplateProject(templateName: String, type: String, onLoaded: (Int) -> Unit) {
        viewModelScope.launch {
            val (dataString, name) = when (templateName) {
                "Instagram Story" -> Pair(
                    CanvasSerializer.serialize(
                        listOf(
                            CanvasElement(UUID.randomUUID().toString(), "IMAGE", "https://picsum.photos/id/10/720/1280", "#FFC107", 0f, 0f, 720f, 1280f),
                            CanvasElement(UUID.randomUUID().toString(), "SHAPE", "BANNER_GOLD", "#FADB3E", 60f, 400f, 600f, 180f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "GOLDEN HOURS", "#000000", 120f, 430f, 480f, 60f, fontSize = 28f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "✨ 50% Off Sunset Travel", "#FFFFFF", 120f, 500f, 480f, 40f, fontSize = 16f),
                            CanvasElement(UUID.randomUUID().toString(), "CLIP", "⭐", "#FADB3E", 100f, 360f, 80f, 80f, rotation = -15f)
                        )
                    ),
                    "Instagram Travel Story"
                )
                "Cinema Movie Poster" -> Pair(
                    CanvasSerializer.serialize(
                        listOf(
                            CanvasElement(UUID.randomUUID().toString(), "IMAGE", "https://picsum.photos/id/866/1080/1920", "#212121", 0f, 0f, 1080f, 1440f),
                            CanvasElement(UUID.randomUUID().toString(), "SHAPE", "DARK_VIGNETTE", "#000000", 0f, 900f, 1080f, 540f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "LOST IN TIME", "#E0F2F1", 90f, 980f, 900f, 120f, fontSize = 42f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "A Cinematic Odyssey Into Tomorrow", "#80CBC4", 120f, 1120f, 840f, 40f, fontSize = 15f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "IN CINEMAS SEPTEMBER 2026", "#FF5252", 150f, 1200f, 780f, 40f, fontSize = 14f)
                        )
                    ),
                    "Lost In Time Poster"
                )
                "TikTok Promo Canvas" -> Pair(
                    CanvasSerializer.serialize(
                        listOf(
                            CanvasElement(UUID.randomUUID().toString(), "IMAGE", "https://picsum.photos/id/103/720/1280", "#FFFFFF", 0f, 0f, 720f, 1280f),
                            CanvasElement(UUID.randomUUID().toString(), "VIDEO", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "#2196F3", 60f, 160f, 600f, 600f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "NEW ARRIVALS", "#E91E63", 100f, 800f, 520f, 80f, fontSize = 24f),
                            CanvasElement(UUID.randomUUID().toString(), "TEXT", "Tap Link to shop daily sales", "#1A1A1A", 100f, 880f, 520f, 40f, fontSize = 14f)
                        )
                    ),
                    "TikTok Video Promo"
                )
                "Grade Sheet" -> Pair(
                    SheetData(
                        cells = mapOf(
                            "A1" to "Student", "B1" to "Assignment", "C1" to "Quiz", "D1" to "Final Grade",
                            "A2" to "Alice", "B2" to "92", "C2" to "88", "D2" to "=SUM(B2:C2)",
                            "A3" to "Bob", "B3" to "85", "C3" to "79", "D3" to "=SUM(B3:C3)",
                            "A4" to "Charlie", "B4" to "95", "C4" to "90", "D4" to "=SUM(B4:C4)",
                            "A5" to "Average", "B5" to "=AVERAGE(B2:B4)", "C5" to "=AVERAGE(C2:C4)", "D5" to "=AVERAGE(D2:D4)"
                        )
                    ).toJsonString(),
                    "Grades Tracker Excel"
                )
                "Doc Report" -> Pair(
                    DocData(
                        text = "REYANSHDESIGN INVOICE\n\nClient Name: Innovate Ltd\nDate: May 24, 2026\n\nProject Scope:\nImplementing full Material 3 Design structures with integrated canvas elements, interactive drag components and real Excel formula calculations.\n\nTotal Paid: $4,500.00\nStatus: FULLY INVOICED\n\nThank you for choosing ReyanshDesign!",
                        alignment = "CENTER",
                        isBold = true,
                        fontSize = 18,
                        fontColorHex = "#1E88E5"
                    ).toJsonString(),
                    "Business Invoice Word"
                )
                else -> Pair("[]", "Prebuilt Project")
            }

            val newProj = Project(
                name = name,
                type = type,
                data = dataString,
                thumbnail = getCategoryThumbnail(type),
                updatedAt = System.currentTimeMillis()
            )
            
            val insertedId = repository.insertProject(newProj)
            loadProject(insertedId.toInt())
            onLoaded(insertedId.toInt())
        }
    }

    private fun getCategoryThumbnail(type: String): String {
        return when (type) {
            "CANVAS" -> "ic_canvas"
            "DOC" -> "ic_docs"
            "SHEET" -> "ic_sheets"
            else -> "ic_studio"
        }
    }

    // Project Name updates
    fun updateProjectName(newName: String) {
        val proj = _currentProject.value ?: return
        viewModelScope.launch {
            val updatedProj = proj.copy(name = newName)
            repository.updateProject(updatedProj)
            _currentProject.value = updatedProj
        }
    }

    // Delete project
    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (_currentProject.value?.id == project.id) {
                _currentProject.value = null
            }
        }
    }

    // ----------------------------------------------------
    // Canvas Editing Operations
    // ----------------------------------------------------

    fun addCanvasElement(type: String, content: String = "") {
        val currentList = _canvasElements.value.toMutableList()
        val randomX = (100..400).random().toFloat()
        val randomY = (200..600).random().toFloat()

        val defaultContent = when (type) {
            "TEXT" -> content.ifEmpty { "Double Tap to Edit Text" }
            "SHAPE" -> content.ifEmpty { "RECTANGLE" } // RECTANGLE, CIRCLE, TRIANGLE
            "IMAGE" -> content.ifEmpty { "https://picsum.photos/id/${(10..200).random()}/400/400" }
            "VIDEO" -> content.ifEmpty { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" }
            "CLIP" -> content.ifEmpty { "🎨" }
            else -> "New Element"
        }

        val element = CanvasElement(
            id = UUID.randomUUID().toString(),
            type = type,
            content = defaultContent,
            colorHex = when(type) {
                "SHAPE" -> listOf("#3F51B5", "#4CAF50", "#FFC107", "#E91E63", "#00BCD4").random()
                "TEXT" -> "#212121"
                else -> "#FFFFFF"
            },
            x = randomX,
            y = randomY,
            width = if (type == "TEXT") 400f else 250f,
            height = if (type == "TEXT") 120f else 250f
        )
        currentList.add(element)
        _canvasElements.value = currentList
        _selectedElementId.value = element.id
        saveCurrentProjectState()
    }

    fun selectElement(id: String?) {
        _selectedElementId.value = id
    }

    fun updateSelectedElement(updater: (CanvasElement) -> CanvasElement) {
        val selId = _selectedElementId.value ?: return
        val currentList = _canvasElements.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == selId }
        if (index != -1) {
            currentList[index] = updater(currentList[index])
            _canvasElements.value = currentList
            saveCurrentProjectStateDebounced()
        }
    }

    fun deleteSelectedElement() {
        val selId = _selectedElementId.value ?: return
        val currentList = _canvasElements.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == selId }
        if (index != -1) {
            currentList.removeAt(index)
            _canvasElements.value = currentList
            _selectedElementId.value = null
            saveCurrentProjectState()
        }
    }

    // ----------------------------------------------------
    // Docs Custom State Operations
    // ----------------------------------------------------

    fun updateDocText(text: String) {
        _docData.value = _docData.value.copy(text = text)
        saveCurrentProjectStateDebounced()
    }

    fun updateDocStyle(
        alignment: String = _docData.value.alignment,
        isBold: Boolean = _docData.value.isBold,
        isItalic: Boolean = _docData.value.isItalic,
        isUnderline: Boolean = _docData.value.isUnderline,
        fontSize: Int = _docData.value.fontSize,
        fontColorHex: String = _docData.value.fontColorHex
    ) {
        _docData.value = _docData.value.copy(
            alignment = alignment,
            isBold = isBold,
            isItalic = isItalic,
            isUnderline = isUnderline,
            fontSize = fontSize,
            fontColorHex = fontColorHex
        )
        saveCurrentProjectStateDebounced()
    }

    // ----------------------------------------------------
    // Sheets Custom State Operations
    // ----------------------------------------------------

    fun updateSheetCell(coordinate: String, value: String) {
        val currentMap = _sheetData.value.cells.toMutableMap()
        if (value.isBlank()) {
            currentMap.remove(coordinate)
        } else {
            currentMap[coordinate] = value
        }
        _sheetData.value = SheetData(currentMap)
        saveCurrentProjectStateDebounced()
    }
}
