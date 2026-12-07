package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kilonotes_settings")

class KilonotesRepository(private val context: Context) {

    private val db = KilonotesDatabase.getInstance(context)
    private val folderDao = db.folderDao()
    private val noteDao = db.noteDao()
    private val cardDao = db.studyCardDao()
    private val tagDao = db.tagDao()

    private object Keys {
        val IS_VIP = booleanPreferencesKey("is_vip")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup")
        val CLOUD_PROVIDER = stringPreferencesKey("cloud_provider")
        val IMAGE_OPTIMIZATION = booleanPreferencesKey("image_optimization")
        val BACKUP_USED_MB = floatPreferencesKey("backup_used_mb")
        val AI_POINTS = intPreferencesKey("ai_points")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
        val SORT_OPTION = stringPreferencesKey("sort_option")
        val SORT_ASC = booleanPreferencesKey("sort_asc")
        val SEEDED = booleanPreferencesKey("initial_seeded")
        val STYLUS_ONLY = booleanPreferencesKey("stylus_only")
        val UNIVERSAL_STYLUS = booleanPreferencesKey("universal_stylus")
        val STYLUS_PRIMARY = stringPreferencesKey("stylus_primary")
        val STYLUS_SECONDARY = stringPreferencesKey("stylus_secondary")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEF_TEMPLATE = stringPreferencesKey("default_template")
        val DEF_TONE = stringPreferencesKey("default_paper_tone")
        val DEF_WIDTH = intPreferencesKey("default_page_width")
        val DEF_HEIGHT = intPreferencesKey("default_page_height")
        val DEF_DENSITY = intPreferencesKey("default_template_density")
        val DEF_LINE_WIDTH = intPreferencesKey("default_template_line_width")
    }

    val foldersFlow: Flow<List<FolderEntity>> = folderDao.observeAll()

    val notesFlow: Flow<List<NoteModel>> = noteDao.observeAll()
        .map { entities -> entities.map { it.toModel() } }
        .flowOn(Dispatchers.Default)

    val cardsFlow: Flow<List<StudyCardEntity>> = cardDao.observeAll()

    val tagsFlow: Flow<List<TagEntity>> = tagDao.observeAll()

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        isVip = this[Keys.IS_VIP] ?: false,
        autoBackupEnabled = this[Keys.AUTO_BACKUP] ?: true,
        cloudProvider = this[Keys.CLOUD_PROVIDER]?.let {
            runCatching { CloudProvider.valueOf(it) }.getOrNull()
        } ?: CloudProvider.GOOGLE_DRIVE,
        imageOptimizationEnabled = this[Keys.IMAGE_OPTIMIZATION] ?: true,
        backupUsedMb = this[Keys.BACKUP_USED_MB] ?: 184.5f,
        aiPoints = this[Keys.AI_POINTS] ?: 120,
        lastBackupAt = this[Keys.LAST_BACKUP_AT],
        sortOption = this[Keys.SORT_OPTION]?.let {
            runCatching { SortOption.valueOf(it) }.getOrNull()
        } ?: SortOption.MODIFICATION_TIME,
        sortAscending = this[Keys.SORT_ASC] ?: false,
        stylusOnlyMode = this[Keys.STYLUS_ONLY] ?: true,
        universalStylusMode = this[Keys.UNIVERSAL_STYLUS] ?: false,
        stylusPrimaryAction = this[Keys.STYLUS_PRIMARY]?.let {
            runCatching { StylusButtonAction.valueOf(it) }.getOrNull()
        } ?: StylusButtonAction.CYCLE_TOOLS,
        stylusSecondaryAction = this[Keys.STYLUS_SECONDARY]?.let {
            runCatching { StylusButtonAction.valueOf(it) }.getOrNull()
        } ?: StylusButtonAction.NEXT_PAGE,
        themeMode = this[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.DARK,
        defaultTemplate = this[Keys.DEF_TEMPLATE]?.let {
            runCatching { PaperTemplate.valueOf(it) }.getOrNull()
        } ?: PaperTemplate.LINED,
        defaultPaperTone = this[Keys.DEF_TONE]?.let {
            runCatching { PaperTone.valueOf(it) }.getOrNull()
        } ?: PaperTone.DARK,
        defaultPageWidthPx = this[Keys.DEF_WIDTH] ?: 5331,
        defaultPageHeightPx = this[Keys.DEF_HEIGHT] ?: 2999,
        defaultTemplateDensity = this[Keys.DEF_DENSITY] ?: 3,
        defaultTemplateLineWidth = this[Keys.DEF_LINE_WIDTH] ?: 5
    )

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { it.toAppSettings() }

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        val noteCount = noteDao.count()
        val folderCount = folderDao.count()
        val cardCount = cardDao.count()
        if (noteCount > 0 || folderCount > 0 || cardCount > 0) return@withContext

