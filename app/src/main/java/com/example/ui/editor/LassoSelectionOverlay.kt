package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.NotePage
import com.example.data.StrokeData
import com.example.ui.EditorState
import com.example.ui.theme.SoftCoral
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class LassoPreviewTransform(
    val dxNorm: Float = 0f,
    val dyNorm: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotationDeg: Float = 0f,
    val pivotX: Float = 0.5f,
    val pivotY: Float = 0.5f,
    val aspectRatio: Float = 1f
)

private val SelectionBlue = Color(0xFF2589FF)
private val LassoMenuBg = Color(0xFF23262E)
private val LassoMenuActionCircle = Color(0xFF2B4363)

@Composable
fun LassoSelectionOverlay(
    page: NotePage,
    editorState: EditorState,
    zoom: Float,
    pan: Offset,
    viewportSize: IntSize,
    sheetSize: IntSize,
    previewTransform: LassoPreviewTransform?,
    onPreviewTransformChange: (LassoPreviewTransform?) -> Unit,
    onCommitTransform: (dxNorm: Float, dyNorm: Float, scaleX: Float, scaleY: Float, rotDeg: Float, pivotX: Float, pivotY: Float, aspect: Float) -> Unit,
    onRecolorSelection: (Long) -> Unit,
    onPreviewThicknessSelection: (Float) -> Unit,
    onCommitThicknessSelection: (Float) -> Unit,
    onCycleLinePattern: () -> Unit,
    onResetRotation: () -> Unit,
    onDuplicateInPlace: () -> Unit,
    onConvertToAnnotation: () -> Unit,
    onDeleteSelection: () -> Unit,
    onFlipHorizontal: () -> Unit,
    onFlipVertical: () -> Unit,
    onBringToFront: () -> Unit,
    onSendToBack: () -> Unit,
    onToggleKeepAspectRatio: () -> Unit,
    onCopySelection: () -> Unit,
    onCutSelection: () -> Unit,
    onToggleLockSelection: () -> Unit,
    onToggleGroupSelection: () -> Unit,
    onCreateLinkFromSelection: () -> Unit,
    onAddSelectionToLibrary: () -> Unit,
    onScreenshotSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedStrokes = remember(page.strokes, editorState.selectedStrokeIds) {
        page.strokes.filter { it.id in editorState.selectedStrokeIds }
    }
    if (selectedStrokes.isEmpty() || sheetSize.width <= 1 || sheetSize.height <= 1) return

    val allPts = remember(selectedStrokes) { selectedStrokes.flatMap { it.points } }
    if (allPts.isEmpty()) return

    var showMoreMenu by remember(editorState.selectedStrokeIds) { mutableStateOf(false) }
    var showColorPicker by remember(editorState.selectedStrokeIds) { mutableStateOf(false) }
    var showThicknessPicker by remember(editorState.selectedStrokeIds) { mutableStateOf(false) }
    var isRotatingActive by remember { mutableStateOf(false) }
    var measuredPillWidth by remember { mutableStateOf(0) }

    val density = LocalDensity.current
    val vpW = viewportSize.width.toFloat().coerceAtLeast(1f)
    val vpH = viewportSize.height.toFloat().coerceAtLeast(1f)
    val shW = sheetSize.width.toFloat().coerceAtLeast(1f)
    val shH = sheetSize.height.toFloat().coerceAtLeast(1f)
    val sheetAspect = (shW / shH).coerceIn(0.25f, 4f)
    val baseTopLeft = Offset((vpW - shW) / 2f, (vpH - shH) / 2f)

    // Compute normalized bounding box (incorporating live preview transform if dragging)
    val transformedPts = remember(allPts, previewTransform) {
        if (previewTransform == null) allPts
        else {
            val rad = Math.toRadians(previewTransform.rotationDeg.toDouble())
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val safeAsp = previewTransform.aspectRatio.coerceIn(0.2f, 5f)
            allPts.map { pt ->
                val relX = (pt.x - previewTransform.pivotX) * previewTransform.scaleX * safeAsp
                val relY = (pt.y - previewTransform.pivotY) * previewTransform.scaleY
                val rotX = (relX * cosA - relY * sinA) / safeAsp
                val rotY = relX * sinA + relY * cosA
                pt.copy(
                    x = (previewTransform.pivotX + rotX + previewTransform.dxNorm).coerceIn(0f, 1f),
                    y = (previewTransform.pivotY + rotY + previewTransform.dyNorm).coerceIn(0f, 1f)
                )
            }
        }
    }

    val minNx = transformedPts.minOf { it.x }
    val maxNx = transformedPts.maxOf { it.x }
    val minNy = transformedPts.minOf { it.y }
    val maxNy = transformedPts.maxOf { it.y }

    val padPx = with(density) { 10.dp.toPx() }
    val rawLeft = baseTopLeft.x + pan.x + minNx * shW * zoom - padPx
    val rawTop = baseTopLeft.y + pan.y + minNy * shH * zoom - padPx
    val rawRight = baseTopLeft.x + pan.x + maxNx * shW * zoom + padPx
    val rawBottom = baseTopLeft.y + pan.y + maxNy * shH * zoom + padPx

    val boxW = (rawRight - rawLeft).coerceAtLeast(with(density) { 54.dp.toPx() })
    val boxH = (rawBottom - rawTop).coerceAtLeast(with(density) { 54.dp.toPx() })
    val boxCenterX = rawLeft + boxW / 2f
    val boxCenterY = rawTop + boxH / 2f

    val baseMinNx = remember(allPts) { allPts.minOf { it.x } }
    val baseMaxNx = remember(allPts) { allPts.maxOf { it.x } }
    val baseMinNy = remember(allPts) { allPts.minOf { it.y } }
    val baseMaxNy = remember(allPts) { allPts.maxOf { it.y } }
    val basePivotX = (baseMinNx + baseMaxNx) / 2f
    val basePivotY = (baseMinNy + baseMaxNy) / 2f

    // Always read fresh geometry inside pointerInput without resetting ongoing drags
    val curBaseMinNx by rememberUpdatedState(baseMinNx)
    val curBaseMaxNx by rememberUpdatedState(baseMaxNx)
    val curBaseMinNy by rememberUpdatedState(baseMinNy)
    val curBaseMaxNy by rememberUpdatedState(baseMaxNy)
    val curBasePivotX by rememberUpdatedState(basePivotX)
    val curBasePivotY by rememberUpdatedState(basePivotY)
    val curBoxCenterX by rememberUpdatedState(boxCenterX)
    val curBoxCenterY by rememberUpdatedState(boxCenterY)
    val curRawLeft by rememberUpdatedState(rawLeft)
    val curRawTop by rememberUpdatedState(rawTop)
    val curRawRight by rememberUpdatedState(rawRight)
    val curRawBottom by rememberUpdatedState(rawBottom)
    val curShW by rememberUpdatedState(shW)
    val curShH by rememberUpdatedState(shH)
    val curZoom by rememberUpdatedState(zoom)
    val curSheetAspect by rememberUpdatedState(sheetAspect)
    val curKeepAspect by rememberUpdatedState(editorState.lassoKeepAspectRatio)

    val primaryColorHex = selectedStrokes.first().colorHex
    val avgThickness = selectedStrokes.map { it.strokeWidth }.average().toFloat()
    val allLocked = selectedStrokes.all { it.locked }
    val isGrouped = selectedStrokes.size >= 2 &&
        selectedStrokes.all { it.groupId != null } &&
        selectedStrokes.map { it.groupId }.distinct().size == 1
    val totalRotationDeg = (editorState.selectionRotationDeg + (previewTransform?.rotationDeg ?: 0f))

    val pillWidthPx = if (measuredPillWidth > 0) measuredPillWidth.toFloat() else with(density) { 336.dp.toPx() }
    val pillHeightPx = with(density) { 46.dp.toPx() }
    val pillGapPx = with(density) { 12.dp.toPx() }
    val topSafeMarginPx = with(density) { 86.dp.toPx() }
    val edgeMarginPx = with(density) { 10.dp.toPx() }

    val pillX = rawLeft.coerceIn(edgeMarginPx, (vpW - pillWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
    val preferAboveY = rawTop - pillHeightPx - pillGapPx
    val pillY = if (preferAboveY >= topSafeMarginPx) {
        preferAboveY
    } else {
        (rawBottom + pillGapPx + with(density) { 44.dp.toPx() }).coerceAtMost(vpH - pillHeightPx - with(density) { 74.dp.toPx() })
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Dismiss scrim ONLY when a sub-popover/menu is open (closes menu without deselecting strokes)
        if (showMoreMenu || showColorPicker || showThicknessPicker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showMoreMenu = false
                        showColorPicker = false
                        showThicknessPicker = false
                    }
            )
        }

        // Blue Bounding Box (draggable inside to Move selected strokes smoothly)
        Box(
            modifier = Modifier
                .offset { IntOffset(rawLeft.roundToInt(), rawTop.roundToInt()) }
                .size(
                    width = with(density) { boxW.toDp() },
                    height = with(density) { boxH.toDp() }
                )
                .border(1.8.dp, SelectionBlue, RoundedCornerShape(2.dp))
                .pointerInput(editorState.selectedStrokeIds) {
                    var accDx = 0f
                    var accDy = 0f
                    var snapPivotX = 0.5f
                    var snapPivotY = 0.5f
                    var snapAspect = 1f
                    detectDragGestures(
                        onDragStart = {
                            accDx = 0f
                            accDy = 0f
                            snapPivotX = curBasePivotX
                            snapPivotY = curBasePivotY
                            snapAspect = curSheetAspect
                            showMoreMenu = false
                            showColorPicker = false
                            showThicknessPicker = false
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            accDx += dragAmount.x / (curShW * curZoom)
                            accDy += dragAmount.y / (curShH * curZoom)
                            onPreviewTransformChange(
                                LassoPreviewTransform(
                                    dxNorm = accDx,
                                    dyNorm = accDy,
                                    pivotX = snapPivotX,
                                    pivotY = snapPivotY,
                                    aspectRatio = snapAspect
                                )
                            )
                        },
                        onDragEnd = {
                            if (abs(accDx) > 0.0005f || abs(accDy) > 0.0005f) {
                                onCommitTransform(accDx, accDy, 1f, 1f, 0f, snapPivotX, snapPivotY, snapAspect)
                            }
                            onPreviewTransformChange(null)
                        },
                        onDragCancel = { onPreviewTransformChange(null) }
                    )
                }
                .testTag("lasso_bounding_box")
        ) {
            // Subtle diagonal crosshair guide during active rotation (matches reference video)
            if (isRotatingActive) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = SelectionBlue.copy(alpha = 0.55f),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.5f
                    )
                    drawLine(
                        color = SelectionBlue.copy(alpha = 0.55f),
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 1.5f
                    )
                }
            }
        }

        // 4 Anchored Opposite-Corner Resize Handles (0=TL, 1=TR, 2=BL, 3=BR)
        val cornerOffsets = listOf(
            Offset(rawLeft, rawTop),
            Offset(rawRight, rawTop),
            Offset(rawLeft, rawBottom),
            Offset(rawRight, rawBottom)
        )
        val handleHitPx = with(density) { 40.dp.toPx() }
        cornerOffsets.forEachIndexed { cornerIdx, pos ->
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (pos.x - handleHitPx / 2f).roundToInt(),
                            (pos.y - handleHitPx / 2f).roundToInt()
                        )
                    }
                    .size(40.dp)
                    .pointerInput(editorState.selectedStrokeIds, cornerIdx) {
                        var sx = 1f
                        var sy = 1f
                        var anchorX = 0.5f
                        var anchorY = 0.5f
                        var origCornerX = 0.5f
                        var origCornerY = 0.5f
                        var totalDragPx = Offset.Zero
                        var snapAspect = 1f
                        detectDragGestures(
                            onDragStart = {
                                sx = 1f
                                sy = 1f
                                totalDragPx = Offset.Zero
                                snapAspect = curSheetAspect
                                val minX = curBaseMinNx
                                val maxX = curBaseMaxNx
                                val minY = curBaseMinNy
                                val maxY = curBaseMaxNy
                                // Opposite corner stays 100% anchored in place
                                when (cornerIdx) {
                                    0 -> { // Dragging TL -> anchor BR
                                        origCornerX = minX; origCornerY = minY
                                        anchorX = maxX; anchorY = maxY
                                    }
                                    1 -> { // Dragging TR -> anchor BL
                                        origCornerX = maxX; origCornerY = minY
                                        anchorX = minX; anchorY = maxY
                                    }
                                    2 -> { // Dragging BL -> anchor TR
                                        origCornerX = minX; origCornerY = maxY
                                        anchorX = maxX; anchorY = minY
                                    }
                                    else -> { // Dragging BR -> anchor TL
                                        origCornerX = maxX; origCornerY = maxY
                                        anchorX = minX; anchorY = minY
                                    }
                                }
                                showMoreMenu = false
                                showColorPicker = false
                                showThicknessPicker = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                totalDragPx += dragAmount
                                val normSpanX = (origCornerX - anchorX).let {
                                    if (abs(it) < 0.02f) (if (it >= 0f) 0.02f else -0.02f) else it
                                }
                                val normSpanY = (origCornerY - anchorY).let {
                                    if (abs(it) < 0.02f) (if (it >= 0f) 0.02f else -0.02f) else it
                                }
                                val targetX = origCornerX + totalDragPx.x / (curShW * curZoom)
                                val targetY = origCornerY + totalDragPx.y / (curShH * curZoom)
                                val rawSx = ((targetX - anchorX) / normSpanX).coerceIn(0.18f, 4.5f)
                                val rawSy = ((targetY - anchorY) / normSpanY).coerceIn(0.18f, 4.5f)
                                if (curKeepAspect) {
                                    val origDiag = hypot((normSpanX * snapAspect).toDouble(), normSpanY.toDouble()).toFloat().coerceAtLeast(0.02f)
                                    val curDiag = hypot(((targetX - anchorX) * snapAspect).toDouble(), (targetY - anchorY).toDouble()).toFloat()
                                    val dotSign = ((targetX - anchorX) * normSpanX + (targetY - anchorY) * normSpanY)
                                    val uni = if (dotSign <= 0f) 0.18f else (curDiag / origDiag).coerceIn(0.18f, 4.5f)
                                    sx = uni
                                    sy = uni
                                } else {
                                    sx = rawSx
                                    sy = rawSy
                                }
                                onPreviewTransformChange(
                                    LassoPreviewTransform(
                                        scaleX = sx,
                                        scaleY = sy,
                                        pivotX = anchorX,
                                        pivotY = anchorY,
                                        aspectRatio = snapAspect
                                    )
                                )
                            },
                            onDragEnd = {
                                if (abs(sx - 1f) > 0.008f || abs(sy - 1f) > 0.008f) {
                                    onCommitTransform(0f, 0f, sx, sy, 0f, anchorX, anchorY, snapAspect)
                                }
                                onPreviewTransformChange(null)
                            },
                            onDragCancel = { onPreviewTransformChange(null) }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, SelectionBlue, CircleShape)
                )
            }
        }

        // Bottom-Center Circular Rotate Handle (Smooth center rotation + diagonal guide)
        val rotHitPx = with(density) { 44.dp.toPx() }
        val rotHandleCenterY = rawBottom + with(density) { 26.dp.toPx() }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (boxCenterX - rotHitPx / 2f).roundToInt(),
                        (rotHandleCenterY - rotHitPx / 2f).roundToInt()
                    )
                }
                .size(44.dp)
                .pointerInput(editorState.selectedStrokeIds) {
                    var currentRot = 0f
                    var pointerScreenPos = Offset.Zero
                    var snapCenter = Offset.Zero
                    var snapPivotX = 0.5f
                    var snapPivotY = 0.5f
                    var snapAspect = 1f
                    var startAngle = 90f
                    detectDragGestures(
                        onDragStart = {
                            currentRot = 0f
                            isRotatingActive = true
                            snapCenter = Offset(curBoxCenterX, curBoxCenterY)
                            snapPivotX = curBasePivotX
                            snapPivotY = curBasePivotY
                            snapAspect = curSheetAspect
                            pointerScreenPos = Offset(
                                curBoxCenterX,
                                curRawBottom + with(density) { 26.dp.toPx() }
                            )
                            startAngle = Math.toDegrees(
                                atan2(
                                    (pointerScreenPos.y - snapCenter.y).toDouble(),
                                    (pointerScreenPos.x - snapCenter.x).toDouble()
                                )
                            ).toFloat()
                            showMoreMenu = false
                            showColorPicker = false
                            showThicknessPicker = false
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            pointerScreenPos += dragAmount
                            val curAngle = Math.toDegrees(
                                atan2(
                                    (pointerScreenPos.y - snapCenter.y).toDouble(),
                                    (pointerScreenPos.x - snapCenter.x).toDouble()
                                )
                            ).toFloat()
                            var delta = curAngle - startAngle
                            while (delta > 180f) delta -= 360f
                            while (delta < -180f) delta += 360f
                            currentRot = delta
                            onPreviewTransformChange(
                                LassoPreviewTransform(
                                    rotationDeg = currentRot,
                                    pivotX = snapPivotX,
                                    pivotY = snapPivotY,
                                    aspectRatio = snapAspect
                                )
                            )
                        },
                        onDragEnd = {
                            isRotatingActive = false
                            if (abs(currentRot) > 0.5f) {
                                onCommitTransform(0f, 0f, 1f, 1f, currentRot, snapPivotX, snapPivotY, snapAspect)
                            }
                            onPreviewTransformChange(null)
                        },
                        onDragCancel = {
                            isRotatingActive = false
                            onPreviewTransformChange(null)
                        }
                    )
                }
                .testTag("lasso_rotate_handle"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SelectionBlue)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Rotate selection",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Attached Floating Dark Edit Box Pill (Spacious, crisp 34.dp touch targets — Matches SS 1)
        Surface(
            shape = CircleShape,
            color = LassoMenuBg.copy(alpha = 0.98f),
            shadowElevation = 14.dp,
            modifier = Modifier
                .offset { IntOffset(pillX.roundToInt(), pillY.roundToInt()) }
                .onSizeChanged { measuredPillWidth = it.width }
                .border(1.dp, Color(0xFF3A3F4B), CircleShape)
                .testTag("lasso_floating_edit_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. Color Dot
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (showColorPicker) Color(0xFF334155) else Color.Transparent)
                        .clickable {
                            showColorPicker = !showColorPicker
                            showThicknessPicker = false
                            showMoreMenu = false
                        }
                        .testTag("lasso_edit_color_dot"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(primaryColorHex))
                            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                }

                // 2. Thickness Line (—)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (showThicknessPicker) Color(0xFF334155) else Color.Transparent)
                        .clickable {
                            showThicknessPicker = !showThicknessPicker
                            showColorPicker = false
                            showMoreMenu = false
                        }
                        .testTag("lasso_edit_thickness_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }

                // 3. Line Style (≡)
                LassoPillActionBox(
                    contentDescription = "Cycle line style",
                    testTag = "lasso_edit_linestyle_btn",
                    onClick = {
                        showMoreMenu = false
                        showColorPicker = false
                        showThicknessPicker = false
                        onCycleLinePattern()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Cycle line style",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // 4. Rotation Degree Readout (0°)
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onResetRotation() }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${totalRotationDeg.roundToInt()}°",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White
                    )
                }

                // Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(Color(0xFF475569))
                )

                // 5. Duplicate in place (+)
                LassoPillActionBox(
                    contentDescription = "Duplicate selection",
                    testTag = "lasso_edit_duplicate_btn",
                    onClick = {
                        showMoreMenu = false
                        showColorPicker = false
                        showThicknessPicker = false
                        onDuplicateInPlace()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryAdd,
                        contentDescription = "Duplicate selection",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // 6. Smart Convert / Scan Selection
                LassoPillActionBox(
                    contentDescription = "Convert selection",
                    testTag = "lasso_edit_convert_btn",
                    onClick = {
                        showMoreMenu = false
                        showColorPicker = false
                        showThicknessPicker = false
                        onConvertToAnnotation()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DocumentScanner,
                        contentDescription = "Convert selection",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // 7. Delete (Trash in Coral Red)
                LassoPillActionBox(
                    contentDescription = "Delete selection",
                    testTag = "lasso_edit_delete_btn",
                    onClick = {
                        showMoreMenu = false
                        showColorPicker = false
                        showThicknessPicker = false
                        onDeleteSelection()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete selection",
                        tint = SoftCoral,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // 8. 3-Dot Menu (...) — Spacious 36.dp circular target
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (showMoreMenu) Color(0xFF334155) else Color.Transparent)
                        .clickable {
                            showMoreMenu = !showMoreMenu
                            showColorPicker = false
                            showThicknessPicker = false
                        }
                        .testTag("lasso_edit_more_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "More lasso actions",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Inline Color Swatch Popover
        AnimatedVisibility(
            visible = showColorPicker,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.offset {
                IntOffset(
                    pillX.roundToInt(),
                    (pillY + pillHeightPx + with(density) { 8.dp.toPx() })
                        .coerceAtMost(vpH - with(density) { 90.dp.toPx() })
                        .roundToInt()
                )
            }
        ) {
            Surface(
                shape = CircleShape,
                color = LassoMenuBg,
                shadowElevation = 12.dp,
                modifier = Modifier.border(1.dp, Color(0xFF3A3F4B), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickPaletteColors.forEach { hex ->
                        val active = hex == primaryColorHex
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onRecolorSelection(hex)
                                    showColorPicker = false
                                }
                        )
                    }
                }
            }
        }

        // Inline Live Thickness Slider Popover (Matches video 00:44-00:48!)
        AnimatedVisibility(
            visible = showThicknessPicker,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.offset {
                IntOffset(
                    pillX.roundToInt(),
                    (pillY + pillHeightPx + with(density) { 8.dp.toPx() })
                        .coerceAtMost(vpH - with(density) { 100.dp.toPx() })
                        .roundToInt()
                )
            }
        ) {
            var sliderVal by remember(editorState.selectedStrokeIds) {
                mutableFloatStateOf(avgThickness.coerceIn(2f, 60f))
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LassoMenuBg,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .width(260.dp)
                    .border(1.dp, Color(0xFF3A3F4B), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Thickness",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )
                    Slider(
                        value = sliderVal,
                        onValueChange = { next ->
                            sliderVal = next
                            onPreviewThicknessSelection(next)
                        },
                        onValueChangeFinished = { onCommitThicknessSelection(sliderVal) },
                        valueRange = 2f..60f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = SelectionBlue
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${sliderVal.roundToInt()}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }
        }

        // 3-Dot Extended Lasso Menu (Matches Screenshot 2 & Video)
        val menuWidthPx = with(density) { 232.dp.toPx() }
        val menuHeightPx = with(density) { 418.dp.toPx() }
        val menuX = (pillX + pillWidthPx - menuWidthPx).coerceIn(edgeMarginPx, (vpW - menuWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
        val menuY = (pillY + pillHeightPx + with(density) { 8.dp.toPx() }).coerceIn(
            topSafeMarginPx,
            (vpH - menuHeightPx - with(density) { 20.dp.toPx() }).coerceAtLeast(topSafeMarginPx)
        )

        AnimatedVisibility(
            visible = showMoreMenu,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.offset { IntOffset(menuX.roundToInt(), menuY.roundToInt()) }
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LassoMenuBg,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .width(232.dp)
                    .border(1.dp, Color(0xFF383D49), RoundedCornerShape(18.dp))
                    .testTag("lasso_3dot_menu")
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp)) {
                    // Top 4 circular transform / z-order buttons (Flip H, Flip V, Front, Back)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LassoTopCircleAction(
                            icon = Icons.Rounded.Flip,
                            contentDescription = "Flip horizontally",
                            onClick = {
                                onFlipHorizontal()
                                showMoreMenu = false
                            }
                        )
                        LassoTopCircleAction(
                            icon = Icons.Rounded.Flip,
                            contentDescription = "Flip vertically",
                            iconRotation = 90f,
                            onClick = {
                                onFlipVertical()
                                showMoreMenu = false
                            }
                        )
                        LassoTopCircleAction(
                            icon = Icons.Rounded.FlipToFront,
                            contentDescription = "Bring to front",
                            onClick = {
                                onBringToFront()
                                showMoreMenu = false
                            }
                        )
                        LassoTopCircleAction(
                            icon = Icons.Rounded.FlipToBack,
                            contentDescription = "Send to back",
                            onClick = {
                                onSendToBack()
                                showMoreMenu = false
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Keep aspect ratio toggle row (Blue checkbox like SS 2)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleKeepAspectRatio() }
                            .padding(horizontal = 6.dp, vertical = 9.dp)
                            .testTag("lasso_menu_keep_aspect"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (editorState.lassoKeepAspectRatio) SelectionBlue else Color.Transparent)
                                .border(
                                    1.6.dp,
                                    if (editorState.lassoKeepAspectRatio) SelectionBlue else Color(0xFF94A3B8),
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (editorState.lassoKeepAspectRatio) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "Keep aspect ratio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (editorState.lassoKeepAspectRatio) Color(0xFF60A5FA) else Color.White,
                            fontSize = 14.sp
                        )
                    }

                    LassoMenuItemRow(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy",
                        testTag = "lasso_menu_copy",
                        onClick = {
                            onCopySelection()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = Icons.Rounded.ContentCut,
                        label = "Cut",
                        testTag = "lasso_menu_cut",
                        onClick = {
                            onCutSelection()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = if (allLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        label = if (allLocked) "Unlock" else "Lock",
                        testTag = "lasso_menu_lock",
                        onClick = {
                            onToggleLockSelection()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = Icons.Rounded.SelectAll,
                        label = if (isGrouped) "Ungroup" else "Group",
                        testTag = "lasso_menu_group",
                        onClick = {
                            onToggleGroupSelection()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = Icons.Rounded.Link,
                        label = "Create a link",
                        testTag = "lasso_menu_link",
                        onClick = {
                            onCreateLinkFromSelection()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = Icons.Rounded.Add,
                        label = "Add to library",
                        testTag = "lasso_menu_library",
                        onClick = {
                            onAddSelectionToLibrary()
                            showMoreMenu = false
                        }
                    )
                    LassoMenuItemRow(
                        icon = Icons.Rounded.CropFree,
                        label = "Screenshot",
                        testTag = "lasso_menu_screenshot",
                        onClick = {
                            onScreenshotSelection()
                            showMoreMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LassoPillActionBox(
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun LassoTopCircleAction(
    icon: ImageVector,
    contentDescription: String,
    iconRotation: Float = 0f,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(LassoMenuActionCircle)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier
                .size(20.dp)
                .rotate(iconRotation)
        )
    }
}

@Composable
private fun LassoMenuItemRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            fontSize = 14.sp
        )
    }
}

@Composable
fun LongPressCanvasMenuPill(
    anchorOffset: Offset?,
    viewportSize: IntSize,
    hasClipboardContent: Boolean,
    onPaste: () -> Unit,
    onMagicSelect: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (anchorOffset == null) return
    val density = LocalDensity.current
    val pillW = with(density) { 216.dp.toPx() }
    val pillH = with(density) { 46.dp.toPx() }
    val vpW = viewportSize.width.toFloat().coerceAtLeast(1f)
    val vpH = viewportSize.height.toFloat().coerceAtLeast(1f)
    val x = (anchorOffset.x - pillW / 2f).coerceIn(16f, (vpW - pillW - 16f).coerceAtLeast(16f))
    val y = (anchorOffset.y - pillH - with(density) { 20.dp.toPx() })
        .coerceIn(with(density) { 80.dp.toPx() }, (vpH - pillH - 40f).coerceAtLeast(80f))

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = CircleShape,
            color = LassoMenuBg.copy(alpha = 0.98f),
            shadowElevation = 14.dp,
            modifier = Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .border(1.dp, Color(0xFF3A3F4B), CircleShape)
                .testTag("long_press_paste_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Paste",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (hasClipboardContent) Color.White else Color(0xFF94A3B8),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onPaste()
                            onDismiss()
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("long_press_paste_btn")
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(Color(0xFF475569))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onMagicSelect()
                            onDismiss()
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("long_press_magic_select_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Magic select",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SavedLibraryDialog(
    snippets: List<List<StrokeData>>,
    onInsertSnippet: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = LassoMenuBg,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF383D49), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (snippets.isEmpty()) "Select strokes with Lasso -> Add to library" else "${snippets.size} saved item(s) • Tap to insert",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (snippets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1A1D24)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No saved clips yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B)
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 88.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(220.dp)
                    ) {
                        itemsIndexed(snippets) { idx, snippet ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF181B22))
                                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
                                    .clickable {
                                        onInsertSnippet(idx)
                                        onDismiss()
                                    }
                                    .padding(8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val pts = snippet.flatMap { it.points }
                                    if (pts.isNotEmpty()) {
                                        val minX = pts.minOf { it.x }
                                        val maxX = pts.maxOf { it.x }
                                        val minY = pts.minOf { it.y }
                                        val maxY = pts.maxOf { it.y }
                                        val spanX = (maxX - minX).coerceAtLeast(0.05f)
                                        val spanY = (maxY - minY).coerceAtLeast(0.05f)
                                        snippet.forEach { stroke ->
                                            if (stroke.points.size >= 2) {
                                                val path = Path().apply {
                                                    stroke.points.forEachIndexed { i, p ->
                                                        val px = ((p.x - minX) / spanX) * size.width
                                                        val py = ((p.y - minY) / spanY) * size.height
                                                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                                                    }
                                                }
                                                drawPath(
                                                    path = path,
                                                    color = Color(stroke.colorHex),
                                                    style = Stroke(
                                                        width = (stroke.strokeWidth * 0.45f).coerceIn(2f, 8f),
                                                        cap = StrokeCap.Round,
                                                        join = StrokeJoin.Round
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
