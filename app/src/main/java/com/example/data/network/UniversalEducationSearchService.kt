package com.example.data.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val EDU_SEARCH_TAG = "UniversalEduSearch"

data class EducationalTopicSample(
    val title: String,
    val category: String, // e.g., "Bal Kavita / Hindi Poem", "Live Internet Knowledge", "Free Dictionary"
    val sampleText: String,
    val explanation: String,
    val keyTakeaways: List<String>,
    val youtubeVideoUrl: String,
    val officialPortalUrl: String,
    val solutionsUrl: String,
    val articleUrl: String? = null,
    val thumbnailUrl: String? = null,
    val sourceLabel: String = "WebNexus Curated",
    val isLiveFromInternet: Boolean = false
)

object UniversalEducationSearchService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    // Curated instant study samples (available even offline) for high-frequency poems & core concepts
    private val bundledSamples = mapOf(
        "titli udi" to EducationalTopicSample(
            title = "तितली उड़ी (Titli Udi - Popular Bal Kavita)",
            category = "Bal Kavita / Hindi Poem",
            sampleText = """
                तितली उड़ी बस पर चढ़ी,
                सीट ना मिली तो रोने लगी।

                ड्राइवर ने बोला - "आजा मेरे पास",
                तितली बोली - "ना बाबा ना, मेरा घर है पास!"

                फूल-फूल पर जाती है,
                मीठा-मीठा रस पीती है,
                रंग-बिरंगे पंख फैलाकर,
                सबके मन को भाती है!
            """.trimIndent(),
            explanation = "यह भारत की सबसे लोकप्रिय बाल कविताओं में से एक है। यह छोटे बच्चों को लय, तुकबंदी (rhyme), रंगों और तितली की आज़ाद प्रकृति से जोड़ती है।",
            keyTakeaways = listOf(
                "तुकबंदी (Rhyme): उड़ी - चढ़ी, रोने लगी - सोने लगी, पास - खास",
                "शब्द अर्थ: पंख (Wings), रस (Nectar), भाती (Liked by all)",
                "गतिविधि: रंग-बिरंगी तितली का चित्र बनाकर 5 रंगों के नाम लिखें"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=titli+udi+bus+par+chadhi+animated+hindi+poem+for+kids",
            officialPortalUrl = "https://diksha.gov.in/explore?query=titli+udi",
            solutionsUrl = "https://www.google.com/search?q=titli+udi+bal+kavita+worksheet+and+lyrics",
            sourceLabel = "WebNexus Bal Kavita + Live Video Links"
        ),
        "jhoola" to EducationalTopicSample(
            title = "झूला (Jhoola - NCERT Class 1 Rimjhim)",
            category = "Hindi Rimjhim / NCERT Class 1",
            sampleText = """
                अम्मा आज लगा दे झूला,
                इस झूले पर मैं झूलूँगा।
                इस पर चढ़कर, ऊपर बढ़कर,
                आसमान को मैं छू लूँगा।

                झूला झूल रही है डाली,
                झूल रहा है पत्ता-पत्ता,
                इस झूले पर बड़ा मज़ा है,
                चल दिल्ली, ले चल कलकत्ता!
            """.trimIndent(),
            explanation = "कक्षा 1 NCERT रिमझिम का पहला पाठ, जिसमें बच्चा माँ से झूला लगाने की जिद करता है और कल्पना में आसमान छूने निकल पड़ता है।",
            keyTakeaways = listOf(
                "कवि: रामविलास शर्मा",
                "कठिन शब्द: अम्मा (माँ), डाली (पेड़ की शाखा), आसमान (आकाश)",
                "अभ्यास: किन-किन चीज़ों पर झूला झूल सकते हो? (टायर, डाली, रस्सी)"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=NCERT+Class+1+Hindi+Chapter+1+Jhoola+animated+poem",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=NCERT+Class+1+Hindi+Jhoola+question+answers",
            sourceLabel = "NCERT Class 1 Curated Lesson"
        ),
        "machli jal ki rani" to EducationalTopicSample(
            title = "मछली जल की रानी है (Machli Jal Ki Rani Hai)",
            category = "Bal Kavita / Hindi Nursery-Class 1",
            sampleText = """
                मछली जल की रानी है,
                जीवन उसका पानी है।
                हाथ लगाओ तो डर जाएगी,
                बाहर निकालो तो मर जाएगी।
                पानी में डालो तो तैर जाएगी,
                सारा दाना खा जाएगी!
            """.trimIndent(),
            explanation = "छोटे बच्चों के लिए प्रसिद्ध कविता जो बताती है कि मछली पानी में ही सांस लेती है (गलफड़ों / Gills से) और पानी जीवों का जीवन आधार है।",
            keyTakeaways = listOf(
                "विज्ञान सीख: मछली पानी में अपने गलफड़ों (Gills) की मदद से सांस लेती है",
                "तुकबंदी: रानी - पानी, डर जाएगी - मर जाएगी",
                "संदेश: जल बचाओ, जलीय जीवों की रक्षा करें"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=machli+jal+ki+rani+hai+hindi+poem+animated",
            officialPortalUrl = "https://diksha.gov.in/explore?query=machli+jal+ki+rani",
            solutionsUrl = "https://www.google.com/search?q=machli+jal+ki+rani+hai+poem+meaning+for+kids",
            sourceLabel = "WebNexus Bal Kavita"
        ),
        "quadratic equation" to EducationalTopicSample(
            title = "द्विघात समीकरण (Quadratic Equations - Class 10)",
            category = "Class 10 Mathematics",
            sampleText = """
                मानक रूप (Standard Form): ax² + bx + c = 0  (जहाँ a ≠ 0)

                श्रीधराचार्य / द्विघाती सूत्र (Quadratic Formula):
                x = (-b ± √(b² - 4ac)) / (2a)

                विविक्तकर (Discriminant D) = b² - 4ac
                • D > 0 → दो भिन्न वास्तविक मूल (2 distinct real roots)
                • D = 0 → दो बराबर वास्तविक मूल (x = -b / 2a)
                • D < 0 → कोई वास्तविक मूल नहीं (No real roots)
            """.trimIndent(),
            explanation = "द्विघात समीकरण वह बहुपद समीकरण है जिसकी अधिकतम घात 2 होती है। बोर्ड परीक्षा में गुणनखंड विधि और विविक्तकर D वाले प्रश्न हमेशा पूछे जाते हैं।",
            keyTakeaways = listOf(
                "उदाहरण: x² - 5x + 6 = 0 ⇒ (x - 2)(x - 3) = 0 ⇒ x = 2, 3",
                "बराबर मूल की शर्त: b² - 4ac = 0",
                "Board Exam Tip: पहले हमेशा a, b, c का मान लिखकर D निकालें"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=Class+10+Quadratic+Equations+full+chapter+one+shot+animated",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=Class+10+Quadratic+Equations+NCERT+solutions+step+by+step",
            sourceLabel = "NCERT Class 10 Formula Sheet"
        ),
        "photosynthesis" to EducationalTopicSample(
            title = "प्रकाश संश्लेषण (Photosynthesis - Class 7 & 10 Science)",
            category = "Biology / Science Concept",
            sampleText = """
                संतुलित रासायनिक समीकरण (Balanced Equation):
                6CO₂ + 12H₂O ──(Sunlight / Chlorophyll)──▶ C₆H₁₂O₆ + 6O₂ + 6H₂O

                आवश्यक 4 घटक:
                1. सूर्य का प्रकाश (Sunlight)
                2. क्लोरोफिल (पत्तों का हरा रंग)
                3. कार्बन डाइऑक्साइड (रंध्र / Stomata से)
                4. जल (जड़ों से Xylem द्वारा)
            """.trimIndent(),
            explanation = "वह जैविक प्रक्रिया जिससे हरे पौधे सूर्य के प्रकाश और क्लोरोफिल की मदद से CO₂ और पानी को ग्लूकोज (भोजन) और ऑक्सीजन में बदलते हैं।",
            keyTakeaways = listOf(
                "Stomata (रंध्र): पत्तों के छोटे छिद्र जिनसे गैस का आदान-प्रदान होता है",
                "उत्पाद: Glucose (भोजन) और Oxygen (सांस लेने की गैस)",
                "रात में पौधे प्रकाश संश्लेषण नहीं करते, केवल श्वसन करते हैं"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=photosynthesis+explained+in+hindi+class+10+animated",
            officialPortalUrl = "https://diksha.gov.in/explore?query=photosynthesis",
            solutionsUrl = "https://www.google.com/search?q=photosynthesis+ncert+class+10+questions+answers",
            sourceLabel = "NCERT Science Concept"
        ),
        "ohm's law" to EducationalTopicSample(
            title = "ओम का नियम (Ohm's Law - Class 10 & 12 Physics)",
            category = "Physics Formula & Lab Concept",
            sampleText = """
                ओम का नियम: स्थिर तापमान पर किसी चालक में प्रवाहित धारा (I), उसके सिरों के बीच विभवांतर (V) के समानुपाती होती है।

                सूत्र:  V = I × R
                जहाँ:
                • V = विभवांतर (Potential Difference) — मात्रक: Volt (V)
                • I = विद्युत धारा (Current) — मात्रक: Ampere (A)
                • R = प्रतिरोध (Resistance) — मात्रक: Ohm (Ω)
            """.trimIndent(),
            explanation = "V-I ग्राफ हमेशा एक सीधी रेखा (Straight Line) होता है जिसकी ढलान (Slope) चालक का प्रतिरोध R बताती है।",
            keyTakeaways = listOf(
                "R = ρ × (L / A) — लंबाई बढ़ने पर प्रतिरोध बढ़ता है, मोटाई बढ़ने पर घटता है",
                "श्रेणी क्रम (Series): R_total = R₁ + R₂ + R₃",
                "समानांतर क्रम (Parallel): 1/R_total = 1/R₁ + 1/R₂ + 1/R₃"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=ohms+law+class+10+physics+hindi+animation",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=ohms+law+numericals+class+10+ncert",
            sourceLabel = "NCERT Physics Concept"
        ),
        "newton's laws" to EducationalTopicSample(
            title = "न्यूटन के गति के नियम (Newton's Laws of Motion)",
            category = "Class 9 & 11 Physics",
            sampleText = """
                1. प्रथम नियम (जड़त्व / Inertia): कोई वस्तु स्थिर है तो स्थिर रहेगी, गति में है तो गति में रहेगी जब तक बाहरी बल न लगे।
                2. द्वितीय नियम (F = m × a): संवेग परिवर्तन की दर लगाए गए बल के समानुपाती होती है। (1 Newton = 1 kg·m/s²)
                3. तृतीय नियम (Action-Reaction): प्रत्येक क्रिया के बराबर और विपरीत प्रतिक्रिया होती है (जैसे रॉकेट का उड़ना, नाव से कूदना)।
            """.trimIndent(),
            explanation = "सर आइज़ैक न्यूटन द्वारा दिए गए ये तीन नियम रोज़मर्रा के जीवन में बस के अचानक रुकने, क्रिकेट बॉल कैच करने और रॉकेट लॉन्चिंग तक हर जगह लागू होते हैं।",
            keyTakeaways = listOf(
                "Seat belt लगाना जड़त्व (1st Law) से सुरक्षा के लिए जरूरी है",
                "क्रिकेट खिलाड़ी कैच पकड़ते समय हाथ पीछे खींचता है ताकि समय बढ़े और बल कम हो (2nd Law)",
                "रॉकेट का ऊपर उड़ना और बंदूक का पीछे झटका मारना (3rd Law)"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=newtons+laws+of+motion+class+9+11+hindi+animated",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=newtons+laws+of+motion+questions+answers+ncert",
            sourceLabel = "NCERT Physics Concept"
        )
    )

    /**
     * Performs genuine ZERO-API-KEY live educational lookup on the internet:
     * 1. Checks curated rich Hindi/English poems & formulas (works even offline).
     * 2. Queries Wikipedia Live Search + PageImages + Extracts API (en / hi / pa).
     * 3. Queries Free Dictionary API for English vocabulary / single-word terms.
     * 4. Queries DuckDuckGo Instant Answer API + generates NCERT/DIKSHA/YouTube URLs.
     */
    suspend fun searchTopicLive(
        rawQuery: String,
        preferredLanguage: String = "English"
    ): EducationalTopicSample = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isBlank()) {
            return@withContext findTopicSample("")
        }
        val lower = query.lowercase()
        val encoded = URLEncoder.encode(query, "UTF-8")

        // 1. Check exact/close match in rich bundled samples (like "titli udi", "jhoola", etc.)
        val bundledMatch = bundledSamples.entries.firstOrNull { (key, _) ->
            lower == key || lower.contains(key) || (lower.length >= 4 && key.contains(lower))
        }?.value

        // If it's a Bal Kavita / instant poem that doesn't exist nicely as a Wikipedia science article, return immediately + enrich links
        if (bundledMatch != null && bundledMatch.category.contains("Poem", ignoreCase = true)) {
            return@withContext bundledMatch
        }

        val liveResult = withTimeoutOrNull(7_000L) {
            coroutineScope {
                val wikiEnDeferred = async { fetchWikipediaTopic(query, "en") }
                val wikiHiDeferred = if (containsDevanagari(query) || preferredLanguage.contains("Hindi", ignoreCase = true)) {
                    async { fetchWikipediaTopic(query, "hi") }
                } else null
                val wikiPaDeferred = if (containsGurmukhi(query) || preferredLanguage.contains("Punjabi", ignoreCase = true)) {
                    async { fetchWikipediaTopic(query, "pa") }
                } else null
                val dictDeferred = if (!query.contains(" ") && query.all { it.isLetter() }) {
                    async { fetchDictionaryDefinition(query) }
                } else null
                val ddgDeferred = async { fetchDuckDuckGoEdu(query) }

                val wikiPa = wikiPaDeferred?.await()
                val wikiHi = wikiHiDeferred?.await()
                val wikiEn = wikiEnDeferred.await()
                val dictHit = dictDeferred?.await()
                val ddgHit = ddgDeferred.await()

                // Pick strongest live educational match
                val chosenWiki = when {
                    containsGurmukhi(query) && wikiPa != null -> wikiPa
                    containsDevanagari(query) && wikiHi != null -> wikiHi
                    wikiEn != null && isGoodTopicMatch(query, wikiEn.title, wikiEn.extract) -> wikiEn
                    wikiHi != null -> wikiHi
                    wikiEn != null -> wikiEn
                    else -> null
                }

                when {
                    bundledMatch != null && chosenWiki != null -> {
                        // Combine offline structured equations with live Wikipedia illustration & link
                        bundledMatch.copy(
                            thumbnailUrl = chosenWiki.thumbnailUrl ?: bundledMatch.thumbnailUrl,
                            articleUrl = chosenWiki.pageUrl,
                            isLiveFromInternet = true,
                            sourceLabel = "${bundledMatch.sourceLabel} + Live Wikipedia"
                        )
                    }
                    chosenWiki != null -> {
                        val extraPoints = buildList {
                            if (dictHit != null) {
                                add("Word Meaning: ${dictHit.definition}")
                            }
                            add("Source: Live Wikipedia (${chosenWiki.langCode.uppercase()}) Knowledge Base")
                            add("Read NCERT / DIKSHA syllabus lessons & watch video lectures below")
                        }
                        EducationalTopicSample(
                            title = chosenWiki.title,
                            category = "Live Internet Encyclopedia (${chosenWiki.langCode.uppercase()})",
                            sampleText = chosenWiki.extract,
                            explanation = dictHit?.example?.let { "Dictionary Example: \"$it\"\n\nFetched live without any paid API key directly from open educational encyclopedia." }
                                ?: "Live verified topic summary fetched directly from open internet encyclopedia. Tap 'Read Full Article' to study complete details inside WebNexus.",
                            keyTakeaways = extraPoints,
                            youtubeVideoUrl = "https://www.youtube.com/results?search_query=$encoded+explanation+class+lecture+hindi+english",
                            officialPortalUrl = "https://diksha.gov.in/explore?query=$encoded",
                            solutionsUrl = "https://www.google.com/search?q=$encoded+NCERT+notes+questions+answers",
                            articleUrl = chosenWiki.pageUrl,
                            thumbnailUrl = chosenWiki.thumbnailUrl,
                            sourceLabel = "Live Internet • Wikipedia (${chosenWiki.langCode})",
                            isLiveFromInternet = true
                        )
                    }
                    dictHit != null -> {
                        EducationalTopicSample(
                            title = "${dictHit.word} (${dictHit.partOfSpeech})",
                            category = "Live Dictionary & Vocabulary",
                            sampleText = "${dictHit.phonetic}\n\nDefinition: ${dictHit.definition}" +
                                (dictHit.example?.let { "\n\nExample: \"$it\"" } ?: ""),
                            explanation = "Live English vocabulary & grammar definition fetched directly from Free Dictionary API.",
                            keyTakeaways = listOf(
                                "Part of Speech: ${dictHit.partOfSpeech}",
                                "Improve pronunciation and sentence writing",
                                "Search Hindi/Punjabi meaning or video lesson below"
                            ),
                            youtubeVideoUrl = "https://www.youtube.com/results?search_query=$encoded+meaning+and+grammar+in+hindi",
                            officialPortalUrl = "https://diksha.gov.in/explore?query=$encoded",
                            solutionsUrl = "https://www.google.com/search?q=$encoded+meaning+in+hindi+examples",
                            articleUrl = "https://en.wiktionary.org/wiki/$encoded",
                            sourceLabel = "Live Internet • Free Dictionary",
                            isLiveFromInternet = true
                        )
                    }
                    ddgHit != null -> ddgHit
                    else -> null
                }
            }
        }

        liveResult ?: bundledMatch ?: findTopicSample(query)
    }

    /**
     * Synchronous quick lookup for offline fallback or instant preview.
     */
    fun findTopicSample(query: String): EducationalTopicSample {
        val q = query.trim().lowercase()
        for ((key, sample) in bundledSamples) {
            if (q.isNotBlank() && (q.contains(key) || key.contains(q))) {
                return sample
            }
        }

        val cleanQuery = query.trim().ifBlank { "NCERT Science" }
        val encodedQuery = URLEncoder.encode(cleanQuery, "UTF-8")
        return EducationalTopicSample(
            title = cleanQuery.replaceFirstChar { it.uppercase() },
            category = "Smart Educational Discovery",
            sampleText = """
                Topic: "$cleanQuery"

                Direct NCERT / DIKSHA / YouTube study links are ready below. Check your internet connection to load live Wikipedia encyclopedia summaries & illustrations automatically.
            """.trimIndent(),
            explanation = "Use the buttons below to watch full animated video explanations, browse DIKSHA official lessons, or search solved questions.",
            keyTakeaways = listOf(
                "Official NCERT Textbooks & DIKSHA Digital Content",
                "One-Shot Animated Video Lectures (Hindi / English / Punjabi)",
                "Step-by-step Practice Solutions"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=$encodedQuery+lesson+explanation+in+hindi+full+chapter",
            officialPortalUrl = "https://diksha.gov.in/explore?query=$encodedQuery",
            solutionsUrl = "https://www.google.com/search?q=$encodedQuery+NCERT+solutions+study+notes",
            articleUrl = "https://en.wikipedia.org/wiki/Special:Search?search=$encodedQuery",
            sourceLabel = "Smart Educational Router",
            isLiveFromInternet = false
        )
    }

    private fun fetchWikipediaTopic(query: String, langCode: String): WikiTopicPayload? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://$langCode.wikipedia.org/w/api.php?action=query" +
            "&generator=search&gsrsearch=$encoded&gsrlimit=3" +
            "&prop=extracts|pageimages|info&exintro=1&explaintext=1&exsentences=5" +
            "&pithumbsize=500&inprop=url&format=json&redirects=1"
        val body = executeJsonGet(url) ?: return null
        return parseWikipediaTopicJson(body, langCode)
    }

    private fun fetchDictionaryDefinition(word: String): DictionaryPayload? {
        val encoded = URLEncoder.encode(word.trim(), "UTF-8")
        val body = executeJsonGet("https://api.dictionaryapi.dev/api/v2/entries/en/$encoded") ?: return null
        return parseDictionaryJson(body)
    }

    private fun fetchDuckDuckGoEdu(query: String): EducationalTopicSample? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = executeJsonGet("https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1")
            ?: return null
        return parseDuckDuckGoEduJson(body, query)
    }

    private fun executeJsonGet(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "WebNexusEducation/1.0 (https://github.com/mohammadsalam7489-bot/Webnexus-)"
                )
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            }
        } catch (e: Exception) {
            Log.w(EDU_SEARCH_TAG, "Edu live search failed for $url: ${e.message}")
            null
        }
    }

    private fun containsDevanagari(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun containsGurmukhi(text: String): Boolean =
        text.any { it in '\u0A00'..'\u0A7F' }

    private fun isGoodTopicMatch(query: String, title: String, extract: String): Boolean {
        val qTokens = query.lowercase().split(Regex("\\s+")).filter { it.length >= 3 }
        if (qTokens.isEmpty()) return extract.length >= 40
        val combined = "$title $extract".lowercase()
        return qTokens.any { combined.contains(it) } && extract.length >= 30
    }

    data class WikiTopicPayload(
        val title: String,
        val extract: String,
        val pageUrl: String,
        val thumbnailUrl: String?,
        val langCode: String
    )

    data class DictionaryPayload(
        val word: String,
        val phonetic: String,
        val partOfSpeech: String,
        val definition: String,
        val example: String?
    )

    @Suppress("UNCHECKED_CAST")
    fun parseWikipediaTopicJson(rawJson: String, langCode: String = "en"): WikiTopicPayload? {
        return try {
            val root = SimpleJsonParser(rawJson).parse() as? Map<String, Any?> ?: return null
            val query = root["query"] as? Map<String, Any?> ?: return null
            val pages = query["pages"] as? Map<String, Any?> ?: return null
            val candidates = mutableListOf<Pair<Int, WikiTopicPayload>>()
            for ((_, value) in pages) {
                val page = value as? Map<String, Any?> ?: continue
                val title = (page["title"] as? String)?.trim().orEmpty()
                val extract = (page["extract"] as? String)?.trim().orEmpty()
                val fullUrl = (page["fullurl"] as? String)?.trim().orEmpty()
                val thumbObj = page["thumbnail"] as? Map<String, Any?>
                val thumb = (thumbObj?.get("source") as? String)?.trim()?.ifBlank { null }
                val index = (page["index"] as? Number)?.toInt() ?: 99
                if (title.isNotBlank() && extract.isNotBlank() && !extract.contains("may refer to:", ignoreCase = true)) {
                    candidates += index to WikiTopicPayload(
                        title = title,
                        extract = extract.take(650),
                        pageUrl = fullUrl.ifBlank { "https://$langCode.wikipedia.org/wiki/${URLEncoder.encode(title.replace(" ", "_"), "UTF-8")}" },
                        thumbnailUrl = thumb,
                        langCode = langCode
                    )
                }
            }
            candidates.minByOrNull { it.first }?.second
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun parseDictionaryJson(rawJson: String): DictionaryPayload? {
        return try {
            val arr = SimpleJsonParser(rawJson).parse() as? List<Any?> ?: return null
            val first = arr.firstOrNull() as? Map<String, Any?> ?: return null
            val word = (first["word"] as? String)?.trim().orEmpty()
            val phonetic = (first["phonetic"] as? String)?.trim().orEmpty()
            val meanings = first["meanings"] as? List<Any?> ?: return null
            val meaning0 = meanings.firstOrNull() as? Map<String, Any?> ?: return null
            val pos = (meaning0["partOfSpeech"] as? String)?.trim().orEmpty()
            val defs = meaning0["definitions"] as? List<Any?> ?: return null
            val def0 = defs.firstOrNull() as? Map<String, Any?> ?: return null
            val defText = (def0["definition"] as? String)?.trim().orEmpty()
            val example = (def0["example"] as? String)?.trim()?.ifBlank { null }
            if (word.isBlank() || defText.isBlank()) return null
            DictionaryPayload(
                word = word.replaceFirstChar { it.uppercase() },
                phonetic = phonetic,
                partOfSpeech = pos.ifBlank { "word" },
                definition = defText,
                example = example
            )
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun parseDuckDuckGoEduJson(rawJson: String, query: String): EducationalTopicSample? {
        return try {
            val root = SimpleJsonParser(rawJson).parse() as? Map<String, Any?> ?: return null
            val abstractText = (root["AbstractText"] as? String)?.trim().orEmpty()
            val heading = (root["Heading"] as? String)?.trim().orEmpty()
            val abstractUrl = (root["AbstractURL"] as? String)?.trim().orEmpty()
            val abstractSource = (root["AbstractSource"] as? String)?.trim().orEmpty()
            val image = (root["Image"] as? String)?.trim().orEmpty().let {
                if (it.startsWith("/")) "https://duckduckgo.com$it" else it
            }.ifBlank { null }

            if (abstractText.length < 30) return null
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            EducationalTopicSample(
                title = heading.ifBlank { query.trim().replaceFirstChar { it.uppercase() } },
                category = "Live Web Knowledge Summary",
                sampleText = abstractText.take(600),
                explanation = "Live concept summary discovered on the web without any paid API key.",
                keyTakeaways = listOf(
                    "Source: ${abstractSource.ifBlank { "Open Web Encyclopedia" }}",
                    "Explore video lessons and NCERT notes below"
                ),
                youtubeVideoUrl = "https://www.youtube.com/results?search_query=$encoded+explanation+hindi+english",
                officialPortalUrl = "https://diksha.gov.in/explore?query=$encoded",
                solutionsUrl = "https://www.google.com/search?q=$encoded+NCERT+notes",
                articleUrl = abstractUrl.ifBlank { null },
                thumbnailUrl = image,
                sourceLabel = "Live Internet • Instant Answer",
                isLiveFromInternet = true
            )
        } catch (_: Exception) {
            null
        }
    }

    private class SimpleJsonParser(private val input: String) {
        private var pos = 0

        fun parse(): Any? {
            skipWhitespace()
            if (pos >= input.length) return null
            return parseValue()
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= input.length) return null
            return when (val ch = input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected char $ch at $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = linkedMapOf<String, Any?>()
            pos++ // '{'
            skipWhitespace()
            if (pos < input.length && input[pos] == '}') {
                pos++
                return map
            }
            while (pos < input.length) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                if (pos < input.length && input[pos] == ':') pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos < input.length && input[pos] == ',') {
                    pos++
                } else if (pos < input.length && input[pos] == '}') {
                    pos++
                    break
                } else {
                    break
                }
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = mutableListOf<Any?>()
            pos++ // '['
            skipWhitespace()
            if (pos < input.length && input[pos] == ']') {
                pos++
                return list
            }
            while (pos < input.length) {
                list += parseValue()
                skipWhitespace()
                if (pos < input.length && input[pos] == ',') {
                    pos++
                } else if (pos < input.length && input[pos] == ']') {
                    pos++
                    break
                } else {
                    break
                }
            }
            return list
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < input.length) {
                val ch = input[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) break
                        when (val esc = input[pos++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 <= input.length) {
                                    val hex = input.substring(pos, pos + 4)
                                    pos += 4
                                    hex.toIntOrNull(16)?.let { sb.append(it.toChar()) }
                                }
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        private fun parseNumber(): Number {
            val start = pos
            while (pos < input.length && input[pos] in "0123456789-+.eE") {
                pos++
            }
            val raw = input.substring(start, pos)
            return raw.toLongOrNull() ?: raw.toDoubleOrNull() ?: 0
        }

        private fun parseBoolean(): Boolean {
            return if (input.startsWith("true", pos)) {
                pos += 4
                true
            } else {
                pos += 5
                false
            }
        }

        private fun parseNull(): Any? {
            pos += 4
            return null
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) {
                pos++
            }
        }
    }
}
