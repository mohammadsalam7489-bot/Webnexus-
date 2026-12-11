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
        ),
        DigitalBook(
            id = "ncert_1_rimjhim_hindi",
            title = "रिमझिम भाग 1 (Class 1 Hindi Poems & Stories)",
            board = "NCERT / CBSE",
            publisher = "NCERT (Govt. of India)",
            classNum = 1,
            subject = "Hindi",
            language = "Hindi",
            academicSession = "2026–27",
            category = "Textbook",
            description = "कक्षा 1 के बच्चों के लिए रंग-बिरंगी बाल कविताएँ और चित्रकथाएँ: झूला, तितली उड़ी, आम की कहानी, और पकोड़ी।",
            pageCount = 128,
            tableOfContents = listOf(
                "पाठ 1: झूला (Jhoola)",
                "पाठ 2: आम की कहानी (Aam ki Kahani)",
                "पाठ 3: तितली उड़ी (Titli Udi Bal Kavita)",
                "पाठ 4: पकोड़ी (Pakodi)",
                "पाठ 5: छुक-छुक गाड़ी (Chhuk-Chhuk Gaadi)"
            ),
            samplePages = listOf(
                "पाठ 1: झूला\n\nअम्मा आज लगा दे झूला,\nइस झूले पर मैं झूलूँगा।\nइस पर चढ़कर, ऊपर बढ़कर,\nआसमान को मैं छू लूँगा।\n\nझूला झूल रही है डाली,\nझूल रहा है पत्ता-पत्ता,\nइस झूले पर बड़ा मज़ा है,\nचल दिल्ली, ले चल कलकत्ता!",
                "बाल कविता: तितली उड़ी\n\nतितली उड़ी बस पर चढ़ी,\nसीट ना मिली तो रोने लगी।\nड्राइवर ने बोला - आजा मेरे पास,\nतितली बोली - ना बाबा ना, मेरा घर है पास!\n\nफूल-फूल पर जाती है,\nमीठा-मीठा रस पीती है,\nरंग-बिरंगे पंख फैलाकर,\nसबके मन को भाती है!"
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        ),
        DigitalBook(
            id = "ncert_9_science",
            title = "Science (Class IX)",
            board = "NCERT / CBSE",
            publisher = "NCERT (Govt. of India)",
            classNum = 9,
            subject = "Science",
            language = "English",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Foundational Class 9 Science textbook: Matter, Atoms & Molecules, Cell Biology, Motion, Laws of Motion, Gravitation, and Sound.",
            pageCount = 216,
            tableOfContents = listOf(
                "Chapter 1: Matter in Our Surroundings",
                "Chapter 2: Is Matter Around Us Pure?",
                "Chapter 3: Atoms and Molecules",
                "Chapter 4: Structure of the Atom",
                "Chapter 5: The Fundamental Unit of Life",
                "Chapter 7: Motion & Newton's Laws"
            ),
            samplePages = listOf(
                "CHAPTER 8: FORCE AND LAWS OF MOTION\n\nNewton's First Law (Law of Inertia): An object remains in a state of rest or of uniform motion in a straight line unless compelled to change that state by an applied unbalanced force.\n\nNewton's Second Law: The rate of change of momentum of an object is proportional to the applied unbalanced force in the direction of force: F = ma.\n\nNewton's Third Law: To every action there is an equal and opposite reaction."
            ),
            officialPdfUrl = "https://ncert.nic.in/textbook.php"
        ),
        DigitalBook(
            id = "icse_10_computer_java",
            title = "Computer Applications (ICSE Class X Java)",
            board = "ICSE / ISC",
            publisher = "CISCE Curriculum Framework",
            classNum = 10,
            subject = "Computer Applications",
            language = "English",
            academicSession = "2026–27",
            category = "Programming Guide",
            description = "Complete Object-Oriented Programming in Java, constructors, arrays, string handling, and wrapper classes for ICSE Board.",
            pageCount = 240,
            tableOfContents = listOf(
                "Unit 1: Principles of OOP (Encapsulation, Inheritance, Polymorphism)",
                "Unit 2: Class as Basis of All Computation",
                "Unit 3: User-Defined Methods & Constructors",
                "Unit 4: Arrays (Bubble Sort & Binary Search)",
                "Unit 5: String Handling Methods"
            ),
            samplePages = listOf(
                "UNIT 1: PRINCIPLES OF OBJECT-ORIENTED PROGRAMMING\n\n1. Encapsulation: Wrapping data (variables) and code (methods) together as a single unit (Class).\n2. Abstraction: Showing only essential features while hiding background implementation details.\n3. Inheritance: Mechanism where one class acquires properties of another class using 'extends'.\n4. Polymorphism: Ability of a function or method to take multiple forms (Method Overloading)."
            ),
            officialPdfUrl = "https://cisce.org/regulations-and-syllabuses/"
        ),
        DigitalBook(
            id = "msbshse_10_science_part1",
            title = "Science & Technology Part 1 (Maharashtra SSC)",
            board = "MSBSHSE (Balbharati)",
            publisher = "Maharashtra State Bureau (eBalbharati)",
            classNum = 10,
            subject = "Science",
            language = "English / Marathi",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Official Maharashtra SSC Class 10 Science Part 1 covering Gravitation, Periodic Classification, Chemical Reactions, Refraction, and Space Missions.",
            pageCount = 152,
            tableOfContents = listOf(
                "1. Gravitation (गुरुत्वाकर्षण)",
                "2. Periodic Classification of Elements",
                "3. Chemical Reactions and Equations",
                "4. Effects of Electric Current",
                "5. Heat & 6. Refraction of Light"
            ),
            samplePages = listOf(
                "CHAPTER 1: GRAVITATION\n\nKepler's Laws of Planetary Motion:\n1. The orbit of a planet is an ellipse with the Sun at one of the foci.\n2. The line joining the planet and the Sun sweeps equal areas in equal intervals of time.\n3. The square of its period of revolution around the Sun is directly proportional to the cube of the mean distance of a planet from the Sun (T^2 proportional to r^3)."
            ),
            officialPdfUrl = "https://books.ebalbharati.in/ebook.aspx"
        ),
        DigitalBook(
            id = "ncert_6_ganita_prakash",
            title = "Ganita Prakash (NCERT Class VI Mathematics)",
            board = "NCERT / CBSE",
            publisher = "NCERT (New Curriculum)",
            classNum = 6,
            subject = "Mathematics",
            language = "English / Hindi",
            academicSession = "2026–27",
            category = "Textbook",
            description = "Latest NCERT Class 6 Ganita Prakash textbook featuring Patterns in Mathematics, Lines and Angles, Number Play, Prime Time, and Symmetry.",
            pageCount = 248,
            tableOfContents = listOf(
                "Chapter 1: Patterns in Mathematics",
                "Chapter 2: Lines and Angles",
                "Chapter 3: Number Play (Kaprekar & Palindromes)",
                "Chapter 5: Prime Time",
                "Chapter 6: Perimeter and Area"
            ),
            samplePages = listOf(
                "CHAPTER 1: PATTERNS IN MATHEMATICS\n\nMathematics is the search for patterns! Look at square numbers (1, 4, 9, 16, 25...), triangular numbers (1, 3, 6, 10, 15...), and Virahanka-Fibonacci numbers (1, 2, 3, 5, 8, 13...).\nNotice that the sum of consecutive odd numbers always equals a square number:\n1 = 1\n1 + 3 = 4 = 2x2\n1 + 3 + 5 = 9 = 3x3\n1 + 3 + 5 + 7 = 16 = 4x4."
            ),
            officialPdfUrl = "https://diksha.gov.in/explore?query=Ganita+Prakash+Class+6"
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
        ),
        CuratedVideo(
            id = "vid_hindi_1_titli",
            title = "Titli Udi & Jhoola - Animated Hindi Bal Kavita Class 1",
            channelName = "NCERT Official / Kids Hindi Stories",
            url = "https://www.youtube.com/results?search_query=titli+udi+bus+par+chadhi+animated+hindi+poem",
            language = "Hindi",
            board = "NCERT / CBSE",
            classNum = 1,
            subject = "Hindi",
            duration = "12m"
        ),
        CuratedVideo(
            id = "vid_eng_tenses_all",
            title = "Complete English Tenses & Grammar Rules in Simple Hindi",
            channelName = "Dear Sir",
            url = "https://www.youtube.com/results?search_query=tenses+in+english+grammar+with+examples+in+hindi+dear+sir",
            language = "Hindi / English",
            board = "All Boards (Class 6-12)",
            classNum = 8,
            subject = "English",
            duration = "58m"
        ),
        CuratedVideo(
            id = "vid_icse_10_java",
            title = "ICSE Class 10 Java Full Revision (Arrays & Strings)",
            channelName = "Amplify Learning",
            url = "https://www.youtube.com/results?search_query=ICSE+Class+10+Computer+Applications+Java+one+shot",
            language = "English",
            board = "ICSE / ISC",
            classNum = 10,
            subject = "Computer Applications",
            duration = "1h 40m"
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
        ),
        StudyNoteItem(
            id = "note_12_physics_electro",
            title = "Class 12 Physics: Electrostatics & Gauss Law Sheet",
            subject = "Physics",
            classNum = 12,
            board = "CBSE / PSEB / ISC",
            summary = "Coulomb's Law, Electric Dipole, Gauss's Theorem derivations, and Capacitor energy formulas in simple exam-ready points.",
            keyDefinitions = listOf(
                "Electric Dipole" to "Pair of equal and opposite point charges +q and -q separated by distance 2a.",
                "Gauss's Law" to "Total electric flux through any closed surface equals q_enclosed / ε0."
            ),
            formulas = listOf(
                "Coulomb Force: F = (1 / 4πε0) * (q1*q2 / r^2)",
                "Electric Flux: Φ = E * A * cos(θ)",
                "Capacitor Energy: U = (1/2) * C * V^2"
            ),
            bulletPoints = listOf(
                "1 / 4πε0 = 9 x 10^9 N m^2 / C^2.",
                "Equipotential surfaces never intersect each other.",
                "Inside a hollow charged spherical shell, Electric Field E = 0."
            ),
            diagramNotes = "Electric field lines start from positive charge (+q) and terminate on negative charge (-q), never forming closed loops."
        ),
        StudyNoteItem(
            id = "note_all_english_tenses",
            title = "English Grammar Helper: 12 Tenses in Easy Hinglish",
            subject = "English",
            classNum = 8,
            board = "All Indian Boards",
            summary = "Bina coaching ke English sentence banana seekho: Present, Past aur Future tense ke simple formulas Hindi examples ke saath.",
            keyDefinitions = listOf(
                "Simple Present" to "Roz ki aadat ya sach (Subject + V1 + s/es). Ex: Sun rises in the east.",
                "Present Continuous" to "Kaam abhi chal raha hai (is/am/are + V1+ing). Ex: I am studying.",
                "Simple Past" to "Kaam beet chuka hai (Subject + V2). Ex: She wrote a letter."
            ),
            formulas = listOf(
                "Present Perfect: Subject + has/have + V3",
                "Future Simple: Subject + will/shall + V1",
                "Passive Voice Trick: Object + helping verb + V3 + by + Subject"
            ),
            bulletPoints = listOf(
                "He, She, It, Singular ke saath 'does / has / is / s-es' lagta hai.",
                "Did ke saath hamesha Verb ki 1st form (V1) aati hai (e.g. Did you go?)."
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
        ),
        ExamPaper(
            id = "icse_10_math_2026",
            title = "ICSE Class 10 Mathematics Specimen Paper 2026",
            board = "ICSE / ISC",
            classNum = 10,
            subject = "Mathematics",
            year = "2026 Specimen",
            paperType = "Official Sample Paper",
            durationMinutes = 150,
            totalMarks = 80,
            officialDownloadUrl = "https://cisce.org/regulations-and-syllabuses/",
            keyInstructions = listOf(
                "Section A (40 Marks) is compulsory: 15 MCQs and 2 structured questions.",
                "Section B (40 Marks): Attempt any 4 out of 7 questions."
            )
        ),
        ExamPaper(
            id = "upmsp_10_sci_2026",
            title = "UP Board Class 10 Vigyan (Science) Model Paper 2026",
            board = "UP Board",
            classNum = 10,
            subject = "Science",
            year = "2026 Model Paper",
            paperType = "OMR + Subjective Blueprint",
            durationMinutes = 195,
            totalMarks = 70,
            officialDownloadUrl = "https://upmsp.edu.in/Syllabus.html",
            keyInstructions = listOf(
                "प्रारंभ के 15 मिनट परीक्षार्थियों को प्रश्नपत्र पढ़ने के लिए निर्धारित हैं।",
                "खंड अ में 20 बहुविकल्पीय प्रश्न हैं जिनके उत्तर OMR शीट पर देने हैं।",
                "खंड ब में वर्णनात्मक प्रश्न (भौतिक, रसायन, जीव विज्ञान) दिए गए हैं।"
            )
        ),
        ExamPaper(
            id = "pseb_12_phys_2026",
            title = "PSEB Class 12 Physics (ਭੌਤਿਕ ਵਿਗਿਆਨ) Model Paper 2026",
            board = "PSEB",
            classNum = 12,
            subject = "Physics",
            year = "2026 Model Paper",
            paperType = "Model Blueprint",
            durationMinutes = 180,
            totalMarks = 70,
            officialDownloadUrl = "https://www.pseb.ac.in/syllabus",
            keyInstructions = listOf(
                "Question 1 contains 20 one-mark objective questions.",
                "Internal choice is provided in all 5-mark derivation questions."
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
        ),
        PracticeQuiz(
            id = "quiz_8_eng_grammar",
            title = "English Tenses & Grammar Booster (Classes 6–12)",
            subject = "English",
            classNum = 8,
            board = "All Indian Boards",
            difficulty = "Easy",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_e1",
                    question = "Choose the correct sentence:",
                    options = listOf("She don't like tea.", "She doesn't likes tea.", "She doesn't like tea.", "She not like tea."),
                    correctOptionIndex = 2,
                    explanation = "With singular third-person subject 'She', use 'doesn't' + base verb (V1 'like')."
                ),
                ChapterMcqQuestion(
                    id = "q_e2",
                    question = "Fill in the blank: The train ____ before we reached the station.",
                    options = listOf("left", "has left", "had left", "leaving"),
                    correctOptionIndex = 2,
                    explanation = "When two past actions occur, the earlier action uses Past Perfect ('had + V3')."
                ),
                ChapterMcqQuestion(
                    id = "q_e3",
                    question = "Identify the noun form of 'Educate':",
                    options = listOf("Educational", "Education", "Educated", "Educating"),
                    correctOptionIndex = 1,
                    explanation = "'Education' is the abstract noun form of the verb 'Educate'."
                ),
                ChapterMcqQuestion(
                    id = "q_e4",
                    question = "Choose the correct passive voice: 'Ram writes a letter.'",
                    options = listOf("A letter was written by Ram.", "A letter is written by Ram.", "A letter is writing by Ram.", "Ram is written by a letter."),
                    correctOptionIndex = 1,
                    explanation = "Simple Present active converts to: Object + is/am/are + V3 + by + Subject."
                )
            )
        ),
        PracticeQuiz(
            id = "quiz_12_physics_basics",
            title = "Class 12 Physics Quick Revision Quiz",
            subject = "Physics",
            classNum = 12,
            board = "CBSE / PSEB / ISC",
            difficulty = "Hard",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_p12_1",
                    question = "What is the SI unit of electric flux?",
                    options = listOf("N/C", "N·m²/C (V·m)", "V/m²", "Joule/C"),
                    correctOptionIndex = 1,
                    explanation = "Electric flux Φ = E·A has units (N/C)·m² = N·m²/C or Volt·meter."
                ),
                ChapterMcqQuestion(
                    id = "q_p12_2",
                    question = "Kirchhoff's Junction Rule (First Law) is based on conservation of:",
                    options = listOf("Energy", "Linear Momentum", "Electric Charge", "Mass"),
                    correctOptionIndex = 2,
                    explanation = "Total current entering a junction equals total current leaving it, conserving electric charge."
                ),
                ChapterMcqQuestion(
                    id = "q_p12_3",
                    question = "A transformer works on the principle of:",
                    options = listOf("Self Induction", "Mutual Induction", "Electrostatic Shielding", "Photoelectric Effect"),
                    correctOptionIndex = 1,
                    explanation = "Transformers transfer AC energy between primary and secondary coils via mutual electromagnetic induction."
                ),
                ChapterMcqQuestion(
                    id = "q_p12_4",
                    question = "Which semiconductor is formed by doping pure Silicon with Arsenic (Group 15)?",
                    options = listOf("p-type", "n-type", "Intrinsic", "Insulator"),
                    correctOptionIndex = 1,
                    explanation = "Pentavalent impurity (Arsenic/Phosphorus) donates extra electrons, creating an n-type semiconductor."
                )
            )
        ),
        PracticeQuiz(
            id = "quiz_primary_1_5_fun",
            title = "Primary Explorer Quiz: Numbers, Hindi & EVS (Classes 1–5)",
            subject = "Mathematics & Hindi",
            classNum = 3,
            board = "NCERT / All Boards",
            difficulty = "Easy",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_pri_1",
                    question = "एक हफ्ते (Week) में कितने दिन होते हैं और कौन-सा ग्रह हमें दिन में रोशनी देता है?",
                    options = listOf("5 दिन और चाँद", "7 दिन और सूरज (Sun)", "10 दिन और तारे", "6 दिन और मंगल"),
                    correctOptionIndex = 1,
                    explanation = "एक हफ्ते में 7 दिन होते हैं (सोमवार से रविवार) और सूरज हमें दिन में रोशनी व गर्मी देता है।"
                ),
                ChapterMcqQuestion(
                    id = "q_pri_2",
                    question = "'तितली उड़ी' कविता के अनुसार तितली फूलों पर बैठकर क्या पीती है?",
                    options = listOf("मीठा रस (Nectar)", "कड़वा पानी", "दूध", "तेल"),
                    correctOptionIndex = 0,
                    explanation = "तितली फूल-फूल पर जाती है और मीठा-मीठा रस पीती है!"
                ),
                ChapterMcqQuestion(
                    id = "q_pri_3",
                    question = "If you have 25 mangoes and give 9 mangoes to your friend, how many are left?",
                    options = listOf("14", "15", "16", "17"),
                    correctOptionIndex = 2,
                    explanation = "25 - 9 = 16 mangoes left!"
                ),
                ChapterMcqQuestion(
                    id = "q_pri_4",
                    question = "Which part of a plant makes food using sunlight (प्रकाश संश्लेषण)?",
                    options = listOf("Root (जड़)", "Green Leaf (हरी पत्ती)", "Flower (फूल)", "Seed (बीज)"),
                    correctOptionIndex = 1,
                    explanation = "Green leaves contain chlorophyll and make food for the plant using sunlight."
                )
            )
        ),
        PracticeQuiz(
            id = "quiz_6_8_foundation",
            title = "Middle School Science & Maths Foundation (Classes 6–8)",
            subject = "Science & Maths",
            classNum = 7,
            board = "CBSE / State Boards",
            difficulty = "Medium",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_mid_1",
                    question = "What is the normal temperature of a healthy human body?",
                    options = listOf("35°C", "37°C (98.6°F)", "42°C", "98.6°C"),
                    correctOptionIndex = 1,
                    explanation = "Normal human body temperature is 37°C or 98.6°F."
                ),
                ChapterMcqQuestion(
                    id = "q_mid_2",
                    question = "If a triangle has angles 50° and 60°, what is the third angle?",
                    options = listOf("60°", "70°", "80°", "90°"),
                    correctOptionIndex = 1,
                    explanation = "Angle sum property of a triangle is 180°. 180 - (50 + 60) = 70°."
                ),
                ChapterMcqQuestion(
                    id = "q_mid_3",
                    question = "Which microorganism helps turn milk into curd (दही)?",
                    options = listOf("Rhizobium", "Lactobacillus", "Amoeba", "Yeast"),
                    correctOptionIndex = 1,
                    explanation = "Lactobacillus bacteria multiply in milk and convert it into curd."
                ),
                ChapterMcqQuestion(
                    id = "q_mid_4",
                    question = "What is the value of (-4) x (-5) + 10?",
                    options = listOf("-10", "30", "10", "-30"),
                    correctOptionIndex = 1,
                    explanation = "Product of two negative integers is positive: (-4) x (-5) = 20, and 20 + 10 = 30."
                )
            )
        ),
        PracticeQuiz(
            id = "quiz_12_biology_neet",
            title = "Class 12 Biology & Genetics Quick Booster",
            subject = "Biology",
            classNum = 12,
            board = "CBSE / State Boards",
            difficulty = "Hard",
            questions = listOf(
                ChapterMcqQuestion(
                    id = "q_bio_1",
                    question = "Which enzyme joins Okazaki fragments on the lagging strand during DNA replication?",
                    options = listOf("DNA Helicase", "DNA Ligase", "RNA Primase", "Topoisomerase"),
                    correctOptionIndex = 1,
                    explanation = "DNA Ligase seals nicks and joins Okazaki fragments into a continuous DNA strand."
                ),
                ChapterMcqQuestion(
                    id = "q_bio_2",
                    question = "In a flowering plant embryo sac, how many cells and nuclei are present at maturity?",
                    options = listOf("8-celled, 7-nucleate", "7-celled, 8-nucleate", "6-celled, 8-nucleate", "8-celled, 8-nucleate"),
                    correctOptionIndex = 1,
                    explanation = "A typical mature angiosperm embryo sac is 7-celled and 8-nucleate (central cell has 2 polar nuclei)."
                ),
                ChapterMcqQuestion(
                    id = "q_bio_3",
                    question = "Which antibody crosses the placenta to provide passive immunity to the newborn?",
                    options = listOf("IgA", "IgM", "IgG", "IgE"),
                    correctOptionIndex = 2,
                    explanation = "IgG crosses the placenta, whereas IgA is abundant in mother's colostrum milk."
                ),
                ChapterMcqQuestion(
                    id = "q_bio_4",
                    question = "Bt toxin protein obtained from Bacillus thuringiensis activates inside the insect gut due to:",
                    options = listOf("Acidic pH", "Alkaline pH", "Neutral pH", "High temperature"),
                    correctOptionIndex = 1,
                    explanation = "The alkaline pH of the insect gut solubilizes the protoxin crystals into active toxin."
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
