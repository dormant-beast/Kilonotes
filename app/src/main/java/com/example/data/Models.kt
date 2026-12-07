package com.example.data

import com.squareup.moshi.JsonClass

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class MainTab(val label: String) {
    NOTE("Note"),
    CARD("Card"),
    STORE("Store")
}

enum class SortOption(val label: String) {
    TYPE("Type"),
    TITLE("Title"),
    MODIFICATION_TIME("Modification time"),
    LAST_OPEN("Last open"),
    LABEL("Label")
}

enum class TemplateCategory(val label: String) {
    BASIC("Basic"),
    EDUCATION("Education"),
    MUSIC("Music")
}

enum class PaperTemplate(
    val displayName: String,
    val shortName: String,
    val category: TemplateCategory
) {
    BLANK("Blank", "Blank", TemplateCategory.BASIC),
    LINED("Rule", "Rule", TemplateCategory.BASIC),
    GRID("Grid", "Grid", TemplateCategory.BASIC),
    DOTTED("Dot", "Dot", TemplateCategory.BASIC),
    CORNELL("Cornell Note", "Cornell", TemplateCategory.EDUCATION),
    TWO_COLUMN("2-Column Study", "2-Col", TemplateCategory.EDUCATION),
    MUSIC_STAFF("Music Staff", "Staff", TemplateCategory.MUSIC)
}

enum class PaperTone(
    val label: String,
    val bgHex: Long,
    val inkHex: Long,
    val lineHex: Long
) {
    WHITE("Light Paper", 0xFFFFFFFFL, 0xFF1E293BL, 0xFFE2E8F0L),
    CREAM("Warm Cream", 0xFFFDF8ECL, 0xFF292524L, 0xFFE7DEC8L),
    KRAFT("Kraft Tan", 0xFFD9C39EL, 0xFF292018L, 0xFFBFA67EL),
    SLATE_TINT("Cool Slate", 0xFFDCE4EEL, 0xFF1E293BL, 0xFFBFCAD8L),
    CHARCOAL("Charcoal", 0xFF2B2D32L, 0xFFF1F5F9L, 0xFF3F434CL),
    DARK("Dark Canvas", 0xFF0B0E14L, 0xFFF1F5F9L, 0xFF232936L)
}

enum class PageSizePreset(val label: String, val widthPx: Int, val heightPx: Int) {
    A3("A3", 3508, 4961),
    A4("A4", 2480, 3508),
    A5("A5", 1748, 2480),
    A6("A6", 1240, 1748),
    A7("A7 (Suitable for phones)", 874, 1240),
    WIDESCREEN("16:9 Widescreen", 5331, 2999)
}

enum class EditorTool(val label: String) {
    HAND("Hand / Pan"),
    PEN("Pen"),
    CREATIVE_BRUSH("Creative brush"),
    HIGHLIGHTER("Highlighter"),
    ERASER("Eraser"),
    TAPE("Tape"),
    LASSO("Lasso"),
    SHAPE("Shape"),
    TEXT_BOX("Text Box"),
    STICKY_NOTE("Sticky Note"),
    LASER("Laser")
}

enum class PenStyle(val label: String) {
    FOUNTAIN("Fountain"),
    BALL("Ball"),
    CALLIGRAPHY("Calligraphy")
}

enum class CreativeBrushType(val label: String) {
    PENCIL("Pencil"),
    CRAYON("Crayon"),
    MARKER("Marker")
}

enum class LinePattern(val label: String) {
    SOLID("Solid"),
    DOTTED("Dotted"),
    DASHED("Dashed"),
    SHORT_LONG_DASH("Short-Long"),
    DASH_DOT("Dash-Dot"),
    LONG_DASH_DOT("Long Dash-Dot")
}

enum class CanvasObjectFilter(val label: String) {
    PEN("Pen"),
    BRUSH("Brush"),
    HIGHLIGHTER("Highlighter"),
    TAPE("Tape"),
    SHAPE("Shape"),
    TEXT("Text"),
    STICKY("Sticky")
}

enum class LassoMode(val label: String) {
    FREEFORM("Freeform"),
    RECTANGLE("Rectangle")
}

enum class StraightLineMode(val label: String) {
    NEVER("Never"),
    AUTO("Auto"),
    ALWAYS("Always")
}

enum class StylusButtonAction(val label: String, val shortLabel: String) {
    CYCLE_TOOLS("Cycle Tools (Pen → Brush → Highlighter → Eraser)", "Cycle Tools"),
    TOGGLE_PEN_ERASER("Toggle Pen ↔ Eraser", "Pen ↔ Eraser"),
    NEXT_PAGE("Next Page (Double-tap: Previous)", "Next / Prev Page"),
    PREV_PAGE("Previous Page", "Previous Page"),
    UNDO("Undo Last Action", "Undo"),
    NONE("Disabled", "Off")
}

enum class ShapeType(val label: String) {
    // Page 1
    CIRCLE("Circle"),
    TRIANGLE("Triangle"),
    RECTANGLE("Rectangle"),
    DIAMOND("Diamond"),
    PARALLELOGRAM("Parallelogram"),
    TRAPEZOID("Trapezoid"),
    LINE("Line"),
    ARROW("Arrow"),
    DOUBLE_ARROW("Block Arrow"),
    CURVE("Curve"),
    GRAPH_NODES("Network"),
    HEXAGON("Hexagon"),
    PIE("Pie"),
    ARC("Arc"),
    STAR("Star"),
    SPHERE("Sphere"),
    CONE("Cone"),
    CYLINDER("Cylinder"),
    // Page 2
    CUBE("Cube"),
    PYRAMID("Pyramid"),
    PRISM("Prism"),
    TORUS("Ring"),
    SIN_WAVE("sin"),
    COS_WAVE("cos"),
    AXES("Axes"),
    PARABOLA_X2("x²"),
    CUBIC_X3("x³"),
    BRACE("{"),
    HEART("Heart"),
    SPEECH_RECT("Callout"),
    SPEECH_OVAL("Bubble"),
    THOUGHT_CLOUD("Cloud")
}

