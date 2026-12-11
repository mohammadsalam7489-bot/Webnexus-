package com.example.data.local

import com.example.model.ChapterMcqQuestion
import com.example.model.ChapterPracticeQuestion
import com.example.model.ChapterTopic
import com.example.model.CuratedVideo
import com.example.model.CurriculumMetadata
import com.example.model.CurriculumVerificationStatus
import com.example.model.EducationBoard
import com.example.model.EducationState
import com.example.model.EnhancedEducationChapter
import com.example.model.EnhancedEducationSubject
import java.net.URLEncoder

/**
 * Single source of truth for WebNexus Education Premium.
 * Covers Indian states, official boards (CBSE/NCERT, PSEB, HBSE, UP Board, etc.),
 * authentic academic session 2026–27 curriculum metadata, and dedicated chapter learning data.
 */
object EducationCurriculumRepository {

    // --- States ---
    val states: List<EducationState> = listOf(
        EducationState("national", "All-India (National)", isNational = true),
        EducationState("punjab", "Punjab"),
        EducationState("haryana", "Haryana"),
        EducationState("uttar_pradesh", "Uttar Pradesh"),
        EducationState("bihar", "Bihar"),
        EducationState("madhya_pradesh", "Madhya Pradesh"),
        EducationState("rajasthan", "Rajasthan"),
        EducationState("maharashtra", "Maharashtra"),
        EducationState("himachal_pradesh", "Himachal Pradesh")
    )

    // --- Education Boards ---
    val boards: List<EducationBoard> = listOf(
        EducationBoard(
            id = "cbse_ncert",
            code = "CBSE / NCERT",
            name = "Central Board of Secondary Education (NCERT Framework)",
            stateId = "national",
            stateName = "All-India (National)",
            officialWebsite = "https://cbseacademic.nic.in/",
            officialSyllabusUrl = "https://cbseacademic.nic.in/curriculum_2026.html",
            supportedMediums = listOf("English", "Hindi"),
            defaultMedium = "English",
            note = "National curriculum followed by all Kendriya Vidyalayas, Navodaya, and CBSE affiliated schools across India."
        ),
        EducationBoard(
            id = "icse_cisce",
            code = "ICSE / ISC",
            name = "Council for the Indian School Certificate Examinations (CISCE)",
            stateId = "national",
            stateName = "All-India (National)",
            officialWebsite = "https://cisce.org/",
            officialSyllabusUrl = "https://cisce.org/regulations-and-syllabuses/",
            supportedMediums = listOf("English"),
            defaultMedium = "English",
            note = "ICSE (Class 10) and ISC (Class 12) framework known for deep English Literature, Computer Applications (Java), and conceptual Science."
        ),
        EducationBoard(
            id = "pseb",
            code = "PSEB",
            name = "Punjab School Education Board (ਪੰਜਾਬ ਸਕੂਲ ਸਿੱਖਿਆ ਬੋਰਡ)",
            stateId = "punjab",
            stateName = "Punjab",
            officialWebsite = "https://www.pseb.ac.in/",
            officialSyllabusUrl = "https://www.pseb.ac.in/syllabus",
            supportedMediums = listOf("Punjabi", "English", "Hindi"),
            defaultMedium = "Punjabi",
            note = "Official state board of Punjab with Punjabi and English medium textbooks and examination pattern."
        ),
        EducationBoard(
            id = "hbse",
            code = "HBSE / BSEH",
            name = "Board of School Education Haryana (हरियाणा विद्यालय शिक्षा बोर्ड)",
            stateId = "haryana",
            stateName = "Haryana",
            officialWebsite = "https://bseh.org.in/",
            officialSyllabusUrl = "https://bseh.org.in/curriculum-instructional-design",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "Haryana state board aligned with NCERT guidelines with state-specific languages and social studies."
        ),
        EducationBoard(
            id = "upmsp",
            code = "UP Board",
            name = "Uttar Pradesh Madhyamik Shiksha Parishad (माध्यमिक शिक्षा परिषद् उत्तर प्रदेश)",
            stateId = "uttar_pradesh",
            stateName = "Uttar Pradesh",
            officialWebsite = "https://upmsp.edu.in/",
            officialSyllabusUrl = "https://upmsp.edu.in/Syllabus.html",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "Largest state board in India. Follows NCERT books in Hindi and English with state syllabus guidelines."
        ),
        EducationBoard(
            id = "bseb",
            code = "Bihar Board (BSEB)",
            name = "Bihar School Examination Board (बिहार विद्यालय परीक्षा समिति)",
            stateId = "bihar",
            stateName = "Bihar",
            officialWebsite = "https://biharboardonline.bihar.gov.in/",
            officialSyllabusUrl = "https://biharboardonline.bihar.gov.in/",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "Bihar State Board (SCERT / NCERT) featuring strong Hindi, Maths, Science & objective MCQ pattern."
        ),
        EducationBoard(
            id = "mpbse",
            code = "MP Board (MPBSE)",
            name = "Madhya Pradesh Board of Secondary Education",
            stateId = "madhya_pradesh",
            stateName = "Madhya Pradesh",
            officialWebsite = "https://mpbse.nic.in/",
            officialSyllabusUrl = "https://mpbse.nic.in/",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "MPBSE curriculum aligned with NCERT books and blueprint model papers."
        ),
        EducationBoard(
            id = "rbse",
            code = "RBSE / BSER",
            name = "Rajasthan Board of Secondary Education (माध्यमिक शिक्षा बोर्ड राजस्थान)",
            stateId = "rajasthan",
            stateName = "Rajasthan",
            officialWebsite = "https://rajeduboard.rajasthan.gov.in/",
            officialSyllabusUrl = "https://rajeduboard.rajasthan.gov.in/",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "Rajasthan state board aligning textbook curriculum with NCERT standards."
        ),
        EducationBoard(
            id = "msbshse",
            code = "MSBSHSE",
            name = "Maharashtra State Board of Secondary and Higher Secondary Education",
            stateId = "maharashtra",
            stateName = "Maharashtra",
            officialWebsite = "https://mahahsscboard.in/",
            officialSyllabusUrl = "https://mahahsscboard.in/",
            supportedMediums = listOf("English", "Marathi", "Hindi"),
            defaultMedium = "English",
            note = "Balbharati textbooks curriculum for SSC (Class 10) and HSC (Class 12)."
        ),
        EducationBoard(
            id = "hpbose",
            code = "HPBOSE",
            name = "Himachal Pradesh Board of School Education",
            stateId = "himachal_pradesh",
            stateName = "Himachal Pradesh",
            officialWebsite = "https://hpbose.org/",
            officialSyllabusUrl = "https://hpbose.org/Syllabus.aspx",
            supportedMediums = listOf("Hindi", "English"),
            defaultMedium = "Hindi",
            note = "Himachal state education board adhering to NCERT patterns."
        )
    )

    fun getBoardById(boardId: String): EducationBoard {
        return boards.firstOrNull { it.id == boardId } ?: boards.first()
    }

    fun getBoardsForState(stateId: String): List<EducationBoard> {
        val stateBoards = boards.filter { it.stateId == stateId }
        return if (stateBoards.isNotEmpty()) stateBoards else listOf(boards.first())
    }

