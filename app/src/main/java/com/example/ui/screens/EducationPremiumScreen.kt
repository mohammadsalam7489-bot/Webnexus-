package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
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
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.EducationCurriculumRepository
import com.example.data.local.EducationLibraryRepository
import com.example.data.local.EducationSyllabusData
import com.example.model.DigitalBook
import com.example.model.EducationBoard
import com.example.model.EnhancedEducationChapter
import com.example.model.EnhancedEducationSubject
import com.example.model.ExamPaper
import com.example.model.PracticeQuiz
import com.example.model.QuizAttemptResult
import com.example.model.SavedResourceItem
import com.example.model.SavedResourceType
import com.example.model.StudyNoteItem
import com.example.ui.components.EducationShowcaseCarousel
import com.example.ui.components.GlassCard
import com.example.data.network.UniversalEducationSearchService
import com.example.data.network.EducationalTopicSample
import com.example.ui.screens.education.BookDetailsScreen
import com.example.ui.screens.education.BookReaderScreen
import com.example.ui.screens.education.ExamPaperDetailScreen
import com.example.ui.screens.education.PracticeQuizScreen
import com.example.ui.screens.education.StudyNoteDetailScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBg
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
    val focusManager = LocalFocusManager.current

    // Navigation state
    var currentDestination by rememberSaveable { mutableStateOf(EducationDestination.HOME) }

    // Active drill-down screens
    var activeBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var readingBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQuizId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeNoteId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeExamPaperId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedChapterNum by rememberSaveable { mutableStateOf<Int?>(null) }

    // School learning selections
    var selectedStateId by rememberSaveable { mutableStateOf("national") }
    val availableBoards = remember(selectedStateId) {
        EducationCurriculumRepository.getBoardsForState(selectedStateId)
    }
    var selectedBoardId by rememberSaveable(selectedStateId) {
        mutableStateOf(availableBoards.firstOrNull()?.id ?: "cbse_ncert")
    }
    val currentBoard = remember(selectedBoardId) {
        EducationCurriculumRepository.getBoardById(selectedBoardId)
    }
    var selectedGradeNumber by rememberSaveable { mutableIntStateOf(10) }
    var selectedMedium by rememberSaveable(selectedBoardId) {
        mutableStateOf(currentBoard.defaultMedium)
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
    val activeChapter = remember(activeSubject, selectedChapterNum) {
        if (selectedChapterNum == null) null
        else activeSubject?.chapters?.firstOrNull { it.chapterNum == selectedChapterNum }
    }

    // Student Progress & Saved Resources (Local State)
    var bookmarkedKeys by rememberSaveable { mutableStateOf(setOf<String>()) }
    var completedChapterKeys by rememberSaveable { mutableStateOf(setOf<String>()) }
    var recentChapterKey by rememberSaveable { mutableStateOf<String?>(null) }
    val quizHistory = remember { mutableStateListOf<QuizAttemptResult>() }

    // Global Search state
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(searchQuery) {
        EducationLibraryRepository.searchAll(searchQuery)
    }

    // -------------------------------------------------------------
    // PRIORITY DRILL-DOWN SUB-SCREENS (Internal Navigation Backstack)
    // -------------------------------------------------------------

    // 1. Book Reader Screen
    if (readingBookId != null) {
        val book = EducationLibraryRepository.getBookById(readingBookId!!)
        if (book != null) {
            BookReaderScreen(
                book = book,
                isBookmarked = bookmarkedKeys.contains("book_${book.id}"),
                onToggleBookmark = {
                    val key = "book_${book.id}"
                    bookmarkedKeys = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
                },
                onDownloadPdf = onOpenUrl,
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
                onToggleBookmark = {
                    val key = "book_${book.id}"
                    bookmarkedKeys = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
                },
                onReadOnline = { readingBookId = book.id },
                onDownloadPdf = onOpenUrl,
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
                onToggleBookmark = {
                    val key = "note_${note.id}"
                    bookmarkedKeys = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
                },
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
                onToggleBookmark = {
                    val key = "exam_${exam.id}"
                    bookmarkedKeys = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
                },
                onDownloadOfficialPaper = onOpenUrl,
                onBack = { activeExamPaperId = null }
            )
            return
        }
    }

    // 6. Dedicated Chapter Learning Page
    if (activeChapter != null && activeSubject != null) {
        val chapterKey = "${activeSubject.id}_${activeChapter.chapterNum}"
        ChapterLearningScreen(
            subject = activeSubject,
            chapter = activeChapter,
            isBookmarked = bookmarkedKeys.contains(chapterKey),
            isCompleted = completedChapterKeys.contains(chapterKey),
            onToggleBookmark = {
                bookmarkedKeys = if (bookmarkedKeys.contains(chapterKey)) bookmarkedKeys - chapterKey else bookmarkedKeys + chapterKey
            },
            onToggleCompleted = {
                completedChapterKeys = if (completedChapterKeys.contains(chapterKey)) completedChapterKeys - chapterKey else completedChapterKeys + chapterKey
            },
            onOpenUrl = onOpenUrl,
            onBack = { selectedChapterNum = null }
        )
        return
    }

    // Top Level Back Handler (If not on HOME, return to HOME, else exit Education Premium)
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
                                    text = "Every Student Deserves to Learn • 100% Free",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OfficialGold
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Saved resources quick shortcut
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
                }

                // Global Search Bar
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, if (searchQuery.isNotEmpty()) ElectricCyan else MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                        text = "Search books, lessons, video classes, formulas, exams…",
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

                // If Global Search Query is Active: Display Unified Search Results
                if (searchQuery.isNotEmpty()) {
                    item {
                        Text(
                            text = "Search Results for \"$searchQuery\" (${searchResults.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                    }

                    if (searchResults.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "No direct matching results found.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Try searching by subject, class, or keyword.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(searchResults, key = { it.id }) { result ->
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
                                                color = TextPrimary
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
                            // --- DASHBOARD ---
                            item {
                                DashboardHeroBanner(
                                    onExploreClasses = { currentDestination = EducationDestination.CLASSES }
                                )
                            }

                            // Quick Access Grid (8 major destinations)
                            item {
                                Text(
                                    text = "Educational Hub",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            item {
                                DashboardQuickAccessGrid(
                                    onNavigate = { dest -> currentDestination = dest }
                                )
                            }

                            // Continue Learning Banner (if any recent activity)
                            if (recentChapterKey != null && activeSubject != null) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SoftVioletContainer,
                                        border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val num = recentChapterKey!!.split("_").lastOrNull()?.toIntOrNull()
                                                if (num != null) selectedChapterNum = num
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Continue Learning",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = SoftViolet
                                                )
                                                Text(
                                                    text = "Resume lesson in ${activeSubject.name}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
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

                            // Explore Classes Chips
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
                                                shape = RoundedCornerShape(12.dp),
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

                            // Featured Digital Books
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

                            items(EducationLibraryRepository.books.take(2)) { book ->
                                DigitalBookItemCard(
                                    book = book,
                                    onClick = { activeBookId = book.id },
                                    onRead = { readingBookId = book.id }
                                )
                            }
                        }

                        // --- 2. CLASSES / SCHOOL LEARNING FLOW ---
                        EducationDestination.CLASSES -> {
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
                                        recentChapterKey = "${activeSubject?.id}_$chNum"
                                        selectedChapterNum = chNum
                                    },
                                    onToggleBookmark = { key ->
                                        bookmarkedKeys = if (bookmarkedKeys.contains(key)) bookmarkedKeys - key else bookmarkedKeys + key
                                    },
                                    onToggleCompleted = { key ->
                                        completedChapterKeys = if (completedChapterKeys.contains(key)) completedChapterKeys - key else completedChapterKeys + key
                                    },
                                    onOpenUrl = onOpenUrl
                                )
                            }
                        }

                        // --- 3. DIGITAL LIBRARY ---
                        EducationDestination.LIBRARY -> {
                            item {
                                Text(
                                    text = "Digital Library & Free Textbooks",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            items(EducationLibraryRepository.books) { book ->
                                DigitalBookItemCard(
                                    book = book,
                                    onClick = { activeBookId = book.id },
                                    onRead = { readingBookId = book.id }
                                )
                            }
                        }

                        // --- 4. VIDEO LESSONS ---
                        EducationDestination.VIDEOS -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Certified Video Lessons Library",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "High quality animated one-shot lectures from verified educational channels.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            items(EducationLibraryRepository.videoLessons) { vid ->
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
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = SoftVioletContainer
                                                ) {
                                                    Text(
                                                        text = vid.language,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = SoftViolet,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "${vid.board} Class ${vid.classNum}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OfficialGold
                                                )
                                            }
                                            Text(
                                                text = vid.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Channel: ${vid.channelName} • Duration: ${vid.duration}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }

                                        Button(
                                            onClick = { onOpenUrl(vid.url) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = SoftViolet,
                                                contentColor = TextOnAccent
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlayCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Watch")
                                        }
                                    }
                                }
                            }
                        }

                        // --- 5. STUDY NOTES ---
                        EducationDestination.NOTES -> {
                            item {
                                Text(
                                    text = "Subject-Wise Study & Revision Notes",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            items(EducationLibraryRepository.studyNotes) { note ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeNoteId = note.id }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${note.board} • Class ${note.classNum} ${note.subject}",
                                            style = MaterialTheme.typography.labelSmall,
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${note.formulas.size} Formulas • ${note.keyDefinitions.size} Definitions",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricCyan
                                            )
                                            Text(
                                                text = "Read Notes ↗",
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
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Practice Zone: Interactive Quizzes",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Test your knowledge with chapter MCQs, instant checking, and scoring.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            items(EducationLibraryRepository.practiceQuizzes) { quiz ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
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
                                                text = "${quiz.questions.size} Questions • Level: ${quiz.difficulty}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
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
                                            Text("Start Quiz")
                                        }
                                    }
                                }
                            }
                        }

                        // --- 7. EXAM PREPARATION ---
                        EducationDestination.EXAMS -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Board Examination Preparation Hub",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Official sample question papers, blueprints, and scoring guides for CBSE, PSEB, and State Boards.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            items(EducationLibraryRepository.examPapers) { paper ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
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
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${paper.board} • ${paper.year}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = OfficialGold
                                            )
                                            Text(
                                                text = "Max Marks: ${paper.totalMarks}",
                                                style = MaterialTheme.typography.labelSmall,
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
                                                Text("View Details")
                                            }

                                            OutlinedButton(
                                                onClick = { onOpenUrl(paper.officialDownloadUrl) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Official PDF", color = OfficialGold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- 8. SAVED RESOURCES ---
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
                                                text = "Tap the bookmark icon on any book, chapter, note or exam paper to save it here for quick access.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(bookmarkedKeys.toList()) { key ->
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
                                                    text = "Saved Item: $key",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "Saved locally on this device",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VerifiedGreen
                                                )
                                            }

                                            IconButton(
                                                onClick = { bookmarkedKeys = bookmarkedKeys - key }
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
                                    activeSubjectName = activeSubject?.name.orEmpty(),
                                    onResumeChapter = {
                                        val num = recentChapterKey?.split("_")?.lastOrNull()?.toIntOrNull()
                                        if (num != null) selectedChapterNum = num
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
                .alpha(0.28f)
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
                        text = "Bookless Learning Experience",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "CBSE • PSEB • State Boards • Session 2026–27",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedGreen
                    )
                }
            }

            Text(
                text = "Learn Class 1 to 12 (+2) subjects, read official textbooks online, watch one-shot video classes, and solve practice quizzes without physical books.",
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
                    text = "Explore Classes (1–12)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun DashboardQuickAccessGrid(onNavigate: (EducationDestination) -> Unit) {
    val items = listOf(
        Triple("School Learning", Icons.Rounded.School, EducationDestination.CLASSES),
        Triple("Digital Library", Icons.Rounded.LibraryBooks, EducationDestination.LIBRARY),
        Triple("Video Lessons", Icons.Rounded.PlayCircle, EducationDestination.VIDEOS),
        Triple("Study Notes", Icons.Rounded.Description, EducationDestination.NOTES),
        Triple("Practice Zone", Icons.Rounded.Quiz, EducationDestination.PRACTICE),
        Triple("Exam Prep", Icons.Rounded.Quiz, EducationDestination.EXAMS),
        Triple("Saved Resources", Icons.Rounded.Bookmark, EducationDestination.SAVED),
        Triple("My Study", Icons.Rounded.Person, EducationDestination.MY_STUDY)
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
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(item.third) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.second,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.first,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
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

@Composable
private fun DigitalBookItemCard(
    book: DigitalBook,
    onClick: () -> Unit,
    onRead: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(1.dp, MidnightBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MidnightSurfaceHigh,
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .width(60.dp)
                    .height(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = OfficialGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Cl ${book.classNum}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${book.board} • ${book.language}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OfficialGold
                )
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Publisher: ${book.publisher}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Read Online ↗",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan,
                        modifier = Modifier.clickable(onClick = onRead)
                    )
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
                text = "Step 1: State",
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

        // Step 4: Medium Selection (if board supports multiple)
        if (currentBoard.supportedMediums.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Step 4: Medium of Instruction",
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
                    text = "Step 5: Subject",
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
                text = "Tap Card to Open Full Lesson",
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
                border = BorderStroke(1.dp, MidnightBorder),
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
                                    currentBoard.defaultMedium,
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
    activeSubjectName: String,
    onResumeChapter: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "My Study Dashboard",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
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
        if (recentChapterKey != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onResumeChapter)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Continue Learning",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet
                        )
                        Text(
                            text = "Resume where you left off in $activeSubjectName",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Button(
                        onClick = onResumeChapter,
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
                        Column {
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
