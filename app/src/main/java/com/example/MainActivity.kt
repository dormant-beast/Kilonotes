package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MainTab
import com.example.data.ThemeMode
import com.example.ui.KilonotesUiState
import com.example.ui.KilonotesViewModel
import com.example.ui.cards.CardsTabScreen
import com.example.ui.cards.CreateOrEditCardModal
import com.example.ui.cards.FlipCardStudyModal
import com.example.ui.components.FrostedBottomNavBar
import com.example.ui.components.KilonotesEasing
import com.example.ui.components.KilonotesToast
import com.example.ui.editor.NoteEditorScreen
import com.example.ui.editor.TouchInputTracker
import com.example.ui.notes.CreateOptionModal
import com.example.ui.notes.ExportModal
import com.example.ui.notes.MoveNotesDialog
import com.example.ui.notes.MultiSelectActionBar
import com.example.ui.notes.NewFolderDialog
import com.example.ui.notes.NotesTabScreen
import com.example.ui.notes.RenameNoteDialog
import com.example.ui.notes.VipModal
import com.example.ui.settings.SettingsModal
import com.example.ui.store.StorePreviewModal
import com.example.ui.store.StoreTabScreen
import com.example.ui.theme.KilonotesTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface StylusHardwareSignal {
    data object PrimaryButtonPressed : StylusHardwareSignal
    data object SecondaryButtonPressed : StylusHardwareSignal
    data object PreviousPageKey : StylusHardwareSignal
    data object NextPageKey : StylusHardwareSignal
}

class MainActivity : ComponentActivity() {
    private val _stylusSignals = MutableSharedFlow<StylusHardwareSignal>(extraBufferCapacity = 16)
    val stylusSignals = _stylusSignals.asSharedFlow()
    var lastStylusSignalLabel by mutableStateOf<String?>(null)
        private set

