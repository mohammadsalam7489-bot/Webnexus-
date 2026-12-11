package com.example.data.local

import com.example.model.ChapterMcqQuestion
import com.example.model.CuratedVideo
import com.example.model.DigitalBook
import com.example.model.ExamPaper
import com.example.model.PracticeQuiz
import com.example.model.StudyNoteItem

object EducationLibraryRepository {

    val books: List<DigitalBook> = listOf(
        DigitalBook(
            id = "ncert_10_science",
            title = "Science (Class X)",
            board = "NCERT / CBSE",
            publisher = "NCERT (Govt. of India)",
            classNum = 10,
            subject = "Science",
            language = "English",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Official NCERT Class 10 Science textbook covering Chemical Reactions, Acids & Bases, Carbon Compounds, Life Processes, Electricity, and Light.",
            pageCount = 260,
            tableOfContents = listOf(
                "Chapter 1: Chemical Reactions and Equations",
                "Chapter 2: Acids, Bases and Salts",
                "Chapter 3: Metals and Non-metals",
                "Chapter 4: Carbon and its Compounds",
                "Chapter 5: Life Processes",
                "Chapter 6: Control and Coordination",
                "Chapter 7: How do Organisms Reproduce?",
                "Chapter 8: Heredity",
                "Chapter 9: Light - Reflection and Refraction",
                "Chapter 10: The Human Eye and the Colorful World",
                "Chapter 11: Electricity",
                "Chapter 12: Magnetic Effects of Electric Current",
                "Chapter 13: Our Environment"
            ),
            samplePages = listOf(
                "CHAPTER 1: CHEMICAL REACTIONS AND EQUATIONS\n\nConsider the following situations of daily life and think what happens when:\n• milk is left at room temperature during summers.\n• an iron tawa/pan/nail is left exposed to humid atmosphere.\n• grapes get fermented.\n• food is cooked.\n• food gets digested in our body.\n• we respire.\n\nIn all the above situations, the nature and the identity of the initial substance have somewhat changed. We have already learnt about physical and chemical changes of matter in our previous classes. Whenever a chemical change occurs, we can say that a chemical reaction has taken place.",
                "1.1 CHEMICAL EQUATIONS\n\nActivity 1.1: CAUTION - This activity needs the teacher's assistance. It would be better if students wear suitable eyeglasses.\nClean a magnesium ribbon about 3-4 cm long by rubbing it with sandpaper.\nHold it with a pair of tongs. Burn it using a spirit lamp or burner and collect the ash so formed in a watch-glass as shown.\nBurn the magnesium ribbon keeping it as far as possible from your eyes.\n\nWhat do you observe? You must have observed that magnesium ribbon burns with a dazzling white flame and changes into a white powder. This powder is magnesium oxide. It is formed due to the reaction between magnesium and oxygen present in the air.\nMagnesium + Oxygen -> Magnesium Oxide\n\n2Mg + O2 -> 2MgO",
                "1.1.2 Balanced Chemical Equations\n\nRecall the law of conservation of mass that you studied in Class IX; mass can neither be created nor destroyed in a chemical reaction. That is, the total mass of the elements present in the products of a chemical reaction has to be equal to the total mass of the elements present in the reactants.\n\nIn other words, the number of atoms of each element remains the same, before and after a chemical reaction. Hence, we need to balance a skeletal chemical equation.\n\nZinc + Sulphuric acid -> Zinc sulphate + Hydrogen\nZn + H2SO4 -> ZnSO4 + H2\n\nLet us examine the number of atoms of different elements on both sides of the arrow:\nElement | Number of atoms in reactants (LHS) | Number of atoms in products (RHS)\nZn      | 1                                  | 1\nH       | 2                                  | 2\nS       | 1                                  | 1\nO       | 4                                  | 4\n\nAs the number of atoms of each element is the same on both sides of the arrow, it is a balanced chemical equation."
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        ),
        DigitalBook(
            id = "ncert_10_maths",
            title = "Mathematics (Class X)",
            board = "NCERT / CBSE",
            publisher = "NCERT (Govt. of India)",
            classNum = 10,
            subject = "Mathematics",
            language = "English",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Standard Class 10 Mathematics textbook containing Real Numbers, Polynomials, Quadratic Equations, Arithmetic Progressions, Trigonometry, and Statistics.",
            pageCount = 320,
            tableOfContents = listOf(
                "Chapter 1: Real Numbers",
                "Chapter 2: Polynomials",
                "Chapter 3: Pair of Linear Equations in Two Variables",
                "Chapter 4: Quadratic Equations",
                "Chapter 5: Arithmetic Progressions",
                "Chapter 6: Triangles",
                "Chapter 7: Coordinate Geometry",
                "Chapter 8: Introduction to Trigonometry",
                "Chapter 9: Some Applications of Trigonometry",
                "Chapter 10: Circles",
                "Chapter 11: Areas Related to Circles",
                "Chapter 12: Surface Areas and Volumes",
                "Chapter 13: Statistics",
                "Chapter 14: Probability"
            ),
            samplePages = listOf(
                "CHAPTER 4: QUADRATIC EQUATIONS\n\n4.1 INTRODUCTION\nIn Chapter 2, you have studied different types of polynomials. One type was the quadratic polynomial of the form ax^2 + bx + c, where a != 0. When we equate this polynomial to zero, we get a quadratic equation.\n\nQuadratic equations arise in several situations in the world around us and in different fields of mathematics. For example, suppose a charity trust decides to build a prayer hall having a carpet area of 300 square metres with its length one metre more than twice its breadth.\n\nLet breadth = x metres.\nThen length = (2x + 1) metres.\nArea = x(2x + 1) = 300\n2x^2 + x - 300 = 0",
                "4.2 STANDARD FORM OF QUADRATIC EQUATIONS\n\nA quadratic equation in the variable x is an equation of the form:\nax^2 + bx + c = 0,\nwhere a, b, c are real numbers and a != 0.\n\nFor example, 2x^2 + x - 300 = 0 is a quadratic equation. Similarly, 2x^2 - 3x + 1 = 0, 4x - 3x^2 + 2 = 0 and 1 - x^2 + 300 = 0 are also quadratic equations.\n\nIn fact, any equation of the form p(x) = 0, where p(x) is a polynomial of degree 2, is a quadratic equation. But when we write the terms of p(x) in descending order of their degrees, then we get the standard form of the equation.\nax^2 + bx + c = 0, a != 0 is called the standard form of a quadratic equation.",
                "4.4 QUADRATIC FORMULA\n\nTo find the roots of ax^2 + bx + c = 0 (a != 0):\n\nx = (-b +- sqrt(b^2 - 4ac)) / (2a)\n\nThis formula for finding the roots of a quadratic equation is known as the Quadratic Formula.\n\nNATURE OF ROOTS:\nThe value b^2 - 4ac is called the Discriminant (D) of the quadratic equation.\n1. Two distinct real roots, if b^2 - 4ac > 0.\n2. Two equal real roots (i.e. coincident roots), if b^2 - 4ac = 0.\n3. No real roots, if b^2 - 4ac < 0."
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        ),
        DigitalBook(
            id = "pseb_10_maths_pb",
            title = "ਗਣਿਤ ਦਸਵੀਂ ਜਮਾਤ (Mathematics in Punjabi)",
            board = "PSEB",
            publisher = "Punjab School Education Board (ਮੋਹਾਲੀ)",
            classNum = 10,
            subject = "Mathematics",
            language = "Punjabi",
            academicSession = "2026–27",
            category = "Textbook",
            description = "ਪੰਜਾਬ ਸਕੂਲ ਸਿੱਖਿਆ ਬੋਰਡ ਵੱਲੋਂ ਪ੍ਰਵਾਨਿਤ ਦਸਵੀਂ ਜਮਾਤ ਦੀ ਗਣਿਤ ਪਾਠ-ਪੁਸਤਕ। ਵਾਸਤਵਿਕ ਸੰਖਿਆਵਾਂ, ਬਹੁਪਦ, ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ, ਅਤੇ ਤਿਕੋਣਮਿਤੀ।",
            pageCount = 310,
            tableOfContents = listOf(
                "ਅਧਿਆਇ 1: ਵਾਸਤਵਿਕ ਸੰਖਿਆਵਾਂ",
                "ਅਧਿਆਇ 2: ਬਹੁਪਦ",
                "ਅਧਿਆਇ 3: ਦੋ ਚਲਾਂ ਵਾਲੇ ਰੇਖੀ ਸਮੀਕਰਣਾਂ ਦੇ ਜੋੜੇ",
                "ਅਧਿਆਇ 4: ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ",
                "ਅਧਿਆਇ 5: ਅੰਕਗਣਿਤਕ ਲੜੀਆਂ",
                "ਅਧਿਆਇ 6: ਤ੍ਰਿਭੁਜ",
                "ਅਧਿਆਇ 7: ਨਿਰਦੇਸ਼ ਅੰਕ ਰੇਖਾਗਣਿਤ",
                "ਅਧਿਆਇ 8: ਤਿਕੋਣਮਿਤੀ ਬਾਰੇ ਜਾਣ-ਪਛਾਣ",
                "ਅਧਿਆਇ 9: ਚੱਕਰ",
                "ਅਧਿਆਇ 10: ਅੰਕੜਾ ਵਿਗਿਆਨ ਅਤੇ ਸੰਭਾਵਨਾ"
            ),
            samplePages = listOf(
                "ਅਧਿਆਇ 4: ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ (Quadratic Equations)\n\n4.1 ਜਾਣ-ਪਛਾਣ\nਪਿਆਰੇ ਵਿਦਿਆਰਥੀਓ, ਅਧਿਆਇ 2 ਵਿੱਚ ਤੁਸੀਂ ਬਹੁਪਦਾਂ ਬਾਰੇ ਪੜ੍ਹ ਚੁੱਕੇ ਹੋ। ਜਦੋਂ ਕਿਸੇ ਦੋ-ਘਾਤੀ ਬਹੁਪਦ ax^2 + bx + c (ਜਿੱਥੇ a != 0) ਨੂੰ ਸਿਫ਼ਰ ਦੇ ਬਰਾਬਰ ਰੱਖਿਆ ਜਾਂਦਾ ਹੈ ਤਾਂ ਇਹ ਦੋ-ਘਾਤੀ ਸਮੀਕਰਣ ਬਣ ਜਾਂਦੀ ਹੈ।\n\nਮਿਆਰੀ ਰੂਪ: ax^2 + bx + c = 0, a != 0\n\nਡਿਸਕ੍ਰਿਮੀਨੈਂਟ (D): D = b^2 - 4ac\n1. ਜੇਕਰ D > 0 ਹੋਵੇ, ਤਾਂ ਦੋ ਵੱਖ-ਵੱਖ ਵਾਸਤਵਿਕ ਮੂਲ ਹੁੰਦੇ ਹਨ।\n2. ਜੇਕਰ D = 0 ਹੋਵੇ, ਤਾਂ ਦੋ ਬਰਾਬਰ ਵਾਸਤਵਿਕ ਮੂਲ ਹੁੰਦੇ ਹਨ।\n3. ਜੇਕਰ D < 0 ਹੋਵੇ, ਤਾਂ ਕੋਈ ਵਾਸਤਵਿਕ ਮੂਲ ਨਹੀਂ ਹੁੰਦਾ।"
            ),
            officialPdfUrl = "https://www.pseb.ac.in/syllabus"
        ),
        DigitalBook(
            id = "pseb_10_sahit_mala",
            title = "ਸਾਹਿਤ ਮਾਲਾ (ਪੰਜਾਬੀ ਲਾਜ਼ਮੀ ਦਸਵੀਂ)",
            board = "PSEB",
            publisher = "Punjab School Education Board",
            classNum = 10,
            subject = "Punjabi",
            language = "Punjabi",
            academicSession = "2026–27",
            category = "Textbook",
            description = "ਗੁਰਮਤਿ ਕਾਵਿ, ਸੂਫ਼ੀ ਕਾਵਿ, ਕਿੱਸਾ ਕਾਵਿ ਅਤੇ ਬੀਰ ਕਾਵਿ ਦੀਆਂ ਅਨਮੋਲ ਰਚਨਾਵਾਂ। ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ, ਵਾਰਿਸ ਸ਼ਾਹ ਅਤੇ ਸ਼ਾਹ ਮੁਹੰਮਦ ਦੀਆਂ ਕਲਾਸਿਕ ਰਚਨਾਵਾਂ।",
            pageCount = 180,
            tableOfContents = listOf(
                "ਭਾਗ 1: ਗੁਰਮਤਿ ਕਾਵਿ (ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ, ਗੁਰੂ ਅਮਰਦਾਸ ਜੀ)",
                "ਭਾਗ 2: ਸੂਫ਼ੀ ਕਾਵਿ (ਸ਼ੇਖ਼ ਫ਼ਰੀਦ ਜੀ, ਸ਼ਾਹ ਹੁਸੈਨ, ਬੁੱਲ੍ਹੇ ਸ਼ਾਹ)",
                "ਭਾਗ 3: ਕਿੱਸਾ ਕਾਵਿ (ਪੀਲੂ, ਵਾਰਿਸ ਸ਼ਾਹ, ਹਾਸ਼ਮ ਸ਼ਾਹ)",
                "ਭਾਗ 4: ਬੀਰ ਕਾਵਿ (ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ, ਸ਼ਾਹ ਮੁਹੰਮਦ)",
                "ਭਾਗ 5: ਵਾਰਤਕ ਭਾਗ"
            ),
            samplePages = listOf(
                "ਗੁਰਮਤਿ ਕਾਵਿ: ਸ੍ਰੀ ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ\n\nਪਵਣੁ ਗੁਰੂ ਪਾਣੀ ਪਿਤਾ ਮਾਤਾ ਧਰਤਿ ਮਹਤੁ ॥\nਦਿਵਸੁ ਰਾਤਿ ਦੁਇ ਦਾਈ ਦਾਇਆ ਖੇਲੈ ਸਗਲ ਜਗਤੁ ॥\nਚੰਗਿਆਈਆ ਬੁਰਿਆਈਆ ਵਾਚੈ ਧਰਮੁ ਹਦੂਰਿ ॥\nਕਰਮੀ ਆਪੋ ਆਪਣੀ ਕੇ ਨੇੜੈ ਕੇ ਦੂਰਿ ॥\n\nਭਾਵ ਅਰਥ: ਪਵਣ (ਹਵਾ) ਗੁਰੂ ਦੇ ਸਮਾਨ ਜੀਵਨਦਾਤਾ ਹੈ, ਪਾਣੀ ਪਿਤਾ ਸਮਾਨ ਹੈ ਅਤੇ ਧਰਤੀ ਮਹਾਨ ਮਾਤਾ ਹੈ। ਦਿਨ ਅਤੇ ਰਾਤ ਖਿਡਾਵਾ ਤੇ ਖਿਡਾਵੀ ਹਨ ਜਿਨ੍ਹਾਂ ਦੀ ਗੋਦ ਵਿੱਚ ਸਾਰਾ ਸੰਸਾਰ ਖੇਡ ਰਿਹਾ ਹੈ। ਧਰਮਰਾਜ ਦੀ ਕਚਹਿਰੀ ਵਿੱਚ ਸਭ ਦੇ ਚੰਗੇ-ਮੰਦੇ ਕਰਮਾਂ ਦਾ ਲੇਖਾ ਹੁੰਦਾ ਹੈ।"
            ),
            officialPdfUrl = "https://www.pseb.ac.in/syllabus"
        ),
        DigitalBook(
            id = "ncert_12_physics_1",
            title = "Physics Part 1 (Class XII)",
            board = "NCERT / CBSE",
            publisher = "NCERT",
            classNum = 12,
            subject = "Physics",
            language = "English",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Class 12 Physics Part 1: Electric Charges and Fields, Electrostatic Potential, Current Electricity, Magnetism, EMI and Alternating Currents.",
            pageCount = 312,
            tableOfContents = listOf(
                "Chapter 1: Electric Charges and Fields",
                "Chapter 2: Electrostatic Potential and Capacitance",
                "Chapter 3: Current Electricity",
                "Chapter 4: Moving Charges and Magnetism",
                "Chapter 5: Magnetism and Matter",
                "Chapter 6: Electromagnetic Induction",
                "Chapter 7: Alternating Current",
                "Chapter 8: Electromagnetic Waves"
            ),
            samplePages = listOf(
                "CHAPTER 1: ELECTRIC CHARGES AND FIELDS\n\n1.1 INTRODUCTION\nAll of us have the experience of seeing a spark or hearing a crackle when we take off our synthetic clothes or sweater, particularly in dry weather. Have you ever tried to find any explanation for this phenomenon? Another common example of electric discharge is the lightning that we see in the sky during thunderstorms.\n\nHistorically the credit of discovery of the fact that amber rubbed with wool or silk cloth attracts light objects goes to Thales of Miletus, Greece, around 600 BC.\n\n1.2 ELECTRIC CHARGE\nHistorically, the substances were divided into two categories when rubbed with silk or cat's fur. Benjamin Franklin named these charges as positive and negative. By convention, the charge acquired by a glass rod rubbed with silk is called positive and that on a plastic rod rubbed with wool is called negative.\n\nLike charges repel and unlike charges attract each other.",
                "1.6 COULOMB'S LAW\nCoulomb's law is a quantitative statement about the force between two point charges.\n\nForce F between two stationary point charges q1 and q2 in vacuum is:\nF = (1 / 4πε0) * (|q1 * q2| / r^2)\n\nwhere ε0 is the permittivity of free space = 8.854 x 10^-12 C^2 N^-1 m^-2.\nValue of 1 / (4πε0) = 9 x 10^9 N m^2 C^-2."
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        ),
        DigitalBook(
            id = "ncert_12_chemistry_1",
            title = "Chemistry Part 1 (Class XII)",
            board = "NCERT / CBSE",
            publisher = "NCERT",
            classNum = 12,
            subject = "Chemistry",
            language = "English",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Class 12 Chemistry Part 1 covering Solutions, Electrochemistry, Chemical Kinetics, d- and f-Block Elements, and Coordination Compounds.",
            pageCount = 280,
            tableOfContents = listOf(
                "Unit 1: Solutions",
                "Unit 2: Electrochemistry",
                "Unit 3: Chemical Kinetics",
                "Unit 4: The d- and f-Block Elements",
                "Unit 5: Coordination Compounds"
            ),
            samplePages = listOf(
                "UNIT 1: SOLUTIONS\n\n1.1 TYPES OF SOLUTIONS\nSolutions are homogeneous mixtures of two or more than two components. By homogeneous mixture we mean that its composition and properties are uniform throughout the mixture. Generally, the component that is present in the largest quantity is known as solvent. Solvent determines the physical state in which solution exists.\n\nOne or more components present in the solution other than solvent are called solutes.\n\n1.4 RAOULT'S LAW\nRaoult's law states that for a solution of volatile liquids, the partial vapour pressure of each component of the solution is directly proportional to its mole fraction present in solution.\n\np1 = p1° * x1\np2 = p2° * x2"
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        )
    )

    val videoLessons: List<CuratedVideo> = listOf(
        CuratedVideo(
            id = "vid_chem_10_one_shot",
            title = "Chemical Reactions & Equations - Full Chapter One Shot",
            channelName = "Magnet Brains",
            url = "https://www.youtube.com/results?search_query=Class+10+Chemical+Reactions+and+Equations+one+shot+animated+explanation",
            language = "Hindi / English",
            board = "CBSE / NCERT",
            classNum = 10,
            subject = "Science",
            duration = "1h 45m"
        ),
        CuratedVideo(
            id = "vid_life_proc_10",
            title = "Life Processes Complete Concept Animated Explanation",
            channelName = "Physics Wallah Foundation",
            url = "https://www.youtube.com/results?search_query=Class+10+Life+Processes+full+chapter+animated",
            language = "Hindi",
            board = "CBSE / NCERT",
            classNum = 10,
            subject = "Science",
            duration = "2h 10m"
        ),
        CuratedVideo(
            id = "vid_math_quad_10",
            title = "Quadratic Equations Masterclass with NCERT Solutions",
            channelName = "Dear Sir",
            url = "https://www.youtube.com/results?search_query=Class+10+Quadratic+Equations+Dear+Sir+full+chapter",
            language = "Hindi",
            board = "CBSE / NCERT",
            classNum = 10,
            subject = "Mathematics",
            duration = "1h 30m"
        ),
        CuratedVideo(
            id = "vid_pseb_math_quad",
            title = "ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ (Quadratic Equations) in Punjabi",
            channelName = "Punjab Educare",
            url = "https://www.youtube.com/results?search_query=Punjab+Board+Class+10+Mathematics+Quadratic+Equations+Punjabi",
            language = "Punjabi",
            board = "PSEB",
            classNum = 10,
            subject = "Mathematics",
            duration = "52m"
        ),
        CuratedVideo(
            id = "vid_pseb_sahit_mala",
            title = "ਸਾਹਿਤ ਮਾਲਾ: ਗੁਰਮਤਿ ਕਾਵਿ ਸਲੋਕ ਵਿਆਖਿਆ",
            channelName = "PSEB Online Classes",
            url = "https://www.youtube.com/results?search_query=PSEB+Class+10+Punjabi+Sahit+Mala+Gurbani+vyakhya",
            language = "Punjabi",
            board = "PSEB",
            classNum = 10,
            subject = "Punjabi",
            duration = "40m"
        ),
        CuratedVideo(
            id = "vid_phys_12_charges",
            title = "Electric Charges & Fields - Complete CBSE 12 Revision",
            channelName = "Khan Academy India",
            url = "https://www.youtube.com/results?search_query=Class+12+Physics+Electric+Charges+and+Fields+Khan+Academy+India",
            language = "English",
            board = "CBSE / NCERT",
            classNum = 12,
            subject = "Physics",
            duration = "2h 00m"
        ),
        CuratedVideo(
            id = "vid_chem_12_solutions",
            title = "Solutions Class 12 Chemistry One Shot with Numericals",
            channelName = "Apni Kaksha",
            url = "https://www.youtube.com/results?search_query=Class+12+Solutions+Chemistry+one+shot",
            language = "Hindi",
            board = "CBSE / NCERT",
            classNum = 12,
            subject = "Chemistry",
            duration = "1h 55m"
        )
    )

    val studyNotes: List<StudyNoteItem> = listOf(
        StudyNoteItem(
            id = "note_10_science_chem",
            title = "Chemical Reactions & Equations - High Yield Revision",
            subject = "Science",
            classNum = 10,
            board = "NCERT / CBSE",
            summary = "Summary of balancing chemical reactions, types of reactions (combination, decomposition, displacement, redox), and daily effects (corrosion & rancidity).",
            keyDefinitions = listOf(
                "Exothermic Reaction" to "Reaction in which heat is released along with formation of products.",
                "Endothermic Reaction" to "Reaction in which energy is absorbed from surroundings in form of heat, light or electricity.",
                "Oxidation" to "Gain of oxygen or loss of hydrogen/electrons.",
                "Reduction" to "Loss of oxygen or gain of hydrogen/electrons."
            ),
            formulas = listOf(
                "Quicklime reaction: CaO(s) + H2O(l) -> Ca(OH)2(aq) + Heat",
                "Thermal decomposition: CaCO3(s) -(heat)-> CaO(s) + CO2(g)",
                "Redox example: CuO + H2 -> Cu + H2O"
            ),
            bulletPoints = listOf(
                "Law of Conservation of mass: Total mass of reactants = Total mass of products.",
                "Respiration is exothermic because glucose oxidizes to generate ATP energy.",
                "Rancidity is prevented by adding antioxidants (BHA, BHT) or nitrogen gas flushing."
            ),
            diagramNotes = "Decomposition of Lead Nitrate producing brown nitrogen dioxide fumes: 2Pb(NO3)2 -(heat)-> 2PbO + 4NO2 + O2."
        ),
        StudyNoteItem(
            id = "note_10_math_quad",
            title = "Quadratic Equations - Formula & Root Nature Sheet",
            subject = "Mathematics",
            classNum = 10,
            board = "NCERT / CBSE",
            summary = "Core equations, discriminant evaluation, and factorisation methods for solving second degree polynomial equations.",
            keyDefinitions = listOf(
                "Quadratic Equation" to "An algebraic equation of second degree ax^2 + bx + c = 0 where a != 0.",
                "Discriminant" to "Value D = b^2 - 4ac determining real, equal or imaginary root characteristics."
            ),
            formulas = listOf(
                "Standard Form: ax^2 + bx + c = 0",
                "Quadratic Formula: x = (-b +- sqrt(b^2 - 4ac)) / (2a)",
                "Discriminant D = b^2 - 4ac",
                "Roots equal when D = 0 -> x = -b / (2a)"
            ),
            bulletPoints = listOf(
                "If D > 0: Two distinct real roots exist.",
                "If D = 0: Two equal real roots exist.",
                "If D < 0: No real roots exist."
            ),
            diagramNotes = "Parabola graph opening upwards when a > 0, touching x-axis at exactly one point when D = 0."
        ),
        StudyNoteItem(
            id = "note_pseb_10_punjabi",
            title = "ਦਸਵੀਂ ਪੰਜਾਬੀ: ਕਾਵਿ ਰੂਪ ਅਤੇ ਵਿਆਕਰਣ ਨਿਯਮ",
            subject = "Punjabi",
            classNum = 10,
            board = "PSEB",
            summary = "ਪੰਜਾਬੀ ਸਾਹਿਤ ਦੇ ਪ੍ਰਮੁੱਖ ਕਾਵਿ ਰੂਪ (ਗੁਰਮਤਿ, ਸੂਫ਼ੀ, ਕਿੱਸਾ, ਬੀਰ ਕਾਵਿ) ਅਤੇ ਸ਼ੁੱਧ ਅਸ਼ੁੱਧ ਵਿਆਕਰਣ।",
            keyDefinitions = listOf(
                "ਗੁਰਮਤਿ ਕਾਵਿ" to "ਗੁਰੂ ਸਾਹਿਬਾਨ ਦੀ ਪਵਿੱਤਰ ਬਾਣੀ ਜਿਸ ਵਿੱਚ ਰੱਬੀ ਏਕਤਾ, ਨਾਮ ਸਿਮਰਨ ਅਤੇ ਮਨੁੱਖੀ ਭਾਈਚਾਰੇ ਦਾ ਸੰਦੇਸ਼ ਹੈ।",
                "ਸੂਫ਼ੀ ਕਾਵਿ" to "ਇਸ਼ਕ ਹਕੀਕੀ ਅਤੇ ਨਿਮਰਤਾ ਦੀ ਵਿਚਾਰਧਾਰਾ ਵਾਲਾ ਰਹੱਸਵਾਦੀ ਪੰਜਾਬੀ ਕਾਵਿ।"
            ),
            formulas = listOf(
                "ਸ਼ਬਦ ਰਚਨਾ = ਮੂਲ ਸ਼ਬਦ + ਅਗੇਤਰ / ਪਿਛੇਤਰ",
                "ਵਾਕ ਵੰਡ = ਉਦੇਸ਼ + ਵਿਧੇਅ"
            ),
            bulletPoints = listOf(
                "ਵਾਰਿਸ ਸ਼ਾਹ ਨੂੰ ਪੰਜਾਬੀ ਦਾ ਸ਼ੈਕਸਪੀਅਰ ਕਿਹਾ ਜਾਂਦਾ ਹੈ ਜਿਸਨੇ ਹੀਰ ਦੀ ਅਮਰ ਗਾਥਾ ਲਿਖੀ।",
                "ਸ਼ਾਹ ਮੁਹੰਮਦ ਨੇ 'ਜੰਗਨਾਮਾ ਸਿੰਘਾਂ ਤੇ ਫ਼ਰੰਗੀਆਂ' ਵਿੱਚ ਸਿੱਖ ਰਾਜ ਦੀ ਬਹਾਦਰੀ ਦਾ ਵਰਣਨ ਕੀਤਾ।"
            )
        )
    )

    val examPapers: List<ExamPaper> = listOf(
        ExamPaper(
            id = "cbse_10_sci_2026",
            title = "CBSE Class 10 Science Official Sample Paper 2026",
            board = "CBSE / NCERT",
            classNum = 10,
            subject = "Science",
            year = "2026 Sample Paper",
            paperType = "Official Sample Paper",
            durationMinutes = 180,
            totalMarks = 80,
            officialDownloadUrl = "https://cbseacademic.nic.in/SQP_CLASSX_2026.html",
            keyInstructions = listOf(
                "This question paper consists of 39 questions in 5 sections (A, B, C, D, E).",
                "Section A consists of 20 objective type questions carrying 1 mark each.",
                "Section B consists of 6 Very Short questions carrying 2 marks each.",
                "Section C consists of 7 Short Answer type questions carrying 3 marks each.",
                "Section D consists of 3 Long Answer type questions carrying 5 marks each.",
                "Section E consists of 3 source-based/case-based assessments of 4 marks each."
            )
        ),
        ExamPaper(
            id = "cbse_10_math_2026",
            title = "CBSE Class 10 Mathematics Standard Sample Paper 2026",
            board = "CBSE / NCERT",
            classNum = 10,
            subject = "Mathematics",
            year = "2026 Sample Paper",
            paperType = "Official Sample Paper",
            durationMinutes = 180,
            totalMarks = 80,
            officialDownloadUrl = "https://cbseacademic.nic.in/SQP_CLASSX_2026.html",
            keyInstructions = listOf(
                "All questions are compulsory. Internal choices are provided in 2 questions of 2 marks, 2 of 3 marks and 2 of 5 marks.",
                "Use of calculators is not permitted.",
                "Draw neat figures wherever required. Take π = 22/7 wherever not stated."
            )
        ),
        ExamPaper(
            id = "pseb_10_math_2026",
            title = "PSEB Class 10 Mathematics Model Question Paper 2026",
            board = "PSEB",
            classNum = 10,
            subject = "Mathematics",
            year = "2026 Model Paper",
            paperType = "Model Blueprint",
            durationMinutes = 180,
            totalMarks = 80,
            officialDownloadUrl = "https://www.pseb.ac.in/syllabus",
            keyInstructions = listOf(
                "ਸਾਰੇ ਪ੍ਰਸ਼ਨ ਲਾਜ਼ਮੀ ਹਨ। ਪ੍ਰਸ਼ਨ ਪੱਤਰ ਚਾਰ ਭਾਗਾਂ (ਉ, ਅ, ੲ, ਸ) ਵਿੱਚ ਵੰਡਿਆ ਗਿਆ ਹੈ।",
                "ਭਾਗ ਉ ਵਿੱਚ 16 ਬਹੁ-ਵਿਕਲਪੀ, 8 ਸਹੀ/ਗਲਤ ਅਤੇ 8 ਖਾਲੀ ਥਾਂਵਾਂ ਵਾਲੇ (ਕੁੱਲ 32 ਅੰਕ) ਪ੍ਰਸ਼ਨ ਹਨ।",
                "ਭਾਗ ਸ ਵਿੱਚ 6 ਅੰਕਾਂ ਵਾਲੇ ਵੱਡੇ ਸੁਆਲ ਹਨ ਜਿਨ੍ਹਾਂ ਵਿੱਚ ਅੰਦਰੂਨੀ ਛੋਟ ਦਿੱਤੀ ਗਈ ਹੈ।"
            )
        ),
        ExamPaper(
            id = "cbse_12_phys_2026",
            title = "CBSE Class 12 Physics Official Model Paper 2026",
            board = "CBSE / NCERT",
            classNum = 12,
            subject = "Physics",
            year = "2026 Sample Paper",
            paperType = "Official Sample Paper",
            durationMinutes = 180,
            totalMarks = 70,
            officialDownloadUrl = "https://cbseacademic.nic.in/SQP_CLASSXII_2026.html",
            keyInstructions = listOf(
                "There are 33 questions in all. Section A has 16 MCQ questions including 4 assertion-reasoning.",
                "Section D has 2 case study-based questions of 4 marks each.",
                "Section E has 3 long answer questions of 5 marks each."
            )
        )
    )

    val practiceQuizzes: List<PracticeQuiz> = listOf(
        PracticeQuiz(
            id = "quiz_10_sci_all",
            title = "Class 10 Science Master Quiz (Chemistry & Biology)",
            subject = "Science",
            classNum = 10,
            board = "CBSE / NCERT",
            difficulty = "Medium",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_s1",
                    question = "Which of the following is an endothermic reaction?",
                    options = listOf("Respiration", "Burning of natural gas", "Decomposition of calcium carbonate", "Reaction of quicklime with water"),
                    correctOptionIndex = 2,
                    explanation = "Decomposition of calcium carbonate requires heating (absorption of heat energy), making it endothermic."
                ),
                ChapterMcqQuestion(
                    id = "q_s2",
                    question = "The pH of a neutral solution at 25°C is:",
                    options = listOf("0", "7", "14", "1"),
                    correctOptionIndex = 1,
                    explanation = "Pure water at 25°C has [H+] = [OH-] = 10^-7 M, corresponding to pH = 7."
                ),
                ChapterMcqQuestion(
                    id = "q_s3",
                    question = "Which cell organelle is known as the powerhouse of the cell?",
                    options = listOf("Chloroplast", "Golgi apparatus", "Mitochondria", "Nucleus"),
                    correctOptionIndex = 2,
                    explanation = "Mitochondria produces cellular energy in the form of ATP through cellular respiration."
                ),
                ChapterMcqQuestion(
                    id = "q_s4",
                    question = "The unit of electric potential difference is:",
                    options = listOf("Ampere", "Volt", "Ohm", "Coulomb"),
                    correctOptionIndex = 1,
                    explanation = "Potential difference is measured in Volts (V), which is Joules per Coulomb."
                ),
                ChapterMcqQuestion(
                    id = "q_s5",
                    question = "Which metal is the best conductor of electricity?",
                    options = listOf("Iron", "Copper", "Silver", "Aluminum"),
                    correctOptionIndex = 2,
                    explanation = "Silver (Ag) has the highest electrical conductivity of all metals, followed by copper."
                )
            )
        ),
        PracticeQuiz(
            id = "quiz_10_math_all",
            title = "Class 10 Mathematics Rapid Quiz (Algebra & Geometry)",
            subject = "Mathematics",
            classNum = 10,
            board = "CBSE / NCERT",
            difficulty = "Challenging",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_m1",
                    question = "If the discriminant of ax^2 + bx + c = 0 is zero, the roots are:",
                    options = listOf("Real and distinct", "Real and equal", "Imaginary", "Rational and distinct"),
                    correctOptionIndex = 1,
                    explanation = "When D = b^2 - 4ac = 0, both roots equal -b / (2a)."
                ),
                ChapterMcqQuestion(
                    id = "q_m2",
                    question = "The value of sin^2(30°) + cos^2(30°) is:",
                    options = listOf("0.5", "1", "1.5", "2"),
                    correctOptionIndex = 1,
                    explanation = "By fundamental trigonometric identity, sin^2(θ) + cos^2(θ) = 1 for any acute angle θ."
                ),
                ChapterMcqQuestion(
                    id = "q_m3",
                    question = "The distance of the point P(3, 4) from the origin (0, 0) is:",
                    options = listOf("7", "5", "25", "1"),
                    correctOptionIndex = 1,
                    explanation = "Distance d = sqrt(3^2 + 4^2) = sqrt(9 + 16) = sqrt(25) = 5 units."
                ),
                ChapterMcqQuestion(
                    id = "q_m4",
                    question = "How many tangents can be drawn from an external point to a circle?",
                    options = listOf("1", "2", "Infinite", "0"),
                    correctOptionIndex = 1,
                    explanation = "Exactly two equal tangents can be drawn from an external point to a circle."
                )
            )
        )
    )

