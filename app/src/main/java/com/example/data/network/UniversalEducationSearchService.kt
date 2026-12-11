package com.example.data.network

import java.net.URLEncoder

data class EducationalTopicSample(
    val title: String,
    val category: String, // "Bal Kavita / Rhyme", "Maths Formula", "Science Concept", "Grammar Lesson"
    val sampleText: String,
    val explanation: String,
    val keyTakeaways: List<String>,
    val youtubeVideoUrl: String,
    val officialPortalUrl: String,
    val solutionsUrl: String
)

object UniversalEducationSearchService {

    // Pre-bundled instant learning samples for high-frequency queries like "titli udi"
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
            explanation = "यह भारत की सबसे लोकप्रिय बाल कविताओं में से एक है। यह बच्चों को लय, ताल, हाव-भाव और प्रकृति में तितलियों के सुंदर रंगों से परिचित कराती है।",
            keyTakeaways = listOf(
                "तुकबंदी (Rhyme words): उड़ी - चढ़ी, रोने लगी - सोने लगी, पास - खास",
                "सीख: तितली स्वतंत्र रहना चाहती है और अपने घर से प्यार करती है",
                "गतिविधि: रंगों की पहचान और तितली का सुंदर चित्र बनाना"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=titli+udi+bus+par+chadhi+animated+hindi+poem+for+kids",
            officialPortalUrl = "https://diksha.gov.in/explore?query=titli+udi",
            solutionsUrl = "https://www.google.com/search?q=titli+udi+bal+kavita+worksheet+and+lyrics"
        ),
        "jhoola" to EducationalTopicSample(
            title = "झूला (Jhoola - Class 1 Rimjhim Poem)",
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
            explanation = "कक्षा 1 की पहली कविता जिसमें एक नन्हा बच्चा अपनी माँ से झूला लगाने का आग्रह करता है और आसमान छूने की कल्पना करता है।",
            keyTakeaways = listOf(
                "कवि: रामविलास शर्मा",
                "उमंग और बाल सुलभ कल्पना की सुंदर अभिव्यक्ति",
                "पर्यावरण प्रेम: डाली और पत्तों का भी साथ में झूलना"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=NCERT+Class+1+Hindi+Chapter+1+Jhoola+animated+poem",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=NCERT+Class+1+Hindi+Jhoola+question+answers"
        ),
        "quadratic equation" to EducationalTopicSample(
            title = "द्विघात समीकरण (Quadratic Equations - Class 10)",
            category = "Class 10 Mathematics",
            sampleText = """
                मानक रूप (Standard Form): ax² + bx + c = 0 (जहाँ a ≠ 0)
                
                द्विघाती सूत्र (Quadratic Formula):
                x = (-b ± √(b² - 4ac)) / (2a)
                
                विविक्तकर (Discriminant D):
                D = b² - 4ac
                • यदि D > 0: दो भिन्न वास्तविक मूल (Two distinct real roots)
                • यदि D = 0: दो बराबर वास्तविक मूल (Two equal real roots x = -b/2a)
                • यदि D < 0: कोई वास्तविक मूल नहीं (No real roots)
            """.trimIndent(),
            explanation = "द्वितीय घात वाले बहुपदों का समीकरण जिसके अधिकतम 2 मूल होते हैं। इसे गुणनखंड विधि और श्रीधराचार्य सूत्र से हल किया जाता है।",
            keyTakeaways = listOf(
                "सूत्र याद रखें: D = b² - 4ac",
                "दैनिक जीवन में गति, समय और क्षेत्रफल के सवालों में उपयोग",
                "बोर्ड परीक्षा में 4 से 6 अंकों का प्रश्न निश्चित पूछा जाता है"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=Class+10+Quadratic+Equations+full+chapter+one+shot+animated",
            officialPortalUrl = "https://ncert.nic.in/textbook.php",
            solutionsUrl = "https://www.google.com/search?q=Class+10+Quadratic+Equations+NCERT+solutions+step+by+step"
        )
    )

    fun findTopicSample(query: String): EducationalTopicSample {
        val q = query.trim().lowercase()

        // Check if query matches our rich instant bundled samples
        for ((key, sample) in bundledSamples) {
            if (q.contains(key) || key.contains(q)) {
                return sample
            }
        }

        // Otherwise: Dynamically generate an educational result for any school topic
        val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
        return EducationalTopicSample(
            title = query.trim().replaceFirstChar { it.uppercase() },
            category = "Live Smart Educational Discovery",
            sampleText = """
                विषय: "$query"
                
                यह विषय भारतीय स्कूल पाठ्यक्रम (CBSE / State Boards) से जुड़ा हुआ है।
                छात्रों के लिए इस विषय पर संपूर्ण पाठ, मुख्य बिंदु, सूत्र और विस्तृत वीडियो व्याख्या इंटरनेट के आधिकारिक शैक्षिक स्रोतों से नीचे दिए गए लिंक्स पर सीधे उपलब्ध हैं।
            """.trimIndent(),
            explanation = "WebNexus Smart Learning Engine: इस विषय के लिए आधिकारिक NCERT पाठ्यपुस्तक, DIKSHA डिजिटल पोर्टल और प्रमाणित YouTube वीडियो लेक्चर्स को एक साथ संयोजित किया गया है।",
            keyTakeaways = listOf(
                "आधिकारिक एनसीईआरटी और राज्य बोर्ड अध्ययन सामग्री",
                "एनिमेटेड वन-शॉट वीडियो क्लास (हिंदी / अंग्रेजी)",
                "अभ्यास प्रश्न और मॉडल समाधान"
            ),
            youtubeVideoUrl = "https://www.youtube.com/results?search_query=$encodedQuery+lesson+explanation+in+hindi+full+chapter",
            officialPortalUrl = "https://diksha.gov.in/explore?query=$encodedQuery",
            solutionsUrl = "https://www.google.com/search?q=$encodedQuery+NCERT+solutions+study+notes"
        )
    }
}
