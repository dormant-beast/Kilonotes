package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CanvasObjectFilter
import com.example.data.CreativeBrushType
import com.example.data.EditorTool
import com.example.data.LassoMode
import com.example.data.LinePattern
import com.example.data.PenStyle
import com.example.data.PointData
import com.example.data.ShapeData
import com.example.data.ShapeType
import com.example.data.StylusButtonAction
import com.example.ui.EditorState
import com.example.ui.components.KilonotesEasing
import com.example.ui.components.drawShapeVector
import com.example.ui.components.drawStyledStroke
import com.example.ui.components.linePatternEffect
import com.example.ui.theme.SoftCoral
import kotlin.math.abs
import kotlin.math.roundToInt

val ToolboxBg = Color(0xFF20242B)
val ToolboxCardBg = Color(0xFF252A32)
val ToolboxSurfaceVariant = Color(0xFF343A45)
val ToolboxBorder = Color(0xFF353D49)
private val ToolboxDivider = Color(0xFF3A4250)
private val ToolboxActiveBlue = Color(0xFF1E5B9A)
private val ToolboxAccentBlue = Color(0xFF3B82F6)
private val ToolboxTextPrimary = Color(0xFFF1F5F9)
private val ToolboxTextSecondary = Color(0xFF94A3B8)

val QuickPaletteColors = listOf(
    0xFF0F172AL, // Black
    0xFFEF4444L, // Red
    0xFFFACC15L, // Yellow
    0xFF22C55EL, // Green
    0xFFFFFFFFL  // White
)

val TapeQuickColors = listOf(
    0xFFFB923CL, // Orange
    0xFF1F2937L, // Charcoal
    0xFF22C55EL, // Green
    0xFFFACC15L, // Yellow
    0xFF06B6D4L  // Cyan
)

val ShapeQuickColors = listOf(
    0xFF0F172AL, // Black
    0xFF22C55EL, // Green
    0xFF1F2937L, // Charcoal
    0xFFFFFFFFL  // White
)

val PopoverPaletteColors = listOf(
    0xFFEC4899L, // Pink
    0xFF22C55EL, // Green
    0xFFFACC15L, // Yellow
    0xFF06B6D4L, // Cyan
    0xFFF97316L, // Orange
    0xFF8B5CF6L, // Purple
    0xFF2563EBL, // Blue
    0xFF0F172AL, // Black
    0xFFFFFFFFL  // White
)

