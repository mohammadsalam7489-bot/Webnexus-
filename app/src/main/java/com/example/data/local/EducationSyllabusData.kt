package com.example.data.local

import java.net.URLEncoder

data class EducationGrade(
    val gradeNumber: Int,
    val displayName: String,
    val stage: String
)

data class EducationSubject(
    val id: String,
    val name: String,
    val chapters: List<EducationChapter>
)

data class EducationChapter(
    val chapterNum: Int,
    val title: String,
    val hindiTitle: String = "",
    val summary: String,
    val keyTopics: List<String> = emptyList()
)

data class NationalLearningPortal(
    val name: String,
    val badge: String,
    val description: String,
    val officialUrl: String
)

object EducationSyllabusData {

    val grades: List<EducationGrade> = listOf(
        EducationGrade(1, "Class 1", "Primary"),
        EducationGrade(2, "Class 2", "Primary"),
        EducationGrade(3, "Class 3", "Primary"),
        EducationGrade(4, "Class 4", "Primary"),
        EducationGrade(5, "Class 5", "Primary"),
        EducationGrade(6, "Class 6", "Middle"),
        EducationGrade(7, "Class 7", "Middle"),
        EducationGrade(8, "Class 8", "Middle"),
        EducationGrade(9, "Class 9", "Secondary"),
        EducationGrade(10, "Class 10 (Board)", "Secondary"),
        EducationGrade(11, "Class 11 (+1)", "Sr. Secondary"),
        EducationGrade(12, "Class 12 (+2 Board)", "Sr. Secondary")
    )

    val nationalPortals: List<NationalLearningPortal> = listOf(
        NationalLearningPortal(
            name = "DIKSHA Portal",
            badge = "National Digital Infrastructure",
            description = "Ministry of Education QR textbooks, interactive audio, video & worksheets in 30+ Indian languages.",
            officialUrl = "https://diksha.gov.in/"
        ),
        NationalLearningPortal(
            name = "ePathshala (NCERT)",
            badge = "Official NCERT e-Books",
            description = "Free digital flipbooks, chapter audio/video, and graded textbooks for Class 1 to 12.",
            officialUrl = "https://epathshala.nic.in/"
        ),
        NationalLearningPortal(
            name = "NCERT Official Textbooks",
            badge = "Complete Chapter PDFs",
            description = "Direct official chapter-by-chapter PDF downloads for all CBSE & State board aligned subjects.",
            officialUrl = "https://ncert.nic.in/textbook.php"
        ),
        NationalLearningPortal(
            name = "Swayam Prabha",
            badge = "24x7 DTH Live Lectures",
            description = "Free 40 DTH educational TV channels telecasting high-quality curriculum lessons daily.",
            officialUrl = "https://swayamprabha.gov.in/"
        ),
        NationalLearningPortal(
            name = "National Digital Library (NDLI)",
            badge = "IIT Kharagpur / MoE",
            description = "Vast virtual repository of school books, reference notes, question banks, and thesis.",
            officialUrl = "https://ndl.iitkgp.ac.in/"
        )
    )

