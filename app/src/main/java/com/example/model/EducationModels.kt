package com.example.model

/**
 * Verification status of curriculum according to official Board/SCERT publications.
 */
enum class CurriculumVerificationStatus(val displayName: String, val badgeColorHex: Long) {
    VERIFIED("Verified (Official)", 0xFF10B981), // Emerald green
    PENDING_VERIFICATION("Pending Verification", 0xFFF59E0B), // Amber
    UPDATED("Updated for 2026-27", 0xFF00E5FF), // Cyan
    OUTDATED("Outdated Syllabus", 0xFFEF4444) // Red
}

/**
 * State in India offering school curriculum.
 */
data class EducationState(
    val id: String,
    val name: String,
    val isNational: Boolean = false
)

/**
 * Education Board (e.g. CBSE/NCERT, PSEB, UPMSP, HBSE).
 */
data class EducationBoard(
    val id: String,
    val code: String,
    val name: String,
    val stateId: String,
    val stateName: String,
    val officialWebsite: String,
    val officialSyllabusUrl: String,
    val supportedMediums: List<String>,
    val defaultMedium: String,
    val note: String = ""
)

/**
 * Academic session and syllabus verification metadata for an education subject.
 */
data class CurriculumMetadata(
    val boardCode: String,
    val stateName: String,
    val classNum: Int,
    val subjectName: String,
    val medium: String,
    val academicSession: String = "2026–27",
    val officialSourceUrl: String,
    val lastVerifiedDate: String = "2026-12-01",
    val verificationStatus: CurriculumVerificationStatus = CurriculumVerificationStatus.VERIFIED,
    val changeNotes: String = "Aligned with latest official NCERT/State Board framework."
)

/**
 * Individual topic within a chapter.
 */
data class ChapterTopic(
    val id: String,
    val topicNum: Int,
    val title: String,
    val explanation: String,
    val example: String? = null,
    val keyTakeaway: String
)

/**
 * Multiple choice question with explanation.
 */
data class ChapterMcqQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

/**
 * Practice question with revealable model answer.
 */
data class ChapterPracticeQuestion(
    val id: String,
    val question: String,
    val modelAnswer: String,
    val questionType: String = "Short Answer", // "Short Answer", "Long Answer", "Conceptual"
    val marks: Int = 3
)

/**
 * Curated educational video recommendation.
 */
data class CuratedVideo(
    val id: String,
    val title: String,
    val channelName: String,
    val url: String,
    val language: String = "Hindi / English",
    val isCurated: Boolean = true,
    val board: String = "CBSE / NCERT",
    val classNum: Int = 10,
    val subject: String = "Science",
    val duration: String = "45 mins"
)

/**
 * Complete, rich chapter learning payload.
 */
data class EnhancedEducationChapter(
    val chapterNum: Int,
    val title: String,
    val regionalTitle: String = "",
    val overview: String,
    val learningObjectives: List<String> = emptyList(),
    val keyConcepts: List<String> = emptyList(),
    val topics: List<ChapterTopic> = emptyList(),
    val curatedVideos: List<CuratedVideo> = emptyList(),
    val studyNotes: List<String> = emptyList(),
    val definitions: Map<String, String> = emptyMap(),
    val formulas: List<String> = emptyList(),
    val mcqs: List<ChapterMcqQuestion> = emptyList(),
    val practiceQuestions: List<ChapterPracticeQuestion> = emptyList(),
    val examQuestions: List<String> = emptyList(),
    val officialTextbookUrl: String? = null
)

/**
 * Subject with its board-aligned chapters and verification metadata.
 */
data class EnhancedEducationSubject(
    val id: String,
    val boardId: String,
    val classNum: Int,
    val medium: String,
    val name: String,
    val regionalName: String = "",
    val curriculumMeta: CurriculumMetadata,
    val chapters: List<EnhancedEducationChapter>
)

/**
 * Digital Textbook in the Education Premium Library.
 */
data class DigitalBook(
    val id: String,
    val title: String,
    val board: String, // e.g. "NCERT", "CBSE", "PSEB", "ICSE"
    val publisher: String, // "National Council of Educational Research and Training (NCERT)"
    val classNum: Int,
    val subject: String,
    val language: String,
    val academicSession: String = "2026–27",
    val category: String = "Textbook", // "Textbook", "Exemplar Problems", "Lab Manual", "Revision Guide"
    val description: String,
    val pageCount: Int,
    val tableOfContents: List<String>,
    val samplePages: List<String> = emptyList(),
    val officialPdfUrl: String,
    val canDownload: Boolean = true
)

/**
 * Study Note Item for quick revision, formulas, and definitions.
 */
data class StudyNoteItem(
    val id: String,
    val title: String,
    val subject: String,
    val classNum: Int,
    val board: String,
    val summary: String,
    val keyDefinitions: List<Pair<String, String>>,
    val formulas: List<String>,
    val bulletPoints: List<String>,
    val diagramNotes: String? = null
)

/**
 * Examination Sample Paper / Previous Year Paper.
 */
data class ExamPaper(
    val id: String,
    val title: String,
    val board: String,
    val classNum: Int,
    val subject: String,
    val year: String = "2026 Sample Paper",
    val paperType: String = "Official Sample Paper", // "Official Sample Paper", "Previous Year Question Paper (PYQ)", "Model Blueprint"
    val durationMinutes: Int = 180,
    val totalMarks: Int = 80,
    val officialDownloadUrl: String,
    val keyInstructions: List<String> = emptyList()
)

/**
 * Practice Quiz session for Practice Zone.
 */
data class PracticeQuiz(
    val id: String,
    val title: String,
    val subject: String,
    val classNum: Int,
    val board: String,
    val difficulty: String = "Medium",
    val questions: List<ChapterMcqQuestion>
)

/**
 * Record of completed Quiz attempt for My Study dashboard.
 */
data class QuizAttemptResult(
    val quizId: String,
    val quizTitle: String,
    val score: Int,
    val total: Int,
    val percentage: Int,
    val dateString: String
)

/**
 * Saved resource category.
 */
enum class SavedResourceType(val label: String) {
    ALL("All"),
    BOOK("Books"),
    CHAPTER("Chapters"),
    VIDEO("Videos"),
    NOTE("Notes"),
    EXAM("Exam Papers")
}

/**
 * Saved item model.
 */
data class SavedResourceItem(
    val id: String,
    val type: SavedResourceType,
    val title: String,
    val subtitle: String,
    val meta: String,
    val actionUrl: String? = null
)