enum class CardColorLabel(val displayName: String, val colorHex: Long) {
    NONE("All", 0xFF64748B),
    RED("Red", 0xFFEF4444),
    YELLOW("Yellow", 0xFFF59E0B),
    GREEN("Green", 0xFF10B981),
    BLUE("Blue", 0xFF3B82F6),
    PURPLE("Purple", 0xFF8B5CF6)
}

enum class CloudProvider(val displayName: String, val subtitle: String) {
    GOOGLE_DRIVE("Google Drive", "15 GB free cloud sync"),
    DROPBOX("Dropbox", "Instant workspace sync"),
    BAIDU_CLOUD("Baidu Cloud", "High-speed study backup")
}

enum class ExportFormat(val extension: String, val label: String, val mimeType: String) {
    PDF(".pdf", ".PDF", "application/pdf"),
    JPG(".jpg", ".JPG", "image/jpeg"),
    KILONOTES_ZIP(".zip", "Kilonotes ZIP", "application/zip")
}

enum class StoreCategory(val label: String) {
    ALL("All"),
    STUDY_PLANNERS("Study Planners"),
    CORNELL_NOTES("Cornell Notes"),
    PAPER_TEMPLATES("Paper Templates"),
    COVERS_STICKERS("Covers & Stickers")
}

@JsonClass(generateAdapter = true)
data class PointData(
    val x: Float,
    val y: Float,
    val pressure: Float = 0.5f
)

@JsonClass(generateAdapter = true)
data class StrokeData(
    val id: String,
    val colorHex: Long,
    val strokeWidth: Float,
    val isHighlighter: Boolean = false,
    val penStyle: PenStyle = PenStyle.BALL,
    val brushType: CreativeBrushType? = null,
    val linePattern: LinePattern = LinePattern.SOLID,
    val isTape: Boolean = false,
    val tapePattern: Boolean = false,
    val locked: Boolean = false,
    val groupId: String? = null,
    val points: List<PointData>
)

@JsonClass(generateAdapter = true)
data class TextBoxData(
    val id: String,
    val x: Float,
    val y: Float,
    val text: String,
    val colorHex: Long = 0xFF1E293B
)

@JsonClass(generateAdapter = true)
data class StickyNoteData(
    val id: String,
    val x: Float,
    val y: Float,
    val text: String,
    val colorHex: Long = 0xFFFEF3C7
)

@JsonClass(generateAdapter = true)
data class ShapeData(
    val id: String,
    val type: ShapeType,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val colorHex: Long,
    val strokeWidth: Float,
    val borderOpacity: Float = 1f,
    val fillColorHex: Long = 0xFF0F172AL,
    val fillOpacity: Float = 0f,
    val cornerRadiusRatio: Float = 0f,
    val linePattern: LinePattern = LinePattern.SOLID,
    val locked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class NotePage(
    val id: String,
    val template: PaperTemplate = PaperTemplate.LINED,
    val paperTone: PaperTone = PaperTone.DARK,
    val widthPx: Int = 5331,
    val heightPx: Int = 2999,
    val density: Int = 3,
    val lineWidth: Int = 5,
    val textContent: String = "",
    val strokes: List<StrokeData> = emptyList(),
    val textBoxes: List<TextBoxData> = emptyList(),
    val stickyNotes: List<StickyNoteData> = emptyList(),
    val shapes: List<ShapeData> = emptyList()
)

data class NoteModel(
    val id: String,
    val title: String,
    val folderId: String?,
    val coverDrawableKey: String? = null,
    val coverColorHex: Long = 0xFFFFFFFF,
    val label: String = "Study",
    val pages: List<NotePage>,
    val createdAt: Long,
    val updatedAt: Long,
    val lastOpenedAt: Long
)

data class StoreTemplateItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: StoreCategory,
    val paperTemplate: PaperTemplate,
    val coverDrawableKey: String? = null,
    val accentColorHex: Long,
    val defaultTitle: String,
    val starterText: String,
    val isPremium: Boolean = false
)

data class VideoTutorialItem(
    val id: String,
    val title: String,
    val duration: String,
    val description: String,
    val accentHex: Long
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isVip: Boolean = false,
    val autoBackupEnabled: Boolean = true,
    val cloudProvider: CloudProvider = CloudProvider.GOOGLE_DRIVE,
    val imageOptimizationEnabled: Boolean = true,
    val backupUsedMb: Float = 184.5f,
    val backupTotalMb: Float = 2048f,
    val aiPoints: Int = 120,
    val lastBackupAt: Long? = null,
    val sortOption: SortOption = SortOption.MODIFICATION_TIME,
    val sortAscending: Boolean = false,
    val stylusOnlyMode: Boolean = true,
    val universalStylusMode: Boolean = false,
    val stylusPrimaryAction: StylusButtonAction = StylusButtonAction.CYCLE_TOOLS,
    val stylusSecondaryAction: StylusButtonAction = StylusButtonAction.NEXT_PAGE,
    val defaultTemplate: PaperTemplate = PaperTemplate.LINED,
    val defaultPaperTone: PaperTone = PaperTone.DARK,
    val defaultPageWidthPx: Int = 5331,
    val defaultPageHeightPx: Int = 2999,
    val defaultTemplateDensity: Int = 3,
    val defaultTemplateLineWidth: Int = 5
)
