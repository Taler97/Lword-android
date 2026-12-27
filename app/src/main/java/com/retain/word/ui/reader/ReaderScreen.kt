@file:OptIn(ExperimentalLayoutApi::class)

package com.retain.word.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retain.word.core.model.GrammarAnchor
import com.retain.word.core.model.GrammarBranch
import com.retain.word.core.model.GrammarLegendItem
import com.retain.word.core.model.GrammarPiece
import com.retain.word.core.model.GrammarTone
import com.retain.word.core.model.ReaderParagraph
import com.retain.word.core.state.GrammarSheetUiState
import com.retain.word.core.state.ReaderScreenUiState
import com.retain.word.ui.components.RetainIcons
import com.retain.word.ui.components.RoundIconButton
import com.retain.word.ui.theme.GrammarToneColors
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.RetainGrammarColors
import com.retain.word.ui.theme.RetainSerif
import com.retain.word.ui.theme.retainTextStyle

private val SheetShape = androidx.compose.foundation.shape.RoundedCornerShape(
    topStart = 26.dp,
    topEnd = 26.dp,
)
private val GSentenceShape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
private val LegendSwatchShape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
private val WireAnchorShape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
private val TranslationShape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
private val TransLabelShape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
private val HandleShape = androidx.compose.foundation.shape.RoundedCornerShape(99.dp)

/**
 * A4 — the only reviewed reader state: static reading context behind the scrim and the
 * successful sentence-grammar sheet. The backdrop is inert; only the sheet is scrollable.
 */
@Composable
fun ReaderScreen(
    state: ReaderScreenUiState,
    onCloseSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Canvas)
            .statusBarsPadding()
            .testTag("reader-screen"),
    ) {
        val compact = maxWidth <= 360.dp
        val side = if (compact) 16.dp else 20.dp
        val trunkWordSize = (maxWidth.value * 0.05f).coerceIn(19f, 21f).sp

        ReaderBackdrop(
            state = state,
            horizontalPadding = side,
            modifier = Modifier.matchParentSize(),
        )
        Box(modifier = Modifier.matchParentSize().background(RetainColors.Scrim))
        GrammarSheet(
            state = state,
            compact = compact,
            side = side,
            trunkWordSize = trunkWordSize,
            onCloseSheet = onCloseSheet,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.84f),
        )
    }
}

@Composable
private fun ReaderBackdrop(
    state: ReaderScreenUiState,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier.clearAndSetSemantics { }) {
        ReadingProgress(state.progressFraction)
        ReaderTopBar(state.title)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = horizontalPadding, end = horizontalPadding, top = 21.dp),
        ) {
            PickedParagraph(state.firstParagraph)
            Spacer(Modifier.height(19.25.dp))
            Text(
                text = state.secondParagraph,
                style = readerParagraphStyle,
                color = RetainColors.Muted,
            )
        }
    }
}

@Composable
private fun ReadingProgress(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(RetainColors.Line),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(RetainColors.Action),
        )
    }
}