    private var prevStylusButtonMask: Int = 0
    private var activeEditorOpen: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: KilonotesViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = when (state.settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            val effectiveDarkBars = isDark || state.editorState != null
            LaunchedEffect(effectiveDarkBars) {
                enableEdgeToEdge(
                    statusBarStyle = if (effectiveDarkBars) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (effectiveDarkBars) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }
            KilonotesTheme(darkTheme = isDark) {
                KilonotesApp(
                    state = state,
                    viewModel = viewModel,
                    stylusSignals = stylusSignals,
                    lastStylusHardwareEvent = lastStylusSignalLabel,
                    onEditorOpenStateChange = { activeEditorOpen = it }
                )
            }
        }
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        TouchInputTracker.onRawGenericMotionEvent(ev)
        handleStylusMotionButtons(ev)
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        TouchInputTracker.onRawTouchEvent(ev)
        handleStylusMotionButtons(ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (activeEditorOpen && event != null && event.repeatCount == 0) {
            val isPrimaryKey = Build.VERSION.SDK_INT >= 34 && keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_PRIMARY
            val isSecondaryKey = Build.VERSION.SDK_INT >= 34 && keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_SECONDARY
            val isTertiaryKey = Build.VERSION.SDK_INT >= 34 && keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_TERTIARY
            val isTailKey = Build.VERSION.SDK_INT >= 34 && keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_TAIL

            when {
                isPrimaryKey -> {
                    lastStylusSignalLabel = "Detected: Stylus Primary Key"
                    _stylusSignals.tryEmit(StylusHardwareSignal.PrimaryButtonPressed)
                    return true
                }
                isSecondaryKey || isTertiaryKey -> {
                    lastStylusSignalLabel = "Detected: Stylus Secondary Key"
                    _stylusSignals.tryEmit(StylusHardwareSignal.SecondaryButtonPressed)
                    return true
                }
                isTailKey -> {
                    lastStylusSignalLabel = "Detected: Stylus Tail / Eraser Key"
                    _stylusSignals.tryEmit(StylusHardwareSignal.PrimaryButtonPressed)
                    return true
                }
                keyCode == KeyEvent.KEYCODE_PAGE_DOWN -> {
                    lastStylusSignalLabel = "Detected: Pen Page Down"
                    _stylusSignals.tryEmit(StylusHardwareSignal.NextPageKey)
                    return true
                }
                keyCode == KeyEvent.KEYCODE_PAGE_UP -> {
                    lastStylusSignalLabel = "Detected: Pen Page Up"
                    _stylusSignals.tryEmit(StylusHardwareSignal.PreviousPageKey)
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun handleStylusMotionButtons(ev: MotionEvent) {
        val toolType = if (ev.pointerCount > 0) ev.getToolType(0) else MotionEvent.TOOL_TYPE_UNKNOWN
        val isStylusEvent = toolType == MotionEvent.TOOL_TYPE_STYLUS ||
            toolType == MotionEvent.TOOL_TYPE_ERASER ||
            ev.isFromSource(InputDevice.SOURCE_STYLUS)

        if (!isStylusEvent) return

        val buttons = ev.buttonState
        val primaryBit = MotionEvent.BUTTON_STYLUS_PRIMARY or MotionEvent.BUTTON_SECONDARY
        val secondaryBit = MotionEvent.BUTTON_STYLUS_SECONDARY or MotionEvent.BUTTON_TERTIARY

        val newlyPressedPrimary = (buttons and primaryBit) != 0 && (prevStylusButtonMask and primaryBit) == 0
        val newlyPressedSecondary = (buttons and secondaryBit) != 0 && (prevStylusButtonMask and secondaryBit) == 0

        if (newlyPressedPrimary) {
            lastStylusSignalLabel = "Detected: Stylus Primary Button"
            _stylusSignals.tryEmit(StylusHardwareSignal.PrimaryButtonPressed)
        } else if (newlyPressedSecondary) {
            lastStylusSignalLabel = "Detected: Stylus Secondary Button"
            _stylusSignals.tryEmit(StylusHardwareSignal.SecondaryButtonPressed)
        }

        prevStylusButtonMask = if (
            ev.actionMasked == MotionEvent.ACTION_UP ||
            ev.actionMasked == MotionEvent.ACTION_CANCEL ||
            ev.actionMasked == MotionEvent.ACTION_HOVER_EXIT
        ) {
            0
        } else {
            buttons
        }
    }
}

@Composable
fun KilonotesApp(
    state: KilonotesUiState,
    viewModel: KilonotesViewModel,
    stylusSignals: kotlinx.coroutines.flow.SharedFlow<StylusHardwareSignal>? = null,
    lastStylusHardwareEvent: String? = null,
    onEditorOpenStateChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current

    LaunchedEffect(state.editorState != null) {
        onEditorOpenStateChange(state.editorState != null)
    }

    LaunchedEffect(stylusSignals) {
        stylusSignals?.collect { signal ->
            when (signal) {
                StylusHardwareSignal.PrimaryButtonPressed -> viewModel.onStylusPrimaryButton()
                StylusHardwareSignal.SecondaryButtonPressed -> viewModel.onStylusSecondaryButton()
                StylusHardwareSignal.NextPageKey -> viewModel.nextEditorPage(wrap = true)
                StylusHardwareSignal.PreviousPageKey -> viewModel.previousEditorPage(wrap = true)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importDocumentFromUri(uri)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Tabbed Workspace
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = state.currentTab,
                transitionSpec = {
                    (fadeIn(tween(260, easing = KilonotesEasing)) +
                        slideInVertically(tween(260, easing = KilonotesEasing)) { 24 }) togetherWith
                        fadeOut(tween(180))
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.NOTE -> {
                        NotesTabScreen(
                            state = state,
                            onToggleSidebar = viewModel::toggleSidebar,
                            onSelectFolder = viewModel::selectFolder,
                            onToggleFolderExpand = viewModel::toggleFolderExpanded,
                            onNewFolderClick = { viewModel.showNewFolderDialog(true) },
                            onVipClick = { viewModel.showVipModal(true) },
                            onToggleSearch = viewModel::toggleSearch,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onImportClick = {
                                importLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                            },
                            onSelectSort = viewModel::setSortOption,
                            onToggleSortDirection = viewModel::toggleSortDirection,
                            onToggleMultiSelect = viewModel::toggleMultiSelectMode,
                            onOpenSettings = { viewModel.showSettingsModal(true) },
                            onCreateClick = { viewModel.showCreateModal(true) },
                            onOpenNote = viewModel::openNote,
                            onToggleNoteSelection = viewModel::toggleNoteSelection,
                            onRenameNote = { viewModel.startRenameNote(it) },
                            onDuplicateNote = viewModel::duplicateNote,
                            onExportNote = { viewModel.startExport(listOf(it)) },
                            onMoveNote = { viewModel.startMoveNotes(listOf(it.id)) },
                            onDeleteNote = { viewModel.deleteNote(it.id) },
                            onSetSidebarOpen = viewModel::setSidebarOpen
                        )
                    }
                    MainTab.CARD -> {
                        CardsTabScreen(
                            state = state,
                            onToggleCardSidebar = viewModel::toggleCardSidebar,
                            onSelectTagFilter = viewModel::selectTagFilter,
                            onSelectColorFilter = viewModel::selectColorFilter,
                            onSearchQueryChange = viewModel::updateCardSearchQuery,
                            onAddTag = viewModel::addNewTag,
                            onOpenStudyDeck = viewModel::openStudyDeck,
                            onCreateCardClick = { viewModel.showCreateCardModal(true) },
                            onEditCardClick = { viewModel.showCreateCardModal(true, it) },
                            onDeleteCardClick = { viewModel.deleteCard(it.id) }
                        )
                    }
                    MainTab.STORE -> {
                        StoreTabScreen(
                            selectedCategory = state.selectedStoreCategory,
                            onSelectCategory = viewModel::selectStoreCategory,
                            onPreviewItem = viewModel::previewTemplate,
                            onUseTemplate = viewModel::useStoreTemplate
                        )
                    }
                }
            }

            // Persistent Bottom Bar (swaps smoothly with Multi-Select Bar)
            AnimatedVisibility(
                visible = !state.isMultiSelectMode,
                enter = slideInVertically(tween(240, easing = KilonotesEasing)) { it } + fadeIn(),
                exit = slideOutVertically(tween(200, easing = KilonotesEasing)) { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FrostedBottomNavBar(
                    currentTab = state.currentTab,
                    onSelectTab = viewModel::selectTab
                )
            }

            MultiSelectActionBar(
                visible = state.isMultiSelectMode,
                selectedCount = state.selectedNoteIds.size,
                onMerge = viewModel::mergeSelectedNotes,
                onExport = {
                    val selected = state.allNotes.filter { it.id in state.selectedNoteIds }
                    if (selected.isNotEmpty()) viewModel.startExport(selected)
                },
                onCopy = viewModel::duplicateSelectedNotes,
                onMove = {
                    val ids = state.selectedNoteIds.toList()
                    if (ids.isNotEmpty()) viewModel.startMoveNotes(ids)
                },
                onDelete = viewModel::deleteSelectedNotes,
                onCancel = viewModel::exitMultiSelect,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Full-Screen Note Editor Overlay
        AnimatedVisibility(
            visible = state.editorState != null,
            enter = fadeIn(tween(250, easing = KilonotesEasing)) +
                slideInVertically(tween(280, easing = KilonotesEasing)) { it / 6 },
            exit = fadeOut(tween(200)) +
                slideOutVertically(tween(240, easing = KilonotesEasing)) { it / 6 }
        ) {
            state.editorState?.let { editor ->
                NoteEditorScreen(
                    editorState = editor,
                    settings = state.settings,
                    hasClipboardContent = state.clipboardStrokes.isNotEmpty(),
                    librarySnippets = state.librarySnippets,
                    lastStylusHardwareEvent = lastStylusHardwareEvent,
                    onBack = viewModel::closeEditor,
                    onTitleChange = viewModel::updateEditorTitle,
                    onUndo = viewModel::undoEditor,
                    onRedo = viewModel::redoEditor,
                    onSelectTool = viewModel::selectEditorTool,
                    onSelectPenStyle = viewModel::selectPenStyle,
                    onSelectCreativeBrushType = viewModel::selectCreativeBrushType,
                    onCycleLinePattern = viewModel::cycleLinePattern,
                    onToggleHoldShape = viewModel::toggleHoldToDrawShape,
                    onToggleScribbleErase = viewModel::toggleScribbleToErase,
                    onToggleCircleLasso = viewModel::toggleCircleToLasso,
                    onPressureChange = viewModel::setPressureSensitivity,
                    onStabilizationChange = viewModel::setStabilization,
                    onToggleRuler = viewModel::toggleRuler,
                    onSelectShape = viewModel::selectEditorShape,
                    onSelectColor = viewModel::selectEditorColor,
                    onThicknessChange = viewModel::setStrokeThickness,
                    onSelectPage = viewModel::selectEditorPage,
                    onAddPage = viewModel::addEditorPage,
                    onApplyTemplateConfig = viewModel::applyTemplateConfig,
                    onToggleViewOnlyMode = viewModel::toggleViewOnlyMode,
                    onSetHorizontalScroll = viewModel::setHorizontalScroll,
                    onShareNote = {
                        val shareSummary = buildString {
                            append(editor.note.title)
                            append(" (")
                            append(editor.note.pages.size)
                            append(" pages)")
                            val previewText = editor.note.pages
                                .firstOrNull { it.textContent.isNotBlank() }
                                ?.textContent
                                ?.trim()
                            if (!previewText.isNullOrEmpty()) {
                                append("\n\n")
                                append(previewText.take(400))
                            }
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, editor.note.title)
                            putExtra(Intent.EXTRA_TEXT, shareSummary)
                        }
                        try {
                            context.startActivity(
                                Intent.createChooser(sendIntent, "Share ${editor.note.title}")
                            )
                        } catch (_: Exception) {
                            viewModel.showToast("No share target available")
                        }
                    },
                    onOpenExportNote = { viewModel.startExport(listOf(editor.note)) },
                    onMoveNote = { viewModel.startMoveNotes(listOf(editor.note.id)) },
                    onCopyNote = viewModel::duplicateCurrentEditorNote,
                    onOpenAppSettings = { viewModel.showSettingsModal(true) },
                    onBodyTextChange = viewModel::updateCurrentPageText,
                    onAddStroke = viewModel::addStrokeToCurrentPage,
                    onAddShape = viewModel::addShapeToCurrentPage,
                    onAddTextBox = viewModel::addTextBoxToCurrentPage,
                    onDeleteTextBox = viewModel::deleteTextBox,
                    onAddStickyNote = viewModel::addStickyNoteToCurrentPage,
                    onDeleteStickyNote = viewModel::deleteStickyNote,
                    onEraseAt = viewModel::eraseNearPoint,
                    onEraseStrokesByIds = viewModel::eraseStrokesByIds,
                    onSetLassoSelection = viewModel::setLassoSelection,
                    onDeleteLassoSelection = viewModel::deleteLassoSelectedStrokes,
                    onRecolorLassoSelection = viewModel::recolorLassoSelectedStrokes,
                    onPreviewThicknessSelection = { viewModel.rethicknessLassoSelectedStrokes(it, pushUndo = false) },
                    onCommitThicknessSelection = { viewModel.rethicknessLassoSelectedStrokes(it, pushUndo = true) },
                    onCycleLassoLinePattern = viewModel::cycleLassoSelectedLinePattern,
                    onInsertLibrarySnippet = viewModel::pasteLibrarySnippet,
                    onTransformLassoSelection = viewModel::transformLassoSelectedStrokes,
                    onResetLassoRotation = viewModel::resetLassoRotation,
                    onDuplicateLassoInPlace = viewModel::duplicateLassoSelectionInPlace,
                    onConvertLassoToAnnotation = viewModel::convertSelectionToTextAnnotation,
                    onFlipLassoSelection = viewModel::flipLassoSelection,
                    onReorderLassoSelection = viewModel::reorderLassoSelection,
                    onToggleGroupLassoSelection = viewModel::toggleGroupLassoSelection,
                    onAddLassoToLibrary = viewModel::addLassoSelectionToLibrary,
                    onSaveLassoScreenshot = viewModel::saveLassoSelectionScreenshot,
                    onCopyLassoSelection = viewModel::copyLassoSelection,
                    onCutLassoSelection = viewModel::cutLassoSelection,
                    onToggleLassoKeepAspectRatio = viewModel::toggleLassoKeepAspectRatio,
                    onPasteClipboardAt = viewModel::pasteClipboardAt,
                    onMagicSelectAt = viewModel::magicSelectNearPoint,
                    onToggleLockSelectedStrokes = viewModel::toggleLockSelectedStrokes,
                    onSetEraserSize = viewModel::setEraserSize,
                    onToggleEraseEntireObject = viewModel::toggleEraseEntireObject,
                    onToggleEraseLockedObjects = viewModel::toggleEraseLockedObjects,
                    onToggleEraserAutoDeselect = viewModel::toggleEraserAutoDeselect,
                    onToggleEraserFilter = viewModel::toggleEraserFilter,
                    onClearCurrentPage = viewModel::clearCurrentPage,
                    onSetTapeColor = viewModel::setTapeColor,
                    onSetTapeThickness = viewModel::setTapeThickness,
                    onCycleTapeStraightLine = viewModel::cycleTapeStraightLine,
                    onToggleTapePattern = viewModel::toggleTapePattern,
                    onToggleTapeRevealAll = viewModel::toggleTapeRevealAll,
                    onSetLassoMode = viewModel::setLassoMode,
                    onToggleLassoSelectLocked = viewModel::toggleLassoSelectLocked,
                    onToggleLassoScreenshot = viewModel::toggleLassoScreenshot,
                    onToggleLassoFullSelection = viewModel::toggleLassoFullSelection,
                    onToggleLassoFilter = viewModel::toggleLassoFilter,
                    onSetShapeLinePattern = viewModel::setShapeLinePattern,
                    onSetShapeBorderWidth = viewModel::setShapeBorderWidth,
                    onSetShapeCornerRadius = viewModel::setShapeCornerRadius,
                    onSetShapeBorderColor = viewModel::setShapeBorderColor,
                    onSetShapeBorderOpacity = viewModel::setShapeBorderOpacity,
                    onSetShapeFillColor = viewModel::setShapeFillColor,
                    onSetShapeFillOpacity = viewModel::setShapeFillOpacity,
                    onToggleStylusOnly = viewModel::toggleStylusOnlyMode,
                    onToggleUniversalStylus = viewModel::toggleUniversalStylusMode,
                    onSelectPrimaryStylusAction = viewModel::setStylusPrimaryAction,
                    onSelectSecondaryStylusAction = viewModel::setStylusSecondaryAction,
                    onTestPrimaryStylusButton = viewModel::onStylusPrimaryButton,
                    onTestSecondaryStylusButton = viewModel::onStylusSecondaryButton
                )
            }
        }

        // Modals
        if (state.showCreateModal) {
            CreateOptionModal(
                onDismiss = { viewModel.showCreateModal(false) },
                onCreateNote = { title, tpl ->
                    viewModel.createAndOpenNote(title = title, template = tpl)
                },
                onCreateFolderClick = {
                    viewModel.showCreateModal(false)
                    viewModel.showNewFolderDialog(true)
                }
            )
        }

        if (state.showNewFolderDialog) {
            NewFolderDialog(
                onDismiss = { viewModel.showNewFolderDialog(false) },
                onConfirm = viewModel::createFolder
            )
        }

        state.renamingNote?.let { note ->
            RenameNoteDialog(
                note = note,
                onDismiss = { viewModel.startRenameNote(null) },
                onConfirm = { newTitle -> viewModel.confirmRenameNote(note.id, newTitle) }
            )
        }

        state.movingNoteIds?.let {
            MoveNotesDialog(
                folders = state.folders,
                onDismiss = { viewModel.startMoveNotes(null) },
                onSelectFolder = viewModel::confirmMoveNotes
            )
        }

        state.exportingNotes?.let { notes ->
            ExportModal(
                notes = notes,
                exportProgress = state.exportProgress,
                onDismiss = { viewModel.startExport(null) },
                onExport = viewModel::executeExport
            )
        }

        if (state.showVipModal) {
            VipModal(
                isVip = state.settings.isVip,
                onDismiss = { viewModel.showVipModal(false) },
                onToggleVip = viewModel::toggleVip
            )
        }

        if (state.showCreateCardModal) {
            CreateOrEditCardModal(
                existing = state.editingCard,
                tags = state.tags,
                onDismiss = { viewModel.showCreateCardModal(false) },
                onSave = viewModel::saveCard
            )
        }

        state.studyDeckCards?.let { deck ->
            FlipCardStudyModal(
                cards = deck,
                initialIndex = state.studyInitialIndex,
                onDismiss = viewModel::closeStudyDeck
            )
        }

        state.previewStoreItem?.let { item ->
            StorePreviewModal(
                item = item,
                onDismiss = { viewModel.previewTemplate(null) },
                onUseTemplate = { viewModel.useStoreTemplate(item) }
            )
        }

        if (state.showSettingsModal) {
            SettingsModal(
                state = state,
                onDismiss = { viewModel.showSettingsModal(false) },
                onSelectThemeMode = viewModel::setThemeMode,
                onToggleAutoBackup = viewModel::toggleAutoBackup,
                onSelectCloudProvider = viewModel::selectCloudProvider,
                onToggleImageOptimization = viewModel::toggleImageOptimization,
                onRunManualBackup = viewModel::runManualBackup,
                onMergeShortcut = {
                    viewModel.selectTab(MainTab.NOTE)
                    viewModel.toggleMultiSelectMode()
                },
                onShowToast = viewModel::showToast,
                onResetAccountData = viewModel::resetAccountData
            )
        }

        // Bottom-Center Toast Pill
        KilonotesToast(
            message = state.toastMessage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 82.dp)
        )
    }
}
