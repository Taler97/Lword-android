@file:OptIn(ExperimentalLayoutApi::class)

package com.retain.word.ui.word

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.retain.word.core.model.RelatedWord
import com.retain.word.core.model.RelationGroup
import com.retain.word.core.model.WordDetail
import com.retain.word.core.model.WordExample
import com.retain.word.core.model.WordForm
import com.retain.word.core.model.WordMeaning
import com.retain.word.core.model.WordRoot
import com.retain.word.core.state.EntryTab
import com.retain.word.core.state.WordDetailUiState
import com.retain.word.ui.components.RetainIcons
import com.retain.word.ui.components.RetainPrimaryButton
import com.retain.word.ui.components.RoundIconButton
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.RetainSerif
import com.retain.word.ui.theme.retainTextStyle
import kotlin.math.max
import kotlin.math.min

/**
 * A2 · one reusable word entry.
 *
 * The full header card keeps every meaning visible; the four tabs change only the
 * supplementary panel beneath it. [onNext] is a learning-flow context action: callers
 * decide whether to supply it, so a standalone reuse of the entry has no bottom dock.
 */
@Composable
fun WordDetailScreen(
    state: WordDetailUiState,
    onBack: () -> Unit,
    onSelectTab: (EntryTab) -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Canvas)
            .statusBarsPadding(),
    ) {
        // The reviewed narrow layout uses clamp(16px, 5vw, 20px); at 390dp this is 19.5dp.
        val horizontal = (maxWidth.value * 0.05f).coerceIn(16f, 20f).dp
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = horizontal)
                    .padding(top = 14.dp),
            ) {
                WordTopLine(onBack = onBack)
                Spacer(Modifier.height(10.dp))
                WordEntryCard(
                    detail = state.word,
                    onSpeak = onSpeak,
                )
                Spacer(Modifier.height(10.dp))
                WordSupplementTabs(
                    state = state,
                    onSelectTab = onSelectTab,
                )
                Spacer(Modifier.height(8.dp))
            }
            if (onNext != null) {
                WordNextDock(onNext = onNext)
            }
        }
    }
}

@Composable
private fun WordTopLine(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(
            icon = RetainIcons.ArrowLeft,
            contentDescription = "返回上一页",
            onClick = onBack,
            iconSize = 26.dp,
            modifier = Modifier.testTag("word-back"),
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "词条详情",
                style = retainTextStyle(13f, 18.2f, 650, 0.08f),
                color = RetainColors.Muted,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(44.dp))
    }
}

@Composable
private fun WordEntryCard(
    detail: WordDetail,
    onSpeak: () -> Unit,
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RetainColors.Paper, cardShape)
            .border(1.dp, RetainColors.LineStrong, cardShape),
    ) {
        WordEntryHead(detail = detail, onSpeak = onSpeak)
        if (detail.meanings.isNotEmpty()) {
            HorizontalDivider(color = RetainColors.Line)
            WordMeanings(detail = detail)
        }
    }
}

@Composable
private fun WordEntryHead(
    detail: WordDetail,
    onSpeak: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 15.dp, end = 15.dp, top = 12.dp, bottom = 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = detail.lemma,
                modifier = Modifier.weight(1f).testTag("word-lemma"),
                style = retainTextStyle(42f, 44.1f, 700, -0.02f, fontFamily = RetainSerif),
                color = RetainColors.Ink,
            )
            RoundIconButton(
                icon = RetainIcons.Speaker,
                contentDescription = "播放 " + detail.lemma + " 发音",
                onClick = onSpeak,
                background = RetainColors.Tint,
                tint = RetainColors.Action,
                modifier = Modifier.testTag("word-speak"),
            )
        }
        if (detail.pronunciations.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            PhoneticRow(detail = detail)
        }
        if (detail.frequencyStars != null || detail.facts.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            WordFacts(detail = detail)
        }
    }
}

@Composable
private fun PhoneticRow(detail: WordDetail) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        detail.pronunciations.forEach { pronunciation ->
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = pronunciation.accent,
                    modifier = Modifier
                        .border(1.dp, RetainColors.Line, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    style = retainTextStyle(10f, 13.5f, 700, 0.06f),
                    color = RetainColors.Muted,
                    maxLines = 1,
                )
                Text(
                    text = pronunciation.ipa,
                    style = retainTextStyle(14.5f, 21.75f, 400),
                    color = RetainColors.Muted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun WordFacts(detail: WordDetail) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        detail.frequencyStars?.let { filled ->
            FrequencyFact(filled = filled, scale = detail.frequencyScale)
        }
        detail.facts.forEach { fact ->
            FactChip(fact)
        }
    }
}

