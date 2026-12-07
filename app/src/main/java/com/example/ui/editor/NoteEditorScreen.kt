package com.example.ui.editor

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AppSettings
import com.example.data.CanvasObjectFilter
import com.example.data.CreativeBrushType
import com.example.data.EditorTool
import com.example.data.LassoMode
import com.example.data.LinePattern
import com.example.data.NotePage
import com.example.data.PaperTemplate
import com.example.data.PaperTone
import com.example.data.PenStyle
import com.example.data.PointData
import com.example.data.ShapeData
import com.example.data.ShapeType
import com.example.data.StickyNoteData
import com.example.data.StraightLineMode
import com.example.data.StrokeData
import com.example.data.StylusButtonAction
import com.example.data.TextBoxData
import com.example.ui.EditorState
import com.example.ui.components.drawPageVectors
import com.example.ui.components.drawPaperTemplate
import com.example.ui.components.drawShapeVector
import com.example.ui.components.drawStyledStroke
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmGoldTint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NoteEditorScreen(
    editorState: EditorState,
    settings: AppSettings,
    hasClipboardContent: Boolean,
    librarySnippets: List<List<StrokeData>>,
    lastStylusHardwareEvent: String?,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSelectTool: (EditorTool) -> Unit,
    onSelectPenStyle: (PenStyle) -> Unit,
    onSelectCreativeBrushType: (CreativeBrushType) -> Unit,
    onCycleLinePattern: () -> Unit,
    onToggleHoldShape: (Boolean) -> Unit,
    onToggleScribbleErase: (Boolean) -> Unit,
    onToggleCircleLasso: (Boolean) -> Unit,
    onPressureChange: (Int) -> Unit,
    onStabilizationChange: (Int) -> Unit,
    onToggleRuler: () -> Unit,
    onSelectShape: (ShapeType) -> Unit,
    onSelectColor: (Long) -> Unit,
    onThicknessChange: (Float) -> Unit,
    onSelectPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onApplyTemplateConfig: (PaperTemplate, PaperTone, Int, Int, Int, Int, Boolean, Boolean) -> Unit,
    onToggleViewOnlyMode: () -> Unit,
    onSetHorizontalScroll: (Boolean) -> Unit,
    onShareNote: () -> Unit,
    onOpenExportNote: () -> Unit,
    onMoveNote: () -> Unit,
    onCopyNote: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onBodyTextChange: (String) -> Unit,
    onAddStroke: (StrokeData) -> Unit,
    onAddShape: (ShapeData) -> Unit,
    onAddTextBox: (TextBoxData) -> Unit,
    onDeleteTextBox: (String) -> Unit,
    onAddStickyNote: (StickyNoteData) -> Unit,
    onDeleteStickyNote: (String) -> Unit,
    onEraseAt: (Float, Float, Boolean) -> Boolean,
    onEraseStrokesByIds: (Set<String>) -> Unit,
    onSetLassoSelection: (Set<String>) -> Unit,
    onDeleteLassoSelection: () -> Unit,
    onRecolorLassoSelection: (Long) -> Unit,
    onPreviewThicknessSelection: (Float) -> Unit,
    onCommitThicknessSelection: (Float) -> Unit,
    onCycleLassoLinePattern: () -> Unit,
    onInsertLibrarySnippet: (Int) -> Unit,
    onTransformLassoSelection: (Float, Float, Float, Float, Float, Float, Float, Float) -> Unit,
    onResetLassoRotation: () -> Unit,
    onDuplicateLassoInPlace: () -> Unit,
    onConvertLassoToAnnotation: () -> Unit,
    onFlipLassoSelection: (Boolean) -> Unit,
    onReorderLassoSelection: (Boolean) -> Unit,
    onToggleGroupLassoSelection: () -> Unit,
    onAddLassoToLibrary: () -> Unit,
    onSaveLassoScreenshot: () -> Unit,
    onCopyLassoSelection: () -> Unit,
    onCutLassoSelection: () -> Unit,
    onToggleLassoKeepAspectRatio: () -> Unit,
    onPasteClipboardAt: (Float, Float) -> Unit,
    onMagicSelectAt: (Float, Float) -> Boolean,
    onToggleLockSelectedStrokes: () -> Unit,
    onSetEraserSize: (Int) -> Unit,
    onToggleEraseEntireObject: (Boolean) -> Unit,
    onToggleEraseLockedObjects: (Boolean) -> Unit,
    onToggleEraserAutoDeselect: (Boolean) -> Unit,
    onToggleEraserFilter: (CanvasObjectFilter) -> Unit,
    onClearCurrentPage: () -> Unit,
    onSetTapeColor: (Long) -> Unit,
    onSetTapeThickness: (Float) -> Unit,
    onCycleTapeStraightLine: () -> Unit,
    onToggleTapePattern: (Boolean) -> Unit,
    onToggleTapeRevealAll: () -> Unit,
    onSetLassoMode: (LassoMode) -> Unit,
    onToggleLassoSelectLocked: (Boolean) -> Unit,
    onToggleLassoScreenshot: (Boolean) -> Unit,
    onToggleLassoFullSelection: (Boolean) -> Unit,
    onToggleLassoFilter: (CanvasObjectFilter) -> Unit,
    onSetShapeLinePattern: (LinePattern) -> Unit,
    onSetShapeBorderWidth: (Float) -> Unit,
    onSetShapeCornerRadius: (Float) -> Unit,
    onSetShapeBorderColor: (Long) -> Unit,
    onSetShapeBorderOpacity: (Float) -> Unit,
    onSetShapeFillColor: (Long) -> Unit,
    onSetShapeFillOpacity: (Float) -> Unit,
    onToggleStylusOnly: () -> Unit,
    onToggleUniversalStylus: () -> Unit,
    onSelectPrimaryStylusAction: (StylusButtonAction) -> Unit,
    onSelectSecondaryStylusAction: (StylusButtonAction) -> Unit,
    onTestPrimaryStylusButton: () -> Unit,
    onTestSecondaryStylusButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val note = editorState.note
    val currentPage = note.pages.getOrElse(editorState.currentPageIndex) {
        note.pages.firstOrNull() ?: NotePage(id = "fallback")
    }

    var isToolboxExpanded by remember { mutableStateOf(true) }
    var showPenPopover by remember { mutableStateOf(false) }
    var showBrushPopover by remember { mutableStateOf(false) }
    var showEraserPopover by remember { mutableStateOf(false) }
    var showTapePopover by remember { mutableStateOf(false) }
    var showLassoPopover by remember { mutableStateOf(false) }
    var showShapePopover by remember { mutableStateOf(false) }
    var showStylusConfig by remember { mutableStateOf(false) }
    var showPageGridDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showRichTemplateModal by remember { mutableStateOf(false) }
    var showMoreMenuModal by remember { mutableStateOf(false) }
    var showMagicSelectionDialog by remember { mutableStateOf(false) }
    var showScrollLayoutDialog by remember { mutableStateOf(false) }
    var showSearchNoteDialog by remember { mutableStateOf(false) }
    var showCreateLinkDialog by remember { mutableStateOf(false) }
    var showLibraryDialog by remember { mutableStateOf(false) }

    var pendingTextBoxPos by remember { mutableStateOf<PointData?>(null) }
    var pendingStickyPos by remember { mutableStateOf<PointData?>(null) }
    var isEditingBodyText by remember { mutableStateOf(false) }

    var lassoPreviewTransform by remember(editorState.selectedStrokeIds) {
        mutableStateOf<LassoPreviewTransform?>(null)
    }
    var longPressScreenPos by remember { mutableStateOf<Offset?>(null) }
    var longPressNormPos by remember { mutableStateOf<PointData?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // Pinch-to-zoom & pan state
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize(1, 1)) }
    var sheetSize by remember { mutableStateOf(IntSize(1, 1)) }
    var canvasWindowOffset by remember { mutableStateOf(Offset.Zero) }
    val densityPx = LocalDensity.current.density

    val activeStrokePoints = remember { mutableStateListOf<PointData>() }
    val laserPoints = remember { mutableStateListOf<PointData>() }
    val lassoPoints = remember { mutableStateListOf<PointData>() }
    var shapeStart by remember { mutableStateOf<PointData?>(null) }
    var shapeEnd by remember { mutableStateOf<PointData?>(null) }
    var rulerYNorm by remember { mutableFloatStateOf(0.55f) }
    var holdShapeTriggered by remember { mutableStateOf(false) }

    val latestEditorState by rememberUpdatedState(editorState)
    val latestPage by rememberUpdatedState(currentPage)
    val latestStylusOnly by rememberUpdatedState(settings.stylusOnlyMode)
    val latestUniversalStylus by rememberUpdatedState(settings.universalStylusMode)

    LaunchedEffect(editorState.isViewOnlyMode) {
        if (editorState.isViewOnlyMode) {
            longPressScreenPos = null
            longPressNormPos = null
        }
    }

    // Fade laser trail
    LaunchedEffect(laserPoints.size) {
        if (laserPoints.isNotEmpty()) {
            delay(1300)
            laserPoints.clear()
        }
    }

    val backdropColor = when (currentPage.paperTone) {
        PaperTone.DARK -> Color(0xFF000000)
        PaperTone.CHARCOAL -> Color(0xFF14171D)
        PaperTone.WHITE, PaperTone.SLATE_TINT -> Color(0xFF1E222A)
        PaperTone.CREAM, PaperTone.KRAFT -> Color(0xFF23201B)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backdropColor)
    ) {
        // Edge-to-Edge Full-Screen Writing Viewport (Finger Pinch-to-Zoom + Pan + Stylus Drawing)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewportSize = it }
                .onGloballyPositioned { canvasWindowOffset = it.positionInWindow() }
                .pointerInput(currentPage.id) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val vpW = viewportSize.width.toFloat().coerceAtLeast(1f)
                        val vpH = viewportSize.height.toFloat().coerceAtLeast(1f)
                        val shW = sheetSize.width.toFloat().coerceAtLeast(1f)
                        val shH = sheetSize.height.toFloat().coerceAtLeast(1f)
                        val baseTopLeft = Offset((vpW - shW) / 2f, (vpH - shH) / 2f)

                        fun toPoint(pos: Offset, pressure: Float): PointData {
                            val stNow = latestEditorState
                            val local = (pos - baseTopLeft - pan) / zoom
                            val nx = (local.x / shW).coerceIn(0f, 1f)
                            var ny = (local.y / shH).coerceIn(0f, 1f)
                            if (stNow.rulerVisible && abs(ny - rulerYNorm) < 0.035f) {
                                ny = rulerYNorm
                            }
                            return PointData(nx, ny, pressure = pressure.coerceIn(0.15f, 1f))
                        }

                        fun effectiveToolFor(kind: TouchInputKind, stNow: EditorState): EditorTool =
                            if (kind == TouchInputKind.STYLUS_ERASER) EditorTool.ERASER else stNow.activeTool

                        val suppressedPalmIds = HashSet<PointerId>()
                        var activeDrawingPointerId: PointerId? = null
                        var activeDrawingKind: TouchInputKind? = null
                        var activeDrawingTool: EditorTool = latestEditorState.activeTool
                        var activeDrawingStartPt = toPoint(down.position, down.pressure)
                        var activeDrawingDownPos = down.position
                        var activeDrawingDownMs = SystemClock.uptimeMillis()

                        var activeFingerPanPointerId: PointerId? = null
                        var activePanDownPos = down.position

                        var isMultiTouchZoom = false
                        var hadMultiTouchZoom = false
                        var moved = false
                        var longPressFired = false
                        var eraseUndoPushed = false
                        var holdShapeJob: kotlinx.coroutines.Job? = null
                        var longPressJob: kotlinx.coroutines.Job? = null

                        fun classify(change: PointerInputChange): TouchInputKind {
                            if (change.id in suppressedPalmIds) return TouchInputKind.PALM
                            val kind = TouchInputTracker.classifyPointer(
                                windowPos = canvasWindowOffset + change.position,
                                composeType = change.type,
                                density = densityPx,
                                universalStylusMode = latestUniversalStylus
                            )
                            if (kind == TouchInputKind.PALM) {
                                suppressedPalmIds.add(change.id)
                            }
                            return kind
                        }

                        fun clearInProgressOverlay() {
                            holdShapeJob?.cancel()
                            activeStrokePoints.clear()
                            lassoPoints.clear()
                            laserPoints.clear()
                            shapeStart = null
                            shapeEnd = null
                            holdShapeTriggered = false
                        }

                        fun triggerErase(nx: Float, ny: Float) {
                            val didErase = onEraseAt(nx, ny, !eraseUndoPushed)
                            if (didErase) eraseUndoPushed = true
                        }

                        fun scheduleHoldShape() {
                            val curTool = activeDrawingTool
                            val curSt = latestEditorState
                            if (!curSt.holdToDrawShape || holdShapeTriggered) return
                            if (curTool != EditorTool.PEN && curTool != EditorTool.CREATIVE_BRUSH && curTool != EditorTool.HIGHLIGHTER) return
                            holdShapeJob?.cancel()
                            holdShapeJob = coroutineScope.launch {
                                delay(460)
                                if (activeStrokePoints.size >= 5 && !holdShapeTriggered) {
                                    val first = activeStrokePoints.first()
                                    val last = activeStrokePoints.last()
                                    val endDist = hypot((last.x - first.x).toDouble(), (last.y - first.y).toDouble()).toFloat()
                                    if (endDist < 0.08f) {
                                        val minX = activeStrokePoints.minOf { it.x }
                                        val maxX = activeStrokePoints.maxOf { it.x }
                                        val minY = activeStrokePoints.minOf { it.y }
                                        val maxY = activeStrokePoints.maxOf { it.y }
                                        val cx = (minX + maxX) / 2f
                                        val cy = (minY + maxY) / 2f
                                        val rx = ((maxX - minX) / 2f).coerceAtLeast(0.04f)
                                        val ry = ((maxY - minY) / 2f).coerceAtLeast(0.04f)
                                        val circlePts = (0..32).map { i ->
                                            val angle = (i / 32f) * (Math.PI * 2.0)
                                            PointData(
                                                x = (cx + rx * cos(angle)).toFloat().coerceIn(0f, 1f),
                                                y = (cy + ry * sin(angle)).toFloat().coerceIn(0f, 1f)
                                            )
                                        }
                                        activeStrokePoints.clear()
                                        activeStrokePoints.addAll(circlePts)
                                    } else {
                                        activeStrokePoints.clear()
                                        activeStrokePoints.add(first)
                                        activeStrokePoints.add(last)
                                    }
                                    holdShapeTriggered = true
                                }
                            }
                        }

                        fun appendFilteredPoint(target: MutableList<PointData>, pt: PointData) {
                            val last = target.lastOrNull()
                            if (last == null) {
                                target.add(pt)
                                return
                            }
                            val dx = pt.x - last.x
                            val dy = pt.y - last.y
                            if (dx * dx + dy * dy >= 0.000001f) {
                                target.add(pt)
                            }
                        }

                        fun scheduleLongPressAt(screenPos: Offset, normPos: PointData) {
                            val stNow = latestEditorState
                            longPressJob?.cancel()
                            if (stNow.isViewOnlyMode) return
                            longPressJob = coroutineScope.launch {
                                delay(480)
                                if (!moved && !isMultiTouchZoom) {
                                    longPressFired = true
                                    clearInProgressOverlay()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    longPressScreenPos = screenPos
                                    longPressNormPos = normPos
                                }
                            }
                        }

                        fun beginDrawingStroke(change: PointerInputChange, kind: TouchInputKind) {
                            val stNow = latestEditorState
                            val tool = effectiveToolFor(kind, stNow)
                            val startPt = toPoint(change.position, change.pressure)
                            activeDrawingPointerId = change.id
                            activeDrawingKind = kind
                            activeDrawingTool = tool
                            activeDrawingStartPt = startPt
                            activeDrawingDownPos = change.position
                            activeDrawingDownMs = SystemClock.uptimeMillis()
                            activeFingerPanPointerId = null
                            moved = false
                            longPressFired = false
                            eraseUndoPushed = false
                            holdShapeTriggered = false
                            holdShapeJob?.cancel()

                            when (tool) {
                                EditorTool.PEN, EditorTool.CREATIVE_BRUSH, EditorTool.HIGHLIGHTER, EditorTool.TAPE -> {
                                    activeStrokePoints.clear()
                                    activeStrokePoints.add(startPt)
                                }
                                EditorTool.LASSO -> {
                                    lassoPoints.clear()
                                    lassoPoints.add(startPt)
                                }
                                EditorTool.LASER -> {
                                    laserPoints.clear()
                                    laserPoints.add(startPt)
                                }
                                EditorTool.SHAPE -> {
                                    shapeStart = startPt
                                    shapeEnd = startPt
                                }
                                EditorTool.ERASER -> triggerErase(startPt.x, startPt.y)
                                else -> Unit
                            }
                            scheduleLongPressAt(change.position, startPt)
                        }

                        fun beginFingerPan(change: PointerInputChange) {
                            activeDrawingPointerId = null
                            activeDrawingKind = null
                            activeFingerPanPointerId = change.id
                            activePanDownPos = change.position
                            moved = false
                            longPressFired = false
                            scheduleLongPressAt(change.position, toPoint(change.position, change.pressure))
                        }

                        fun commitActiveDrawingStroke() {
                            longPressJob?.cancel()
                            holdShapeJob?.cancel()
                            if (activeDrawingPointerId == null || longPressFired) {
                                clearInProgressOverlay()
                                activeDrawingPointerId = null
                                activeDrawingKind = null
                                return
                            }

                            val stNow = latestEditorState
                            val tool = activeDrawingTool
                            val startPt = activeDrawingStartPt
                            val wasHardwareEraser = activeDrawingKind == TouchInputKind.STYLUS_ERASER

                            if (tool == EditorTool.TEXT_BOX && !moved) {
                                onTapForTextBoxClick(
                                    PointData(startPt.x.coerceIn(0.05f, 0.85f), startPt.y.coerceIn(0.08f, 0.88f))
                                ) { pendingTextBoxPos = it }
                            } else if (tool == EditorTool.STICKY_NOTE && !moved) {
                                onTapForTextBoxClick(
                                    PointData(startPt.x.coerceIn(0.05f, 0.78f), startPt.y.coerceIn(0.08f, 0.82f))
                                ) { pendingStickyPos = it }
                            } else if (tool == EditorTool.LASSO && !moved && stNow.selectedStrokeIds.isNotEmpty()) {
                                lassoPoints.clear()
                                onSetLassoSelection(emptySet())
                            } else {
                                when (tool) {
                                    EditorTool.PEN, EditorTool.CREATIVE_BRUSH, EditorTool.HIGHLIGHTER, EditorTool.TAPE -> {
                                        val rawPts = activeStrokePoints.toList()
                                        activeStrokePoints.clear()
                                        if (rawPts.size >= 2 || (rawPts.size == 1 && tool != EditorTool.TAPE)) {
                                            if (stNow.scribbleToErase && tool != EditorTool.TAPE && isScribbleGesture(rawPts)) {
                                                val hitIds = findIntersectingStrokes(rawPts, latestPage.strokes)
                                                if (hitIds.isNotEmpty()) {
                                                    onEraseStrokesByIds(hitIds)
                                                    activeDrawingPointerId = null
                                                    activeDrawingKind = null
                                                    return
                                                }
                                            }
                                            if (stNow.circleToLasso && tool == EditorTool.PEN && isClosedLoop(rawPts)) {
                                                val selected = findStrokesInsideLoop(
                                                    loop = rawPts,
                                                    strokes = latestPage.strokes,
                                                    mode = LassoMode.FREEFORM,
                                                    includeLocked = stNow.lassoSelectLocked,
                                                    fullSelectionOnly = stNow.lassoFullSelectionOnly,
                                                    filter = stNow.lassoFilter
                                                )
                                                if (selected.isNotEmpty()) {
                                                    onSetLassoSelection(selected)
                                                    activeDrawingPointerId = null
                                                    activeDrawingKind = null
                                                    return
                                                }
                                            }

                                            val isTape = tool == EditorTool.TAPE
                                            val isHl = tool == EditorTool.HIGHLIGHTER
                                            val finalPts = if (isTape && shouldSnapTapeStraight(rawPts, stNow.tapeStraightLine)) {
                                                listOf(rawPts.first(), rawPts.last())
                                            } else {
                                                stabilizePoints(rawPts, stNow.stabilization)
                                            }

                                            onAddStroke(
                                                StrokeData(
                                                    id = "st_${UUID.randomUUID().toString().take(8)}",
                                                    colorHex = if (isTape) stNow.tapeColorHex else stNow.activeColorHex,
                                                    strokeWidth = when {
                                                        isTape -> stNow.tapeThickness
                                                        isHl -> stNow.strokeThickness * 2.2f
                                                        else -> stNow.strokeThickness
                                                    },
                                                    isHighlighter = isHl,
                                                    penStyle = stNow.penStyle,
                                                    brushType = if (tool == EditorTool.CREATIVE_BRUSH) stNow.brushType else null,
                                                    linePattern = stNow.linePattern,
                                                    isTape = isTape,
                                                    tapePattern = if (isTape) stNow.tapePattern else false,
                                                    points = finalPts
                                                )
                                            )
                                        }
                                    }
                                    EditorTool.ERASER -> {
                                        if (stNow.eraserAutoDeselect && !wasHardwareEraser) {
                                            onSelectTool(stNow.lastDrawingTool)
                                        }
                                    }
                                    EditorTool.LASSO -> {
                                        val loop = lassoPoints.toList()
                                        lassoPoints.clear()
                                        val selected = findStrokesInsideLoop(
                                            loop = loop,
                                            strokes = latestPage.strokes,
                                            mode = stNow.lassoMode,
                                            includeLocked = stNow.lassoSelectLocked,
                                            fullSelectionOnly = stNow.lassoFullSelectionOnly,
                                            filter = stNow.lassoFilter
                                        )
                                        onSetLassoSelection(selected)
                                    }
                                    EditorTool.SHAPE -> {
                                        val s = shapeStart
                                        val e = shapeEnd
                                        shapeStart = null
                                        shapeEnd = null
                                        if (s != null && e != null) {
                                            onAddShape(
                                                ShapeData(
                                                    id = "sh_${UUID.randomUUID().toString().take(8)}",
                                                    type = stNow.activeShapeType,
                                                    startX = s.x,
                                                    startY = s.y,
                                                    endX = e.x,
                                                    endY = e.y,
                                                    colorHex = stNow.shapeBorderColorHex,
                                                    strokeWidth = stNow.shapeBorderWidth,
                                                    borderOpacity = stNow.shapeBorderOpacity,
                                                    fillColorHex = stNow.shapeFillColorHex,
                                                    fillOpacity = stNow.shapeFillOpacity,
                                                    cornerRadiusRatio = stNow.shapeCornerRadiusRatio,
                                                    linePattern = stNow.shapeLinePattern
                                                )
                                            )
                                        }
                                    }
                                    else -> Unit
                                }
                            }

                            activeDrawingPointerId = null
                            activeDrawingKind = null
                        }

                        fun appendDrawingPoint(change: PointerInputChange) {
                            val delta = change.position - change.previousPosition
                            val totalMovedFromDown = hypot(
                                (change.position.x - activeDrawingDownPos.x).toDouble(),
                                (change.position.y - activeDrawingDownPos.y).toDouble()
                            )
                            if (totalMovedFromDown > 12.0) {
                                moved = true
                                longPressJob?.cancel()
                            } else if (abs(delta.x) > 1.5f || abs(delta.y) > 1.5f) {
                                moved = true
                            }

                            val pt = toPoint(change.position, change.pressure)
                            when (activeDrawingTool) {
                                EditorTool.PEN, EditorTool.CREATIVE_BRUSH, EditorTool.HIGHLIGHTER, EditorTool.TAPE -> {
                                    if (!holdShapeTriggered) {
                                        change.historical.forEach { hist ->
                                            appendFilteredPoint(activeStrokePoints, toPoint(hist.position, change.pressure))
                                        }
                                        appendFilteredPoint(activeStrokePoints, pt)
                                        scheduleHoldShape()
                                    }
                                }
                                EditorTool.LASSO -> {
                                    change.historical.forEach { hist ->
                                        appendFilteredPoint(lassoPoints, toPoint(hist.position, change.pressure))
                                    }
                                    appendFilteredPoint(lassoPoints, pt)
                                }
                                EditorTool.LASER -> appendFilteredPoint(laserPoints, pt)
                                EditorTool.SHAPE -> shapeEnd = pt
                                EditorTool.ERASER -> triggerErase(pt.x, pt.y)
                                else -> Unit
                            }
                        }

                        if (longPressScreenPos != null) {
                            longPressScreenPos = null
                        }

                        val stAtDown = latestEditorState
                        when (val downKind = classify(down)) {
                            TouchInputKind.PALM -> {
                                down.consume()
                            }
                            TouchInputKind.STYLUS, TouchInputKind.STYLUS_ERASER -> {
                                if (stAtDown.isViewOnlyMode) {
                                    beginFingerPan(down)
                                } else {
                                    beginDrawingStroke(down, downKind)
                                }
                            }
                            TouchInputKind.FINGER -> {
                                val panOnly = stAtDown.isViewOnlyMode || latestStylusOnly || stAtDown.activeTool == EditorTool.HAND
                                if (panOnly) {
                                    beginFingerPan(down)
                                } else {
                                    beginDrawingStroke(down, TouchInputKind.FINGER)
                                }
                            }
                        }

                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }

                            val curDrawId = activeDrawingPointerId
                            if (curDrawId != null && pressed.none { it.id == curDrawId }) {
                                commitActiveDrawingStroke()
                            }
                            val curPanId = activeFingerPanPointerId
                            if (curPanId != null && pressed.none { it.id == curPanId }) {
                                longPressJob?.cancel()
                                if (!moved && !isMultiTouchZoom && !hadMultiTouchZoom && !longPressFired && latestEditorState.selectedStrokeIds.isNotEmpty()) {
                                    onSetLassoSelection(emptySet())
                                }
                                activeFingerPanPointerId = null
                            }

                            if (pressed.isEmpty()) {
                                longPressJob?.cancel()
                                holdShapeJob?.cancel()
                                event.changes.forEach { it.consume() }
                                break
                            }

                            val stylusChanges = ArrayList<PointerInputChange>(2)
                            val fingerChanges = ArrayList<PointerInputChange>(4)
                            for (c in pressed) {
                                when (classify(c)) {
                                    TouchInputKind.STYLUS, TouchInputKind.STYLUS_ERASER -> stylusChanges.add(c)
                                    TouchInputKind.FINGER -> fingerChanges.add(c)
                                    TouchInputKind.PALM -> suppressedPalmIds.add(c.id)
                                }
                            }

                            val checkDrawId = activeDrawingPointerId
                            if (checkDrawId != null && checkDrawId in suppressedPalmIds) {
                                val dt = SystemClock.uptimeMillis() - activeDrawingDownMs
                                if (dt <= 200L) {
                                    clearInProgressOverlay()
                                    activeDrawingPointerId = null
                                    activeDrawingKind = null
                                    longPressJob?.cancel()
                                }
                            }

                            val stNow = latestEditorState

                            // PRIORITY 1: Active Stylus always writes/draws cleanly (ignores resting palm & fingers)
                            if (stylusChanges.isNotEmpty() && !stNow.isViewOnlyMode) {
                                val primaryStylus = stylusChanges.firstOrNull { it.id == activeDrawingPointerId } ?: stylusChanges.first()
                                val sk = classify(primaryStylus)
                                isMultiTouchZoom = false

                                if (activeDrawingKind != TouchInputKind.STYLUS && activeDrawingKind != TouchInputKind.STYLUS_ERASER) {
                                    longPressJob?.cancel()
                                    val ageMs = SystemClock.uptimeMillis() - activeDrawingDownMs
                                    if (activeDrawingPointerId != null && ageMs <= 220L) {
                                        clearInProgressOverlay()
                                    } else if (activeDrawingPointerId != null) {
                                        commitActiveDrawingStroke()
                                    }
                                    hadMultiTouchZoom = false
                                    beginDrawingStroke(primaryStylus, sk)
                                    primaryStylus.consume()
                                } else {
                                    if (!longPressFired) {
                                        appendDrawingPoint(primaryStylus)
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                                continue
                            }

                            if (stylusChanges.isNotEmpty() && stNow.isViewOnlyMode) {
                                val s = stylusChanges.first()
                                val delta = s.position - s.previousPosition
                                pan = clampPan(pan + delta, zoom, vpW, vpH, shW, shH)
                                event.changes.forEach { it.consume() }
                                continue
                            }

                            // PRIORITY 2: 2+ Real Fingers -> Pinch-to-Zoom & Pan (never polluted by resting palms)
                            if (fingerChanges.size >= 2) {
                                longPressJob?.cancel()
                                if (activeDrawingPointerId != null) {
                                    clearInProgressOverlay()
                                    activeDrawingPointerId = null
                                    activeDrawingKind = null
                                }
                                activeFingerPanPointerId = null
                                isMultiTouchZoom = true
                                hadMultiTouchZoom = true

                                var prevCx = 0f
                                var prevCy = 0f
                                var currCx = 0f
                                var currCy = 0f
                                for (fc in fingerChanges) {
                                    prevCx += fc.previousPosition.x
                                    prevCy += fc.previousPosition.y
                                    currCx += fc.position.x
                                    currCy += fc.position.y
                                }
                                val invN = 1f / fingerChanges.size.toFloat()
                                val prevCentroid = Offset(prevCx * invN, prevCy * invN)
                                val currCentroid = Offset(currCx * invN, currCy * invN)

                                var prevDistSum = 0f
                                var currDistSum = 0f
                                for (fc in fingerChanges) {
                                    prevDistSum += (fc.previousPosition - prevCentroid).getDistance()
                                    currDistSum += (fc.position - currCentroid).getDistance()
                                }
                                val prevDist = prevDistSum * invN
                                val currDist = currDistSum * invN
                                val zoomFactor = if (prevDist > 1f && currDist > 1f) {
                                    (currDist / prevDist).coerceIn(0.8f, 1.25f)
                                } else 1f
                                val panDelta = currCentroid - prevCentroid

                                val oldZoom = zoom
                                val newZoom = (oldZoom * zoomFactor).coerceIn(0.5f, 4.0f)
                                val scaleRatio = newZoom / oldZoom
                                val rawPan = (pan + baseTopLeft - currCentroid) * scaleRatio + currCentroid - baseTopLeft + panDelta
                                zoom = newZoom
                                pan = clampPan(rawPan, newZoom, vpW, vpH, shW, shH)

                                event.changes.forEach { it.consume() }
                                continue
                            }

                            val panOnlyNow = stNow.isViewOnlyMode || latestStylusOnly || stNow.activeTool == EditorTool.HAND

                            if (longPressFired || (!panOnlyNow && (isMultiTouchZoom || hadMultiTouchZoom))) {
                                event.changes.forEach { it.consume() }
                                continue
                            }

                            // PRIORITY 3: 1 Real Finger (scroll/pan in Hand Scroll mode, or draw in Hand Write mode)
                            if (fingerChanges.size == 1) {
                                val fc = fingerChanges.first()
                                isMultiTouchZoom = false

                                if (activeDrawingPointerId == null && activeFingerPanPointerId == null) {
                                    if (panOnlyNow) {
                                        beginFingerPan(fc)
                                    } else {
                                        beginDrawingStroke(fc, TouchInputKind.FINGER)
                                    }
                                    fc.consume()
                                    continue
                                }

                                if (panOnlyNow || activeFingerPanPointerId == fc.id) {
                                    if (activeDrawingPointerId != null) {
                                        clearInProgressOverlay()
                                        activeDrawingPointerId = null
                                        activeDrawingKind = null
                                        activeFingerPanPointerId = fc.id
                                        activePanDownPos = fc.position
                                    }
                                    val delta = fc.position - fc.previousPosition
                                    val totalMoved = hypot(
                                        (fc.position.x - activePanDownPos.x).toDouble(),
                                        (fc.position.y - activePanDownPos.y).toDouble()
                                    )
                                    if (totalMoved > 8.0 || abs(delta.x) > 1.5f || abs(delta.y) > 1.5f) {
                                        moved = true
                                        longPressJob?.cancel()
                                    }
                                    pan = clampPan(pan + delta, zoom, vpW, vpH, shW, shH)
                                    event.changes.forEach { it.consume() }
                                    continue
                                }

                                if (activeDrawingPointerId == fc.id) {
                                    appendDrawingPoint(fc)
                                    event.changes.forEach { it.consume() }
                                    continue
                                }
                            }

                            // PRIORITY 4: Only Palm pointers touching -> completely ignore
                            longPressJob?.cancel()
                            event.changes.forEach { it.consume() }
                        }

                        if (activeDrawingPointerId != null) {
                            commitActiveDrawingStroke()
                        }
                    }
                }
        ) {
            // Transformed Full-Screen Page Canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { sheetSize = it }
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = pan.x
                        translationY = pan.y
                        scaleX = zoom
                        scaleY = zoom
                    }
            ) {
                PaperSheetCanvas(
                    page = currentPage,
                    editorState = editorState,
                    lassoPreviewTransform = lassoPreviewTransform,
                    activeStrokePoints = activeStrokePoints,
                    lassoPoints = lassoPoints,
                    laserPoints = laserPoints,
                    shapeStart = shapeStart,
                    shapeEnd = shapeEnd,
                    sheetSize = sheetSize,
                    rulerYNorm = rulerYNorm,
                    onRulerYChange = { rulerYNorm = it },
                    isZoomedOrPanned = zoom != 1f || pan != Offset.Zero,
                    isEditingBodyText = isEditingBodyText,
                    onBodyTextChange = onBodyTextChange,
                    onFinishBodyEdit = { isEditingBodyText = false },
                    onDeleteTextBox = onDeleteTextBox,
                    onDeleteStickyNote = onDeleteStickyNote,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Top Floating Pills + Adaptive Floating Dark Toolbox
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .align(Alignment.TopCenter)
        ) {
            val isWideScreen = maxWidth >= 780.dp

            val leftControlPill: @Composable () -> Unit = {
                Surface(
                    shape = CircleShape,
                    color = ToolboxBg.copy(alpha = 0.94f),
                    shadowElevation = 8.dp,
                    modifier = Modifier.border(1.dp, ToolboxBorder, CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back and save",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { showPageGridDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_page_grid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Pages overview",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onAddPage,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_add_page_top")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add page",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { showSearchNoteDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_search_note_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search inside note",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { showRichTemplateModal = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_template_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = "Change paper template",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { showLibraryDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("editor_library_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CollectionsBookmark,
                                contentDescription = "Saved clips library",
                                tint = if (librarySnippets.isNotEmpty()) Color(0xFF60A5FA) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            val rightControlPill: @Composable () -> Unit = {
                Surface(
                    shape = CircleShape,
                    color = ToolboxBg.copy(alpha = 0.94f),
                    shadowElevation = 8.dp,
                    modifier = Modifier.border(1.dp, ToolboxBorder, CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Edit Mode / View-Only Mode Toggle Button (Matches SS 1 & SS 4)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (editorState.isViewOnlyMode) Color(0xFF475569) else ToolboxSurfaceVariant
                                )
                                .clickable { onToggleViewOnlyMode() }
                                .testTag("editor_view_mode_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (editorState.isViewOnlyMode) Icons.Rounded.Visibility else Icons.Rounded.Edit,
                                contentDescription = if (editorState.isViewOnlyMode) "View-only mode active (Tap to edit)" else "Edit mode active (Tap for view-only)",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Magic Selection Button (Matches SS 1 & SS 4)
                        IconButton(
                            onClick = { showMagicSelectionDialog = true },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("editor_magic_selection_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Magic selection",
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // 3-Dot Horizontal Menu Button (Matches SS 1, SS 3, SS 4)
                        IconButton(
                            onClick = { showMoreMenuModal = true },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("editor_more_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "More note options",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            val toolboxSection: @Composable (Modifier) -> Unit = { boxMod ->
                AnimatedVisibility(
                    visible = !editorState.isViewOnlyMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    FloatingDarkToolbox(
                        editorState = editorState,
                        stylusOnlyMode = settings.stylusOnlyMode,
                        isExpanded = isToolboxExpanded,
                        onToggleExpanded = { isToolboxExpanded = !isToolboxExpanded },
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onToggleStylusOnly = onToggleStylusOnly,
                        onSelectTool = onSelectTool,
                        onOpenPenSettings = { showPenPopover = true },
                        onOpenBrushSettings = { showBrushPopover = true },
                        onOpenEraserSettings = { showEraserPopover = true },
                        onOpenTapeSettings = { showTapePopover = true },
                        onOpenLassoSettings = { showLassoPopover = true },
                        onOpenShapeSettings = { showShapePopover = true },
                        onPickImage = { pendingTextBoxPos = PointData(0.18f, 0.28f) },
                        onToggleRuler = onToggleRuler,
                        onSelectColor = onSelectColor,
                        onSelectThickness = onThicknessChange,
                        onCycleLinePattern = onCycleLinePattern,
                        onSetEraserSize = onSetEraserSize,
                        onClearCurrentPage = onClearCurrentPage,
                        onSetTapeColor = onSetTapeColor,
                        onSetTapeThickness = onSetTapeThickness,
                        onCycleTapeStraightLine = onCycleTapeStraightLine,
                        onToggleTapeRevealAll = onToggleTapeRevealAll,
                        onSetLassoMode = onSetLassoMode,
                        onToggleLockSelectedStrokes = onToggleLockSelectedStrokes,
                        onToggleLassoScreenshot = onToggleLassoScreenshot,
                        onSelectShape = onSelectShape,
                        onSetShapeBorderColor = onSetShapeBorderColor,
                        onOpenStylusConfig = { showStylusConfig = true },
                        modifier = boxMod
                    )
                }
            }

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    leftControlPill()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        toolboxSection(Modifier.widthIn(max = 760.dp))
                    }
                    rightControlPill()
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        leftControlPill()
                        rightControlPill()
                    }
                    toolboxSection(Modifier.fillMaxWidth())
                }
            }
        }

        // Bottom-Left Page & Zoom Indicator Pill
        Surface(
            shape = CircleShape,
            color = ToolboxBg.copy(alpha = 0.92f),
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 14.dp, bottom = 14.dp)
                .border(1.dp, ToolboxBorder, CircleShape)
                .testTag("editor_page_zoom_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous page",
                    tint = if (editorState.currentPageIndex > 0) Color.White else Color(0xFF64748B),
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(enabled = editorState.currentPageIndex > 0) {
                            onSelectPage(editorState.currentPageIndex - 1)
                        }
                )
                Text(
                    text = "${editorState.currentPageIndex + 1} / ${note.pages.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showPageGridDialog = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next page",
                    tint = if (editorState.currentPageIndex < note.pages.lastIndex) Color.White else Color(0xFF64748B),
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(enabled = editorState.currentPageIndex < note.pages.lastIndex) {
                            onSelectPage(editorState.currentPageIndex + 1)
                        }
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(14.dp)
                        .background(ToolboxBorder)
                )
                Text(
                    text = "${(zoom * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (abs(zoom - 1f) > 0.02f || pan != Offset.Zero) Color(0xFF60A5FA) else Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            zoom = 1f
                            pan = Offset.Zero
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("editor_zoom_reset_button")
                )
            }
        }

        // Sibling Lasso Selection & Long-Press Context Overlays (Above Canvas pointerInput so 3-dot clicks never fight canvas gestures)
        if (!editorState.isViewOnlyMode && editorState.selectedStrokeIds.isNotEmpty()) {
            LassoSelectionOverlay(
                page = currentPage,
                editorState = editorState,
                zoom = zoom,
                pan = pan,
                viewportSize = viewportSize,
                sheetSize = sheetSize,
                previewTransform = lassoPreviewTransform,
                onPreviewTransformChange = { lassoPreviewTransform = it },
                onCommitTransform = onTransformLassoSelection,
                onRecolorSelection = onRecolorLassoSelection,
                onPreviewThicknessSelection = onPreviewThicknessSelection,
                onCommitThicknessSelection = onCommitThicknessSelection,
                onCycleLinePattern = onCycleLassoLinePattern,
                onResetRotation = onResetLassoRotation,
                onDuplicateInPlace = onDuplicateLassoInPlace,
                onConvertToAnnotation = onConvertLassoToAnnotation,
                onDeleteSelection = onDeleteLassoSelection,
                onFlipHorizontal = { onFlipLassoSelection(true) },
                onFlipVertical = { onFlipLassoSelection(false) },
                onBringToFront = { onReorderLassoSelection(true) },
                onSendToBack = { onReorderLassoSelection(false) },
                onToggleKeepAspectRatio = onToggleLassoKeepAspectRatio,
                onCopySelection = onCopyLassoSelection,
                onCutSelection = onCutLassoSelection,
                onToggleLockSelection = onToggleLockSelectedStrokes,
                onToggleGroupSelection = onToggleGroupLassoSelection,
                onCreateLinkFromSelection = { showCreateLinkDialog = true },
                onAddSelectionToLibrary = onAddLassoToLibrary,
                onScreenshotSelection = onSaveLassoScreenshot
            )
        }

        LongPressCanvasMenuPill(
            anchorOffset = longPressScreenPos,
            viewportSize = viewportSize,
            hasClipboardContent = hasClipboardContent,
            onPaste = {
                val pt = longPressNormPos ?: PointData(0.5f, 0.5f)
                onPasteClipboardAt(pt.x, pt.y)
            },
            onMagicSelect = {
                val pt = longPressNormPos ?: PointData(0.5f, 0.5f)
                if (!onMagicSelectAt(pt.x, pt.y)) {
                    showMagicSelectionDialog = true
                }
            },
            onDismiss = {
                longPressScreenPos = null
                longPressNormPos = null
            }
        )
    }

    // Contextual Tool Popovers
    if (showPenPopover) {
        PenSettingsPopover(
            editorState = editorState,
            onDismiss = { showPenPopover = false },
            onSelectPenStyle = onSelectPenStyle,
            onCycleLinePattern = onCycleLinePattern,
            onToggleHoldShape = onToggleHoldShape,
            onToggleScribbleErase = onToggleScribbleErase,
            onToggleCircleLasso = onToggleCircleLasso,
            onThicknessChange = onThicknessChange,
            onPressureChange = onPressureChange,
            onStabilizationChange = onStabilizationChange,
            onSelectColor = onSelectColor
        )
    }

    if (showBrushPopover) {
        CreativeBrushPopover(
            editorState = editorState,
            onDismiss = { showBrushPopover = false },
            onSelectBrushType = onSelectCreativeBrushType,
            onCycleLinePattern = onCycleLinePattern,
            onToggleHoldShape = onToggleHoldShape,
            onToggleScribbleErase = onToggleScribbleErase,
            onThicknessChange = onThicknessChange,
            onStabilizationChange = onStabilizationChange,
            onSelectColor = onSelectColor
        )
    }

    if (showEraserPopover) {
        EraserSettingsPopover(
            editorState = editorState,
            onDismiss = { showEraserPopover = false },
            onSetSize = onSetEraserSize,
            onToggleEraseEntire = onToggleEraseEntireObject,
            onToggleEraseLocked = onToggleEraseLockedObjects,
            onToggleAutoDeselect = onToggleEraserAutoDeselect,
            onToggleFilter = onToggleEraserFilter,
            onClearCurrentPage = onClearCurrentPage
        )
    }

    if (showTapePopover) {
        TapeSettingsPopover(
            editorState = editorState,
            onDismiss = { showTapePopover = false },
            onCycleStraightLine = onCycleTapeStraightLine,
            onTogglePattern = onToggleTapePattern,
            onThicknessChange = onSetTapeThickness,
            onSelectColor = onSetTapeColor
        )
    }

    if (showLassoPopover) {
        LassoSettingsPopover(
            editorState = editorState,
            onDismiss = { showLassoPopover = false },
            onSelectMode = onSetLassoMode,
            onToggleSelectLocked = onToggleLassoSelectLocked,
            onToggleScreenshot = onToggleLassoScreenshot,
            onToggleFullSelection = onToggleLassoFullSelection,
            onToggleFilter = onToggleLassoFilter
        )
    }

    if (showShapePopover) {
        ShapeSettingsPopover(
            editorState = editorState,
            onDismiss = { showShapePopover = false },
            onSelectShape = onSelectShape,
            onSelectLinePattern = onSetShapeLinePattern,
            onSetBorderWidth = onSetShapeBorderWidth,
            onSetCornerRadius = onSetShapeCornerRadius,
            onSetBorderColor = onSetShapeBorderColor,
            onSetBorderOpacity = onSetShapeBorderOpacity,
            onSetFillColor = onSetShapeFillColor,
            onSetFillOpacity = onSetShapeFillOpacity
        )
    }

    if (showStylusConfig) {
        StylusButtonConfigModal(
            stylusOnlyMode = settings.stylusOnlyMode,
            universalStylusMode = settings.universalStylusMode,
            primaryAction = settings.stylusPrimaryAction,
            secondaryAction = settings.stylusSecondaryAction,
            lastHardwareEventLabel = lastStylusHardwareEvent,
            lastTouchDiagnosticLabel = TouchInputTracker.lastInputDiagnostic,
            onDismiss = { showStylusConfig = false },
            onToggleStylusOnly = onToggleStylusOnly,
            onToggleUniversalStylus = onToggleUniversalStylus,
            onSelectPrimaryAction = onSelectPrimaryStylusAction,
            onSelectSecondaryAction = onSelectSecondaryStylusAction,
            onTestPrimary = onTestPrimaryStylusButton,
            onTestSecondary = onTestSecondaryStylusButton
        )
    }

    if (showPageGridDialog) {
        PageNavigatorDialog(
            noteTitle = note.title,
            pages = note.pages,
            currentPageIndex = editorState.currentPageIndex,
            onSelectPage = {
                onSelectPage(it)
                showPageGridDialog = false
            },
            onAddPage = {
                onAddPage()
                showPageGridDialog = false
            },
            onDismiss = { showPageGridDialog = false }
        )
    }

    if (showMoreMenuModal) {
        EditorMoreMenuModal(
            note = note,
            onDismiss = { showMoreMenuModal = false },
            onShare = onShareNote,
            onExport = onOpenExportNote,
            onRename = { showRenameDialog = true },
            onGoToPage = { showPageGridDialog = true },
            onMove = onMoveNote,
            onCopy = onCopyNote,
            onChangeTemplate = { showRichTemplateModal = true },
            onScrollAndLayout = { showScrollLayoutDialog = true },
            onStylusAndFinger = { showStylusConfig = true },
            onOpenSettings = onOpenAppSettings
        )
    }

    if (showRichTemplateModal) {
        RichTemplateModal(
            currentPage = currentPage,
            onDismiss = { showRichTemplateModal = false },
            onApplyTemplate = onApplyTemplateConfig
        )
    }

    if (showMagicSelectionDialog) {
        MagicSelectionPreviewDialog(
            onDismiss = { showMagicSelectionDialog = false },
            onSwitchToLasso = {
                if (editorState.isViewOnlyMode) {
                    onToggleViewOnlyMode()
                }
                onSelectTool(EditorTool.LASSO)
            }
        )
    }

    if (showScrollLayoutDialog) {
        ScrollAndLayoutDialog(
            isHorizontalScroll = editorState.isHorizontalScroll,
            zoomPercent = (zoom * 100f).roundToInt(),
            onDismiss = { showScrollLayoutDialog = false },
            onSelectHorizontal = onSetHorizontalScroll,
            onResetZoom = {
                zoom = 1f
                pan = Offset.Zero
            },
            onToggleBodyNotes = { isEditingBodyText = !isEditingBodyText }
        )
    }

    if (showSearchNoteDialog) {
        NoteTextSearchDialog(
            note = note,
            onDismiss = { showSearchNoteDialog = false },
            onJumpToPage = { idx ->
                onSelectPage(idx)
                showSearchNoteDialog = false
            }
        )
    }

    if (showLibraryDialog) {
        SavedLibraryDialog(
            snippets = librarySnippets,
            onInsertSnippet = onInsertLibrarySnippet,
            onDismiss = { showLibraryDialog = false }
        )
    }

    if (showRenameDialog) {
        RenameEditorNoteDialog(
            currentTitle = note.title,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newTitle ->
                onTitleChange(newTitle)
                showRenameDialog = false
            }
        )
    }

    pendingTextBoxPos?.let { pos ->
        AddOverlayTextDialog(
            title = "Add Text Box",
            label = "Annotation text",
            onDismiss = { pendingTextBoxPos = null },
            onConfirm = { text ->
                onAddTextBox(
                    TextBoxData(
                        id = "tb_${UUID.randomUUID().toString().take(8)}",
                        x = pos.x,
                        y = pos.y,
                        text = text,
                        colorHex = editorState.activeColorHex
                    )
                )
                pendingTextBoxPos = null
            }
        )
    }

    if (showCreateLinkDialog) {
        val selectedPts = currentPage.strokes
            .filter { it.id in editorState.selectedStrokeIds }
            .flatMap { it.points }
        val targetX = selectedPts.minOfOrNull { it.x }?.coerceIn(0.05f, 0.8f) ?: 0.25f
        val targetY = selectedPts.minOfOrNull { it.y }?.coerceIn(0.08f, 0.85f) ?: 0.3f
        AddOverlayTextDialog(
            title = "Create Link on Selection",
            label = "Link title or page reference",
            onDismiss = { showCreateLinkDialog = false },
            onConfirm = { label ->
                onAddTextBox(
                    TextBoxData(
                        id = "tb_${UUID.randomUUID().toString().take(8)}",
                        x = targetX,
                        y = targetY,
                        text = "Link: $label",
                        colorHex = 0xFF3B82F6L
                    )
                )
                showCreateLinkDialog = false
            }
        )
    }

    pendingStickyPos?.let { pos ->
        AddOverlayTextDialog(
            title = "Add Sticky Note",
            label = "Quick reminder",
            onDismiss = { pendingStickyPos = null },
            onConfirm = { text ->
                onAddStickyNote(
                    StickyNoteData(
                        id = "sn_${UUID.randomUUID().toString().take(8)}",
                        x = pos.x,
                        y = pos.y,
                        text = text
                    )
                )
                pendingStickyPos = null
            }
        )
    }
}

private inline fun onTapForTextBoxClick(
    point: PointData,
    assign: (PointData) -> Unit
) {
    assign(point)
}

private fun clampPan(
    rawPan: Offset,
    zoom: Float,
    vpW: Float,
    vpH: Float,
    shW: Float,
    shH: Float
): Offset {
    val scaledW = shW * zoom
    val scaledH = shH * zoom
    val baseX = (vpW - shW) / 2f
    val baseY = (vpH - shH) / 2f
    val minX = (vpW * 0.2f - baseX - scaledW)
    val maxX = (vpW * 0.8f - baseX)
    val minY = (vpH * 0.2f - baseY - scaledH)
    val maxY = (vpH * 0.8f - baseY)
    return Offset(
        x = rawPan.x.coerceIn(minOf(minX, maxX), maxOf(minX, maxX)),
        y = rawPan.y.coerceIn(minOf(minY, maxY), maxOf(minY, maxY))
    )
}

@Composable
private fun PaperSheetCanvas(
    page: NotePage,
    editorState: EditorState,
    lassoPreviewTransform: LassoPreviewTransform?,
    activeStrokePoints: List<PointData>,
    lassoPoints: List<PointData>,
    laserPoints: List<PointData>,
    shapeStart: PointData?,
    shapeEnd: PointData?,
    sheetSize: IntSize,
    rulerYNorm: Float,
    onRulerYChange: (Float) -> Unit,
    isZoomedOrPanned: Boolean,
    isEditingBodyText: Boolean,
    onBodyTextChange: (String) -> Unit,
    onFinishBodyEdit: () -> Unit,
    onDeleteTextBox: (String) -> Unit,
    onDeleteStickyNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val paperBg = Color(page.paperTone.bgHex)
    val paperInk = Color(page.paperTone.inkHex)
    val cornerShape = if (isZoomedOrPanned) RoundedCornerShape(12.dp) else RoundedCornerShape(0.dp)

    Box(
        modifier = modifier
            .clip(cornerShape)
            .background(paperBg)
            .then(
                if (isZoomedOrPanned) {
                    Modifier.border(1.dp, Color(0xFF334155), cornerShape)
                } else {
                    Modifier
                }
            )
    ) {
        // Isolated 3-Layer Canvas Architecture:
        // 1. Static background template layer (only redraws on template/tone/density/width change)
        StaticPaperTemplateLayer(
            template = page.template,
            paperTone = page.paperTone,
            density = page.density,
            lineWidth = page.lineWidth
        )

        // 2. Committed strokes & shapes layer (does not redraw while drawing active ink)
        CommittedVectorsLayer(
            page = page,
            selectedStrokeIds = editorState.selectedStrokeIds,
            tapeRevealedAll = editorState.tapeRevealedAll,
            lassoPreviewTransform = lassoPreviewTransform
        )

        // 3. Lightweight live ink / lasso / laser / shape preview overlay
        LiveInkOverlayLayer(
            editorState = editorState,
            activeStrokePoints = activeStrokePoints,
            lassoPoints = lassoPoints,
            laserPoints = laserPoints,
            shapeStart = shapeStart,
            shapeEnd = shapeEnd
        )

        // Draggable Ruler Guide Overlay
        if (editorState.rulerVisible) {
            val rulerOffsetY = (rulerYNorm * sheetSize.height).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, (rulerOffsetY - 22).coerceIn(0, (sheetSize.height - 44).coerceAtLeast(0))) }
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xCC334155))
                    .border(1.dp, RoyalBlue.copy(alpha = 0.7f))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val h = sheetSize.height.toFloat().coerceAtLeast(1f)
                            onRulerYChange((rulerYNorm + dragAmount.y / h).coerceIn(0.08f, 0.92f))
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ruler — Drag up/down • Draw near edge to snap",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }

        // Main Body Text Layer
        val startPadding = if (page.template == PaperTemplate.CORNELL) 96.dp else 24.dp
        if (isEditingBodyText) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paperBg.copy(alpha = 0.92f))
                    .statusBarsPadding()
                    .padding(start = startPadding, top = 112.dp, end = 24.dp, bottom = 72.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Page Notes", style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                    TextButton(onClick = onFinishBodyEdit) {
                        Text("Done", color = RoyalBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
                OutlinedTextField(
                    value = page.textContent,
                    onValueChange = onBodyTextChange,
                    placeholder = { Text("Type your study notes here...", color = paperInk.copy(alpha = 0.5f)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("editor_body_textfield")
                )
            }
        } else if (page.textContent.isNotBlank()) {
            Text(
                text = page.textContent,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                    color = paperInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = startPadding,
                        top = if (page.template == PaperTemplate.CORNELL) 128.dp else 118.dp,
                        end = 24.dp,
                        bottom = 64.dp
                    )
            )
        }

        // Placed Text Boxes Overlay
        page.textBoxes.forEach { box ->
            val xPx = (box.x * sheetSize.width).roundToInt()
            val yPx = (box.y * sheetSize.height).roundToInt()
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = paperBg.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .border(1.dp, Color(box.colorHex).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = box.text,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(box.colorHex)
                    )
                    if (editorState.activeTool == EditorTool.ERASER || editorState.activeTool == EditorTool.TEXT_BOX) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove text box",
                            tint = SoftCoral,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onDeleteTextBox(box.id) }
                        )
                    }
                }
            }
        }

        // Sticky Notes Overlay
        page.stickyNotes.forEach { sticky ->
            val xPx = (sticky.x * sheetSize.width).roundToInt()
            val yPx = (sticky.y * sheetSize.height).roundToInt()
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmGoldTint,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .widthIn(min = 110.dp, max = 180.dp)
                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NOTE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB45309))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Delete sticky note",
                            tint = SoftCoral,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onDeleteStickyNote(sticky.id) }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sticky.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1E293B)
                    )
                }
            }
        }
    }
}