        val now = System.currentTimeMillis()
        val hour = 3600_000L

        val folders = listOf(
            FolderEntity(id = "folder_university", name = "University", isExpanded = true, createdAt = now - 72 * hour),
            FolderEntity(id = "folder_guides", name = "Study Guides", isExpanded = true, createdAt = now - 48 * hour),
            FolderEntity(id = "folder_personal", name = "Personal", isExpanded = false, createdAt = now - 24 * hour)
        )
        folderDao.insertAll(folders)

        val tutorialPages = listOf(
            NotePage(
                id = "tut_p1",
                template = PaperTemplate.DOTTED,
                textContent = "Welcome to Kilonotes!\n\n• Switch between Pen, Highlighter, Eraser, Text Box, and Shape tools in the top bar.\n• Pinch or tap the paper style icon to try Blank, Lined, Grid, Dotted, or Cornell layouts.\n• Export any note as PDF, JPG, or a Kilonotes ZIP bundle anytime.",
                strokes = listOf(
                    StrokeData(
                        id = "s_tut_1",
                        colorHex = 0xFF3B82F6,
                        strokeWidth = 5f,
                        isHighlighter = false,
                        points = listOf(
                            PointData(0.12f, 0.72f),
                            PointData(0.24f, 0.68f),
                            PointData(0.38f, 0.74f),
                            PointData(0.52f, 0.67f),
                            PointData(0.68f, 0.72f)
                        )
                    ),
                    StrokeData(
                        id = "s_tut_2",
                        colorHex = 0xFFF59E0B,
                        strokeWidth = 18f,
                        isHighlighter = true,
                        points = listOf(
                            PointData(0.10f, 0.14f),
                            PointData(0.54f, 0.14f)
                        )
                    )
                ),
                textBoxes = listOf(
                    TextBoxData(
                        id = "tb_tut_1",
                        x = 0.12f,
                        y = 0.56f,
                        text = "Tip: Tap anywhere with Text Box active!",
                        colorHex = 0xFF2563EB
                    )
                ),
                shapes = listOf(
                    ShapeData(
                        id = "sh_tut_1",
                        type = ShapeType.RECTANGLE,
                        startX = 0.10f,
                        startY = 0.52f,
                        endX = 0.88f,
                        endY = 0.79f,
                        colorHex = 0xFF93C5FD,
                        strokeWidth = 3f
                    )
                )
            ),
            NotePage(
                id = "tut_p2",
                template = PaperTemplate.GRID,
                textContent = "Page 2 — Flashcards & Templates\n\nVisit the Card tab to create flip-cards with color labels and tags, or browse the Store tab for planners and covers.",
                strokes = emptyList()
            )
        )

        val classNotePages = listOf(
            NotePage(
                id = "cls_p1",
                template = PaperTemplate.CORNELL,
                textContent = "Lecture 04: Neurobiology & Memory\n\nCues:\n• Synaptic Plasticity\n• Long-Term Potentiation\n• Active Recall\n\nNotes:\nSpaced repetition strengthens hippocampal-neocortical pathways. Combining visual diagrams with concise cue questions improves retention by 40%.",
                strokes = listOf(
                    StrokeData(
                        id = "s_cls_1",
                        colorHex = 0xFF10B981,
                        strokeWidth = 16f,
                        isHighlighter = true,
                        points = listOf(PointData(0.30f, 0.42f), PointData(0.75f, 0.42f))
                    )
                ),
                shapes = listOf(
                    ShapeData(
                        id = "sh_cls_1",
                        type = ShapeType.CIRCLE,
                        startX = 0.56f,
                        startY = 0.62f,
                        endX = 0.82f,
                        endY = 0.84f,
                        colorHex = 0xFF3B82F6,
                        strokeWidth = 3.5f
                    )
                )
            )
        )

