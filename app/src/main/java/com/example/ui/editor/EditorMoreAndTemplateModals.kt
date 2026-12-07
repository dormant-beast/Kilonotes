package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.NoteModel
import com.example.data.NotePage
import com.example.data.PageSizePreset
import com.example.data.PaperTemplate
import com.example.data.PaperTone
import com.example.data.TemplateCategory
import com.example.ui.components.NoteThumbnailPreview
import com.example.ui.components.drawPaperTemplate
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val ActionTileBg = Color(0xFF21324B)
private val TemplateAccentBlue = Color(0xFF60A5FA)
private val TemplateCardSurface = Color(0xFF313846)

@Composable
fun EditorMoreMenuModal(
    note: NoteModel,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onRename: () -> Unit,
    onGoToPage: () -> Unit,
    onMove: () -> Unit,
    onCopy: () -> Unit,
    onChangeTemplate: () -> Unit,
    onScrollAndLayout: () -> Unit,
    onStylusAndFinger: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
                .testTag("editor_more_menu_modal")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Note Info Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NoteThumbnailPreview(
                        note = note,
                        modifier = Modifier
                            .width(68.dp)
                            .height(50.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${note.pages.size} pages",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = "Modified: ${dateFmt.format(Date(note.updatedAt))}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Created: ${dateFmt.format(Date(note.createdAt))}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick Action Tile Row (Share, Export, Rename, Go to page, Move, Copy)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MoreMenuSquareTile(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        onClick = {
                            onDismiss()
                            onShare()
                        }
                    )
                    MoreMenuSquareTile(
                        icon = Icons.Rounded.IosShare,
                        label = "Export",
                        onClick = {
                            onDismiss()
                            onExport()
                        }
                    )
                    MoreMenuSquareTile(
                        icon = Icons.Rounded.Edit,
                        label = "Rename",
                        onClick = {
                            onDismiss()
                            onRename()
                        }
                    )
                    MoreMenuSquareTile(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        label = "Go to page",
                        onClick = {
                            onDismiss()
                            onGoToPage()
                        }
                    )
                    MoreMenuSquareTile(
                        icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                        label = "Move",
                        onClick = {
                            onDismiss()
                            onMove()
                        }
                    )
                    MoreMenuSquareTile(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy",
                        onClick = {
                            onDismiss()
                            onCopy()
                        }
                    )
                }

                HorizontalDivider(color = ToolboxBorder)

                MoreMenuListItem(
                    icon = Icons.Rounded.GridView,
                    label = "Change template",
                    onClick = {
                        onDismiss()
                        onChangeTemplate()
                    }
                )
                MoreMenuListItem(
                    icon = Icons.Rounded.SwapVert,
                    label = "Scroll and layout",
                    onClick = {
                        onDismiss()
                        onScrollAndLayout()
                    }
                )
                MoreMenuListItem(
                    icon = Icons.Rounded.Gesture,
                    label = "Stylus & finger",
                    onClick = {
                        onDismiss()
                        onStylusAndFinger()
                    }
                )
                MoreMenuListItem(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    onClick = {
                        onDismiss()
                        onOpenSettings()
                    }
                )
            }
        }
    }
}

