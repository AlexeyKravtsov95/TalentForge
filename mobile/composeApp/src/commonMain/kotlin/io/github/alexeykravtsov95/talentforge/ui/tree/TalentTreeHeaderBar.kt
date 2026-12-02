package io.github.alexeykravtsov95.talentforge.ui.tree

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.Res
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.common_go_back
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.editor_build_actions_open
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.builds_action_rename
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.editor_redo_action
import io.github.alexeykravtsov95.talentforge.composeapp.generated.resources.editor_undo_action
import io.github.alexeykravtsov95.talentforge.ui.theme.TalentForgeSpacing
import io.github.alexeykravtsov95.talentforge.ui.theme.talentForgeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.stringResource

object TalentTreeHeaderMetrics {

    /** Minimum editor row height from 1A v2 S1. */
    val HEADER_HEIGHT_DP = 52.dp

    /** Minimum safe-area width for direct Undo and Redo controls. */
    val HISTORY_INLINE_MIN_WIDTH_DP = 600.dp

    /** B3 08: "All buttons at least 44 × 44 dp" — the default back chevron of the other screens. */
    val CONTROL_SIZE_DP = 44.dp

    /** 1A v2 S1: "Back, Undo, Redo и меню по 48×48" — the editor header's touch targets. */
    val EDITOR_CONTROL_DP = 48.dp

    /**
     * Implementation-safe (M5.UX.2a): horizontal edge padding next to a 48 dp
     * control — its glyph then sits about 19 dp from the screen edge, in line
     * with the 16 dp screen margin, while the target reaches the edge.
     */
    val EDGE_DP = 4.dp
}

/** Test tag of the editor title. */
const val TALENT_TREE_HEADER_TITLE_TAG: String = "talent-tree-header-title"

/** Test tag of the global point counter. */
const val TALENT_TREE_HEADER_POINTS_TAG: String = "talent-tree-header-points"