@Composable
private fun StaticPaperTemplateLayer(
    template: PaperTemplate,
    paperTone: PaperTone,
    density: Int,
    lineWidth: Int
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawPaperTemplate(
            template = template,
            paperTone = paperTone,
            scaleDown = false,
            density = density,
            lineWidth = lineWidth
        )
    }
}

@Composable
private fun CommittedVectorsLayer(
    page: NotePage,
    selectedStrokeIds: Set<String>,
    tapeRevealedAll: Boolean,
    lassoPreviewTransform: LassoPreviewTransform?
) {
    val transformLambda = remember(lassoPreviewTransform) {
        lassoPreviewTransform?.let { tf ->
            val rad = Math.toRadians(tf.rotationDeg.toDouble())
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val safeAsp = tf.aspectRatio.coerceIn(0.2f, 5f)
            val fn: (PointData) -> PointData = { pt: PointData ->
                val relX = (pt.x - tf.pivotX) * tf.scaleX * safeAsp
                val relY = (pt.y - tf.pivotY) * tf.scaleY
                val rotX = (relX * cosA - relY * sinA) / safeAsp
                val rotY = relX * sinA + relY * cosA
                pt.copy(
                    x = (tf.pivotX + rotX + tf.dxNorm).coerceIn(0f, 1f),
                    y = (tf.pivotY + rotY + tf.dyNorm).coerceIn(0f, 1f)
                )
            }
            fn
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawPageVectors(
            page = page,
            selectedStrokeIds = selectedStrokeIds,
            tapeRevealed = tapeRevealedAll,
            selectedPointTransform = transformLambda
        )
    }
}

@Composable
private fun LiveInkOverlayLayer(
    editorState: EditorState,
    activeStrokePoints: List<PointData>,
    lassoPoints: List<PointData>,
    laserPoints: List<PointData>,
    shapeStart: PointData?,
    shapeEnd: PointData?
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Live active stroke preview (supports single-point tap dots + smooth strokes)
        if (activeStrokePoints.isNotEmpty()) {
            val isHl = editorState.activeTool == EditorTool.HIGHLIGHTER
            val isTape = editorState.activeTool == EditorTool.TAPE
            val previewPts = if (isTape && shouldSnapTapeStraight(activeStrokePoints, editorState.tapeStraightLine)) {
                listOf(activeStrokePoints.first(), activeStrokePoints.last())
            } else {
                activeStrokePoints
            }
            drawStyledStroke(
                points = previewPts,
                colorHex = if (isTape) editorState.tapeColorHex else editorState.activeColorHex,
                strokeWidth = when {
                    isTape -> editorState.tapeThickness
                    isHl -> editorState.strokeThickness * 2.2f
                    else -> editorState.strokeThickness
                },
                isHighlighter = isHl,
                penStyle = editorState.penStyle,
                brushType = if (editorState.activeTool == EditorTool.CREATIVE_BRUSH) editorState.brushType else null,
                linePattern = editorState.linePattern,
                isTape = isTape,
                tapePattern = if (isTape) editorState.tapePattern else false,
                tapeRevealed = editorState.tapeRevealedAll
            )
        }

        // Live lasso preview
        if (lassoPoints.size >= 2) {
            val dash = Stroke(
                width = 3f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
            if (editorState.lassoMode == LassoMode.RECTANGLE) {
                val sx = lassoPoints.first().x * size.width
                val sy = lassoPoints.first().y * size.height
                val ex = lassoPoints.last().x * size.width
                val ey = lassoPoints.last().y * size.height
                drawRoundRect(
                    color = RoyalBlue,
                    topLeft = Offset(minOf(sx, ex), minOf(sy, ey)),
                    size = Size(abs(ex - sx), abs(ey - sy)),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = dash
                )
            } else {
                val path = Path().apply {
                    moveTo(lassoPoints.first().x * size.width, lassoPoints.first().y * size.height)
                    lassoPoints.drop(1).forEach { pt ->
                        lineTo(pt.x * size.width, pt.y * size.height)
                    }
                }
                drawPath(path = path, color = RoyalBlue, style = dash)
            }
        }

        // Live laser trail
        if (laserPoints.size >= 2) {
            val path = Path().apply {
                moveTo(laserPoints.first().x * size.width, laserPoints.first().y * size.height)
                laserPoints.drop(1).forEach { pt ->
                    lineTo(pt.x * size.width, pt.y * size.height)
                }
            }
            drawPath(path = path, color = Color(0xFFEF4444).copy(alpha = 0.35f), style = Stroke(width = 14f, cap = StrokeCap.Round))
            drawPath(path = path, color = Color(0xFFEF4444), style = Stroke(width = 5f, cap = StrokeCap.Round))
        }

        // Live 32-shape preview
        if (shapeStart != null && shapeEnd != null) {
            drawShapeVector(
                ShapeData(
                    id = "live_shape",
                    type = editorState.activeShapeType,
                    startX = shapeStart.x,
                    startY = shapeStart.y,
                    endX = shapeEnd.x,
                    endY = shapeEnd.y,
                    colorHex = editorState.shapeBorderColorHex,
                    strokeWidth = editorState.shapeBorderWidth,
                    borderOpacity = editorState.shapeBorderOpacity,
                    fillColorHex = editorState.shapeFillColorHex,
                    fillOpacity = editorState.shapeFillOpacity,
                    cornerRadiusRatio = editorState.shapeCornerRadiusRatio,
                    linePattern = editorState.shapeLinePattern
                )
            )
        }
    }
}

@Composable
private fun PageNavigatorDialog(
    noteTitle: String,
    pages: List<NotePage>,
    currentPageIndex: Int,
    onSelectPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = noteTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pages.size} page(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = onAddPage,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    itemsIndexed(pages) { index, page ->
                        val active = index == currentPageIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xFF1E3A5F) else ToolboxSurfaceVariant)
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) RoyalBlue else ToolboxBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectPage(index) }
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(3f / 4f)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawPaperTemplate(
                                        template = page.template,
                                        paperTone = page.paperTone,
                                        scaleDown = true,
                                        density = page.density,
                                        lineWidth = page.lineWidth
                                    )
                                    drawPageVectors(page)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Page ${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color(0xFF93C5FD) else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteTextSearchDialog(
    note: com.example.data.NoteModel,
    onDismiss: () -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matchingIndices = remember(query, note.pages) {
        if (query.isBlank()) emptyList()
        else note.pages.mapIndexedNotNull { idx, page ->
            val hay = buildString {
                append(page.textContent)
                append(' ')
                page.textBoxes.forEach { append(it.text).append(' ') }
                page.stickyNotes.forEach { append(it.text).append(' ') }
            }
            if (hay.contains(query, ignoreCase = true)) idx else null
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Search in Note", style = MaterialTheme.typography.titleMedium, color = Color.White)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search text & sticky notes...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (query.isNotBlank()) {
                    if (matchingIndices.isEmpty()) {
                        Text("No matches found", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    } else {
                        matchingIndices.forEach { idx ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ToolboxSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToPage(idx) }
                            ) {
                                Text(
                                    text = "Page ${idx + 1} — ${note.pages[idx].textContent.take(48).ifBlank { "Annotation match" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Close", color = Color(0xFF94A3B8)) }
                }
            }
        }
    }
}

