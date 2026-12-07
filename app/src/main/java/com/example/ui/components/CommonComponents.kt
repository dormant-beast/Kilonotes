package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CreativeBrushType
import com.example.data.LinePattern
import com.example.data.MainTab
import com.example.data.NoteModel
import com.example.data.NotePage
import com.example.data.PaperTemplate
import com.example.data.PaperTone
import com.example.data.PenStyle
import com.example.data.PointData
import com.example.data.ShapeData
import com.example.data.ShapeType
import com.example.data.StrokeData
import com.example.ui.theme.LavenderBg
import com.example.ui.theme.LavenderText
import com.example.ui.theme.MintBg
import com.example.ui.theme.MintText
import com.example.ui.theme.PeachBg
import com.example.ui.theme.PeachText
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBg
import com.example.ui.theme.SkyText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

val KilonotesEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

fun Modifier.pressScale(enabled: Boolean = true): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = 180, easing = KilonotesEasing),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(Date(millis))
}

@DrawableRes
fun resolveCoverDrawable(key: String?): Int? = when (key) {
    "img_cover_study_planner" -> R.drawable.img_cover_study_planner
    "img_cover_cornell_minimal" -> R.drawable.img_cover_cornell_minimal
    "img_cover_botanical_journal" -> R.drawable.img_cover_botanical_journal
    else -> null
}

@Composable
fun FrostedBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, spotColor = Color(0x33000000)),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val pillWidth by animateDpAsState(
                        targetValue = if (isSelected) 56.dp else 0.dp,
                        animationSpec = tween(250, easing = KilonotesEasing),
                        label = "tab_pill_width"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "tab_tint"
                    )
                    val icon = when (tab) {
                        MainTab.NOTE -> if (isSelected) Icons.Filled.Description else Icons.Outlined.Description
                        MainTab.CARD -> if (isSelected) Icons.Filled.Style else Icons.Outlined.Style
                        MainTab.STORE -> if (isSelected) Icons.Filled.Storefront else Icons.Outlined.Storefront
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("bottom_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (pillWidth > 2.dp) {
                                Box(
                                    modifier = Modifier
                                        .width(pillWidth)
                                        .height(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                )
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = tint
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PastelTagPill(
    tag: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when {
        tag.contains("guide", ignoreCase = true) -> SkyBg to SkyText
        tag.contains("study", ignoreCase = true) -> MintBg to MintText
        tag.contains("life", ignoreCase = true) -> LavenderBg to LavenderText
        tag.contains("no tag", ignoreCase = true) -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        else -> PeachBg to PeachText
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KilonotesToast(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(220)) + slideInVertically(tween(260, easing = KilonotesEasing)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 2 },
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1E242E),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .border(1.dp, Color(0xFF333D4B), CircleShape)
                    .testTag("toast_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun NoteThumbnailPreview(
    note: NoteModel,
    modifier: Modifier = Modifier
) {
    val firstPage = note.pages.firstOrNull() ?: NotePage(id = "preview")
    val coverRes = resolveCoverDrawable(note.coverDrawableKey)
    val paperBg = Color(firstPage.paperTone.bgHex)
    val paperInk = Color(firstPage.paperTone.inkHex)

    Box(
        modifier = modifier
            .background(paperBg)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPaperTemplate(
                template = firstPage.template,
                paperTone = firstPage.paperTone,
                scaleDown = true,
                density = firstPage.density,
                lineWidth = firstPage.lineWidth
            )
            drawPageVectors(firstPage)
        }

        if (firstPage.textContent.isNotBlank()) {
            Text(
                text = firstPage.textContent,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    lineHeight = 11.sp
                ),
                color = paperInk.copy(alpha = 0.85f),
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(
                        start = if (firstPage.template == PaperTemplate.CORNELL) 34.dp else 10.dp,
                        top = if (coverRes != null) 46.dp else 12.dp,
                        end = 10.dp,
                        bottom = 10.dp
                    )
            )
        }

        if (coverRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .align(Alignment.TopCenter)
            ) {
                Image(
                    painter = painterResource(id = coverRes),
                    contentDescription = "${note.title} cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f))
                            )
                        )
                )
            }
        }

        if (note.pages.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0F172A))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${note.pages.size}p",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                .border(0.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = note.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