        val plannerPages = listOf(
            NotePage(
                id = "pln_p1",
                template = PaperTemplate.LINED,
                textContent = "Weekly Study Plan\n\nMon: Calculus Ch. 5 Problem Set\nTue: Organic Chemistry Lab Prep\nWed: Spaced Repetition Deck Review (25 cards)\nThu: History Essay Outline\nFri: Mock Midterm + Error Log",
                strokes = listOf(
                    StrokeData(
                        id = "s_pln_1",
                        colorHex = 0xFF8B5CF6,
                        strokeWidth = 4f,
                        isHighlighter = false,
                        points = listOf(
                            PointData(0.72f, 0.25f),
                            PointData(0.77f, 0.30f),
                            PointData(0.86f, 0.20f)
                        )
                    )
                )
            )
        )

        val sampleNotes = listOf(
            NoteEntity(
                id = "note_tutorial",
                title = "Tutorial",
                folderId = "folder_guides",
                coverDrawableKey = "img_cover_study_planner",
                coverColorHex = 0xFFEFF6FF,
                label = "Guide",
                pagesJson = KilonotesDatabase.pagesAdapter.toJson(tutorialPages),
                createdAt = now - 36 * hour,
                updatedAt = now - 2 * hour,
                lastOpenedAt = now - 1 * hour
            ),
            NoteEntity(
                id = "note_class",
                title = "Class Note",
                folderId = "folder_university",
                coverDrawableKey = "img_cover_cornell_minimal",
                coverColorHex = 0xFFEDE9FE,
                label = "Biology",
                pagesJson = KilonotesDatabase.pagesAdapter.toJson(classNotePages),
                createdAt = now - 20 * hour,
                updatedAt = now - 4 * hour,
                lastOpenedAt = now - 3 * hour
            ),
            NoteEntity(
                id = "note_weekly_plan",
                title = "Weekly Study Plan",
                folderId = "folder_personal",
                coverDrawableKey = "img_cover_botanical_journal",
                coverColorHex = 0xFFD1FAE5,
                label = "Planner",
                pagesJson = KilonotesDatabase.pagesAdapter.toJson(plannerPages),
                createdAt = now - 12 * hour,
                updatedAt = now - 6 * hour,
                lastOpenedAt = now - 5 * hour
            )
        )
        noteDao.insertAll(sampleNotes)

        val tags = listOf(
            TagEntity("#User guide", now - 30 * hour),
            TagEntity("#Study", now - 20 * hour),
            TagEntity("#Life", now - 10 * hour)
        )
        tagDao.insertAll(tags)