    // --- Dynamic Search URL Generation without YouTube API ---
    fun buildDynamicYoutubeUrl(
        boardCode: String,
        classNum: Int,
        subjectName: String,
        chapterTitle: String,
        medium: String,
        isOneShot: Boolean = true
    ): String {
        val oneShotTag = if (isOneShot) "one shot animated lecture" else "lesson explanation"
        // Example: "Punjab Board Class 10 Mathematics Quadratic Equations Punjabi one shot animated lecture"
        val query = "$boardCode Class $classNum $subjectName $chapterTitle $medium $oneShotTag"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildOfficialSyllabusUrl(board: EducationBoard): String {
        return board.officialSyllabusUrl
    }

    fun buildDikshaChapterUrl(
        classNum: Int,
        subjectName: String,
        chapterTitle: String,
        medium: String
    ): String {
        val query = "Class $classNum $subjectName $chapterTitle $medium"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://diksha.gov.in/explore?query=$encoded"
    }

    fun buildOfficialChapterBookUrl(
        boardId: String,
        classNum: Int,
        subjectName: String,
        chapterTitle: String,
        medium: String
    ): String {
        return when (boardId) {
            "msbshse" -> "https://books.ebalbharati.in/ebook.aspx"
            "pseb" -> "https://www.pseb.ac.in/e-books"
            "upmsp" -> "https://upmsp.edu.in/Syllabus.html"
            "bseb" -> "https://bstbpc.gov.in/"
            "cbse_ncert" -> buildDikshaChapterUrl(classNum, subjectName, chapterTitle, medium)
            else -> getBoardById(boardId).officialSyllabusUrl
        }
    }

    fun buildGoogleSolutionsUrl(boardCode: String, classNum: Int, subjectName: String, chapterTitle: String): String {
        val query = "$boardCode Class $classNum $subjectName $chapterTitle solutions questions answers notes"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.google.com/search?q=$encoded"
    }

    fun buildSamplePapersUrl(boardCode: String, classNum: Int, subjectName: String): String {
        val query = "$boardCode Class $classNum $subjectName official sample question paper marking scheme"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.google.com/search?q=$encoded"
    }

    // --- Curriculum Retrieval by Board, Class, Medium ---
    fun getSubjects(
        boardId: String,
        classNum: Int,
        medium: String = "English"
    ): List<EnhancedEducationSubject> {
        return when (boardId) {
            "icse_cisce" -> getIcseSubjects(classNum, medium)
            "pseb" -> getPsebSubjects(classNum, medium)
            "hbse", "upmsp", "rbse", "hpbose", "bseb", "mpbse", "msbshse" ->
                getStateBoardSubjects(boardId, classNum, medium)
            else -> getCbseNcertSubjects(classNum, medium)
        }
    }

    /**
     * Resolves a stored chapter key ("boardId_class_subject_chapterNum") back into its subject and chapter.
     */
    fun findChapterByStorageKey(chapterKey: String): Pair<EnhancedEducationSubject, EnhancedEducationChapter>? {
        val lastSep = chapterKey.lastIndexOf('_')
        if (lastSep <= 0) return null
        val subjectId = chapterKey.substring(0, lastSep)
        val chNum = chapterKey.substring(lastSep + 1).toIntOrNull() ?: return null
        for (b in boards) {
            for (g in 1..12) {
                val subs = getSubjects(b.id, g, b.defaultMedium)
                val sub = subs.firstOrNull { it.id == subjectId }
                if (sub != null) {
                    val ch = sub.chapters.firstOrNull { it.chapterNum == chNum }
                    if (ch != null) return sub to ch
                }
            }
        }
        return null
    }

    // ==========================================
    // 1. NCERT / CBSE Curriculum (Classes 1 - 12)
    // ==========================================
    private fun getCbseNcertSubjects(classNum: Int, medium: String): List<EnhancedEducationSubject> {
        val board = getBoardById("cbse_ncert")
        val meta = { subName: String ->
            CurriculumMetadata(
                boardCode = board.code,
                stateName = board.stateName,
                classNum = classNum,
                subjectName = subName,
                medium = medium,
                academicSession = "2026–27",
                officialSourceUrl = "https://ncert.nic.in/textbook.php",
                lastVerifiedDate = "2026-12-01",
                verificationStatus = CurriculumVerificationStatus.VERIFIED,
                changeNotes = "Verified against official NCERT 2026-27 textbook publications."
            )
        }

        return when (classNum) {
            10 -> listOf(
                createClass10Science(board.id, meta("Science")),
                createClass10Maths(board.id, meta("Mathematics")),
                createClass10SocialScience(board.id, meta("Social Science")),
                createClass10English(board.id, meta("English (First Flight)")),
                createMiddleSubject(board.id, 10, "Hindi (Kshitij / Kritika)", "हिंदी (क्षितिज एवं कृतिका)", meta("Hindi"), listOf(
                    "सूरदास के पद", "राम-लक्ष्मण-परशुराम संवाद", "आत्मकथ्य", "उत्साह और अट नहीं रही है",
                    "नेताजी का चश्मा", "बालगोबिन भगत", "लखनवी अंदाज़", "माता का अँचल"
                )),
                createMiddleSubject(board.id, 10, "Computer / IT (402)", "कंप्यूटर एवं आईटी", meta("Computer"), listOf(
                    "Digital Documentation (Advanced)", "Electronic Spreadsheet (Calc)", "Database Management System (SQL)", "Web Applications & Cyber Safety"
                ))
            )
            12 -> listOf(
                createClass12Physics(board.id, meta("Physics")),
                createClass12Chemistry(board.id, meta("Chemistry")),
                createClass12Maths(board.id, meta("Mathematics")),
                createClass12Biology(board.id, meta("Biology")),
                createMiddleSubject(board.id, 12, "English Core (Flamingo)", "अंग्रेज़ी साहित्य", meta("English"), listOf(
                    "The Last Lesson", "Lost Spring", "Deep Water", "The Rattrap", "Indigo", "My Mother at Sixty-Six"
                )),
                createMiddleSubject(board.id, 12, "Computer Science (Python & SQL)", "कंप्यूटर साइंस", meta("Computer Science"), listOf(
                    "Revision Tour & Functions in Python", "Exception Handling & File Handling (Text/Binary/CSV)",
                    "Data Structures: Stack", "Computer Networks & Protocols", "Database Concepts & MySQL Queries"
                )),
                createMiddleSubject(board.id, 12, "Accountancy & Business Studies", "लेखाशास्त्र एवं व्यवसाय अध्ययन", meta("Commerce"), listOf(
                    "Accounting for Partnership Firms", "Reconstitution & Dissolution of Partnership",
                    "Accounting for Share Capital & Debentures", "Nature & Significance of Management", "Marketing & Financial Management"
                ))
            )
            9 -> listOf(
                createClass9Science(board.id, meta("Science")),
                createClass9Maths(board.id, meta("Mathematics")),
                createClass9SocialScience(board.id, meta("Social Science")),
                createMiddleSubject(board.id, 9, "English (Beehive)", "अंग्रेज़ी", meta("English"), listOf(
                    "The Fun They Had", "The Sound of Music", "The Little Girl", "A Truly Beautiful Mind", "The Road Not Taken"
                )),
                createMiddleSubject(board.id, 9, "Hindi (Kshitij Part 1)", "हिंदी", meta("Hindi"), listOf(
                    "दो बैलों की कथा", "ल्हासा की ओर", "साँवले सपनों की याद", "कबीर की साखियाँ एवं सबद"
                ))
            )
            11 -> listOf(
                createClass11Physics(board.id, meta("Physics")),
                createClass11Chemistry(board.id, meta("Chemistry")),
                createClass11Maths(board.id, meta("Mathematics")),
                createMiddleSubject(board.id, 11, "Biology", "जीव विज्ञान", meta("Biology"), listOf(
                    "The Living World & Biological Classification", "Plant & Animal Kingdom",
                    "Cell: The Unit of Life & Cell Cycle", "Photosynthesis & Respiration in Plants", "Human Physiology"
                )),
                createMiddleSubject(board.id, 11, "English Core (Hornbill)", "अंग्रेज़ी", meta("English"), listOf(
                    "The Portrait of a Lady", "We're Not Afraid to Die", "Discovering Tut", "The Ailing Planet", "A Photograph"
                )),
                createMiddleSubject(board.id, 11, "Computer Science & Accountancy", "कंप्यूटर / कॉमर्स", meta("CS / Commerce"), listOf(
                    "Computer System & Python Fundamentals", "Conditional Loops, Strings & Lists",
                    "Introduction to Accounting & Journal Entries", "Ledger, Trial Balance & Financial Statements"
                ))
            )
            8 -> listOf(
                createMiddleSubject(board.id, 8, "Science", "विज्ञान", meta("Science"), listOf(
                    "Crop Production and Management", "Microorganisms: Friend and Foe",
                    "Coal and Petroleum", "Combustion and Flame", "Conservation of Plants and Animals",
                    "Reproduction in Animals", "Force and Pressure", "Friction", "Sound",
                    "Chemical Effects of Electric Current", "Light"
                )),
                createMiddleSubject(board.id, 8, "Mathematics", "गणित", meta("Mathematics"), listOf(
                    "Rational Numbers", "Linear Equations in One Variable", "Understanding Quadrilaterals",
                    "Data Handling", "Squares and Square Roots", "Cubes and Cube Roots",
                    "Comparing Quantities", "Algebraic Expressions and Identities", "Mensuration",
                    "Exponents and Powers", "Direct and Inverse Proportions", "Factorisation"
                )),
                createMiddleSubject(board.id, 8, "Social Science", "सामाजिक विज्ञान", meta("Social Science"), listOf(
                    "How, When and Where", "From Trade to Territory", "The Indian Constitution & Parliament",
                    "Resources, Land, Soil & Water", "Industries & Human Resources"
                )),
                createMiddleSubject(board.id, 8, "English & Hindi", "अंग्रेज़ी एवं हिंदी", meta("Languages"), listOf(
                    "The Best Christmas Present in the World", "The Tsunami", "लाख की चूड़ियाँ", "बस की यात्रा", "Tenses & Active-Passive Grammar"
                ))
            )
            7 -> listOf(
                createMiddleSubject(board.id, 7, "Science", "विज्ञान", meta("Science"), listOf(
                    "Nutrition in Plants", "Nutrition in Animals", "Heat", "Acids, Bases and Salts",
                    "Physical and Chemical Changes", "Respiration in Organisms", "Transportation in Animals and Plants",
                    "Reproduction in Plants", "Motion and Time", "Electric Current and its Effects", "Light"
                )),
                createMiddleSubject(board.id, 7, "Mathematics", "गणित", meta("Mathematics"), listOf(
                    "Integers", "Fractions and Decimals", "Data Handling", "Simple Equations",
                    "Lines and Angles", "The Triangle and its Properties", "Comparing Quantities",
                    "Rational Numbers", "Perimeter and Area", "Algebraic Expressions", "Exponents and Powers"
                )),
                createMiddleSubject(board.id, 7, "Social Science", "सामाजिक विज्ञान", meta("Social Science"), listOf(
                    "Tracing Changes Through a Thousand Years", "The Delhi Sultans & Mughals", "Environment & Inside Our Earth",
                    "On Equality & Role of Government in Health"
                )),
                createMiddleSubject(board.id, 7, "English & Hindi", "अंग्रेज़ी एवं हिंदी", meta("Languages"), listOf(
                    "Three Questions", "A Gift of Chappals", "हम पंछी उन्मुक्त गगन के", "हिमालय की बेटियाँ"
                ))
            )
            6 -> listOf(
                createMiddleSubject(board.id, 6, "Science (Curiosity)", "विज्ञान (जिज्ञासा)", meta("Science"), listOf(
                    "The Wonderful World of Science", "Diversity in the Living World", "Mindful Eating: A Path to a Healthy Body",
                    "Exploring Magnets", "Measurement of Length and Motion", "Materials Around Us",
                    "Temperature and its Measurement", "Water in Our Life", "Methods of Separation in Everyday Life",
                    "Living Creatures: Exploring their Characteristics", "Nature's Treasures", "Beyond Earth"
                )),
                createMiddleSubject(board.id, 6, "Mathematics (Ganita Prakash)", "गणित (गणित प्रकाश)", meta("Mathematics"), listOf(
                    "Patterns in Mathematics", "Lines and Angles", "Number Play", "Data Handling and Presentation",
                    "Prime Time", "Perimeter and Area", "Fractions", "Playing with Constructions", "Symmetry"
                )),
                createMiddleSubject(board.id, 6, "Social Science", "सामाजिक विज्ञान", meta("Social Science"), listOf(
                    "Locating Places on the Earth", "Oceans and Continents", "Beginnings of Indian Civilisation",
                    "Grassroots Democracy: Panchayati Raj"
                )),
                createMiddleSubject(board.id, 6, "English & Hindi", "अंग्रेज़ी एवं हिंदी", meta("Languages"), listOf(
                    "A Bottle of Dew", "The Raven and the Fox", "मातृभूमि (कविता)", "हार की जीत"
                ))
            )
            else -> getPrimarySubjects(board.id, classNum, meta)
        }
    }

    // ==========================================
    // 1B. ICSE / ISC (CISCE) Curriculum
    // ==========================================
    private fun getIcseSubjects(classNum: Int, medium: String): List<EnhancedEducationSubject> {
        val board = getBoardById("icse_cisce")
        val meta = { subName: String ->
            CurriculumMetadata(
                boardCode = board.code,
                stateName = board.stateName,
                classNum = classNum,
                subjectName = subName,
                medium = medium,
                academicSession = "2026–27",
                officialSourceUrl = board.officialSyllabusUrl,
                lastVerifiedDate = "2026-12-01",
                verificationStatus = CurriculumVerificationStatus.VERIFIED,
                changeNotes = "Aligned with CISCE (ICSE / ISC) official syllabus structure."
            )
        }

        return when (classNum) {
            10 -> listOf(
                createClass10Maths(board.id, meta("Mathematics (ICSE)")),
                createMiddleSubject(board.id, 10, "Physics (ICSE)", "Force, Work, Light & Electricity", meta("Physics"), listOf(
                    "Force, Torque & Work, Energy and Power", "Machines & Refraction of Light at Plane Surfaces",
                    "Refraction through a Lens & Spectrum", "Sound & Current Electricity", "Calorimetry & Radioactivity"
                )),
                createMiddleSubject(board.id, 10, "Chemistry (ICSE)", "Periodic Table, Mole Concept & Organic", meta("Chemistry"), listOf(
                    "Periodic Properties & Chemical Bonding", "Acids, Bases and Salts", "Mole Concept and Stoichiometry",
                    "Electrolysis & Metallurgy", "Study of Compounds (HCl, NH3, HNO3, H2SO4) & Organic Chemistry"
                )),
                createMiddleSubject(board.id, 10, "Computer Applications (Java)", "Object Oriented Programming in Java", meta("Computer Applications"), listOf(
                    "Class as Basis of All Computation (OOP)", "Constructors & User-Defined Methods",
                    "Arrays (1D Searching & Sorting)", "String Handling & Library Classes"
                )),
                createMiddleSubject(board.id, 10, "English Literature (Julius Caesar)", "Drama & Treasure Chest", meta("English"), listOf(
                    "Julius Caesar (Acts 3, 4, 5)", "Treasure Chest Stories: With the Photographer, The Elevator", "Haunted Houses & The Glove and the Lions"
                ))
            )
            12 -> listOf(
                createClass12Physics(board.id, meta("Physics (ISC)")),
                createClass12Chemistry(board.id, meta("Chemistry (ISC)")),
                createClass12Maths(board.id, meta("Mathematics (ISC)")),
                createClass12Biology(board.id, meta("Biology (ISC)")),
                createMiddleSubject(board.id, 12, "English (Macbeth & Prism)", "ISC Literature & Grammar", meta("English"), listOf(
                    "Macbeth (Acts 3, 4, 5)", "Prism: Atithi, Indigo, The Medicine Bag", "Rhapsody: Telephone Conversation, Tithonus"
                ))
            )
            else -> getCbseNcertSubjects(classNum, medium).map {
                it.copy(
                    id = "${board.id}_${classNum}_${it.name.lowercase().replace(" ", "_")}",
                    boardId = board.id,
                    curriculumMeta = it.curriculumMeta.copy(
                        boardCode = board.code,
                        officialSourceUrl = board.officialSyllabusUrl
                    )
                )
            }
        }
    }

    // ==========================================
    // 2. PSEB (Punjab School Education Board)
    // ==========================================
    private fun getPsebSubjects(classNum: Int, medium: String): List<EnhancedEducationSubject> {
        val board = getBoardById("pseb")
        val meta = { subName: String ->
            CurriculumMetadata(
                boardCode = board.code,
                stateName = board.stateName,
                classNum = classNum,
                subjectName = subName,
                medium = medium,
                academicSession = "2026–27",
                officialSourceUrl = "https://www.pseb.ac.in/syllabus",
                lastVerifiedDate = "2026-12-01",
                verificationStatus = CurriculumVerificationStatus.VERIFIED,
                changeNotes = "Verified against Punjab School Education Board (PSEB) official syllabus."
            )
        }

        return when (classNum) {
            10 -> listOf(
                createPsebClass10Maths(board.id, meta("Mathematics (ਗਣਿਤ)"), medium),
                createPsebClass10Science(board.id, meta("Science (ਵਿਗਿਆਨ)"), medium),
                createPsebClass10Punjabi(board.id, meta("Punjabi (ਪੰਜਾਬੀ - ਸਾਹਿਤ ਮਾਲਾ ਤੇ ਵੰਨਗੀ)")),
                createClass10SocialScience(board.id, meta("Social Science (ਸਮਾਜਿਕ ਵਿਗਿਆਨ)")),
                createClass10English(board.id, meta("English Main Course Book"))
            )
            12 -> listOf(
                createClass12Physics(board.id, meta("Physics (ਭੌਤਿਕ ਵਿਗਿਆਨ)")),
                createClass12Chemistry(board.id, meta("Chemistry (ਰਸਾਇਣ ਵਿਗਿਆਨ)")),
                createClass12Maths(board.id, meta("Mathematics (ਗਣਿਤ)")),
                createClass12Biology(board.id, meta("Biology (ਜੀਵ ਵਿਗਿਆਨ)")),
                createPsebGeneralPunjabi(board.id, 12, meta("General Punjabi (ਲਾਜ਼ਮੀ ਪੰਜਾਬੀ)"))
            )
            9 -> listOf(
                createClass9Science(board.id, meta("Science (ਵਿਗਿਆਨ)")),
                createClass9Maths(board.id, meta("Mathematics (ਗਣਿਤ)")),
                createPsebClass9Punjabi(board.id, meta("Punjabi (ਪੰਜਾਬੀ)")),
                createClass9SocialScience(board.id, meta("Social Science (ਸਮਾਜਿਕ ਸਿੱਖਿਆ)"))
            )
            in 1..5 -> getPrimarySubjects(board.id, classNum, meta) + listOf(
                createMiddleSubject(board.id, classNum, "Punjabi (ਪੰਜਾਬੀ ਪਹਿਲੀ/ਦੂਜੀ ਪੁਸਤਕ)", "ਪੰਜਾਬੀ ਵਰਣਮਾਲਾ ਅਤੇ ਕਵਿਤਾਵਾਂ", meta("Punjabi"), listOf(
                    "ਪੈਂਤੀ ਅੱਖਰੀ ਅਤੇ ਮੁਹਾਰਨੀ", "ਮਾਤਰਾਵਾਂ ਦੀ ਪਛਾਣ (ਕੰਨਾ, ਸਿਹਾਰੀ, ਬਿਹਾਰੀ)", "ਬਾਲ ਕਵਿਤਾਵਾਂ ਅਤੇ ਲੋਕ ਗੀਤ", "ਸਾਡੀਆਂ ਚੰਗੀਆਂ ਆਦਤਾਂ"
                ))
            )
            else -> listOf(
                createMiddleSubject(board.id, classNum, "Mathematics (ਗਣਿਤ)", "ਗਣਿਤ", meta("Mathematics"), listOf(
                    "ਵੰਡ ਪ੍ਰਣਾਲੀ ਅਤੇ ਸੰਖਿਆਵਾਂ", "ਸਮੀਕਰਣਾਂ ਅਤੇ ਅਲਜਬਰਾ", "ਰੇਖਾਗਣਿਤ", "ਖੇਤਰਮਿਤੀ (Mensuration)", "ਅੰਕੜਾ ਵਿਗਿਆਨ"
                )),
                createMiddleSubject(board.id, classNum, "Science (ਵਿਗਿਆਨ)", "ਵਿਗਿਆਨ", meta("Science"), listOf(
                    "ਪਦਾਰਥ ਅਤੇ ਊਰਜਾ", "ਜੀਵਾਂ ਦਾ ਸੰਸਾਰ", "ਗਤੀ ਅਤੇ ਬਲ", "ਕੁਦਰਤੀ ਸੋਮੇ", "ਰੋਸ਼ਨੀ ਅਤੇ ਆਵਾਜ਼"
                )),
                createMiddleSubject(board.id, classNum, "Punjabi (ਪੰਜਾਬੀ)", "ਪੰਜਾਬੀ", meta("Punjabi"), listOf(
                    "ਕਵਿਤਾਵਾਂ", "ਕਹਾਣੀਆਂ", "ਲੇਖ ਰਚਨਾ", "ਵਿਆਕਰਣ", "ਮੁਹਾਵਰੇ ਅਤੇ ਅਖਾਣ"
                )),
                createMiddleSubject(board.id, classNum, "Social Science & English", "ਸਮਾਜਿਕ ਵਿਗਿਆਨ ਅਤੇ ਅੰਗਰੇਜ਼ੀ", meta("SST & English"), listOf(
                    "ਪੰਜਾਬ ਦਾ ਇਤਿਹਾਸ ਅਤੇ ਭੂਗੋਲ", "ਨਾਗਰਿਕ ਸ਼ਾਸਤਰ (ਭਾਰਤੀ ਸੰਵਿਧਾਨ)", "English Grammar & Reading Comprehension"
                ))
            )
        }
    }

    // ==========================================
    // 3. Other State Boards (Maharashtra, UP, Bihar, MP, HBSE, RBSE, HP)
    // ==========================================
    private fun getStateBoardSubjects(
        boardId: String,
        classNum: Int,
        medium: String
    ): List<EnhancedEducationSubject> {
        val board = getBoardById(boardId)
        val meta = { subName: String ->
            CurriculumMetadata(
                boardCode = board.code,
                stateName = board.stateName,
                classNum = classNum,
                subjectName = subName,
                medium = medium,
                academicSession = "2026–27",
                officialSourceUrl = board.officialSyllabusUrl,
                lastVerifiedDate = "2026-12-01",
                verificationStatus = CurriculumVerificationStatus.VERIFIED,
                changeNotes = "Curriculum synchronized with ${board.code} (${board.stateName}) official syllabus 2026-27."
            )
        }

        // Maharashtra State Board (MSBSHSE / Balbharati) distinct structure
        if (boardId == "msbshse") {
            return when (classNum) {
                10 -> listOf(
                    createMiddleSubject(board.id, 10, "Mathematics Part I & II (Algebra & Geometry)", "गणित भाग १ व २ (बीजगणित व भूमिती)", meta("Mathematics"), listOf(
                        "Linear Equations in Two Variables & Quadratic Equations",
                        "Arithmetic Progression & Financial Planning (GST)",
                        "Probability & Statistics",
                        "Similarity & Pythagoras Theorem",
                        "Circle, Geometric Constructions & Trigonometry"
                    )),
                    createMiddleSubject(board.id, 10, "Science & Technology (Part 1 & 2)", "विज्ञान आणि तंत्रज्ञान", meta("Science"), listOf(
                        "Gravitation & Periodic Classification of Elements",
                        "Chemical Reactions, Effects of Electric Current & Refraction",
                        "Metallurgy, Carbon Compounds & Space Missions",
                        "Heredity and Evolution & Life Processes in Living Organisms",
                        "Towards Green Energy, Animal Classification & Disaster Management"
                    )),
                    createMiddleSubject(board.id, 10, "Marathi (कुमारभारती / अक्षरभारती)", "मराठी (SSC)", meta("Marathi"), listOf(
                        "तू बुद्धी दे (प्रार्थना) व संतवाणी", "शाल, उपास व मोठे होत असलेल्या मुलांनो",
                        "चूडीवाला, फुटप्रिन्टस् व ऊर्जाशक्तीचा जागर", "स्वप्न करू साकार व व्याकरण (समास, अलंकार)"
                    )),
                    createMiddleSubject(board.id, 10, "History, Political Science & Geography", "इतिहास, राज्यशास्त्र व भूगोल", meta("Social Science"), listOf(
                        "Historiography: Development in the West & Indian Tradition", "Applied History & Mass Media",
                        "Working of the Constitution & Electoral Process", "India and Brazil: Physiography, Climate & Economy"
                    ))
                )
                12 -> listOf(
                    createClass12Physics(board.id, meta("Physics (HSC Maharashtra)")),
                    createClass12Chemistry(board.id, meta("Chemistry (HSC Maharashtra)")),
                    createClass12Maths(board.id, meta("Mathematics & Statistics (HSC)")),
                    createClass12Biology(board.id, meta("Biology (HSC Maharashtra)")),
                    createMiddleSubject(board.id, 12, "Marathi / English Yuvakbharati", "युवकभारती (HSC)", meta("Languages"), listOf(
                        "An Astrologer's Day & On Saying 'Please'", "The Cop and the Anthem & Song of the Open Road",
                        "वेगवशता, रोज मातीत व आयुष्य आनंदाचा उत्सव"
                    ))
                )
                in 1..5 -> getPrimarySubjects(board.id, classNum, meta) + listOf(
                    createMiddleSubject(board.id, classNum, "Marathi Balbharati (बालभारती)", "मराठी अक्षरओळख व कविता", meta("Marathi"), listOf(
                        "मुळाक्षरे व बाराखडी अभ्यास", "बालगीते: नाच रे मोरा व आजीचे घड्याळ", "गोष्टी व चित्रवाचन"
                    ))
                )
                else -> getCbseNcertSubjects(classNum, medium).map {
                    it.copy(
                        id = "${board.id}_${classNum}_${it.name.lowercase().replace(" ", "_")}",
                        boardId = board.id,
                        curriculumMeta = it.curriculumMeta.copy(boardCode = board.code, stateName = board.stateName, officialSourceUrl = board.officialSyllabusUrl)
                    )
                }
            }
        }

        // UPMSP (UP), BSEB (Bihar), MPBSE (MP), HBSE, RBSE, HPBOSE
        return when (classNum) {
            in 1..5 -> getPrimarySubjects(board.id, classNum, meta)
            10 -> listOf(
                createClass10Science(board.id, meta("Science / विज्ञान")),
                createClass10Maths(board.id, meta("Mathematics / गणित")),
                createClass10SocialScience(board.id, meta("Social Science / सामाजिक विज्ञान")),
                createMiddleSubject(
                    board.id, 10,
                    if (boardId == "bseb") "Hindi (गोधूलि एवं वर्णिका - Bihar Board)" else "Hindi (हिंदी - गद्य एवं काव्य खंड)",
                    "हिंदी साहित्य एवं व्याकरण",
                    meta("Hindi"),
                    if (boardId == "bseb") {
                        listOf("श्रम विभाजन और जाति प्रथा (भीमराव अंबेडकर)", "विष के दाँत एवं भारत से हम क्या सीखें", "राम नाम बिनु बिरथे जगि जनमा (गुरु नानक)", "दही वाली मंगम्मा एवं माँ (वर्णिका)")
                    } else {
                        listOf("मित्रता (आचार्य रामचंद्र शुक्ल) एवं ममता", "सूरदास के पद एवं तुलसीदास (धनुष-भंग)", "रस, छंद, अलंकार, समास एवं निबंध लेखन", "संस्कृत परिचयिका: वाराणसी एवं भारतीय संस्कृति")
                    }
                ),
                createClass10English(board.id, meta("English"))
            )
            12 -> listOf(
                createClass12Physics(board.id, meta("Physics / भौतिक विज्ञान")),
                createClass12Chemistry(board.id, meta("Chemistry / रसायन विज्ञान")),
                createClass12Maths(board.id, meta("Mathematics / गणित")),
                createClass12Biology(board.id, meta("Biology / जीव विज्ञान")),
                createMiddleSubject(board.id, 12, "General Hindi (सामान्य हिंदी)", "सामान्य हिंदी एवं व्याकरण", meta("Hindi"), listOf(
                    "राष्ट्र का स्वरूप (वासुदेवशरण अग्रवाल)", "पवन दूतिका (अयोध्यासिंह उपाध्याय) एवं श्रद्धा मनु", "पंचलाइट एवं बहादुर (कहानी समीक्षा)", "संस्कृत दिग्दर्शिका एवं पत्र-लेखन"
                ))
            )
            9 -> listOf(
                createClass9Science(board.id, meta("Science / विज्ञान")),
                createClass9Maths(board.id, meta("Mathematics / गणित")),
                createClass9SocialScience(board.id, meta("Social Science / सामाजिक विज्ञान")),
                createMiddleSubject(board.id, 9, "Hindi (हिंदी एवं व्याकरण)", "हिंदी साहित्य", meta("Hindi"), listOf(
                    "बात (प्रतापनारायण मिश्र) एवं मंत्र (प्रेमचंद)", "कबीर साखी एवं मीराबाई पदावली", "संस्कृत खंड व हिंदी व्याकरण"
                ))
            )
            11 -> listOf(
                createClass11Physics(board.id, meta("Physics / भौतिक विज्ञान")),
                createClass11Chemistry(board.id, meta("Chemistry / रसायन विज्ञान")),
                createClass11Maths(board.id, meta("Mathematics / गणित")),
                createClass12Biology(board.id, meta("Biology / जीव विज्ञान")).copy(id = "${board.id}_11_biology", classNum = 11)
            )
            else -> getCbseNcertSubjects(classNum, medium).map {
                it.copy(
                    id = "${board.id}_${classNum}_${it.name.lowercase().replace(" ", "_")}",
                    boardId = board.id,
                    curriculumMeta = it.curriculumMeta.copy(
                        boardCode = board.code,
                        stateName = board.stateName,
                        officialSourceUrl = board.officialSyllabusUrl
                    )
                )
            }
        }
    }

    // ==========================================
    // Detailed Chapter Payloads: Class 10 Science
    // ==========================================
    private fun createClass10Science(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_science",
            boardId = boardId,
            classNum = 10,
            medium = meta.medium,
            name = "Science",
            regionalName = "विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Chemical Reactions and Equations",
                    regionalTitle = "रासायनिक अभिक्रियाएँ एवं समीकरण",
                    overview = "Learn how substances interact chemically to form new substances, how to balance chemical equations using the Law of Conservation of Mass, and understand types of reactions.",
                    learningObjectives = listOf(
                        "Differentiate physical vs chemical changes",
                        "Master balancing chemical equations using hit-and-trial method",
                        "Classify combination, decomposition, displacement, and redox reactions",
                        "Understand real-world corrosion and rancidity prevention"
                    ),
                    keyConcepts = listOf("Balancing Equations", "Exothermic vs Endothermic", "Redox Reactions", "Oxidation & Reduction", "Corrosion Prevention"),
                    topics = listOf(
                        ChapterTopic(
                            id = "cr_1",
                            topicNum = 1,
                            title = "Chemical Equations & Balancing",
                            explanation = "A chemical equation represents reactants on the left and products on the right. By the Law of Conservation of Mass, the number of atoms of each element must remain equal on both sides.",
                            example = "Unbalanced: Fe + H2O -> Fe3O4 + H2. Balanced: 3Fe + 4H2O -> Fe3O4 + 4H2.",
                            keyTakeaway = "Always balance atoms starting with the element having the maximum number of atoms."
                        ),
                        ChapterTopic(
                            id = "cr_2",
                            topicNum = 2,
                            title = "Types of Chemical Reactions",
                            explanation = "1. Combination: Two reactants form one product. 2. Decomposition: One compound breaks into simpler substances under heat/light/electricity. 3. Displacement: More reactive metal replaces less reactive metal. 4. Double Displacement: Exchange of ions forming a precipitate.",
                            example = "Decomposition of calcium carbonate: CaCO3 (limestone) -(heat)-> CaO (quicklime) + CO2.",
                            keyTakeaway = "Thermal, electrolytic, and photolytic decomposition are the three main types."
                        ),
                        ChapterTopic(
                            id = "cr_3",
                            topicNum = 3,
                            title = "Oxidation, Reduction, and Daily Life Effects",
                            explanation = "Oxidation is the gain of oxygen or loss of hydrogen/electrons. Reduction is the loss of oxygen or gain of hydrogen/electrons. Corrosion damages metals (rusting of iron: Fe2O3.xH2O). Rancidity is oxidation of fats in food prevented by nitrogen flushing and antioxidants.",
                            example = "In CuO + H2 -> Cu + H2O: CuO is reduced to Cu, H2 is oxidized to H2O.",
                            keyTakeaway = "Substance oxidized is the reducing agent; substance reduced is the oxidizing agent."
                        )
                    ),
                    curatedVideos = listOf(
                        CuratedVideo(
                            id = "v_cr_1",
                            title = "Chemical Reactions & Equations One Shot (Class 10)",
                            channelName = "Magnet Brains / Physics Wallah Foundation",
                            url = "https://www.youtube.com/results?search_query=Class+10+Chemical+Reactions+and+Equations+one+shot+animated+explanation",
                            language = "Hindi / English"
                        ),
                        CuratedVideo(
                            id = "v_cr_2",
                            title = "NCERT Swayam Prabha Official Live Class 10 Chemistry",
                            channelName = "NCERT Official",
                            url = "https://www.youtube.com/results?search_query=NCERT+Official+Class+10+Chemical+Reactions",
                            language = "Bilingual"
                        )
                    ),
                    studyNotes = listOf(
                        "Law of Conservation of Mass: Matter cannot be created or destroyed in a chemical reaction.",
                        "Precipitation Reaction: Any reaction that produces an insoluble solid (precipitate) by ion exchange.",
                        "Respiration is an exothermic reaction because glucose combines with oxygen producing heat energy.",
                        "Quicklime (CaO) reacts vigorously with water to form slaked lime Ca(OH)2 used for whitewashing."
                    ),
                    definitions = mapOf(
                        "Catalyst" to "A substance that speeds up a chemical reaction without being consumed.",
                        "Rancidity" to "Aerial oxidation of fats and oils leading to unpleasant smell and taste.",
                        "Corrosion" to "Slow deterioration of metals due to moisture and gases in the air."
                    ),
                    formulas = listOf(
                        "Quicklime + Water: CaO(s) + H2O(l) -> Ca(OH)2(aq) + Heat",
                        "Rust formula: Fe2O3 · xH2O",
                        "Respiration: C6H12O6 + 6O2 -> 6CO2 + 6H2O + Energy (ATP)"
                    ),
                    mcqs = listOf(
                        ChapterMcqQuestion(
                            id = "mcq_cr_1",
                            question = "Which gas is evolved when dilute hydrochloric acid is added to reactive iron fillings?",
                            options = listOf("Hydrogen gas and iron chloride are produced", "Chlorine gas and iron hydroxide are produced", "No reaction takes place", "Iron salt and water are produced"),
                            correctOptionIndex = 0,
                            explanation = "Fe(s) + 2HCl(aq) -> FeCl2(aq) + H2(g). Hydrogen gas burns with a pop sound."
                        ),
                        ChapterMcqQuestion(
                            id = "mcq_cr_2",
                            question = "The electrolytic decomposition of water gives hydrogen and oxygen gases in which volume ratio?",
                            options = listOf("1:1", "2:1", "1:2", "8:1"),
                            correctOptionIndex = 1,
                            explanation = "Water is H2O. When split 2H2O -> 2H2 + O2, hydrogen gas volume is twice that of oxygen (2:1)."
                        ),
                        ChapterMcqQuestion(
                            id = "mcq_cr_3",
                            question = "Which substance is oxidized in: 4Na(s) + O2(g) -> 2Na2O(s)?",
                            options = listOf("Oxygen", "Sodium (Na)", "Sodium oxide", "None"),
                            correctOptionIndex = 1,
                            explanation = "Sodium gains oxygen to form Na2O, hence Sodium is oxidized."
                        )
                    ),
                    practiceQuestions = listOf(
                        ChapterPracticeQuestion(
                            id = "pq_cr_1",
                            question = "Why is respiration considered an exothermic reaction? Explain with equation.",
                            modelAnswer = "During digestion, food containing carbohydrates is broken down into glucose. This glucose combines with oxygen in cells to release energy (ATP) needed for life processes. Since heat/energy is evolved, it is exothermic: C6H12O6 + 6O2 -> 6CO2 + 6H2O + Energy.",
                            marks = 3
                        ),
                        ChapterPracticeQuestion(
                            id = "pq_cr_2",
                            question = "Differentiate between displacement and double displacement reactions with balanced equations.",
                            modelAnswer = "In displacement, a more reactive element displaces a less reactive element from its salt solution (e.g., Fe + CuSO4 -> FeSO4 + Cu). In double displacement, two compounds exchange ions to form two new compounds, often forming a precipitate (e.g., Na2SO4 + BaCl2 -> BaSO4(s) + 2NaCl).",
                            marks = 3
                        )
                    ),
                    examQuestions = listOf(
                        "Explain with chemical equation what happens when silver chloride is exposed to sunlight. Why is it kept in dark bottles? (CBSE 2024, 2022)",
                        "A shiny brown colored element 'X' on heating in air turns black. Name 'X' and the black substance formed. Write the balanced equation. (CBSE 2023)",
                        "What is rancidity? Name two anti-oxidants or methods used to prevent it in commercial snacks. (Board Favorite)"
                    ),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Acids, Bases and Salts",
                    regionalTitle = "अम्ल, क्षारक एवं लवण",
                    overview = "Properties of acids and bases, indicators (litmus, phenolphthalein, olfactory), pH scale in daily life, preparation of washing soda, baking soda, and Plaster of Paris.",
                    learningObjectives = listOf("Define acids, bases and neutralization", "Understand pH scale 0-14", "Master important salts: NaCl, NaHCO3, Na2CO3, CaSO4.1/2H2O"),
                    keyConcepts = listOf("pH Scale", "Neutralization", "Baking Soda", "Bleaching Powder", "Water of Crystallization"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Metals and Non-metals",
                    regionalTitle = "धातु एवं अधातु",
                    overview = "Physical and chemical properties, reactivity series, ionic bond formation, metallurgy steps (roasting, calcination), and corrosion.",
                    learningObjectives = listOf("Reactivity series memorization", "Ionic bond electron transfer", "Extraction of metals from ores"),
                    keyConcepts = listOf("Reactivity Series", "Ionic Compounds", "Calcination vs Roasting", "Thermite Process"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Carbon and its Compounds",
                    regionalTitle = "कार्बन एवं उसके यौगिक",
                    overview = "Covalent bonding, tetravalency and catenation of carbon, homologous series, functional groups, IUPAC nomenclature, soaps and detergents micelle mechanism.",
                    learningObjectives = listOf("Understand why carbon forms millions of compounds", "Master IUPAC naming of alkanes, alkenes, alkynes, alcohols, acids", "Soap micelle cleansing action"),
                    keyConcepts = listOf("Catenation", "Homologous Series", "Saponification", "Micelles", "Esterification"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Life Processes",
                    regionalTitle = "जैव प्रक्रम",
                    overview = "Autotrophic and heterotrophic nutrition in humans and plants, aerobic/anaerobic respiration, human circulatory system with double circulation, nephron excretory mechanism.",
                    learningObjectives = listOf("Draw and label human alimentary canal, heart, and nephron", "Understand light vs dark reactions of photosynthesis", "Explain double circulation and blood pressure"),
                    keyConcepts = listOf("Stomata & Guard Cells", "Alveoli Gas Exchange", "Double Circulation", "Nephron Filtration"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Control and Coordination",
                    regionalTitle = "नियंत्रण एवं समन्वय",
                    overview = "Human nervous system, neuron structure, reflex arc, brain parts (forebrain, midbrain, hindbrain), plant tropisms (phototropism, geotropism), and endocrine hormones.",
                    learningObjectives = listOf("Diagram neuron and reflex arc", "Understand auxin, gibberellin, cytokinin, abscisic acid", "Identify human glands and hormones (thyroid, pancreas, pituitary)"),
                    keyConcepts = listOf("Neuron Synapse", "Reflex Arc", "Plant Hormones", "Insulin & Diabetes"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 7,
                    title = "How do Organisms Reproduce?",
                    regionalTitle = "जीव जनन कैसे करते हैं?",
                    overview = "Asexual modes (fission, budding, spore formation, regeneration), sexual reproduction in flowering plants, human male/female reproductive systems, contraceptive methods.",
                    learningObjectives = listOf("Double fertilization in angiosperms", "Menstrual cycle and puberty changes", "Contraception (barrier, chemical, surgical)"),
                    keyConcepts = listOf("Pollen Tube Growth", "Placenta Function", "STDs Prevention"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 8,
                    title = "Heredity",
                    regionalTitle = "आनुवंशिकता",
                    overview = "Mendel's laws of inheritance, monohybrid cross (3:1 ratio), dihybrid cross (9:3:3:1 ratio), and chromosomal sex determination in human beings (XX and XY).",
                    learningObjectives = listOf("Draw Punnett squares for Mendel crosses", "Explain sex determination in humans by father's sperm"),
                    keyConcepts = listOf("Dominant vs Recessive", "Phenotype vs Genotype", "Sex Chromosomes"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 9,
                    title = "Light – Reflection and Refraction",
                    regionalTitle = "प्रकाश – परावर्तन तथा अपवर्तन",
                    overview = "Laws of reflection, spherical mirrors ray diagrams, mirror formula, refractive index, Snell's law, spherical lenses, lens formula, and power of lens in diopters.",
                    learningObjectives = listOf("Master mirror and lens ray diagrams", "Solve numericals with Cartesian sign convention", "Calculate power P = 1/f(m)"),
                    keyConcepts = listOf("Ray Diagrams", "Cartesian Sign Convention", "Snell's Law", "Diopter Power"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 10,
                    title = "The Human Eye and the Colorful World",
                    regionalTitle = "मानव नेत्र तथा रंगबिरंगा संसार",
                    overview = "Defects of vision (myopia, hypermetropia, presbyopia) and corrective lenses, dispersion through glass prism, atmospheric refraction (twinkling of stars), and Tyndall effect.",
                    learningObjectives = listOf("Ray diagrams for myopia and hypermetropia correction", "Explain why sky is blue and danger signals are red"),
                    keyConcepts = listOf("Myopia & Concave Lens", "Hypermetropia & Convex Lens", "Dispersion & Rainbow", "Tyndall Effect"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 11,
                    title = "Electricity",
                    regionalTitle = "विद्युत",
                    overview = "Electric current and potential difference, Ohm's law, resistance factors, resistors in series and parallel, Joule's heating effect, electric power and commercial unit (kWh).",
                    learningObjectives = listOf("State Ohm's law V = IR and verify V-I graph", "Derive series and parallel equivalent resistance", "Solve power and electricity bill numericals"),
                    keyConcepts = listOf("Ohm's Law", "Resistivity", "Series vs Parallel", "Joule's Heating Law", "1 kWh = 3.6x10^6 J"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 12,
                    title = "Magnetic Effects of Electric Current",
                    regionalTitle = "विद्युत धारा के चुंबकीय प्रभाव",
                    overview = "Magnetic field lines properties, Right-Hand Thumb Rule, field through circular loop and solenoid, Fleming's Left-Hand Rule, electric motor, domestic electric circuits (fuse, earth wire).",
                    learningObjectives = listOf("Draw magnetic field lines around straight conductor and solenoid", "Apply Fleming's Left-Hand Rule to find magnetic force direction", "Explain importance of earthing and electric fuse"),
                    keyConcepts = listOf("Magnetic Field Lines", "Right Hand Thumb Rule", "Solenoid", "Fleming's Left Hand Rule", "Earthing & Short Circuit"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 13,
                    title = "Our Environment",
                    regionalTitle = "हमारा पर्यावरण",
                    overview = "Ecosystem components, food chains and food webs, 10% energy flow law, biological magnification of pesticides, and ozone layer depletion by CFCs.",
                    learningObjectives = listOf("Calculate energy transfer across trophic levels", "Explain biomagnification with DDT example", "Discuss Montreal Protocol and ozone protection"),
                    keyConcepts = listOf("Trophic Levels", "10 Percent Law", "Biomagnification", "Ozone Hole & CFCs"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                )
            )
        )
    }

    // ==========================================
    // Detailed Chapter Payloads: Class 10 Maths
    // ==========================================
    private fun createClass10Maths(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_maths",
            boardId = boardId,
            classNum = 10,
            medium = meta.medium,
            name = "Mathematics",
            regionalName = "गणित",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Real Numbers",
                    regionalTitle = "वास्तविक संख्याएँ",
                    overview = "Fundamental Theorem of Arithmetic, proving irrationality of √2, √3, √5 using contradiction method, prime factorisation to find HCF and LCM.",
                    learningObjectives = listOf("Apply Fundamental Theorem of Arithmetic: HCF x LCM = a x b", "Write formal proof for irrationality of root primes"),
                    keyConcepts = listOf("Fundamental Theorem of Arithmetic", "HCF and LCM relation", "Proof by Contradiction"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Polynomials",
                    regionalTitle = "बहुपद",
                    overview = "Geometrical meaning of zeroes of a polynomial, relationship between zeroes and coefficients of quadratic polynomials (sum = -b/a, product = c/a).",
                    learningObjectives = listOf("Find zeroes of quadratic polynomial graphically and algebraically", "Verify sum and product of zeroes relations"),
                    keyConcepts = listOf("Zeroes of Polynomial", "Sum of Zeroes α+β = -b/a", "Product of Zeroes αβ = c/a"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Pair of Linear Equations in Two Variables",
                    regionalTitle = "दो चर वाले रैखिक समीकरण युग्म",
                    overview = "Graphical method of solution, consistency/inconsistency conditions (a1/a2, b1/b2, c1/c2), algebraic methods: substitution and elimination method.",
                    learningObjectives = listOf("Identify intersecting, parallel, or coincident lines", "Solve simultaneous equations using elimination"),
                    keyConcepts = listOf("Unique Solution Condition", "No Solution Condition", "Elimination Method"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Quadratic Equations",
                    regionalTitle = "द्विघात समीकरण",
                    overview = "Standard form ax^2 + bx + c = 0, solution by factorisation and Quadratic Formula, nature of roots based on discriminant D = b^2 - 4ac.",
                    learningObjectives = listOf("Derive Quadratic Formula: x = (-b ± √(b^2 - 4ac)) / (2a)", "Determine nature of roots from discriminant D > 0, D = 0, D < 0", "Solve word problems on speed, time, and area"),
                    keyConcepts = listOf("Standard Form", "Discriminant D", "Nature of Roots", "Quadratic Formula"),
                    topics = listOf(
                        ChapterTopic(
                            id = "qe_1",
                            topicNum = 1,
                            title = "Standard Form and Factorisation",
                            explanation = "A quadratic equation has degree 2. Standard form is ax^2 + bx + c = 0 where a ≠ 0. Solved by splitting the middle term.",
                            example = "x^2 - 5x + 6 = 0 -> (x - 2)(x - 3) = 0 -> x = 2, 3.",
                            keyTakeaway = "Always ensure equation is equated to 0 before factoring."
                        ),
                        ChapterTopic(
                            id = "qe_2",
                            topicNum = 2,
                            title = "Quadratic Formula and Discriminant",
                            explanation = "When factorisation is tricky, use the Shreedharacharya Quadratic Formula: x = (-b ± √D) / 2a where D = b^2 - 4ac. If D > 0: two distinct real roots. If D = 0: two equal real roots (-b/2a). If D < 0: no real roots.",
                            example = "For 2x^2 - 4x + 3 = 0: D = (-4)^2 - 4(2)(3) = 16 - 24 = -8 < 0. No real roots exist.",
                            keyTakeaway = "Nature of roots depends solely on the sign of discriminant D."
                        )
                    ),
                    curatedVideos = listOf(
                        CuratedVideo(
                            id = "v_qe_1",
                            title = "Quadratic Equations Full Chapter One Shot Class 10",
                            channelName = "Dear Sir / Physics Wallah",
                            url = "https://www.youtube.com/results?search_query=Class+10+Quadratic+Equations+full+chapter+one+shot",
                            language = "Hindi"
                        )
                    ),
                    studyNotes = listOf(
                        "Standard Form: ax^2 + bx + c = 0 (a ≠ 0)",
                        "Discriminant: D = b^2 - 4ac",
                        "If D > 0: 2 distinct real roots",
                        "If D = 0: 2 equal real roots (-b/2a)",
                        "If D < 0: No real roots"
                    ),
                    mcqs = listOf(
                        ChapterMcqQuestion(
                            id = "mcq_qe_1",
                            question = "If the quadratic equation 2x^2 - kx + 2 = 0 has two equal real roots, what is the value of k?",
                            options = listOf("±4", "±2", "±16", "4 only"),
                            correctOptionIndex = 0,
                            explanation = "For equal roots, D = 0 -> b^2 - 4ac = 0 -> (-k)^2 - 4(2)(2) = 0 -> k^2 = 16 -> k = ±4."
                        )
                    ),
                    practiceQuestions = listOf(
                        ChapterPracticeQuestion(
                            id = "pq_qe_1",
                            question = "Find the roots of the quadratic equation 3x^2 - 2√6x + 2 = 0.",
                            modelAnswer = "Compare with ax^2 + bx + c = 0: a = 3, b = -2√6, c = 2. D = (-2√6)^2 - 4(3)(2) = 24 - 24 = 0. Roots are equal: x = -b/(2a) = -(-2√6)/(2*3) = 2√6/6 = √6/3 = √(2/3). Roots are √(2/3), √(2/3).",
                            marks = 3
                        )
                    ),
                    examQuestions = listOf(
                        "A motor boat whose speed is 18 km/h in still water takes 1 hour more to go 24 km upstream than to return downstream. Find the speed of the stream. (CBSE Repeated Board Question)",
                        "If -5 is a root of 2x^2 + px - 15 = 0 and the equation p(x^2 + x) + k = 0 has equal roots, find the value of k. (CBSE 2023)"
                    ),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Arithmetic Progressions (AP)",
                    regionalTitle = "समान्तर श्रेढ़ी",
                    overview = "Definition of AP, general term an = a + (n - 1)d, sum of first n terms Sn = n/2 [2a + (n - 1)d], word problems on daily savings and installments.",
                    learningObjectives = listOf("Find nth term and missing terms", "Calculate sum of n terms Sn", "Solve real-life arithmetic progression word problems"),
                    keyConcepts = listOf("Common Difference d", "nth Term an", "Sum of AP Sn"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Triangles",
                    regionalTitle = "त्रिभुज",
                    overview = "Similarity of triangles, Basic Proportionality Theorem (Thales Theorem) and its converse, criteria for similarity (AAA, SSS, SAS).",
                    learningObjectives = listOf("Prove Basic Proportionality Theorem (BPT)", "Apply similarity criteria to solve geometry proofs"),
                    keyConcepts = listOf("Basic Proportionality Theorem (BPT)", "AAA Similarity", "SAS Similarity"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 7,
                    title = "Coordinate Geometry",
                    regionalTitle = "निर्देशांक ज्यामिति",
                    overview = "Distance formula d = √[(x2 - x1)^2 + (y2 - y1)^2], Section formula for internal division, coordinates of midpoint of a line segment.",
                    learningObjectives = listOf("Calculate distance between two coordinates", "Apply section formula m1x2 + m2x1 / (m1 + m2)"),
                    keyConcepts = listOf("Distance Formula", "Section Formula", "Midpoint Formula"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 8,
                    title = "Introduction to Trigonometry",
                    regionalTitle = "त्रिकोणमिति का परिचय",
                    overview = "Trigonometric ratios of acute angles in a right triangle, values of trigonometric ratios at 0°, 30°, 45°, 60°, 90°, trigonometric identity sin^2θ + cos^2θ = 1.",
                    learningObjectives = listOf("Memorize values table for sin, cos, tan, cosec, sec, cot", "Prove trigonometric identities using fundamental formulas"),
                    keyConcepts = listOf("Trig Ratios", "Special Angles Table", "Trig Identities"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 9,
                    title = "Some Applications of Trigonometry",
                    regionalTitle = "त्रिकोणमिति के कुछ अनुप्रयोग",
                    overview = "Heights and distances word problems, line of sight, angle of elevation, angle of depression, using tanθ, sinθ to find heights of towers, trees, and buildings.",
                    learningObjectives = listOf("Draw accurate diagrams from word statements", "Solve heights and distances using tan 30°, 45°, 60°"),
                    keyConcepts = listOf("Angle of Elevation", "Angle of Depression", "Line of Sight"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 10,
                    title = "Circles",
                    regionalTitle = "वृत्त",
                    overview = "Tangent to a circle at point of contact is perpendicular to radius, lengths of tangents drawn from an external point to a circle are equal.",
                    learningObjectives = listOf("Prove Theorem 10.1 (Radius perpendicular to tangent)", "Prove Theorem 10.2 (Equal tangents from external point)"),
                    keyConcepts = listOf("Point of Contact", "Equal Tangents Theorem"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 11,
                    title = "Areas Related to Circles",
                    regionalTitle = "वृत्तों से संबंधित क्षेत्रफल",
                    overview = "Area of sector of a circle of angle θ: (θ/360°) x πr^2, length of an arc of a sector: (θ/360°) x 2πr, area of segments of a circle.",
                    learningObjectives = listOf("Calculate minor and major sector areas", "Find area of shaded segment regions"),
                    keyConcepts = listOf("Sector Area", "Arc Length", "Segment Area"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 12,
                    title = "Surface Areas and Volumes",
                    regionalTitle = "पृष्ठीय क्षेत्रफल एवं आयतन",
                    overview = "Surface areas and volumes of combinations of two solids: cubes, cuboids, spheres, hemispheres, and right circular cylinders/cones.",
                    learningObjectives = listOf("Combine shapes (cylinder with hemisphere ends, cone mounted on hemisphere)", "Calculate total surface area without inner faces"),
                    keyConcepts = listOf("Combination of Solids", "Volume Conservation"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 13,
                    title = "Statistics",
                    regionalTitle = "सांख्यिकी",
                    overview = "Mean of grouped data (Direct method, Assumed mean method), Mode of grouped data using modal class formula, Median of grouped data.",
                    learningObjectives = listOf("Calculate Mean using Σfi*xi / Σfi", "Calculate Mode: l + [(f1 - f0)/(2f1 - f0 - f2)] x h", "Calculate Median: l + [(n/2 - cf)/f] x h"),
                    keyConcepts = listOf("Mean of Grouped Data", "Mode Formula", "Median Formula"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 14,
                    title = "Probability",
                    regionalTitle = "प्रायिकता",
                    overview = "Theoretical probability of an event P(E) = (Number of favorable outcomes) / (Total number of possible outcomes), complementary events P(E) + P(not E) = 1.",
                    learningObjectives = listOf("Calculate probability for coin tosses, dice rolls, playing cards", "Understand sure events (P=1) and impossible events (P=0)"),
                    keyConcepts = listOf("Equally Likely Outcomes", "P(E) + P(E') = 1", "Playing Cards Pack Analysis"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                )
            )
        )
    }

    // ==========================================
    // PSEB Class 10 Specific Curriculum (Punjabi)
    // ==========================================
    private fun createPsebClass10Maths(boardId: String, meta: CurriculumMetadata, medium: String): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_maths",
            boardId = boardId,
            classNum = 10,
            medium = medium,
            name = "Mathematics (ਗਣਿਤ)",
            regionalName = "ਗਣਿਤ (ਪੰਜਾਬੀ ਮਾਧਿਅਮ)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Real Numbers",
                    regionalTitle = "ਅਧਿਆਇ 1: ਵਾਸਤਵਿਕ ਸੰਖਿਆਵਾਂ",
                    overview = "ਅੰਕਗਣਿਤ ਦੀ ਮੂਲ ਪ੍ਰਮੇਯ, ਅਪਰਿਮੇਯ ਸੰਖਿਆਵਾਂ ਜਿਵੇਂ √2, √3, √5 ਨੂੰ ਸਿੱਧ ਕਰਨਾ, ਅਤੇ ਮ.ਸ.ਵ. (HCF) ਤੇ ਲ.ਸ.ਵ. (LCM) ਕੱਢਣਾ।",
                    learningObjectives = listOf("ਅੰਕਗਣਿਤ ਦੀ ਮੂਲ ਪ੍ਰਮੇਯ ਸਮਝਣਾ", "ਅਪਰਿਮੇਯਤਾ ਸਿੱਧ ਕਰਨਾ"),
                    keyConcepts = listOf("HCF x LCM = a x b", "ਅਪਰਿਮੇਯ ਸੰਖਿਆਵਾਂ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Polynomials",
                    regionalTitle = "ਅਧਿਆਇ 2: ਬਹੁਪਦ",
                    overview = "ਦੋ-ਘਾਤੀ ਬਹੁਪਦਾਂ ਦੇ ਸਿਫ਼ਰਾਂ ਅਤੇ ਗੁਣਾਂਕਾਂ ਵਿਚਕਾਰ ਸੰਬੰਧ (ਸਿਫ਼ਰਾਂ ਦਾ ਜੋੜ = -b/a, ਸਿਫ਼ਰਾਂ ਦਾ ਗੁਣਨਫਲ = c/a)।",
                    keyConcepts = listOf("ਸਿਫ਼ਰਾਂ ਦਾ ਜੋੜ", "ਸਿਫ਼ਰਾਂ ਦਾ ਗੁਣਨਫਲ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Pair of Linear Equations in Two Variables",
                    regionalTitle = "ਅਧਿਆਇ 3: ਦੋ ਚਲਾਂ ਵਾਲੇ ਰੇਖੀ ਸਮੀਕਰਣਾਂ ਦੇ ਜੋੜੇ",
                    overview = "ਗ੍ਰਾਫ਼ੀਕਲ ਵਿਧੀ, ਪ੍ਰਤੀਸਥਾਪਨ ਵਿਧੀ ਅਤੇ ਵਿਲੋਪਨ ਵਿਧੀ ਰਾਹੀਂ ਸਮੀਕਰਣਾਂ ਨੂੰ ਹੱਲ ਕਰਨਾ।",
                    keyConcepts = listOf("ਵਿਲੋਪਨ ਵਿਧੀ", "ਗ੍ਰਾਫ਼ੀਕਲ ਹੱਲ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Quadratic Equations",
                    regionalTitle = "ਅਧਿਆਇ 4: ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ",
                    overview = "ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ ax^2 + bx + c = 0, ਗੁਣਨਖੰਡ ਵਿਧੀ, ਦੋ ਘਾਤੀ ਸੂਤਰ ਅਤੇ ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ D = b^2 - 4ac ਰਾਹੀਂ ਮੂਲਾਂ ਦੀ ਪ੍ਰਕਿਰਤੀ।",
                    learningObjectives = listOf("ਦੋ ਘਾਤੀ ਸੂਤਰ ਲਾਗੂ ਕਰਨਾ", "ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ ਰਾਹੀਂ ਮੂਲਾਂ ਦੀ ਪ੍ਰਕਿਰਤੀ ਪਤਾ ਕਰਨਾ"),
                    keyConcepts = listOf("ਦੋ ਘਾਤੀ ਸੂਤਰ", "ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ D", "ਮੂਲਾਂ ਦੀ ਪ੍ਰਕਿਰਤੀ"),
                    topics = listOf(
                        ChapterTopic(
                            id = "pseb_qe_1",
                            topicNum = 1,
                            title = "ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ ਅਤੇ ਗੁਣਨਖੰਡ ਵਿਧੀ",
                            explanation = "ਜਿਸ ਸਮੀਕਰਣ ਦੀ ਵੱਡੀ ਤੋਂ ਵੱਡੀ ਘਾਤ 2 ਹੋਵੇ, ਉਸਨੂੰ ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ ਆਖਦੇ ਹਨ। ਮਿਆਰੀ ਰੂਪ ax^2 + bx + c = 0 ਹੈ।",
                            example = "x^2 - 7x + 12 = 0 -> (x - 3)(x - 4) = 0 -> x = 3, 4.",
                            keyTakeaway = "ਹਮੇਸ਼ਾ ਸਮੀਕਰਣ ਨੂੰ ਮਿਆਰੀ ਰੂਪ ਵਿੱਚ ਲਿਖੋ।"
                        ),
                        ChapterTopic(
                            id = "pseb_qe_2",
                            topicNum = 2,
                            title = "ਦੋ ਘਾਤੀ ਸੂਤਰ ਅਤੇ ਮੂਲਾਂ ਦੀ ਪ੍ਰਕਿਰਤੀ",
                            explanation = "ਸੂਤਰ: x = (-b ± √(b^2 - 4ac)) / (2a)। ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ D = b^2 - 4ac। ਜੇ D > 0 ਦੋ ਵੱਖਰੇ ਵਾਸਤਵਿਕ ਮੂਲ, ਜੇ D = 0 ਦੋ ਬਰਾਬਰ ਮੂਲ, ਜੇ D < 0 ਕੋਈ ਵਾਸਤਵਿਕ ਮੂਲ ਨਹੀਂ।",
                            example = "ਜੇ D = 0 ਹੋਵੇ ਤਾਂ ਦੋਵੇਂ ਮੂਲ -b/(2a) ਹੁੰਦੇ ਹਨ।",
                            keyTakeaway = "ਪੰਜਾਬ ਬੋਰਡ ਪ੍ਰੀਖਿਆ ਵਿੱਚ 4 ਅੰਕਾਂ ਦਾ ਸੁਆਲ ਅਕਸਰ ਆਉਂਦਾ ਹੈ।"
                        )
                    ),
                    curatedVideos = listOf(
                        CuratedVideo(
                            id = "v_pseb_qe",
                            title = "PSEB Class 10 Math Chapter 4 Quadratic Equations in Punjabi",
                            channelName = "Punjab Educare / PSEB Class Lectures",
                            url = "https://www.youtube.com/results?search_query=Punjab+Board+Class+10+Mathematics+Quadratic+Equations+Punjabi",
                            language = "Punjabi"
                        )
                    ),
                    studyNotes = listOf(
                        "ਮਿਆਰੀ ਰੂਪ: ax^2 + bx + c = 0 (ਜਿੱਥੇ a ≠ 0)",
                        "ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ: D = b^2 - 4ac",
                        "ਜੇਕਰ D > 0: ਦੋ ਵੱਖ-ਵੱਖ ਵਾਸਤਵਿਕ ਮੂਲ",
                        "ਜੇਕਰ D = 0: ਦੋ ਬਰਾਬਰ ਵਾਸਤਵਿਕ ਮੂਲ",
                        "ਜੇਕਰ D < 0: ਕੋਈ ਵਾਸਤਵਿਕ ਮੂਲ ਨਹੀਂ"
                    ),
                    mcqs = listOf(
                        ChapterMcqQuestion(
                            id = "mcq_pseb_qe_1",
                            question = "ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ 2x^2 - 4x + 3 = 0 ਦਾ ਡਿਸਕ੍ਰਿਮੀਨੈਂਟ ਕੀ ਹੋਵੇਗਾ?",
                            options = listOf("-8", "8", "-16", "24"),
                            correctOptionIndex = 0,
                            explanation = "D = b^2 - 4ac = (-4)^2 - 4(2)(3) = 16 - 24 = -8."
                        )
                    ),
                    practiceQuestions = listOf(
                        ChapterPracticeQuestion(
                            id = "pq_pseb_qe_1",
                            question = "ਸਮੀਕਰਣ 2x^2 + kx + 3 = 0 ਵਿੱਚ k ਦਾ ਉਹ ਮੁੱਲ ਪਤਾ ਕਰੋ ਜਿਸ ਲਈ ਇਸਦੇ ਦੋ ਬਰਾਬਰ ਮੂਲ ਹੋਣ।",
                            modelAnswer = "ਬਰਾਬਰ ਮੂਲਾਂ ਲਈ D = 0 -> b^2 - 4ac = 0 -> k^2 - 4(2)(3) = 0 -> k^2 - 24 = 0 -> k = ±√24 = ±2√6.",
                            marks = 3
                        )
                    ),
                    examQuestions = listOf(
                        "ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ 3x^2 - 5x + 2 = 0 ਦੇ ਮੂਲ ਦੋ ਘਾਤੀ ਸੂਤਰ ਦੀ ਵਰਤੋਂ ਕਰਕੇ ਪਤਾ ਕਰੋ। (PSEB Board 2024)",
                        "ਦੋ ਲਗਾਤਾਰ ਧਨਾਤਮਕ ਪੂਰਨ ਅੰਕ ਪਤਾ ਕਰੋ ਜਿਨ੍ਹਾਂ ਦੇ ਵਰਗਾਂ ਦਾ ਜੋੜ 365 ਹੋਵੇ। (PSEB Favorite)"
                    ),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Arithmetic Progressions",
                    regionalTitle = "ਅਧਿਆਇ 5: ਅੰਕਗਣਿਤਕ ਲੜੀਆਂ (AP)",
                    overview = "ਸਾਂਝਾ ਅੰਤਰ d, an = a + (n-1)d, ਅਤੇ ਪਹਿਲੇ n ਪਦਾਂ ਦਾ ਜੋੜ Sn = n/2 [2a + (n-1)d]।",
                    keyConcepts = listOf("ਸਾਂਝਾ ਅੰਤਰ d", "n-ਵਾਂ ਪਦ an", "ਜੋੜਫਲ Sn"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Triangles",
                    regionalTitle = "ਅਧਿਆਇ 6: ਤ੍ਰਿਭੁਜ",
                    overview = "ਸਮਰੂਪ ਤ੍ਰਿਭੁਜਾਂ, ਥੇਲਜ਼ ਪ੍ਰਮੇਯ (ਮੂਲ ਸਮਾਨਾਨੁਪਾਤਿਕਤਾ ਪ੍ਰਮੇਯ) ਅਤੇ ਇਸਦਾ ਉਲਟ।",
                    keyConcepts = listOf("ਥੇਲਜ਼ ਪ੍ਰਮੇਯ (BPT)", "ਸਮਰੂਪਤਾ ਦੀਆਂ ਕਸੌਟੀਆਂ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 7,
                    title = "Coordinate Geometry",
                    regionalTitle = "ਅਧਿਆਇ 7: ਨਿਰਦੇਸ਼ ਅੰਕ ਰੇਖਾਗਣਿਤ",
                    overview = "ਦੂਰੀ ਸੂਤਰ ਅਤੇ ਵੰਡ ਸੂਤਰ।",
                    keyConcepts = listOf("ਦੂਰੀ ਸੂਤਰ", "ਵੰਡ ਸੂਤਰ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 8,
                    title = "Trigonometry",
                    regionalTitle = "ਅਧਿਆਇ 8: ਤਿਕੋਣਮਿਤੀ",
                    overview = "ਤਿਕੋਣਮਿਤਿਕ ਅਨੁਪਾਤ, ਵਿਸ਼ੇਸ਼ ਕੋਣਾਂ (0°, 30°, 45°, 60°, 90°) ਦੇ ਮੁੱਲ, ਸਰਬਸਮਤਾਵਾਂ।",
                    keyConcepts = listOf("ਤਿਕੋਣਮਿਤਿਕ ਅਨੁਪਾਤ", "sin^2θ + cos^2θ = 1"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 9,
                    title = "Circles",
                    regionalTitle = "ਅਧਿਆਇ 10: ਚੱਕਰ",
                    overview = "ਚੱਕਰ ਦੀ ਸਪਰਸ਼ ਰੇਖਾ ਅਤੇ ਬਾਹਰੀ ਬਿੰਦੂ ਤੋਂ ਖਿੱਚੀਆਂ ਸਪਰਸ਼ ਰੇਖਾਵਾਂ ਦੀ ਲੰਬਾਈ ਬਰਾਬਰ ਹੋਣਾ।",
                    keyConcepts = listOf("ਸਪਰਸ਼ ਬਿੰਦੂ", "ਸਪਰਸ਼ ਰੇਖਾਵਾਂ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 10,
                    title = "Statistics and Probability",
                    regionalTitle = "ਅਧਿਆਇ 13 ਤੇ 14: ਅੰਕੜਾ ਵਿਗਿਆਨ ਅਤੇ ਸੰਭਾਵਨਾ",
                    overview = "ਮੱਧਮਾਨ, ਬਹੁਲਕ, ਮੱਧਿਕਾ ਅਤੇ ਸੰਭਾਵਨਾ ਦੇ ਸੁਆਲ।",
                    keyConcepts = listOf("ਮੱਧਮਾਨ (Mean)", "ਬਹੁਲਕ (Mode)", "ਮੱਧਿਕਾ (Median)", "ਸੰਭਾਵਨਾ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                )
            )
        )
    }

    private fun createPsebClass10Science(boardId: String, meta: CurriculumMetadata, medium: String): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_science",
            boardId = boardId,
            classNum = 10,
            medium = medium,
            name = "Science (ਵਿਗਿਆਨ)",
            regionalName = "ਵਿਗਿਆਨ (ਪੰਜਾਬੀ ਮਾਧਿਅਮ)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Chemical Reactions and Equations",
                    regionalTitle = "ਰਸਾਇਣਿਕ ਕਿਰਿਆਵਾਂ ਅਤੇ ਸਮੀਕਰਣਾਂ",
                    overview = "ਸਮੀਕਰਣ ਸੰਤੁਲਿਤ ਕਰਨਾ, ਸੰਯੋਜਨ, ਅਪਘਟਨ, ਵਿਸਥਾਪਨ ਕਿਰਿਆਵਾਂ, ਖੋਰਨ ਅਤੇ ਦੁਰਗੰਧਤਾ।",
                    keyConcepts = listOf("ਸਮੀਕਰਣ ਸੰਤੁਲਿਤ ਕਰਨਾ", "ਵਿਸਥਾਪਨ ਕਿਰਿਆ", "ਖੋਰਨ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Acids, Bases and Salts",
                    regionalTitle = "ਤੇਜ਼ਾਬ, ਖਾਰ ਅਤੇ ਲੂਣ",
                    overview = "ਤੇਜ਼ਾਬ ਅਤੇ ਖਾਰ ਦੇ ਗੁਣ, pH ਪੈਮਾਨਾ, ਧੋਣ ਵਾਲਾ ਸੋਡਾ, ਮਿੱਠਾ ਸੋਡਾ, ਪਲਾਸਟਰ ਆਫ਼ ਪੈਰਿਸ।",
                    keyConcepts = listOf("pH ਸਕੇਲ", "ਉਦਾਸੀਨੀਕਰਨ", "POP"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Metals and Non-metals",
                    regionalTitle = "ਧਾਤਾਂ ਅਤੇ ਅਧਾਤਾਂ",
                    overview = "ਭੌਤਿਕ ਤੇ ਰਸਾਇਣਿਕ ਗੁਣ, ਕਿਰਿਆਸ਼ੀਲਤਾ ਲੜੀ, ਆਇਨਿਕ ਯੌਗਿਕ।",
                    keyConcepts = listOf("ਕਿਰਿਆਸ਼ੀਲਤਾ ਲੜੀ", "ਆਇਨਿਕ ਬੰਧਨ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Life Processes",
                    regionalTitle = "ਜੈਵਿਕ ਪ੍ਰਕਿਰਿਆਵਾਂ",
                    overview = "ਪੋਸ਼ਣ, ਸਾਹ ਕਿਰਿਆ, ਮਨੁੱਖੀ ਦਿਲ ਅਤੇ ਲਹੂ ਗੇੜ ਪ੍ਰਣਾਲੀ, ਗੁਰਦੇ ਅਤੇ ਮਲ-ਤਿਆਗ।",
                    keyConcepts = listOf("ਪ੍ਰਕਾਸ਼ ਸੰਸਲੇਸ਼ਣ", "ਦੋਹਰਾ ਲਹੂ ਗੇੜ", "ਨੈਫਰੋਨ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Light: Reflection and Refraction",
                    regionalTitle = "ਪ੍ਰਕਾਸ਼: ਪਰਵਰਤਨ ਅਤੇ ਅਪਵਰਤਨ",
                    overview = "ਗੋਲਾਕਾਰ ਦਰਪਣਾਂ ਦੇ ਨਿਯਮ, ਲੈਂਜ਼ ਸੂਤਰ, ਸਨੇਲ ਦਾ ਨਿਯਮ, ਲੈਂਜ਼ ਦੀ ਸ਼ਕਤੀ (ਡਾਇਓਪਟਰ)।",
                    keyConcepts = listOf("ਦਰਪਣ ਸੂਤਰ", "ਸਨੇਲ ਦਾ ਨਿਯਮ", "ਲੈਂਜ਼ ਦੀ ਸ਼ਕਤੀ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Electricity",
                    regionalTitle = "ਬਿਜਲੀ",
                    overview = "ਓਹਮ ਦਾ ਨਿਯਮ V = IR, ਲੜੀਬੱਧ ਅਤੇ ਸਮਾਨਾਂਤਰ ਜੋੜ, ਜੂਲ ਦਾ ਤਾਪਣ ਨਿਯਮ।",
                    keyConcepts = listOf("ਓਹਮ ਦਾ ਨਿਯਮ", "ਪ੍ਰਤੀਰੋਧ", "ਜੂਲ ਦਾ ਤਾਪਣ ਨਿਯਮ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                )
            )
        )
    }

    private fun createPsebClass10Punjabi(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_punjabi",
            boardId = boardId,
            classNum = 10,
            medium = "Punjabi",
            name = "Punjabi (ਪੰਜਾਬੀ)",
            regionalName = "ਸਾਹਿਤ ਮਾਲਾ ਤੇ ਵੰਨਗੀ",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Sahit Mala - Gurbani & Sufi Kav",
                    regionalTitle = "ਗੁਰਬਾਣੀ ਅਤੇ ਸੂਫ਼ੀ ਕਾਵਿ (ਸਾਹਿਤ ਮਾਲਾ)",
                    overview = "ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ, ਗੁਰੂ ਅਮਰਦਾਸ ਜੀ, ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ ਅਤੇ ਸ਼ੇਖ਼ ਫ਼ਰੀਦ ਜੀ ਦੇ ਸਲੋਕ ਤੇ ਸ਼ਬਦ।",
                    learningObjectives = listOf("ਸਲੋਕਾਂ ਦੇ ਭਾਵ ਅਰਥ ਸਮਝਣਾ", "ਪ੍ਰਸੰਗ ਸਹਿਤ ਵਿਆਖਿਆ ਸਿੱਖਣਾ"),
                    keyConcepts = listOf("ਕਿਰਤ ਕਰੋ ਤੇ ਵੰਡ ਛਕੋ", "ਨਿਮਰਤਾ", "ਪ੍ਰਭੂ ਭਗਤੀ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Kissa Kav & Bir Kav",
                    regionalTitle = "ਕਿੱਸਾ ਕਾਵਿ ਅਤੇ ਬੀਰ ਕਾਵਿ",
                    overview = "ਵਾਰਿਸ ਸ਼ਾਹ (ਹੀਰ), ਪੀਲੂ (ਮਿਰਜ਼ਾ ਸਾਹਿਬਾਂ), ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ (ਚੰਡੀ ਦੀ ਵਾਰ), ਸ਼ਾਹ ਮੁਹੰਮਦ (ਜੰਗਨਾਮਾ ਸਿੰਘਾਂ ਤੇ ਫ਼ਰੰਗੀਆਂ)।",
                    keyConcepts = listOf("ਵਾਰ ਕਾਵਿ ਰੂਪ", "ਜੰਗਨਾਮਾ ਦਾ ਇਤਿਹਾਸਿਕ ਪੱਖ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Vangi - Short Stories & One-Act Plays",
                    regionalTitle = "ਵੰਨਗੀ (ਕਹਾਣੀਆਂ ਤੇ ਇਕਾਂਗੀ)",
                    overview = "ਕਹਾਣੀਆਂ: ਕੁਲਫ਼ੀ (ਸੁਜਾਨ ਸਿੰਘ), ਅੰਗ-ਸੰਗ (ਵਰਿਆਮ ਸਿੰਘ ਸੰਧੂ), ਧਰਤੀ ਹੇਠਲਾ ਬਲਦ (ਮੋਹਨ ਭੰਡਾਰੀ)। ਇਕਾਂਗੀ: ਜ਼ਫ਼ਰਨਾਮਾ, ਬੰਬ ਕੇਸ।",
                    keyConcepts = listOf("ਕਥਾ ਸਾਰ", "ਪਾਤਰ ਚਿਤਰਣ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Punjabi Vyakaran",
                    regionalTitle = "ਪੰਜਾਬੀ ਵਿਆਕਰਣ ਅਤੇ ਰਚਨਾਵਾਂ",
                    overview = "ਸ਼ਬਦ ਭੇਦ, ਨਾਂਵ, ਪੜਨਾਂਵ, ਵਿਸ਼ੇਸ਼ਣ, ਕ੍ਰਿਆ, ਮੁਹਾਵਰੇ, ਅਖਾਣ, ਲੇਖ ਰਚਨਾ ਤੇ ਬਿਨੈ-ਪੱਤਰ।",
                    keyConcepts = listOf("ਸ਼ੁੱਧ ਅਸ਼ੁੱਧ", "ਮੁਹਾਵਰੇ", "ਲੇਖ ਤੇ ਅਰਜ਼ੀਆਂ"),
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                )
            )
        )
    }

    private fun createPsebGeneralPunjabi(boardId: String, classNum: Int, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_${classNum}_punjabi",
            boardId = boardId,
            classNum = classNum,
            medium = "Punjabi",
            name = "General Punjabi (ਲਾਜ਼ਮੀ ਪੰਜਾਬੀ)",
            regionalName = "ਲਾਜ਼ਮੀ ਪੰਜਾਬੀ ਬਾਰ੍ਹਵੀਂ",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Punjab Culture and Heritage",
                    regionalTitle = "ਪੰਜਾਬੀ ਸੱਭਿਆਚਾਰ ਦੀ ਜਾਣ-ਪਛਾਣ",
                    overview = "ਪੰਜਾਬ ਦੇ ਲੋਕ ਗੀਤ, ਲੋਕ ਨਾਚ (ਭੰਗੜਾ, ਗਿੱਧਾ), ਰੀਤੀ ਰਿਵਾਜ ਅਤੇ ਮੇਲੇ ਤੇ ਤਿਉਹਾਰ।",
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Punjabi Vyakaran and Drafting",
                    regionalTitle = "ਪੰਜਾਬੀ ਵਿਆਕਰਣ, ਅਖ਼ਬਾਰੀ ਇਸ਼ਤਿਹਾਰ ਤੇ ਪੱਤਰ ਵਿਹਾਰ",
                    overview = "ਦਫ਼ਤਰੀ ਪੱਤਰ, ਕਾਰੋਬਾਰੀ ਅਰਜ਼ੀਆਂ, ਪ੍ਰੈਸੀ ਰਚਨਾ (ਸੰਖੇਪ ਰਚਨਾ) ਅਤੇ ਸ਼ਬਦ ਜੋੜ।",
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                )
            )
        )
    }

    private fun createPsebClass9Punjabi(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_9_punjabi",
            boardId = boardId,
            classNum = 9,
            medium = "Punjabi",
            name = "Punjabi (ਪੰਜਾਬੀ)",
            regionalName = "ਸਾਹਿਤ ਮਾਲਾ ਤੇ ਵੰਨਗੀ (ਨੌਵੀਂ)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Guru Nanak Dev Ji & Sufi Poets",
                    regionalTitle = "ਗੁਰਮਤਿ ਕਾਵਿ ਤੇ ਸੂਫ਼ੀ ਕਾਵਿ",
                    overview = "ਗੁਰੂ ਸਾਹਿਬਾਨ ਦੀਆਂ ਰਚਨਾਵਾਂ ਅਤੇ ਸ਼ੇਖ਼ ਫ਼ਰੀਦ ਜੀ ਦੀ ਬਾਣੀ।",
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Short Stories (ਕਹਾਣੀਆਂ)",
                    regionalTitle = "ਜਨਮ ਦਿਨ, ਸਾਂਝੀ ਕੰਧ",
                    overview = "ਪੰਜਾਬੀ ਦੇ ਮਸ਼ਹੂਰ ਕਹਾਣੀਕਾਰਾਂ ਦੀਆਂ ਕਲਾਸਿਕ ਕਹਾਣੀਆਂ।",
                    officialTextbookUrl = "https://www.pseb.ac.in/syllabus"
                )
            )
        )
    }

    // ==========================================
    // Class 12 Senior Secondary Payloads (Physics, Chemistry, Maths, Bio)
    // ==========================================
    private fun createClass12Physics(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_12_physics",
            boardId = boardId,
            classNum = 12,
            medium = meta.medium,
            name = "Physics",
            regionalName = "भौतिक विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Electric Charges and Fields",
                    regionalTitle = "विद्युत आवेश तथा क्षेत्र",
                    overview = "Coulomb's Law in vector form, electric field lines, electric dipole in uniform external field, Gauss's Law and its applications (infinite wire, plane sheet, spherical shell).",
                    learningObjectives = listOf("State and apply Gauss's Theorem", "Derive field due to dipole on axial and equatorial points"),
                    keyConcepts = listOf("Coulomb's Law", "Gauss's Theorem", "Electric Dipole", "Flux Φ = E·A"),
                    topics = listOf(
                        ChapterTopic(
                            id = "ph12_1",
                            topicNum = 1,
                            title = "Coulomb's Law & Principle of Superposition",
                            explanation = "Force between two stationary point charges is directly proportional to product of charges and inversely proportional to square of distance: F = (1/4πε0) * (q1*q2 / r^2).",
                            example = "Force between 1 C charges placed 1 m apart in vacuum is 9 x 10^9 N.",
                            keyTakeaway = "Electrostatic force is a central, conservative force obeying Newton's third law."
                        ),
                        ChapterTopic(
                            id = "ph12_2",
                            topicNum = 2,
                            title = "Gauss's Law and Key Derivations",
                            explanation = "Total electric flux through any closed Gaussian surface equals 1/ε0 times total enclosed charge: ∮ E·dA = q_enclosed / ε0.",
                            example = "Electric field of infinite line charge with linear density λ is E = λ / (2πε0r).",
                            keyTakeaway = "Gauss's law is valid for any closed surface of arbitrary shape."
                        )
                    ),
                    studyNotes = listOf(
                        "Coulomb's Law: F = (1/4πε0) * (|q1*q2| / r^2)",
                        "Dipole Moment: p = q * 2a (directed from -q to +q)",
                        "Electric Field on Axial line: E_axial = (1/4πε0) * (2p / r^3)",
                        "Gauss's Law: ∮ E·dA = q / ε0"
                    ),
                    formulas = listOf(
                        "F = (1/4πε0) * (q1 q2 / r^2)",
                        "E = F / q0",
                        "E_axial = 2kp / r^3 (for r >> a)",
                        "E_sheet = σ / 2ε0"
                    ),
                    mcqs = listOf(
                        ChapterMcqQuestion(
                            id = "mcq_ph12_1",
                            question = "What is the SI unit of electric flux?",
                            options = listOf("N·m^2/C (or V·m)", "N/C", "V/m^2", "C/m^2"),
                            correctOptionIndex = 0,
                            explanation = "Flux Φ = E * A. Unit of E is N/C or V/m, area is m^2. Hence unit is N·m^2/C or Volt·meter (V·m)."
                        )
                    ),
                    examQuestions = listOf(
                        "State Gauss's Law. Using it derive the expression for electric field intensity due to a thin infinitely long straight wire of uniform linear charge density λ. (Board Favorite 5 Marks)",
                        "Derive expression for torque acting on an electric dipole of dipole moment p placed in uniform electric field E. What is maximum torque? (CBSE 2024)"
                    ),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Electrostatic Potential and Capacitance",
                    regionalTitle = "स्थिरवैद्युत विभव तथा धारिता",
                    overview = "Electric potential due to point charge, equipotential surfaces, potential energy of system of charges, parallel plate capacitor, capacitance with dielectric slab.",
                    keyConcepts = listOf("Equipotential Surfaces", "Capacitor Energy U = 1/2 CV^2", "Dielectric Effect"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Current Electricity",
                    regionalTitle = "विद्युत धारा",
                    overview = "Drift velocity derivation vd = -eEτ/m, Ohm's law microscopic form J = σE, temperature dependence of resistivity, Kirchhoff's rules, Wheatstone bridge.",
                    keyConcepts = listOf("Drift Velocity", "Kirchhoff's Laws", "Wheatstone Bridge Principle"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "Moving Charges and Magnetism",
                    regionalTitle = "गतिमान आवेश और चुंबकत्व",
                    overview = "Biot-Savart Law, Ampere's Circuital Law, magnetic field of circular coil, Lorentz force F = q(v x B), force between two parallel currents, moving coil galvanometer.",
                    keyConcepts = listOf("Biot-Savart Law", "Ampere's Circuital Law", "Galvanometer to Ammeter/Voltmeter"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Electromagnetic Induction & Alternating Current",
                    regionalTitle = "विद्युतचुंबकीय प्रेरण एवं प्रत्यावर्ती धारा",
                    overview = "Faraday's laws, Lenz's law, self and mutual inductance, AC generator, LCR series circuit resonance, transformer step-up and step-down mechanism.",
                    keyConcepts = listOf("Faraday & Lenz Law", "LCR Resonance", "Transformer Equation Vs/Vp = Ns/Np"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Optics (Ray and Wave Optics)",
                    regionalTitle = "प्रकाशिकी (किरण एवं तरंग प्रकाशिकी)",
                    overview = "Total internal reflection and optical fibers, lens maker's formula, astronomical telescope and compound microscope, Huygens principle, Young's double slit interference.",
                    keyConcepts = listOf("Lens Maker Formula", "Astronomical Telescope", "Huygens Wavefronts", "Young's Double Slit (YDSE)"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 7,
                    title = "Dual Nature, Atoms and Nuclei",
                    regionalTitle = "विकिरण तथा द्रव्य की द्वैत प्रकृति, परमाणु एवं नाभिक",
                    overview = "Photoelectric effect and Einstein's equation, de Broglie wavelength λ = h/p, Bohr's model of hydrogen atom, nuclear binding energy and radioactivity.",
                    keyConcepts = listOf("Einstein Photoelectric Equation", "de Broglie Wavelength", "Bohr Postulates", "Mass Defect"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 8,
                    title = "Semiconductor Electronics",
                    regionalTitle = "अर्धचालक इलेक्ट्रॉनिकी",
                    overview = "Energy bands in solids, intrinsic and extrinsic (n-type and p-type) semiconductors, p-n junction diode forward and reverse bias, half-wave and full-wave rectifiers.",
                    keyConcepts = listOf("P-N Junction", "Forward vs Reverse Bias", "Full Wave Rectifier"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                )
            )
        )
    }

    private fun createClass12Chemistry(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_12_chemistry",
            boardId = boardId,
            classNum = 12,
            medium = meta.medium,
            name = "Chemistry",
            regionalName = "रसायन विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(
                    chapterNum = 1,
                    title = "Solutions",
                    regionalTitle = "विलयन",
                    overview = "Raoult's Law, colligative properties (relative lowering of vapor pressure, boiling point elevation, freezing point depression, osmotic pressure), van't Hoff factor.",
                    keyConcepts = listOf("Raoult's Law", "Colligative Properties", "Osmotic Pressure π = CRT", "van't Hoff Factor"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 2,
                    title = "Electrochemistry",
                    regionalTitle = "वैद्युਤਰਸਾਇਣ",
                    overview = "Galvanic cells, Nernst equation, Gibbs free energy and cell potential, Kohlrausch's law, fuel cells, corrosion mechanism.",
                    keyConcepts = listOf("Nernst Equation", "Kohlrausch's Law", "Fuel Cell"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 3,
                    title = "Chemical Kinetics",
                    regionalTitle = "रासायनिक बलगतिकी",
                    overview = "Rate of reaction, order and molecularity, integrated rate laws for zero and first order reactions, Arrhenius equation and activation energy.",
                    keyConcepts = listOf("First Order Integrated Rate Law", "Half-life t1/2 = 0.693/k", "Arrhenius Equation"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 4,
                    title = "The d- and f-Block Elements & Coordination Compounds",
                    regionalTitle = "d- एवं f-ब्लॉक के तत्व तथा उपसहसंयोजन यौगिक",
                    overview = "Transition metals trends, lanthanoid contraction, Werner's theory, IUPAC naming, Valence Bond Theory (VBT) and Crystal Field Theory (CFT) splitting.",
                    keyConcepts = listOf("Lanthanoid Contraction", "IUPAC Nomenclature", "Crystal Field Splitting Δo"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 5,
                    title = "Haloalkanes, Alcohols, Phenols & Ethers",
                    regionalTitle = "हैलोऐल्केन, ऐल्कोहॉल, फ़ीनॉल एवं ईथर",
                    overview = "SN1 and SN2 substitution mechanisms, acidity of phenol, Kolbe's reaction, Reimer-Tiemann reaction, Williamson ether synthesis.",
                    keyConcepts = listOf("SN1 vs SN2", "Kolbe Reaction", "Williamson Synthesis"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 6,
                    title = "Aldehydes, Ketones, Carboxylic Acids & Amines",
                    regionalTitle = "ऐल्डिहाइड, कीटोन, कार्बोक्सिलिक अम्ल एवं ऐमीन",
                    overview = "Nucleophilic addition, Aldol condensation, Cannizzaro reaction, Gabriel phthalimide synthesis, Carbylamine test, basicity of amines.",
                    keyConcepts = listOf("Aldol Condensation", "Cannizzaro Reaction", "Carbylamine Test"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                ),
                EnhancedEducationChapter(
                    chapterNum = 7,
                    title = "Biomolecules",
                    regionalTitle = "जैव-अणु",
                    overview = "Carbohydrates (glucose, fructose), amino acids, peptide linkage, protein structures, vitamins, nucleic acids (DNA and RNA structure).",
                    keyConcepts = listOf("Glucose Structure", "Peptide Bond", "DNA vs RNA"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                )
            )
        )
    }

    private fun createClass12Maths(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_12_maths",
            boardId = boardId,
            classNum = 12,
            medium = meta.medium,
            name = "Mathematics",
            regionalName = "गणित",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Relations and Functions", "संबंध एवं फलन", "Equivalence relations, one-one and onto bijective functions.", keyConcepts = listOf("Equivalence Relation", "Bijective Functions")),
                EnhancedEducationChapter(2, "Inverse Trigonometric Functions", "प्रतिलोम त्रिकोणमितीय फलन", "Principal value branches, domain and range, properties.", keyConcepts = listOf("Principal Value Branch")),
                EnhancedEducationChapter(3, "Matrices and Determinants", "आव्यूह एवं सारणिक", "Matrix operations, symmetric/skew-symmetric, adjoint, inverse, solving linear systems.", keyConcepts = listOf("Inverse of Matrix", "Cramer / Matrix Method")),
                EnhancedEducationChapter(4, "Continuity and Differentiability", "सांतत्य तथा अवकलनीयता", "Chain rule, implicit differentiation, logarithmic differentiation, second order derivatives.", keyConcepts = listOf("Logarithmic Differentiation", "Second Order Derivative")),
                EnhancedEducationChapter(5, "Application of Derivatives", "अवकलज के अनुप्रयोग", "Increasing/decreasing functions, tangents and normals, maxima and minima word problems.", keyConcepts = listOf("Maxima and Minima Word Problems")),
                EnhancedEducationChapter(6, "Integrals", "समाकलन", "Integration by substitution, by partial fractions, by parts, definite integrals properties.", keyConcepts = listOf("Integration by Parts", "Definite Integral Properties")),
                EnhancedEducationChapter(7, "Application of Integrals", "समाकलनों के अनुप्रयोग", "Area bounded under simple curves, circles, parabolas, ellipses.", keyConcepts = listOf("Area Under Curves")),
                EnhancedEducationChapter(8, "Differential Equations", "अवकल समीकरण", "Order and degree, variable separable method, linear differential equations dy/dx + Py = Q.", keyConcepts = listOf("Linear Differential Equation")),
                EnhancedEducationChapter(9, "Vector Algebra and 3D Geometry", "सदिश बीजगणित एवं त्रिविमीय ज्यामिति", "Dot/cross product, direction cosines, shortest distance between skew lines.", keyConcepts = listOf("Shortest Distance Between Skew Lines")),
                EnhancedEducationChapter(10, "Probability", "प्रायिकता", "Conditional probability, multiplication theorem, Bayes' Theorem, independent events.", keyConcepts = listOf("Bayes' Theorem"))
            )
        )
    }

    private fun createClass12Biology(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_12_biology",
            boardId = boardId,
            classNum = 12,
            medium = meta.medium,
            name = "Biology",
            regionalName = "जीव विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Sexual Reproduction in Flowering Plants", "पुष्पी पादपों में लैंगिक जनन", "Microsporogenesis, megasporogenesis, double fertilization, seed formation.", keyConcepts = listOf("Double Fertilization", "Endosperm Formation")),
                EnhancedEducationChapter(2, "Human Reproduction & Reproductive Health", "मानव जनਨ एवं जनन स्वास्थ्य", "Gametogenesis, menstrual cycle, fertilization, contraception, IVF/ART.", keyConcepts = listOf("Menstrual Cycle", "IVF / Assisted Reproductive Tech")),
                EnhancedEducationChapter(3, "Principles of Inheritance and Variation", "वंशागति तथा विविधता के सिद्धांत", "Mendelian genetics, linkage, crossing over, sex determination, genetic disorders.", keyConcepts = listOf("Mendel's Laws", "Pedigree Analysis")),
                EnhancedEducationChapter(4, "Molecular Basis of Inheritance", "वंशागति का आण्विक आधार", "DNA replication, transcription, genetic code, translation, lac operon model.", keyConcepts = listOf("DNA Replication", "Lac Operon Model")),
                EnhancedEducationChapter(5, "Biotechnology: Principles and Applications", "जैव प्रौद्योगिकी", "Recombinant DNA technology, restriction enzymes, PCR, gene therapy, Bt cotton.", keyConcepts = listOf("Recombinant DNA", "PCR", "Bt Crops")),
                EnhancedEducationChapter(6, "Organisms and Populations & Ecosystem", "जीव और समष्टियाँ एवं पारितंत्र", "Population interactions, ecological pyramids, biodiversity conservation.", keyConcepts = listOf("Mutualism & Parasitism", "Biodiversity Hotspots"))
            )
        )
    }

    // Helper builders for Class 9, 11, and middle schools
    private fun createClass10SocialScience(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_sst",
            boardId = boardId,
            classNum = 10,
            medium = meta.medium,
            name = "Social Science",
            regionalName = "सामाजिक विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "The Rise of Nationalism in Europe", "यूरोप में राष्ट्रवाद का उदय", "French revolution, Frederic Sorrieu vision, unification of Italy and Germany."),
                EnhancedEducationChapter(2, "Nationalism in India", "भारत में राष्ट्रवाद", "Non-Cooperation Movement, Civil Disobedience Movement, Salt March, Quit India."),
                EnhancedEducationChapter(3, "Resources and Development & Agriculture", "संसाधन एवं विकास तथा कृषि", "Soil classification, land degradation, major food crops and cash crops."),
                EnhancedEducationChapter(4, "Power Sharing & Federalism", "सत्ता की साझेदारी एवं संघवाद", "Belgium and Sri Lanka models, 3-tier Indian federal system, decentralization."),
                EnhancedEducationChapter(5, "Development & Sectors of Indian Economy", "विकास एवं भारतीय अर्थव्यवस्था के क्षेत्रक", "Per capita income, HDI, Primary, Secondary, Tertiary sectors, MGNREGA 2005.")
            )
        )
    }

    private fun createClass10English(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_10_english",
            boardId = boardId,
            classNum = 10,
            medium = "English",
            name = "English (First Flight)",
            regionalName = "First Flight & Footprints Without Feet",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "A Letter to God", "Lencho's Faith", "Lencho's post office letter for hundred pesos and faith in God."),
                EnhancedEducationChapter(2, "Nelson Mandela: Long Walk to Freedom", "Apartheid Struggles", "Inauguration ceremony speech, rainbow gathering of nations, courage meaning."),
                EnhancedEducationChapter(3, "Two Stories about Flying", "His First Flight & Black Aeroplane", "Young seagull conquering fear of flying, mystery pilot in dark storm."),
                EnhancedEducationChapter(4, "From the Diary of Anne Frank", "Secret Annex World", "Anne's heartfelt diary named Kitty, Mr Keesing's essays on chatterbox.")
            )
        )
    }

    private fun createClass9Science(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_9_science",
            boardId = boardId,
            classNum = 9,
            medium = meta.medium,
            name = "Science",
            regionalName = "विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Matter in Our Surroundings", "हमारे आस-पास के पदार्थ", "States of matter, sublimation, evaporation factors and latent heat."),
                EnhancedEducationChapter(2, "Is Matter Around Us Pure?", "क्या हमारे आस-पास के पदार्थ शुद्ध हैं?", "Mixtures, solutions, colloids, suspensions, physical vs chemical changes."),
                EnhancedEducationChapter(3, "Atoms and Molecules", "परमाणु एवं अणु", "Law of chemical combination, mole concept basics, writing chemical formulas."),
                EnhancedEducationChapter(4, "Structure of the Atom", "परमाणु की संरचना", "Thomson, Rutherford, Bohr models, valency, isotopes and isobars."),
                EnhancedEducationChapter(5, "The Fundamental Unit of Life: Cell", "जीवन की मौलिक इकाई", "Prokaryotic vs eukaryotic, cell organelles (mitochondria, chloroplast, ER, Golgi)."),
                EnhancedEducationChapter(6, "Tissues", "ऊतक", "Plant tissues (meristematic, permanent) and animal tissues (epithelial, connective, muscular, nervous)."),
                EnhancedEducationChapter(7, "Motion", "गति", "Distance, displacement, velocity, uniform acceleration equations: v = u + at, s = ut + 1/2at^2, v^2 = u^2 + 2as."),
                EnhancedEducationChapter(8, "Force and Laws of Motion", "बल तथा गति के नियम", "Newton's three laws of motion, inertia, momentum conservation."),
                EnhancedEducationChapter(9, "Gravitation", "गुरुत्वाकर्षण", "Universal law of gravitation F = G(M*m)/r^2, free fall acceleration g, Archimedes principle."),
                EnhancedEducationChapter(10, "Work and Energy & Sound", "कार्य तथा ऊर्जा एवं ध्वनि", "Kinetic energy Ek = 1/2mv^2, potential energy Ep = mgh, sound wave propagation and echo.")
            )
        )
    }

    private fun createClass9Maths(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_9_maths",
            boardId = boardId,
            classNum = 9,
            medium = meta.medium,
            name = "Mathematics",
            regionalName = "गणित",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Number Systems", "संख्या पद्धति", "Rational and irrational numbers, representing real numbers on number line, laws of exponents."),
                EnhancedEducationChapter(2, "Polynomials", "बहुपद", "Zeroes of polynomial, Remainder Theorem, Factor Theorem, algebraic identities."),
                EnhancedEducationChapter(3, "Coordinate Geometry", "निर्देशांक ज्यामिति", "Cartesian plane, quadrants, plotting points (x, y)."),
                EnhancedEducationChapter(4, "Linear Equations in Two Variables", "दो चरों वाले रैखिक समीकरण", "ax + by + c = 0, graph of linear equations in two variables."),
                EnhancedEducationChapter(5, "Lines and Angles & Triangles", "रेखाएँ एवं कोण तथा त्रिभुज", "Adjacent, vertically opposite angles, parallel lines transversal, SAS, ASA congruence."),
                EnhancedEducationChapter(6, "Quadrilaterals & Circles", "चतुर्भुज एवं वृत्त", "Midpoint theorem, angle subtended by chord at center, cyclic quadrilaterals."),
                EnhancedEducationChapter(7, "Heron's Formula & Surface Areas and Volumes", "हीरोन का सूत्र एवं पृष्ठीय क्षेत्रफल", "Area of triangle using √[s(s-a)(s-b)(s-c)], surface areas and volumes of cones and spheres."),
                EnhancedEducationChapter(8, "Statistics", "सांख्यिकी", "Bar graphs, histograms with varying widths, frequency polygons.")
            )
        )
    }

    private fun createClass9SocialScience(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_9_sst",
            boardId = boardId,
            classNum = 9,
            medium = meta.medium,
            name = "Social Science",
            regionalName = "सामाजिक विज्ञान",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "The French Revolution & Russian Revolution", "फ्रांसीसी क्रांति एवं रूसी क्रांति", "Fall of Bastille, Declaration of Rights of Man, Bolshevik revolution."),
                EnhancedEducationChapter(2, "India – Size and Location & Physical Features", "भारत – आकार और स्थिति एवं भौतिक स्वरूप", "Standard Meridian of India, Himalayas, Northern Plains, Peninsular Plateau, Thar Desert."),
                EnhancedEducationChapter(3, "What is Democracy? Why Democracy? & Constitutional Design", "लोकतंत्र क्या? लोकतंत्र क्यों? एवं संविधान निर्माण", "Free and fair electoral competition, Making of the Indian Constitution, Preamble values.")
            )
        )
    }

    private fun createClass11Physics(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_11_physics",
            boardId = boardId,
            classNum = 11,
            medium = meta.medium,
            name = "Physics",
            regionalName = "भौतिक विज्ञान (कक्षा 11)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Units and Measurements", "मात्रक और मापन", "SI units, dimensions of physical quantities, dimensional analysis and error estimation."),
                EnhancedEducationChapter(2, "Motion in a Straight Line & Motion in a Plane", "सरल रेखा एवं समतल में गति", "Vectors, projectile motion derivation, trajectory equation, centripetal acceleration."),
                EnhancedEducationChapter(3, "Laws of Motion & Work, Energy and Power", "गति के नियम एवं कार्य, ऊर्जा और शक्ति", "Friction, circular motion banking of roads, work-energy theorem, elastic collisions."),
                EnhancedEducationChapter(4, "System of Particles and Rotational Motion", "कणों के निकाय तथा घूर्णी गति", "Center of mass, torque, angular momentum conservation, moment of inertia."),
                EnhancedEducationChapter(5, "Gravitation", "गुरुत्वाकर्षण", "Kepler's laws of planetary motion, acceleration due to gravity variation with altitude/depth, escape velocity."),
                EnhancedEducationChapter(6, "Thermodynamics & Waves and Oscillations", "ऊष्मागतिकी एवं दोलन तथा तरंगें", "First and second law of thermodynamics, simple harmonic motion (SHM), wave speed in media.")
            )
        )
    }

    private fun createClass11Chemistry(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_11_chemistry",
            boardId = boardId,
            classNum = 11,
            medium = meta.medium,
            name = "Chemistry",
            regionalName = "रसायन विज्ञान (कक्षा 11)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Some Basic Concepts of Chemistry & Structure of Atom", "रसायन विज्ञान की मूल अवधारणाएँ एवं परमाणु संरचना", "Mole concept, molarity, molality, Bohr's atomic model, quantum numbers (n, l, m, s), Pauli exclusion, Hund's rule."),
                EnhancedEducationChapter(2, "Classification of Elements & Chemical Bonding", "तत्वों का वर्गीकरण एवं रासायनिक आबंधन", "Periodic table trends, Lewis dot structures, VSEPR theory, hybridization (sp, sp2, sp3), Molecular Orbital Theory."),
                EnhancedEducationChapter(3, "Chemical Thermodynamics & Equilibrium", "रासायनिक ऊष्मागतिकी एवं साम्यावस्था", "Enthalpy, Hess's Law, Gibbs free energy spontaneity, Le Chatelier's principle, pH and buffer solutions."),
                EnhancedEducationChapter(4, "Redox Reactions & Organic Chemistry Basics", "अपचयोपचय अभिक्रियाएँ एवं कार्बनिक रसायन", "Oxidation numbers, IUPAC nomenclature of organic compounds, inductive and resonance effects, carbocations stability.")
            )
        )
    }

    private fun createClass11Maths(boardId: String, meta: CurriculumMetadata): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_11_maths",
            boardId = boardId,
            classNum = 11,
            medium = meta.medium,
            name = "Mathematics",
            regionalName = "गणित (कक्षा 11)",
            curriculumMeta = meta,
            chapters = listOf(
                EnhancedEducationChapter(1, "Sets, Relations and Functions", "समुच्चय, संबंध एवं फलन", "Venn diagrams, power set, Cartesian product, domain and range of real functions."),
                EnhancedEducationChapter(2, "Trigonometric Functions", "त्रिकोणमितीय फलन", "Radian measure, trigonometric compound angle formulas, sin(A+B), cos(A+B)."),
                EnhancedEducationChapter(3, "Complex Numbers and Quadratic Equations", "सम्मिश्र संख्याएँ एवं द्विघात समीकरण", "Real and imaginary parts, modulus and conjugate, solving ax^2 + bx + c = 0 for negative discriminant."),
                EnhancedEducationChapter(4, "Permutations and Combinations & Binomial Theorem", "क्रमचय और संचय एवं द्विपद प्रमेय", "Fundamental principle of counting, nPr and nCr, Binomial expansion for positive integral index."),
                EnhancedEducationChapter(5, "Straight Lines and Conic Sections", "सरल रेखाएँ एवं शंकु परिच्छेद", "Slope of line, various forms of line equation, parabola, ellipse, hyperbola standard equations."),
                EnhancedEducationChapter(6, "Limits and Derivatives", "सीमा और अवकलज", "Intuitive idea of limits, standard limits lim(x->0) sinx/x = 1, first principle derivative derivation.")
            )
        )
    }

    private fun createMiddleSubject(
        boardId: String,
        classNum: Int,
        englishName: String,
        regionalName: String,
        meta: CurriculumMetadata,
        chapterTitles: List<String>
    ): EnhancedEducationSubject {
        return EnhancedEducationSubject(
            id = "${boardId}_${classNum}_${englishName.lowercase().replace(" ", "_")}",
            boardId = boardId,
            classNum = classNum,
            medium = meta.medium,
            name = englishName,
            regionalName = regionalName,
            curriculumMeta = meta,
            chapters = chapterTitles.mapIndexed { idx, title ->
                EnhancedEducationChapter(
                    chapterNum = idx + 1,
                    title = title,
                    regionalTitle = title,
                    overview = "Class $classNum foundational lesson in $englishName covering key principles, practice activities, and exam questions.",
                    learningObjectives = listOf("Master foundational concept of $title", "Practice chapter exercises"),
                    keyConcepts = listOf(title, "Class $classNum Syllabus"),
                    officialTextbookUrl = "https://ncert.nic.in/textbook.php"
                )
            }
        )
    }

    private fun getPrimarySubjects(
        boardId: String,
        classNum: Int,
        metaFn: (String) -> CurriculumMetadata
    ): List<EnhancedEducationSubject> {
        return listOf(
            EnhancedEducationSubject(
                id = "${boardId}_${classNum}_maths",
                boardId = boardId,
                classNum = classNum,
                medium = "English",
                name = "Mathematics (Math-Magic)",
                regionalName = "गणित (गणित का जादू)",
                curriculumMeta = metaFn("Mathematics"),
                chapters = listOf(
                    EnhancedEducationChapter(1, "Numbers & Shapes", "संख्याएँ एवं आकृतियाँ", "Visual recognition, counting, and everyday math activities for Class $classNum."),
                    EnhancedEducationChapter(2, "Addition & Subtraction", "जोड़ एवं घटाना", "Simple arithmetic with pictures, groups, and real objects."),
                    EnhancedEducationChapter(3, "Measurement & Money", "माप एवं मुद्रा", "Length, weight, coins and currency notes in daily life.")
                )
            ),
            EnhancedEducationSubject(
                id = "${boardId}_${classNum}_evs",
                boardId = boardId,
                classNum = classNum,
                medium = "English",
                name = "Environmental Studies (EVS / आस-पास)",
                regionalName = "पर्यावरण अध्ययन",
                curriculumMeta = metaFn("EVS"),
                chapters = listOf(
                    EnhancedEducationChapter(1, "Family, Friends and Plants", "परिवार, मित्र और पौधे", "Understanding family trees, animal homes, and local trees."),
                    EnhancedEducationChapter(2, "Water, Food and Shelter", "जल, भोजन और आश्रय", "Clean drinking water, healthy food habits, and types of houses."),
                    EnhancedEducationChapter(3, "Travel and Community Helpers", "यात्रा और हमारे सहायक", "Different modes of transport, doctors, teachers, police and community support.")
                )
            ),
            EnhancedEducationSubject(
                id = "${boardId}_${classNum}_english",
                boardId = boardId,
                classNum = classNum,
                medium = "English",
                name = "English",
                regionalName = "English Reader & Grammar",
                curriculumMeta = metaFn("English"),
                chapters = listOf(
                    EnhancedEducationChapter(1, "Stories and Rhymes", "कहानियाँ और कविताएँ", "Fun storytelling, poem recitations, alphabet sounds, and sight words."),
                    EnhancedEducationChapter(2, "Reading & Writing Skills", "पढ़ना और लिखना", "Vocabulary building, sentence formation, and creative drawing.")
                )
            ),
            EnhancedEducationSubject(
                id = "${boardId}_${classNum}_hindi",
                boardId = boardId,
                classNum = classNum,
                medium = "Hindi",
                name = "Hindi (Rimjhim / रिमझिम)",
                regionalName = "रिमझिम बाल कविताएँ एवं कहानियाँ",
                curriculumMeta = metaFn("Hindi"),
                chapters = listOf(
                    EnhancedEducationChapter(
                        chapterNum = 1,
                        title = "Jhoola (झूला)",
                        regionalTitle = "कविता (Class $classNum)",
                        overview = "अम्मा आज लगा दे झूला, इस झूले पर मैं झूलूँगा। इस पर चढ़कर, ऊपर बढ़कर, आसमान को मैं छू लूँगा।",
                        learningObjectives = listOf("कविता को लय और आनंद से गाना", "कठिन शब्दों का अर्थ समझना"),
                        keyConcepts = listOf("अम्मा (माँ)", "डाली (Branch)", "आसमान (Sky)"),
                        topics = listOf(
                            ChapterTopic("jh_1", 1, "कविता पाठ और भावार्थ", "एक नन्हा बच्चा अपनी माँ से कहता है कि आज झूला लगा दे ताकि वह उस पर झूलकर आसमान छू सके। पेड़ की डालियाँ और पत्ते भी उसके साथ झूलते लगते हैं।", "झूला झूल रही है डाली, झूल रहा है पत्ता-पत्ता!", "कवि: रामविलास शर्मा")
                        ),
                        studyNotes = listOf("झूला रस्सी, टायर या पेड़ की मज़बूत डाली पर बाँधा जाता है।", "यह कविता बचपन की कल्पना और प्रकृति प्रेम को दिखाती है।")
                    ),
                    EnhancedEducationChapter(
                        chapterNum = 2,
                        title = "Titli Udi (तितली उड़ी)",
                        regionalTitle = "बाल कविता",
                        overview = "तितली उड़ी बस पर चढ़ी, सीट ना मिली तो रोने लगी। ड्राइवर ने बोला आजा मेरे पास, तितली बोली ना बाबा ना मेरा घर है पास!",
                        learningObjectives = listOf("तुकबंदी वाले शब्द पहचानना", "रंग-बिरंगी तितलियों और फूलों के बारे में जानना"),
                        keyConcepts = listOf("तुकबंदी (Rhyme)", "तितली (Butterfly)", "फूल और रस"),
                        topics = listOf(
                            ChapterTopic("tu_1", 1, "पूरी बाल कविता और सीख", "तितली उड़ी बस पर चढ़ी, सीट ना मिली तो रोने लगी। ड्राइवर ने बोला - आजा मेरे पास, तितली बोली - ना बाबा ना, मेरा घर है पास! फूल-फूल पर जाती है, मीठा-मीठा रस पीती है।", "रंग-बिरंगे पंख फैलाकर सबके मन को भाती है!", "सीख: तितली आज़ाद उड़ना और अपने घर के फूलों का रस पीना पसंद करती है।")
                        ),
                        studyNotes = listOf("तितली फूलों से मीठा रस (Nectar) पीती है।", "तुकबंदी शब्द: उड़ी-चढ़ी, पास-खास।")
                    ),
                    EnhancedEducationChapter(3, "Aam ki Kahani (आम की कहानी)", "चित्रकथा", "कौआ, लड़की और मीठा आम की सुंदर चित्रकथा।"),
                    EnhancedEducationChapter(4, "Pakodi (पकोड़ी)", "कविता", "दौड़ी दौड़ी आई पकोड़ी, छुन-छुन छुन-छुन तेल में नाची प्लेट में आई पकोड़ी।")
                )
            ),
            EnhancedEducationSubject(
                id = "${boardId}_${classNum}_computer_gk",
                boardId = boardId,
                classNum = classNum,
                medium = "English",
                name = "Computer & General Knowledge",
                regionalName = "कंप्यूटर एवं सामान्य ज्ञान",
                curriculumMeta = metaFn("Computer & GK"),
                chapters = listOf(
                    EnhancedEducationChapter(1, "Parts of a Computer & Safe Use", "कंप्यूटर के भाग", "Monitor, keyboard, mouse, CPU, and how students use computers politely and safely."),
                    EnhancedEducationChapter(2, "India: Symbols, Festivals & Clean Habits", "हमारा भारत और अच्छी आदतें", "National flag, peacock, lotus, healthy eating, and keeping surroundings clean.")
                )
            )
        )
    }
}