@Composable
private fun ReaderTopBar(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .drawBehind {
                drawLine(
                    color = RetainColors.Line,
                    start = Offset(0f, size.height - 0.5f),
                    end = Offset(size.width, size.height - 0.5f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = RetainIcons.ArrowLeft,
                contentDescription = null,
                tint = RetainColors.Action,
                modifier = Modifier.size(23.dp),
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = RetainColors.Muted,
            style = retainTextStyle(13f, 18.2f, 650, letterSpacingEm = 0.01f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = RetainIcons.More,
                contentDescription = null,
                tint = RetainColors.Action,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

private val readerParagraphStyle = retainTextStyle(
    size = 17.5f,
    lineHeight = 31.15f,
    letterSpacingEm = 0.001f,
    fontFamily = RetainSerif,
)

@Composable
private fun PickedParagraph(paragraph: ReaderParagraph) {
    val pickedStart = paragraph.before.length
    val pickedEnd = pickedStart + paragraph.picked.length - 1
    val annotated = remember(paragraph) {
        buildAnnotatedString {
            append(paragraph.before)
            withStyle(SpanStyle(background = RetainColors.ReaderPicked, color = RetainColors.Ink)) {
                append(paragraph.picked)
            }
            append(paragraph.after)
        }
    }
    var layout by remember(paragraph) { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = annotated,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val result = layout ?: return@drawBehind
                val baselineOffset = 4.dp.toPx()
                drawRangeRule(
                    layout = result,
                    start = pickedStart,
                    endInclusive = pickedEnd,
                    color = RetainColors.Ink,
                    strokeWidth = 2.dp.toPx(),
                    yForLine = { line -> result.getLineBaseline(line) + baselineOffset },
                    cap = StrokeCap.Round,
                )
            },
        color = RetainColors.Ink,
        style = readerParagraphStyle,
        onTextLayout = { if (layout != it) layout = it },
    )
}

@Composable
private fun GrammarSheet(
    state: ReaderScreenUiState,
    compact: Boolean,
    side: Dp,
    trunkWordSize: TextUnit,
    onCloseSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = state.sheet
    Box(
        modifier = modifier
            .shadow(
                elevation = 24.dp,
                shape = SheetShape,
                clip = false,
                ambientColor = RetainColors.SheetShadow,
                spotColor = RetainColors.SheetShadow,
            )
            .clip(SheetShape)
            .background(RetainColors.Paper)
            .drawWithContent {
                drawContent()
                drawSheetTopBorder()
            }
            .testTag("grammar-sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = side, end = side, bottom = 15.dp),
        ) {
            SheetHandle()
            SheetHeader(sheetState.eyebrow, sheetState.title, onCloseSheet)
            GrammarSentence(sheetState.pieces, compact)
            GrammarLegend(sheetState.legend)
            TrunkView(sheetState, trunkWordSize)
        }
    }
}

private fun DrawScope.drawSheetTopBorder() {
    val radius = 26.dp.toPx()
    val path = Path().apply {
        arcTo(Rect(0f, 0f, radius * 2f, radius * 2f), 180f, 90f, true)
        lineTo(size.width - radius, 0f)
        arcTo(Rect(size.width - radius * 2f, 0f, size.width, radius * 2f), 270f, 90f, false)
    }
    // The sheet clip removes the outer half, leaving the draft's one pixel top edge.
    drawPath(path = path, color = RetainColors.LineStrong, style = Stroke(2.dp.toPx()))
}

@Composable
private fun SheetHandle() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 9.dp)
            .height(4.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight()
                .background(RetainColors.LineStrong, HandleShape),
        )
    }
}

@Composable
private fun SheetHeader(
    eyebrow: String,
    title: String,
    onCloseSheet: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow,
                color = RetainColors.Action,
                style = retainTextStyle(10.5f, 14.175f, 650, letterSpacingEm = 0.08f),
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                color = RetainColors.Ink,
                style = retainTextStyle(24f, 30f, 650, letterSpacingEm = -0.025f),
            )
        }
        RoundIconButton(
            icon = RetainIcons.Close,
            contentDescription = "关闭句子拆解",
            onClick = onCloseSheet,
            modifier = Modifier
                .offset(x = 9.dp, y = (-7).dp)
                .testTag("grammar-close"),
            iconSize = 18.dp,
        )
    }
}

@Composable
private fun GrammarSentence(
    pieces: List<GrammarPiece>,
    compact: Boolean,
) {
    val sentence = remember(pieces) { buildGrammarSentence(pieces) }
    var layout by remember(pieces) { mutableStateOf<TextLayoutResult?>(null) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 11.dp)
            .background(RetainColors.Wash, GSentenceShape)
            .border(1.dp, RetainColors.Line, GSentenceShape),
    ) {
        Text(
            text = sentence.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 12.dp else 14.dp,
                    vertical = 13.dp,
                )
                .drawBehind {
                    val result = layout ?: return@drawBehind
                    val baselineOffset = 3.dp.toPx()
                    for (range in sentence.predicateRanges) {
                        drawRangeRule(
                            layout = result,
                            start = range.first,
                            endInclusive = range.last,
                            color = RetainGrammarColors.Predicate.foreground,
                            strokeWidth = 1.5.dp.toPx(),
                            yForLine = { line -> result.getLineBaseline(line) + baselineOffset },
                        )
                    }
                }
                .testTag("grammar-sentence"),
            color = RetainColors.Ink,
            style = retainTextStyle(
                size = if (compact) 17f else 18f,
                lineHeight = if (compact) 27.88f else 29.52f,
                letterSpacingEm = 0.001f,
                fontFamily = RetainSerif,
            ),
            onTextLayout = { if (layout != it) layout = it },
        )
    }
}