@Composable
private fun RenameEditorNoteDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(currentTitle) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Rename Note", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF94A3B8)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(title.trim()) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

private fun shouldSnapTapeStraight(points: List<PointData>, mode: StraightLineMode): Boolean {
    if (points.size < 2) return false
    return when (mode) {
        StraightLineMode.NEVER -> false
        StraightLineMode.ALWAYS -> true
        StraightLineMode.AUTO -> {
            val first = points.first()
            val last = points.last()
            val dx = last.x - first.x
            val dy = last.y - first.y
            val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (len < 0.04f) return false
            val maxDev = points.maxOf { p ->
                abs(dy * p.x - dx * p.y + last.x * first.y - last.y * first.x) / len
            }
            maxDev < 0.028f
        }
    }
}

private fun stabilizePoints(points: List<PointData>, level: Int): List<PointData> {
    if (level <= 0 || points.size < 4) return points
    val passes = level.coerceIn(1, 5)
    var current = points
    repeat(passes) {
        current = current.mapIndexed { idx, pt ->
            if (idx == 0 || idx == current.lastIndex) pt
            else {
                val prev = current[idx - 1]
                val next = current[idx + 1]
                PointData(
                    x = (prev.x + pt.x * 2f + next.x) / 4f,
                    y = (prev.y + pt.y * 2f + next.y) / 4f,
                    pressure = pt.pressure
                )
            }
        }
    }
    return current
}