    fun getSubjectsForGrade(grade: Int): List<EducationSubject> = when (grade) {
        1 -> listOf(
            EducationSubject("maths_1", "Mathematics (Math-Magic)", listOf(
                EducationChapter(1, "Shapes and Space", "आकृतियाँ और स्थान", "Understanding bigger, smaller, top, bottom, inside and outside."),
                EducationChapter(2, "Numbers from 1 to 9", "1 से 9 तक की संख्याएँ", "Counting real objects, group matching, and number recognition."),
                EducationChapter(3, "Addition", "जोड़", "Visual one-digit addition with pictures and count-together fun."),
                EducationChapter(4, "Subtraction", "घटाना", "Taking away objects and counting remaining count."),
                EducationChapter(5, "Numbers from 10 to 20", "10 से 20 तक की संख्याएँ", "Making bundles of ten and counting up to twenty."),
                EducationChapter(6, "Time", "समय", "Morning, afternoon, evening activities and daily routines.")
            )),
            EducationSubject("hindi_1", "Hindi (Rimjhim / रिमझिम)", listOf(
                EducationChapter(1, "Jhoola (झूला)", "कविता", "Jhoola jhoolein sabhi bachhe poem and joyful rhythm."),
                EducationChapter(2, "Aam ki Kahani (आम की कहानी)", "चित्रकथा", "Fun picture story of crow, girl and sweet mango."),
                EducationChapter(3, "Patte hi Patte (पत्ते ही पत्ते)", "कहानी", "Exploring different shapes and colors of green leaves."),
                EducationChapter(4, "Pakodi (पकोड़ी)", "कविता", "Tel mein naachi pakodi funny rhythm recitation.")
            )),
            EducationSubject("english_1", "English (Marigold)", listOf(
                EducationChapter(1, "A Happy Child & Three Little Pigs", "Unit 1", "My house is red - a little house, and wolf and three pigs tale."),
                EducationChapter(2, "After a Bath & The Bubble", "Unit 2", "Try try try to wipe myself clean, and straw and shoe story."),
                EducationChapter(3, "One Little Kitten & Lalu and Peelu", "Unit 3", "Counting kittens, butterflies and mother hen's two chicks.")
            ))
        )

        2 -> listOf(
            EducationSubject("maths_2", "Mathematics", listOf(
                EducationChapter(1, "What is Long, What is Round?", "क्या है लंबा, क्या है गोल?", "Roll and slide objects, round balls and long pencils."),
                EducationChapter(2, "Counting in Groups", "गिनती समूहों में", "Counting pairs of shoes, cups and spoons by grouping."),
                EducationChapter(3, "How Much Can You Carry?", "तुम कितना वज़न उठा सकते हो?", "Heavier vs lighter balance beam comparisons."),
                EducationChapter(4, "Counting in Tens", "दस-दस में गिनो", "Bundles of sticks and counting tens and ones up to 100."),
                EducationChapter(5, "Patterns", "पैटर्न", "Recognizing shapes, border patterns, and number jumps.")
            )),
            EducationSubject("hindi_2", "Hindi (Rimjhim)", listOf(
                EducationChapter(1, "Oont Chala (ऊँट चला)", "कविता", "Oont chala bhai oont chala - camel desert rhythm."),
                EducationChapter(2, "Bhalu Ne Kheli Football (भालू ने खेली फुटबॉल)", "कहानी", "Winter morning leopard cub football adventure."),
                EducationChapter(3, "Myau Myau (म्याऊँ, म्याऊँ)", "कविता", "Girl scared of clever mouse poem.")
            )),
            EducationSubject("english_2", "English (Marigold)", listOf(
                EducationChapter(1, "First Day at School & Haldi's Adventure", "Unit 1", "Child's feelings on first school day and giraffe meeting."),
                EducationChapter(2, "I am Lucky & I Want", "Unit 2", "Butterfly wings and monkey wanting to be big and strong."),
                EducationChapter(3, "A Smile & The Wind and the Sun", "Unit 3", "Smile never wrinkles, wind and sun contest to remove coat.")
            ))
        )

        3 -> listOf(
            EducationSubject("maths_3", "Mathematics", listOf(
                EducationChapter(1, "Where to Look From", "कहाँ से देखा?", "Top view, front view, side view of car, staircase and tables."),
                EducationChapter(2, "Fun with Numbers", "संख्याओं की उछलकूद", "Century scores in cricket, number names, and expanded notation."),
                EducationChapter(3, "Give and Take", "कुछ लेना कुछ देना", "Quick addition and subtraction mental math tricks."),
                EducationChapter(4, "Long and Short", "लंबा और छोटा", "Centimeters, meters, thread lengths and measuring heights."),
                EducationChapter(5, "Shapes and Designs", "आकृतियों का कमाल", "Edges, corners, tiling patterns and tangram shapes.")
            )),
            EducationSubject("evs_3", "EVS (Our Environment)", listOf(
                EducationChapter(1, "Poonam's Day Out", "पूनम का दिन", "Observing birds, squirrels, pond animals and their sounds."),
                EducationChapter(2, "The Plant Fairy", "पौधों की परी", "Leaves, tree barks, medicinal herbs and shrubs."),
                EducationChapter(3, "Water O' Water!", "पानी रे पानी", "Sources of water, rivers, lakes, and water conservation."),
                EducationChapter(4, "Our First School", "हमारा पहला स्कूल", "Family relations, similarities, habits and values.")
            )),
            EducationSubject("english_3", "English", listOf(
                EducationChapter(1, "Good Morning & The Magic Garden", "Unit 1", "Morning poem to sky and sun, school garden fairies."),
                EducationChapter(2, "Bird Talk & Nina and Baby Sparrows", "Unit 2", "Robin and jay talk, Nina caring for baby sparrows.")
            ))
        )

        4 -> listOf(
            EducationSubject("maths_4", "Mathematics", listOf(
                EducationChapter(1, "Building with Bricks", "ईंटों से बनी इमारत", "Brick arches, jaali patterns, floor designs and counting bricks."),
                EducationChapter(2, "Long and Short", "लंबा और छोटा", "Kilometers, marathon races, high jumps and length conversions."),
                EducationChapter(3, "A Trip to Bhopal", "भोपाल की सैर", "Word problems, bus seat calculation, diesel costs and time."),
                EducationChapter(4, "Tick-Tick-Tick", "टिक-टिक-टिक", "Reading 12-hour/24-hour clocks, train timetables and calendars."),
                EducationChapter(5, "The Way The World Looks", "दुनिया कुछ ऐसी दिखती है", "Aerial perspective, top view layout of parks and classrooms.")
            )),
            EducationSubject("evs_4", "EVS (Looking Around)", listOf(
                EducationChapter(1, "Going to School", "चलो, चलें स्कूल!", "Bamboo bridges, vallam boats, trolley and camel carts across India."),
                EducationChapter(2, "Ear to Ear", "कान-कान में", "Animals whose ears can be seen, skin patterns and viviparous/oviparous."),
                EducationChapter(3, "A Day with Nandu", "नंदू हाथी", "Elephant herd leader, habits, play and collective survival."),
                EducationChapter(4, "The Story of Amrita", "अमृता की कहानी", "Khejadi trees protection and Bishnoi community sacrifice.")
            )),
            EducationSubject("english_4", "English", listOf(
                EducationChapter(1, "Wake Up! & Neha's Alarm Clock", "Unit 1", "Birds singing and natural body clock waking Neha up."),
                EducationChapter(2, "Noses & The Little Fir Tree", "Unit 2", "Funny nose on face poem and magician granting fir tree leaves.")
            ))
        )

        5 -> listOf(
            EducationSubject("maths_5", "Mathematics", listOf(
                EducationChapter(1, "The Fish Tale", "मछली उछली", "Large numbers (lakhs, crores), speed of boats, fishermen economics."),
                EducationChapter(2, "Shapes and Angles", "आकृतियाँ और कोण", "Acute, right and obtuse angles, clock hands and divider tools."),
                EducationChapter(3, "How Many Squares?", "कितने वर्ग?", "Area and perimeter on grid sheets, stamp footprints."),
                EducationChapter(4, "Parts and Wholes", "हिस्से और पूरे", "Fractions, sharing cakes, flag stripes and rupee parts."),
                EducationChapter(5, "Does it Look the Same?", "क्या यह एक जैसा दिखता है?", "Mirror symmetry, rotational symmetry (half turn, quarter turn)."),
                EducationChapter(6, "Be My Multiple, I'll be Your Factor", "मैं तेरा गुणनखंड, तू मेरा गुणज", "Multiples, LCM, factors and prime factor trees.")
            )),
            EducationSubject("evs_5", "EVS (Looking Around)", listOf(
                EducationChapter(1, "Super Senses", "कैसे पहचाना चींटी ने दोस्त को?", "Amazing sight of eagles, smelling ants, tiger whiskers and sleep cycles."),
                EducationChapter(2, "A Snake Charmer's Story", "कहानी सपेरों की", "Kalbeliyas, poisonous snake fangs, anti-venom remedies."),
                EducationChapter(3, "From Tasting to Digesting", "चखने से पचने तक", "Tongue taste buds, stomach juices and glucose energy drip."),
                EducationChapter(4, "Mangoes Round the Year", "खाये आम बारहों महीने", "Food spoilage, Mamidi Tandra preservation techniques."),
                EducationChapter(5, "Seeds and Seeds", "बीज, बीज, बीज", "Sprouting seeds, germination, wind/water/animal seed dispersal.")
            )),
            EducationSubject("english_5", "English", listOf(
                EducationChapter(1, "Ice-Cream Man & Wonderful Waste!", "Unit 1", "Summer ice cream joy and Kerala Avial recipe from waste."),
                EducationChapter(2, "Teamwork & Flying Together", "Unit 2", "Passing basketball together and flock of geese escaping hunter.")
            ))
        )

        6 -> listOf(
            EducationSubject("science_6", "Science", listOf(
                EducationChapter(1, "Components of Food", "भोजन के घटक", "Carbohydrates, proteins, fats, vitamins, minerals, and deficiency diseases."),
                EducationChapter(2, "Sorting Materials into Groups", "वस्तुओं के समूह बनाना", "Lustre, hardness, solubility, transparency, and floating materials."),
                EducationChapter(3, "Separation of Substances", "पदार्थों का पृथक्करण", "Handpicking, threshing, winnowing, sedimentation, decantation, filtration."),
                EducationChapter(4, "Getting to Know Plants", "पौधों को जानिए", "Herbs, shrubs, trees, tap root vs fibrous root, venation, flower parts."),
                EducationChapter(5, "Body Movements", "शरीर में गति", "Ball-and-socket, hinge, pivotal joints, skeleton, cartilege, and muscle action."),
                EducationChapter(6, "The Living Organisms — Characteristics & Habitats", "सजीव एवं उनका परिवेश", "Terrestrial, aquatic habitats, adaptations, respiration, stimuli response."),
                EducationChapter(7, "Motion and Measurement of Distances", "गति एवं दूरियों का मापन", "Standard units (SI), rectilinear, circular, periodic motion."),
                EducationChapter(8, "Light, Shadows and Reflections", "प्रकाश, छायाएँ एवं परावर्तन", "Luminous objects, opaque/transparent/translucent, pinhole camera."),
                EducationChapter(9, "Electricity and Circuits", "विद्युत तथा परिपथ", "Electric cell, switch, conductors, insulators, closed and open circuits."),
                EducationChapter(10, "Fun with Magnets", "चुंबकों द्वारा मनोरंजन", "Poles of magnet, magnetic materials, compass direction finding.")
            )),
            EducationSubject("maths_6", "Mathematics", listOf(
                EducationChapter(1, "Knowing Our Numbers", "अपनी संख्याओं की जानकारी", "Indian & International place value system, estimation, Roman numerals."),
                EducationChapter(2, "Whole Numbers", "पूर्ण संख्याएँ", "Predecessor, successor, number line addition, properties of operations."),
                EducationChapter(3, "Playing with Numbers", "संख्याओं के साथ खेलना", "Divisibility rules (2 to 11), prime & composite numbers, HCF & LCM."),
                EducationChapter(4, "Basic Geometrical Ideas", "आधारभूत ज्यामितीय अवधारणाएँ", "Points, lines, rays, intersecting lines, polygons, angles, circles."),
                EducationChapter(5, "Integers", "पूर्णांक", "Positive and negative numbers on number line, integer addition/subtraction."),
                EducationChapter(6, "Fractions", "भिन्न", "Proper, improper, mixed fractions, equivalent fractions, comparing fractions."),
                EducationChapter(7, "Decimals", "दशमलव", "Tenths, hundredths, place value representation, money/length conversion."),
                EducationChapter(8, "Algebra", "बीजगणित", "Variables, matchstick patterns, linear algebraic expressions and equations."),
                EducationChapter(9, "Ratio and Proportion", "अनुपात और समानुपात", "Simplifying ratios, unitary method problem solving.")
            )),
            EducationSubject("social_6", "Social Science", listOf(
                EducationChapter(1, "What, Where, How and When?", "इतिहास", "Sources of history, archaeological sites, manuscripts and inscriptions."),
                EducationChapter(2, "In the Earliest Cities", "हड़प्पा सभ्यता", "Harappan city layout, Great Bath, craft production and trade seals."),
                EducationChapter(3, "The Earth in the Solar System", "भूगोल", "Planets, celestial bodies, constellations, Moon phases and Sun."),
                EducationChapter(4, "Understanding Diversity & Government", "नागरिक शास्त्र", "Cultural diversity of India, types of government, democratic equality.")
            ))
        )

        7 -> listOf(
            EducationSubject("science_7", "Science", listOf(
                EducationChapter(1, "Nutrition in Plants", "पादपों में पोषण", "Autotrophs, photosynthesis, chlorophyll, stomata, parasitic plants."),
                EducationChapter(2, "Nutrition in Animals", "प्राणियों में पोषण", "Human digestive system, buccal cavity, stomach, small intestine, absorption."),
                EducationChapter(3, "Heat", "ऊष्मा", "Clinical vs laboratory thermometer, conduction, convection, radiation."),
                EducationChapter(4, "Acids, Bases and Salts", "अम्ल, क्षारक और लवण", "Litmus, turmeric indicators, neutralization reaction, daily life salts."),
                EducationChapter(5, "Physical and Chemical Changes", "भौतिक एवं रासायनिक परिवर्तन", "Rusting of iron, burning of magnesium, crystallization."),
                EducationChapter(6, "Respiration in Organisms", "जीवों में श्वसन", "Aerobic vs anaerobic, breathing rate, inhalation, exhalation, diaphragm."),
                EducationChapter(7, "Transportation in Animals and Plants", "परिवहन", "Heart chambers, pulse rate, arteries, veins, xylem, phloem transpiration."),
                EducationChapter(8, "Reproduction in Plants", "पादप में जनन", "Asexual (budding, vegetative, spore) vs sexual reproduction, pollination."),
                EducationChapter(9, "Motion and Time", "गति एवं समय", "Speed formula, uniform/non-uniform motion, distance-time graphs."),
                EducationChapter(10, "Electric Current and its Effects", "विद्युत धारा और इसके प्रभाव", "Heating effect, electric fuse, magnetic effect, electromagnet, electric bell."),
                EducationChapter(11, "Light", "प्रकाश", "Plane mirror reflection, spherical concave & convex mirrors, rainbow spectrum.")
            )),
            EducationSubject("maths_7", "Mathematics", listOf(
                EducationChapter(1, "Integers", "पूर्णांक", "Multiplication and division of signed integers, associative/distributive laws."),
                EducationChapter(2, "Fractions and Decimals", "भिन्न एवं दशमलव", "Multiplying/dividing fractions and decimals, reciprocal of fractions."),
                EducationChapter(3, "Data Handling", "आँकड़ों का प्रबंधन", "Mean, median, mode, range, and drawing double bar graphs."),
                EducationChapter(4, "Simple Equations", "सरल समीकरण", "Setting up equations, systematic transposition method for solving x."),
                EducationChapter(5, "Lines and Angles", "रेखा एवं कोण", "Complementary, supplementary, vertically opposite, transversal angle pairs."),
                EducationChapter(6, "The Triangle and its Properties", "त्रिभुज और उसके गुण", "Angle sum property, exterior angle theorem, Pythagoras theorem."),
                EducationChapter(7, "Comparing Quantities", "राशियों की तुलना", "Percentages, profit and loss percentage, simple interest (P x R x T / 100)."),
                EducationChapter(8, "Rational Numbers", "परिमेय संख्याएँ", "Positive/negative rational numbers, standard form, arithmetic operations."),
                EducationChapter(9, "Perimeter and Area", "परिमाप और क्षेत्रफल", "Area of parallelogram, triangle, circle circumference and area (πr²)."),
                EducationChapter(10, "Algebraic Expressions", "बीजीय व्यंजक", "Monomials, binomials, like/unlike terms, finding expression values.")
            ))
        )

        8 -> listOf(
            EducationSubject("science_8", "Science", listOf(
                EducationChapter(1, "Crop Production and Management", "फसल उत्पादन एवं प्रबंध", "Kharif & Rabi crops, sowing, drip/sprinkler irrigation, harvesting, storage."),
                EducationChapter(2, "Microorganisms: Friend and Foe", "सूक्ष्मजीव: मित्र एवं शत्रु", "Bacteria, fungi, viruses, antibiotics, vaccines, food preservation."),
                EducationChapter(3, "Coal and Petroleum", "कोयला और पेट्रोलियम", "Fossil fuels, carbonisation, petroleum refining fractions, conservation."),
                EducationChapter(4, "Combustion and Flame", "दहन और ज्वाला", "Ignition temperature, types of combustion, zones of candle flame, calorific value."),
                EducationChapter(5, "Conservation of Plants and Animals", "पौधों एवं जंतुओं का संरक्षण", "Deforestation, flora/fauna, endemic species, Red Data Book, Biosphere Reserves."),
                EducationChapter(6, "Reproduction in Animals", "जंतुओं में जनन", "Internal vs external fertilisation, IVF, metamorphosis, cloning."),
                EducationChapter(7, "Reaching the Age of Adolescence", "किशोरावस्था की ओर", "Hormones, pituitary gland, secondary sexual characters, chromosomes (XX/XY)."),
                EducationChapter(8, "Force and Pressure", "बल तथा दाब", "Contact vs non-contact forces, atmospheric pressure, liquid pressure."),
                EducationChapter(9, "Friction", "घर्षण", "Static, sliding, rolling friction, factors affecting friction, ball bearings."),
                EducationChapter(10, "Sound", "ध्वनि", "Vibration, amplitude, frequency, pitch, human voice box (larynx), noise pollution."),
                EducationChapter(11, "Chemical Effects of Electric Current", "विद्युत धारा के रासायनिक प्रभाव", "Electroplating, conductors in liquids, LED tester circuit."),
                EducationChapter(12, "Some Natural Phenomena", "कुछ प्राकृतिक परिघटनाएँ", "Electric charges by friction, lightning conductor, seismograph earthquake."),
                EducationChapter(13, "Light", "प्रकाश", "Laws of reflection, regular vs diffused reflection, human eye structure, Braille.")
            )),
            EducationSubject("maths_8", "Mathematics", listOf(
                EducationChapter(1, "Rational Numbers", "परिमेय संख्याएँ", "Properties of closure, commutativity, associativity, distributive law."),
                EducationChapter(2, "Linear Equations in One Variable", "एक चर वाले रैखिक समीकरण", "Solving equations with variable on both sides, real life word applications."),
                EducationChapter(3, "Understanding Quadrilaterals", "चतुर्भुजों को समझना", "Interior/exterior angle sum, properties of parallelogram, rhombus, rectangle, square."),
                EducationChapter(4, "Data Handling", "आँकड़ों का प्रबंधन", "Organising data, grouped frequency distribution, histograms, pie charts, probability."),
                EducationChapter(5, "Squares and Square Roots", "वर्ग और वर्गमूल", "Pythagorean triplets, prime factorisation and long division square root."),
                EducationChapter(6, "Cubes and Cube Roots", "घन और घनमूल", "Cube numbers, prime factorisation cube roots of numbers."),
                EducationChapter(7, "Comparing Quantities", "राशियों की तुलना", "Discounts, GST, Compound Interest formula A = P(1 + r/100)^n."),
                EducationChapter(8, "Algebraic Expressions and Identities", "बीजीय व्यंजक एवं सर्वसमिकाएँ", "Multiplying polynomials, standard identities (a+b)², (a-b)², a²-b²."),
                EducationChapter(9, "Mensuration", "क्षेत्रमिति", "Area of trapezium, general polygon, surface area and volume of cuboid, cylinder."),
                EducationChapter(10, "Exponents and Powers", "घातांक और घात", "Negative exponents, laws of powers, standard form of small numbers."),
                EducationChapter(11, "Direct and Inverse Proportions", "सीधा और प्रतिलोम समानुपात", "Direct variation x/y = k, inverse variation x*y = k."),
                EducationChapter(12, "Factorisation", "गुणनखंडन", "Common factor method, regrouping, using algebraic identities, polynomial division.")
            ))
        )

        9 -> listOf(
            EducationSubject("science_9", "Science", listOf(
                EducationChapter(1, "Matter in Our Surroundings", "हमारे आस-पास के पदार्थ", "States of matter, sublimation, evaporation factors, latent heat of fusion/vaporisation."),
                EducationChapter(2, "Is Matter Around Us Pure?", "क्या हमारे आस-पास के पदार्थ शुद्ध हैं?", "Mixtures, solutions, colloids, suspensions, Tyndall effect, physical vs chemical changes."),
                EducationChapter(3, "Atoms and Molecules", "परमाणु एवं अणु", "Law of conservation of mass, constant proportions, Dalton theory, mole concept, molar mass."),
                EducationChapter(4, "Structure of the Atom", "परमाणु की संरचना", "Thomson model, Rutherford alpha scattering, Bohr model, valency, isotopes & isobars."),
                EducationChapter(5, "The Fundamental Unit of Life", "जीवन की मौलिक इकाई", "Prokaryotic vs eukaryotic, plasma membrane, osmosis, organelles (mitochondria, nucleus)."),
                EducationChapter(6, "Tissues", "ऊतक", "Plant tissues (meristematic, xylem, phloem), animal tissues (epithelial, connective, muscular)."),
                EducationChapter(7, "Motion", "गति", "Distance vs displacement, speed, velocity, acceleration, three equations of motion: v=u+at."),
                EducationChapter(8, "Force and Laws of Motion", "बल तथा गति के नियम", "Newton's 1st, 2nd, 3rd laws, inertia, momentum, F = ma, conservation of momentum."),
                EducationChapter(9, "Gravitation", "गुरुत्वाकर्षण", "Universal law of gravitation, free fall, value of g, mass vs weight, Archimedes principle."),
                EducationChapter(10, "Work and Energy", "कार्य तथा ऊर्जा", "Work done (W = F.s), kinetic energy (1/2 mv²), potential energy (mgh), power in Watts."),
                EducationChapter(11, "Sound", "ध्वनि", "Longitudinal sound waves, frequency, wavelength, speed of sound, echo, SONAR, human ear.")
            )),
            EducationSubject("maths_9", "Mathematics", listOf(
                EducationChapter(1, "Number Systems", "संख्या पद्धति", "Rational and irrational numbers, real numbers on number line, rationalising denominator."),
                EducationChapter(2, "Polynomials", "बहुपद", "Zeros of polynomial, Remainder & Factor theorem, algebraic identities factorisation."),
                EducationChapter(3, "Coordinate Geometry", "निर्देशांक ज्यामिति", "Cartesian plane, x-axis, y-axis, plotting coordinates (x, y) in quadrants."),
                EducationChapter(4, "Linear Equations in Two Variables", "दो चरों वाले रैखिक समीकरण", "Standard form ax + by + c = 0, finding solutions, graphing straight lines."),
                EducationChapter(5, "Lines and Angles", "रेखाएँ और कोण", "Axioms, alternate interior angles, corresponding angles, angle sum theorem."),
                EducationChapter(6, "Triangles", "त्रिभुज", "Congruence criteria (SAS, ASA, SSS, RHS), properties of isosceles triangles."),
                EducationChapter(7, "Quadrilaterals", "चतुर्भुज", "Properties of parallelogram, midpoint theorem and its converse."),
                EducationChapter(8, "Circles", "वृत्त", "Equal chords subtend equal angles, perpendicular from centre, cyclic quadrilateral."),
                EducationChapter(9, "Heron's Formula", "हीरोन का सूत्र", "Area of triangle = sqrt(s(s-a)(s-b)(s-c)) where s = (a+b+c)/2."),
                EducationChapter(10, "Surface Areas and Volumes", "पृष्ठीय क्षेत्रफल और आयतन", "Right circular cone, sphere, hemisphere surface areas and volumes."),
                EducationChapter(11, "Statistics", "सांख्यिकी", "Graphical representation of data: bar graphs, histograms with varying widths.")
            ))
        )

        10 -> listOf(
            EducationSubject("science_10", "Science (Class 10 Board)", listOf(
                EducationChapter(1, "Chemical Reactions and Equations", "रासायनिक अभिक्रियाएँ एवं समीकरण", "Balancing equations, combination, decomposition, displacement, redox reactions, corrosion."),
                EducationChapter(2, "Acids, Bases and Salts", "अम्ल, क्षारक एवं लवण", "pH scale importance, chlor-alkali process, bleaching powder, baking soda, Plaster of Paris."),
                EducationChapter(3, "Metals and Non-metals", "धातु एवं अधातु", "Properties, reactivity series, ionic bonding, metallurgy roasting/calcination, corrosion prevention."),
                EducationChapter(4, "Carbon and its Compounds", "कार्बन एवं उसके यौगिक", "Covalent bonding, homologous series, functional groups, combustion, saponification, soaps & detergents."),
                EducationChapter(5, "Life Processes", "जैव प्रक्रम", "Autotrophic/heterotrophic nutrition, human respiration, double circulation in heart, nephron excretion."),
                EducationChapter(6, "Control and Coordination", "नियंत्रण एवं समन्वय", "Neuron structure, reflex arc, human brain (fore, mid, hind), plant hormones, endocrine glands."),
                EducationChapter(7, "How do Organisms Reproduce?", "जीव जनन कैसे करते हैं?", "Binary fission, vegetative propagation, flower reproductive parts, male & female reproductive systems."),
                EducationChapter(8, "Heredity", "आनुवंशिकता", "Mendel's monohybrid & dihybrid crosses, dominant/recessive traits, human sex determination (XX/XY)."),
                EducationChapter(9, "Light — Reflection and Refraction", "प्रकाश — परावर्तन तथा अपवर्तन", "Mirror formula 1/f = 1/v + 1/u, lens formula, Snell's law, refractive index, power of lens P = 1/f."),
                EducationChapter(10, "The Human Eye and Colourful World", "मानव नेत्र तथा रंगबिरंगा संसार", "Myopia, hypermetropia, dispersion through glass prism, atmospheric refraction, Tyndall scattering."),
                EducationChapter(11, "Electricity", "विद्युत", "Ohm's Law V = IR, factors affecting resistance, series vs parallel circuits, Joule heating H = I²Rt."),
                EducationChapter(12, "Magnetic Effects of Electric Current", "विद्युत धारा के चुंबकीय प्रभाव", "Magnetic field lines, Right-Hand Thumb rule, solenoid, Fleming's Left-Hand rule, domestic circuits."),
                EducationChapter(13, "Our Environment", "हमारा पर्यावरण", "Eco-system, food chain & web, 10% energy law, biological magnification, ozone layer depletion.")
            )),
            EducationSubject("maths_10", "Mathematics (Class 10 Board)", listOf(
                EducationChapter(1, "Real Numbers", "वास्तविक संख्याएँ", "Fundamental Theorem of Arithmetic, proving irrationality of sqrt(2), sqrt(3), sqrt(5)."),
                EducationChapter(2, "Polynomials", "बहुपद", "Geometrical meaning of zeros, relationship between zeros and coefficients of quadratic."),
                EducationChapter(3, "Pair of Linear Equations in Two Variables", "दो चर वाले रैखिक समीकरण युग्म", "Graphical method, substitution method, elimination method, consistency conditions a1/a2."),
                EducationChapter(4, "Quadratic Equations", "द्विघात समीकरण", "Standard form ax²+bx+c=0, factorisation method, quadratic formula x = (-b ± sqrt(b²-4ac))/2a, discriminant."),
                EducationChapter(5, "Arithmetic Progressions", "समांतर श्रेढियाँ", "nth term an = a + (n-1)d, sum of n terms Sn = n/2 [2a + (n-1)d], word problem applications."),
                EducationChapter(6, "Triangles", "त्रिभुज", "Basic Proportionality Theorem (Thales Theorem) and proof, similarity criteria AAA, SSS, SAS."),
                EducationChapter(7, "Coordinate Geometry", "निर्देशांक ज्यामिति", "Distance formula sqrt((x2-x1)² + (y2-y1)²), section formula for internal division."),
                EducationChapter(8, "Introduction to Trigonometry", "त्रिकोणमिति का परिचय", "Trig ratios (sin, cos, tan), values at 0°, 30°, 45°, 60°, 90°, identity sin²θ + cos²θ = 1."),
                EducationChapter(9, "Some Applications of Trigonometry", "त्रिकोणमिति के कुछ अनुप्रयोग", "Angle of elevation and depression, calculating heights of towers and distances of ships."),
                EducationChapter(10, "Circles", "वृत्त", "Tangent perpendicular to radius, lengths of tangents drawn from external point are equal."),
                EducationChapter(11, "Areas Related to Circles", "वृत्तों से संबंधित क्षेत्रफल", "Area of sector of angle θ = (θ/360) x πr², length of arc, area of segments."),
                EducationChapter(12, "Surface Areas and Volumes", "पृष्ठीय क्षेत्रफल और आयतन", "Combination of solids: cone on hemisphere, cylinder with hemispherical ends, conversion."),
                EducationChapter(13, "Statistics", "सांख्यिकी", "Direct, assumed mean methods for grouped data, mode = l + [(f1-f0)/(2f1-f0-f2)]xh, median."),
                EducationChapter(14, "Probability", "प्रायिकता", "Theoretical probability P(E) = favourable outcomes / total outcomes, impossible & sure events.")
            )),
            EducationSubject("social_10", "Social Science (Class 10 Board)", listOf(
                EducationChapter(1, "The Rise of Nationalism in Europe", "इतिहास", "French revolution ideas, unification of Italy and Germany, romantic imagination."),
                EducationChapter(2, "Nationalism in India", "इतिहास", "First World War, Khilafat & Non-Cooperation, Salt March & Civil Disobedience, sense of collective belonging."),
                EducationChapter(3, "Resources and Development", "भूगोल", "Types of resources, land degradation, soil classification in India, conservation."),
                EducationChapter(4, "Power Sharing & Federalism", "नागरिक शास्त्र", "Belgium vs Sri Lanka case study, majoritarianism vs accommodation, decentralisation in India.")
            ))
        )

        11 -> listOf(
            EducationSubject("physics_11", "Physics (Class 11)", listOf(
                EducationChapter(1, "Units and Measurements", "मात्रक एवं मापन", "SI units, dimensions of physical quantities, dimensional analysis and error estimation."),
                EducationChapter(2, "Motion in a Straight Line", "सरल रेखा में गति", "Instantaneous velocity, acceleration, kinematic equations by calculus method, relative velocity."),
                EducationChapter(3, "Motion in a Plane", "समतल में गति", "Vectors, resolution, dot and cross product, projectile motion range and height, uniform circular motion."),
                EducationChapter(4, "Laws of Motion", "गति के नियम", "Inertia, Newton's laws, impulse, equilibrium of particle, friction laws, banking of roads."),
                EducationChapter(5, "Work, Energy and Power", "कार्य, ऊर्जा और शक्ति", "Work-energy theorem, conservative forces, potential energy of spring, elastic/inelastic collisions."),
                EducationChapter(6, "System of Particles and Rotational Motion", "कणों के निकाय तथा घूर्णी गति", "Centre of mass, torque, angular momentum, moment of inertia, parallel and perpendicular axis theorems."),
                EducationChapter(7, "Gravitation", "गुरुत्वाकर्षण", "Kepler's laws, acceleration due to gravity variation with altitude/depth, escape velocity, satellites."),
                EducationChapter(8, "Mechanical Properties of Solids & Fluids", "पदार्थों के यांत्रिक गुण", "Hooke's law, Young's modulus, Pascal's law, viscosity, surface tension, Bernoulli's theorem."),
                EducationChapter(9, "Thermodynamics", "ऊष्मागतिकी", "Thermal equilibrium, Zeroth, First, and Second Laws of Thermodynamics, Carnot heat engine."),
                EducationChapter(10, "Oscillations and Waves", "दोलन एवं तरंगें", "Simple Harmonic Motion (SHM), spring-mass system, simple pendulum, wave equation, Doppler effect.")
            )),
            EducationSubject("chemistry_11", "Chemistry (Class 11)", listOf(
                EducationChapter(1, "Some Basic Concepts of Chemistry", "रसायन विज्ञान की मूल अवधारणाएँ", "Mole concept, molar mass, empirical & molecular formula, stoichiometry, molarity, molality."),
                EducationChapter(2, "Structure of Atom", "परमाणु की संरचना", "Electromagnetic radiation, photoelectric effect, Bohr's postulates, de Broglie relation, Heisenberg uncertainty, quantum numbers."),
                EducationChapter(3, "Classification of Elements and Periodicity", "तत्वों का आवर्ती वर्गीकरण", "Modern periodic law, s, p, d, f blocks, periodic trends in radii, ionisation enthalpy, electronegativity."),
                EducationChapter(4, "Chemical Bonding and Molecular Structure", "रासायनिक आबंधन तथा आण्विक संरचना", "Lewis structures, VSEPR theory, hybridization (sp, sp², sp³, dsp²), molecular orbital theory (MOT), hydrogen bonding."),
                EducationChapter(5, "Chemical Thermodynamics", "ऊष्मागतिकी", "Internal energy, enthalpy, Hess's law, entropy, spontaneity, Gibbs free energy criteria (ΔG = ΔH - TΔS)."),
                EducationChapter(6, "Equilibrium", "साम्यावस्था", "Law of chemical equilibrium, Kc and Kp, Le Chatelier's principle, pH, buffer solutions, solubility product Ksp."),
                EducationChapter(7, "Organic Chemistry — Some Basic Principles & Techniques (GOC)", "कार्बनिक रसायन: आधारभूत सिद्धांत", "IUPAC nomenclature, inductive, electromeric, resonance and hyperconjugation effects, carbocations, reaction intermediates.")
            )),
            EducationSubject("maths_11", "Mathematics (Class 11)", listOf(
                EducationChapter(1, "Sets, Relations and Functions", "समुच्चय तथा संबंध", "Subsets, power set, Venn diagrams, Cartesian products, domain, range, injective/surjective functions."),
                EducationChapter(2, "Trigonometric Functions", "त्रिकोणमितीय फलन", "Radian measures, signs of trig functions, addition formulas: sin(x+y), cos(x+y), multiple angle identities."),
                EducationChapter(3, "Complex Numbers and Quadratic Equations", "सम्मिश्र संख्याएँ", "Algebra of complex numbers, modulus and conjugate, polar representation, fundamental theorem of algebra."),
                EducationChapter(4, "Permutations and Combinations", "क्रमचय और संचय", "Fundamental principle of counting, factorial n!, nPr and nCr formulas and combinatorial problems."),
                EducationChapter(5, "Binomial Theorem", "द्विपद प्रमेय", "Binomial theorem for positive integral index, Pascal's triangle, finding general and middle terms."),
                EducationChapter(6, "Limits and Derivatives", "सीमा और अवकलज", "Intuitive idea of limit, standard limits lim(x->0) sinx/x = 1, derivatives of polynomials and trig functions by first principles.")
            )),
            EducationSubject("biology_11", "Biology (Class 11)", listOf(
                EducationChapter(1, "The Living World & Biological Classification", "जीव जगत एवं वर्गीकरण", "Five kingdom classification (Monera, Protista, Fungi, Plantae, Animalia), virus, viroids and prions."),
                EducationChapter(2, "Plant and Animal Kingdom", "पादप एवं प्राणी जगत", "Algae, Bryophytes, Pteridophytes, Gymnosperms, Angiosperms, non-chordates and chordates."),
                EducationChapter(3, "Cell: The Unit of Life & Cell Cycle", "कोशिका एवं कोशिका चक्र", "Cell theory, prokaryotic/eukaryotic structure, biomolecules (proteins, enzymes, DNA), mitosis and meiosis.")
            ))
        )

        12 -> listOf(
            EducationSubject("physics_12", "Physics (Class 12 Board)", listOf(
                EducationChapter(1, "Electric Charges and Fields", "वैद्युत आवेश तथा क्षेत्र", "Coulomb's Law, electric field intensity, electric dipole, Gauss's Theorem and its applications."),
                EducationChapter(2, "Electrostatic Potential and Capacitance", "स्थिरवैद्युत विभव तथा धारिता", "Potential due to point charge & dipole, equipotential surfaces, parallel plate capacitor, dielectric effect."),
                EducationChapter(3, "Current Electricity", "विद्युत धारा", "Drift velocity, Ohm's law, resistivity, temperature dependence, Kirchhoff's laws, Wheatstone bridge."),
                EducationChapter(4, "Moving Charges and Magnetism", "गतिमान आवेश और चुंबकत्व", "Biot-Savart Law, Ampere's circuital law, force on moving charge in magnetic field, Galvanometer to ammeter/voltmeter."),
                EducationChapter(5, "Magnetism and Matter", "चुंबकत्व एवं द्रव्य", "Bar magnet as equivalent solenoid, magnetic dipole moment, diamagnetic, paramagnetic, ferromagnetic substances."),
                EducationChapter(6, "Electromagnetic Induction & Alternating Current", "विद्युतचुंबकीय प्रेरण तथा प्रत्यावर्ती धारा", "Faraday's laws, Lenz's law, self and mutual induction, AC circuits (LCR series resonance), transformer."),
                EducationChapter(7, "Electromagnetic Waves", "विद्युतचुंबकीय तरंगें", "Displacement current, characteristics of EM waves, electromagnetic spectrum (radio to gamma rays)."),
                EducationChapter(8, "Ray Optics and Optical Instruments", "किरण प्रकाशिकी एवं प्रकाशिक यंत्र", "Refraction at spherical surfaces, Lens Maker's formula, prism deviation, compound microscope and telescope."),
                EducationChapter(9, "Wave Optics", "तरंग प्रकाशिकी", "Huygens' principle, reflection and refraction proof, Young's double slit interference experiment (YDSE), diffraction."),
                EducationChapter(10, "Dual Nature of Radiation and Matter", "विकिरण तथा द्रव्य की द्वैत प्रकृति", "Photoelectric effect, Einstein's photoelectric equation, de Broglie hypothesis for matter waves."),
                EducationChapter(11, "Atoms and Nuclei", "परमाणु एवं नाभिक", "Rutherford model, Bohr postulate for hydrogen atom lines, mass defect, binding energy curve, nuclear fission and fusion."),
                EducationChapter(12, "Semiconductor Electronics", "अर्धचालक इलेक्ट्रॉनिकी", "Intrinsic vs extrinsic semiconductors, p-n junction diode forward/reverse characteristics, half and full wave rectifier.")
            )),
            EducationSubject("chemistry_12", "Chemistry (Class 12 Board)", listOf(
                EducationChapter(1, "Solutions", "विलयन", "Types of solutions, Raoult's Law, colligative properties (elevation in boiling point, depression in freezing point, osmotic pressure), van't Hoff factor."),
                EducationChapter(2, "Electrochemistry", "वैद्युतरसायन", "Nernst equation, Gibbs free energy and cell potential, Kohlrausch's law, batteries, fuel cells, corrosion mechanism."),
                EducationChapter(3, "Chemical Kinetics", "रासायनिक बलगतिकी", "Rate of reaction, order and molecularity, integrated rate law for zero and first order reactions, Arrhenius equation activation energy."),
                EducationChapter(4, "The d- and f-Block Elements", "d- एवं f-ब्लॉक के तत्व", "General trends in transition metals (oxidation states, catalytic property, colored ions), lanthanoid contraction, KMnO4 and K2Cr2O7."),
                EducationChapter(5, "Coordination Compounds", "उपसहसंयोजन यौगिक", "Werner's theory, IUPAC nomenclature, isomerism, Valence Bond Theory (VBT), Crystal Field Theory (CFT) splitting in octahedral/tetrahedral complexes."),
                EducationChapter(6, "Haloalkanes and Haloarenes", "हैलोऐल्केन तथा हैलोऐरीन", "Nomenclature, SN1 and SN2 nucleophilic substitution mechanisms, organometallic compounds."),
                EducationChapter(7, "Alcohols, Phenols and Ethers", "ऐल्कोहॉल, फ़ीनॉल एवं ईथर", "Preparation, acidic nature of phenol, Kolbe's reaction, Reimer-Tiemann reaction, Williamson ether synthesis."),
                EducationChapter(8, "Aldehydes, Ketones and Carboxylic Acids", "ऐल्डिहाइड, कीटोन एवं कार्बोक्सिलिक अम्ल", "Nucleophilic addition reactions, aldol condensation, Cannizzaro reaction, acidic strength of carboxylic acids."),
                EducationChapter(9, "Amines & Biomolecules", "ऐमीन एवं जैव-अणु", "Gabriel phthalimide synthesis, Carbylamine test, basicity of amines, carbohydrates (glucose/fructose), amino acids, DNA & RNA structures.")
            )),
            EducationSubject("maths_12", "Mathematics (Class 12 Board)", listOf(
                EducationChapter(1, "Relations and Functions", "संबंध एवं फलन", "Reflexive, symmetric, transitive equivalence relations, one-one and onto bijective functions."),
                EducationChapter(2, "Inverse Trigonometric Functions", "प्रतिलोम त्रिकोणमितीय फलन", "Principal value branches, domain and range, properties of inverse trigonometric functions."),
                EducationChapter(3, "Matrices and Determinants", "आव्यूह एवं सारणिक", "Operations on matrices, symmetric/skew-symmetric, properties of determinants, matrix inversion and solving system of linear equations."),
                EducationChapter(4, "Continuity and Differentiability", "सांतत्य तथा अवकलनीयता", "Continuity at a point, chain rule, implicit differentiation, logarithmic differentiation, second order derivatives."),
                EducationChapter(5, "Application of Derivatives", "अवकलज के अनुप्रयोग", "Rate of change of quantities, increasing and decreasing functions, maxima and minima with word problems."),
                EducationChapter(6, "Integrals", "समाकलन", "Integration by substitution, by partial fractions, by parts, definite integrals and fundamental theorem of calculus."),
                EducationChapter(7, "Application of Integrals", "समाकलनों के अनुप्रयोग", "Area under simple curves, area bounded between lines, circles, parabolas and ellipses."),
                EducationChapter(8, "Differential Equations", "अवकल समीकरण", "Order and degree, general and particular solutions, variable separable method, linear differential equations dy/dx + Py = Q."),
                EducationChapter(9, "Vector Algebra & 3D Geometry", "सदिश बीजगणित एवं त्रिविमीय ज्यामिति", "Dot & cross product, projection, direction cosines/ratios, Cartesian & vector equation of a line, shortest distance between skew lines."),
                EducationChapter(10, "Linear Programming & Probability", "रैखिक प्रोग्रामन एवं प्रायिकता", "Graphical LPP corner point method, conditional probability, multiplication theorem, Bayes' Theorem, independent events.")
            )),
            EducationSubject("biology_12", "Biology (Class 12 Board)", listOf(
                EducationChapter(1, "Sexual Reproduction in Flowering Plants", "पुष्पी पादपों में लैंगिक जनन", "Microsporogenesis, megasporogenesis, pollination mechanisms, double fertilisation, endosperm and seed formation."),
                EducationChapter(2, "Human Reproduction & Reproductive Health", "मानव जनन एवं जनन स्वास्थ्य", "Male/female reproductive systems, spermatogenesis, oogenesis, menstrual cycle, fertilisation, contraception and ART (IVF, ZIFT)."),
                EducationChapter(3, "Principles of Inheritance and Variation", "वंशागति तथा विविधता के सिद्धांत", "Mendelian inheritance, incomplete dominance, co-dominance, linkage and crossing over, pedigree analysis, genetic disorders."),
                EducationChapter(4, "Molecular Basis of Inheritance", "वंशागति का आण्विक आधार", "DNA as genetic material, replication, transcription, genetic code, translation, lac operon model, Human Genome Project (HGP)."),
                EducationChapter(5, "Biotechnology: Principles and Applications", "जैव प्रौद्योगिकी", "Recombinant DNA technology, restriction enzymes, cloning vectors, PCR, agarose gel electrophoresis, Bt crops, gene therapy.")
            ))
        )

        else -> emptyList()
    }

    fun buildYoutubeLectureUrl(grade: Int, subjectName: String, chapterTitle: String): String {
        val query = "Class $grade $subjectName $chapterTitle full chapter one shot animated explanation hindi"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildNcertBookUrl(grade: Int, subjectName: String): String {
        val query = "https://ncert.nic.in/textbook.php"
        return query
    }

    fun buildSolutionsUrl(grade: Int, subjectName: String, chapterTitle: String): String {
        val query = "NCERT Solutions Class $grade $subjectName $chapterTitle questions answers"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.google.com/search?q=$encoded"
    }

    fun buildCustomTopicVideoUrl(grade: Int, topic: String): String {
        val query = "Class $grade $topic lesson explanation hindi"
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }
}