        val cards = listOf(
            StudyCardEntity(
                id = "card_1",
                front = "What is the Cornell Note-Taking Method?",
                back = "Divide the page into three sections: a narrow left Cue column for keywords, a wide right Notes column during lecture, and a bottom Summary strip for synthesis.",
                tag = "#User guide",
                colorLabel = CardColorLabel.BLUE.name,
                createdAt = now - 24 * hour,
                updatedAt = now - 3 * hour
            ),
            StudyCardEntity(
                id = "card_2",
                front = "Define Long-Term Potentiation (LTP)",
                back = "A persistent strengthening of synapses based on recent patterns of activity, widely considered a primary cellular mechanism underlying learning and memory.",
                tag = "#Study",
                colorLabel = CardColorLabel.GREEN.name,
                createdAt = now - 18 * hour,
                updatedAt = now - 2 * hour
            ),
            StudyCardEntity(
                id = "card_3",
                front = "Pomodoro Optimal Focus Ratio",
                back = "25 minutes of uninterrupted deep work followed by a 5-minute restorative break; take a 15–30 minute recharge after 4 cycles.",
                tag = "#Life",
                colorLabel = CardColorLabel.PURPLE.name,
                createdAt = now - 10 * hour,
                updatedAt = now - 1 * hour
            )
        )
        cardDao.insertAll(cards)
        context.settingsDataStore.edit { it[Keys.SEEDED] = true }
    }

    suspend fun createFolder(name: String, parentId: String? = null): FolderEntity = withContext(Dispatchers.IO) {
        val folder = FolderEntity(
            id = "folder_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            parentId = parentId,
            isExpanded = true,
            createdAt = System.currentTimeMillis()
        )
        folderDao.insert(folder)
        folder
    }

    suspend fun toggleFolderExpanded(folderId: String, expanded: Boolean) = withContext(Dispatchers.IO) {
        folderDao.setExpanded(folderId, expanded)
    }

    suspend fun deleteFolder(folderId: String) = withContext(Dispatchers.IO) {
        noteDao.clearFolderId(folderId)
        folderDao.deleteById(folderId)
    }

    suspend fun saveNote(note: NoteModel) = withContext(Dispatchers.IO) {
        noteDao.insert(note.toEntity())
    }

    suspend fun createNote(
        title: String,
        folderId: String?,
        template: PaperTemplate,
        coverDrawableKey: String? = null,
        coverColorHex: Long = 0xFFFFFFFF,
        label: String = "Study",
        starterText: String = "",
        paperTone: PaperTone = PaperTone.DARK,
        widthPx: Int = 5331,
        heightPx: Int = 2999,
        density: Int = 3,
        lineWidth: Int = 5
    ): NoteModel = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val note = NoteModel(
            id = "note_${UUID.randomUUID().toString().take(8)}",
            title = title.ifBlank { "Untitled Note" },
            folderId = folderId,
            coverDrawableKey = coverDrawableKey,
            coverColorHex = coverColorHex,
            label = label,
            pages = listOf(
                NotePage(
                    id = "page_${UUID.randomUUID().toString().take(8)}",
                    template = template,
                    paperTone = paperTone,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    density = density,
                    lineWidth = lineWidth,
                    textContent = starterText
                )
            ),
            createdAt = now,
            updatedAt = now,
            lastOpenedAt = now
        )
        noteDao.insert(note.toEntity())
        note
    }

    suspend fun renameNote(noteId: String, newTitle: String) = withContext(Dispatchers.IO) {
        val entity = noteDao.getById(noteId) ?: return@withContext
        noteDao.insert(entity.copy(title = newTitle.trim(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun markNoteOpened(noteId: String) = withContext(Dispatchers.IO) {
        val entity = noteDao.getById(noteId) ?: return@withContext
        noteDao.insert(entity.copy(lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun duplicateNotes(notes: List<NoteModel>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val copies = notes.mapIndexed { index, note ->
            note.copy(
                id = "note_${UUID.randomUUID().toString().take(8)}",
                title = "${note.title} Copy",
                createdAt = now + index,
                updatedAt = now + index,
                lastOpenedAt = now + index
            ).toEntity()
        }
        noteDao.insertAll(copies)
    }

    suspend fun moveNotesToFolder(noteIds: List<String>, folderId: String?) = withContext(Dispatchers.IO) {
        noteDao.moveToFolder(noteIds, folderId, System.currentTimeMillis())
    }

    suspend fun mergeNotes(notes: List<NoteModel>, mergedTitle: String): NoteModel = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val allPages = notes.flatMap { it.pages }.ifEmpty {
            listOf(NotePage(id = "page_${UUID.randomUUID().toString().take(8)}"))
        }
        val merged = NoteModel(
            id = "note_${UUID.randomUUID().toString().take(8)}",
            title = mergedTitle,
            folderId = notes.firstOrNull()?.folderId,
            coverDrawableKey = notes.firstOrNull()?.coverDrawableKey,
            coverColorHex = notes.firstOrNull()?.coverColorHex ?: 0xFFFFFFFF,
            label = notes.firstOrNull()?.label ?: "Merged",
            pages = allPages,
            createdAt = now,
            updatedAt = now,
            lastOpenedAt = now
        )
        noteDao.insert(merged.toEntity())
        merged
    }

    suspend fun deleteNotes(noteIds: List<String>) = withContext(Dispatchers.IO) {
        if (noteIds.isNotEmpty()) {
            noteDao.deleteByIds(noteIds)
        }
    }

    suspend fun createCard(front: String, back: String, tag: String, colorLabel: CardColorLabel) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val normalizedTag = if (tag.isBlank()) "#No tag" else if (tag.startsWith("#")) tag.trim() else "#${tag.trim()}"
        if (normalizedTag != "#No tag") {
            tagDao.insert(TagEntity(normalizedTag, now))
        }
        cardDao.insert(
            StudyCardEntity(
                id = "card_${UUID.randomUUID().toString().take(8)}",
                front = front.trim(),
                back = back.trim(),
                tag = normalizedTag,
                colorLabel = colorLabel.name,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateCard(card: StudyCardEntity) = withContext(Dispatchers.IO) {
        if (card.tag != "#No tag" && card.tag.isNotBlank()) {
            tagDao.insert(TagEntity(card.tag, System.currentTimeMillis()))
        }
        cardDao.insert(card.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteCard(cardId: String) = withContext(Dispatchers.IO) {
        cardDao.deleteById(cardId)
    }

    suspend fun addTag(name: String) = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (clean.isBlank()) return@withContext
        val formatted = if (clean.startsWith("#")) clean else "#$clean"
        tagDao.insert(TagEntity(formatted, System.currentTimeMillis()))
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = prefs.toAppSettings()
            val updated = transform(current)
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.IS_VIP] = updated.isVip
            prefs[Keys.AUTO_BACKUP] = updated.autoBackupEnabled
            prefs[Keys.CLOUD_PROVIDER] = updated.cloudProvider.name
            prefs[Keys.IMAGE_OPTIMIZATION] = updated.imageOptimizationEnabled
            prefs[Keys.BACKUP_USED_MB] = updated.backupUsedMb
            prefs[Keys.AI_POINTS] = updated.aiPoints
            if (updated.lastBackupAt != null) {
                prefs[Keys.LAST_BACKUP_AT] = updated.lastBackupAt
            }
            prefs[Keys.SORT_OPTION] = updated.sortOption.name
            prefs[Keys.SORT_ASC] = updated.sortAscending
            prefs[Keys.STYLUS_ONLY] = updated.stylusOnlyMode
            prefs[Keys.UNIVERSAL_STYLUS] = updated.universalStylusMode
            prefs[Keys.STYLUS_PRIMARY] = updated.stylusPrimaryAction.name
            prefs[Keys.STYLUS_SECONDARY] = updated.stylusSecondaryAction.name
            prefs[Keys.DEF_TEMPLATE] = updated.defaultTemplate.name
            prefs[Keys.DEF_TONE] = updated.defaultPaperTone.name
            prefs[Keys.DEF_WIDTH] = updated.defaultPageWidthPx
            prefs[Keys.DEF_HEIGHT] = updated.defaultPageHeightPx
            prefs[Keys.DEF_DENSITY] = updated.defaultTemplateDensity
            prefs[Keys.DEF_LINE_WIDTH] = updated.defaultTemplateLineWidth
        }
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        noteDao.deleteAll()
        cardDao.deleteAll()
        context.settingsDataStore.edit { it.clear() }
        ensureSeedData()
    }

    suspend fun exportNotesToFile(
        notes: List<NoteModel>,
        fileName: String,
        format: ExportFormat,
        selectedPageIndices: Set<Int>?
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9_\\- ]"), "_").ifBlank { "Kilonotes_Export" }
        val outFile = File(exportDir, "$safeName${format.extension}")

        val pagesToExport = if (notes.size == 1 && selectedPageIndices != null) {
            val all = notes.first().pages
            all.filterIndexed { index, _ -> index in selectedPageIndices }.ifEmpty { all }
        } else {
            notes.flatMap { it.pages }
        }

        when (format) {
            ExportFormat.PDF -> {
                val doc = PdfDocument()
                val width = 595
                val height = 842
                pagesToExport.forEachIndexed { idx, page ->
                    val pageInfo = PdfDocument.PageInfo.Builder(width, height, idx + 1).create()
                    val pdfPage = doc.startPage(pageInfo)
                    drawPageOnCanvas(pdfPage.canvas, page, width.toFloat(), height.toFloat())
                    doc.finishPage(pdfPage)
                }
                FileOutputStream(outFile).use { doc.writeTo(it) }
                doc.close()
            }
            ExportFormat.JPG -> {
                val width = 900
                val height = 1200
                val firstPage = pagesToExport.firstOrNull() ?: NotePage(id = "empty")
                val bitmap = createBitmap(width, height)
                val canvas = Canvas(bitmap)
                drawPageOnCanvas(canvas, firstPage, width.toFloat(), height.toFloat())
                FileOutputStream(outFile).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
                bitmap.recycle()
            }
            ExportFormat.KILONOTES_ZIP -> {
                ZipOutputStream(FileOutputStream(outFile)).use { zip ->
                    notes.forEachIndexed { idx, note ->
                        val entry = ZipEntry("${idx + 1}_${note.title.replace(" ", "_")}.json")
                        zip.putNextEntry(entry)
                        zip.write(KilonotesDatabase.pagesAdapter.toJson(note.pages).toByteArray())
                        zip.closeEntry()
                    }
                    pagesToExport.forEachIndexed { idx, page ->
                        val bitmap = createBitmap(600, 800)
                        drawPageOnCanvas(Canvas(bitmap), page, 600f, 800f)
                        val bytes = ByteArrayOutputStream().also {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 90, it)
                        }.toByteArray()
                        bitmap.recycle()
                        zip.putNextEntry(ZipEntry("page_${idx + 1}.png"))
                        zip.write(bytes)
                        zip.closeEntry()
                    }
                }
            }
        }
        outFile
    }

    private fun drawPageOnCanvas(canvas: Canvas, page: NotePage, w: Float, h: Float) {
        canvas.drawColor(page.paperTone.bgHex.toInt())
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = page.paperTone.lineHex.toInt()
            strokeWidth = 1.5f
        }
        when (page.template) {
            PaperTemplate.LINED -> {
                var y = h * 0.1f
                while (y < h * 0.94f) {
                    canvas.drawLine(w * 0.06f, y, w * 0.94f, y, gridPaint)
                    y += h * 0.042f
                }
            }
            PaperTemplate.GRID -> {
                val step = w * 0.05f
                var x = step
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, gridPaint)
                    x += step
                }
                var y = step
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, gridPaint)
                    y += step
                }
            }
            PaperTemplate.DOTTED -> {
                val step = w * 0.05f
                var y = step
                while (y < h) {
                    var x = step
                    while (x < w) {
                        canvas.drawCircle(x, y, 2f, gridPaint)
                        x += step
                    }
                    y += step
                }
            }
            PaperTemplate.CORNELL -> {
                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = "#FCA5A5".toColorInt()
                    strokeWidth = 2f
                }
                canvas.drawLine(0f, h * 0.13f, w, h * 0.13f, dividerPaint)
                canvas.drawLine(w * 0.28f, h * 0.13f, w * 0.28f, h * 0.84f, dividerPaint)
                canvas.drawLine(0f, h * 0.84f, w, h * 0.84f, gridPaint)
            }
            PaperTemplate.TWO_COLUMN -> {
                canvas.drawLine(w * 0.5f, h * 0.08f, w * 0.5f, h * 0.94f, gridPaint)
                var y = h * 0.1f
                while (y < h * 0.94f) {
                    canvas.drawLine(w * 0.06f, y, w * 0.94f, y, gridPaint)
                    y += h * 0.045f
                }
            }
            PaperTemplate.MUSIC_STAFF -> {
                var staffTop = h * 0.12f
                val gap = h * 0.014f
                while (staffTop + gap * 4 < h * 0.92f) {
                    for (lineIdx in 0..4) {
                        val y = staffTop + lineIdx * gap
                        canvas.drawLine(w * 0.07f, y, w * 0.93f, y, gridPaint)
                    }
                    staffTop += gap * 7.5f
                }
            }
            PaperTemplate.BLANK -> Unit
        }

        // Draw text content
        if (page.textContent.isNotBlank()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = page.paperTone.inkHex.toInt()
                textSize = w * 0.032f
            }
            var yPos = h * 0.10f
            page.textContent.lines().forEach { line ->
                if (yPos < h * 0.95f) {
                    canvas.drawText(line.take(65), w * 0.08f, yPos, textPaint)
                    yPos += w * 0.048f
                }
            }
        }

        // Draw shapes
        page.shapes.forEach { shape ->
            val sx = shape.startX * w
            val sy = shape.startY * h
            val ex = shape.endX * w
            val ey = shape.endY * h
            val left = minOf(sx, ex)
            val top = minOf(sy, ey)
            val right = maxOf(sx, ex)
            val bottom = maxOf(sy, ey)
            if (shape.fillOpacity > 0.01f) {
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = shape.fillColorHex.toInt()
                    alpha = (shape.fillOpacity * 255).toInt().coerceIn(0, 255)
                    style = Paint.Style.FILL
                }
                when (shape.type) {
                    ShapeType.CIRCLE, ShapeType.SPHERE, ShapeType.TORUS ->
                        canvas.drawOval(RectF(left, top, right, bottom), fillPaint)
                    else -> {
                        val rx = minOf(right - left, bottom - top) * (shape.cornerRadiusRatio * 0.5f)
                        canvas.drawRoundRect(RectF(left, top, right, bottom), rx, rx, fillPaint)
                    }
                }
            }
            val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = shape.colorHex.toInt()
                alpha = (shape.borderOpacity * 255).toInt().coerceIn(0, 255)
                strokeWidth = shape.strokeWidth * (w / 400f)
                style = Paint.Style.STROKE
            }
            when (shape.type) {
                ShapeType.CIRCLE, ShapeType.SPHERE, ShapeType.TORUS ->
                    canvas.drawOval(RectF(left, top, right, bottom), shapePaint)
                ShapeType.LINE, ShapeType.ARROW, ShapeType.DOUBLE_ARROW, ShapeType.CURVE ->
                    canvas.drawLine(sx, sy, ex, ey, shapePaint)
                ShapeType.TRIANGLE, ShapeType.CONE, ShapeType.PYRAMID -> {
                    val path = Path().apply {
                        moveTo((left + right) / 2f, top)
                        lineTo(right, bottom)
                        lineTo(left, bottom)
                        close()
                    }
                    canvas.drawPath(path, shapePaint)
                }
                else -> {
                    val rx = minOf(right - left, bottom - top) * (shape.cornerRadiusRatio * 0.5f)
                    canvas.drawRoundRect(RectF(left, top, right, bottom), rx, rx, shapePaint)
                }
            }
        }

        // Draw strokes
        page.strokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = stroke.colorHex.toInt()
                    alpha = if (stroke.isHighlighter) 90 else 255
                    strokeWidth = stroke.strokeWidth * (w / 400f)
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val path = Path()
                path.moveTo(stroke.points.first().x * w, stroke.points.first().y * h)
                stroke.points.drop(1).forEach { pt ->
                    path.lineTo(pt.x * w, pt.y * h)
                }
                canvas.drawPath(path, strokePaint)
            }
        }
    }

    private fun NoteEntity.toModel(): NoteModel {
        val pages = runCatching {
            KilonotesDatabase.pagesAdapter.fromJson(pagesJson)
        }.getOrNull().orEmpty().ifEmpty { listOf(NotePage(id = "p_1")) }
        return NoteModel(
            id = id,
            title = title,
            folderId = folderId,
            coverDrawableKey = coverDrawableKey,
            coverColorHex = coverColorHex,
            label = label,
            pages = pages,
            createdAt = createdAt,
            updatedAt = updatedAt,
            lastOpenedAt = lastOpenedAt
        )
    }

    private fun NoteModel.toEntity(): NoteEntity {
        return NoteEntity(
            id = id,
            title = title,
            folderId = folderId,
            coverDrawableKey = coverDrawableKey,
            coverColorHex = coverColorHex,
            label = label,
            pagesJson = KilonotesDatabase.pagesAdapter.toJson(pages),
            createdAt = createdAt,
            updatedAt = updatedAt,
            lastOpenedAt = lastOpenedAt
        )
    }
}