private data class GrammarSentenceText(
    val text: AnnotatedString,
    val predicateRanges: List<IntRange>,
)

private fun buildGrammarSentence(pieces: List<GrammarPiece>): GrammarSentenceText {
    val predicateRanges = mutableListOf<IntRange>()
    var cursor = 0
    val text = buildAnnotatedString {
        for (piece in pieces) {
            val tone = piece.tone.toColors()
            val start = cursor
            val end = start + piece.text.length
            addStyle(
                style = SpanStyle(
                    color = tone.foreground,
                    background = tone.background,
                    fontWeight = FontWeight(piece.fontWeight),
                ),
                start = start,
                end = end,
            )
            append(piece.text)
            if (piece.tone == GrammarTone.Predicate && piece.text.isNotEmpty()) {
                predicateRanges += start..end - 1
            }
            cursor = end
        }
    }
    return GrammarSentenceText(text = text, predicateRanges = predicateRanges)
}

@Composable
private fun GrammarLegend(legend: List<GrammarLegendItem>) {
    Column(Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp)
                .testTag("grammar-legend"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (item in legend) {
                val colors = item.tone.toColors()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(colors.background, LegendSwatchShape)
                            .border(
                                width = if (colors.swatchOutline != null) 1.dp else 0.dp,
                                color = colors.swatchOutline ?: Color.Transparent,
                                shape = LegendSwatchShape,
                            ),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = item.label,
                        color = RetainColors.Muted,
                        style = retainTextStyle(10.5f, 15.225f),
                    )
                }
            }
        }
        HorizontalDivider(color = RetainColors.Line)
    }
}

@Composable
private fun TrunkView(
    state: GrammarSheetUiState,
    trunkWordSize: TextUnit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 9.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = state.paneTitle,
                modifier = Modifier.alignByBaseline(),
                color = RetainColors.Ink,
                style = retainTextStyle(17f, 23.8f, 650, letterSpacingEm = -0.015f),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = state.paneMeta,
                modifier = Modifier.alignByBaseline(),
                color = RetainColors.Muted,
                style = retainTextStyle(11f, 16.5f),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = state.paneLead,
            color = RetainColors.Muted,
            style = retainTextStyle(12.5f, 20f),
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (anchor in state.anchors) {
                WireGroup(
                    anchor = anchor,
                    branches = state.branchesOf(anchor.id),
                    trunkWordSize = trunkWordSize,
                )
            }
        }
        FullTranslation(state.translation)
    }
}

@Composable
private fun WireGroup(
    anchor: GrammarAnchor,
    branches: List<GrammarBranch>,
    trunkWordSize: TextUnit,
) {
    var anchorHeight by remember(anchor.id) { mutableFloatStateOf(0f) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()
                if (anchorHeight > 0f) {
                    val center = Offset(18.dp.toPx(), anchorHeight + 1.dp.toPx())
                    drawCircle(RetainColors.Paper, radius = 6.dp.toPx(), center = center)
                    drawCircle(RetainColors.Ink, radius = 4.dp.toPx(), center = center)
                }
            },
    ) {
        WireAnchor(
            anchor = anchor,
            trunkWordSize = trunkWordSize,
            modifier = Modifier.onSizeChanged { anchorHeight = it.height.toFloat() },
        )
        WireChildren(branches)
    }
}

@Composable
private fun WireAnchor(
    anchor: GrammarAnchor,
    trunkWordSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val trunk = RetainGrammarColors.Trunk
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(WireAnchorShape)
            .background(trunk.background)
            .border(1.dp, RetainColors.Ink, WireAnchorShape)
            .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 6.dp),
    ) {
        Text(
            text = anchor.role,
            modifier = Modifier.alignByBaseline(),
            color = RetainColors.Muted,
            style = retainTextStyle(10.5f, 14.7f, 650, letterSpacingEm = 0.04f),
            maxLines = 1,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = anchor.trunkText,
            modifier = Modifier
                .weight(1f)
                .alignByBaseline()
                .padding(end = 7.dp),
            color = RetainColors.Ink,
            style = retainTextStyle(trunkWordSize.value, trunkWordSize.value * 1.3f, 700),
            maxLines = 2,
        )
        Text(
            text = anchor.countLabel,
            modifier = Modifier.alignByBaseline(),
            color = RetainColors.Muted,
            style = retainTextStyle(10f, 14.5f),
            maxLines = 1,
        )
    }
}

