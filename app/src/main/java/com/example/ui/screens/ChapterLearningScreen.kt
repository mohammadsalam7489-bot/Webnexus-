package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.data.ai.AiGeneratedLessonPack
import com.example.data.ai.EduAiFetchState
import com.example.data.ai.EduDoubtStreamState
import com.example.data.ai.EducationAiService
import com.example.data.local.EducationCurriculumRepository
import com.example.data.local.EducationLocalProgressStore
import com.example.data.network.EducationalTopicSample
import com.example.data.network.UniversalEducationSearchService
import com.example.model.EnhancedEducationChapter
import com.example.model.EnhancedEducationSubject
import com.example.ui.components.GlassCard
import com.example.ui.screens.education.AiGeneratedMcqsSection
import com.example.ui.screens.education.AiLessonStatusBanner
import com.example.ui.screens.education.ChapterAiDoubtSection
import com.example.ui.screens.education.DoubtTurnUi
import com.example.ui.screens.education.LiveWebBackupChapterCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorCoralBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightBorderBright
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.launch

enum class ChapterSectionTab(val title: String) {
    OVERVIEW("Overview"),
    AI_TUTOR("AI Tutor & Doubt"),
    EXPLANATION("Learn / Explanation"),
    TOPICS("Topics"),
    NOTES("Study Notes"),
    VIDEOS("Video Lessons"),
    IMPORTANT_QUESTIONS("Important Questions"),
    PRACTICE("Practice MCQs"),
    EXERCISES("Exercises"),
    RELATED_BOOKS("Related Books")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChapterLearningScreen(
    subject: EnhancedEducationSubject,
    chapter: EnhancedEducationChapter,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localStore = remember(context) { EducationLocalProgressStore(context) }

    var activeTab by rememberSaveable { mutableStateOf(ChapterSectionTab.OVERVIEW) }
    val userSelectedMcqs = remember { mutableStateMapOf<String, Int>() }
    val revealedAnswers = remember { mutableStateMapOf<String, Boolean>() }

    val meta = subject.curriculumMeta
    val board = remember(subject.boardId) {
        EducationCurriculumRepository.getBoardById(subject.boardId)
    }

    val aiCacheKey = "${subject.id}_${chapter.chapterNum}_${meta.medium}"
    var aiFetchState by remember(aiCacheKey) { mutableStateOf<EduAiFetchState>(EduAiFetchState.Idle) }
    var liveWebSample by remember(aiCacheKey) { mutableStateOf<EducationalTopicSample?>(null) }
    var isFetchingLiveWeb by remember(aiCacheKey) { mutableStateOf(false) }

    // AI Doubt chat state
    var doubtQuery by remember(aiCacheKey) { mutableStateOf("") }
    var doubtStreamState by remember(aiCacheKey) { mutableStateOf<EduDoubtStreamState>(EduDoubtStreamState.Idle) }
    val doubtUiTurns = remember(aiCacheKey) { mutableStateListOf<DoubtTurnUi>() }
    val doubtAiHistory = remember(aiCacheKey) { mutableListOf<Content>() }

    // 1. Restore cached AI Lesson Pack instantly (0 Gemini quota) + auto-load keyless Live Web notes for thin chapters
    LaunchedEffect(aiCacheKey) {
        val cachedJson = localStore.loadCachedAiLessonPack(aiCacheKey)
        if (cachedJson != null) {
            AiGeneratedLessonPack.fromJsonString(cachedJson)?.let { cachedPack ->
                aiFetchState = EduAiFetchState.Success(pack = cachedPack, fromCache = true)
            }
        }
        if (chapter.topics.isEmpty() || chapter.studyNotes.isEmpty() || chapter.mcqs.isEmpty()) {
            isFetchingLiveWeb = true
            liveWebSample = UniversalEducationSearchService.searchTopicLive(
                rawQuery = "${chapter.title} ${subject.name}",
                preferredLanguage = meta.medium
            )
            isFetchingLiveWeb = false
        }
    }

    val triggerAiLessonGeneration: (Boolean) -> Unit = { forceRefresh ->
        scope.launch {
            if (!forceRefresh) {
                val cached = localStore.loadCachedAiLessonPack(aiCacheKey)
                    ?.let { AiGeneratedLessonPack.fromJsonString(it) }
                if (cached != null) {
                    aiFetchState = EduAiFetchState.Success(pack = cached, fromCache = true)
                    return@launch
                }
            }
            aiFetchState = EduAiFetchState.Loading(0)
            val result = EducationAiService.generateLessonPack(
                boardName = board.name,
                classNum = subject.classNum,
                subjectName = subject.name,
                topicOrChapter = chapter.title,
                medium = meta.medium,
                onCharProgress = { chars ->
                    aiFetchState = EduAiFetchState.Loading(chars)
                }
            )
            if (result is EduAiFetchState.Success) {
                localStore.saveCachedAiLessonPack(aiCacheKey, result.pack.toJsonString())
            }
            aiFetchState = result
        }
    }

    val sendDoubtQuestion: (String) -> Unit = { rawQ ->
        val q = rawQ.trim()
        if (q.isNotBlank()) {
            doubtQuery = ""
            doubtUiTurns.add(DoubtTurnUi(isUser = true, text = q))
            scope.launch {
                doubtStreamState = EduDoubtStreamState.Loading
                val result = EducationAiService.askDoubt(
                    boardName = board.name,
                    classNum = subject.classNum,
                    subjectName = subject.name,
                    chapterTitle = chapter.title,
                    medium = meta.medium,
                    history = doubtAiHistory.toList(),
                    studentQuestion = q,
                    onStreamingText = { partial ->
                        doubtStreamState = EduDoubtStreamState.Streaming(partial)
                    }
                )
                when (result) {
                    is EduDoubtStreamState.Success -> {
                        doubtAiHistory.add(content("user") { text(q) })
                        doubtAiHistory.add(content("model") { text(result.text) })
                        doubtUiTurns.add(DoubtTurnUi(isUser = false, text = result.text, badge = "AI Teacher (${result.modelUsed})"))
                        doubtStreamState = EduDoubtStreamState.Idle
                    }
                    is EduDoubtStreamState.Error -> {
                        doubtStreamState = result
                    }
                    else -> Unit
                }
            }
        }
    }

    val activeAiPack = (aiFetchState as? EduAiFetchState.Success)?.pack

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Navigation Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("chapter_learning_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Chapters",
                            tint = TextPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${board.code} • Class ${subject.classNum} ${subject.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OfficialGold
                        )
                        Text(
                            text = "Chapter ${chapter.chapterNum}: ${chapter.title}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Bookmark action
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("chapter_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark Chapter",
                            tint = if (isBookmarked) OfficialGold else TextMuted
                        )
                    }

                    // Completed action
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("chapter_complete_btn")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.CheckCircleOutline,
                            contentDescription = "Mark as Done",
                            tint = if (isCompleted) VerifiedGreen else TextMuted
                        )
                    }
                }
            }

            // 2. Chapter Identity & Verification Banner
            item {
                GlassCard(
                    borderColor = OfficialGold.copy(alpha = 0.4f),
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = OfficialGoldBg,
                                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Academic Session ${meta.academicSession}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = OfficialGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(meta.verificationStatus.badgeColorHex).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, Color(meta.verificationStatus.badgeColorHex).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = Color(meta.verificationStatus.badgeColorHex),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = meta.verificationStatus.displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(meta.verificationStatus.badgeColorHex)
                                    )
                                }
                            }
                        }

                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        if (chapter.regionalTitle.isNotBlank()) {
                            Text(
                                text = chapter.regionalTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = SoftViolet
                            )
                        }

                        Text(
                            text = chapter.overview,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        // Quick action chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val videoUrl = EducationCurriculumRepository.buildDynamicYoutubeUrl(
                                        boardCode = board.code,
                                        classNum = subject.classNum,
                                        subjectName = subject.name,
                                        chapterTitle = chapter.title,
                                        medium = meta.medium,
                                        isOneShot = true
                                    )
                                    onOpenUrl(videoUrl)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = SoftViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Video Class", color = SoftViolet, style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    val bookUrl = EducationCurriculumRepository.buildOfficialChapterBookUrl(
                                        boardId = board.id,
                                        classNum = subject.classNum,
                                        subjectName = subject.name,
                                        chapterTitle = chapter.title,
                                        medium = meta.medium
                                    )
                                    onOpenUrl(bookUrl)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = OfficialGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Chapter Book / DIKSHA", color = OfficialGold, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // 2B. AI Teacher & Fallback Status Card (Always accessible)
            item {
                AiLessonStatusBanner(
                    aiFetchState = aiFetchState,
                    medium = meta.medium,
                    onGenerateAiLesson = triggerAiLessonGeneration,
                    onOpenUrl = onOpenUrl,
                    onOpenInApp = { _, url -> onOpenUrl(url) }
                )
            }

            // 3. Section Selector Tabs
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("chapter_sections_row")
                ) {
                    items(ChapterSectionTab.entries) { tab ->
                        val isSelected = activeTab == tab
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeTab = tab },
                            label = {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyanContainer,
                                selectedLabelColor = ElectricCyan,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MidnightBorder,
                                selectedBorderColor = ElectricCyan.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            // 4. Tab Content Dynamic Render
            when (activeTab) {
                ChapterSectionTab.OVERVIEW -> {
                    item {
                        SectionOverviewView(chapter = chapter)
                    }
                    if (activeAiPack == null && chapter.topics.isEmpty()) {
                        item {
                            LiveWebBackupChapterCard(
                                liveSample = liveWebSample,
                                isFetching = isFetchingLiveWeb,
                                onOpenUrl = onOpenUrl,
                                onOpenInApp = { _, url -> onOpenUrl(url) }
                            )
                        }
                    }
                }
                ChapterSectionTab.AI_TUTOR -> {
                    item {
                        ChapterAiDoubtSection(
                            chapterTitle = chapter.title,
                            medium = meta.medium,
                            doubtQuery = doubtQuery,
                            onQueryChange = { doubtQuery = it },
                            doubtHistory = doubtUiTurns,
                            doubtStreamState = doubtStreamState,
                            onAskDoubt = sendDoubtQuestion,
                            onOpenUrl = onOpenUrl,
                            onOpenInApp = { _, url -> onOpenUrl(url) }
                        )
                    }
                }
                ChapterSectionTab.EXPLANATION -> {
                    item {
                        SectionExplanationView(
                            chapter = chapter,
                            aiPack = activeAiPack,
                            liveSample = liveWebSample,
                            isFetchingLiveWeb = isFetchingLiveWeb,
                            onGenerateAi = { triggerAiLessonGeneration(false) },
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.TOPICS -> {
                    item {
                        SectionTopicsView(
                            chapter = chapter,
                            aiPack = activeAiPack,
                            liveSample = liveWebSample,
                            isFetchingLiveWeb = isFetchingLiveWeb,
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.NOTES -> {
                    item {
                        SectionNotesView(
                            chapter = chapter,
                            aiPack = activeAiPack,
                            liveSample = liveWebSample,
                            isFetchingLiveWeb = isFetchingLiveWeb,
                            onGenerateAi = { triggerAiLessonGeneration(false) },
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.VIDEOS -> {
                    item {
                        SectionVideosView(
                            board = board,
                            subject = subject,
                            chapter = chapter,
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.IMPORTANT_QUESTIONS -> {
                    item {
                        SectionExamPrepView(
                            board = board,
                            subject = subject,
                            chapter = chapter,
                            aiPack = activeAiPack,
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.PRACTICE -> {
                    item {
                        SectionPracticeView(
                            chapter = chapter,
                            aiPack = activeAiPack,
                            userSelectedMcqs = userSelectedMcqs,
                            revealedAnswers = revealedAnswers,
                            onSelectMcq = { qId, optIdx ->
                                userSelectedMcqs[qId] = optIdx
                            },
                            onToggleAnswer = { qId ->
                                revealedAnswers[qId] = !(revealedAnswers[qId] ?: false)
                            },
                            onGenerateAi = { triggerAiLessonGeneration(false) }
                        )
                    }
                }
                ChapterSectionTab.EXERCISES -> {
                    item {
                        SectionExercisesOnlyView(
                            board = board,
                            subject = subject,
                            chapter = chapter,
                            aiPack = activeAiPack,
                            revealedAnswers = revealedAnswers,
                            onToggleAnswer = { qId ->
                                revealedAnswers[qId] = !(revealedAnswers[qId] ?: false)
                            },
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
                ChapterSectionTab.RELATED_BOOKS -> {
                    item {
                        SectionRelatedBooksView(
                            board = board,
                            subject = subject,
                            chapter = chapter,
                            onOpenUrl = onOpenUrl
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ========================================================
// Section A: Lesson Introduction
// ========================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectionOverviewView(chapter: EnhancedEducationChapter) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Learning Objectives
        if (chapter.learningObjectives.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "What You Will Learn in This Chapter",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    chapter.learningObjectives.forEach { obj ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = VerifiedGreen,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = obj,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Key Concepts Chips
        if (chapter.keyConcepts.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Core Concepts & Themes",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chapter.keyConcepts.forEach { concept ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, MidnightBorderBright)
                            ) {
                                Text(
                                    text = concept,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// Section B: Easy Explanation
// ========================================================
@Composable
private fun SectionExplanationView(
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    liveSample: EducationalTopicSample?,
    isFetchingLiveWeb: Boolean,
    onGenerateAi: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (aiPack != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AI Teacher Step-by-Step Explanation (${aiPack.modelUsed})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet
                        )
                    }
                    Text(
                        text = aiPack.simpleExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    if (aiPack.realLifeExample.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightSurfaceHigh,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Real-Life Everyday Example",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = aiPack.realLifeExample,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (chapter.topics.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Chapter Core Explanation",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = chapter.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (aiPack == null) {
                        Button(
                            onClick = onGenerateAi,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftViolet,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Generate Easy Explanation (Gemini AI)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            if (aiPack == null) {
                LiveWebBackupChapterCard(
                    liveSample = liveSample,
                    isFetching = isFetchingLiveWeb,
                    onOpenUrl = onOpenUrl,
                    onOpenInApp = { _, url -> onOpenUrl(url) }
                )
            }
        } else {
            chapter.topics.forEach { topic ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SoftVioletContainer,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${topic.topicNum}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SoftViolet
                                    )
                                }
                            }
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = topic.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (!topic.example.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Example / Illustration",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = topic.example,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VerifiedGreenBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = VerifiedGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Key Takeaway: ${topic.keyTakeaway}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// Section C: Educational Video Library
// ========================================================
@Composable
private fun SectionVideosView(
    board: com.example.model.EducationBoard,
    subject: EnhancedEducationSubject,
    chapter: EnhancedEducationChapter,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Zero-API Dynamic Smart Search Banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SoftVioletContainer,
            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = SoftViolet,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Dynamic YouTube Educational Class Launcher",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }

                Text(
                    text = "Launch certified, zero-distraction full chapter one-shot lectures in ${subject.medium} aligned strictly with ${board.code} Class ${subject.classNum}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Button(
                    onClick = {
                        val dynamicUrl = EducationCurriculumRepository.buildDynamicYoutubeUrl(
                            boardCode = board.code,
                            classNum = subject.classNum,
                            subjectName = subject.name,
                            chapterTitle = chapter.title,
                            medium = subject.medium,
                            isOneShot = true
                        )
                        onOpenUrl(dynamicUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftViolet,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Watch ${chapter.title} One-Shot Lecture",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Curated Video Recommendations
        if (chapter.curatedVideos.isNotEmpty()) {
            Text(
                text = "Curated High-Quality Teacher Recommendations",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = OfficialGold
            )

            chapter.curatedVideos.forEach { vid ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = vid.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Channel: ${vid.channelName} • ${vid.language}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = { onOpenUrl(vid.url) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyanContainer,
                                contentColor = ElectricCyan
                            )
                        ) {
                            Text("Play")
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// Section D: Study Notes
// ========================================================
@Composable
private fun SectionNotesView(
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    liveSample: EducationalTopicSample?,
    isFetchingLiveWeb: Boolean,
    onGenerateAi: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // AI Teacher Revision Bullets (if generated)
        if (aiPack != null && aiPack.bulletNotes.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AI Teacher Quick Revision Notes",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SoftViolet
                    )
                    aiPack.bulletNotes.forEach { note ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "•", color = SoftViolet, fontWeight = FontWeight.Bold)
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        if (aiPack != null && aiPack.keyTerms.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Important Terms & Formulas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                    aiPack.keyTerms.forEach { term ->
                        Text(
                            text = "• $term",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Bundled Study Notes List
        if (chapter.studyNotes.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Quick Revision Notes",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold
                    )
                    chapter.studyNotes.forEach { note ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "•", color = OfficialGold, fontWeight = FontWeight.Bold)
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Formulas
        if (chapter.formulas.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Important Formulas & Equations",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                    chapter.formulas.forEach { f ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MidnightSurfaceHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = f,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Definitions Dictionary
        if (chapter.definitions.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Key Definitions & Terminology",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SoftViolet
                    )
                    chapter.definitions.forEach { (term, def) ->
                        Column {
                            Text(
                                text = term,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = def,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }

        // Non-blank structured fallback for chapters without bundled studyNotes/formulas/definitions
        if (chapter.studyNotes.isEmpty() && chapter.formulas.isEmpty() && chapter.definitions.isEmpty() && aiPack == null) {
            if (chapter.keyConcepts.isNotEmpty() || chapter.learningObjectives.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Chapter Summary & Key Points",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OfficialGold
                        )
                        chapter.learningObjectives.forEach { obj ->
                            Text("• $obj", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                        if (chapter.keyConcepts.isNotEmpty()) {
                            Text(
                                text = "Core Topics: ${chapter.keyConcepts.joinToString(" • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan
                            )
                        }
                        Button(
                            onClick = onGenerateAi,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftViolet,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Detailed AI Revision Notes", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            LiveWebBackupChapterCard(
                liveSample = liveSample,
                isFetching = isFetchingLiveWeb,
                onOpenUrl = onOpenUrl,
                onOpenInApp = { _, url -> onOpenUrl(url) }
            )
        }
    }
}

// ========================================================
// Section E: Practice Section (Interactive MCQs & Questions)
// ========================================================
@Composable
private fun SectionPracticeView(
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    userSelectedMcqs: Map<String, Int>,
    revealedAnswers: Map<String, Boolean>,
    onSelectMcq: (String, Int) -> Unit,
    onToggleAnswer: (String) -> Unit,
    onGenerateAi: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Interactive MCQs
        if (chapter.mcqs.isNotEmpty()) {
            Text(
                text = "Multiple Choice Questions (Interactive Self-Test)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = OfficialGold
            )

            chapter.mcqs.forEachIndexed { index, mcq ->
                val selectedOpt = userSelectedMcqs[mcq.id]
                val hasAnswered = selectedOpt != null

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Q${index + 1}: ${mcq.question}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        mcq.options.forEachIndexed { optIndex, optionText ->
                            val isCorrect = optIndex == mcq.correctOptionIndex
                            val isThisSelected = selectedOpt == optIndex

                            val (bgColor, borderColor, textColor) = when {
                                !hasAnswered -> Triple(MidnightSurfaceHigh, MidnightBorder, TextPrimary)
                                isThisSelected && isCorrect -> Triple(VerifiedGreenBg, VerifiedGreen, VerifiedGreen)
                                isThisSelected && !isCorrect -> Triple(ErrorCoralBg, ErrorCoral, ErrorCoral)
                                isCorrect -> Triple(VerifiedGreenBg, VerifiedGreen.copy(alpha = 0.5f), VerifiedGreen)
                                else -> Triple(MidnightSurfaceHigh, MidnightBorder, TextMuted)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !hasAnswered) {
                                        onSelectMcq(mcq.id, optIndex)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val prefix = ('A' + optIndex).toString()
                                    Text(
                                        text = "$prefix. $optionText",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isThisSelected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = textColor
                                    )
                                }
                            }
                        }

                        if (hasAnswered) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Explanation:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = mcq.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Generated Practice MCQs
        if (aiPack != null) {
            AiGeneratedMcqsSection(
                pack = aiPack,
                selectedAnswers = userSelectedMcqs,
                onSelectOption = onSelectMcq
            )
        }

        // Practice Questions with Model Answer Reveal
        if (chapter.practiceQuestions.isNotEmpty()) {
            Text(
                text = "Short & Long Answer Chapter Exercises",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ElectricCyan
            )

            chapter.practiceQuestions.forEachIndexed { index, pq ->
                val isRevealed = revealedAnswers[pq.id] == true

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "Q${index + 1} (${pq.marks} Marks)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightSurfaceHigh
                            ) {
                                Text(
                                    text = pq.questionType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = pq.question,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        OutlinedButton(
                            onClick = { onToggleAnswer(pq.id) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRevealed) "Hide Model Answer" else "Reveal Model Answer & Scoring Points",
                                color = ElectricCyan
                            )
                        }

                        AnimatedVisibility(visible = isRevealed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Model Solution:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VerifiedGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = pq.modelAnswer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Concept Self-Check Flashcards & AI MCQ Generator when no bundled MCQs exist
        if (chapter.mcqs.isEmpty() && (aiPack == null || aiPack.practiceMcqs.isEmpty())) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Interactive Chapter Practice",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Generate 3 board-style interactive MCQs with instant explanations using Gemini AI, or test yourself on the concept checkpoints below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onGenerateAi,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftViolet,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate 3 AI Practice MCQs", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (chapter.keyConcepts.isNotEmpty()) {
                Text(
                    text = "Concept Self-Check Flashcards",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                chapter.keyConcepts.forEachIndexed { idx, concept ->
                    val cardId = "flash_${chapter.chapterNum}_$idx"
                    val isFlipped = revealedAnswers[cardId] == true
                    val hintText = chapter.learningObjectives.getOrElse(idx) {
                        chapter.overview
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleAnswer(cardId) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Self-Check ${idx + 1}: Explain '$concept' in your own words",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = if (isFlipped) "Key Check: $hintText" else "Tap to reveal expected answer points",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isFlipped) VerifiedGreen else ElectricCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// Section F: Examination Preparation
// ========================================================
@Composable
private fun SectionExamPrepView(
    board: com.example.model.EducationBoard,
    subject: EnhancedEducationSubject,
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (aiPack != null && aiPack.examTip.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AI Teacher High-Scoring Exam Strategy",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SoftViolet
                    )
                    Text(
                        text = aiPack.examTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // High Yield Board Questions
        if (chapter.examQuestions.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = OfficialGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "High-Probability ${board.code} Board Exam Questions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    chapter.examQuestions.forEachIndexed { idx, eq ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = OfficialGoldBg,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OfficialGold
                                    )
                                }
                            }
                            Text(
                                text = eq,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Official Sample Papers & Solutions Links
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MidnightSurfaceElevated,
            border = BorderStroke(1.dp, MidnightBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Official Sample Papers & Solutions",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                Text(
                    text = "Access previous years question papers (PYQs) and marking schemes directly from ${board.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val sampleUrl = EducationCurriculumRepository.buildSamplePapersUrl(
                                board.code,
                                subject.classNum,
                                subject.name
                            )
                            onOpenUrl(sampleUrl)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sample Papers", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    OutlinedButton(
                        onClick = {
                            val solUrl = EducationCurriculumRepository.buildGoogleSolutionsUrl(
                                board.code,
                                subject.classNum,
                                subject.name,
                                chapter.title
                            )
                            onOpenUrl(solUrl)
                        },
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Chapter Solutions", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Answer Writing Scoring Guidance
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MidnightSurfaceElevated,
            border = BorderStroke(1.dp, MidnightBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Board Exam Answer-Writing Secrets",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VerifiedGreen
                )
                Text(
                    text = "1. Step-Marking: Board examiners give marks for every step and formula, even if the final calculation has a slight mistake.\n" +
                        "2. Diagrams & Units: In Science and Physics, always draw pencil diagrams and never forget SI units (e.g., m/s, J, N, Ω).\n" +
                        "3. Point-wise Answers: Write Social Science and Biology answers in numbered points rather than long paragraphs for maximum marks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SectionTopicsView(
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    liveSample: EducationalTopicSample?,
    isFetchingLiveWeb: Boolean,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (chapter.topics.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Chapter Topics Breakdown",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = chapter.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    chapter.keyConcepts.forEachIndexed { idx, concept ->
                        Text(
                            text = "${idx + 1}. $concept",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricCyan
                        )
                    }
                }
            }
            if (aiPack != null && aiPack.keyTerms.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "AI Key Concepts & Terminology",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet
                        )
                        aiPack.keyTerms.forEach { term ->
                            Text("• $term", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }
            LiveWebBackupChapterCard(
                liveSample = liveSample,
                isFetching = isFetchingLiveWeb,
                onOpenUrl = onOpenUrl,
                onOpenInApp = { _, url -> onOpenUrl(url) }
            )
        } else {
            chapter.topics.forEach { topic ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SoftVioletContainer,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${topic.topicNum}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SoftViolet
                                    )
                                }
                            }
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = topic.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (!topic.example.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Example / Application",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = topic.example,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VerifiedGreenBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = VerifiedGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Key Takeaway: ${topic.keyTakeaway}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionExercisesOnlyView(
    board: com.example.model.EducationBoard,
    subject: EnhancedEducationSubject,
    chapter: EnhancedEducationChapter,
    aiPack: AiGeneratedLessonPack?,
    revealedAnswers: Map<String, Boolean>,
    onToggleAnswer: (String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (chapter.practiceQuestions.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Chapter End Exercises & Solutions",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Solved exercises for ${board.code} Class ${subject.classNum} ${subject.name} — ${chapter.title}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (aiPack != null && aiPack.realLifeExample.isNotBlank()) {
                        Text(
                            text = "Worked Application: ${aiPack.realLifeExample}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onOpenUrl(
                                    EducationCurriculumRepository.buildGoogleSolutionsUrl(
                                        board.code,
                                        subject.classNum,
                                        subject.name,
                                        chapter.title
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Solved Exercises", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = {
                                onOpenUrl(
                                    EducationCurriculumRepository.buildDikshaChapterUrl(
                                        classNum = subject.classNum,
                                        subjectName = subject.name,
                                        chapterTitle = chapter.title,
                                        medium = subject.medium
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("DIKSHA Portal", color = OfficialGold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        } else {
            chapter.practiceQuestions.forEachIndexed { index, pq ->
                val isRevealed = revealedAnswers[pq.id] == true
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "Exercise Q${index + 1} (${pq.marks} Marks)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightSurfaceHigh
                            ) {
                                Text(
                                    text = pq.questionType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = pq.question,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        OutlinedButton(
                            onClick = { onToggleAnswer(pq.id) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isRevealed) "Hide Model Solution" else "Reveal Model Solution",
                                color = ElectricCyan
                            )
                        }

                        AnimatedVisibility(visible = isRevealed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Model Solution & Explanation:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VerifiedGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = pq.modelAnswer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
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
private fun SectionRelatedBooksView(
    board: com.example.model.EducationBoard,
    subject: EnhancedEducationSubject,
    chapter: EnhancedEducationChapter,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MidnightSurfaceElevated,
            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = OfficialGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Related Textbooks & Open Educational Resources",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }

                Text(
                    text = "Official digital textbooks published for ${board.code} Class ${subject.classNum} ${subject.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                val bookUrl = chapter.officialTextbookUrl ?: EducationCurriculumRepository.buildOfficialChapterBookUrl(
                    boardId = board.id,
                    classNum = subject.classNum,
                    subjectName = subject.name,
                    chapterTitle = chapter.title,
                    medium = subject.medium
                )
                Button(
                    onClick = { onOpenUrl(bookUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OfficialGold,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Open Official Digital Textbook (Free PDF)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = {
                        onOpenUrl(
                            EducationCurriculumRepository.buildDikshaChapterUrl(
                                classNum = subject.classNum,
                                subjectName = subject.name,
                                chapterTitle = chapter.title,
                                medium = subject.medium
                            )
                        )
                    },
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Open DIKSHA / ePathshala Chapter Resources",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