@Composable
fun TalentTreeHeaderBar(
    title: String,
    isDraft: Boolean,
    spentPoints: Int,
    pointBudget: Int,
    showHistoryInHeader: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenBuildActions: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    tabs: (@Composable () -> Unit)? = null,
    tabsWidth: Dp = 0.dp,
    onNameDraft: (() -> Unit)? = null,
) {
    val controlSize = TalentTreeHeaderMetrics.EDITOR_CONTROL_DP
    val edge = TalentTreeHeaderMetrics.EDGE_DP
    val start = if (onBack != null) edge else TalentForgeSpacing.screenX
    val pointsPadding = TalentForgeSpacing.hairline
    val titleEndPadding = TalentForgeSpacing.inline
    val tabsGap = TalentTreeLandscapeHeaderMetrics.TABS_GAP_DP.dp
    val textMeasurer = rememberTextMeasurer()
    val colors = talentForgeColors()
    val titleStyle = HeaderTitleStyle.copy(color = colors.textPrimary)
    val pointsStyle = HeaderPointsStyle.copy(color = colors.textPrimary)
    val renameLabel = stringResource(Res.string.builds_action_rename)
    val fitDraftTitle = isDraft && !showHistoryInHeader && LocalDensity.current.fontScale <= 1f

    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Compact editors reserve the second row for specialization tabs and history.
        val titleOnOwnRow = with(LocalDensity.current) {
            if (!showHistoryInHeader || fontScale <= 1f) {
                false
            } else {
                val titleWidth = textMeasurer.measure(title, titleStyle, maxLines = 1, softWrap = false).size.width
                val preferredTitleWidth = if (isDraft) {
                    titleWidth
                } else {
                    val readableWidth = TalentTreeLandscapeHeaderMetrics.TITLE_MIN_DP.dp *
                        fontScale.coerceAtMost(TalentTreeLandscapeHeaderMetrics.TITLE_MAX_FONT_SCALE)
                    minOf(titleWidth, readableWidth.roundToPx())
                }
                // Reserve the widest counter so history changes cannot move the header.
                val pointsWidth = textMeasurer.measure("$pointBudget / $pointBudget", pointsStyle).size.width
                val backWidth = if (onBack != null) controlSize.roundToPx() else 0
                val historyWidth = 2 * controlSize.roundToPx()
                val tabsSpace = if (tabs != null) tabsWidth.roundToPx() + tabsGap.roundToPx() else 0
                val fixedWidth = start.roundToPx() + edge.roundToPx() + backWidth + historyWidth +
                    controlSize.roundToPx() + pointsWidth + 2 * pointsPadding.roundToPx() + tabsSpace
                fixedWidth + titleEndPadding.roundToPx() + preferredTitleWidth > constraints.maxWidth
            }
        }

        @Composable
        fun RowScope.TitleAndBack() {
            if (onBack != null) BackChevronButton(onClick = onBack, size = controlSize)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (onNameDraft != null) {
                            Modifier
                                .heightIn(min = controlSize)
                                .clickable(role = Role.Button, onClickLabel = renameLabel, onClick = onNameDraft)
                        } else {
                            Modifier
                        },
                    )
                    .padding(end = titleEndPadding),
                contentAlignment = Alignment.CenterStart,
            ) {
                val wrapTitle = isDraft && titleOnOwnRow
                BasicText(
                    text = title,
                    style = titleStyle,
                    maxLines = if (wrapTitle) Int.MAX_VALUE else 1,
                    softWrap = wrapTitle,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = if (fitDraftTitle) CompactDraftTitleAutoSize else null,
                    modifier = Modifier.testTag(TALENT_TREE_HEADER_TITLE_TAG),
                )
            }
        }

        Column(Modifier.fillMaxWidth().padding(start = start, end = edge)) {
            if (titleOnOwnRow) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = TalentTreeHeaderMetrics.HEADER_HEIGHT_DP),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TitleAndBack()
                }
            }
            Row(
                Modifier.fillMaxWidth().heightIn(
                    min = when {
                        titleOnOwnRow -> controlSize
                        tabs != null -> TalentTreeLandscapeHeaderMetrics.HEADER_HEIGHT_DP.dp
                        else -> TalentTreeHeaderMetrics.HEADER_HEIGHT_DP
                    },
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!titleOnOwnRow) TitleAndBack()
                if (tabs != null) {
                    Box(Modifier.padding(end = tabsGap).width(tabsWidth)) { tabs() }
                }
                if (titleOnOwnRow) Spacer(Modifier.weight(1f))
                if (showHistoryInHeader) {
                    TalentTreeHistoryButtons(canUndo, canRedo, onUndo, onRedo)
                }
                BasicText(
                    text = "$spentPoints / $pointBudget",
                    style = pointsStyle,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = pointsPadding).testTag(TALENT_TREE_HEADER_POINTS_TAG),
                )
                OverflowButton(onClick = onOpenBuildActions)
            }
        }
    }
}

/**
 * The visible back affordance of any non-root screen (UX/UI spec 02 §1:
 * "native system back everywhere" — on iOS/desktop hosts this chevron IS the
 * frozen back behaviour; on Android it agrees with the system button). 44 × 44
 * dp target by default (the editor header passes its 48 dp, M5.UX.2a), drawn
 * glyph so it renders identically on every platform. Its accessible label is
 * localized (M5.REL.2a: shared by All Builds, Class Selection and the editor).
 */
@Composable
fun BackChevronButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = TalentTreeHeaderMetrics.CONTROL_SIZE_DP,
    enabled: Boolean = true,
) {
    val color = talentForgeColors().textPrimary
    val label = stringResource(Res.string.common_go_back)
    Box(
        modifier = modifier
            .size(size)
            .clickable(
                role = Role.Button,
                enabled = enabled,
                onClickLabel = label,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 14.dp, height = 22.dp)
                .drawBehind { drawBackChevron(color) },
        )
    }
}