@Composable
private fun WireChildren(branches: List<GrammarBranch>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 17.dp)
            .drawBehind {
                drawLine(
                    color = RetainColors.LineStrong,
                    start = Offset(1.dp.toPx(), 0f),
                    end = Offset(1.dp.toPx(), size.height),
                    strokeWidth = 2.dp.toPx(),
                )
            }
            .padding(start = 21.dp, top = 1.dp),
    ) {
        branches.forEachIndexed { index, branch ->
            WireChild(branch = branch, isLast = index == branches.lastIndex)
        }
    }
}

@Composable
private fun WireChild(
    branch: GrammarBranch,
    isLast: Boolean,
) {
    val tone = branch.tone.toColors()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val y = 13.dp.toPx()
                drawLine(
                    color = tone.foreground,
                    start = Offset((-19).dp.toPx(), y),
                    end = Offset((-5).dp.toPx(), y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            .padding(top = 5.dp, bottom = if (isLast) 0.dp else 6.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = branch.tag,
                    color = tone.foreground,
                    style = retainTextStyle(10.5f, 15.225f, 650),
                )
                Text(
                    text = branch.gloss,
                    color = RetainColors.Muted,
                    style = retainTextStyle(10.5f, 15.225f),
                )
            }
            Spacer(Modifier.height(1.dp))
            Text(
                text = buildAnnotatedString {
                    append(branch.clauseLead)
                    withStyle(
                        SpanStyle(
                            color = RetainGrammarColors.Predicate.foreground,
                            fontWeight = FontWeight(600),
                        ),
                    ) {
                        append(branch.verb)
                    }
                    append(branch.clauseTail)
                },
                color = RetainColors.Ink,
                style = retainTextStyle(15.5f, 22.01f, fontFamily = RetainSerif),
            )
        }
    }
}

@Composable
private fun FullTranslation(translation: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .background(RetainColors.Tint, TranslationShape)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(
            text = "全句",
            modifier = Modifier
                .alignByBaseline()
                .border(1.dp, RetainColors.LineStrong, TransLabelShape)
                .padding(horizontal = 4.dp),
            color = RetainColors.Action,
            style = retainTextStyle(10f, 16f, 650, letterSpacingEm = 0.04f),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "「" + translation + "」",
            modifier = Modifier
                .weight(1f)
                .alignByBaseline()
                .testTag("grammar-translation"),
            color = RetainColors.Ink,
            style = retainTextStyle(15.5f, 25.575f),
        )
    }
}

private fun GrammarTone.toColors(): GrammarToneColors = when (this) {
    GrammarTone.Plain -> RetainGrammarColors.Plain
    GrammarTone.Trunk -> RetainGrammarColors.Trunk
    GrammarTone.Predicate -> RetainGrammarColors.Predicate
    GrammarTone.Relative1 -> RetainGrammarColors.Relative1
    GrammarTone.Relative2 -> RetainGrammarColors.Relative2
    GrammarTone.Adverbial -> RetainGrammarColors.Adverbial
}

private fun DrawScope.drawRangeRule(
    layout: TextLayoutResult,
    start: Int,
    endInclusive: Int,
    color: Color,
    strokeWidth: Float,
    yForLine: (Int) -> Float,
    cap: StrokeCap = StrokeCap.Round,
) {
    if (start > endInclusive) return
    val firstLine = layout.getLineForOffset(start)
    val lastLine = layout.getLineForOffset(endInclusive)
    for (line in firstLine..lastLine) {
        val lineStart = layout.getLineStart(line)
        val lineEnd = layout.getLineEnd(line, visibleEnd = true) - 1
        val from = maxOf(start, lineStart)
        val to = minOf(endInclusive, lineEnd)
        if (from <= to) {
            val left = layout.getBoundingBox(from).left
            val right = layout.getBoundingBox(to).right
            drawLine(
                color = color,
                start = Offset(left, yForLine(line)),
                end = Offset(right, yForLine(line)),
                strokeWidth = strokeWidth,
                cap = cap,
            )
        }
    }
}