    fun getBookById(id: String): DigitalBook? = books.firstOrNull { it.id == id }
    fun getStudyNoteById(id: String): StudyNoteItem? = studyNotes.firstOrNull { it.id == id }
    fun getQuizById(id: String): PracticeQuiz? = practiceQuizzes.firstOrNull { it.id == id }
    fun getExamPaperById(id: String): ExamPaper? = examPapers.firstOrNull { it.id == id }

    // Unified Global Search across Books, Chapters, Videos, Notes, and Exam Papers
    data class GlobalSearchResult(
        val id: String,
        val type: String, // "Book", "Video", "Note", "Exam", "Chapter"
        val title: String,
        val subtitle: String,
        val category: String,
        val targetId: String
    )

    fun searchAll(query: String): List<GlobalSearchResult> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        val results = mutableListOf<GlobalSearchResult>()

        // 1. Books
        books.forEach { b ->
            if (b.title.lowercase().contains(q) || b.subject.lowercase().contains(q) || b.board.lowercase().contains(q)) {
                results.add(
                    GlobalSearchResult(
                        id = "book_${b.id}",
                        type = "Book",
                        title = b.title,
                        subtitle = "${b.board} • Class ${b.classNum} • ${b.subject}",
                        category = "Digital Library",
                        targetId = b.id
                    )
                )
            }
        }

