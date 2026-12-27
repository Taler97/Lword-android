package com.retain.word.fixtures

import com.retain.word.core.model.GrammarAnchor
import com.retain.word.core.model.GrammarBranch
import com.retain.word.core.model.GrammarLegendItem
import com.retain.word.core.model.GrammarPiece
import com.retain.word.core.model.GrammarTone
import com.retain.word.core.model.ReaderParagraph
import com.retain.word.core.model.RelatedWord
import com.retain.word.core.model.RelationGroup
import com.retain.word.core.model.Pronunciation
import com.retain.word.core.model.WordDetail
import com.retain.word.core.model.WordExample
import com.retain.word.core.model.WordForm
import com.retain.word.core.model.WordMeaning
import com.retain.word.core.model.WordRoot
import com.retain.word.core.state.GrammarSheetUiState
import com.retain.word.core.state.ReadArticleSummary
import com.retain.word.core.state.ReadDifficulty
import com.retain.word.core.state.ReadDiscoveryUiState
import com.retain.word.core.state.RecommendedArticle
import com.retain.word.core.state.ReaderScreenUiState
import com.retain.word.core.state.ReadingBook
import com.retain.word.core.state.Streak
import com.retain.word.core.state.TodayNotStartedUiState
import com.retain.word.core.state.WordDetailUiState

/**
 * DEMO DATA ONLY — transcribed from the four reviewed 2026-12-27 layout drafts.
 * The numbers (20 / 12 / 55 / 7) are fixture values, not product defaults.
 */
object SampleFixtures {
    val today = TodayNotStartedUiState(
        dateLabel = "12 月 25 日",
        weekdayLabel = "星期五",
        planWordCount = 20,
        completedWordCount = 0,
        killListCount = 12,
        streak = Streak(
            days = 7,
            longestDays = 12,
            studiedToday = false,
            // The draft draws all seven marks as ink-coloured, even though today is not started.
            lastSevenDays = List(7) { true },
        ),
        readingBook = ReadingBook(
            title = "四级核心词汇",
            learnedWords = 126,
            totalWords = 800,
            progressPercent = 16,
            volumeNumber = "01",
        ),
    )

    val wordDetail = WordDetailUiState(
        word = WordDetail(
            lemma = "consider",
            pronunciations = listOf(
                Pronunciation("UK", "/kənˈsɪdə(r)/"),
                Pronunciation("US", "/kənˈsɪdər/"),
            ),
            frequencyStars = 4,
            frequencyScale = 5,
            facts = listOf("CET-4", "考研"),
            meanings = listOf(
                WordMeaning(
                    partOfSpeech = "v.",
                    chinese = "考虑；细想",
                    english = "to think carefully about something before making a decision",
                ),
                WordMeaning(
                    partOfSpeech = "v.",
                    chinese = "认为；把…看作",
                    english = "to have a particular opinion about someone or something",
                ),
                WordMeaning(
                    partOfSpeech = "v.",
                    chinese = "体谅；顾及",
                    english = "to care about someone's feelings or needs",
                ),
            ),
            examples = listOf(
                WordExample(
                    before = "We are ",
                    hit = "considering",
                    after = " moving to a larger office.",
                    translation = "我们正在考虑搬到更大的办公室。",
                ),
                WordExample(
                    before = "She is ",
                    hit = "considered",
                    after = " one of the finest writers of her generation.",
                    translation = "她被认为是这一代最优秀的作家之一。",
                ),
            ),
            forms = listOf(
                WordForm("considers", "第三人称单数"),
                WordForm("considered", "过去式 / 过去分词"),
                WordForm("considering", "现在分词"),
                WordForm("consideration", "名词"),
            ),
            root = WordRoot(
                chip = "sider-",
                meaning = "星",
                origin = "con-（一起）+ sider-（星）。拉丁语 considerare 原指「仔细观察星象」，后来引申为「仔细考虑」。",
            ),
            relations = listOf(
                RelationGroup(
                    "近义",
                    listOf(
                        RelatedWord("ponder", "仔细考虑"),
                        RelatedWord("weigh", "权衡"),
                        RelatedWord("contemplate", "思量"),
                    ),
                ),
                RelationGroup(
                    "反义",
                    listOf(RelatedWord("ignore", "忽视"), RelatedWord("disregard", "不理会")),
                ),
                RelationGroup(
                    "形近",
                    listOf(
                        RelatedWord("considerate", "体贴的"),
                        RelatedWord("considerable", "相当大的"),
                    ),
                ),
            ),
        ),
        selectedTab = com.retain.word.core.state.EntryTab.Examples,
    )

    val readDiscovery = ReadDiscoveryUiState(
        totalArticles = 55,
        page = 1,
        totalPages = 6,
        recommended = RecommendedArticle(
            title = "Socrates and his House",
            author = "James Baldwin",
            licence = "公共领域",
            difficulty = ReadDifficulty.Easy,
            wordCount = 131,
            newWordCount = 8,
            minutes = 2,
            newWordRateFraction = 0.061f,
            newWordRateLabel = "6.1%",
        ),
        articles = listOf(
            article(1, "Socrates and his House", 131, 2, ReadDifficulty.Easy, "6.1%"),
            article(2, "The Sword of Damocles", 484, 4, ReadDifficulty.Medium, "4.4%", hasCanvas = true),
            article(3, "Diogenes the Wise Man", 360, 3, ReadDifficulty.Easy, "3.9%"),
            article(4, "The Brave Three Hundred", 400, 4, ReadDifficulty.Medium, "5.2%"),
            article(5, "The Blind Men and the Elephant", 412, 4, ReadDifficulty.Medium, "4.6%"),
            article(6, "Julius Caesar", 357, 3, ReadDifficulty.Easy, "2.8%"),
            article(7, "The Kingdoms", 549, 5, ReadDifficulty.Medium, "3.5%"),
            article(8, "The King and his Hawk", 862, 7, ReadDifficulty.Challenging, "5.8%", hasCanvas = true),
            article(9, "A Laconic Answer", 267, 3, ReadDifficulty.Easy, "4.1%"),
            article(10, "Alexander and Bucephalus", 406, 4, ReadDifficulty.Medium, "3.3%"),
        ),
    )