private val QuickThicknessPresets = listOf(5f, 15f, 30f)
private val TapeThicknessPresets = listOf(25f, 50f, 75f)
private val EraserSizePresets = listOf(2, 5, 9)
private val QuickShapeChoices = listOf(
    ShapeType.RECTANGLE,
    ShapeType.AXES,
    ShapeType.PARABOLA_X2,
    ShapeType.CIRCLE,
    ShapeType.ARROW
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingDarkToolbox(
    editorState: EditorState,
    stylusOnlyMode: Boolean,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleStylusOnly: () -> Unit,
    onSelectTool: (EditorTool) -> Unit,
    onOpenPenSettings: () -> Unit,
    onOpenBrushSettings: () -> Unit,
    onOpenEraserSettings: () -> Unit,
    onOpenTapeSettings: () -> Unit,
    onOpenLassoSettings: () -> Unit,
    onOpenShapeSettings: () -> Unit,
    onPickImage: () -> Unit,
    onToggleRuler: () -> Unit,
    onSelectColor: (Long) -> Unit,
    onSelectThickness: (Float) -> Unit,
    onCycleLinePattern: () -> Unit,
    onSetEraserSize: (Int) -> Unit,
    onClearCurrentPage: () -> Unit,
    onSetTapeColor: (Long) -> Unit,
    onSetTapeThickness: (Float) -> Unit,
    onCycleTapeStraightLine: () -> Unit,
    onToggleTapeRevealAll: () -> Unit,
    onSetLassoMode: (LassoMode) -> Unit,
    onToggleLockSelectedStrokes: () -> Unit,
    onToggleLassoScreenshot: (Boolean) -> Unit,
    onSelectShape: (ShapeType) -> Unit,
    onSetShapeBorderColor: (Long) -> Unit,
    onOpenStylusConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ToolboxBg,
        shadowElevation = 12.dp,
        modifier = modifier
            .shadow(14.dp, RoundedCornerShape(24.dp), spotColor = Color(0x66000000))
            .border(1.dp, ToolboxBorder, RoundedCornerShape(24.dp))
            .testTag("floating_dark_toolbox")
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            // Top Row: Tools + Collapse Chevron
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ToolboxIconButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        enabled = editorState.undoStack.isNotEmpty(),
                        active = false,
                        onClick = onUndo
                    )
                    ToolboxIconButton(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        enabled = editorState.redoStack.isNotEmpty(),
                        active = false,
                        onClick = onRedo
                    )
                    val isHandScrollActive = stylusOnlyMode || editorState.activeTool == EditorTool.HAND
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(if (isHandScrollActive) ToolboxActiveBlue else ToolboxSurfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isHandScrollActive) ToolboxAccentBlue else ToolboxBorder,
                                shape = CircleShape
                            )
                            .combinedClickable(
                                onClick = onToggleStylusOnly,
                                onLongClick = onOpenStylusConfig
                            )
                            .padding(horizontal = 9.dp)
                            .testTag("toolbox_hand_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (isHandScrollActive) Icons.Rounded.PanTool else Icons.Rounded.TouchApp,
                            contentDescription = if (isHandScrollActive) {
                                "Hand Scroll ON (Finger scrolls, Stylus writes)"
                            } else {
                                "Hand Write ON (Finger & Stylus write)"
                            },
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isHandScrollActive) "Scroll" else "Write",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }

                    VerticalBarDivider()

                    ToolboxIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Pen",
                        active = editorState.activeTool == EditorTool.PEN,
                        onClick = {
                            if (editorState.activeTool == EditorTool.PEN) onOpenPenSettings()
                            else onSelectTool(EditorTool.PEN)
                        },
                        modifier = Modifier.testTag("toolbox_pen")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Brush,
                        contentDescription = "Creative brush",
                        active = editorState.activeTool == EditorTool.CREATIVE_BRUSH,
                        onClick = {
                            if (editorState.activeTool == EditorTool.CREATIVE_BRUSH) onOpenBrushSettings()
                            else onSelectTool(EditorTool.CREATIVE_BRUSH)
                        },
                        modifier = Modifier.testTag("toolbox_brush")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.BorderColor,
                        contentDescription = "Highlighter",
                        active = editorState.activeTool == EditorTool.HIGHLIGHTER,
                        onClick = {
                            if (editorState.activeTool == EditorTool.HIGHLIGHTER) onOpenPenSettings()
                            else onSelectTool(EditorTool.HIGHLIGHTER)
                        },
                        modifier = Modifier.testTag("toolbox_highlighter")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.AutoFixNormal,
                        contentDescription = "Eraser",
                        active = editorState.activeTool == EditorTool.ERASER,
                        onClick = {
                            if (editorState.activeTool == EditorTool.ERASER) onOpenEraserSettings()
                            else onSelectTool(EditorTool.ERASER)
                        },
                        modifier = Modifier.testTag("toolbox_eraser")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Album,
                        contentDescription = "Tape cover-up",
                        active = editorState.activeTool == EditorTool.TAPE,
                        onClick = {
                            if (editorState.activeTool == EditorTool.TAPE) onOpenTapeSettings()
                            else onSelectTool(EditorTool.TAPE)
                        },
                        modifier = Modifier.testTag("toolbox_tape")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Gesture,
                        contentDescription = "Lasso",
                        active = editorState.activeTool == EditorTool.LASSO,
                        onClick = {
                            if (editorState.activeTool == EditorTool.LASSO) onOpenLassoSettings()
                            else onSelectTool(EditorTool.LASSO)
                        },
                        modifier = Modifier.testTag("toolbox_lasso")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Category,
                        contentDescription = "Shapes",
                        active = editorState.activeTool == EditorTool.SHAPE,
                        onClick = {
                            if (editorState.activeTool == EditorTool.SHAPE) onOpenShapeSettings()
                            else onSelectTool(EditorTool.SHAPE)
                        },
                        modifier = Modifier.testTag("toolbox_shape")
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Image,
                        contentDescription = "Insert text annotation",
                        active = false,
                        onClick = onPickImage
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.TextFields,
                        contentDescription = "Text Box",
                        active = editorState.activeTool == EditorTool.TEXT_BOX,
                        onClick = { onSelectTool(EditorTool.TEXT_BOX) }
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.StickyNote2,
                        contentDescription = "Sticky Note",
                        active = editorState.activeTool == EditorTool.STICKY_NOTE,
                        onClick = { onSelectTool(EditorTool.STICKY_NOTE) }
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Straighten,
                        contentDescription = "Ruler",
                        active = editorState.rulerVisible,
                        onClick = onToggleRuler
                    )
                    ToolboxIconButton(
                        icon = Icons.Rounded.Flare,
                        contentDescription = "Laser pointer",
                        active = editorState.activeTool == EditorTool.LASER,
                        onClick = { onSelectTool(EditorTool.LASER) }
                    )
                }

                VerticalBarDivider()

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ToolboxSurfaceVariant)
                        .clickable(onClick = onToggleExpanded)
                        .testTag("toolbox_collapse_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse presets" else "Expand presets",
                        tint = ToolboxTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Collapsible Bottom Row: Contextual Presets Matching Active Tool
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(220, easing = KilonotesEasing)) + fadeIn(),
                exit = shrinkVertically(tween(180)) + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = ToolboxDivider, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Spacer(modifier = Modifier.width(6.dp))
                            when (editorState.activeTool) {
                                EditorTool.PEN, EditorTool.CREATIVE_BRUSH, EditorTool.HIGHLIGHTER -> {
                                    PenSubRow(
                                        editorState = editorState,
                                        onCycleLinePattern = onCycleLinePattern,
                                        onSelectColor = onSelectColor,
                                        onSelectThickness = onSelectThickness
                                    )
                                }
                                EditorTool.ERASER -> {
                                    EraserSubRow(
                                        eraserSize = editorState.eraserSize,
                                        onSelectSize = onSetEraserSize,
                                        onClearPage = onClearCurrentPage
                                    )
                                }
                                EditorTool.TAPE -> {
                                    TapeSubRow(
                                        editorState = editorState,
                                        onCycleStraightLine = onCycleTapeStraightLine,
                                        onSelectColor = onSetTapeColor,
                                        onSelectThickness = onSetTapeThickness,
                                        onToggleRevealAll = onToggleTapeRevealAll
                                    )
                                }
                                EditorTool.LASSO -> {
                                    LassoSubRow(
                                        editorState = editorState,
                                        onSelectMode = onSetLassoMode,
                                        onToggleLock = onToggleLockSelectedStrokes,
                                        onToggleScreenshot = { onToggleLassoScreenshot(!editorState.lassoTakeScreenshot) }
                                    )
                                }
                                EditorTool.SHAPE -> {
                                    ShapeSubRow(
                                        editorState = editorState,
                                        onSelectShape = onSelectShape,
                                        onSelectBorderColor = onSetShapeBorderColor
                                    )
                                }
                                EditorTool.TEXT_BOX -> {
                                    SubRowHintChip("Tap canvas to add text box")
                                    ColorDotRow(
                                        colors = QuickPaletteColors,
                                        activeHex = editorState.activeColorHex,
                                        onSelectColor = onSelectColor
                                    )
                                }
                                EditorTool.STICKY_NOTE -> {
                                    SubRowHintChip("Tap canvas to place sticky note")
                                }
                                EditorTool.LASER -> {
                                    SubRowHintChip("Laser pointer active")
                                }
                                EditorTool.HAND -> {
                                    SubRowHintChip("Hand pan & zoom active")
                                }
                            }
                        }

                        VerticalBarDivider()

                        // Contextual Tool Popover Trigger (bottom-right circle like screenshots)
                        val (triggerIcon, triggerAction, triggerDesc) = when (editorState.activeTool) {
                            EditorTool.PEN, EditorTool.HIGHLIGHTER -> Triple(Icons.Rounded.Edit, onOpenPenSettings, "Pen settings")
                            EditorTool.CREATIVE_BRUSH -> Triple(Icons.Rounded.Brush, onOpenBrushSettings, "Brush settings")
                            EditorTool.ERASER -> Triple(Icons.Rounded.AutoFixNormal, onOpenEraserSettings, "Eraser settings")
                            EditorTool.TAPE -> Triple(Icons.Rounded.Album, onOpenTapeSettings, "Tape settings")
                            EditorTool.LASSO -> Triple(Icons.Rounded.Gesture, onOpenLassoSettings, "Lasso settings")
                            EditorTool.SHAPE -> Triple(Icons.Rounded.Category, onOpenShapeSettings, "Shape settings")
                            else -> Triple(Icons.Rounded.Edit, onOpenStylusConfig, "Stylus settings")
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ToolboxSurfaceVariant)
                                .clickable(onClick = triggerAction)
                                .testTag("toolbox_active_popover_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = triggerIcon,
                                contentDescription = triggerDesc,
                                tint = ToolboxAccentBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PenSubRow(
    editorState: EditorState,
    onCycleLinePattern: () -> Unit,
    onSelectColor: (Long) -> Unit,
    onSelectThickness: (Float) -> Unit
) {
    Box(
        modifier = Modifier
            .width(34.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onCycleLinePattern),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.width(24.dp).height(4.dp)) {
            drawLine(
                color = ToolboxTextSecondary,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
                pathEffect = linePatternEffect(editorState.linePattern, 3f)
            )
        }
    }

    ColorDotRow(
        colors = QuickPaletteColors,
        activeHex = editorState.activeColorHex,
        onSelectColor = onSelectColor
    )

    QuickThicknessPresets.forEachIndexed { idx, preset ->
        val active = abs(editorState.strokeThickness - preset) < 4f
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable { onSelectThickness(preset) }
                .padding(horizontal = 2.dp)
        ) {
            Box(
                modifier = Modifier.width(26.dp).height(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height((2 + idx * 3).dp)
                        .clip(CircleShape)
                        .background(if (active) ToolboxTextPrimary else ToolboxTextSecondary)
                )
            }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (active) ToolboxAccentBlue else Color.Transparent)
            )
        }
    }
}