        // 2. Videos
        videoLessons.forEach { v ->
            if (v.title.lowercase().contains(q) || v.subject.lowercase().contains(q) || v.channelName.lowercase().contains(q)) {
                results.add(
                    GlobalSearchResult(
                        id = "vid_${v.id}",
                        type = "Video",
                        title = v.title,
                        subtitle = "${v.channelName} • ${v.language} • ${v.duration}",
                        category = "Video Lessons",
                        targetId = v.id
                    )
                )
            }
        }

        // 3. Study Notes
        studyNotes.forEach { n ->
            if (n.title.lowercase().contains(q) || n.subject.lowercase().contains(q) || n.summary.lowercase().contains(q)) {
                results.add(
                    GlobalSearchResult(
                        id = "note_${n.id}",
                        type = "Note",
                        title = n.title,
                        subtitle = "${n.board} • Class ${n.classNum} ${n.subject}",
                        category = "Study Notes",
                        targetId = n.id
                    )
                )
            }
        }

        // 4. Exam Papers
        examPapers.forEach { ep ->
            if (ep.title.lowercase().contains(q) || ep.subject.lowercase().contains(q) || ep.board.lowercase().contains(q)) {
                results.add(
                    GlobalSearchResult(
                        id = "exam_${ep.id}",
                        type = "Exam Paper",
                        title = ep.title,
                        subtitle = "${ep.board} • ${ep.year} • ${ep.totalMarks} Marks",
                        category = "Exam Preparation",
                        targetId = ep.id
                    )
                )
            }
        }

        // 5. Practice Quizzes
        practiceQuizzes.forEach { pz ->
            if (pz.title.lowercase().contains(q) || pz.subject.lowercase().contains(q)) {
                results.add(
                    GlobalSearchResult(
                        id = "quiz_${pz.id}",
                        type = "Quiz",
                        title = pz.title,
                        subtitle = "${pz.board} • ${pz.questions.size} Questions",
                        category = "Practice Zone",
                        targetId = pz.id
                    )
                )
            }
        }

        return results.take(25)
    }
}
