package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.core.graphics.createBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.CanvasObjectFilter
import com.example.data.CardColorLabel
import com.example.data.CloudProvider
import com.example.data.CreativeBrushType
import com.example.data.EditorTool
import com.example.data.ExportFormat
import com.example.data.FolderEntity
import com.example.data.KilonotesRepository
import com.example.data.LassoMode
import com.example.data.LinePattern
import com.example.data.MainTab
import com.example.data.NoteModel
import com.example.data.NotePage
import com.example.data.PaperTemplate
import com.example.data.PaperTone
import com.example.data.PenStyle
import com.example.data.ShapeData
import com.example.data.ShapeType
import com.example.data.SortOption
import com.example.data.StickyNoteData
import com.example.data.StoreCategory
import com.example.data.StoreTemplateItem
import com.example.data.StraightLineMode
import com.example.data.StrokeData
import com.example.data.StudyCardEntity
import com.example.data.StylusButtonAction
import com.example.data.TagEntity
import com.example.data.TextBoxData
import com.example.data.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class EditorState(
    val note: NoteModel,
    val currentPageIndex: Int = 0,
    val activeTool: EditorTool = EditorTool.PEN,
    val lastDrawingTool: EditorTool = EditorTool.PEN,
    val activeShapeType: ShapeType = ShapeType.RECTANGLE,
    val activeColorHex: Long = 0xFF22C55EL,
    val strokeThickness: Float = 15f,
    val penStyle: PenStyle = PenStyle.BALL,
    val brushType: CreativeBrushType = CreativeBrushType.PENCIL,
    val linePattern: LinePattern = LinePattern.SOLID,
    val holdToDrawShape: Boolean = true,
    val scribbleToErase: Boolean = true,
    val circleToLasso: Boolean = true,
    val pressureSensitivity: Int = 10,
    val stabilization: Int = 2,
    val rulerVisible: Boolean = false,
    // Eraser settings
    val eraserSize: Int = 2,
    val eraseEntireObject: Boolean = false,
    val eraseLockedObjects: Boolean = false,
    val eraserAutoDeselect: Boolean = false,
    val eraserFilter: Set<CanvasObjectFilter> = setOf(
        CanvasObjectFilter.PEN,
        CanvasObjectFilter.BRUSH,
        CanvasObjectFilter.HIGHLIGHTER,
        CanvasObjectFilter.TAPE,
        CanvasObjectFilter.SHAPE
    ),
    // Tape settings
    val tapeThickness: Float = 50f,
    val tapeColorHex: Long = 0xFF1F2937L,
    val tapeStraightLine: StraightLineMode = StraightLineMode.NEVER,
    val tapePattern: Boolean = false,
    val tapeRevealedAll: Boolean = false,
    // Lasso settings
    val lassoMode: LassoMode = LassoMode.FREEFORM,
    val lassoSelectLocked: Boolean = false,
    val lassoTakeScreenshot: Boolean = false,
    val lassoFullSelectionOnly: Boolean = false,
    val lassoFilter: Set<CanvasObjectFilter> = CanvasObjectFilter.entries.toSet(),
    // Shape settings
    val shapeLinePattern: LinePattern = LinePattern.SOLID,
    val shapeBorderWidth: Float = 10f,
    val shapeCornerRadiusRatio: Float = 0f,
    val shapeBorderColorHex: Long = 0xFF22C55EL,
    val shapeBorderOpacity: Float = 1f,
    val shapeFillColorHex: Long = 0xFF3B82F6L,
    val shapeFillOpacity: Float = 0f,
    val isViewOnlyMode: Boolean = false,
    val isHorizontalScroll: Boolean = false,
    val lassoKeepAspectRatio: Boolean = true,
    val selectionRotationDeg: Float = 0f,
    val selectedStrokeIds: Set<String> = emptySet(),
    val undoStack: List<List<NotePage>> = emptyList(),
    val redoStack: List<List<NotePage>> = emptyList()
)

data class KilonotesUiState(
    val currentTab: MainTab = MainTab.NOTE,
    val folders: List<FolderEntity> = emptyList(),
    val allNotes: List<NoteModel> = emptyList(),
    val visibleNotes: List<NoteModel> = emptyList(),
    val selectedFolderId: String? = null,
    val isSidebarOpen: Boolean = true,
    val isSearchExpanded: Boolean = false,
    val searchQuery: String = "",
    val isMultiSelectMode: Boolean = false,
    val selectedNoteIds: Set<String> = emptySet(),
    val editorState: EditorState? = null,

    // Cards state
    val allCards: List<StudyCardEntity> = emptyList(),
    val visibleCards: List<StudyCardEntity> = emptyList(),
    val tags: List<TagEntity> = emptyList(),
    val selectedTagFilter: String = "All tags",
    val selectedColorFilter: CardColorLabel = CardColorLabel.NONE,
    val cardSearchQuery: String = "",
    val isCardSidebarOpen: Boolean = true,

    // Store state
    val selectedStoreCategory: StoreCategory = StoreCategory.ALL,

    // Settings
    val settings: AppSettings = AppSettings(),

    // Modals & Popovers
    val showCreateModal: Boolean = false,
    val showNewFolderDialog: Boolean = false,
    val renamingNote: NoteModel? = null,
    val movingNoteIds: List<String>? = null,
    val exportingNotes: List<NoteModel>? = null,
    val exportProgress: Float? = null,
    val lastExportedFile: File? = null,
    val showSettingsModal: Boolean = false,
    val showVipModal: Boolean = false,
    val showCreateCardModal: Boolean = false,
    val editingCard: StudyCardEntity? = null,
    val studyDeckCards: List<StudyCardEntity>? = null,
    val studyInitialIndex: Int = 0,
    val previewStoreItem: StoreTemplateItem? = null,
    val backupProgress: Float? = null,
    val clipboardStrokes: List<StrokeData> = emptyList(),
    val librarySnippets: List<List<StrokeData>> = emptyList(),
    val toastMessage: String? = null
)

class KilonotesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KilonotesRepository(application.applicationContext)

    private data class EphemeralUiState(
        val currentTab: MainTab = MainTab.NOTE,
        val selectedFolderId: String? = null,
        val isSidebarOpen: Boolean = true,
        val isSearchExpanded: Boolean = false,
        val searchQuery: String = "",
        val isMultiSelectMode: Boolean = false,
        val selectedNoteIds: Set<String> = emptySet(),
        val editorState: EditorState? = null,
        val selectedTagFilter: String = "All tags",
        val selectedColorFilter: CardColorLabel = CardColorLabel.NONE,
        val cardSearchQuery: String = "",
        val isCardSidebarOpen: Boolean = true,
        val selectedStoreCategory: StoreCategory = StoreCategory.ALL,
        val showCreateModal: Boolean = false,
        val showNewFolderDialog: Boolean = false,
        val renamingNote: NoteModel? = null,
        val movingNoteIds: List<String>? = null,
        val exportingNotes: List<NoteModel>? = null,
        val exportProgress: Float? = null,
        val lastExportedFile: File? = null,
        val showSettingsModal: Boolean = false,
        val showVipModal: Boolean = false,
        val showCreateCardModal: Boolean = false,
        val editingCard: StudyCardEntity? = null,
        val studyDeckCards: List<StudyCardEntity>? = null,
        val studyInitialIndex: Int = 0,
        val previewStoreItem: StoreTemplateItem? = null,
        val backupProgress: Float? = null,
        val clipboardStrokes: List<StrokeData> = emptyList(),
        val librarySnippets: List<List<StrokeData>> = emptyList(),
        val toastMessage: String? = null
    )

    private val ephemeralState = MutableStateFlow(EphemeralUiState())
    private var toastJob: Job? = null
    private var secondaryTapJob: Job? = null
    private var lastSecondaryTapAt: Long = 0L
    private var editorSaveJob: Job? = null
    private var pendingSaveNote: NoteModel? = null

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    override fun onCleared() {
        flushPendingEditorSave()
        super.onCleared()
    }

    val uiState: StateFlow<KilonotesUiState> = combine(
        repository.foldersFlow,
        repository.notesFlow,
        repository.cardsFlow,
        repository.tagsFlow,
        repository.settingsFlow,
        ephemeralState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val folders = values[0] as List<FolderEntity>
        @Suppress("UNCHECKED_CAST")
        val notes = values[1] as List<NoteModel>
        @Suppress("UNCHECKED_CAST")
        val cards = values[2] as List<StudyCardEntity>
        @Suppress("UNCHECKED_CAST")
        val tags = values[3] as List<TagEntity>
        val settings = values[4] as AppSettings
        val ui = values[5] as EphemeralUiState

        val filteredNotes = notes
            .filter { note ->
                val folderOk = ui.selectedFolderId == null || note.folderId == ui.selectedFolderId
                val queryOk = ui.searchQuery.isBlank() ||
                    note.title.contains(ui.searchQuery, ignoreCase = true) ||
                    note.label.contains(ui.searchQuery, ignoreCase = true)
                folderOk && queryOk
            }
            .let { list ->
                val comparator: Comparator<NoteModel> = when (settings.sortOption) {
                    SortOption.TYPE -> compareBy { it.pages.firstOrNull()?.template?.name ?: "" }
                    SortOption.TITLE -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                    SortOption.MODIFICATION_TIME -> compareBy { it.updatedAt }
                    SortOption.LAST_OPEN -> compareBy { it.lastOpenedAt }
                    SortOption.LABEL -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.label }
                }
                if (settings.sortAscending) list.sortedWith(comparator)
                else list.sortedWith(comparator.reversed())
            }

        val filteredCards = cards.filter { card ->
            val tagOk = when (ui.selectedTagFilter) {
                "All tags" -> true
                "#No tag" -> card.tag.isBlank() || card.tag == "#No tag"
                else -> card.tag.equals(ui.selectedTagFilter, ignoreCase = true)
            }
            val colorOk = ui.selectedColorFilter == CardColorLabel.NONE ||
                card.colorLabel == ui.selectedColorFilter.name
            val searchOk = ui.cardSearchQuery.isBlank() ||
                card.front.contains(ui.cardSearchQuery, ignoreCase = true) ||
                card.back.contains(ui.cardSearchQuery, ignoreCase = true) ||
                card.tag.contains(ui.cardSearchQuery, ignoreCase = true)
            tagOk && colorOk && searchOk
        }

        KilonotesUiState(
            currentTab = ui.currentTab,
            folders = folders,
            allNotes = notes,
            visibleNotes = filteredNotes,
            selectedFolderId = ui.selectedFolderId,
            isSidebarOpen = ui.isSidebarOpen,
            isSearchExpanded = ui.isSearchExpanded,
            searchQuery = ui.searchQuery,
            isMultiSelectMode = ui.isMultiSelectMode,
            selectedNoteIds = ui.selectedNoteIds,
            editorState = ui.editorState,
            allCards = cards,
            visibleCards = filteredCards,
            tags = tags,
            selectedTagFilter = ui.selectedTagFilter,
            selectedColorFilter = ui.selectedColorFilter,
            cardSearchQuery = ui.cardSearchQuery,
            isCardSidebarOpen = ui.isCardSidebarOpen,
            selectedStoreCategory = ui.selectedStoreCategory,
            settings = settings,
            showCreateModal = ui.showCreateModal,
            showNewFolderDialog = ui.showNewFolderDialog,
            renamingNote = ui.renamingNote,
            movingNoteIds = ui.movingNoteIds,
            exportingNotes = ui.exportingNotes,
            exportProgress = ui.exportProgress,
            lastExportedFile = ui.lastExportedFile,
            showSettingsModal = ui.showSettingsModal,
            showVipModal = ui.showVipModal,
            showCreateCardModal = ui.showCreateCardModal,
            editingCard = ui.editingCard,
            studyDeckCards = ui.studyDeckCards,
            studyInitialIndex = ui.studyInitialIndex,
            previewStoreItem = ui.previewStoreItem,
            backupProgress = ui.backupProgress,
            clipboardStrokes = ui.clipboardStrokes,
            librarySnippets = ui.librarySnippets,
            toastMessage = ui.toastMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KilonotesUiState()
    )

    fun showToast(message: String) {
        toastJob?.cancel()
        ephemeralState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2600)
            ephemeralState.update { it.copy(toastMessage = null) }
        }
    }

    fun selectTab(tab: MainTab) {
        ephemeralState.update {
            it.copy(
                currentTab = tab,
                isMultiSelectMode = false,
                selectedNoteIds = emptySet()
            )
        }
    }

    // Sidebar & Folder Actions
    fun toggleSidebar() {
        ephemeralState.update { it.copy(isSidebarOpen = !it.isSidebarOpen) }
    }

    fun setSidebarOpen(open: Boolean) {
        ephemeralState.update { it.copy(isSidebarOpen = open) }
    }

    fun selectFolder(folderId: String?) {
        ephemeralState.update { it.copy(selectedFolderId = folderId) }
    }

    fun toggleFolderExpanded(folder: FolderEntity) {
        viewModelScope.launch {
            repository.toggleFolderExpanded(folder.id, !folder.isExpanded)
        }
    }

    fun showNewFolderDialog(show: Boolean) {
        ephemeralState.update { it.copy(showNewFolderDialog = show) }
    }

    fun createFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val folder = repository.createFolder(name)
            ephemeralState.update {
                it.copy(
                    showNewFolderDialog = false,
                    showCreateModal = false,
                    selectedFolderId = folder.id
                )
            }
            showToast("Folder \"${folder.name}\" created")
        }
    }

    // Search & Sort
    fun toggleSearch() {
        ephemeralState.update {
            val next = !it.isSearchExpanded
            it.copy(
                isSearchExpanded = next,
                searchQuery = if (!next) "" else it.searchQuery
            )
        }
    }

    fun updateSearchQuery(query: String) {
        ephemeralState.update { it.copy(searchQuery = query) }
    }

    fun setSortOption(option: SortOption) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(sortOption = option) }
        }
    }

    fun toggleSortDirection() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(sortAscending = !it.sortAscending) }
        }
    }

    // Multi-Select
    fun toggleMultiSelectMode() {
        ephemeralState.update {
            it.copy(
                isMultiSelectMode = !it.isMultiSelectMode,
                selectedNoteIds = emptySet()
            )
        }
    }

    fun toggleNoteSelection(noteId: String) {
        ephemeralState.update { state ->
            val next = if (noteId in state.selectedNoteIds) {
                state.selectedNoteIds - noteId
            } else {
                state.selectedNoteIds + noteId
            }
            state.copy(selectedNoteIds = next)
        }
    }

    fun exitMultiSelect() {
        ephemeralState.update { it.copy(isMultiSelectMode = false, selectedNoteIds = emptySet()) }
    }

    // Create / Open / Context Actions
    fun showCreateModal(show: Boolean) {
        ephemeralState.update { it.copy(showCreateModal = show) }
    }

    fun createAndOpenNote(
        title: String,
        template: PaperTemplate,
        coverDrawableKey: String? = null,
        coverColorHex: Long = 0xFFFFFFFF,
        label: String = "Study",
        starterText: String = ""
    ) {
        val targetFolder = ephemeralState.value.selectedFolderId
        val curSettings = uiState.value.settings
        viewModelScope.launch {
            val note = repository.createNote(
                title = title,
                folderId = targetFolder,
                template = template,
                coverDrawableKey = coverDrawableKey,
                coverColorHex = coverColorHex,
                label = label,
                starterText = starterText,
                paperTone = curSettings.defaultPaperTone,
                widthPx = curSettings.defaultPageWidthPx,
                heightPx = curSettings.defaultPageHeightPx,
                density = curSettings.defaultTemplateDensity,
                lineWidth = curSettings.defaultTemplateLineWidth
            )
            ephemeralState.update {
                it.copy(
                    showCreateModal = false,
                    currentTab = MainTab.NOTE,
                    editorState = EditorState(note = note)
                )
            }
            showToast("Created \"${note.title}\"")
        }
    }

    fun openNote(note: NoteModel) {
        viewModelScope.launch {
            repository.markNoteOpened(note.id)
        }
        ephemeralState.update {
            it.copy(
                editorState = EditorState(
                    note = note.copy(lastOpenedAt = System.currentTimeMillis()),
                    currentPageIndex = 0
                )
            )
        }
    }

    fun closeEditor() {
        editorSaveJob?.cancel()
        val pending = pendingSaveNote
        pendingSaveNote = null
        val editor = ephemeralState.value.editorState
        val noteToSave = pending ?: editor?.note
        if (noteToSave != null) {
            viewModelScope.launch(NonCancellable) {
                repository.saveNote(noteToSave.copy(updatedAt = System.currentTimeMillis()))
            }
        }
        ephemeralState.update { it.copy(editorState = null) }
    }

    fun importDocumentFromUri(uri: Uri) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull().orEmpty()
            val title = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                ?.takeIf { it.isNotBlank() } ?: "Imported Note"
            val note = repository.createNote(
                title = title,
                folderId = ephemeralState.value.selectedFolderId,
                template = PaperTemplate.LINED,
                label = "Imported",
                starterText = content.take(4000).ifBlank { "Imported file: $title" }
            )
            ephemeralState.update { it.copy(editorState = EditorState(note = note)) }
            showToast("Imported \"$title\"")
        }
    }

    fun startRenameNote(note: NoteModel?) {
        ephemeralState.update { it.copy(renamingNote = note) }
    }

    fun confirmRenameNote(noteId: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repository.renameNote(noteId, newTitle)
            ephemeralState.update { it.copy(renamingNote = null) }
            showToast("Renamed to \"${newTitle.trim()}\"")
        }
    }

    fun duplicateNote(note: NoteModel) {
        viewModelScope.launch {
            repository.duplicateNotes(listOf(note))
            showToast("Duplicated \"${note.title}\"")
        }
    }

    fun duplicateSelectedNotes() {
        val selected = uiState.value.allNotes.filter { it.id in uiState.value.selectedNoteIds }
        if (selected.isEmpty()) return
        viewModelScope.launch {
            repository.duplicateNotes(selected)
            exitMultiSelect()
            showToast("Copied ${selected.size} note(s)")
        }
    }

    fun startMoveNotes(noteIds: List<String>?) {
        ephemeralState.update { it.copy(movingNoteIds = noteIds) }
    }

    fun confirmMoveNotes(folderId: String?) {
        val ids = ephemeralState.value.movingNoteIds ?: return
        viewModelScope.launch {
            repository.moveNotesToFolder(ids, folderId)
            ephemeralState.update {
                it.copy(
                    movingNoteIds = null,
                    isMultiSelectMode = false,
                    selectedNoteIds = emptySet()
                )
            }
            showToast("Moved ${ids.size} note(s)")
        }
    }

    fun mergeSelectedNotes() {
        val selected = uiState.value.allNotes.filter { it.id in uiState.value.selectedNoteIds }
        if (selected.size < 2) {
            showToast("Select at least 2 notes to merge")
            return
        }
        viewModelScope.launch {
            val mergedTitle = "${selected.first().title} + ${selected.size - 1} merged"
            repository.mergeNotes(selected, mergedTitle)
            exitMultiSelect()
            showToast("Notes merged successfully")
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNotes(listOf(noteId))
            showToast("Note deleted")
        }
    }

    fun deleteSelectedNotes() {
        val ids = uiState.value.selectedNoteIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteNotes(ids)
            exitMultiSelect()
            showToast("Deleted ${ids.size} note(s)")
        }
    }

    // Export
    fun startExport(notes: List<NoteModel>?) {
        if (notes != null) flushPendingEditorSave()
        ephemeralState.update {
            it.copy(
                exportingNotes = notes,
                exportProgress = null,
                lastExportedFile = null
            )
        }
    }

    fun executeExport(fileName: String, format: ExportFormat, selectedPages: Set<Int>?) {
        val notes = ephemeralState.value.exportingNotes ?: return
        viewModelScope.launch {
            ephemeralState.update { it.copy(exportProgress = 0.25f) }
            delay(250)
            ephemeralState.update { it.copy(exportProgress = 0.65f) }
            val file = repository.exportNotesToFile(notes, fileName, format, selectedPages)
            delay(250)
            ephemeralState.update {
                it.copy(
                    exportProgress = 1f,
                    lastExportedFile = file
                )
            }
            delay(350)
            ephemeralState.update {
                it.copy(
                    exportingNotes = null,
                    exportProgress = null,
                    isMultiSelectMode = false,
                    selectedNoteIds = emptySet()
                )
            }
            showToast("Note exported as ${format.label}")
        }
    }

    // Editor Tools & Canvas Mutations
    fun selectEditorTool(tool: EditorTool) {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val nextLastDrawing = if (tool in listOf(
                    EditorTool.PEN,
                    EditorTool.CREATIVE_BRUSH,
                    EditorTool.HIGHLIGHTER,
                    EditorTool.TAPE,
                    EditorTool.SHAPE
                )
            ) tool else ed.lastDrawingTool
            st.copy(
                editorState = ed.copy(
                    activeTool = tool,
                    lastDrawingTool = nextLastDrawing,
                    selectedStrokeIds = if (tool == EditorTool.LASSO) ed.selectedStrokeIds else emptySet()
                )
            )
        }
    }

    fun selectPenStyle(style: PenStyle) {
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.PEN,
                    lastDrawingTool = EditorTool.PEN,
                    penStyle = style
                )
            )
        }
    }

    fun selectCreativeBrushType(type: CreativeBrushType) {
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.CREATIVE_BRUSH,
                    lastDrawingTool = EditorTool.CREATIVE_BRUSH,
                    brushType = type
                )
            )
        }
    }

    fun cycleLinePattern() {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val entries = LinePattern.entries
            val next = entries[(entries.indexOf(ed.linePattern) + 1) % entries.size]
            st.copy(editorState = ed.copy(linePattern = next))
        }
    }

    fun toggleHoldToDrawShape(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(holdToDrawShape = enabled))
        }
    }

    fun toggleScribbleToErase(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(scribbleToErase = enabled))
        }
    }

    fun toggleCircleToLasso(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(circleToLasso = enabled))
        }
    }

    fun setPressureSensitivity(value: Int) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(pressureSensitivity = value.coerceIn(0, 10)))
        }
    }

    fun setStabilization(value: Int) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(stabilization = value.coerceIn(0, 5)))
        }
    }

    fun toggleRuler() {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            st.copy(editorState = ed.copy(rulerVisible = !ed.rulerVisible))
        }
    }

    fun selectEditorShape(shapeType: ShapeType) {
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.SHAPE,
                    lastDrawingTool = EditorTool.SHAPE,
                    activeShapeType = shapeType
                )
            )
        }
    }

    fun selectEditorColor(colorHex: Long) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(activeColorHex = colorHex))
        }
    }

    fun setStrokeThickness(thickness: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(strokeThickness = thickness.coerceIn(2f, 100f)))
        }
    }

    fun updateEditorTitle(newTitle: String) {
        mutateEditorNote(pushUndo = false) { note ->
            note.copy(title = newTitle)
        }
    }

    fun selectEditorPage(index: Int) {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val clamped = index.coerceIn(0, (ed.note.pages.size - 1).coerceAtLeast(0))
            st.copy(
                editorState = ed.copy(
                    currentPageIndex = clamped,
                    selectedStrokeIds = emptySet()
                )
            )
        }
    }

    fun nextEditorPage(wrap: Boolean = true) {
        val ed = ephemeralState.value.editorState ?: return
        val total = ed.note.pages.size
        if (total <= 1) {
            showToast("Page 1 of 1 (Tap + to add page)")
            return
        }
        val next = if (ed.currentPageIndex < total - 1) ed.currentPageIndex + 1 else if (wrap) 0 else ed.currentPageIndex
        selectEditorPage(next)
        showToast("Page ${next + 1} / $total")
    }

    fun previousEditorPage(wrap: Boolean = true) {
        val ed = ephemeralState.value.editorState ?: return
        val total = ed.note.pages.size
        if (total <= 1) {
            showToast("Page 1 of 1")
            return
        }
        val prev = if (ed.currentPageIndex > 0) ed.currentPageIndex - 1 else if (wrap) total - 1 else 0
        selectEditorPage(prev)
        showToast("Page ${prev + 1} / $total")
    }

    fun addEditorPage() {
        val curSettings = uiState.value.settings
        mutateEditorNote(pushUndo = true) { note ->
            val refPage = note.pages.lastOrNull()
            val newPages = note.pages + NotePage(
                id = "page_${UUID.randomUUID().toString().take(8)}",
                template = refPage?.template ?: curSettings.defaultTemplate,
                paperTone = refPage?.paperTone ?: curSettings.defaultPaperTone,
                widthPx = refPage?.widthPx ?: curSettings.defaultPageWidthPx,
                heightPx = refPage?.heightPx ?: curSettings.defaultPageHeightPx,
                density = refPage?.density ?: curSettings.defaultTemplateDensity,
                lineWidth = refPage?.lineWidth ?: curSettings.defaultTemplateLineWidth
            )
            note.copy(pages = newPages)
        }
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            st.copy(
                editorState = ed.copy(
                    currentPageIndex = ed.note.pages.lastIndex,
                    selectedStrokeIds = emptySet()
                )
            )
        }
        showToast("Added new page")
    }

    fun toggleViewOnlyMode() {
        val next = !(ephemeralState.value.editorState?.isViewOnlyMode ?: false)
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    isViewOnlyMode = next,
                    selectedStrokeIds = emptySet()
                )
            )
        }
        showToast(if (next) "View-only mode" else "Edit mode")
    }

    fun setHorizontalScroll(horizontal: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(isHorizontalScroll = horizontal))
        }
        showToast(if (horizontal) "Horizontal layout" else "Vertical layout")
    }

    fun duplicateCurrentEditorNote() {
        flushPendingEditorSave()
        val note = ephemeralState.value.editorState?.note ?: return
        viewModelScope.launch {
            repository.duplicateNotes(listOf(note))
            showToast("Copied \"${note.title}\"")
        }
    }

    fun applyTemplateConfig(
        template: PaperTemplate,
        paperTone: PaperTone,
        widthPx: Int,
        heightPx: Int,
        density: Int,
        lineWidth: Int,
        applyToAllPages: Boolean,
        setAsDefault: Boolean
    ) {
        val safeW = widthPx.coerceIn(400, 12000)
        val safeH = heightPx.coerceIn(400, 12000)
        val safeDensity = density.coerceIn(1, 10)
        val safeLineW = lineWidth.coerceIn(1, 10)
        if (applyToAllPages) {
            mutateEditorNote(pushUndo = true) { note ->
                note.copy(
                    pages = note.pages.map { p ->
                        p.copy(
                            template = template,
                            paperTone = paperTone,
                            widthPx = safeW,
                            heightPx = safeH,
                            density = safeDensity,
                            lineWidth = safeLineW
                        )
                    }
                )
            }
        } else {
            mutateCurrentPage(pushUndo = true) { page ->
                page.copy(
                    template = template,
                    paperTone = paperTone,
                    widthPx = safeW,
                    heightPx = safeH,
                    density = safeDensity,
                    lineWidth = safeLineW
                )
            }
        }
        if (setAsDefault) {
            viewModelScope.launch {
                repository.updateSettings {
                    it.copy(
                        defaultTemplate = template,
                        defaultPaperTone = paperTone,
                        defaultPageWidthPx = safeW,
                        defaultPageHeightPx = safeH,
                        defaultTemplateDensity = safeDensity,
                        defaultTemplateLineWidth = safeLineW
                    )
                }
            }
        }
        showToast(
            when {
                applyToAllPages && setAsDefault -> "Applied to all pages & saved as default"
                applyToAllPages -> "Template applied to all pages"
                setAsDefault -> "Applied to current page & saved as default"
                else -> "Template applied to current page"
            }
        )
    }

    // Eraser Settings & Actions
    fun setEraserSize(size: Int) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(eraserSize = size.coerceIn(1, 10)))
        }
    }

    fun toggleEraseEntireObject(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(eraseEntireObject = enabled))
        }
    }

    fun toggleEraseLockedObjects(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(eraseLockedObjects = enabled))
        }
    }

    fun toggleEraserAutoDeselect(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(eraserAutoDeselect = enabled))
        }
    }

    fun toggleEraserFilter(filter: CanvasObjectFilter) {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val next = if (filter in ed.eraserFilter) ed.eraserFilter - filter else ed.eraserFilter + filter
            st.copy(editorState = ed.copy(eraserFilter = next))
        }
    }

    fun clearCurrentPage() {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(
                strokes = emptyList(),
                shapes = emptyList(),
                textBoxes = emptyList(),
                stickyNotes = emptyList()
            )
        }
        showToast("Cleared current page")
    }

    // Tape Settings & Actions
    fun setTapeThickness(thickness: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(tapeThickness = thickness.coerceIn(10f, 80f)))
        }
    }

    fun setTapeColor(colorHex: Long) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(tapeColorHex = colorHex))
        }
    }

    fun cycleTapeStraightLine() {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val entries = StraightLineMode.entries
            val next = entries[(entries.indexOf(ed.tapeStraightLine) + 1) % entries.size]
            st.copy(editorState = ed.copy(tapeStraightLine = next))
        }
    }

    fun toggleTapePattern(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(tapePattern = enabled))
        }
    }

    fun toggleTapeRevealAll() {
        val next = !(ephemeralState.value.editorState?.tapeRevealedAll ?: false)
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(tapeRevealedAll = next))
        }
        showToast(if (next) "All study tape revealed" else "Study tape hidden")
    }

    // Lasso Settings & Actions
    fun setLassoMode(mode: LassoMode) {
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.LASSO,
                    lassoMode = mode
                )
            )
        }
    }

    fun toggleLassoSelectLocked(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(lassoSelectLocked = enabled))
        }
    }

    fun toggleLassoScreenshot(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(lassoTakeScreenshot = enabled))
        }
        if (enabled) {
            showToast("Lasso screenshot capture ready")
        }
    }

    fun toggleLassoFullSelection(enabled: Boolean) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(lassoFullSelectionOnly = enabled))
        }
    }

    fun toggleLassoFilter(filter: CanvasObjectFilter) {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val next = if (filter in ed.lassoFilter) ed.lassoFilter - filter else ed.lassoFilter + filter
            st.copy(editorState = ed.copy(lassoFilter = next))
        }
    }

    fun toggleLockSelectedStrokes() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) {
            showToast("Select strokes with Lasso first to lock/unlock")
            return
        }
        var nowLocked = true
        mutateCurrentPage(pushUndo = true) { page ->
            val anyUnlocked = page.strokes.any { it.id in ids && !it.locked }
            nowLocked = anyUnlocked
            page.copy(
                strokes = page.strokes.map { s ->
                    if (s.id in ids) s.copy(locked = anyUnlocked) else s
                }
            )
        }
        showToast(if (nowLocked) "Locked ${ids.size} stroke(s)" else "Unlocked ${ids.size} stroke(s)")
    }

    // Shape Settings
    fun setShapeLinePattern(pattern: LinePattern) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeLinePattern = pattern))
        }
    }

    fun setShapeBorderWidth(width: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeBorderWidth = width.coerceIn(1f, 50f)))
        }
    }

    fun setShapeCornerRadius(ratio: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeCornerRadiusRatio = ratio.coerceIn(0f, 0.5f)))
        }
    }

    fun setShapeBorderColor(colorHex: Long) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeBorderColorHex = colorHex))
        }
    }

    fun setShapeBorderOpacity(opacity: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeBorderOpacity = opacity.coerceIn(0f, 1f)))
        }
    }

    fun setShapeFillColor(colorHex: Long) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeFillColorHex = colorHex))
        }
    }

    fun setShapeFillOpacity(opacity: Float) {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(shapeFillOpacity = opacity.coerceIn(0f, 1f)))
        }
    }

    fun updateCurrentPageText(text: String) {
        mutateCurrentPage(pushUndo = false) { page ->
            page.copy(textContent = text)
        }
    }

    fun addStrokeToCurrentPage(stroke: StrokeData) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(strokes = page.strokes + stroke)
        }
    }

    fun eraseStrokesByIds(ids: Set<String>) {
        if (ids.isEmpty()) return
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(strokes = page.strokes.filterNot { it.id in ids })
        }
    }

    fun setLassoSelection(ids: Set<String>) {
        val currentPage = ephemeralState.value.editorState?.let { ed ->
            ed.note.pages.getOrNull(ed.currentPageIndex)
        }
        val expandedIds = if (currentPage != null && ids.isNotEmpty()) {
            val selectedGroupIds = currentPage.strokes
                .filter { it.id in ids && it.groupId != null }
                .mapNotNull { it.groupId }
                .toSet()
            if (selectedGroupIds.isEmpty()) ids
            else ids + currentPage.strokes.filter { it.groupId in selectedGroupIds }.map { it.id }
        } else {
            ids
        }
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.LASSO,
                    selectedStrokeIds = expandedIds,
                    selectionRotationDeg = 0f
                )
            )
        }
        if (expandedIds.isNotEmpty()) {
            showToast("Selected ${expandedIds.size} stroke(s)")
        }
    }

    fun toggleLassoKeepAspectRatio() {
        val next = !(ephemeralState.value.editorState?.lassoKeepAspectRatio ?: true)
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(lassoKeepAspectRatio = next))
        }
        showToast(if (next) "Keep aspect ratio ON" else "Free aspect ratio")
    }

    fun deleteLassoSelectedStrokes() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        eraseStrokesByIds(ids)
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    selectedStrokeIds = emptySet(),
                    selectionRotationDeg = 0f
                )
            )
        }
        showToast("Deleted ${ids.size} stroke(s)")
    }

    fun recolorLassoSelectedStrokes(colorHex: Long) {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(
                strokes = page.strokes.map { s ->
                    if (s.id in ids) s.copy(colorHex = colorHex) else s
                }
            )
        }
        showToast("Recolored ${ids.size} stroke(s)")
    }

    fun rethicknessLassoSelectedStrokes(thickness: Float, pushUndo: Boolean = true) {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val clamped = thickness.coerceIn(2f, 80f)
        mutateCurrentPage(pushUndo = pushUndo) { page ->
            page.copy(
                strokes = page.strokes.map { s ->
                    if (s.id in ids) s.copy(strokeWidth = clamped) else s
                }
            )
        }
    }

    fun pasteLibrarySnippet(snippetIndex: Int) {
        val snippets = ephemeralState.value.librarySnippets
        val snippet = snippets.getOrNull(snippetIndex) ?: return
        val prevClip = ephemeralState.value.clipboardStrokes
        ephemeralState.update { it.copy(clipboardStrokes = snippet) }
        pasteClipboardAt(0.5f, 0.5f)
        ephemeralState.update { it.copy(clipboardStrokes = prevClip) }
    }

    fun cycleLassoSelectedLinePattern() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val currentPattern = page.strokes.firstOrNull { it.id in ids }?.linePattern ?: LinePattern.SOLID
        val entries = LinePattern.entries
        val nextPattern = entries[(entries.indexOf(currentPattern) + 1) % entries.size]
        mutateCurrentPage(pushUndo = true) { p ->
            p.copy(
                strokes = p.strokes.map { s ->
                    if (s.id in ids) s.copy(linePattern = nextPattern) else s
                }
            )
        }
        showToast("Line style: ${nextPattern.label}")
    }

    fun transformLassoSelectedStrokes(
        dxNorm: Float,
        dyNorm: Float,
        scaleX: Float,
        scaleY: Float,
        rotationDegDelta: Float,
        pivotX: Float,
        pivotY: Float,
        aspectRatio: Float
    ) {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val rad = Math.toRadians(rotationDegDelta.toDouble())
        val cosA = kotlin.math.cos(rad).toFloat()
        val sinA = kotlin.math.sin(rad).toFloat()
        val safeAspect = aspectRatio.coerceIn(0.2f, 5f)
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(
                strokes = page.strokes.map { s ->
                    if (s.id in ids) {
                        s.copy(
                            points = s.points.map { pt ->
                                val relX = (pt.x - pivotX) * scaleX * safeAspect
                                val relY = (pt.y - pivotY) * scaleY
                                val rotX = (relX * cosA - relY * sinA) / safeAspect
                                val rotY = relX * sinA + relY * cosA
                                pt.copy(
                                    x = (pivotX + rotX + dxNorm).coerceIn(0f, 1f),
                                    y = (pivotY + rotY + dyNorm).coerceIn(0f, 1f)
                                )
                            }
                        )
                    } else s
                }
            )
        }
        if (kotlin.math.abs(rotationDegDelta) > 0.01f) {
            ephemeralState.update { st ->
                val cur = st.editorState ?: return@update st
                val nextDeg = ((cur.selectionRotationDeg + rotationDegDelta) % 360f)
                st.copy(editorState = cur.copy(selectionRotationDeg = nextDeg))
            }
        }
    }

    fun resetLassoRotation() {
        ephemeralState.update { st ->
            st.copy(editorState = st.editorState?.copy(selectionRotationDeg = 0f))
        }
    }

    fun duplicateLassoSelectionInPlace() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        if (selected.isEmpty()) return
        val newIds = mutableSetOf<String>()
        val clones = selected.map { s ->
            val nid = "st_${UUID.randomUUID().toString().take(8)}"
            newIds.add(nid)
            s.copy(
                id = nid,
                groupId = null,
                points = s.points.map { pt ->
                    pt.copy(
                        x = (pt.x + 0.03f).coerceIn(0f, 1f),
                        y = (pt.y + 0.03f).coerceIn(0f, 1f)
                    )
                }
            )
        }
        mutateCurrentPage(pushUndo = true) { p ->
            p.copy(strokes = p.strokes + clones)
        }
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    activeTool = EditorTool.LASSO,
                    selectedStrokeIds = newIds,
                    selectionRotationDeg = 0f
                )
            )
        }
        showToast("Duplicated ${clones.size} stroke(s)")
    }

    fun copyLassoSelection() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        if (selected.isEmpty()) return
        ephemeralState.update { it.copy(clipboardStrokes = selected) }
        showToast("Copied ${selected.size} stroke(s)")
    }

    fun cutLassoSelection() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        if (selected.isEmpty()) return
        ephemeralState.update { it.copy(clipboardStrokes = selected) }
        eraseStrokesByIds(ids)
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    selectedStrokeIds = emptySet(),
                    selectionRotationDeg = 0f
                )
            )
        }
        showToast("Cut ${selected.size} stroke(s)")
    }

    fun pasteClipboardAt(normX: Float, normY: Float) {
        val clip = ephemeralState.value.clipboardStrokes
        if (clip.isEmpty()) {
            showToast("Nothing to paste yet — Copy or Cut with Lasso first")
            return
        }
        val allPts = clip.flatMap { it.points }
        if (allPts.isEmpty()) return
        val minX = allPts.minOf { it.x }
        val maxX = allPts.maxOf { it.x }
        val minY = allPts.minOf { it.y }
        val maxY = allPts.maxOf { it.y }
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val rawDx = normX - cx
        val rawDy = normY - cy
        // Clamp translation so pasted strokes stay wholly inside 0..1 page bounds
        val clampedDx = rawDx.coerceIn(-minX + 0.01f, 0.99f - maxX)
        val clampedDy = rawDy.coerceIn(-minY + 0.01f, 0.99f - maxY)
        val newGroupMap = mutableMapOf<String, String>()
        val newIds = mutableSetOf<String>()
        val pastedStrokes = clip.map { s ->
            val nid = "st_${UUID.randomUUID().toString().take(8)}"
            newIds.add(nid)
            val newGroupId = s.groupId?.let { oldG ->
                newGroupMap.getOrPut(oldG) { "grp_${UUID.randomUUID().toString().take(6)}" }
            }
            s.copy(
                id = nid,
                locked = false,
                groupId = newGroupId,
                points = s.points.map { pt ->
                    pt.copy(
                        x = (pt.x + clampedDx).coerceIn(0f, 1f),
                        y = (pt.y + clampedDy).coerceIn(0f, 1f)
                    )
                }
            )
        }
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(strokes = page.strokes + pastedStrokes)
        }
        ephemeralState.update { st ->
            st.copy(
                editorState = st.editorState?.copy(
                    isViewOnlyMode = false,
                    activeTool = EditorTool.LASSO,
                    selectedStrokeIds = newIds,
                    selectionRotationDeg = 0f
                )
            )
        }
        showToast("Pasted ${pastedStrokes.size} stroke(s) • Ready to move/edit")
    }

    fun flipLassoSelection(horizontal: Boolean) {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val pts = page.strokes.filter { it.id in ids }.flatMap { it.points }
        if (pts.isEmpty()) return
        val cx = (pts.minOf { it.x } + pts.maxOf { it.x }) / 2f
        val cy = (pts.minOf { it.y } + pts.maxOf { it.y }) / 2f
        mutateCurrentPage(pushUndo = true) { p ->
            p.copy(
                strokes = p.strokes.map { s ->
                    if (s.id in ids) {
                        s.copy(
                            points = s.points.map { pt ->
                                if (horizontal) {
                                    pt.copy(x = (2f * cx - pt.x).coerceIn(0f, 1f))
                                } else {
                                    pt.copy(y = (2f * cy - pt.y).coerceIn(0f, 1f))
                                }
                            }
                        )
                    } else s
                }
            )
        }
        showToast(if (horizontal) "Flipped horizontally" else "Flipped vertically")
    }

    fun reorderLassoSelection(bringToFront: Boolean) {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        mutateCurrentPage(pushUndo = true) { page ->
            val selected = page.strokes.filter { it.id in ids }
            val others = page.strokes.filterNot { it.id in ids }
            page.copy(
                strokes = if (bringToFront) others + selected else selected + others
            )
        }
        showToast(if (bringToFront) "Brought to front" else "Sent to back")
    }

    fun toggleGroupLassoSelection() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.size < 2) {
            showToast("Select 2 or more strokes to group")
            return
        }
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        val groupIds = selected.mapNotNull { it.groupId }.toSet()
        val alreadySingleGroup = groupIds.size == 1 && selected.all { it.groupId != null }
        val targetGroupId = if (alreadySingleGroup) null else "grp_${UUID.randomUUID().toString().take(6)}"
        mutateCurrentPage(pushUndo = true) { p ->
            p.copy(
                strokes = p.strokes.map { s ->
                    if (s.id in ids) s.copy(groupId = targetGroupId) else s
                }
            )
        }
        showToast(if (alreadySingleGroup) "Ungrouped selection" else "Grouped ${ids.size} strokes")
    }

    fun addLassoSelectionToLibrary() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        if (selected.isEmpty()) return
        ephemeralState.update { st ->
            st.copy(librarySnippets = (st.librarySnippets + listOf(selected)).takeLast(12))
        }
        showToast("Added selection to library")
    }

    fun saveLassoSelectionScreenshot() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val selected = page.strokes.filter { it.id in ids }
        val pts = selected.flatMap { it.points }
        if (pts.isEmpty()) return
        viewModelScope.launch {
            val outName = withContext(Dispatchers.IO) {
                val minX = (pts.minOf { it.x } - 0.03f).coerceAtLeast(0f)
                val maxX = (pts.maxOf { it.x } + 0.03f).coerceAtMost(1f)
                val minY = (pts.minOf { it.y } - 0.03f).coerceAtLeast(0f)
                val maxY = (pts.maxOf { it.y } + 0.03f).coerceAtMost(1f)
                val w = 800
                val h = 600
                val bmp = createBitmap(w, h)
                val canvas = android.graphics.Canvas(bmp)
                canvas.drawColor(page.paperTone.bgHex.toInt())
                val spanX = (maxX - minX).coerceAtLeast(0.05f)
                val spanY = (maxY - minY).coerceAtLeast(0.05f)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    style = android.graphics.Paint.Style.STROKE
                    strokeCap = android.graphics.Paint.Cap.ROUND
                    strokeJoin = android.graphics.Paint.Join.ROUND
                }
                selected.forEach { s ->
                    paint.color = s.colorHex.toInt()
                    paint.alpha = if (s.isHighlighter) 90 else 255
                    paint.strokeWidth = (s.strokeWidth * 2.2f).coerceAtLeast(4f)
                    val path = android.graphics.Path()
                    s.points.forEachIndexed { idx, pt ->
                        val px = ((pt.x - minX) / spanX) * (w - 40f) + 20f
                        val py = ((pt.y - minY) / spanY) * (h - 40f) + 20f
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    canvas.drawPath(path, paint)
                }
                val dir = File(getApplication<Application>().cacheDir, "clips").apply { mkdirs() }
                val out = File(dir, "lasso_clip_${System.currentTimeMillis()}.png")
                out.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, it) }
                bmp.recycle()
                out.name
            }
            showToast("Screenshot captured ($outName)")
        }
    }

    fun convertSelectionToTextAnnotation() {
        val ed = ephemeralState.value.editorState ?: return
        val ids = ed.selectedStrokeIds
        if (ids.isEmpty()) return
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return
        val pts = page.strokes.filter { it.id in ids }.flatMap { it.points }
        if (pts.isEmpty()) return
        val minX = pts.minOf { it.x }.coerceIn(0.05f, 0.8f)
        val minY = pts.minOf { it.y }.coerceIn(0.08f, 0.85f)
        addTextBoxToCurrentPage(
            TextBoxData(
                id = "tb_${UUID.randomUUID().toString().take(8)}",
                x = minX,
                y = minY,
                text = "Converted selection (${ids.size} strokes)",
                colorHex = ed.activeColorHex
            )
        )
        showToast("Created annotation from selection")
    }

    fun magicSelectNearPoint(normX: Float, normY: Float): Boolean {
        val ed = ephemeralState.value.editorState ?: return false
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return false
        val radius = 0.14f
        val nearby = page.strokes.filter { s ->
            (!s.locked || ed.lassoSelectLocked) && s.points.any { pt ->
                val dx = pt.x - normX
                val dy = pt.y - normY
                dx * dx + dy * dy <= radius * radius
            }
        }.map { it.id }.toSet()
        return if (nearby.isNotEmpty()) {
            setLassoSelection(nearby)
            true
        } else {
            false
        }
    }

    fun eraseNearPoint(normX: Float, normY: Float, pushUndo: Boolean = true): Boolean {
        val ed = ephemeralState.value.editorState ?: return false
        val page = ed.note.pages.getOrNull(ed.currentPageIndex) ?: return false
        val radius = 0.016f + ed.eraserSize * 0.008f
        val radiusSq = radius * radius
        val shapeRadiusSq = (radius * 1.8f) * (radius * 1.8f)
        val filter = ed.eraserFilter
        val eraseLocked = ed.eraseLockedObjects

        val remainingStrokes = page.strokes.filterNot { stroke ->
            if (stroke.locked && !eraseLocked) return@filterNot false
            val category = when {
                stroke.isTape -> CanvasObjectFilter.TAPE
                stroke.isHighlighter -> CanvasObjectFilter.HIGHLIGHTER
                stroke.brushType != null -> CanvasObjectFilter.BRUSH
                else -> CanvasObjectFilter.PEN
            }
            if (category !in filter) return@filterNot false
            stroke.points.any { pt ->
                val dx = pt.x - normX
                val dy = pt.y - normY
                (dx * dx + dy * dy) <= radiusSq
            }
        }
        val remainingShapes = if (CanvasObjectFilter.SHAPE in filter) {
            page.shapes.filterNot { shape ->
                if (shape.locked && !eraseLocked) return@filterNot false
                val cx = (shape.startX + shape.endX) / 2f
                val cy = (shape.startY + shape.endY) / 2f
                val dx = cx - normX
                val dy = cy - normY
                (dx * dx + dy * dy) <= shapeRadiusSq
            }
        } else {
            page.shapes
        }
        val erased = remainingStrokes.size != page.strokes.size || remainingShapes.size != page.shapes.size
        if (erased) {
            mutateCurrentPage(pushUndo = pushUndo) { p ->
                p.copy(strokes = remainingStrokes, shapes = remainingShapes)
            }
        }
        return erased
    }

    fun addShapeToCurrentPage(shape: ShapeData) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(shapes = page.shapes + shape)
        }
    }

    fun addTextBoxToCurrentPage(textBox: TextBoxData) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(textBoxes = page.textBoxes + textBox)
        }
    }

    fun deleteTextBox(textBoxId: String) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(textBoxes = page.textBoxes.filterNot { it.id == textBoxId })
        }
    }

    fun addStickyNoteToCurrentPage(sticky: StickyNoteData) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(stickyNotes = page.stickyNotes + sticky)
        }
    }

    fun deleteStickyNote(stickyId: String) {
        mutateCurrentPage(pushUndo = true) { page ->
            page.copy(stickyNotes = page.stickyNotes.filterNot { it.id == stickyId })
        }
    }

    // Stylus Hardware Controls
    fun toggleStylusOnlyMode() {
        viewModelScope.launch {
            var nextValue = false
            repository.updateSettings { current ->
                nextValue = !current.stylusOnlyMode
                current.copy(stylusOnlyMode = nextValue)
            }
            ephemeralState.update { st ->
                val ed = st.editorState ?: return@update st
                if (ed.activeTool == EditorTool.HAND) {
                    val restoreTool = ed.lastDrawingTool.takeIf { it != EditorTool.HAND } ?: EditorTool.PEN
                    st.copy(editorState = ed.copy(activeTool = restoreTool))
                } else {
                    st
                }
            }
            showToast(
                if (nextValue) {
                    "Hand: Scroll & Zoom • Stylus: Write"
                } else {
                    "Hand & Stylus: Write (Palm rejection ON)"
                }
            )
        }
    }

    fun toggleUniversalStylusMode() {
        viewModelScope.launch {
            var nextValue = false
            repository.updateSettings { current ->
                nextValue = !current.universalStylusMode
                current.copy(universalStylusMode = nextValue)
            }
            showToast(
                if (nextValue) {
                    "Universal Fine-Tip Pen detection ON"
                } else {
                    "Native Stylus hardware detection ON"
                }
            )
        }
    }

    fun setStylusPrimaryAction(action: StylusButtonAction) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(stylusPrimaryAction = action) }
            showToast("Primary button: ${action.shortLabel}")
        }
    }

    fun setStylusSecondaryAction(action: StylusButtonAction) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(stylusSecondaryAction = action) }
            showToast("Secondary button: ${action.shortLabel}")
        }
    }

    fun onStylusPrimaryButton() {
        if (ephemeralState.value.editorState == null) return
        executeStylusAction(uiState.value.settings.stylusPrimaryAction, isSecondaryButton = false)
    }

    fun onStylusSecondaryButton() {
        if (ephemeralState.value.editorState == null) return
        val action = uiState.value.settings.stylusSecondaryAction
        if (action == StylusButtonAction.NEXT_PAGE) {
            val now = System.currentTimeMillis()
            if (now - lastSecondaryTapAt <= 320L) {
                secondaryTapJob?.cancel()
                lastSecondaryTapAt = 0L
                previousEditorPage(wrap = true)
            } else {
                lastSecondaryTapAt = now
                secondaryTapJob?.cancel()
                secondaryTapJob = viewModelScope.launch {
                    delay(230L)
                    nextEditorPage(wrap = true)
                }
            }
        } else {
            executeStylusAction(action, isSecondaryButton = true)
        }
    }

    private fun executeStylusAction(action: StylusButtonAction, isSecondaryButton: Boolean) {
        val ed = ephemeralState.value.editorState ?: return
        when (action) {
            StylusButtonAction.CYCLE_TOOLS -> {
                val cycle = listOf(
                    EditorTool.PEN,
                    EditorTool.CREATIVE_BRUSH,
                    EditorTool.HIGHLIGHTER,
                    EditorTool.ERASER,
                    EditorTool.LASSO
                )
                val idx = cycle.indexOf(ed.activeTool)
                val nextTool = cycle[(idx + 1) % cycle.size]
                selectEditorTool(nextTool)
                showToast("Stylus: ${nextTool.label}")
            }
            StylusButtonAction.TOGGLE_PEN_ERASER -> {
                val nextTool = if (ed.activeTool == EditorTool.ERASER) {
                    ed.lastDrawingTool.takeIf { it != EditorTool.ERASER } ?: EditorTool.PEN
                } else {
                    EditorTool.ERASER
                }
                selectEditorTool(nextTool)
                showToast("Stylus: ${nextTool.label}")
            }
            StylusButtonAction.NEXT_PAGE -> nextEditorPage(wrap = true)
            StylusButtonAction.PREV_PAGE -> previousEditorPage(wrap = true)
            StylusButtonAction.UNDO -> {
                undoEditor()
                showToast("Stylus: Undo")
            }
            StylusButtonAction.NONE -> Unit
        }
    }

    fun undoEditor() {
        editorSaveJob?.cancel()
        pendingSaveNote = null
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val prevPages = ed.undoStack.lastOrNull() ?: return@update st
            val updatedNote = ed.note.copy(pages = prevPages, updatedAt = System.currentTimeMillis())
            scheduleEditorSave(updatedNote, immediate = true)
            st.copy(
                editorState = ed.copy(
                    note = updatedNote,
                    currentPageIndex = ed.currentPageIndex.coerceIn(0, (prevPages.size - 1).coerceAtLeast(0)),
                    undoStack = ed.undoStack.dropLast(1),
                    redoStack = ed.redoStack + listOf(ed.note.pages)
                )
            )
        }
    }

    fun redoEditor() {
        editorSaveJob?.cancel()
        pendingSaveNote = null
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val nextPages = ed.redoStack.lastOrNull() ?: return@update st
            val updatedNote = ed.note.copy(pages = nextPages, updatedAt = System.currentTimeMillis())
            scheduleEditorSave(updatedNote, immediate = true)
            st.copy(
                editorState = ed.copy(
                    note = updatedNote,
                    currentPageIndex = ed.currentPageIndex.coerceIn(0, (nextPages.size - 1).coerceAtLeast(0)),
                    undoStack = ed.undoStack + listOf(ed.note.pages),
                    redoStack = ed.redoStack.dropLast(1)
                )
            )
        }
    }

    private fun scheduleEditorSave(note: NoteModel, immediate: Boolean = false) {
        pendingSaveNote = note
        editorSaveJob?.cancel()
        editorSaveJob = viewModelScope.launch {
            if (!immediate) delay(450L)
            val snapshot = pendingSaveNote ?: note
            repository.saveNote(snapshot)
            if (pendingSaveNote == snapshot) {
                pendingSaveNote = null
            }
        }
    }

    private fun flushPendingEditorSave() {
        editorSaveJob?.cancel()
        val pending = pendingSaveNote ?: return
        pendingSaveNote = null
        viewModelScope.launch(NonCancellable) {
            repository.saveNote(pending)
        }
    }

    private fun mutateCurrentPage(pushUndo: Boolean, transform: (NotePage) -> NotePage) {
        mutateEditorNote(pushUndo = pushUndo) { note ->
            val idx = ephemeralState.value.editorState?.currentPageIndex ?: 0
            val updatedPages = note.pages.mapIndexed { i, p ->
                if (i == idx) transform(p) else p
            }
            note.copy(pages = updatedPages)
        }
    }

    private fun mutateEditorNote(pushUndo: Boolean, transform: (NoteModel) -> NoteModel) {
        ephemeralState.update { st ->
            val ed = st.editorState ?: return@update st
            val newNote = transform(ed.note).copy(updatedAt = System.currentTimeMillis())
            val newUndo = if (pushUndo) (ed.undoStack + listOf(ed.note.pages)).takeLast(25) else ed.undoStack
            val newRedo = if (pushUndo) emptyList() else ed.redoStack
            scheduleEditorSave(newNote, immediate = false)
            st.copy(
                editorState = ed.copy(
                    note = newNote,
                    undoStack = newUndo,
                    redoStack = newRedo
                )
            )
        }
    }

    // Cards Actions
    fun toggleCardSidebar() {
        ephemeralState.update { it.copy(isCardSidebarOpen = !it.isCardSidebarOpen) }
    }

    fun selectTagFilter(tag: String) {
        ephemeralState.update { it.copy(selectedTagFilter = tag) }
    }

    fun selectColorFilter(color: CardColorLabel) {
        ephemeralState.update { it.copy(selectedColorFilter = color) }
    }

    fun updateCardSearchQuery(query: String) {
        ephemeralState.update { it.copy(cardSearchQuery = query) }
    }

    fun addNewTag(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addTag(name)
            showToast("Tag added")
        }
    }

    fun showCreateCardModal(show: Boolean, editing: StudyCardEntity? = null) {
        ephemeralState.update {
            it.copy(showCreateCardModal = show, editingCard = editing)
        }
    }

    fun saveCard(front: String, back: String, tag: String, color: CardColorLabel) {
        if (front.isBlank() || back.isBlank()) return
        val existing = ephemeralState.value.editingCard
        viewModelScope.launch {
            if (existing != null) {
                repository.updateCard(
                    existing.copy(
                        front = front.trim(),
                        back = back.trim(),
                        tag = tag.ifBlank { "#No tag" },
                        colorLabel = color.name
                    )
                )
                showToast("Study card updated")
            } else {
                repository.createCard(front, back, tag, color)
                showToast("Study card created")
            }
            ephemeralState.update { it.copy(showCreateCardModal = false, editingCard = null) }
        }
    }

    fun deleteCard(cardId: String) {
        viewModelScope.launch {
            repository.deleteCard(cardId)
            showToast("Card deleted")
        }
    }

    fun openStudyDeck(cards: List<StudyCardEntity>, startIndex: Int = 0) {
        if (cards.isEmpty()) {
            showToast("No cards match the current filter")
            return
        }
        ephemeralState.update {
            it.copy(
                studyDeckCards = cards,
                studyInitialIndex = startIndex.coerceIn(0, cards.lastIndex)
            )
        }
    }

    fun closeStudyDeck() {
        ephemeralState.update { it.copy(studyDeckCards = null) }
    }

    // Store Actions
    fun selectStoreCategory(category: StoreCategory) {
        ephemeralState.update { it.copy(selectedStoreCategory = category) }
    }

    fun previewTemplate(item: StoreTemplateItem?) {
        ephemeralState.update { it.copy(previewStoreItem = item) }
    }

    fun useStoreTemplate(item: StoreTemplateItem) {
        ephemeralState.update { it.copy(previewStoreItem = null) }
        createAndOpenNote(
            title = item.defaultTitle,
            template = item.paperTemplate,
            coverDrawableKey = item.coverDrawableKey,
            coverColorHex = item.accentColorHex,
            label = item.category.label,
            starterText = item.starterText
        )
    }

    // Settings, Theme & VIP Actions
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(themeMode = mode) }
            showToast("Theme: ${mode.label}")
        }
    }

    fun showSettingsModal(show: Boolean) {
        ephemeralState.update { it.copy(showSettingsModal = show) }
    }

    fun showVipModal(show: Boolean) {
        ephemeralState.update { it.copy(showVipModal = show) }
    }

    fun toggleVip() {
        viewModelScope.launch {
            var nowVip = false
            repository.updateSettings {
                nowVip = !it.isVip
                it.copy(isVip = nowVip)
            }
            ephemeralState.update { it.copy(showVipModal = false) }
            showToast(if (nowVip) "Kilonotes Pro activated" else "Switched to Standard plan")
        }
    }

    fun toggleAutoBackup(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(autoBackupEnabled = enabled) }
            showToast(if (enabled) "Auto backup enabled" else "Auto backup paused")
        }
    }

    fun selectCloudProvider(provider: CloudProvider) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(cloudProvider = provider) }
            showToast("Backup linked to ${provider.displayName}")
        }
    }

    fun toggleImageOptimization(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(imageOptimizationEnabled = enabled) }
            showToast(if (enabled) "Image optimization enabled" else "Original resolution enabled")
        }
    }

    fun runManualBackup(selectedCount: Int) {
        viewModelScope.launch {
            for (step in listOf(0.2f, 0.45f, 0.72f, 0.92f, 1.0f)) {
                ephemeralState.update { it.copy(backupProgress = step) }
                delay(220)
            }
            repository.updateSettings {
                it.copy(
                    lastBackupAt = System.currentTimeMillis(),
                    backupUsedMb = (it.backupUsedMb + selectedCount * 1.4f).coerceAtMost(it.backupTotalMb)
                )
            }
            ephemeralState.update { it.copy(backupProgress = null) }
            showToast("Backup completed ($selectedCount notes synced)")
        }
    }

    fun resetAccountData() {
        viewModelScope.launch {
            repository.resetAllData()
            ephemeralState.update { it.copy(showSettingsModal = false, selectedFolderId = null) }
            showToast("Workspace reset to default samples")
        }
    }
}