@Composable
private fun EraserSubRow(
    eraserSize: Int,
    onSelectSize: (Int) -> Unit,
    onClearPage: () -> Unit
) {
    val activePreset = EraserSizePresets.minByOrNull { abs(it - eraserSize) } ?: 2
    EraserSizePresets.forEachIndexed { idx, preset ->
        val active = activePreset == preset
        val circleDp = (18 + idx * 6).dp
        Box(
            modifier = Modifier
                .size(34.dp)
                .clickable { onSelectSize(preset) }
                .testTag("eraser_size_$preset"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(circleDp)
                    .clip(CircleShape)
                    .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) ToolboxAccentBlue else ToolboxTextSecondary.copy(alpha = 0.6f),
                        shape = CircleShape
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCheckerboard(cellPx = 6f)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClearPage)
            .testTag("eraser_clear_page_quick"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CleaningServices,
            contentDescription = "Clear current page",
            tint = ToolboxTextPrimary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun TapeSubRow(
    editorState: EditorState,
    onCycleStraightLine: () -> Unit,
    onSelectColor: (Long) -> Unit,
    onSelectThickness: (Float) -> Unit,
    onToggleRevealAll: () -> Unit
) {
    // Straight-line mode toggle wave icon
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (editorState.tapeStraightLine.name != "NEVER") ToolboxActiveBlue.copy(alpha = 0.5f) else Color.Transparent)
            .clickable(onClick = onCycleStraightLine)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Waves,
            contentDescription = "Tape straight line mode: ${editorState.tapeStraightLine.label}",
            tint = ToolboxTextPrimary,
            modifier = Modifier.size(18.dp)
        )
        if (editorState.tapeStraightLine.name != "NEVER") {
            Text(
                text = editorState.tapeStraightLine.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = ToolboxAccentBlue
            )
        }
    }

    ColorDotRow(
        colors = TapeQuickColors,
        activeHex = editorState.tapeColorHex,
        onSelectColor = onSelectColor
    )

    TapeThicknessPresets.forEachIndexed { idx, preset ->
        val active = abs(editorState.tapeThickness - preset) < 10f
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable { onSelectThickness(preset) }
                .padding(horizontal = 2.dp)
        ) {
            Box(
                modifier = Modifier.width(26.dp).height(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height((3 + idx * 3).dp)
                        .clip(CircleShape)
                        .background(if (active) ToolboxTextPrimary else ToolboxTextSecondary)
                )
            }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (active) ToolboxAccentBlue else Color.Transparent)
            )
        }
    }

    // Dark tape pill preview
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(editorState.tapeColorHex))
            .border(1.dp, ToolboxBorder, RoundedCornerShape(12.dp))
    )

    // Eye reveal-all toggle
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (editorState.tapeRevealedAll) ToolboxActiveBlue else Color.Transparent)
            .clickable(onClick = onToggleRevealAll)
            .testTag("tape_reveal_all_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (editorState.tapeRevealedAll) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            contentDescription = if (editorState.tapeRevealedAll) "Hide tape" else "Reveal all tape",
            tint = ToolboxTextPrimary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun LassoSubRow(
    editorState: EditorState,
    onSelectMode: (LassoMode) -> Unit,
    onToggleLock: () -> Unit,
    onToggleScreenshot: () -> Unit
) {
    // Freeform dashed circle
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable { onSelectMode(LassoMode.FREEFORM) }
            .testTag("lasso_mode_freeform"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            drawCircle(
                color = if (editorState.lassoMode == LassoMode.FREEFORM) ToolboxAccentBlue else ToolboxTextPrimary,
                style = Stroke(
                    width = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                )
            )
        }
    }

    // Rectangle dashed box
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onSelectMode(LassoMode.RECTANGLE) }
            .testTag("lasso_mode_rectangle"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.width(20.dp).height(16.dp)) {
            drawRoundRect(
                color = if (editorState.lassoMode == LassoMode.RECTANGLE) ToolboxAccentBlue else ToolboxTextPrimary,
                cornerRadius = CornerRadius(3f, 3f),
                style = Stroke(
                    width = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                )
            )
        }
    }

    // Lock / Unlock selected strokes
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleLock)
            .testTag("lasso_lock_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            drawCircle(
                color = ToolboxTextPrimary.copy(alpha = 0.7f),
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                )
            )
        }
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Lock or unlock selected strokes",
            tint = ToolboxTextPrimary,
            modifier = Modifier.size(13.dp)
        )
    }

    // Screenshot mode toggle
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (editorState.lassoTakeScreenshot) ToolboxActiveBlue else Color.Transparent)
            .clickable(onClick = onToggleScreenshot)
            .testTag("lasso_screenshot_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CropFree,
            contentDescription = "Lasso screenshot toggle",
            tint = ToolboxTextPrimary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ShapeSubRow(
    editorState: EditorState,
    onSelectShape: (ShapeType) -> Unit,
    onSelectBorderColor: (Long) -> Unit
) {
    QuickShapeChoices.forEach { shape ->
        val active = editorState.activeShapeType == shape
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (active) ToolboxActiveBlue.copy(alpha = 0.55f) else Color.Transparent)
                .clickable { onSelectShape(shape) },
            contentAlignment = Alignment.Center
        ) {
            ShapeIconPreview(
                shapeType = shape,
                tint = if (active) ToolboxAccentBlue else ToolboxTextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    ColorDotRow(
        colors = ShapeQuickColors,
        activeHex = editorState.shapeBorderColorHex,
        onSelectColor = onSelectBorderColor
    )
}

@Composable
private fun ColorDotRow(
    colors: List<Long>,
    activeHex: Long,
    onSelectColor: (Long) -> Unit
) {
    colors.forEach { hex ->
        val active = activeHex == hex
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable { onSelectColor(hex) }
                .padding(horizontal = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) ToolboxTextPrimary else Color(0xFF475569),
                        shape = CircleShape
                    )
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (active) ToolboxAccentBlue else Color.Transparent)
            )
        }
    }
}