/** A ‹ chevron: two strokes meeting in a left point, vertically centred. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBackChevron(
    color: androidx.compose.ui.graphics.Color,
) {
    val stroke = 2.4.dp.toPx()
    val cap = androidx.compose.ui.graphics.StrokeCap.Round
    val top = Offset(size.width * 0.72f, size.height * 0.18f)
    val bottom = Offset(size.width * 0.72f, size.height * 0.82f)
    val point = Offset(size.width * 0.28f, size.height * 0.5f)
    drawLine(color = color, start = point, end = top, strokeWidth = stroke, cap = cap)
    drawLine(color = color, start = point, end = bottom, strokeWidth = stroke, cap = cap)
}

// ------------------------------------------------------------------ controls

@Composable
internal fun TalentTreeHistoryButtons(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier) {
        HistoryIconButton(
            label = stringResource(Res.string.editor_undo_action),
            enabled = canUndo,
            mirrored = true,
            onClick = onUndo,
        )
        HistoryIconButton(
            label = stringResource(Res.string.editor_redo_action),
            enabled = canRedo,
            mirrored = false,
            onClick = onRedo,
        )
    }
}

/** Undo/redo glyph button; the glyph is drawn (no icon set is bundled). */
@Composable
private fun HistoryIconButton(
    label: String,
    enabled: Boolean,
    mirrored: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (enabled) talentForgeColors().textSecondary else talentForgeColors().disabled
    Box(
        modifier = modifier
            .size(TalentTreeHeaderMetrics.EDITOR_CONTROL_DP)
            .then(
                if (enabled) {
                    Modifier
                        .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
                        .semantics { contentDescription = label }
                } else {
                    Modifier.semantics(mergeDescendants = true) {
                        role = Role.Button
                        disabled()
                        contentDescription = label
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 18.dp, height = 18.dp)
                .drawBehind { drawHistoryArrow(color, mirrored) },
        )
    }
}

/** The ⋯ build-actions opener (UX/UI spec ADAPT 2). */
@Composable
private fun OverflowButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.editor_build_actions_open)
    Box(
        modifier = modifier
            .size(TalentTreeHeaderMetrics.EDITOR_CONTROL_DP)
            .clickable(
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = "⋯",
            style = HeaderOverflowStyle.copy(color = talentForgeColors().textSecondary),
        )
    }
}

/**
 * A circular arrow glyph: an almost-full arc with a small arrowhead at its
 * start, mirrored for redo. Pure geometry so it renders identically on every
 * target (no bundled font guaranteed to carry ↺ / ↻).
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHistoryArrow(
    color: androidx.compose.ui.graphics.Color,
    mirrored: Boolean,
) {
    val stroke = 2.dp.toPx()
    val radius = size.minDimension / 2f - stroke
    if (radius <= 0f) return
    val center = Offset(size.width / 2f, size.height / 2f)

    fun pointAt(angleDegrees: Float, distance: Float): Offset {
        val radians = angleDegrees * (PI / 180.0)
        val x = center.x + (distance * cos(radians)).toFloat()
        val y = center.y + (distance * sin(radians)).toFloat()
        return if (mirrored) Offset(size.width - x, y) else Offset(x, y)
    }

    // The arc spans −45°…225° (everything but a top gap) — symmetric about
    // the vertical axis, so mirroring only affects the arrowhead below.
    val startAngle = -45f
    val sweep = 270f
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
        style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )

    // Arrowhead at the arc start, pointing along the sweep direction.
    val tip = pointAt(startAngle, radius)
    val tipInner = pointAt(startAngle, radius - stroke * 1.4f)
    val wingClockwise = pointAt(startAngle - 34f, radius + stroke * 1.4f)
    val wingCounter = pointAt(startAngle + 34f, radius + stroke * 1.4f)
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(wingClockwise.x, wingClockwise.y)
        lineTo(tipInner.x, tipInner.y)
        lineTo(wingCounter.x, wingCounter.y)
        close()
    }
    drawPath(path, color = color)
}

// ------------------------------------------------------------------ typography

/** 1A v2 S1: "Имя 15 sp/600". */
private val HeaderTitleStyle = TextStyle(
    fontSize = 15.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.SemiBold,
)

/**
 * Keep the approved title size when it fits. System fonts can have wider glyphs
 * at the same scale, so a compact default title may need a smaller size to stay
 * on one line. Inspect the visible text range because Skia may omit the ellipsis flag.
 */
private data object CompactDraftTitleAutoSize : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        val minimum = 12f
        var size = HeaderTitleStyle.fontSize.value
        while (size > minimum) {
            val layout = performLayout(constraints, text, size.sp)
            if (layout.lineCount == 1 && layout.getLineEnd(0, visibleEnd = true) == text.length) return size.sp
            size -= 0.5f
        }
        return minimum.sp
    }
}

/** 1A v2 S1: "Бюджет · Mono 16 sp справа" (UX/UI spec G: mono · 600 · tabular). */
private val HeaderPointsStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.SemiBold,
)

private val HeaderOverflowStyle = TextStyle(
    fontSize = 20.sp,
    lineHeight = 24.sp,
)
