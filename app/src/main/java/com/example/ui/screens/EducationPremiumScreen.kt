package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiGeneratedLessonPack
import com.example.data.ai.EduAiFetchState
import com.example.data.ai.EducationAiService
import com.example.data.local.EducationCurriculumRepository
import com.example.data.local.EducationLibraryRepository
import com.example.data.local.EducationLocalProgressStore
import com.example.data.local.EducationSyllabusData
import com.example.data.network.EducationalTopicSample
import com.example.data.network.LiveSyllabusCheckResult
import com.example.data.network.SyllabusVerificationService
import com.example.data.network.UniversalEducationSearchService
import com.example.model.EducationBoard
import com.example.model.EnhancedEducationChapter
import com.example.model.EnhancedEducationSubject
import com.example.model.QuizAttemptResult
import com.example.ui.components.EduSectionHeaderBanner
import com.example.ui.components.EducationShowcaseCarousel
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveSyllabusSyncBanner
import com.example.ui.components.LiveTopicDiscoveryCard
import com.example.ui.components.RichBookCoverCard
import com.example.ui.components.VisualVideoLessonCard
import com.example.ui.screens.education.AiGeneratedMcqsSection
import com.example.ui.screens.education.AiLessonStatusBanner
import com.example.ui.screens.education.BookDetailsScreen
import com.example.ui.screens.education.BookReaderScreen
import com.example.ui.screens.education.ExamPaperDetailScreen
import com.example.ui.screens.education.InAppEduViewerScreen
import com.example.ui.screens.education.PracticeQuizScreen
import com.example.ui.screens.education.StudyNoteDetailScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Top level views inside Education Premium.
 */