@Composable
private fun SubRowHintChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = ToolboxTextSecondary,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ToolboxIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (active) ToolboxActiveBlue else Color.Transparent,
        animationSpec = tween(160),
        label = "tool_bg"
    )
    val tint = when {
        !enabled -> ToolboxTextSecondary.copy(alpha = 0.35f)
        active -> Color.White
        else -> ToolboxTextPrimary.copy(alpha = 0.88f)
    }

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        enabled = enabled,
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier.clickable(enabled = enabled, onClick = onClick)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun VerticalBarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(22.dp)
            .background(ToolboxDivider)
    )
}

@Composable
fun PenSettingsPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onSelectPenStyle: (PenStyle) -> Unit,
    onCycleLinePattern: () -> Unit,
    onToggleHoldShape: (Boolean) -> Unit,
    onToggleScribbleErase: (Boolean) -> Unit,
    onToggleCircleLasso: (Boolean) -> Unit,
    onThicknessChange: (Float) -> Unit,
    onPressureChange: (Int) -> Unit,
    onStabilizationChange: (Int) -> Unit,
    onSelectColor: (Long) -> Unit
) {
    PopoverDialogShell(
        title = "Pen",
        testTag = "pen_settings_popover",
        onDismiss = onDismiss
    ) {
        StrokePreviewCard(
            colorHex = editorState.activeColorHex,
            strokeWidth = editorState.strokeThickness,
            penStyle = editorState.penStyle,
            brushType = null,
            linePattern = editorState.linePattern
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PenStyle.entries.forEach { style ->
                val active = style == editorState.penStyle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) ToolboxActiveBlue.copy(alpha = 0.55f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (active) ToolboxAccentBlue.copy(alpha = 0.6f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectPenStyle(style) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when (style) {
                            PenStyle.FOUNTAIN -> Icons.Rounded.Edit
                            PenStyle.BALL -> Icons.Rounded.BorderColor
                            PenStyle.CALLIGRAPHY -> Icons.Rounded.Brush
                        },
                        contentDescription = style.label,
                        tint = if (active) Color.White else ToolboxTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else ToolboxTextSecondary
                    )
                }
            }
        }

        PopoverRow(label = "Line type") {
            LinePatternPillButton(
                pattern = editorState.linePattern,
                onClick = onCycleLinePattern
            )
        }

        PopoverSwitchRow("Hold to draw shape", editorState.holdToDrawShape, onToggleHoldShape)
        PopoverSwitchRow("Scribble to erase", editorState.scribbleToErase, onToggleScribbleErase)
        PopoverSwitchRow("Circle to lasso", editorState.circleToLasso, onToggleCircleLasso)

        PopoverSliderBlock(
            label = "Thickness",
            valueText = "${editorState.strokeThickness.roundToInt()}",
            value = editorState.strokeThickness,
            valueRange = 2f..60f,
            onValueChange = onThicknessChange,
            onStepDown = { onThicknessChange(editorState.strokeThickness - 2f) },
            onStepUp = { onThicknessChange(editorState.strokeThickness + 2f) }
        )

        if (editorState.penStyle == PenStyle.FOUNTAIN) {
            PopoverStepperRow(
                label = "Pressure sensitivity",
                value = editorState.pressureSensitivity,
                onDecrement = { onPressureChange(editorState.pressureSensitivity - 1) },
                onIncrement = { onPressureChange(editorState.pressureSensitivity + 1) }
            )
        }

        PopoverStepperRow(
            label = "Stabilization",
            value = editorState.stabilization,
            onDecrement = { onStabilizationChange(editorState.stabilization - 1) },
            onIncrement = { onStabilizationChange(editorState.stabilization + 1) }
        )

        PopoverColorPalette(
            activeColorHex = editorState.activeColorHex,
            onSelectColor = onSelectColor
        )
    }
}

@Composable
fun CreativeBrushPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onSelectBrushType: (CreativeBrushType) -> Unit,
    onCycleLinePattern: () -> Unit,
    onToggleHoldShape: (Boolean) -> Unit,
    onToggleScribbleErase: (Boolean) -> Unit,
    onThicknessChange: (Float) -> Unit,
    onStabilizationChange: (Int) -> Unit,
    onSelectColor: (Long) -> Unit
) {
    PopoverDialogShell(
        title = "Creative brush",
        testTag = "brush_settings_popover",
        onDismiss = onDismiss
    ) {
        StrokePreviewCard(
            colorHex = editorState.activeColorHex,
            strokeWidth = editorState.strokeThickness,
            penStyle = PenStyle.BALL,
            brushType = editorState.brushType,
            linePattern = editorState.linePattern
        )

        PopoverRow(label = "Brush type (${editorState.brushType.label})") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CreativeBrushType.entries.forEach { bType ->
                    val active = bType == editorState.brushType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ToolboxActiveBlue else ToolboxSurfaceVariant)
                            .clickable { onSelectBrushType(bType) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = bType.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else ToolboxTextSecondary
                        )
                    }
                }
            }
        }

        PopoverRow(label = "Line type") {
            LinePatternPillButton(
                pattern = editorState.linePattern,
                onClick = onCycleLinePattern
            )
        }

        PopoverSwitchRow("Hold to draw shape", editorState.holdToDrawShape, onToggleHoldShape)
        PopoverSwitchRow("Scribble to erase", editorState.scribbleToErase, onToggleScribbleErase)

        PopoverSliderBlock(
            label = "Thickness",
            valueText = "${editorState.strokeThickness.roundToInt()}",
            value = editorState.strokeThickness,
            valueRange = 4f..100f,
            onValueChange = onThicknessChange,
            onStepDown = { onThicknessChange(editorState.strokeThickness - 4f) },
            onStepUp = { onThicknessChange(editorState.strokeThickness + 4f) }
        )

        PopoverStepperRow(
            label = "Stabilization",
            value = editorState.stabilization,
            onDecrement = { onStabilizationChange(editorState.stabilization - 1) },
            onIncrement = { onStabilizationChange(editorState.stabilization + 1) }
        )

        PopoverColorPalette(
            activeColorHex = editorState.activeColorHex,
            onSelectColor = onSelectColor
        )
    }
}