    private fun article(
        order: Int,
        title: String,
        wordCount: Int,
        minutes: Int,
        difficulty: ReadDifficulty,
        newWordRate: String,
        hasCanvas: Boolean = false,
    ) = ReadArticleSummary(
        order = order,
        title = title,
        wordCount = wordCount,
        minutes = minutes,
        difficulty = difficulty,
        newWordRateLabel = newWordRate,
        hasCanvas = hasCanvas,
    )

    val reader = ReaderScreenUiState(
        title = "The Shape of a Sentence",
        progressFraction = 0.33f,
        firstParagraph = ReaderParagraph(
            before = "The book that I bought yesterday, which was ",
            picked = "recommended",
            after = " by my teacher, is very useful because it explains grammar clearly.",
        ),
        secondParagraph = "Notice that the sentence is really a small structure. The book is the subject, and is very useful is what the writer says about it.",
        sheet = GrammarSheetUiState(
            eyebrow = "第 2 段 · 第 1 句",
            title = "句子拆解",
            pieces = grammarPieces(),
            legend = listOf(
                GrammarLegendItem("主干", GrammarTone.Trunk),
                GrammarLegendItem("谓语", GrammarTone.Predicate),
                GrammarLegendItem("定语从句 1", GrammarTone.Relative1),
                GrammarLegendItem("定语从句 2", GrammarTone.Relative2),
                GrammarLegendItem("原因状语从句", GrammarTone.Adverbial),
            ),
            paneTitle = "先读主干",
            paneMeta = "2 处挂点 · 3 条分支",
            paneLead = "主干是主线，其余成分顺着线各归其位。",
            anchors = listOf(
                GrammarAnchor(
                    id = "subject",
                    role = "主语",
                    trunkText = "The book",
                    countLabel = "挂回这里 · 2 条",
                    branchIds = listOf("rel1", "rel2"),
                ),
                GrammarAnchor(
                    id = "predicate",
                    role = "谓语 + 表语",
                    trunkText = "is very useful",
                    countLabel = "挂回这里 · 1 条",
                    branchIds = listOf("adv"),
                ),
            ),
            branches = listOf(
                GrammarBranch(
                    id = "rel1",
                    anchorId = "subject",
                    tone = GrammarTone.Relative1,
                    tag = "定语从句 1",
                    gloss = "昨天买的那一本",
                    clauseLead = "that I ",
                    verb = "bought",
                    clauseTail = " yesterday",
                ),
                GrammarBranch(
                    id = "rel2",
                    anchorId = "subject",
                    tone = GrammarTone.Relative2,
                    tag = "定语从句 2",
                    gloss = "老师推荐的那一本",
                    clauseLead = "which ",
                    verb = "was recommended",
                    clauseTail = " by my teacher",
                ),
                GrammarBranch(
                    id = "adv",
                    anchorId = "predicate",
                    tone = GrammarTone.Adverbial,
                    tag = "原因状语从句",
                    gloss = "因为它把语法解释得很清楚",
                    clauseLead = "because it ",
                    verb = "explains",
                    clauseTail = " grammar clearly",
                ),
            ),
            translation = "我昨天买的、老师推荐的那本书非常有用，因为它把语法解释得很清楚。",
        ),
    )

    private fun grammarPieces(): List<GrammarPiece> = listOf(
        GrammarPiece("The book", GrammarTone.Trunk, 700),
        GrammarPiece(" "),
        GrammarPiece("(", GrammarTone.Relative1, 600),
        GrammarPiece("that I ", GrammarTone.Relative1),
        GrammarPiece("bought", GrammarTone.Predicate),
        GrammarPiece(" yesterday", GrammarTone.Relative1),
        GrammarPiece(")", GrammarTone.Relative1, 600),
        GrammarPiece(", "),
        GrammarPiece("(", GrammarTone.Relative2, 600),
        GrammarPiece("which ", GrammarTone.Relative2),
        GrammarPiece("was recommended", GrammarTone.Predicate),
        GrammarPiece(" by my teacher", GrammarTone.Relative2),
        GrammarPiece(")", GrammarTone.Relative2, 600),
        GrammarPiece(", "),
        GrammarPiece("is", GrammarTone.Predicate, 700),
        GrammarPiece(" very useful", GrammarTone.Trunk, 700),
        GrammarPiece(" "),
        GrammarPiece("(", GrammarTone.Adverbial, 600),
        GrammarPiece("because it ", GrammarTone.Adverbial),
        GrammarPiece("explains", GrammarTone.Predicate),
        GrammarPiece(" grammar clearly", GrammarTone.Adverbial),
        GrammarPiece(")", GrammarTone.Adverbial, 600),
        GrammarPiece("."),
    )
}