@Composable
private fun FrequencyFact(
    filled: Int,
    scale: Int,
) {
    val starShape = RoundedCornerShape(percent = 50)
    val filledCount = filled.coerceIn(0, max(scale, 0))
    val emptyCount = (scale - filledCount).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .semantics { contentDescription = filledCount.toString() + " 星，最高 " + scale + " 星" }
            .background(RetainColors.Wash, starShape)
            .padding(start = 7.dp, end = 7.dp, top = 1.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "词频",
            style = retainTextStyle(12f, 17.4f, 550),
            color = RetainColors.Muted,
            maxLines = 1,
        )
        Row {
            if (filledCount > 0) {
                Text(
                    text = "★".repeat(filledCount),
                    style = retainTextStyle(15f, 17.25f, 400, 0.04f),
                    color = RetainColors.Amber,
                    maxLines = 1,
                )
            }
            if (emptyCount > 0) {
                Text(
                    text = "☆".repeat(emptyCount),
                    style = retainTextStyle(15f, 17.25f, 400, 0.04f),
                    color = RetainColors.LineStrong,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FactChip(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .border(1.dp, RetainColors.Line, RoundedCornerShape(percent = 50))
            .padding(start = 7.dp, end = 7.dp, top = 1.dp, bottom = 2.dp),
        style = retainTextStyle(12f, 17.4f, 550),
        color = RetainColors.Muted,
        maxLines = 1,
    )
}

@Composable
private fun WordMeanings(detail: WordDetail) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp),
    ) {
        detail.meanings.forEachIndexed { index, meaning ->
            if (index > 0) {
                Spacer(Modifier.height(7.dp))
                HorizontalDivider(color = RetainColors.Line)
                Spacer(Modifier.height(7.dp))
            }
            SenseRow(index = index, meaning = meaning)
        }
    }
}

@Composable
private fun SenseRow(
    index: Int,
    meaning: WordMeaning,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .padding(top = 2.dp),
        ) {
            Text(
                text = (index + 1).toString(),
                style = retainTextStyle(13f, 23.4f, 650),
                color = RetainColors.Muted,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = meaning.partOfSpeech,
                    modifier = Modifier
                        .background(RetainColors.Tint, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    style = retainTextStyle(12.5f, 18.125f, 650).copy(fontStyle = FontStyle.Italic),
                    color = RetainColors.Action,
                    maxLines = 1,
                )
                Text(
                    text = meaning.chinese,
                    style = retainTextStyle(18.5f, 25.9f, 650, -0.01f),
                    color = RetainColors.Ink,
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = meaning.english,
                style = retainTextStyle(14.5f, 21.025f, 400),
                color = RetainColors.Muted,
            )
        }
    }
}

@Composable
private fun WordSupplementTabs(
    state: WordDetailUiState,
    onSelectTab: (EntryTab) -> Unit,
) {
    val selected = state.selectedTab ?: return
    Column(modifier = Modifier.fillMaxWidth()) {
        WordTabRow(
            tabs = state.availableTabs,
            selected = selected,
            onSelectTab = onSelectTab,
        )
        Spacer(Modifier.height(8.dp))
        when (selected) {
            EntryTab.Examples -> WordExamplesPanel(state.word.examples)
            EntryTab.Forms -> WordFormsPanel(state.word.forms)
            EntryTab.Root -> state.word.root?.let { WordRootPanel(it) }
            EntryTab.Relations -> WordRelationsPanel(state.word.relations.filter { it.items.isNotEmpty() })
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun WordTabRow(
    tabs: List<EntryTab>,
    selected: EntryTab,
    onSelectTab: (EntryTab) -> Unit,
) {
    val containerShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RetainColors.Wash, containerShape)
            .border(1.dp, RetainColors.Line, containerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isSelected) RetainColors.Action else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelectTab(tab) },
                    )
                    .testTag("word-tab-" + tab.name.lowercase()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    modifier = Modifier.padding(horizontal = 4.dp),
                    style = retainTextStyle(
                        size = 13.5f,
                        lineHeight = 14.85f,
                        weight = if (isSelected) 650 else 630,
                        letterSpacingEm = -0.01f,
                    ),
                    color = if (isSelected) RetainColors.OnAction else RetainColors.Muted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun WordExamplesPanel(examples: List<WordExample>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        examples.forEach { example ->
            WordExampleCard(example)
        }
    }
}

@Composable
private fun WordExampleCard(example: WordExample) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RetainColors.Paper, shape)
            .border(1.dp, RetainColors.Line, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        HighlightedExampleText(example = example)
        Spacer(Modifier.height(4.dp))
        Text(
            text = example.translation,
            style = retainTextStyle(14f, 20.3f, 400),
            color = RetainColors.Muted,
        )
    }
}