@Composable
fun EraserSettingsPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onSetSize: (Int) -> Unit,
    onToggleEraseEntire: (Boolean) -> Unit,
    onToggleEraseLocked: (Boolean) -> Unit,
    onToggleAutoDeselect: (Boolean) -> Unit,
    onToggleFilter: (CanvasObjectFilter) -> Unit,
    onClearCurrentPage: () -> Unit
) {
    PopoverDialogShell(
        title = "Eraser",
        testTag = "eraser_settings_popover",
        onDismiss = onDismiss
    ) {
        // Preview Card with proportional checkerboard dot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF353942)),
            contentAlignment = Alignment.Center
        ) {
            val dotDp = (16 + editorState.eraserSize * 4).dp
            Box(
                modifier = Modifier
                    .size(dotDp)
                    .clip(CircleShape)
                    .border(2.5.dp, ToolboxAccentBlue, CircleShape)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCheckerboard(cellPx = 7f)
                }
            }
        }

        PopoverSwitchRow("Erase entire object", editorState.eraseEntireObject, onToggleEraseEntire)
        PopoverSwitchRow("Erase locked objects", editorState.eraseLockedObjects, onToggleEraseLocked)
        PopoverSwitchRow("Auto deselect", editorState.eraserAutoDeselect, onToggleAutoDeselect)

        ObjectFilterToggleRow(
            title = "Erase the following",
            selectedFilters = editorState.eraserFilter,
            onToggleFilter = onToggleFilter
        )

        PopoverSliderBlock(
            label = "Size",
            valueText = "${editorState.eraserSize}",
            value = editorState.eraserSize.toFloat(),
            valueRange = 1f..10f,
            onValueChange = { onSetSize(it.roundToInt()) },
            onStepDown = { onSetSize(editorState.eraserSize - 1) },
            onStepUp = { onSetSize(editorState.eraserSize + 1) }
        )

        TextButton(
            onClick = {
                onClearCurrentPage()
                onDismiss()
            },
            modifier = Modifier.testTag("eraser_clear_page_popover")
        ) {
            Text(
                text = "Clear current page",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFFCA5A5)
            )
        }
    }
}

@Composable
fun TapeSettingsPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onCycleStraightLine: () -> Unit,
    onTogglePattern: (Boolean) -> Unit,
    onThicknessChange: (Float) -> Unit,
    onSelectColor: (Long) -> Unit
) {
    val curvePoints = remember {
        (0..28).map { i ->
            val t = i / 28f
            val x = 0.16f + t * 0.68f
            val y = 0.52f - kotlin.math.sin(t * Math.PI * 1.45).toFloat() * 0.18f
            PointData(x, y, pressure = 1f)
        }
    }

    PopoverDialogShell(
        title = "Tape",
        testTag = "tape_settings_popover",
        onDismiss = onDismiss
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF353942))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawStyledStroke(
                    points = curvePoints,
                    colorHex = editorState.tapeColorHex,
                    strokeWidth = (editorState.tapeThickness * 0.45f).coerceIn(10f, 34f),
                    isTape = true,
                    tapePattern = editorState.tapePattern
                )
            }
        }

        PopoverRow(label = "Draw straight line") {
            Surface(
                shape = CircleShape,
                color = ToolboxSurfaceVariant,
                modifier = Modifier.clickable(onClick = onCycleStraightLine)
            ) {
                Text(
                    text = editorState.tapeStraightLine.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = ToolboxTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        PopoverSwitchRow("Pattern", editorState.tapePattern, onTogglePattern)

        PopoverSliderBlock(
            label = "Thickness",
            valueText = "${editorState.tapeThickness.roundToInt()}",
            value = editorState.tapeThickness,
            valueRange = 10f..80f,
            onValueChange = onThicknessChange,
            onStepDown = { onThicknessChange(editorState.tapeThickness - 5f) },
            onStepUp = { onThicknessChange(editorState.tapeThickness + 5f) }
        )

        PopoverColorPalette(
            activeColorHex = editorState.tapeColorHex,
            onSelectColor = onSelectColor
        )
    }
}

@Composable
fun LassoSettingsPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onSelectMode: (LassoMode) -> Unit,
    onToggleSelectLocked: (Boolean) -> Unit,
    onToggleScreenshot: (Boolean) -> Unit,
    onToggleFullSelection: (Boolean) -> Unit,
    onToggleFilter: (CanvasObjectFilter) -> Unit
) {
    val curvePoints = remember {
        (0..28).map { i ->
            val t = i / 28f
            val x = 0.22f + t * 0.56f
            val y = 0.52f - kotlin.math.sin(t * Math.PI * 1.65).toFloat() * 0.16f
            PointData(x, y, pressure = 0.8f)
        }
    }

    PopoverDialogShell(
        title = "Lasso",
        testTag = "lasso_settings_popover",
        onDismiss = onDismiss
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF353942))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawStyledStroke(
                    points = curvePoints,
                    colorHex = 0xFFFFFFFFL,
                    strokeWidth = 14f,
                    penStyle = PenStyle.BALL
                )
                val dash = Stroke(
                    width = 4f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                )
                if (editorState.lassoMode == LassoMode.RECTANGLE) {
                    drawRoundRect(
                        color = ToolboxAccentBlue,
                        topLeft = Offset(size.width * 0.16f, size.height * 0.2f),
                        size = Size(size.width * 0.68f, size.height * 0.6f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = dash
                    )
                } else {
                    drawOval(
                        color = ToolboxAccentBlue,
                        topLeft = Offset(size.width * 0.15f, size.height * 0.18f),
                        size = Size(size.width * 0.7f, size.height * 0.64f),
                        style = dash
                    )
                }
            }
        }

        // Segmented Freeform / Rectangle switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            LassoMode.entries.forEach { mode ->
                val active = mode == editorState.lassoMode
                Surface(
                    shape = CircleShape,
                    color = if (active) ToolboxActiveBlue.copy(alpha = 0.65f) else Color.Transparent,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (active) ToolboxAccentBlue.copy(alpha = 0.7f) else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelectMode(mode) }
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color(0xFF93C5FD) else ToolboxTextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                    )
                }
            }
        }

        PopoverSwitchRow("Select locked objects", editorState.lassoSelectLocked, onToggleSelectLocked)
        PopoverSwitchRow("Take screenshot", editorState.lassoTakeScreenshot, onToggleScreenshot)
        PopoverSwitchRow("Full selection only", editorState.lassoFullSelectionOnly, onToggleFullSelection)

        ObjectFilterToggleRow(
            title = "Select the following",
            selectedFilters = editorState.lassoFilter,
            onToggleFilter = onToggleFilter
        )
    }
}