@Composable
private fun MoreMenuSquareTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ActionTileBg,
        modifier = Modifier
            .width(78.dp)
            .height(72.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = Color(0xFFE2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MoreMenuListItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFFE2E8F0),
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

@Composable
fun RichTemplateModal(
    currentPage: NotePage,
    onDismiss: () -> Unit,
    onApplyTemplate: (
        template: PaperTemplate,
        paperTone: PaperTone,
        widthPx: Int,
        heightPx: Int,
        density: Int,
        lineWidth: Int,
        applyToAllPages: Boolean,
        setAsDefault: Boolean
    ) -> Unit
) {
    var selectedTemplate by remember(currentPage.id) { mutableStateOf(currentPage.template) }
    var selectedTone by remember(currentPage.id) { mutableStateOf(currentPage.paperTone) }
    var widthText by remember(currentPage.id) { mutableStateOf(currentPage.widthPx.toString()) }
    var heightText by remember(currentPage.id) { mutableStateOf(currentPage.heightPx.toString()) }
    var density by remember(currentPage.id) { mutableIntStateOf(currentPage.density) }
    var lineWidth by remember(currentPage.id) { mutableIntStateOf(currentPage.lineWidth) }

    var isCustomTab by remember { mutableStateOf(false) }
    var showSizePanel by remember { mutableStateOf(false) }
    var presetDropdownOpen by remember { mutableStateOf(false) }
    var aspectLocked by remember { mutableStateOf(true) }
    var showApplyMenu by remember { mutableStateOf(false) }
    var setAsDefault by remember { mutableStateOf(false) }

    var expandBasic by remember { mutableStateOf(true) }
    var expandEducation by remember { mutableStateOf(selectedTemplate.category == TemplateCategory.EDUCATION) }
    var expandMusic by remember { mutableStateOf(selectedTemplate.category == TemplateCategory.MUSIC) }

    val widthVal = widthText.toIntOrNull()?.coerceIn(400, 12000) ?: currentPage.widthPx
    val heightVal = heightText.toIntOrNull()?.coerceIn(400, 12000) ?: currentPage.heightPx
    val aspect = (widthVal.toFloat() / heightVal.toFloat()).coerceIn(0.4f, 2.5f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ToolboxCardBg,
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 28.dp)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
                    .testTag("rich_template_modal")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 78.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Title + Close X
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Template",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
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
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Built-in / Custom + Size Chip Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!showSizePanel) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!isCustomTab) Color(0xFF1E4E79) else ToolboxSurfaceVariant,
                                    modifier = Modifier.clickable { isCustomTab = false }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (!isCustomTab) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = TemplateAccentBlue, modifier = Modifier.size(15.dp))
                                        }
                                        Text(
                                            text = "Built-in",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (!isCustomTab) Color(0xFF93C5FD) else Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isCustomTab) Color(0xFF1E4E79) else ToolboxSurfaceVariant,
                                    modifier = Modifier.clickable {
                                        isCustomTab = true
                                        showSizePanel = true
                                    }
                                ) {
                                    Text(
                                        text = "Custom",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCustomTab) Color(0xFF93C5FD) else Color(0xFFCBD5E1),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (showSizePanel) TemplateAccentBlue else Color.Transparent,
                                modifier = Modifier
                                    .clickable { showSizePanel = !showSizePanel }
                                    .testTag("template_size_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Size: $widthVal x $heightVal",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (showSizePanel) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (showSizePanel) Color(0xFF0F172A) else Color(0xFFE2E8F0)
                                    )
                                    Icon(
                                        imageVector = if (showSizePanel) Icons.Rounded.Close else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Toggle size editor",
                                        tint = if (showSizePanel) Color(0xFF0F172A) else Color(0xFFE2E8F0),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        // Expandable Page Size & Preset Card (Matches SS 2, 7, 8)
                        AnimatedVisibility(visible = showSizePanel) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = TemplateCardSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Live Aspect Preview Sheet
                                    Box(
                                        modifier = Modifier.size(width = 88.dp, height = 74.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val boxMod = if (aspect >= 1f) {
                                            Modifier.fillMaxWidth().aspectRatio(aspect)
                                        } else {
                                            Modifier.height(70.dp).aspectRatio(aspect)
                                        }
                                        Box(
                                            modifier = boxMod
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(Color(selectedTone.bgHex))
                                                .border(1.dp, Color(0xFF64748B), RoundedCornerShape(3.dp))
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { presetDropdownOpen = true }
                                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Choose a preset size",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFE2E8F0)
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.UnfoldMore,
                                                    contentDescription = "Choose preset size",
                                                    tint = Color(0xFFE2E8F0),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            DropdownMenu(
                                                expanded = presetDropdownOpen,
                                                onDismissRequest = { presetDropdownOpen = false },
                                                containerColor = ToolboxBg
                                            ) {
                                                PageSizePreset.entries.forEach { preset ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = preset.label,
                                                                color = Color.White,
                                                                style = MaterialTheme.typography.bodyMedium
                                                            )
                                                        },
                                                        onClick = {
                                                            widthText = preset.widthPx.toString()
                                                            heightText = preset.heightPx.toString()
                                                            presetDropdownOpen = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("W", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                                            CompactDimField(
                                                value = widthText,
                                                onValueChange = { next ->
                                                    val digits = next.filter { it.isDigit() }.take(5)
                                                    val oldW = widthText.toFloatOrNull() ?: 5331f
                                                    val oldH = heightText.toFloatOrNull() ?: 2999f
                                                    widthText = digits
                                                    val newW = digits.toFloatOrNull()
                                                    if (aspectLocked && newW != null && oldW > 0f) {
                                                        heightText = (newW * (oldH / oldW)).roundToInt().toString()
                                                    }
                                                }
                                            )
                                            Text("H", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                                            CompactDimField(
                                                value = heightText,
                                                onValueChange = { next ->
                                                    val digits = next.filter { it.isDigit() }.take(5)
                                                    val oldW = widthText.toFloatOrNull() ?: 5331f
                                                    val oldH = heightText.toFloatOrNull() ?: 2999f
                                                    heightText = digits
                                                    val newH = digits.toFloatOrNull()
                                                    if (aspectLocked && newH != null && oldH > 0f) {
                                                        widthText = (newH * (oldW / oldH)).roundToInt().toString()
                                                    }
                                                }
                                            )
                                            Icon(
                                                imageVector = if (aspectLocked) Icons.Rounded.Link else Icons.Rounded.LinkOff,
                                                contentDescription = "Lock aspect ratio",
                                                tint = if (aspectLocked) TemplateAccentBlue else Color(0xFF94A3B8),
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .clickable { aspectLocked = !aspectLocked }
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.SwapHoriz,
                                                contentDescription = "Swap width and height",
                                                tint = Color(0xFFE2E8F0),
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        val tmp = widthText
                                                        widthText = heightText
                                                        heightText = tmp
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 6 Circular Paper Tone Swatches (Matches SS 6)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        ) {
                            PaperTone.entries.forEach { tone ->
                                val selected = tone == selectedTone
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(tone.bgHex))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) RoyalBlue else Color(0xFF475569),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedTone = tone }
                                )
                            }
                        }

                        // Dotted Discrete Sliders (Density & Line width)
                        DottedStepSliderRow(
                            label = "Density",
                            value = density,
                            onValueChange = { density = it }
                        )
                        DottedStepSliderRow(
                            label = "Line width",
                            value = lineWidth,
                            onValueChange = { lineWidth = it }
                        )

                        // Collapsible Template Categories
                        TemplateCategorySection(
                            title = "Basic",
                            hasSelectedChild = selectedTemplate.category == TemplateCategory.BASIC,
                            expanded = expandBasic,
                            onToggleExpand = { expandBasic = !expandBasic },
                            templates = PaperTemplate.entries.filter { it.category == TemplateCategory.BASIC },
                            selectedTemplate = selectedTemplate,
                            selectedTone = selectedTone,
                            density = density,
                            lineWidth = lineWidth,
                            onSelectTemplate = { selectedTemplate = it }
                        )

                        TemplateCategorySection(
                            title = "Education",
                            hasSelectedChild = selectedTemplate.category == TemplateCategory.EDUCATION,
                            expanded = expandEducation,
                            onToggleExpand = { expandEducation = !expandEducation },
                            templates = PaperTemplate.entries.filter { it.category == TemplateCategory.EDUCATION },
                            selectedTemplate = selectedTemplate,
                            selectedTone = selectedTone,
                            density = density,
                            lineWidth = lineWidth,
                            onSelectTemplate = { selectedTemplate = it }
                        )

                        TemplateCategorySection(
                            title = "Music",
                            hasSelectedChild = selectedTemplate.category == TemplateCategory.MUSIC,
                            expanded = expandMusic,
                            onToggleExpand = { expandMusic = !expandMusic },
                            templates = PaperTemplate.entries.filter { it.category == TemplateCategory.MUSIC },
                            selectedTemplate = selectedTemplate,
                            selectedTone = selectedTone,
                            density = density,
                            lineWidth = lineWidth,
                            onSelectTemplate = { selectedTemplate = it }
                        )
                    }

                    // Bottom-Right Floating Split Pill ("Apply to current page | ^") + Popup Menu
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 14.dp)
                    ) {
                        AnimatedVisibility(visible = showApplyMenu) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ToolboxBg,
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .border(1.dp, ToolboxBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Apply to all pages",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                onApplyTemplate(
                                                    selectedTemplate,
                                                    selectedTone,
                                                    widthVal,
                                                    heightVal,
                                                    density,
                                                    lineWidth,
                                                    true,
                                                    setAsDefault
                                                )
                                                onDismiss()
                                            }
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                            .testTag("template_apply_all_pages")
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { setAsDefault = !setAsDefault }
                                            .padding(end = 6.dp)
                                    ) {
                                        Checkbox(
                                            checked = setAsDefault,
                                            onCheckedChange = { setAsDefault = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = TemplateAccentBlue,
                                                uncheckedColor = Color(0xFF94A3B8)
                                            )
                                        )
                                        Text(
                                            text = "Set as default template",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = TemplateAccentBlue,
                            shadowElevation = 6.dp,
                            modifier = Modifier.testTag("template_apply_current_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(42.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            onApplyTemplate(
                                                selectedTemplate,
                                                selectedTone,
                                                widthVal,
                                                heightVal,
                                                density,
                                                lineWidth,
                                                false,
                                                setAsDefault
                                            )
                                            onDismiss()
                                        }
                                        .padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
                                ) {
                                    Text(
                                        text = "Apply to current page",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF0F172A)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(Color(0xFF0F172A).copy(alpha = 0.25f))
                                )
                                Box(
                                    modifier = Modifier
                                        .clickable { showApplyMenu = !showApplyMenu }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("template_apply_options_chevron"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (showApplyMenu) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = "More apply options",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(20.dp)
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

@Composable
private fun CompactDimField(
    value: String,
    onValueChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ToolboxBg,
        modifier = Modifier.width(56.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.labelMedium.copy(
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(TemplateAccentBlue),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DottedStepSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    val clamped = value.coerceIn(1, 10)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFE2E8F0),
            modifier = Modifier.width(72.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val step = ((offset.x / size.width.toFloat()) * 9f).roundToInt() + 1
                        onValueChange(step.coerceIn(1, 10))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val step = ((change.position.x / size.width.toFloat()) * 9f).roundToInt() + 1
                        onValueChange(step.coerceIn(1, 10))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val trackH = 12.dp.toPx()
                val cy = size.height / 2f
                val progress = (clamped - 1) / 9f
                val activeW = (size.width * progress).coerceAtLeast(trackH / 2f)

                drawRoundRect(
                    color = Color(0xFF3E4553),
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH / 2f, trackH / 2f)
                )
                drawRoundRect(
                    color = TemplateAccentBlue,
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = androidx.compose.ui.geometry.Size(activeW, trackH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH / 2f, trackH / 2f)
                )

                for (step in 1..10) {
                    val x = ((step - 1) / 9f) * (size.width - trackH) + trackH / 2f
                    drawCircle(
                        color = if (step <= clamped) Color(0xFF0F172A) else Color(0xFF94A3B8),
                        radius = 2.dp.toPx(),
                        center = Offset(x, cy)
                    )
                }

                val handleX = ((clamped - 1) / 9f) * (size.width - trackH) + trackH / 2f
                drawRoundRect(
                    color = TemplateAccentBlue,
                    topLeft = Offset(handleX - 2.dp.toPx(), cy - 10.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(4.dp.toPx(), 20.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }
        Text(
            text = "$clamped",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TemplateCategorySection(
    title: String,
    hasSelectedChild: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    templates: List<PaperTemplate>,
    selectedTemplate: PaperTemplate,
    selectedTone: PaperTone,
    density: Int,
    lineWidth: Int,
    onSelectTemplate: (PaperTemplate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleExpand)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White
                )
                if (hasSelectedChild) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(TemplateAccentBlue)
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Expand $title templates",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                templates.forEach { tpl ->
                    val active = tpl == selectedTemplate
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(88.dp)
                            .clickable { onSelectTemplate(tpl) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) TemplateAccentBlue else ToolboxBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawPaperTemplate(
                                    template = tpl,
                                    paperTone = selectedTone,
                                    scaleDown = true,
                                    density = density,
                                    lineWidth = lineWidth
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tpl.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) TemplateAccentBlue else Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MagicSelectionPreviewDialog(
    onDismiss: () -> Unit,
    onSwitchToLasso: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
                .testTag("magic_selection_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ActionTileBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = TemplateAccentBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Magic Selection",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Text(
                            text = "Smart region & object selection (Coming soon)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
                Text(
                    text = "Magic Selection is staged here and will be expanded with smart handwriting & diagram recognition in the next update. You can use Lasso right now for freeform or rectangular stroke selection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onSwitchToLasso()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Use Lasso Now")
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollAndLayoutDialog(
    isHorizontalScroll: Boolean,
    zoomPercent: Int,
    onDismiss: () -> Unit,
    onSelectHorizontal: (Boolean) -> Unit,
    onResetZoom: () -> Unit,
    onToggleBodyNotes: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ToolboxCardBg,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .border(1.dp, ToolboxBorder, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scroll and layout",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onDismiss)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(false to "Vertical", true to "Horizontal").forEach { (horiz, label) ->
                        val active = isHorizontalScroll == horiz
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ActionTileBg else ToolboxSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (active) TemplateAccentBlue else ToolboxBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectHorizontal(horiz) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) TemplateAccentBlue else Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onResetZoom()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ToolboxSurfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Zoom (Currently $zoomPercent%)", color = Color.White)
                }

                Button(
                    onClick = {
                        onToggleBodyNotes()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Type Body Notes", color = Color.White)
                }
            }
        }
    }
}
