package com.example.ui.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CardColorLabel
import com.example.data.StudyCardEntity
import com.example.data.TagEntity
import com.example.ui.KilonotesUiState
import com.example.ui.components.KilonotesEasing
import com.example.ui.components.PastelTagPill
import com.example.ui.components.pressScale
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftCoral

@Composable
fun CardsTabScreen(
    state: KilonotesUiState,
    onToggleCardSidebar: () -> Unit,
    onSelectTagFilter: (String) -> Unit,
    onSelectColorFilter: (CardColorLabel) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddTag: (String) -> Unit,
    onOpenStudyDeck: (List<StudyCardEntity>, Int) -> Unit,
    onCreateCardClick: () -> Unit,
    onEditCardClick: (StudyCardEntity) -> Unit,
    onDeleteCardClick: (StudyCardEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewTagDialog by remember { mutableStateOf(false) }

    val tagOptions = remember(state.tags) {
        listOf("All tags", "#No tag") + state.tags.map { it.name }.distinct()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleCardSidebar) {
                            Icon(
                                imageVector = Icons.Rounded.ViewSidebar,
                                contentDescription = "Toggle tag sidebar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Study Cards",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${state.visibleCards.size} cards",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val isWide = maxWidth >= 620.dp

                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(
                            visible = state.isCardSidebarOpen,
                            enter = expandHorizontally(tween(260, easing = KilonotesEasing)) + fadeIn(),
                            exit = shrinkHorizontally(tween(240, easing = KilonotesEasing)) + fadeOut()
                        ) {
                            CardTagSidebar(
                                tagOptions = tagOptions,
                                allCards = state.allCards,
                                selectedTag = state.selectedTagFilter,
                                onSelectTag = onSelectTagFilter,
                                onNewTagClick = { showNewTagDialog = true },
                                modifier = Modifier
                                    .width(236.dp)
                                    .fillMaxHeight()
                            )
                        }
                        CardsMainPane(
                            state = state,
                            tagOptions = tagOptions,
                            showCompactTags = false,
                            onSelectTagFilter = onSelectTagFilter,
                            onSelectColorFilter = onSelectColorFilter,
                            onSearchQueryChange = onSearchQueryChange,
                            onOpenStudyDeck = onOpenStudyDeck,
                            onEditCardClick = onEditCardClick,
                            onDeleteCardClick = onDeleteCardClick,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                } else {
                    CardsMainPane(
                        state = state,
                        tagOptions = tagOptions,
                        showCompactTags = true,
                        onSelectTagFilter = onSelectTagFilter,
                        onSelectColorFilter = onSelectColorFilter,
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenStudyDeck = onOpenStudyDeck,
                        onEditCardClick = onEditCardClick,
                        onDeleteCardClick = onDeleteCardClick,
                        onNewTagClick = { showNewTagDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Floating Bottom-Right Action Pills
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 84.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .pressScale()
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { onOpenStudyDeck(state.visibleCards, 0) }
                    .testTag("all_cards_review_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text("All Cards", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Surface(
                shape = CircleShape,
                color = RoyalBlue,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .pressScale()
                    .clickable(onClick = onCreateCardClick)
                    .testTag("create_card_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Create card", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }

    if (showNewTagDialog) {
        NewTagDialog(
            onDismiss = { showNewTagDialog = false },
            onConfirm = { name ->
                onAddTag(name)
                showNewTagDialog = false
            }
        )
    }
}

@Composable
private fun CardTagSidebar(
    tagOptions: List<String>,
    allCards: List<StudyCardEntity>,
    selectedTag: String,
    onSelectTag: (String) -> Unit,
    onNewTagClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = modifier) {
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
                    Text("Tags", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = onNewTagClick) {
                        Text("+ New Tag", color = RoyalBlue, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(tagOptions, key = { it }) { tag ->
                        val count = when (tag) {
                            "All tags" -> allCards.size
                            "#No tag" -> allCards.count { it.tag.isBlank() || it.tag == "#No tag" }
                            else -> allCards.count { it.tag.equals(tag, ignoreCase = true) }
                        }
                        val selected = tag == selectedTag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { onSelectTag(tag) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Label,
                                contentDescription = null,
                                tint = if (selected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outline))
        }
    }
}

@Composable
private fun CardsMainPane(
    state: KilonotesUiState,
    tagOptions: List<String>,
    showCompactTags: Boolean,
    onSelectTagFilter: (String) -> Unit,
    onSelectColorFilter: (CardColorLabel) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenStudyDeck: (List<StudyCardEntity>, Int) -> Unit,
    onEditCardClick: (StudyCardEntity) -> Unit,
    onDeleteCardClick: (StudyCardEntity) -> Unit,
    onNewTagClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(14.dp))

        // Top Filter Bar: Color Dots + Search Bar
        if (showCompactTags) {
            CardSearchBar(
                query = state.cardSearchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            CardColorFilterRow(
                selectedColorFilter = state.selectedColorFilter,
                onSelectColorFilter = onSelectColorFilter,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CardColorFilterRow(
                    selectedColorFilter = state.selectedColorFilter,
                    onSelectColorFilter = onSelectColorFilter
                )
                CardSearchBar(
                    query = state.cardSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showCompactTags) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tagOptions.forEach { tag ->
                    val selected = tag == state.selectedTagFilter
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) RoyalBlue else MaterialTheme.colorScheme.outline, CircleShape)
                            .clickable { onSelectTagFilter(tag) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onNewTagClick != null) {
                    TextButton(onClick = onNewTagClick) {
                        Text("+ New Tag", color = RoyalBlue, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.visibleCards.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = 120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Style,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No study cards match this filter", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Tap + Create card to add one", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 240.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 150.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(state.visibleCards, key = { _, c -> c.id }) { idx, card ->
                    StudyFlashcardItem(
                        card = card,
                        onFlipStudy = { onOpenStudyDeck(state.visibleCards, idx) },
                        onEdit = { onEditCardClick(card) },
                        onDelete = { onDeleteCardClick(card) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyFlashcardItem(
    card: StudyCardEntity,
    onFlipStudy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val labelEnum = runCatching { CardColorLabel.valueOf(card.colorLabel) }.getOrDefault(CardColorLabel.BLUE)
    val accent = Color(labelEnum.colorHex)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onFlipStudy)
            .testTag("study_card_${card.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    PastelTagPill(tag = card.tag)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onFlipStudy, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Flip, contentDescription = "Study flip card", tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit card", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete card", tint = SoftCoral, modifier = Modifier.size(17.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = card.front,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = card.back,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FlipCardStudyModal(
    cards: List<StudyCardEntity>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var currentIndex by remember(cards) { mutableIntStateOf(initialIndex.coerceIn(0, cards.lastIndex)) }
    var isFlipped by remember(currentIndex) { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = KilonotesEasing),
        label = "flip_card_rotation"
    )
    val density = LocalDensity.current.density
    val card = cards[currentIndex]
    val accent = runCatching { Color(CardColorLabel.valueOf(card.colorLabel).colorHex) }.getOrDefault(RoyalBlue)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Card ${currentIndex + 1} of ${cards.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PastelTagPill(tag = card.tag)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close study mode", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3D Flippable Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x180F172A))
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (rotation <= 90f) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer)
                        .border(2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .clickable { isFlipped = !isFlipped }
                        .padding(24.dp)
                        .testTag("flip_card_surface"),
                    contentAlignment = Alignment.Center
                ) {
                    if (rotation <= 90f) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "QUESTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = card.front,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "Tap card to flip",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.graphicsLayer { rotationY = 180f },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "ANSWER",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = card.back,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev")
                    }

                    Button(
                        onClick = { isFlipped = !isFlipped },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFlipped) "Show Front" else "Flip Answer")
                    }

                    OutlinedButton(
                        onClick = { if (currentIndex < cards.lastIndex) currentIndex++ },
                        enabled = currentIndex < cards.lastIndex,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CreateOrEditCardModal(
    existing: StudyCardEntity?,
    tags: List<TagEntity>,
    onDismiss: () -> Unit,
    onSave: (front: String, back: String, tag: String, color: CardColorLabel) -> Unit
) {
    var front by remember(existing) { mutableStateOf(existing?.front ?: "") }
    var back by remember(existing) { mutableStateOf(existing?.back ?: "") }
    var selectedTag by remember(existing) { mutableStateOf(existing?.tag ?: "#Study") }
    var selectedColor by remember(existing) {
        mutableStateOf(
            existing?.colorLabel?.let { runCatching { CardColorLabel.valueOf(it) }.getOrNull() }
                ?: CardColorLabel.BLUE
        )
    }

    val allTagChoices = remember(tags) {
        (listOf("#No tag", "#User guide", "#Study", "#Life") + tags.map { it.name }).distinct()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (existing == null) "Create Study Card" else "Edit Study Card",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("Front (Question / Prompt)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("card_front_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("Back (Answer / Explanation)") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("card_back_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Tag", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allTagChoices.forEach { tag ->
                        val active = tag == selectedTag
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background)
                                .border(1.dp, if (active) RoyalBlue else MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { selectedTag = tag }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Color Label", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CardColorLabel.entries.filter { it != CardColorLabel.NONE }.forEach { color ->
                        val active = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(color.colorHex))
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(front, back, selectedTag, selectedColor) },
                        enabled = front.isNotBlank() && back.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_card_button")
                    ) {
                        Text(if (existing == null) "Create Card" else "Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun NewTagDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("New Tag", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tag name (e.g. Biology)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(name) },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
private fun CardSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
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
                    text = "Search cards...",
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
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun CardColorFilterRow(
    selectedColorFilter: CardColorLabel,
    onSelectColorFilter: (CardColorLabel) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CardColorLabel.entries.forEach { colorLabel ->
            val selected = colorLabel == selectedColorFilter
            if (colorLabel == CardColorLabel.NONE) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) RoyalBlue else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (selected) RoyalBlue else MaterialTheme.colorScheme.outline, CircleShape)
                        .clickable { onSelectColorFilter(colorLabel) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "All",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(colorLabel.colorHex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface,
                            shape = CircleShape
                        )
                        .clickable { onSelectColorFilter(colorLabel) }
                        .testTag("card_color_${colorLabel.name.lowercase()}")
                )
            }
        }
    }
}