private enum class ShapeSubEditor {
    NONE,
    LINE_TYPE,
    BORDER_WIDTH,
    CORNER_RADIUS,
    BORDER_COLOR,
    FILL_COLOR
}

@Composable
fun ShapeSettingsPopover(
    editorState: EditorState,
    onDismiss: () -> Unit,
    onSelectShape: (ShapeType) -> Unit,
    onSelectLinePattern: (LinePattern) -> Unit,
    onSetBorderWidth: (Float) -> Unit,
    onSetCornerRadius: (Float) -> Unit,
    onSetBorderColor: (Long) -> Unit,
    onSetBorderOpacity: (Float) -> Unit,
    onSetFillColor: (Long) -> Unit,
    onSetFillOpacity: (Float) -> Unit
) {
    val initialPage = if (ShapeType.entries.indexOf(editorState.activeShapeType) >= 18) 1 else 0
    var gridPage by remember { mutableIntStateOf(initialPage) }
    var activeSubEditor by remember { mutableStateOf(ShapeSubEditor.NONE) }

    val page1Shapes = remember { ShapeType.entries.take(18) }
    val page2Shapes = remember { ShapeType.entries.drop(18) }
    val visibleShapes = if (gridPage == 0) page1Shapes else page2Shapes

    PopoverDialogShell(
        title = "Shape",
        testTag = "shape_settings_popover",
        onDismiss = onDismiss
    ) {
        // Live Shape Preview Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF353942)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(68.dp)) {
                drawShapeVector(
                    ShapeData(
                        id = "preview",
                        type = editorState.activeShapeType,
                        startX = 0.08f,
                        startY = 0.08f,
                        endX = 0.92f,
                        endY = 0.92f,
                        colorHex = editorState.shapeBorderColorHex,
                        strokeWidth = (editorState.shapeBorderWidth * 0.4f).coerceIn(2f, 18f),
                        borderOpacity = editorState.shapeBorderOpacity,
                        fillColorHex = editorState.shapeFillColorHex,
                        fillOpacity = editorState.shapeFillOpacity,
                        cornerRadiusRatio = editorState.shapeCornerRadiusRatio,
                        linePattern = editorState.shapeLinePattern
                    )
                )
            }
        }

        // 6-column icon grid (18 on page 1, 14 on page 2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            visibleShapes.chunked(6).forEach { rowShapes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0 until 6) {
                        val shape = rowShapes.getOrNull(col)
                        if (shape != null) {
                            val selected = shape == editorState.activeShapeType
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ToolboxActiveBlue.copy(alpha = 0.6f) else Color.Transparent)
                                    .clickable { onSelectShape(shape) },
                                contentAlignment = Alignment.Center
                            ) {
                                ShapeIconPreview(
                                    shapeType = shape,
                                    tint = if (selected) Color(0xFF93C5FD) else ToolboxTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
        }

        // Pager dots (tap to switch page 1 / page 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            (0..1).forEach { pageIdx ->
                val active = gridPage == pageIdx
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { gridPage = pageIdx },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (active) ToolboxAccentBlue else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (active) ToolboxAccentBlue else ToolboxTextSecondary,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Line type
        PopoverRow(label = "Line type") {
            LinePatternPillButton(
                pattern = editorState.shapeLinePattern,
                onClick = {
                    activeSubEditor = if (activeSubEditor == ShapeSubEditor.LINE_TYPE) ShapeSubEditor.NONE else ShapeSubEditor.LINE_TYPE
                }
            )
        }
        AnimatedVisibility(visible = activeSubEditor == ShapeSubEditor.LINE_TYPE) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2D333E),
                modifier = Modifier.fillMaxWidth().border(1.dp, ToolboxBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinePattern.entries.forEach { pat ->
                        val active = pat == editorState.shapeLinePattern
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ToolboxActiveBlue.copy(alpha = 0.5f) else Color.Transparent)
                                .clickable {
                                    onSelectLinePattern(pat)
                                    activeSubEditor = ShapeSubEditor.NONE
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pat.label, style = MaterialTheme.typography.labelMedium, color = ToolboxTextPrimary)
                            Canvas(modifier = Modifier.width(64.dp).height(6.dp)) {
                                drawLine(
                                    color = if (active) ToolboxAccentBlue else ToolboxTextPrimary,
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 3.5f,
                                    cap = StrokeCap.Round,
                                    pathEffect = linePatternEffect(pat, 3.5f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Border width
        PopoverRow(label = "Border width") {
            Surface(
                shape = CircleShape,
                color = ToolboxSurfaceVariant,
                modifier = Modifier.clickable {
                    activeSubEditor = if (activeSubEditor == ShapeSubEditor.BORDER_WIDTH) ShapeSubEditor.NONE else ShapeSubEditor.BORDER_WIDTH
                }
            ) {
                Text(
                    text = "${editorState.shapeBorderWidth.roundToInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ToolboxTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
        AnimatedVisibility(visible = activeSubEditor == ShapeSubEditor.BORDER_WIDTH) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2D333E),
                modifier = Modifier.fillMaxWidth().border(1.dp, ToolboxBorder, RoundedCornerShape(14.dp))
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    PopoverSliderBlock(
                        label = "Border width",
                        valueText = "${editorState.shapeBorderWidth.roundToInt()}",
                        value = editorState.shapeBorderWidth,
                        valueRange = 1f..50f,
                        onValueChange = onSetBorderWidth,
                        onStepDown = { onSetBorderWidth(editorState.shapeBorderWidth - 2f) },
                        onStepUp = { onSetBorderWidth(editorState.shapeBorderWidth + 2f) }
                    )
                }
            }
        }

        // Corner radius
        PopoverRow(label = "Corner radius") {
            Surface(
                shape = CircleShape,
                color = ToolboxSurfaceVariant,
                modifier = Modifier.clickable {
                    activeSubEditor = if (activeSubEditor == ShapeSubEditor.CORNER_RADIUS) ShapeSubEditor.NONE else ShapeSubEditor.CORNER_RADIUS
                }
            ) {
                Text(
                    text = "${(editorState.shapeCornerRadiusRatio * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = ToolboxTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
        AnimatedVisibility(visible = activeSubEditor == ShapeSubEditor.CORNER_RADIUS) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2D333E),
                modifier = Modifier.fillMaxWidth().border(1.dp, ToolboxBorder, RoundedCornerShape(14.dp))
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    PopoverSliderBlock(
                        label = "Corner radius",
                        valueText = "${(editorState.shapeCornerRadiusRatio * 100f).roundToInt()}%",
                        value = editorState.shapeCornerRadiusRatio * 100f,
                        valueRange = 0f..50f,
                        onValueChange = { onSetCornerRadius(it / 100f) },
                        onStepDown = { onSetCornerRadius(editorState.shapeCornerRadiusRatio - 0.05f) },
                        onStepUp = { onSetCornerRadius(editorState.shapeCornerRadiusRatio + 0.05f) }
                    )
                }
            }
        }

        // Border color
        PopoverRow(label = "Border color") {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(editorState.shapeBorderColorHex).copy(alpha = editorState.shapeBorderOpacity))
                    .border(1.dp, ToolboxBorder, CircleShape)
                    .clickable {
                        activeSubEditor = if (activeSubEditor == ShapeSubEditor.BORDER_COLOR) ShapeSubEditor.NONE else ShapeSubEditor.BORDER_COLOR
                    }
            )
        }
        AnimatedVisibility(visible = activeSubEditor == ShapeSubEditor.BORDER_COLOR) {
            ColorAndOpacityCard(
                colorHex = editorState.shapeBorderColorHex,
                opacity = editorState.shapeBorderOpacity,
                onSelectColor = onSetBorderColor,
                onOpacityChange = onSetBorderOpacity
            )
        }

        // Fill color
        PopoverRow(label = "Fill color") {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(editorState.shapeFillColorHex).copy(alpha = editorState.shapeFillOpacity.coerceAtLeast(0.15f)))
                    .border(1.dp, ToolboxBorder, CircleShape)
                    .clickable {
                        activeSubEditor = if (activeSubEditor == ShapeSubEditor.FILL_COLOR) ShapeSubEditor.NONE else ShapeSubEditor.FILL_COLOR
                    }
            )
        }
        AnimatedVisibility(visible = activeSubEditor == ShapeSubEditor.FILL_COLOR) {
            ColorAndOpacityCard(
                colorHex = editorState.shapeFillColorHex,
                opacity = editorState.shapeFillOpacity,
                onSelectColor = {
                    onSetFillColor(it)
                    if (editorState.shapeFillOpacity < 0.05f) onSetFillOpacity(0.35f)
                },
                onOpacityChange = onSetFillOpacity
            )
        }
    }
}

