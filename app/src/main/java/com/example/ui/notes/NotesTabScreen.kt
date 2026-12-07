package com.example.ui.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FolderEntity
import com.example.data.NoteModel
import com.example.data.SortOption
import com.example.ui.KilonotesUiState
import com.example.ui.components.KilonotesEasing
import com.example.ui.components.NoteThumbnailPreview
import com.example.ui.components.formatTimestamp
import com.example.ui.components.pressScale
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmGold

@Composable
fun NotesTabScreen(
    state: KilonotesUiState,
    onToggleSidebar: () -> Unit,
    onSelectFolder: (String?) -> Unit,
    onToggleFolderExpand: (FolderEntity) -> Unit,
    onNewFolderClick: () -> Unit,
    onVipClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onImportClick: () -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleSortDirection: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateClick: () -> Unit,
    onOpenNote: (NoteModel) -> Unit,
    onToggleNoteSelection: (String) -> Unit,
    onRenameNote: (NoteModel) -> Unit,
    onDuplicateNote: (NoteModel) -> Unit,
    onExportNote: (NoteModel) -> Unit,
    onMoveNote: (NoteModel) -> Unit,
    onDeleteNote: (NoteModel) -> Unit,
    onSetSidebarOpen: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NotesTopHeader(
            state = state,
            onToggleSidebar = onToggleSidebar,
            onVipClick = onVipClick,
            onToggleSearch = onToggleSearch,
            onSearchQueryChange = onSearchQueryChange,
            onImportClick = onImportClick,
            onSelectSort = onSelectSort,
            onToggleSortDirection = onToggleSortDirection,
            onToggleMultiSelect = onToggleMultiSelect,
            onOpenSettings = onOpenSettings
        )

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 620.dp
            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (!isWide) {
                    onSetSidebarOpen(false)
                }
            }

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = state.isSidebarOpen,
                        enter = expandHorizontally(tween(280, easing = KilonotesEasing)) + fadeIn(tween(220)),
                        exit = shrinkHorizontally(tween(260, easing = KilonotesEasing)) + fadeOut(tween(180))
                    ) {
                        NotesSidebar(
                            folders = state.folders,
                            allNotes = state.allNotes,
                            selectedFolderId = state.selectedFolderId,
                            onSelectFolder = onSelectFolder,
                            onToggleFolderExpand = onToggleFolderExpand,
                            onOpenNote = onOpenNote,
                            onNewFolderClick = onNewFolderClick,
                            modifier = Modifier
                                .width(252.dp)
                                .fillMaxHeight()
                        )
                    }

                    NotesGridContent(
                        notes = state.visibleNotes,
                        selectedFolderName = state.folders.firstOrNull { it.id == state.selectedFolderId }?.name ?: "All files",
                        isMultiSelectMode = state.isMultiSelectMode,
                        selectedNoteIds = state.selectedNoteIds,
                        onCreateClick = onCreateClick,
                        onOpenNote = onOpenNote,
                        onToggleNoteSelection = onToggleNoteSelection,
                        onRenameNote = onRenameNote,
                        onDuplicateNote = onDuplicateNote,
                        onExportNote = onExportNote,
                        onMoveNote = onMoveNote,
                        onDeleteNote = onDeleteNote,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    NotesGridContent(
                        notes = state.visibleNotes,
                        selectedFolderName = state.folders.firstOrNull { it.id == state.selectedFolderId }?.name ?: "All files",
                        isMultiSelectMode = state.isMultiSelectMode,
                        selectedNoteIds = state.selectedNoteIds,
                        onCreateClick = onCreateClick,
                        onOpenNote = onOpenNote,
                        onToggleNoteSelection = onToggleNoteSelection,
                        onRenameNote = onRenameNote,
                        onDuplicateNote = onDuplicateNote,
                        onExportNote = onExportNote,
                        onMoveNote = onMoveNote,
                        onDeleteNote = onDeleteNote,
                        modifier = Modifier.fillMaxSize()
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.isSidebarOpen,
                        enter = fadeIn(tween(200)),
                        exit = fadeOut(tween(180))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.25f))
                                .clickable { onToggleSidebar() }
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.isSidebarOpen,
                        enter = slideInHorizontally(tween(280, easing = KilonotesEasing)) { -it },
                        exit = slideOutHorizontally(tween(240, easing = KilonotesEasing)) { -it }
                    ) {
                        NotesSidebar(
                            folders = state.folders,
                            allNotes = state.allNotes,
                            selectedFolderId = state.selectedFolderId,
                            onSelectFolder = {
                                onSelectFolder(it)
                                onToggleSidebar()
                            },
                            onToggleFolderExpand = onToggleFolderExpand,
                            onOpenNote = {
                                onOpenNote(it)
                                onToggleSidebar()
                            },
                            onNewFolderClick = onNewFolderClick,
                            modifier = Modifier
                                .width(268.dp)
                                .fillMaxHeight()
                                .shadow(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesTopHeader(
    state: KilonotesUiState,
    onToggleSidebar: () -> Unit,
    onVipClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onImportClick: () -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleSortDirection: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(modifier = Modifier.statusBarsPadding().fillMaxWidth()) {
            val isWideHeader = maxWidth >= 620.dp
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleSidebar,
                        modifier = Modifier.testTag("sidebar_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.isSidebarOpen) Icons.Rounded.MenuOpen else Icons.Rounded.ViewSidebar,
                            contentDescription = "Toggle folder sidebar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Kilonotes",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 2.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isWideHeader) {
                        AnimatedVisibility(
                            visible = state.isSearchExpanded,
                            enter = expandHorizontally(tween(240, easing = KilonotesEasing)) + fadeIn(),
                            exit = shrinkHorizontally(tween(200, easing = KilonotesEasing)) + fadeOut()
                        ) {
                            NotesSearchField(
                                query = state.searchQuery,
                                onQueryChange = onSearchQueryChange,
                                modifier = Modifier
                                    .width(200.dp)
                                    .padding(end = 6.dp)
                            )
                        }
                    }

                    // VIP Crown button
                    IconButton(
                        onClick = onVipClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (state.settings.isVip) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                            .testTag("vip_crown_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Kilonotes VIP",
                            tint = WarmGold
                        )
                    }

                // Search Toggle
                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier.testTag("notes_search_button")
                ) {
                    Icon(
                        imageVector = if (state.isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search notes",
                        tint = if (state.isSearchExpanded) RoyalBlue else MaterialTheme.colorScheme.onSurface
                    )
                }

                // Import
                IconButton(
                    onClick = onImportClick,
                    modifier = Modifier.testTag("notes_import_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileUpload,
                        contentDescription = "Import document",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Sort Dropdown
                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.testTag("notes_sort_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Sort notes",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SortOption.entries.forEach { option ->
                            val selected = option == state.settings.sortOption
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        color = if (selected) RoyalBlue else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                trailingIcon = {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Active sort",
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectSort(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (state.settings.sortAscending) "Order: Ascending" else "Order: Descending",
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = if (state.settings.sortAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                    contentDescription = "Sort direction",
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onToggleSortDirection()
                                sortMenuExpanded = false
                            }
                        )
                    }
                }

                // Multi-select Toggle
                IconButton(
                    onClick = onToggleMultiSelect,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (state.isMultiSelectMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .testTag("notes_multiselect_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Checklist,
                        contentDescription = "Toggle multi-select",
                        tint = if (state.isMultiSelectMode) RoyalBlue else MaterialTheme.colorScheme.onSurface
                    )
                }

                // Settings Gear
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("notes_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (!isWideHeader) {
                AnimatedVisibility(visible = state.isSearchExpanded) {
                    NotesSearchField(
                        query = state.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun NotesSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search notes...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_search_input")
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun NotesSidebar(
    folders: List<FolderEntity>,
    allNotes: List<NoteModel>,
    selectedFolderId: String?,
    onSelectFolder: (String?) -> Unit,
    onToggleFolderExpand: (FolderEntity) -> Unit,
    onOpenNote: (NoteModel) -> Unit,
    onNewFolderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "All files",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onNewFolderClick,
                        modifier = Modifier.testTag("sidebar_new_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CreateNewFolder,
                            contentDescription = "New Folder",
                            tint = RoyalBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item(key = "all_files") {
                        val isSelected = selectedFolderId == null
                        SidebarRowItem(
                            icon = Icons.Rounded.FolderOpen,
                            label = "All files",
                            count = allNotes.size,
                            selected = isSelected,
                            onClick = { onSelectFolder(null) },
                            modifier = Modifier.testTag("sidebar_all_files")
                        )
                    }

                    items(folders, key = { it.id }) { folder ->
                        val folderNotes = allNotes.filter { it.folderId == folder.id }
                        val isSelected = selectedFolderId == folder.id
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (folder.isExpanded) 90f else 0f,
                            animationSpec = tween(220, easing = KilonotesEasing),
                            label = "folder_chevron"
                        )

                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { onSelectFolder(folder.id) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = if (folder.isExpanded) "Collapse folder" else "Expand folder",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(chevronRotation)
                                        .clickable { onToggleFolderExpand(folder) }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${folderNotes.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            AnimatedVisibility(visible = folder.isExpanded) {
                                Column(
                                    modifier = Modifier.padding(start = 26.dp, top = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    folderNotes.forEach { note ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onOpenNote(note) }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = note.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline)
            )
        }
    }
}

@Composable
private fun SidebarRowItem(
    icon: ImageVector,
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun NotesGridContent(
    notes: List<NoteModel>,
    selectedFolderName: String,
    isMultiSelectMode: Boolean,
    selectedNoteIds: Set<String>,
    onCreateClick: () -> Unit,
    onOpenNote: (NoteModel) -> Unit,
    onToggleNoteSelection: (String) -> Unit,
    onRenameNote: (NoteModel) -> Unit,
    onDuplicateNote: (NoteModel) -> Unit,
    onExportNote: (NoteModel) -> Unit,
    onMoveNote: (NoteModel) -> Unit,
    onDeleteNote: (NoteModel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedFolderName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${notes.size} ${if (notes.size == 1) "note" else "notes"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "create_pinned_card") {
                CreateNotePinnedCard(onClick = onCreateClick)
            }

            items(notes, key = { it.id }) { note ->
                val isSelected = note.id in selectedNoteIds
                NoteGridCard(
                    note = note,
                    isMultiSelectMode = isMultiSelectMode,
                    isSelected = isSelected,
                    onClick = {
                        if (isMultiSelectMode) onToggleNoteSelection(note.id)
                        else onOpenNote(note)
                    },
                    onRename = { onRenameNote(note) },
                    onDuplicate = { onDuplicateNote(note) },
                    onExport = { onExportNote(note) },
                    onMove = { onMoveNote(note) },
                    onDelete = { onDeleteNote(note) }
                )
            }
        }
    }
}

@Composable
private fun CreateNotePinnedCard(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "create_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = KilonotesEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plus_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("create_note_card"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = RoyalBlue.copy(alpha = 0.45f),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Create new note",
                        tint = RoyalBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "+ Create",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = RoyalBlue
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "New Note or Folder",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Tap to start",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun NoteGridCard(
    note: NoteModel,
    isMultiSelectMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.outline,
        animationSpec = tween(200),
        label = "card_border"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "card_bg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale()
            .shadow(
                elevation = if (isSelected) 6.dp else 3.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0x140F172A)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("note_card_${note.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
        ) {
            NoteThumbnailPreview(
                note = note,
                modifier = Modifier.fillMaxSize()
            )

            if (isMultiSelectMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) RoyalBlue else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatTimestamp(note.updatedAt),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (!isMultiSelectMode) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("note_menu_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More actions for ${note.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Duplicate") },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export") },
                            onClick = {
                                menuExpanded = false
                                onExport()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move") },
                            onClick = {
                                menuExpanded = false
                                onMove()
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        DropdownMenuItem(
                            text = { Text("Delete", color = SoftCoral) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MultiSelectActionBar(
    visible: Boolean,
    selectedCount: Int,
    onMerge: () -> Unit,
    onExport: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(260, easing = KilonotesEasing)) { it } + fadeIn(),
        exit = slideOutVertically(tween(220, easing = KilonotesEasing)) { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedCount selected",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue,
                        modifier = Modifier.padding(end = 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MultiActionChip(Icons.Rounded.MergeType, "Merge", enabled = selectedCount >= 2, onClick = onMerge)
                        MultiActionChip(Icons.Rounded.IosShare, "Export", enabled = selectedCount >= 1, onClick = onExport)
                        MultiActionChip(Icons.Rounded.ContentCopy, "Copy", enabled = selectedCount >= 1, onClick = onCopy)
                        MultiActionChip(Icons.AutoMirrored.Rounded.DriveFileMove, "Move", enabled = selectedCount >= 1, onClick = onMove)
                        MultiActionChip(Icons.Outlined.Delete, "Delete", enabled = selectedCount >= 1, tint = SoftCoral, onClick = onDelete)
                    }

                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiActionChip(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val resolvedTint = tint ?: MaterialTheme.colorScheme.onSurface
    val activeTint = if (enabled) resolvedTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = activeTint,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = activeTint
        )
    }
}