/**
 * Mark the target word in ink with a warm highlight across the lower
 * part of its line box. SpanStyle background would fill the whole glyph box, so the
 * band is drawn behind the text from the measured layout while the word keeps weight 650.
 */
@Composable
private fun HighlightedExampleText(example: WordExample) {
    val text = remember(example) {
        buildAnnotatedString {
            append(example.before)
            withStyle(SpanStyle(fontWeight = FontWeight(650))) {
                append(example.hit)
            }
            append(example.after)
        }
    }
    val hitStart = example.before.length
    val hitEnd = hitStart + example.hit.length
    var bands by remember(text) { mutableStateOf<List<Rect>>(emptyList()) }

    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                bands.forEach { band ->
                    drawRect(
                        color = RetainColors.Highlight,
                        topLeft = Offset(band.left, band.top),
                        size = Size(band.width, band.height),
                    )
                }
            },
        style = retainTextStyle(16f, 23f, fontFamily = RetainSerif),
        color = RetainColors.Ink,
        onTextLayout = { layout ->
            if (hitEnd > hitStart) {
                val next = buildList {
                    for (line in 0 until layout.lineCount) {
                        val start = max(hitStart, layout.getLineStart(line))
                        val end = min(hitEnd, layout.getLineEnd(line))
                        if (start < end) {
                            val left = layout.getBoundingBox(start).left
                            val right = layout.getBoundingBox(end - 1).right
                            val lineTop = layout.getLineTop(line)
                            val lineBottom = layout.getLineBottom(line)
                            add(
                                Rect(
                                    left = left,
                                    top = lineTop + (lineBottom - lineTop) * 0.62f,
                                    right = right,
                                    bottom = lineBottom,
                                ),
                            )
                        }
                    }
                }
                if (next != bands) bands = next
            }
        },
    )
}

@Composable
private fun WordFormsPanel(forms: List<WordForm>) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        forms.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { form ->
                    WordFormCard(form = form, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WordFormCard(
    form: WordForm,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .background(RetainColors.Paper, shape)
            .border(1.dp, RetainColors.Line, shape)
            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 7.dp),
    ) {
        Text(
            text = form.word,
            style = retainTextStyle(15f, 21.75f, 650),
            color = RetainColors.Ink,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = form.label,
            style = retainTextStyle(11.5f, 16.675f, 400),
            color = RetainColors.Muted,
        )
    }
}

@Composable
private fun WordRootPanel(root: WordRoot) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 9.dp)
            .background(RetainColors.Wash, shape)
            .border(1.dp, RetainColors.LineStrong, shape)
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 11.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(
                text = root.chip,
                modifier = Modifier
                    .background(RetainColors.Action, RoundedCornerShape(8.dp))
                    .padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 3.dp),
                style = retainTextStyle(15f, 21.75f, 650),
                color = RetainColors.OnAction,
                maxLines = 1,
            )
            Text(
                text = root.meaning,
                style = retainTextStyle(17f, 24.65f, 650),
                color = RetainColors.Ink,
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = root.origin,
            style = retainTextStyle(14f, 20.3f, 400),
            color = RetainColors.Muted,
        )
    }
}

@Composable
private fun WordRelationsPanel(groups: List<RelationGroup>) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        groups.forEach { group ->
            RelationGroupRow(group)
        }
    }
}

@Composable
private fun RelationGroupRow(group: RelationGroup) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = group.label,
            modifier = Modifier.width(34.dp).padding(top = 1.dp),
            style = retainTextStyle(12.5f, 22.5f, 650, 0.03f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.width(8.dp))
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            group.items.forEach { related ->
                RelationItem(related)
            }
        }
    }
}

@Composable
private fun RelationItem(related: RelatedWord) {
    Row {
        Text(
            text = related.word,
            modifier = Modifier.alignByBaseline(),
            style = retainTextStyle(15f, 23.25f, 650, -0.005f),
            color = RetainColors.Ink,
            maxLines = 1,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = related.gloss,
            modifier = Modifier.alignByBaseline(),
            style = retainTextStyle(12.5f, 19.375f, 400),
            color = RetainColors.Muted,
            maxLines = 1,
        )
    }
}

@Composable
private fun WordNextDock(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RetainColors.Paper),
    ) {
        HorizontalDivider(color = RetainColors.Line)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp),
        ) {
            RetainPrimaryButton(
                text = "下一个",
                onClick = onNext,
                centered = true,
                horizontalPadding = 0.dp,
                modifier = Modifier.testTag("word-next"),
            )
        }
    }
}