@Composable
private fun ColorAndOpacityCard(
    colorHex: Long,
    opacity: Float,
    onSelectColor: (Long) -> Unit,
    onOpacityChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF2D333E),
        modifier = Modifier.fillMaxWidth().border(1.dp, ToolboxBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PopoverColorPalette(
                activeColorHex = colorHex,
                onSelectColor = onSelectColor
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Opacity", style = MaterialTheme.typography.bodySmall, color = ToolboxTextPrimary)
                Text("${(opacity * 100f).roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = ToolboxTextSecondary)
            }
            Slider(
                value = opacity,
                onValueChange = onOpacityChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color(colorHex),
                    inactiveTrackColor = ToolboxSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun ShapeIconPreview(
    shapeType: ShapeType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val colorHex = tint.toArgb().toLong() and 0xFFFFFFFFL
    Canvas(modifier = modifier) {
        drawShapeVector(
            ShapeData(
                id = "icon_${shapeType.name}",
                type = shapeType,
                startX = 0.1f,
                startY = 0.1f,
                endX = 0.9f,
                endY = 0.9f,
                colorHex = colorHex,
                strokeWidth = 3f
            )
        )
    }
}

@Composable
private fun ObjectFilterToggleRow(
    title: String,
    selectedFilters: Set<CanvasObjectFilter>,
    onToggleFilter: (CanvasObjectFilter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = ToolboxTextPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CanvasObjectFilter.entries.forEach { filter ->
                val active = filter in selectedFilters
                val icon = when (filter) {
                    CanvasObjectFilter.PEN -> Icons.Rounded.Edit
                    CanvasObjectFilter.BRUSH -> Icons.Rounded.Brush
                    CanvasObjectFilter.HIGHLIGHTER -> Icons.Rounded.BorderColor
                    CanvasObjectFilter.TAPE -> Icons.Rounded.Album
                    CanvasObjectFilter.SHAPE -> Icons.Rounded.Category
                    CanvasObjectFilter.TEXT -> Icons.Rounded.TextFields
                    CanvasObjectFilter.STICKY -> Icons.Rounded.StickyNote2
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (active) ToolboxActiveBlue.copy(alpha = 0.55f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (active) ToolboxAccentBlue.copy(alpha = 0.65f) else ToolboxBorder,
                            shape = CircleShape
                        )
                        .clickable { onToggleFilter(filter) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = filter.label,
                        tint = if (active) Color(0xFF93C5FD) else ToolboxTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LinePatternPillButton(
    pattern: LinePattern,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = ToolboxSurfaceVariant,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.width(28.dp).height(4.dp)) {
                drawLine(
                    color = ToolboxTextPrimary,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                    pathEffect = linePatternEffect(pattern, 3.5f)
                )
            }
        }
    }
}

@Composable
private fun PopoverDialogShell(
    title: String,
    testTag: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
                .testTag(testTag)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ToolboxTextPrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.CenterEnd)
                            .clip(CircleShape)
                            .background(ToolboxSurfaceVariant)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ToolboxTextPrimary, modifier = Modifier.size(16.dp))
                    }
                }
                content()
            }
        }
    }
}