fun DrawScope.drawPaperTemplate(
    template: PaperTemplate,
    paperTone: PaperTone = PaperTone.DARK,
    scaleDown: Boolean = false,
    density: Int = 3,
    lineWidth: Int = 5
) {
    drawRect(color = Color(paperTone.bgHex))
    val lineColor = Color(paperTone.lineHex)
    val isDarkTone = paperTone == PaperTone.DARK || paperTone == PaperTone.CHARCOAL
    val marginColor = if (isDarkTone) Color(0xFF7F1D1D) else Color(0xFFFCA5A5)
    val densityScale = (1.35f - density.coerceIn(1, 10) * 0.08f).coerceIn(0.55f, 1.3f)
    val strokeW = (if (scaleDown) 0.55f else 0.75f) + lineWidth.coerceIn(1, 10) * (if (scaleDown) 0.12f else 0.25f)
    when (template) {
        PaperTemplate.BLANK -> Unit
        PaperTemplate.LINED -> {
            val step = (size.height / (if (scaleDown) 12f else 20f)) * densityScale
            var y = step * 1.4f
            while (y < size.height * 0.95f) {
                drawLine(lineColor, Offset(size.width * 0.06f, y), Offset(size.width * 0.94f, y), strokeW)
                y += step
            }
        }
        PaperTemplate.GRID -> {
            val step = (size.width / (if (scaleDown) 9f else 16f)) * densityScale
            var x = step
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeW)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeW)
                y += step
            }
        }
        PaperTemplate.DOTTED -> {
            val step = (size.width / (if (scaleDown) 8f else 15f)) * densityScale
            val dotRadius = (if (scaleDown) 1.0f else 1.5f) + lineWidth * (if (scaleDown) 0.1f else 0.2f)
            var y = step
            while (y < size.height) {
                var x = step
                while (x < size.width) {
                    drawCircle(lineColor.copy(alpha = 0.85f), radius = dotRadius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        PaperTemplate.CORNELL -> {
            val headerY = size.height * 0.13f
            val cueX = size.width * 0.28f
            val summaryY = size.height * 0.84f
            drawLine(marginColor, Offset(0f, headerY), Offset(size.width, headerY), strokeW * 1.25f)
            drawLine(marginColor, Offset(cueX, headerY), Offset(cueX, summaryY), strokeW * 1.25f)
            drawLine(lineColor, Offset(0f, summaryY), Offset(size.width, summaryY), strokeW * 1.25f)
            val step = (size.height / (if (scaleDown) 12f else 20f)) * densityScale
            var y = headerY + step
            while (y < summaryY) {
                drawLine(lineColor.copy(alpha = 0.7f), Offset(cueX + 4f, y), Offset(size.width * 0.95f, y), strokeW)
                y += step
            }
        }
        PaperTemplate.TWO_COLUMN -> {
            drawLine(marginColor, Offset(size.width * 0.5f, size.height * 0.08f), Offset(size.width * 0.5f, size.height * 0.94f), strokeW * 1.2f)
            val step = (size.height / (if (scaleDown) 12f else 20f)) * densityScale
            var y = step * 1.5f
            while (y < size.height * 0.94f) {
                drawLine(lineColor.copy(alpha = 0.75f), Offset(size.width * 0.06f, y), Offset(size.width * 0.94f, y), strokeW)
                y += step
            }
        }
        PaperTemplate.MUSIC_STAFF -> {
            val gap = (size.height / (if (scaleDown) 34f else 56f)) * densityScale
            var staffTop = size.height * 0.1f
            while (staffTop + gap * 4 < size.height * 0.93f) {
                for (i in 0..4) {
                    val y = staffTop + i * gap
                    drawLine(lineColor, Offset(size.width * 0.06f, y), Offset(size.width * 0.94f, y), strokeW)
                }
                staffTop += gap * 7.5f
            }
        }
    }
}

fun linePatternEffect(pattern: LinePattern, strokeWidthPx: Float): PathEffect? {
    val u = strokeWidthPx.coerceAtLeast(3f)
    return when (pattern) {
        LinePattern.SOLID -> null
        LinePattern.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(1f, u * 1.7f + 5f), 0f)
        LinePattern.DASHED -> PathEffect.dashPathEffect(floatArrayOf(u * 2.6f + 8f, u * 1.6f + 6f), 0f)
        LinePattern.SHORT_LONG_DASH -> PathEffect.dashPathEffect(floatArrayOf(u * 1.5f + 4f, u * 1.2f + 4f, u * 4f + 8f, u * 1.2f + 4f), 0f)
        LinePattern.DASH_DOT -> PathEffect.dashPathEffect(floatArrayOf(u * 3f + 8f, u * 1.2f + 5f, 2f, u * 1.2f + 5f), 0f)
        LinePattern.LONG_DASH_DOT -> PathEffect.dashPathEffect(floatArrayOf(u * 5f + 10f, u * 1.4f + 6f, 2f, u * 1.4f + 6f), 0f)
    }
}

fun DrawScope.drawPageVectors(
    page: NotePage,
    selectedStrokeIds: Set<String> = emptySet(),
    tapeRevealed: Boolean = false,
    selectedPointTransform: ((PointData) -> PointData)? = null
) {
    page.shapes.forEach { shape ->
        drawShapeVector(shape)
    }

    page.strokes.forEach { stroke ->
        val isSelected = stroke.id in selectedStrokeIds
        val pts = if (isSelected && selectedPointTransform != null) {
            stroke.points.map(selectedPointTransform)
        } else {
            stroke.points
        }
        drawStyledStroke(
            points = pts,
            colorHex = stroke.colorHex,
            strokeWidth = stroke.strokeWidth,
            isHighlighter = stroke.isHighlighter,
            penStyle = stroke.penStyle,
            brushType = stroke.brushType,
            linePattern = stroke.linePattern,
            isTape = stroke.isTape,
            tapePattern = stroke.tapePattern,
            tapeRevealed = tapeRevealed,
            isSelected = isSelected
        )
    }
}

fun DrawScope.drawShapeVector(shape: ShapeData) {
    val sx = shape.startX * size.width
    val sy = shape.startY * size.height
    val ex = shape.endX * size.width
    val ey = shape.endY * size.height
    val left = minOf(sx, ex)
    val top = minOf(sy, ey)
    val right = maxOf(sx, ex)
    val bottom = maxOf(sy, ey)
    val w = (right - left).coerceAtLeast(2f)
    val h = (bottom - top).coerceAtLeast(2f)
    val cx = (left + right) / 2f
    val cy = (top + bottom) / 2f

    val borderColor = Color(shape.colorHex).copy(alpha = shape.borderOpacity.coerceIn(0f, 1f))
    val fillColor = Color(shape.fillColorHex).copy(alpha = shape.fillOpacity.coerceIn(0f, 1f))
    val widthPx = (shape.strokeWidth * (size.width / 360f)).coerceAtLeast(1.5f)
    val effect = linePatternEffect(shape.linePattern, widthPx)
    val strokeStyle = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = effect)

    fun drawClosedShape(path: Path) {
        if (shape.fillOpacity > 0.01f) {
            drawPath(path = path, color = fillColor, style = Fill)
        }
        if (shape.borderOpacity > 0.01f) {
            drawPath(path = path, color = borderColor, style = strokeStyle)
        }
    }

    when (shape.type) {
        ShapeType.RECTANGLE -> {
            val r = min(w, h) * (shape.cornerRadiusRatio.coerceIn(0f, 0.5f))
            if (shape.fillOpacity > 0.01f) {
                drawRoundRect(fillColor, Offset(left, top), Size(w, h), CornerRadius(r, r), style = Fill)
            }
            if (shape.borderOpacity > 0.01f) {
                drawRoundRect(borderColor, Offset(left, top), Size(w, h), CornerRadius(r, r), style = strokeStyle)
            }
        }
        ShapeType.CIRCLE -> {
            if (shape.fillOpacity > 0.01f) drawOval(fillColor, Offset(left, top), Size(w, h), style = Fill)
            if (shape.borderOpacity > 0.01f) drawOval(borderColor, Offset(left, top), Size(w, h), style = strokeStyle)
        }
        ShapeType.TRIANGLE -> {
            val p = Path().apply {
                moveTo(cx, top)
                lineTo(right, bottom)
                lineTo(left, bottom)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.DIAMOND -> {
            val p = Path().apply {
                moveTo(cx, top)
                lineTo(right, cy)
                lineTo(cx, bottom)
                lineTo(left, cy)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.PARALLELOGRAM -> {
            val skew = w * 0.2f
            val p = Path().apply {
                moveTo(left + skew, top)
                lineTo(right, top)
                lineTo(right - skew, bottom)
                lineTo(left, bottom)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.TRAPEZOID -> {
            val inset = w * 0.18f
            val p = Path().apply {
                moveTo(left + inset, top)
                lineTo(right - inset, top)
                lineTo(right, bottom)
                lineTo(left, bottom)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.HEXAGON -> {
            val p = Path().apply {
                for (i in 0..5) {
                    val ang = Math.toRadians((60 * i - 30).toDouble())
                    val px = cx + (w / 2f) * cos(ang).toFloat()
                    val py = cy + (h / 2f) * sin(ang).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.STAR -> {
            val p = Path().apply {
                for (i in 0 until 10) {
                    val radRatio = if (i % 2 == 0) 0.5f else 0.22f
                    val ang = Math.toRadians((i * 36 - 90).toDouble())
                    val px = cx + w * radRatio * cos(ang).toFloat()
                    val py = cy + h * radRatio * sin(ang).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.PIE -> {
            val p = Path().apply {
                moveTo(cx, cy)
                arcTo(Rect(left, top, right, bottom), -90f, 270f, false)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.ARC -> {
            drawArc(
                color = borderColor,
                startAngle = -60f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(left, top),
                size = Size(w, h),
                style = strokeStyle
            )
        }
        ShapeType.LINE -> {
            drawLine(borderColor, Offset(sx, sy), Offset(ex, ey), widthPx, StrokeCap.Round, pathEffect = effect)
        }
        ShapeType.ARROW -> {
            drawLine(borderColor, Offset(sx, sy), Offset(ex, ey), widthPx, StrokeCap.Round, pathEffect = effect)
            val angle = atan2((ey - sy).toDouble(), (ex - sx).toDouble())
            val headLen = (14f * (size.width / 360f)).coerceAtLeast(6f)
            val p1 = Offset((ex - headLen * cos(angle - Math.PI / 6)).toFloat(), (ey - headLen * sin(angle - Math.PI / 6)).toFloat())
            val p2 = Offset((ex - headLen * cos(angle + Math.PI / 6)).toFloat(), (ey - headLen * sin(angle + Math.PI / 6)).toFloat())
            drawLine(borderColor, Offset(ex, ey), p1, widthPx, StrokeCap.Round)
            drawLine(borderColor, Offset(ex, ey), p2, widthPx, StrokeCap.Round)
        }
        ShapeType.DOUBLE_ARROW -> {
            val shaftH = h * 0.4f
            val headW = w * 0.35f
            val p = Path().apply {
                moveTo(left, cy - shaftH / 2f)
                lineTo(right - headW, cy - shaftH / 2f)
                lineTo(right - headW, top)
                lineTo(right, cy)
                lineTo(right - headW, bottom)
                lineTo(right - headW, cy + shaftH / 2f)
                lineTo(left, cy + shaftH / 2f)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.CURVE -> {
            val p = Path().apply {
                moveTo(sx, sy)
                cubicTo(sx + (ex - sx) * 0.33f, sy - h * 0.5f, sx + (ex - sx) * 0.66f, ey + h * 0.5f, ex, ey)
            }
            drawPath(p, borderColor, style = strokeStyle)
        }
        ShapeType.GRAPH_NODES -> {
            val n1 = Offset(cx, top + h * 0.16f)
            val n2 = Offset(left + w * 0.18f, bottom - h * 0.18f)
            val n3 = Offset(right - w * 0.18f, bottom - h * 0.18f)
            val rad = min(w, h) * 0.1f
            drawLine(borderColor, n1, n2, widthPx)
            drawLine(borderColor, n2, n3, widthPx)
            drawLine(borderColor, n3, n1, widthPx)
            listOf(n1, n2, n3).forEach { n ->
                drawCircle(if (shape.fillOpacity > 0.01f) fillColor else Color(0xFF1E293B), rad, n)
                drawCircle(borderColor, rad, n, style = Stroke(width = widthPx))
            }
        }
        ShapeType.SPHERE -> {
            if (shape.fillOpacity > 0.01f) drawOval(fillColor, Offset(left, top), Size(w, h), style = Fill)
            drawOval(borderColor, Offset(left, top), Size(w, h), style = strokeStyle)
            drawOval(borderColor.copy(alpha = borderColor.alpha * 0.6f), Offset(left, cy - h * 0.16f), Size(w, h * 0.32f), style = Stroke(widthPx * 0.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))))
        }
        ShapeType.CONE -> {
            val p = Path().apply {
                moveTo(cx, top)
                lineTo(right, bottom - h * 0.15f)
                lineTo(left, bottom - h * 0.15f)
                close()
            }
            drawClosedShape(p)
            drawOval(borderColor, Offset(left, bottom - h * 0.28f), Size(w, h * 0.28f), style = strokeStyle)
        }
        ShapeType.CYLINDER -> {
            val capH = h * 0.22f
            if (shape.fillOpacity > 0.01f) drawRect(fillColor, Offset(left, top + capH / 2f), Size(w, h - capH))
            drawOval(borderColor, Offset(left, top), Size(w, capH), style = strokeStyle)
            drawLine(borderColor, Offset(left, top + capH / 2f), Offset(left, bottom - capH / 2f), widthPx)
            drawLine(borderColor, Offset(right, top + capH / 2f), Offset(right, bottom - capH / 2f), widthPx)
            drawOval(borderColor, Offset(left, bottom - capH), Size(w, capH), style = strokeStyle)
        }
        ShapeType.CUBE -> {
            val off = min(w, h) * 0.24f
            if (shape.fillOpacity > 0.01f) drawRect(fillColor, Offset(left, top + off), Size(w - off, h - off))
            drawRect(borderColor, Offset(left, top + off), Size(w - off, h - off), style = strokeStyle)
            drawRect(borderColor, Offset(left + off, top), Size(w - off, h - off), style = strokeStyle)
            drawLine(borderColor, Offset(left, top + off), Offset(left + off, top), widthPx)
            drawLine(borderColor, Offset(right - off, top + off), Offset(right, top), widthPx)
            drawLine(borderColor, Offset(left, bottom), Offset(left + off, bottom - off), widthPx)
            drawLine(borderColor, Offset(right - off, bottom), Offset(right, bottom - off), widthPx)
        }
        ShapeType.PYRAMID -> {
            val apex = Offset(cx, top)
            val pL = Offset(left, bottom - h * 0.12f)
            val pR = Offset(right, bottom - h * 0.12f)
            val pM = Offset(cx + w * 0.12f, bottom)
            val p = Path().apply {
                moveTo(apex.x, apex.y); lineTo(pL.x, pL.y); lineTo(pM.x, pM.y); lineTo(pR.x, pR.y); close()
            }
            drawClosedShape(p)
            drawLine(borderColor, apex, pM, widthPx)
        }
        ShapeType.PRISM -> {
            val off = w * 0.28f
            val p = Path().apply {
                moveTo(left + (w - off) / 2f, top + h * 0.2f)
                lineTo(right - off, bottom)
                lineTo(left, bottom)
                close()
            }
            drawClosedShape(p)
            drawLine(borderColor, Offset(left + (w - off) / 2f, top + h * 0.2f), Offset(left + (w + off) / 2f, top), widthPx)
            drawLine(borderColor, Offset(right - off, bottom), Offset(right, bottom - h * 0.2f), widthPx)
            drawLine(borderColor, Offset(left + (w + off) / 2f, top), Offset(right, bottom - h * 0.2f), widthPx)
        }
        ShapeType.TORUS -> {
            drawOval(borderColor, Offset(left, top), Size(w, h), style = strokeStyle)
            drawOval(borderColor, Offset(left + w * 0.24f, top + h * 0.28f), Size(w * 0.52f, h * 0.44f), style = strokeStyle)
        }
        ShapeType.SIN_WAVE, ShapeType.COS_WAVE -> {
            val phase = if (shape.type == ShapeType.SIN_WAVE) 0.0 else Math.PI / 2.0
            val p = Path()
            for (i in 0..36) {
                val t = i / 36f
                val px = left + t * w
                val py = cy - sin(t * Math.PI * 2.0 + phase).toFloat() * (h * 0.42f)
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            drawLine(borderColor.copy(alpha = 0.45f), Offset(left, cy), Offset(right, cy), widthPx * 0.6f)
            drawPath(p, borderColor, style = strokeStyle)
        }
        ShapeType.AXES -> {
            val origin = Offset(left + w * 0.22f, bottom - h * 0.22f)
            drawLine(borderColor, origin, Offset(origin.x, top), widthPx, StrokeCap.Round)
            drawLine(borderColor, origin, Offset(right, origin.y), widthPx, StrokeCap.Round)
            drawLine(borderColor, origin, Offset(left, bottom), widthPx, StrokeCap.Round)
        }
        ShapeType.PARABOLA_X2 -> {
            val p = Path()
            for (i in 0..32) {
                val t = (i / 32f) * 2f - 1f
                val px = cx + t * (w * 0.45f)
                val py = bottom - (t * t) * (h * 0.85f)
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            drawPath(p, borderColor, style = strokeStyle)
        }
        ShapeType.CUBIC_X3 -> {
            val p = Path()
            for (i in 0..32) {
                val t = (i / 32f) * 2f - 1f
                val px = cx + t * (w * 0.45f)
                val py = cy - (t * t * t) * (h * 0.45f)
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            drawPath(p, borderColor, style = strokeStyle)
        }
        ShapeType.BRACE -> {
            val p = Path().apply {
                moveTo(right, top)
                quadraticTo(cx, top, cx, top + h * 0.35f)
                quadraticTo(cx, cy, left, cy)
                quadraticTo(cx, cy, cx, bottom - h * 0.35f)
                quadraticTo(cx, bottom, right, bottom)
            }
            drawPath(p, borderColor, style = strokeStyle)
        }
        ShapeType.HEART -> {
            val p = Path().apply {
                moveTo(cx, bottom)
                cubicTo(left - w * 0.08f, cy + h * 0.1f, left, top, cx, top + h * 0.3f)
                cubicTo(right, top, right + w * 0.08f, cy + h * 0.1f, cx, bottom)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.SPEECH_RECT -> {
            val boxB = bottom - h * 0.22f
            val p = Path().apply {
                moveTo(left, top)
                lineTo(right, top)
                lineTo(right, boxB)
                lineTo(left + w * 0.42f, boxB)
                lineTo(left + w * 0.24f, bottom)
                lineTo(left + w * 0.24f, boxB)
                lineTo(left, boxB)
                close()
            }
            drawClosedShape(p)
        }
        ShapeType.SPEECH_OVAL -> {
            val boxB = bottom - h * 0.16f
            if (shape.fillOpacity > 0.01f) drawOval(fillColor, Offset(left, top), Size(w, boxB - top))
            drawOval(borderColor, Offset(left, top), Size(w, boxB - top), style = strokeStyle)
            drawLine(borderColor, Offset(left + w * 0.3f, boxB - h * 0.05f), Offset(left + w * 0.15f, bottom), widthPx)
        }
        ShapeType.THOUGHT_CLOUD -> {
            val r = min(w, h)
            val p = Path().apply {
                addOval(Rect(left + w * 0.08f, top + h * 0.25f, left + w * 0.48f, top + h * 0.72f))
                addOval(Rect(left + w * 0.28f, top + h * 0.1f, left + w * 0.74f, top + h * 0.65f))
                addOval(Rect(left + w * 0.52f, top + h * 0.24f, right - w * 0.05f, top + h * 0.72f))
            }
            drawClosedShape(p)
            drawCircle(borderColor, r * 0.06f, Offset(left + w * 0.25f, bottom - r * 0.15f), style = strokeStyle)
            drawCircle(borderColor, r * 0.035f, Offset(left + w * 0.16f, bottom - r * 0.04f), style = strokeStyle)
        }
    }
}

fun DrawScope.drawStyledStroke(
    points: List<PointData>,
    colorHex: Long,
    strokeWidth: Float,
    isHighlighter: Boolean = false,
    penStyle: PenStyle = PenStyle.BALL,
    brushType: CreativeBrushType? = null,
    linePattern: LinePattern = LinePattern.SOLID,
    isTape: Boolean = false,
    tapePattern: Boolean = false,
    tapeRevealed: Boolean = false,
    isSelected: Boolean = false
) {
    if (points.isEmpty()) return
    val baseW = strokeWidth * (size.width / 360f)
    val baseColor = Color(colorHex)

    if (points.size == 1) {
        val pt = points.first()
        val center = Offset(pt.x * size.width, pt.y * size.height)
        val dotColor = when {
            isTape && tapeRevealed -> baseColor.copy(alpha = 0.24f)
            isHighlighter -> baseColor.copy(alpha = 0.34f)
            else -> baseColor
        }
        val radius = ((if (isTape) baseW * 0.8f else baseW * 0.5f)).coerceAtLeast(1.5f)
        if (isSelected) {
            drawCircle(color = RoyalBlue.copy(alpha = 0.28f), radius = radius + 5f, center = center)
        }
        drawCircle(color = dotColor, radius = radius, center = center)
        return
    }

    if (isSelected) {
        val selPath = buildSmoothPath(points, size.width, size.height)
        drawPath(
            path = selPath,
            color = RoyalBlue.copy(alpha = 0.28f),
            style = Stroke(width = baseW + 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    if (isTape) {
        val path = buildSmoothPath(points, size.width, size.height)
        val tapeW = (baseW * 1.6f).coerceAtLeast(16f)
        if (tapeRevealed) {
            drawPath(
                path = path,
                color = baseColor.copy(alpha = 0.24f),
                style = Stroke(
                    width = tapeW,
                    cap = StrokeCap.Butt,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            )
        } else {
            drawPath(
                path = path,
                color = baseColor.copy(alpha = 0.96f),
                style = Stroke(width = tapeW, cap = StrokeCap.Butt, join = StrokeJoin.Round)
            )
            if (tapePattern) {
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.42f),
                    style = Stroke(
                        width = tapeW * 0.55f,
                        cap = StrokeCap.Butt,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }
        }
        return
    }

    if (brushType != null) {
        when (brushType) {
            CreativeBrushType.PENCIL -> {
                val path = buildSmoothPath(points, size.width, size.height)
                drawPath(
                    path = path,
                    color = baseColor.copy(alpha = 0.52f),
                    style = Stroke(width = baseW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                points.forEachIndexed { idx, pt ->
                    val px = pt.x * size.width
                    val py = pt.y * size.height
                    val jx = ((idx * 37) % 7 - 3) * (baseW * 0.16f)
                    val jy = ((idx * 53) % 7 - 3) * (baseW * 0.16f)
                    drawCircle(
                        color = baseColor.copy(alpha = 0.35f),
                        radius = (baseW * 0.18f).coerceAtLeast(1.2f),
                        center = Offset(px + jx, py + jy)
                    )
                }
            }
            CreativeBrushType.CRAYON -> {
                val path = buildSmoothPath(points, size.width, size.height)
                drawPath(
                    path = path,
                    color = baseColor.copy(alpha = 0.68f),
                    style = Stroke(
                        width = baseW * 1.15f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(baseW * 0.9f, baseW * 0.3f), 0f)
                    )
                )
                drawPath(
                    path = path,
                    color = baseColor.copy(alpha = 0.32f),
                    style = Stroke(width = baseW * 0.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            CreativeBrushType.MARKER -> {
                val path = buildSmoothPath(points, size.width, size.height)
                drawPath(
                    path = path,
                    color = baseColor.copy(alpha = 0.85f),
                    style = Stroke(width = baseW * 1.2f, cap = StrokeCap.Square, join = StrokeJoin.Bevel)
                )
            }
        }
        return
    }

    val pathEffect = linePatternEffect(linePattern, baseW)
    val drawColor = baseColor.copy(alpha = if (isHighlighter) 0.34f else 1f)

    if (!isHighlighter && linePattern == LinePattern.SOLID && (penStyle == PenStyle.FOUNTAIN || penStyle == PenStyle.CALLIGRAPHY)) {
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val p1 = Offset(prev.x * size.width, prev.y * size.height)
            val p2 = Offset(curr.x * size.width, curr.y * size.height)
            val segW = when (penStyle) {
                PenStyle.FOUNTAIN -> {
                    val dist = hypot((p2.x - p1.x).toDouble(), (p2.y - p1.y).toDouble()).toFloat()
                    val velocityFactor = (1.28f - (dist / 45f)).coerceIn(0.45f, 1.35f)
                    val pressureFactor = (0.65f + curr.pressure * 0.75f).coerceIn(0.55f, 1.45f)
                    baseW * velocityFactor * pressureFactor
                }
                PenStyle.CALLIGRAPHY -> {
                    val dx = abs(p2.x - p1.x)
                    val dy = abs(p2.y - p1.y)
                    val ratio = if (dx + dy > 0.01f) dy / (dx + dy) else 0.5f
                    baseW * (0.48f + ratio * 0.95f)
                }
                PenStyle.BALL -> baseW
            }
            drawLine(
                color = drawColor,
                start = p1,
                end = p2,
                strokeWidth = segW,
                cap = if (penStyle == PenStyle.CALLIGRAPHY) StrokeCap.Square else StrokeCap.Round
            )
        }
        return
    }

    val path = buildSmoothPath(points, size.width, size.height)
    drawPath(
        path = path,
        color = drawColor,
        style = Stroke(
            width = baseW,
            cap = if (isHighlighter) StrokeCap.Square else StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = pathEffect
        )
    )
}

private fun buildSmoothPath(points: List<PointData>, width: Float, height: Float): Path {
    return Path().apply {
        moveTo(points.first().x * width, points.first().y * height)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = ((prev.x + curr.x) / 2f) * width
            val midY = ((prev.y + curr.y) / 2f) * height
            quadraticTo(prev.x * width, prev.y * height, midX, midY)
        }
        val last = points.last()
        lineTo(last.x * width, last.y * height)
    }
}