private fun isScribbleGesture(points: List<PointData>): Boolean {
    if (points.size < 12) return false
    var reversalsX = 0
    var reversalsY = 0
    var lastDx = 0f
    var lastDy = 0f
    for (i in 2 until points.size) {
        val dx = points[i].x - points[i - 1].x
        val dy = points[i].y - points[i - 1].y
        if (abs(dx) > 0.004f) {
            if (lastDx != 0f && (dx > 0f) != (lastDx > 0f)) {
                reversalsX++
            }
            lastDx = dx
        }
        if (abs(dy) > 0.004f) {
            if (lastDy != 0f && (dy > 0f) != (lastDy > 0f)) {
                reversalsY++
            }
            lastDy = dy
        }
    }
    return reversalsX >= 4 || reversalsY >= 4
}

private fun findIntersectingStrokes(scribble: List<PointData>, strokes: List<StrokeData>): Set<String> {
    val minX = scribble.minOf { it.x } - 0.02f
    val maxX = scribble.maxOf { it.x } + 0.02f
    val minY = scribble.minOf { it.y } - 0.02f
    val maxY = scribble.maxOf { it.y } + 0.02f
    return strokes.filter { s ->
        !s.locked && s.points.any { pt -> pt.x in minX..maxX && pt.y in minY..maxY }
    }.map { it.id }.toSet()
}