@Composable
private fun PopoverSliderBlock(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onStepDown: () -> Unit,
    onStepUp: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = ToolboxTextPrimary)
            Text(valueText, style = MaterialTheme.typography.bodyMedium, color = ToolboxTextSecondary)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onStepDown, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = ToolboxTextPrimary, modifier = Modifier.size(16.dp))
            }
            Slider(
                value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = ToolboxAccentBlue,
                    activeTrackColor = ToolboxAccentBlue,
                    inactiveTrackColor = ToolboxSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onStepUp, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = ToolboxTextPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

private fun DrawScope.drawCheckerboard(cellPx: Float) {
    val cols = (size.width / cellPx).toInt() + 1
    val rows = (size.height / cellPx).toInt() + 1
    for (r in 0..rows) {
        for (c in 0..cols) {
            val isLight = (r + c) % 2 == 0
            drawRect(
                color = if (isLight) Color(0xFFE2E8F0) else Color(0xFF94A3B8),
                topLeft = Offset(c * cellPx, r * cellPx),
                size = Size(cellPx, cellPx)
            )
        }
    }
}

@Composable
private fun StrokePreviewCard(
    colorHex: Long,
    strokeWidth: Float,
    penStyle: PenStyle,
    brushType: CreativeBrushType?,
    linePattern: LinePattern
) {
    val curvePoints = remember {
        (0..28).map { i ->
            val t = i / 28f
            val x = 0.16f + t * 0.68f
            val y = 0.52f - kotlin.math.sin(t * Math.PI * 1.65).toFloat() * 0.25f
            val p = kotlin.math.sin(t * Math.PI).toFloat().coerceIn(0.25f, 1.0f)
            PointData(x, y, pressure = p)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF353942))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawStyledStroke(
                points = curvePoints,
                colorHex = colorHex,
                strokeWidth = strokeWidth.coerceIn(4f, 38f),
                isHighlighter = false,
                penStyle = penStyle,
                brushType = brushType,
                linePattern = linePattern
            )
        }
    }
}

@Composable
private fun PopoverRow(
    label: String,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ToolboxTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}

@Composable
private fun PopoverSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    PopoverRow(label = label) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1E293B),
                checkedTrackColor = ToolboxAccentBlue,
                uncheckedThumbColor = ToolboxTextSecondary,
                uncheckedTrackColor = ToolboxSurfaceVariant
            )
        )
    }
}

@Composable
private fun PopoverStepperRow(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    PopoverRow(label = label) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(ToolboxSurfaceVariant)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                tint = ToolboxTextPrimary,
                modifier = Modifier.size(18.dp).clickable(onClick = onDecrement)
            )
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelLarge,
                color = ToolboxTextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                tint = ToolboxTextPrimary,
                modifier = Modifier.size(18.dp).clickable(onClick = onIncrement)
            )
        }
    }
}

@Composable
private fun PopoverColorPalette(
    activeColorHex: Long,
    onSelectColor: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Color", style = MaterialTheme.typography.bodyMedium, color = ToolboxTextPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PopoverPaletteColors.forEach { hex ->
                val selected = hex == activeColorHex
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) ToolboxAccentBlue else Color(0xFF4B5563),
                            shape = CircleShape
                        )
                        .clickable { onSelectColor(hex) }
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                        )
                    )
                    .clickable { onSelectColor(0xFF3B82F6L) }
            )
        }
    }
}

@Composable
fun StylusButtonConfigModal(
    stylusOnlyMode: Boolean,
    universalStylusMode: Boolean,
    primaryAction: StylusButtonAction,
    secondaryAction: StylusButtonAction,
    lastHardwareEventLabel: String?,
    lastTouchDiagnosticLabel: String?,
    onDismiss: () -> Unit,
    onToggleStylusOnly: () -> Unit,
    onToggleUniversalStylus: () -> Unit,
    onSelectPrimaryAction: (StylusButtonAction) -> Unit,
    onSelectSecondaryAction: (StylusButtonAction) -> Unit,
    onTestPrimary: () -> Unit,
    onTestSecondary: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
                .testTag("stylus_config_modal")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stylus, Finger & Palm Controls",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ToolboxTextPrimary
                        )
                        Text(
                            text = "Separate active stylus, finger scrolling, and palm touches",
                            style = MaterialTheme.typography.bodySmall,
                            color = ToolboxTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ToolboxSurfaceVariant)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ToolboxTextPrimary, modifier = Modifier.size(16.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ToolboxSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Touch Sensor: ${lastTouchDiagnosticLabel ?: "Ready (write or touch canvas to inspect)"}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ToolboxAccentBlue
                        )
                        Text(
                            text = lastHardwareEventLabel
                                ?: "Pen Button: Press stylus barrel button (hover or touch) to test.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ToolboxTextPrimary
                        )
                    }
                }

                PopoverSwitchRow(
                    label = "Hand Scroll Only (Stylus Writes)",
                    checked = stylusOnlyMode,
                    onCheckedChange = { onToggleStylusOnly() }
                )

                PopoverSwitchRow(
                    label = "Universal Fine-Tip Pen Mode",
                    checked = universalStylusMode,
                    onCheckedChange = { onToggleUniversalStylus() }
                )

                HorizontalDivider(color = ToolboxDivider)

                Text(
                    text = "Button 1 — Primary Stylus Button",
                    style = MaterialTheme.typography.labelLarge,
                    color = ToolboxAccentBlue
                )
                listOf(
                    StylusButtonAction.CYCLE_TOOLS,
                    StylusButtonAction.TOGGLE_PEN_ERASER,
                    StylusButtonAction.UNDO,
                    StylusButtonAction.NONE
                ).forEach { action ->
                    StylusActionOptionRow(
                        label = action.label,
                        selected = action == primaryAction,
                        onClick = { onSelectPrimaryAction(action) }
                    )
                }

                HorizontalDivider(color = ToolboxDivider)

                Text(
                    text = "Button 2 — Secondary / Side Button",
                    style = MaterialTheme.typography.labelLarge,
                    color = ToolboxAccentBlue
                )
                listOf(
                    StylusButtonAction.NEXT_PAGE,
                    StylusButtonAction.PREV_PAGE,
                    StylusButtonAction.CYCLE_TOOLS,
                    StylusButtonAction.NONE
                ).forEach { action ->
                    StylusActionOptionRow(
                        label = action.label,
                        selected = action == secondaryAction,
                        onClick = { onSelectSecondaryAction(action) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTestPrimary,
                        colors = ButtonDefaults.buttonColors(containerColor = ToolboxSurfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test Tool Btn", fontSize = 12.sp, color = ToolboxTextPrimary)
                    }
                    Button(
                        onClick = onTestSecondary,
                        colors = ButtonDefaults.buttonColors(containerColor = ToolboxActiveBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test Page Btn", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun StylusActionOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) ToolboxActiveBlue.copy(alpha = 0.45f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) ToolboxAccentBlue else ToolboxDivider,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (selected) ToolboxAccentBlue else ToolboxSurfaceVariant)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) Color.White else ToolboxTextSecondary
        )
    }
}