enum class EducationDestination(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    CLASSES("Classes", Icons.Rounded.School),
    LIBRARY("Library", Icons.Rounded.LibraryBooks),
    VIDEOS("Videos", Icons.Rounded.PlayCircle),
    NOTES("Notes", Icons.Rounded.Description),
    PRACTICE("Practice", Icons.Rounded.Quiz),
    EXAMS("Exams", Icons.Rounded.Quiz),
    SAVED("Saved", Icons.Rounded.Bookmark),
    MY_STUDY("My Study", Icons.Rounded.Person)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationPremiumScreen(
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val localStore = remember(context) { EducationLocalProgressStore(context) }

    // Smart URL router: study portals (NCERT/DIKSHA/Wikipedia/Boards) open cleanly in-app;
    // YouTube video searches launch externally so students get full native playback.
    var inAppWebViewerState by remember { mutableStateOf<Pair<String, String>?>(null) }
    val handleEduUrl: (String) -> Unit = { url ->
        if (url.contains("youtube.com", ignoreCase = true) || url.contains("youtu.be", ignoreCase = true)) {
            onOpenUrl(url)
        } else {
            inAppWebViewerState = "Educational Portal" to url
        }
    }

    // Navigation state
    var currentDestination by rememberSaveable { mutableStateOf(EducationDestination.HOME) }

    // Active drill-down screens
    var activeBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var readingBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQuizId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeNoteId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeExamPaperId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedChapterNum by rememberSaveable { mutableStateOf<Int?>(null) }
    var chapterSubjectOverride by remember { mutableStateOf<EnhancedEducationSubject?>(null) }

    // School learning selections (restored locally)
    var selectedStateId by rememberSaveable { mutableStateOf(localStore.loadSelectedStateId()) }
    val availableBoards = remember(selectedStateId) {
        EducationCurriculumRepository.getBoardsForState(selectedStateId)
    }
    var selectedBoardId by rememberSaveable(selectedStateId) {
        val saved = localStore.loadSelectedBoardId()
        mutableStateOf(
            if (availableBoards.any { it.id == saved }) saved
            else availableBoards.firstOrNull()?.id ?: "cbse_ncert"
        )
    }
    val currentBoard = remember(selectedBoardId) {
        EducationCurriculumRepository.getBoardById(selectedBoardId)
    }
    var selectedGradeNumber by rememberSaveable { mutableIntStateOf(localStore.loadSelectedGrade()) }
    var selectedMedium by rememberSaveable(selectedBoardId) {
        val savedMed = localStore.loadSelectedMedium()
        mutableStateOf(
            if (savedMed in currentBoard.supportedMediums) savedMed else currentBoard.defaultMedium
        )
    }

    LaunchedEffect(selectedStateId, selectedBoardId, selectedGradeNumber, selectedMedium) {
        localStore.saveCurriculumSelection(selectedStateId, selectedBoardId, selectedGradeNumber, selectedMedium)
    }

    val subjects = remember(selectedBoardId, selectedGradeNumber, selectedMedium) {
        EducationCurriculumRepository.getSubjects(selectedBoardId, selectedGradeNumber, selectedMedium)
    }
    var selectedSubjectId by rememberSaveable(selectedBoardId, selectedGradeNumber, selectedMedium) {
        mutableStateOf(subjects.firstOrNull()?.id.orEmpty())
    }
    val activeSubject = remember(subjects, selectedSubjectId) {
        subjects.firstOrNull { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    }
    val effectiveChapterSubject = chapterSubjectOverride ?: activeSubject
    val activeChapter = remember(effectiveChapterSubject, selectedChapterNum) {
        if (selectedChapterNum == null) null
        else effectiveChapterSubject?.chapters?.firstOrNull { it.chapterNum == selectedChapterNum }
    }

    // Student Progress & Saved Resources (100% On-Device Persistence)
    var bookmarkedKeys by remember { mutableStateOf(localStore.loadBookmarkedKeys()) }
    var completedChapterKeys by remember { mutableStateOf(localStore.loadCompletedChapterKeys()) }
    var recentChapterKey by remember { mutableStateOf(localStore.loadRecentChapterKey()) }
    val quizHistory = remember {
        mutableStateListOf<QuizAttemptResult>().apply {
            addAll(localStore.loadQuizHistory())
        }
    }

    val toggleBookmark: (String) -> Unit = { key ->
        val updated = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
        bookmarkedKeys = updated
        localStore.saveBookmarkedKeys(updated)
    }

    val toggleCompleted: (String) -> Unit = { key ->
        val updated = if (completedChapterKeys.contains(key)) completedChapterKeys - key else completedChapterKeys + key
        completedChapterKeys = updated
        localStore.saveCompletedChapterKeys(updated)
    }

    // Live Official Syllabus Sync State
    val syllabusCheckResults = remember {
        mutableStateMapOf<String, LiveSyllabusCheckResult>().apply {
            putAll(localStore.loadCachedSyllabusChecks())
        }
    }
    var checkingBoardId by remember { mutableStateOf<String?>(null) }

    val triggerLiveSyllabusCheck: (EducationBoard) -> Unit = { board ->
        if (checkingBoardId == null) {
            checkingBoardId = board.id
            scope.launch {
                val res = SyllabusVerificationService.checkBoardSyllabusLive(board)
                syllabusCheckResults[board.id] = res
                localStore.saveSyllabusCheck(res)
                checkingBoardId = null
            }
        }
    }

    // Global Search + Live Keyless Internet Search + On-Demand Cached AI Tutor
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val localSearchResults = remember(searchQuery) {
        EducationLibraryRepository.searchAll(searchQuery)
    }
    var liveTopicSample by remember { mutableStateOf<EducationalTopicSample?>(null) }
    var isSearchingLive by remember { mutableStateOf(false) }

    val searchAiCacheKey = remember(searchQuery, selectedMedium) {
        val norm = searchQuery.trim().lowercase().replace(Regex("\\s+"), "_").take(48)
        "search_${norm}_${selectedMedium.lowercase()}"
    }
    var searchAiFetchState by remember { mutableStateOf<EduAiFetchState>(EduAiFetchState.Idle) }
    val searchAiMcqAnswers = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(searchAiCacheKey) {
        searchAiMcqAnswers.clear()
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            searchAiFetchState = EduAiFetchState.Idle
            return@LaunchedEffect
        }
        val cached = localStore.loadCachedAiLessonPack(searchAiCacheKey)?.let { raw ->
            AiGeneratedLessonPack.fromJsonString(raw)
        }
        searchAiFetchState = if (cached != null) {
            EduAiFetchState.Success(pack = cached, fromCache = true)
        } else {
            EduAiFetchState.Idle
        }
    }

    val triggerSearchAiTutor: (Boolean) -> Unit = { forceRefresh ->
        val trimmed = searchQuery.trim()
        if (trimmed.length >= 2) {
            val activeKey = searchAiCacheKey
            val cached = if (!forceRefresh) {
                localStore.loadCachedAiLessonPack(activeKey)?.let { raw ->
                    AiGeneratedLessonPack.fromJsonString(raw)
                }
            } else {
                null
            }
            if (cached != null) {
                searchAiFetchState = EduAiFetchState.Success(pack = cached, fromCache = true)
            } else {
                searchAiFetchState = EduAiFetchState.Loading(0)
                scope.launch {
                    val result = EducationAiService.generateLessonPack(
                        boardName = currentBoard.name,
                        classNum = selectedGradeNumber,
                        subjectName = "School Curriculum",
                        topicOrChapter = trimmed,
                        medium = selectedMedium,
                        onCharProgress = { chars ->
                            if (searchAiCacheKey == activeKey) {
                                searchAiFetchState = EduAiFetchState.Loading(chars)
                            }
                        }
                    )
                    if (result is EduAiFetchState.Success) {
                        localStore.saveCachedAiLessonPack(activeKey, result.pack.toJsonString())
                    }
                    if (searchAiCacheKey == activeKey) {
                        searchAiFetchState = result
                    }
                }
            }
        }
    }

    LaunchedEffect(searchQuery, selectedMedium) {
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            liveTopicSample = null
            isSearchingLive = false
            return@LaunchedEffect
        }
        // Instant local preview first so UI never feels empty
        liveTopicSample = UniversalEducationSearchService.findTopicSample(trimmed)
        isSearchingLive = true
        delay(350L)
        val fetched = UniversalEducationSearchService.searchTopicLive(trimmed, selectedMedium)
        if (searchQuery.trim() == trimmed) {
            liveTopicSample = fetched
            isSearchingLive = false
        }
    }

    // Sub-tab Filters
    var libraryFilterBoard by rememberSaveable { mutableStateOf("All") }
    var examFilterBoard by rememberSaveable { mutableStateOf("All") }

    // -------------------------------------------------------------
    // PRIORITY DRILL-DOWN SUB-SCREENS (Internal Navigation Backstack)
    // -------------------------------------------------------------

    // 0. In-App Educational Web Portal Viewer
    inAppWebViewerState?.let { (viewerTitle, viewerUrl) ->
        InAppEduViewerScreen(
            initialTitle = viewerTitle,
            initialUrl = viewerUrl,
            onOpenExternal = onOpenUrl,
            onBack = { inAppWebViewerState = null }
        )
        return
    }

    // 1. Book Reader Screen
    if (readingBookId != null) {
        val book = EducationLibraryRepository.getBookById(readingBookId!!)
        if (book != null) {
            BookReaderScreen(
                book = book,
                isBookmarked = bookmarkedKeys.contains("book_${book.id}"),
                onToggleBookmark = { toggleBookmark("book_${book.id}") },
                onDownloadPdf = { url -> inAppWebViewerState = "${book.title} Official PDF" to url },
                onBack = { readingBookId = null }
            )
            return
        }
    }

    // 2. Book Details Screen
    if (activeBookId != null) {
        val book = EducationLibraryRepository.getBookById(activeBookId!!)
        if (book != null) {
            BookDetailsScreen(
                book = book,
                isBookmarked = bookmarkedKeys.contains("book_${book.id}"),
                onToggleBookmark = { toggleBookmark("book_${book.id}") },
                onReadOnline = { readingBookId = book.id },
                onDownloadPdf = { url -> inAppWebViewerState = "${book.title} Official Portal" to url },
                onBack = { activeBookId = null }
            )
            return
        }
    }

    // 3. Practice Quiz Screen
    if (activeQuizId != null) {
        val quiz = EducationLibraryRepository.getQuizById(activeQuizId!!)
        if (quiz != null) {
            PracticeQuizScreen(
                quiz = quiz,
                onQuizCompleted = { result ->
                    quizHistory.add(0, result)
                    localStore.saveQuizHistory(quizHistory.toList())
                },
                onBack = { activeQuizId = null }
            )
            return
        }
    }

    // 4. Study Note Detail Screen
    if (activeNoteId != null) {
        val note = EducationLibraryRepository.getStudyNoteById(activeNoteId!!)
        if (note != null) {
            StudyNoteDetailScreen(
                note = note,
                isBookmarked = bookmarkedKeys.contains("note_${note.id}"),
                onToggleBookmark = { toggleBookmark("note_${note.id}") },
                onBack = { activeNoteId = null }
            )
            return
        }
    }

    // 5. Exam Paper Detail Screen
    if (activeExamPaperId != null) {
        val exam = EducationLibraryRepository.getExamPaperById(activeExamPaperId!!)
        if (exam != null) {
            ExamPaperDetailScreen(
                paper = exam,
                isBookmarked = bookmarkedKeys.contains("exam_${exam.id}"),
                onToggleBookmark = { toggleBookmark("exam_${exam.id}") },
                onDownloadOfficialPaper = { url -> inAppWebViewerState = exam.title to url },
                onBack = { activeExamPaperId = null }
            )
            return
        }
    }

    // 6. Dedicated Chapter Learning Page
    if (activeChapter != null && effectiveChapterSubject != null) {
        val chapterKey = "${effectiveChapterSubject.id}_${activeChapter.chapterNum}"
        ChapterLearningScreen(
            subject = effectiveChapterSubject,
            chapter = activeChapter,
            isBookmarked = bookmarkedKeys.contains(chapterKey),
            isCompleted = completedChapterKeys.contains(chapterKey),
            onToggleBookmark = { toggleBookmark(chapterKey) },
            onToggleCompleted = { toggleCompleted(chapterKey) },
            onOpenUrl = handleEduUrl,
            onBack = {
                selectedChapterNum = null
                chapterSubjectOverride = null
            }
        )
        return
    }

    // Top Level Back Handler
    BackHandler {
        if (searchQuery.isNotEmpty()) {
            searchQuery = ""
        } else if (currentDestination != EducationDestination.HOME) {
            currentDestination = EducationDestination.HOME
        } else {
            onBack()
        }
    }

    // Main Scaffold with Bottom Navigation Bar
    Scaffold(
        containerColor = MidnightBg,
        bottomBar = {
            NavigationBar(
                containerColor = MidnightSurfaceElevated,
                contentColor = ElectricCyan
            ) {
                listOf(
                    EducationDestination.HOME,
                    EducationDestination.CLASSES,
                    EducationDestination.LIBRARY,
                    EducationDestination.EXAMS,
                    EducationDestination.MY_STUDY
                ).forEach { dest ->
                    val selected = currentDestination == dest
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            searchQuery = ""
                            currentDestination = dest
                        },
                        icon = {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.title
                            )
                        },
                        label = { Text(dest.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            indicatorColor = ElectricCyanContainer,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        ),
                        modifier = Modifier.testTag("edu_nav_${dest.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top App Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (currentDestination != EducationDestination.HOME) {
                                        currentDestination = EducationDestination.HOME
                                    } else {
                                        onBack()
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MidnightSurfaceElevated)
                                    .testTag("edu_premium_top_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary
                                )
                            }
                            Column {
                                Text(
                                    text = "WebNexus Education Premium",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Free Bookless Schooling • Class 1–12 (+2)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OfficialGold
                                )
                            }
                        }

                        IconButton(
                            onClick = { currentDestination = EducationDestination.SAVED }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Saved Resources",
                                tint = if (currentDestination == EducationDestination.SAVED) OfficialGold else TextMuted
                            )
                        }
                    }
                }

                // Global Live Smart Search Bar
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, if (searchQuery.isNotEmpty()) ElectricCyan else MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = if (searchQuery.isNotEmpty()) ElectricCyan else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search any poem or topic (e.g. Titli Udi, Photosynthesis)…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    cursorBrush = SolidColor(ElectricCyan),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("edu_global_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // If Global Search Query is Active: Display Live Topic Discovery + Local Matches
                if (searchQuery.trim().length >= 2) {
                    item {
                        Text(
                            text = "Live Smart Topic & Study Results for \"$searchQuery\"",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                    }

                    // 1. Live Internet + Curated Topic Card (Wikipedia / Dictionary / Bal Kavita)
                    item {
                        LiveTopicDiscoveryCard(
                            sample = liveTopicSample,
                            isSearchingLive = isSearchingLive,
                            query = searchQuery.trim(),
                            onOpenInApp = { title, url -> inAppWebViewerState = title to url },
                            onOpenExternal = onOpenUrl
                        )
                    }

                    // 1B. On-Demand Gemini AI Deep Explanation (Cached + Automatic Live Web Fallback)
                    item {
                        AiLessonStatusBanner(
                            aiFetchState = searchAiFetchState,
                            medium = selectedMedium,
                            onGenerateAiLesson = triggerSearchAiTutor,
                            onOpenUrl = handleEduUrl,
                            onOpenInApp = { title, url -> inAppWebViewerState = title to url }
                        )
                    }

                    val readySearchPack = (searchAiFetchState as? EduAiFetchState.Success)?.pack
                    if (readySearchPack != null) {
                        item {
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
                                        text = "AI Tutor Explanation: ${readySearchPack.topicTitle}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SoftViolet
                                    )
                                    Text(
                                        text = readySearchPack.simpleExplanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                    if (readySearchPack.realLifeExample.isNotBlank()) {
                                        Text(
                                            text = "Example: ${readySearchPack.realLifeExample}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ElectricCyan
                                        )
                                    }
                                    if (readySearchPack.bulletNotes.isNotEmpty()) {
                                        Text(
                                            text = "Key Revision Points",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = OfficialGold
                                        )
                                        readySearchPack.bulletNotes.forEach { bullet ->
                                            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                    }
                                    if (readySearchPack.examTip.isNotBlank()) {
                                        Text(
                                            text = "Exam Tip: ${readySearchPack.examTip}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VerifiedGreen
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            AiGeneratedMcqsSection(
                                pack = readySearchPack,
                                selectedAnswers = searchAiMcqAnswers,
                                onSelectOption = { qId, optIdx -> searchAiMcqAnswers[qId] = optIdx }
                            )
                        }
                    }

                    // 2. Local Library & Curriculum Matches
                    if (localSearchResults.isNotEmpty()) {
                        item {
                            Text(
                                text = "Matching Books, Notes, Videos & Quizzes (${localSearchResults.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                        }

                        items(localSearchResults, key = { it.id }) { result ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, MidnightBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusManager.clearFocus()
                                        searchQuery = ""
                                        when (result.type) {
                                            "Book" -> activeBookId = result.targetId
                                            "Note" -> activeNoteId = result.targetId
                                            "Quiz" -> activeQuizId = result.targetId
                                            "Exam Paper" -> activeExamPaperId = result.targetId
                                            "Video" -> {
                                                val vid = EducationLibraryRepository.videoLessons.firstOrNull { it.id == result.targetId }
                                                if (vid != null) onOpenUrl(vid.url)
                                            }
                                        }
                                    }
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
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = OfficialGoldBg
                                            ) {
                                                Text(
                                                    text = result.type,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = OfficialGold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = result.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = result.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // MAIN CONTENT ROUTER
                    when (currentDestination) {
                        EducationDestination.HOME -> {
                            // 1. Auto-Sliding Visual Showcase Carousel (Wired!)
                            item {
                                EducationShowcaseCarousel(
                                    onSlideAction = { destination ->
                                        currentDestination = when (destination) {
                                            "library" -> EducationDestination.LIBRARY
                                            "notes" -> EducationDestination.NOTES
                                            "classes" -> EducationDestination.CLASSES
                                            "exams" -> EducationDestination.EXAMS
                                            else -> EducationDestination.CLASSES
                                        }
                                    }
                                )
                            }

                            // 2. Quick Live Topic Search Pills
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Instant Live Web + AI Teacher Search",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ElectricCyan
                                        )
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(
                                            listOf("Titli Udi", "Photosynthesis", "Quadratic Equation", "Newton's Laws", "Ohm's Law", "Solar System")
                                        ) { suggestion ->
                                            FilterChip(
                                                selected = false,
                                                onClick = { searchQuery = suggestion },
                                                label = { Text(suggestion) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = MidnightSurfaceElevated,
                                                    labelColor = TextPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Dashboard Hero Banner
                            item {
                                DashboardHeroBanner(
                                    onExploreClasses = { currentDestination = EducationDestination.CLASSES }
                                )
                            }

                            // 4. Quick Access Hub Grid (8 sections)
                            item {
                                Text(
                                    text = "Complete Learning Hub",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            item {
                                DashboardQuickAccessGrid(
                                    onNavigate = { dest -> currentDestination = dest }
                                )
                            }

                            // 5. Continue Learning Banner (resolved title)
                            val resolvedRecent = recentChapterKey?.let {
                                EducationCurriculumRepository.findChapterByStorageKey(it)
                            }
                            if (resolvedRecent != null) {
                                item {
                                    Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = SoftVioletContainer,
                                            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    chapterSubjectOverride = resolvedRecent.first
                                                    selectedChapterNum = resolvedRecent.second.chapterNum
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Continue Learning",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = SoftViolet
                                                    )
                                                    Text(
                                                        text = "Ch ${resolvedRecent.second.chapterNum}: ${resolvedRecent.second.title}",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = "${resolvedRecent.first.curriculumMeta.boardCode} • Class ${resolvedRecent.first.classNum} ${resolvedRecent.first.name}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = SoftViolet,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                            // 6. Explore Classes Chips (1 to 12)
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Explore Classes (1 to 12 / +2)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OfficialGold
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(EducationSyllabusData.grades) { g ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MidnightSurfaceElevated,
                                                border = BorderStroke(1.dp, MidnightBorder),
                                                modifier = Modifier.clickable {
                                                    selectedGradeNumber = g.gradeNumber
                                                    currentDestination = EducationDestination.CLASSES
                                                }
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = g.displayName,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = g.stage,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 7. Featured Digital Books with Rich 3D Covers
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Official Digital Textbooks",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "See All Library ↗",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.clickable { currentDestination = EducationDestination.LIBRARY }
                                    )
                                }
                            }

                            items(EducationLibraryRepository.books.take(3), key = { it.id }) { book ->
                                RichBookCoverCard(
                                    book = book,
                                    onOpenDetails = { activeBookId = book.id },
                                    onReadOnline = { readingBookId = book.id }
                                )
                            }
                        }

                        // --- 2. CLASSES / SCHOOL LEARNING FLOW ---
                        EducationDestination.CLASSES -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "Multi-State & Board Curriculum",
                                    title = "Class 1 to +2 Structured Syllabus",
                                    subtitle = "Select your State, Board (CBSE, ICSE, PSEB, UP, Bihar, HBSE, RBSE, MH, MP, HP), Class & Language.",
                                    backgroundRes = R.drawable.img_nexus_header,
                                    accentColor = OfficialGold
                                )
                            }

                            item {
                                SchoolLearningFlowView(
                                    selectedStateId = selectedStateId,
                                    selectedBoardId = selectedBoardId,
                                    availableBoards = availableBoards,
                                    selectedGradeNumber = selectedGradeNumber,
                                    selectedMedium = selectedMedium,
                                    currentBoard = currentBoard,
                                    subjects = subjects,
                                    activeSubject = activeSubject,
                                    bookmarkedKeys = bookmarkedKeys,
                                    completedChapterKeys = completedChapterKeys,
                                    liveSyllabusCheck = syllabusCheckResults[currentBoard.id],
                                    isCheckingSyllabus = checkingBoardId == currentBoard.id,
                                    onCheckLiveSyllabus = { triggerLiveSyllabusCheck(currentBoard) },
                                    onOpenOfficialSyllabusInApp = { title, url ->
                                        inAppWebViewerState = title to url
                                    },
                                    onSelectState = { stId ->
                                        selectedStateId = stId
                                        val b = EducationCurriculumRepository.getBoardsForState(stId).first()
                                        selectedBoardId = b.id
                                        selectedMedium = b.defaultMedium
                                    },
                                    onSelectBoard = { bId ->
                                        selectedBoardId = bId
                                        val b = EducationCurriculumRepository.getBoardById(bId)
                                        selectedMedium = b.defaultMedium
                                    },
                                    onSelectGrade = { g -> selectedGradeNumber = g },
                                    onSelectMedium = { m -> selectedMedium = m },
                                    onSelectSubject = { sId -> selectedSubjectId = sId },
                                    onOpenChapter = { chNum ->
                                        activeSubject?.let { sub ->
                                            val key = "${sub.id}_$chNum"
                                            recentChapterKey = key
                                            localStore.saveRecentChapterKey(key)
                                        }
                                        chapterSubjectOverride = activeSubject
                                        selectedChapterNum = chNum
                                    },
                                    onToggleBookmark = toggleBookmark,
                                    onToggleCompleted = toggleCompleted,
                                    onOpenUrl = handleEduUrl
                                )
                            }
                        }

                        // --- 3. DIGITAL LIBRARY ---
                        EducationDestination.LIBRARY -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "Free Bookless Library",
                                    title = "Official Digital Textbooks & Readers",
                                    subtitle = "Read chapters inside WebNexus with zoom & bookmarks, or open official NCERT/CISCE/PSEB portals.",
                                    backgroundRes = R.drawable.img_banner_education_1796743951517,
                                    accentColor = ElectricCyan
                                )
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("All", "NCERT / CBSE", "PSEB", "ICSE / ISC")) { bFilter ->
                                        FilterChip(
                                            selected = libraryFilterBoard == bFilter,
                                            onClick = { libraryFilterBoard = bFilter },
                                            label = { Text(bFilter) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ElectricCyanContainer,
                                                selectedLabelColor = ElectricCyan,
                                                containerColor = MidnightSurfaceElevated,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }
                            }

                            val filteredBooks = EducationLibraryRepository.books.filter {
                                libraryFilterBoard == "All" || it.board.equals(libraryFilterBoard, ignoreCase = true)
                            }
                            items(filteredBooks, key = { it.id }) { book ->
                                RichBookCoverCard(
                                    book = book,
                                    onOpenDetails = { activeBookId = book.id },
                                    onReadOnline = { readingBookId = book.id }
                                )
                            }
                        }

                        // --- 4. VIDEO LESSONS ---
                        EducationDestination.VIDEOS -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "Visual Video Classroom",
                                    title = "Certified Animated Video Lessons",
                                    subtitle = "Hindi, English & Punjabi medium lectures from top free educational teachers.",
                                    backgroundRes = R.drawable.img_banner_tools_1796743950381,
                                    accentColor = SoftViolet
                                )
                            }

                            items(EducationLibraryRepository.videoLessons, key = { it.id }) { vid ->
                                VisualVideoLessonCard(
                                    video = vid,
                                    onWatch = { onOpenUrl(vid.url) }
                                )
                            }
                        }

                        // --- 5. STUDY NOTES ---
                        EducationDestination.NOTES -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "Quick Revision & Hinglish Helper",
                                    title = "Formulas, Definitions & Easy Notes",
                                    subtitle = "Clear exam-ready revision sheets designed so you never need expensive coaching.",
                                    backgroundRes = R.drawable.img_banner_tools_1796743950381,
                                    accentColor = OfficialGold
                                )
                            }

                            items(EducationLibraryRepository.studyNotes, key = { it.id }) { note ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeNoteId = note.id }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = OfficialGoldBg,
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Description,
                                                    contentDescription = null,
                                                    tint = OfficialGold,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${note.board} • Class ${note.classNum} ${note.subject}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = OfficialGold
                                            )
                                            Text(
                                                text = note.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = note.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${note.formulas.size} Formulas • ${note.keyDefinitions.size} Definitions • Open ↗",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // --- 6. PRACTICE ZONE ---
                        EducationDestination.PRACTICE -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "Interactive Self-Test",
                                    title = "Practice Zone: Instant Score Quizzes",
                                    subtitle = "Check your preparation with instant explanations and local score tracking.",
                                    backgroundRes = R.drawable.img_nexus_header,
                                    accentColor = VerifiedGreen
                                )
                            }

                            items(EducationLibraryRepository.practiceQuizzes, key = { it.id }) { quiz ->
                                val bestScore = quizHistory.filter { it.quizId == quiz.id }.maxByOrNull { it.percentage }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = VerifiedGreenBg,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Quiz,
                                                    contentDescription = null,
                                                    tint = VerifiedGreen,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${quiz.board} • Class ${quiz.classNum} ${quiz.subject}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OfficialGold
                                            )
                                            Text(
                                                text = quiz.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = buildString {
                                                    append("${quiz.questions.size} Qs • ${quiz.difficulty}")
                                                    if (bestScore != null) {
                                                        append(" • Best: ${bestScore.percentage}%")
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (bestScore != null) VerifiedGreen else TextSecondary
                                            )
                                        }

                                        Button(
                                            onClick = { activeQuizId = quiz.id },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricCyan,
                                                contentColor = TextOnAccent
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Start")
                                        }
                                    }
                                }
                            }
                        }

                        // --- 7. EXAM PREPARATION ---
                        EducationDestination.EXAMS -> {
                            item {
                                EduSectionHeaderBanner(
                                    badge = "2026–27 Board Blueprints & PYQs",
                                    title = "Board Examination Preparation Hub",
                                    subtitle = "Official Sample Papers, OMR patterns, and marking schemes for CBSE, ICSE, PSEB & State Boards.",
                                    backgroundRes = R.drawable.img_banner_education_1796743951517,
                                    accentColor = OfficialGold
                                )
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("All", "CBSE / NCERT", "PSEB", "ICSE / ISC", "UP Board")) { bFilter ->
                                        FilterChip(
                                            selected = examFilterBoard == bFilter,
                                            onClick = { examFilterBoard = bFilter },
                                            label = { Text(bFilter) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = OfficialGoldBg,
                                                selectedLabelColor = OfficialGold,
                                                containerColor = MidnightSurfaceElevated,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }
                            }

                            val filteredPapers = EducationLibraryRepository.examPapers.filter {
                                examFilterBoard == "All" || it.board.equals(examFilterBoard, ignoreCase = true)
                            }
                            items(filteredPapers, key = { it.id }) { paper ->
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
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = OfficialGoldBg
                                            ) {
                                                Text(
                                                    text = "${paper.board} • ${paper.year}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = OfficialGold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Text(
                                                text = "${paper.totalMarks} Marks • ${paper.durationMinutes} min",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = VerifiedGreen
                                            )
                                        }
                                        Text(
                                            text = paper.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = { activeExamPaperId = paper.id },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ElectricCyan,
                                                    contentColor = TextOnAccent
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Blueprint & Tips")
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    inAppWebViewerState = paper.title to paper.officialDownloadUrl
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Official Portal", color = OfficialGold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- 8. SAVED RESOURCES (Resolved Titles!) ---
                        EducationDestination.SAVED -> {
                            item {
                                Text(
                                    text = "Saved Resources & Bookmarks (${bookmarkedKeys.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            if (bookmarkedKeys.isEmpty()) {
                                item {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkBorder,
                                                contentDescription = null,
                                                tint = TextMuted,
                                                modifier = Modifier.size(40.dp)
                                            )
                                            Text(
                                                text = "No saved resources yet.",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Tap the bookmark icon on any book, chapter, note or exam paper to save it safely on this device.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(bookmarkedKeys.toList(), key = { it }) { key ->
                                    val resolved = remember(key) { resolveSavedKeyDisplay(key) }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MidnightSurfaceElevated,
                                        border = BorderStroke(1.dp, MidnightBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                when {
                                                    key.startsWith("book_") -> activeBookId = key.removePrefix("book_")
                                                    key.startsWith("note_") -> activeNoteId = key.removePrefix("note_")
                                                    key.startsWith("exam_") -> activeExamPaperId = key.removePrefix("exam_")
                                                    else -> {
                                                        val pair = EducationCurriculumRepository.findChapterByStorageKey(key)
                                                        if (pair != null) {
                                                            chapterSubjectOverride = pair.first
                                                            selectedChapterNum = pair.second.chapterNum
                                                        }
                                                    }
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = OfficialGoldBg
                                                ) {
                                                    Text(
                                                        text = resolved.badge,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = OfficialGold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = resolved.title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = resolved.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VerifiedGreen
                                                )
                                            }

                                            IconButton(
                                                onClick = { toggleBookmark(key) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove",
                                                    tint = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- 9. MY STUDY DASHBOARD ---
                        EducationDestination.MY_STUDY -> {
                            item {
                                MyStudyDashboardView(
                                    completedChaptersCount = completedChapterKeys.size,
                                    bookmarkedCount = bookmarkedKeys.size,
                                    recentChapterKey = recentChapterKey,
                                    quizHistory = quizHistory,
                                    onResumeChapter = { sub, ch ->
                                        chapterSubjectOverride = sub
                                        selectedChapterNum = ch.chapterNum
                                    }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

private data class SavedDisplayMeta(
    val badge: String,
    val title: String,
    val subtitle: String
)

private fun resolveSavedKeyDisplay(key: String): SavedDisplayMeta {
    return when {
        key.startsWith("book_") -> {
            val b = EducationLibraryRepository.getBookById(key.removePrefix("book_"))
            SavedDisplayMeta(
                badge = "Textbook",
                title = b?.title ?: key,
                subtitle = b?.let { "${it.board} • Class ${it.classNum} • Saved on device" } ?: "Saved on device"
            )
        }
        key.startsWith("note_") -> {
            val n = EducationLibraryRepository.getStudyNoteById(key.removePrefix("note_"))
            SavedDisplayMeta(
                badge = "Study Note",
                title = n?.title ?: key,
                subtitle = n?.let { "${it.board} • Class ${it.classNum} ${it.subject}" } ?: "Saved on device"
            )
        }
        key.startsWith("exam_") -> {
            val e = EducationLibraryRepository.getExamPaperById(key.removePrefix("exam_"))
            SavedDisplayMeta(
                badge = "Exam Paper",
                title = e?.title ?: key,
                subtitle = e?.let { "${it.board} • ${it.year} • ${it.totalMarks} Marks" } ?: "Saved on device"
            )
        }
        else -> {
            val chPair = EducationCurriculumRepository.findChapterByStorageKey(key)
            if (chPair != null) {
                SavedDisplayMeta(
                    badge = "Chapter ${chPair.second.chapterNum}",
                    title = chPair.second.title,
                    subtitle = "${chPair.first.curriculumMeta.boardCode} • Class ${chPair.first.classNum} ${chPair.first.name}"
                )
            } else {
                SavedDisplayMeta("Saved Item", key, "Saved locally on this device")
            }
        }
    }
}

// ========================================================
// Helper Composables for Dashboard & Navigation Flow
// ========================================================

@Composable
private fun DashboardHeroBanner(onExploreClasses: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, OfficialGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_banner_education_1796743951517),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xBB050914),
                            Color(0xEE0B1122)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OfficialGoldBg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = OfficialGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Bookless Schooling for Everyone",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "CBSE • ICSE • PSEB • State Boards • Session 2026–27",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedGreen
                    )
                }
            }

            Text(
                text = "Study Class 1 to 12 (+2) subjects without expensive tuition or physical books. Search any topic live from open internet encyclopedias, read textbooks in-app, and practice board papers.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Button(
                onClick = onExploreClasses,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OfficialGold,
                    contentColor = TextOnAccent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Select State, Board & Class (1–12)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

private data class QuickHubTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val dest: EducationDestination
)

@Composable
private fun DashboardQuickAccessGrid(onNavigate: (EducationDestination) -> Unit) {
    val items = listOf(
        QuickHubTile("School Learning", "Class 1–12 Boards", Icons.Rounded.School, OfficialGold, EducationDestination.CLASSES),
        QuickHubTile("Digital Library", "Books & PDF Reader", Icons.Rounded.LibraryBooks, ElectricCyan, EducationDestination.LIBRARY),
        QuickHubTile("Video Lessons", "Hindi / Eng / Punjabi", Icons.Rounded.PlayCircle, SoftViolet, EducationDestination.VIDEOS),
        QuickHubTile("Study Notes", "Formulas & Hinglish", Icons.Rounded.Description, OfficialGold, EducationDestination.NOTES),
        QuickHubTile("Practice Zone", "MCQ Self-Tests", Icons.Rounded.Quiz, VerifiedGreen, EducationDestination.PRACTICE),
        QuickHubTile("Exam Prep", "Sample Papers", Icons.Rounded.Quiz, ElectricCyan, EducationDestination.EXAMS),
        QuickHubTile("Saved Items", "Offline Bookmarks", Icons.Rounded.Bookmark, SoftViolet, EducationDestination.SAVED),
        QuickHubTile("My Study", "Scores & Progress", Icons.Rounded.Person, VerifiedGreen, EducationDestination.MY_STUDY)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in items.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (item in row) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(item.dest) }
                    ) {
                        Row(
                            modifier = Modifier.padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = item.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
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

@Composable
private fun SchoolLearningFlowView(
    selectedStateId: String,
    selectedBoardId: String,
    availableBoards: List<EducationBoard>,
    selectedGradeNumber: Int,
    selectedMedium: String,
    currentBoard: EducationBoard,
    subjects: List<EnhancedEducationSubject>,
    activeSubject: EnhancedEducationSubject?,
    bookmarkedKeys: Set<String>,
    completedChapterKeys: Set<String>,
    liveSyllabusCheck: LiveSyllabusCheckResult?,
    isCheckingSyllabus: Boolean,
    onCheckLiveSyllabus: () -> Unit,
    onOpenOfficialSyllabusInApp: (String, String) -> Unit,
    onSelectState: (String) -> Unit,
    onSelectBoard: (String) -> Unit,
    onSelectGrade: (Int) -> Unit,
    onSelectMedium: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onOpenChapter: (Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Step 1: State Selection
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Step 1: Select State",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = OfficialGold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EducationCurriculumRepository.states) { st ->
                    val isSel = st.id == selectedStateId
                    FilterChip(
                        selected = isSel,
                        onClick = { onSelectState(st.id) },
                        label = { Text(st.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OfficialGoldBg,
                            selectedLabelColor = OfficialGold,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Step 2: Board Selection
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Step 2: Education Board",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = OfficialGold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableBoards) { b ->
                    val isSel = b.id == selectedBoardId
                    FilterChip(
                        selected = isSel,
                        onClick = { onSelectBoard(b.id) },
                        label = { Text(b.code) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyanContainer,
                            selectedLabelColor = ElectricCyan,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Live Official Syllabus Verifier Card
        LiveSyllabusSyncBanner(
            board = currentBoard,
            liveCheck = liveSyllabusCheck,
            isChecking = isCheckingSyllabus,
            onCheckLiveSyllabus = onCheckLiveSyllabus,
            onOpenOfficialSyllabusInApp = onOpenOfficialSyllabusInApp
        )

        // Step 3: Class Selection
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Step 3: Class (1 to 12 / +2)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = OfficialGold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EducationSyllabusData.grades) { g ->
                    val isSel = g.gradeNumber == selectedGradeNumber
                    FilterChip(
                        selected = isSel,
                        onClick = { onSelectGrade(g.gradeNumber) },
                        label = { Text(g.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftVioletContainer,
                            selectedLabelColor = SoftViolet,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Step 4: Medium Selection
        if (currentBoard.supportedMediums.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Step 4: Language / Medium",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OfficialGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentBoard.supportedMediums.forEach { med ->
                        val isSel = med == selectedMedium
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectMedium(med) },
                            label = { Text(med) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VerifiedGreenBg,
                                selectedLabelColor = VerifiedGreen,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // Step 5: Subject Selection
        if (subjects.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Step 5: Subject (${subjects.size} Available)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OfficialGold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects, key = { it.id }) { s ->
                        val isSel = s.id == activeSubject?.id
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectSubject(s.id) },
                            label = { Text("${s.name} (${s.chapters.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyanContainer,
                                selectedLabelColor = ElectricCyan,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MidnightBorder)

        // Chapter List Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activeSubject?.name.orEmpty()} Chapters (${activeSubject?.chapters?.size ?: 0})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = "Tap to Study ↗",
                style = MaterialTheme.typography.labelSmall,
                color = OfficialGold
            )
        }

        // Chapter List
        activeSubject?.chapters?.forEach { ch ->
            val chapterKey = "${activeSubject.id}_${ch.chapterNum}"
            val isBookmarked = bookmarkedKeys.contains(chapterKey)
            val isCompleted = completedChapterKeys.contains(chapterKey)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (isCompleted) VerifiedGreen.copy(alpha = 0.45f) else MidnightBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChapter(ch.chapterNum) }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chapter ${ch.chapterNum}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            if (ch.regionalTitle.isNotBlank()) {
                                Text(
                                    text = ch.regionalTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftViolet
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { onToggleBookmark(chapterKey) }) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) OfficialGold else TextMuted
                                )
                            }
                            IconButton(onClick = { onToggleCompleted(chapterKey) }) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.CheckCircleOutline,
                                    contentDescription = "Completed",
                                    tint = if (isCompleted) VerifiedGreen else TextMuted
                                )
                            }
                        }
                    }

                    Text(
                        text = ch.overview,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenChapter(ch.chapterNum) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("Open Lesson", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedButton(
                            onClick = {
                                val ytUrl = EducationCurriculumRepository.buildDynamicYoutubeUrl(
                                    currentBoard.code,
                                    activeSubject.classNum,
                                    activeSubject.name,
                                    ch.title,
                                    selectedMedium,
                                    true
                                )
                                onOpenUrl(ytUrl)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Video", color = SoftViolet)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyStudyDashboardView(
    completedChaptersCount: Int,
    bookmarkedCount: Int,
    recentChapterKey: String?,
    quizHistory: List<QuizAttemptResult>,
    onResumeChapter: (EnhancedEducationSubject, EnhancedEducationChapter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        EduSectionHeaderBanner(
            badge = "On-Device Progress",
            title = "My Study & Achievement Tracker",
            subtitle = "All chapters completed, bookmarks, and quiz scores are safely stored locally on your phone.",
            backgroundRes = R.drawable.img_banner_education_1796743951517,
            accentColor = VerifiedGreen
        )

        // Statistics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$completedChaptersCount",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = VerifiedGreen
                    )
                    Text(
                        text = "Completed Chapters",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$bookmarkedCount",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold
                    )
                    Text(
                        text = "Saved Resources",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Continue Learning Card
        val resolvedRecent = remember(recentChapterKey) {
            recentChapterKey?.let { EducationCurriculumRepository.findChapterByStorageKey(it) }
        }
        if (resolvedRecent != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onResumeChapter(resolvedRecent.first, resolvedRecent.second) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Continue Learning",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet
                        )
                        Text(
                            text = "Ch ${resolvedRecent.second.chapterNum}: ${resolvedRecent.second.title}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${resolvedRecent.first.curriculumMeta.boardCode} • Class ${resolvedRecent.first.classNum} ${resolvedRecent.first.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = { onResumeChapter(resolvedRecent.first, resolvedRecent.second) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftViolet,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Resume")
                    }
                }
            }
        }

        // Practice Quiz History
        Text(
            text = "Practice Test Scores History (${quizHistory.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ElectricCyan
        )

        if (quizHistory.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No practice quizzes taken yet. Go to Practice Zone to test your knowledge!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            quizHistory.forEach { attempt ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Text(
                                text = attempt.quizTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Attempted ${attempt.dateString}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (attempt.percentage >= 60) VerifiedGreenBg else OfficialGoldBg
                        ) {
                            Text(
                                text = "${attempt.score}/${attempt.total} (${attempt.percentage}%)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (attempt.percentage >= 60) VerifiedGreen else OfficialGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