private fun isClosedLoop(points: List<PointData>): Boolean {
    if (points.size < 14) return false
    val first = points.first()
    val last = points.last()
    val gap = hypot((last.x - first.x).toDouble(), (last.y - first.y).toDouble()).toFloat()
    val span = maxOf(
        points.maxOf { it.x } - points.minOf { it.x },
        points.maxOf { it.y } - points.minOf { it.y }
    )
    return span > 0.08f && gap < 0.07f
}

private fun findStrokesInsideLoop(
    loop: List<PointData>,
    strokes: List<StrokeData>,
    mode: LassoMode,
    includeLocked: Boolean,
    fullSelectionOnly: Boolean,
    filter: Set<CanvasObjectFilter>
): Set<String> {
    if (loop.size < 2) return emptySet()
    val minX: Float
    val maxX: Float
    val minY: Float
    val maxY: Float
    if (mode == LassoMode.RECTANGLE) {
        val f = loop.first()
        val l = loop.last()
        minX = minOf(f.x, l.x)
        maxX = maxOf(f.x, l.x)
        minY = minOf(f.y, l.y)
        maxY = maxOf(f.y, l.y)
    } else {
        if (loop.size < 4) return emptySet()
        minX = loop.minOf { it.x }
        maxX = loop.maxOf { it.x }
        minY = loop.minOf { it.y }
        maxY = loop.maxOf { it.y }
    }
    return strokes.filter { s ->
        if (s.locked && !includeLocked) return@filter false
        val category = when {
            s.isTape -> CanvasObjectFilter.TAPE
            s.isHighlighter -> CanvasObjectFilter.HIGHLIGHTER
            s.brushType != null -> CanvasObjectFilter.BRUSH
            else -> CanvasObjectFilter.PEN
        }
        if (category !in filter) return@filter false
        if (fullSelectionOnly) {
            s.points.isNotEmpty() && s.points.all { pt -> pt.x in minX..maxX && pt.y in minY..maxY }
        } else {
            s.points.any { pt -> pt.x in minX..maxX && pt.y in minY..maxY }
        }
    }.map { it.id }.toSet()
}

@Composable
private fun AddOverlayTextDialog(
    title: String,
    label: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(label) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF94A3B8)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(text.trim()) },
                        enabled = text.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Place")
                    }
                }
            }
        }
    }
}
