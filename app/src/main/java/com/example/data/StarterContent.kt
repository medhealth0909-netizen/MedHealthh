package com.example.data

object StarterContent {

    val categories: List<Category> = listOf(
        // 7 Health Blog Categories
        Category(
            id = "cat_fat_loss",
            nameEn = "Fat Loss Education",
            nameHi = "फैट लॉस शिक्षा",
            scope = "blog",
            iconKey = "local_fire_department",
            displayOrder = 1L,
            status = "published",
        ),
        Category(
            id = "cat_nutrition",
            nameEn = "Nutrition & Healthy Food",
            nameHi = "पोषण और स्वस्थ आहार",
            scope = "blog",
            iconKey = "restaurant",
            displayOrder = 2L,
            status = "published",
        ),
        Category(
            id = "cat_fitness",
            nameEn = "Fitness & Exercise",
            nameHi = "फिटनेस और व्यायाम",
            scope = "blog",
            iconKey = "directions_run",
            displayOrder = 3L,
            status = "published",
        ),
        Category(
            id = "cat_weight",
            nameEn = "Weight Management",
            nameHi = "वजन प्रबंधन",
            scope = "blog",
            iconKey = "monitor_weight",
            displayOrder = 4L,
            status = "published",
        ),
        Category(
            id = "cat_metabolism",
            nameEn = "Metabolism",
            nameHi = "मेटाबॉलिज्म",
            scope = "blog",
            iconKey = "bolt",
            displayOrder = 5L,
            status = "published",
        ),
        Category(
            id = "cat_lifestyle",
            nameEn = "Healthy Lifestyle",
            nameHi = "स्वस्थ जीवनशैली",
            scope = "blog",
            iconKey = "spa",
            displayOrder = 6L,
            status = "published",
        ),
        Category(
            id = "cat_sleep",
            nameEn = "Sleep & Wellness",
            nameHi = "नींद और स्वास्थ्य",
            scope = "blog",
            iconKey = "bedtime",
            displayOrder = 7L,
            status = "published",
        ),
        // 5 Medicine Categories
        Category(
            id = "med_cat_pain",
            nameEn = "Pain & Fever",
            nameHi = "दर्द और बुखार",
            scope = "medicine",
            iconKey = "thermostat",
            displayOrder = 1L,
            status = "published",
        ),
        Category(
            id = "med_cat_allergy",
            nameEn = "Cold & Allergy",
            nameHi = "सर्दी और एलर्जी",
            scope = "medicine",
            iconKey = "air",
            displayOrder = 2L,
            status = "published",
        ),
        Category(
            id = "med_cat_digestive",
            nameEn = "Digestive Health",
            nameHi = "पाचन स्वास्थ्य",
            scope = "medicine",
            iconKey = "healing",
            displayOrder = 3L,
            status = "published",
        ),
        Category(
            id = "med_cat_vitamins",
            nameEn = "Vitamins & Nutrition",
            nameHi = "विटामिन और पोषण",
            scope = "medicine",
            iconKey = "medication",
            displayOrder = 4L,
            status = "published",
        ),
        Category(
            id = "med_cat_skin",
            nameEn = "First Aid & Skin",
            nameHi = "प्राथमिक उपचार और त्वचा",
            scope = "medicine",
            iconKey = "medical_services",
            displayOrder = 5L,
            status = "published",
        ),
    )

    val medicines: List<Medicine> = listOf(
        Medicine(
            id = "med_paracetamol",
            nameEn = "Paracetamol (Acetaminophen)",
            nameHi = "पैरासिटामोल (एसिटामिनोफेन)",
            categoryId = "med_cat_pain",
            categoryEn = "Pain & Fever",
            categoryHi = "दर्द और बुखार",
            usesEn = "Commonly referenced for temporary relief of mild to moderate aches (such as headache, muscle ache, or toothache) and helping reduce fever.",
            usesHi = "हल्के से मध्यम दर्द (जैसे सिरदर्द, मांसपेशियों में दर्द या दाँत दर्द) और बुखार को कम करने के लिए सामान्य जानकारी में उपयोग किया जाता है।",
            sideEffectsEn = "Generally well tolerated when used appropriately. Occasional mild stomach discomfort or rare allergic skin reactions may occur.",
            sideEffectsHi = "उचित रूप से लेने पर आमतौर पर अच्छी तरह सहन किया जाता है। कभी-कभी पेट में हल्की असुविधा या दुर्लभ एलर्जी त्वचा प्रतिक्रिया हो सकती है।",
            precautionsEn = "Individuals with liver conditions or those taking multiple cold-and-flu remedies should check ingredient labels carefully to avoid duplication. Consult a doctor or pharmacist before use.",
            precautionsHi = "लिवर संबंधी समस्याओं वाले व्यक्ति या एक साथ कई सर्दी-जुकाम की दवाइयाँ लेने वाले लोग सामग्री लेबल ध्यान से जाँचें। उपयोग से पहले डॉक्टर या फार्मासिस्ट से सलाह लें।",
            safeUseEn = "Always follow the guidance of a qualified healthcare professional and never exceed the instructions printed on the product packaging. Keep out of reach of children.",
            safeUseHi = "हमेशा योग्य स्वास्थ्य विशेषज्ञ की सलाह का पालन करें और पैकेजिंग पर लिखे निर्देशों से अधिक उपयोग न करें। बच्चों की पहुँच से दूर रखें।",
            status = "published",
        ),
        Medicine(
            id = "med_ibuprofen",
            nameEn = "Ibuprofen",
            nameHi = "इबुप्रोफेन",
            categoryId = "med_cat_pain",
            categoryEn = "Pain & Fever",
            categoryHi = "दर्द और बुखार",
            usesEn = "A nonsteroidal anti-inflammatory medicine (NSAID) commonly discussed for mild inflammation, joint stiffness, menstrual discomfort, and headaches.",
            usesHi = "एक नॉन-स्टेरॉयडल एंटी-इंफ्लेमेटरी दवा (NSAID), जिसे सामान्यतः सूजन, जोड़ों की जकड़न, मासिक धर्म की असुविधा और सिरदर्द की जानकारी में शामिल किया जाता है।",
            sideEffectsEn = "May cause stomach irritation, heartburn, mild dizziness, or nausea in sensitive individuals.",
            sideEffectsHi = "संवेदनशील व्यक्तियों में पेट में जलन, सीने में जलन, हल्का चक्कर आना या मतली हो सकती है।",
            precautionsEn = "People with stomach ulcers, kidney concerns, asthma, heart conditions, or pregnancy should strictly consult a doctor before considering any NSAID.",
            precautionsHi = "पेट के अल्सर, किडनी की समस्या, अस्थमा, हृदय रोग या गर्भावस्था की स्थिति में किसी भी NSAID के उपयोग से पहले डॉक्टर से अवश्य सलाह लें।",
            safeUseEn = "Discuss suitability with a doctor or pharmacist, especially if you already take blood thinners or other pain relievers. Usually recommended to be reviewed alongside meal timing advice.",
            safeUseHi = "यदि आप खून पतला करने की दवा या अन्य दर्द निवारक ले रहे हैं, तो डॉक्टर या फार्मासिस्ट से उपयुक्तता की जाँच अवश्य करें।",
            status = "published",
        ),
        Medicine(
            id = "med_cetirizine",
            nameEn = "Cetirizine",
            nameHi = "सेटिरीज़िन",
            categoryId = "med_cat_allergy",
            categoryEn = "Cold & Allergy",
            categoryHi = "सर्दी और एलर्जी",
            usesEn = "An antihistamine generally referenced for easing seasonal allergy symptoms such as sneezing, runny nose, watery eyes, and mild itching.",
            usesHi = "एक एंटीहिस्टामाइन दवा, जिसे छींक आना, नाक बहना, आँखों से पानी आना और हल्की खुजली जैसे मौसमी एलर्जी लक्षणों के लिए जाना जाता है।",
            sideEffectsEn = "Mild drowsiness, dry mouth, fatigue, or slight headache in some people.",
            sideEffectsHi = "कुछ लोगों में हल्की नींद आना, मुँह सूखना, थकान या हल्का सिरदर्द हो सकता है।",
            precautionsEn = "Use caution before driving or operating machinery until you know how your body responds. Discuss kidney conditions with a healthcare provider.",
            precautionsHi = "जब तक आप यह न जान लें कि यह आप पर कैसा प्रभाव डालती है, वाहन चलाने या भारी मशीनरी के उपयोग में सावधानी बरतें। किडनी की समस्या होने पर डॉक्टर से परामर्श करें।",
            safeUseEn = "Confirm appropriate use with a pharmacist or doctor, particularly when combined with other allergy or sleep-inducing products.",
            safeUseHi = "अन्य एलर्जी या नींद लाने वाली दवाओं के साथ उपयोग से पहले फार्मासिस्ट या डॉक्टर से सलाह लें।",
            status = "published",
        ),
        Medicine(
            id = "med_ors",
            nameEn = "Oral Rehydration Salts (ORS)",
            nameHi = "ओरल रिहाइड्रेशन साल्ट्स (ओआरएस)",
            categoryId = "med_cat_digestive",
            categoryEn = "Digestive Health",
            categoryHi = "पाचन स्वास्थ्य",
            usesEn = "A balanced blend of electrolytes and glucose widely recommended in general health education to help replenish fluids and salts lost due to dehydration, heat, or mild stomach upset.",
            usesHi = "इलेक्ट्रोलाइट्स और ग्लूकोज का संतुलित मिश्रण, जिसे डिहाइड्रेशन, गर्मी या पेट की हल्की गड़बड़ी में शरीर में तरल और लवण की भरपाई के लिए सामान्य रूप से जाना जाता है।",
            sideEffectsEn = "Generally very well tolerated when prepared accurately with clean drinking water. Rarely causes mild nausea if sipped too quickly.",
            sideEffectsHi = "साफ पीने के पानी में सही अनुपात में मिलाने पर यह आमतौर पर सुरक्षित है। बहुत तेज़ी से पीने पर हल्की मतली हो सकती है।",
            precautionsEn = "Always prepare using the exact water volume indicated on the sachet with clean potable water. Seek prompt medical attention for persistent vomiting, severe dehydration, or high fever.",
            precautionsHi = "हमेशा पैकेट पर लिखे अनुसार साफ पीने के पानी में सही मात्रा में घोलें। लगातार उल्टी, गंभीर निर्जलीकरण या तेज बुखार में तुरंत डॉक्टर से संपर्क करें।",
            safeUseEn = "Discard any unused prepared solution after the timeframe printed on the label. Individuals on salt- or sugar-restricted diets should ask a doctor.",
            safeUseHi = "लेबल पर लिखी समय-सीमा के बाद बचा हुआ घोल उपयोग न करें। नमक या शुगर नियंत्रित करने वाले लोग डॉक्टर से सलाह लें।",
            status = "published",
        ),
        Medicine(
            id = "med_antacid",
            nameEn = "Antacid Suspension (Al/Mg Hydroxide)",
            nameHi = "एंटासिड सस्पेंशन (एल्युमिनियम/मैग्नीशियम)",
            categoryId = "med_cat_digestive",
            categoryEn = "Digestive Health",
            categoryHi = "पाचन स्वास्थ्य",
            usesEn = "Commonly used for short-term relief of occasional heartburn, acid indigestion, and mild sour stomach discomfort.",
            usesHi = "कभी-कभी होने वाली सीने की जलन, एसिडिटी और अपच में अस्थायी राहत के लिए सामान्यतः जानकारी दी जाती है।",
            sideEffectsEn = "Occasional mild changes in bowel habits (constipation or loose stools) or a chalky taste.",
            sideEffectsHi = "कभी-कभी पेट की आदतों में हल्का बदलाव (कब्ज़ या दस्त) या हल्का कसैला स्वाद महसूस हो सकता है।",
            precautionsEn = "Antacids can interfere with how other medicines are absorbed. Frequent or ongoing heartburn should always be evaluated by a physician rather than masked.",
            precautionsHi = "एंटासिड अन्य दवाओं के अवशोषण को प्रभावित कर सकते हैं। बार-बार या लगातार एसिडिटी होने पर डॉक्टर से जाँच अवश्य कराएँ।",
            safeUseEn = "Check with a pharmacist regarding timing separation if you take daily prescription medications.",
            safeUseHi = "यदि आप नियमित दवाइयाँ लेते हैं, तो उनके और एंटासिड के बीच सही अंतर के बारे में फार्मासिस्ट से पूछें।",
            status = "published",
        ),
        Medicine(
            id = "med_pantoprazole",
            nameEn = "Pantoprazole",
            nameHi = "पैंटोप्राज़ोल",
            categoryId = "med_cat_digestive",
            categoryEn = "Digestive Health",
            categoryHi = "पाचन स्वास्थ्य",
            usesEn = "A proton pump inhibitor (PPI) typically discussed in medical education for acid-related conditions such as gastroesophageal reflux and stomach lining irritation.",
            usesHi = "एक प्रोटॉन पंप इनहिबिटर (PPI), जिसे एसिड रिफ्लक्स और पेट की परत में जलन जैसी एसिड-संबंधी स्थितियों के संदर्भ में जाना जाता है।",
            sideEffectsEn = "Headache, mild diarrhea, nausea, or abdominal gas may occasionally occur.",
            sideEffectsHi = "कभी-कभी सिरदर्द, हल्के दस्त, मतली या गैस की समस्या हो सकती है।",
            precautionsEn = "Intended to be guided by a doctor. Long-term unsupervised use may affect absorption of certain nutrients such as vitamin B12 or magnesium.",
            precautionsHi = "इसका उपयोग डॉक्टर की देखरेख में ही होना चाहिए। लंबे समय तक बिना सलाह के उपयोग से विटामिन B12 या मैग्नीशियम के अवशोषण पर प्रभाव पड़ सकता है।",
            safeUseEn = "Never self-prescribe for persistent symptoms like trouble swallowing, unexplained weight loss, or severe stomach pain—seek medical evaluation promptly.",
            safeUseHi = "निगलने में परेशानी, बिना कारण वजन घटने या तेज पेट दर्द जैसे लक्षणों में स्वयं दवा न लें और तुरंत चिकित्सक को दिखाएँ।",
            status = "published",
        ),
        Medicine(
            id = "med_vitd3",
            nameEn = "Vitamin D3 (Cholecalciferol)",
            nameHi = "विटामिन D3 (कोलेकैल्सिफेरॉल)",
            categoryId = "med_cat_vitamins",
            categoryEn = "Vitamins & Nutrition",
            categoryHi = "विटामिन और पोषण",
            usesEn = "An essential fat-soluble vitamin supporting calcium absorption, bone strength, muscle function, and immune health.",
            usesHi = "एक आवश्यक वसा-घुलनशील विटामिन जो कैल्शियम के अवशोषण, हड्डियों की मजबूती, मांसपेशियों और प्रतिरक्षा प्रणाली का समर्थन करता है।",
            sideEffectsEn = "Side effects are uncommon at standard nutritional levels; excessive intake over time can cause nausea, weakness, or elevated blood calcium.",
            sideEffectsHi = "सामान्य पोषण स्तर पर दुष्प्रभाव कम होते हैं; समय के साथ अत्यधिक मात्रा लेने से मतली, कमज़ोरी या रक्त में कैल्शियम बढ़ सकता है।",
            precautionsEn = "High-strength vitamin D supplements should only be used based on blood test guidance from a doctor.",
            precautionsHi = "उच्च क्षमता वाले विटामिन D सप्लीमेंट केवल डॉक्टर द्वारा रक्त जाँच और सलाह के बाद ही लिए जाने चाहिए।",
            safeUseEn = "Combine a balanced diet and sensible daylight exposure with professional advice before starting supplements.",
            safeUseHi = "सप्लीमेंट शुरू करने से पहले संतुलित आहार, उचित धूप और विशेषज्ञ सलाह को प्राथमिकता दें।",
            status = "published",
        ),
        Medicine(
            id = "med_iron_folate",
            nameEn = "Iron & Folic Acid",
            nameHi = "आयरन और फोलिक एसिड",
            categoryId = "med_cat_vitamins",
            categoryEn = "Vitamins & Nutrition",
            categoryHi = "विटामिन और पोषण",
            usesEn = "Widely discussed in public health for supporting healthy red blood cell production and preventing nutritional iron-deficiency anemia.",
            usesHi = "स्वस्थ लाल रक्त कोशिकाओं के निर्माण और पोषण संबंधी आयरन की कमी (एनीमिया) की रोकथाम में इसकी महत्वपूर्ण भूमिका है।",
            sideEffectsEn = "May cause mild stomach upset, darker stools, constipation, or a metallic taste.",
            sideEffectsHi = "हल्की पेट की असुविधा, गहरे रंग का मल, कब्ज़ या धातु जैसा स्वाद महसूस हो सकता है।",
            precautionsEn = "Iron supplements must be stored safely out of reach of children. Do not start high-dose iron without a confirmed clinical need.",
            precautionsHi = "आयरन सप्लीमेंट को हमेशा बच्चों की पहुँच से सुरक्षित दूर रखें। बिना डॉक्टरी जाँच के अधिक मात्रा में आयरन लेना उचित नहीं है।",
            safeUseEn = "Pair iron-rich whole foods like lentils, leafy greens, and vitamin C sources with personalized medical guidance when needed.",
            safeUseHi = "दालें, हरी पत्तेदार सब्जियाँ और विटामिन C युक्त आहार को अपनाएँ तथा आवश्यकता होने पर डॉक्टर से परामर्श लें।",
            status = "published",
        ),
        Medicine(
            id = "med_chlorhexidine",
            nameEn = "Chlorhexidine Antiseptic Solution",
            nameHi = "क्लोरहेक्सिडीन एंटीसेप्टिक घोल",
            categoryId = "med_cat_skin",
            categoryEn = "First Aid & Skin",
            categoryHi = "प्राथमिक उपचार और त्वचा",
            usesEn = "A topical antiseptic commonly included in first-aid references for gentle external cleansing of minor scrapes and skin cuts.",
            usesHi = "हल्की खरोंच और त्वचा के छोटे कट की बाहरी सफाई के लिए प्राथमिक उपचार में उपयोग होने वाला एंटीसेप्टिक घोल।",
            sideEffectsEn = "Mild temporary skin dryness, redness, or stinging on broken skin.",
            sideEffectsHi = "त्वचा पर हल्का सूखापन, लालिमा या कटी हुई जगह पर हल्की जलन हो सकती है।",
            precautionsEn = "For external use only. Avoid contact with eyes, ears, and deep wounds. Deep or infected wounds require prompt medical care.",
            precautionsHi = "केवल बाहरी उपयोग के लिए। आँखों, कानों और गहरे घावों के संपर्क से बचें। गहरे या संक्रमित घाव के लिए डॉक्टर को दिखाएँ।",
            safeUseEn = "Store tightly closed at room temperature and verify expiry dates regularly in your home first-aid kit.",
            safeUseHi = "कमरे के तापमान पर ढक्कन कसकर बंद रखें और अपने फर्स्ट-एड बॉक्स में समाप्ति तिथि की नियमित जाँच करें।",
            status = "published",
        ),
        Medicine(
            id = "med_calamine",
            nameEn = "Calamine Lotion",
            nameHi = "कैलामाइन लोशन",
            categoryId = "med_cat_skin",
            categoryEn = "First Aid & Skin",
            categoryHi = "प्राथमिक उपचार और त्वचा",
            usesEn = "A soothing topical lotion commonly referenced for temporary relief of mild skin irritation, minor insect bites, and sunburn itching.",
            usesHi = "हल्की त्वचा जलन, कीड़े के काटने और धूप से होने वाली खुजली में अस्थायी राहत देने वाला शांत करने वाला लोशन।",
            sideEffectsEn = "Usually mild and well tolerated; rare skin sensitivity or dryness can occur.",
            sideEffectsHi = "आमतौर पर सुरक्षित; कभी-कभी दुर्लभ त्वचा संवेदनशीलता या सूखापन हो सकता है।",
            precautionsEn = "For external skin use only. Stop using and consult a doctor if irritation worsens or spreads.",
            precautionsHi = "केवल बाहरी त्वचा उपयोग के लिए। यदि जलन बढ़े या फैले तो उपयोग रोककर डॉक्टर से सलाह लें।",
            safeUseEn = "Shake well before gentle external application and keep away from eyes and mucous membranes.",
            safeUseHi = "लगाने से पहले अच्छी तरह हिलाएँ और आँखों व मुँह से दूर रखें।",
            status = "published",
        ),
    )

    val blogs: List<HealthBlog> = listOf(
        HealthBlog(
            id = "blog_understanding_body_fat",
            titleEn = "Understanding Body Fat: More Than a Number",
            titleHi = "शरीर की चर्बी को समझें: केवल एक संख्या से अधिक",
            summaryEn = "Learn the biological role of essential and stored fat, why healthy ranges vary, and how to approach body composition with balance.",
            summaryHi = "जानें कि शरीर के लिए आवश्यक और संग्रहीत वसा की भूमिका क्या है, और स्वस्थ शरीर संरचना को संतुलन से कैसे समझें।",
            contentEn = """Body fat (adipose tissue) is often portrayed purely negatively, yet it is an active and essential organ. It cushions vital organs, helps insulate the body, stores fat-soluble vitamins (A, D, E, and K), and releases hormones involved in appetite and energy regulation.

Essential fat vs. stored fat:
Every human body requires a baseline level of essential fat to function safely. Stored fat sits beneath the skin (subcutaneous fat) and deeper around organs (visceral fat). While moderate subcutaneous fat is normal, excessive visceral fat is more closely linked to long-term metabolic health risks.

Why scale weight alone falls short:
Body weight fluctuates daily because of hydration, digestion, glycogen storage, and sleep quality. Evaluating health solely through a bathroom scale can cause unnecessary stress. Waist circumference, energy levels, lab markers reviewed by a doctor, and consistent daily habits tell a much clearer story.

A sustainable perspective:
Healthy body composition develops slowly through nourishing food, regular movement, restorative sleep, and stress management. Avoid extreme crash diets—they often reduce muscle mass and energy without supporting lasting well-being.""",
            contentHi = """शरीर की चर्बी (एडिपोज़ टिश्यू) को अक्सर केवल नकारात्मक रूप में देखा जाता है, जबकि यह एक सक्रिय और आवश्यक ऊतक है। यह महत्वपूर्ण अंगों की रक्षा करती है, शरीर के तापमान को संतुलित रखती है, वसा में घुलनशील विटामिन (A, D, E, K) को संग्रहीत करती है और भूख व ऊर्जा को नियंत्रित करने वाले हार्मोन जारी करती है।

आवश्यक वसा बनाम संग्रहीत वसा:
हर व्यक्ति के शरीर को सुरक्षित रूप से काम करने के लिए न्यूनतम आवश्यक वसा की जरूरत होती है। संग्रहीत वसा त्वचा के नीचे (सबक्यूटेनियस) और अंगों के आसपास (विसरल वसा) होती है। संतुलित मात्रा सामान्य है, लेकिन अत्यधिक विसरल वसा दीर्घकालिक मेटाबॉलिक स्वास्थ्य जोखिमों से जुड़ी हो सकती है।

केवल वजन की मशीन पूरी तस्वीर नहीं दिखाती:
पानी की मात्रा, पाचन, नींद और ग्लाइकोजन भंडार के कारण शरीर का वजन रोज़ थोड़ा बदल सकता है। बेहतर स्वास्थ्य संकेतों में कमर का माप, दिनभर की ऊर्जा, डॉक्टर द्वारा जाँचे गए स्वास्थ्य पैरामीटर और नियमित अच्छी आदतें शामिल हैं।

संतुलित दृष्टिकोण:
स्वस्थ शरीर संरचना धीरे-धीरे पौष्टिक भोजन, नियमित व्यायाम, गहरी नींद और तनाव प्रबंधन से बनती है। अत्यधिक क्रैश डाइट से बचें—ये अक्सर स्थायी स्वास्थ्य के बजाय मांसपेशियों की हानि और थकान का कारण बनती हैं।""",
            categoryId = "cat_fat_loss",
            categoryEn = "Fat Loss Education",
            categoryHi = "फैट लॉस शिक्षा",
            authorName = "Dr. Ananya Sharma, Clinical Educator",
            imageKey = "wellness",
            readTimeMinutes = 5L,
            featured = true,
            status = "published",
        ),
        HealthBlog(
            id = "blog_human_energy",
            titleEn = "How the Human Body Uses Energy",
            titleHi = "मानव शरीर ऊर्जा का उपयोग कैसे करता है",
            summaryEn = "Discover the four everyday components of daily energy use—from resting survival functions to walking and digesting meals.",
            summaryHi = "जानें कि हमारा शरीर आराम से लेकर चलने और भोजन पचाने तक प्रतिदिन ऊर्जा का उपयोग किन चार तरीकों से करता है।",
            contentEn = """Food provides chemical energy measured in calories, which your body converts into usable fuel (ATP) to power every heartbeat, breath, thought, and movement.

The four pillars of Total Daily Energy Expenditure (TDEE):
1. Basal Metabolic Rate (BMR): Roughly 60–70% of daily energy supports basic life functions—breathing, circulation, brain activity, and cellular repair while at rest.
2. Non-Exercise Activity Thermogenesis (NEAT): Everyday movement like walking, standing, cooking, climbing stairs, and fidgeting accounts for a surprisingly large share of energy use.
3. Thermic Effect of Food (TEF): Digesting, absorbing, and processing nutrients uses energy too—protein requires slightly more energy to digest than refined carbohydrates or fats.
4. Exercise Activity: Dedicated workouts such as brisk walking, cycling, yoga, or strength training strengthen muscles, heart health, and stamina.

The takeaway:
Rather than chasing exhausting daily workouts, pairing nutrient-dense meals with steady everyday movement helps your energy system thrive sustainably.""",
            contentHi = """भोजन हमें कैलोरी के रूप में रासायनिक ऊर्जा देता है, जिसे शरीर हर धड़कन, साँस, विचार और गतिविधि को चलाने के लिए उपयोगी ईंधन (ATP) में बदलता है।

दैनिक ऊर्जा व्यय (TDEE) के चार मुख्य भाग:
1. बेसल मेटाबॉलिक रेट (BMR): दैनिक ऊर्जा का लगभग 60–70% हिस्सा आराम की स्थिति में साँस लेने, रक्त संचार, मस्तिष्क की गतिविधि और कोशिकाओं की मरम्मत में खर्च होता है।
2. रोज़मर्रा की गतिविधि (NEAT): चलना, खड़ा होना, घर के काम करना और सीढ़ियाँ चढ़ना ऊर्जा खर्च में बड़ा योगदान देता है।
3. भोजन का थर्मिक प्रभाव (TEF): भोजन को पचाने और अवशोषित करने में भी ऊर्जा लगती है। प्रोटीन को पचाने में शरीर थोड़ी अधिक ऊर्जा का उपयोग करता है।
4. व्यायाम गतिविधि: तेज चलना, साइकिलिंग, योग या स्ट्रेंथ ट्रेनिंग दिल, मांसपेशियों और सहनशक्ति को मजबूत बनाते हैं।

मुख्य सीख:
थकाने वाले अत्यधिक व्यायाम के पीछे भागने के बजाय पौष्टिक भोजन और नियमित दैनिक सक्रियता को अपनाना सबसे टिकाऊ तरीका है।""",
            categoryId = "cat_weight",
            categoryEn = "Weight Management",
            categoryHi = "वजन प्रबंधन",
            authorName = "MedHealth Nutrition Desk",
            imageKey = "metabolism",
            readTimeMinutes = 5L,
            featured = true,
            status = "published",
        ),
        HealthBlog(
            id = "blog_physical_activity",
            titleEn = "How Physical Activity Supports Health",
            titleHi = "शारीरिक गतिविधि स्वास्थ्य को कैसे मजबूत बनाती है",
            summaryEn = "Movement benefits far more than appearance—explore its impact on heart strength, mood, blood sugar balance, and joint mobility.",
            summaryHi = "जानें कि नियमित व्यायाम केवल शरीर ही नहीं, बल्कि हृदय, मन, ब्लड शुगर संतुलन और जोड़ों के लिए कैसे लाभकारी है।",
            contentEn = """Regular physical activity is one of the most well-documented habits for lifelong health—regardless of your body size or weight goal.

Key whole-body benefits:
• Heart & circulation: Brisk walking, swimming, or cycling strengthens the heart muscle and supports healthy blood pressure.
• Muscle & bone preservation: Simple resistance exercises help maintain lean muscle tissue and bone density as we age.
• Blood sugar regulation: Active muscles absorb glucose more efficiently, supporting steady energy throughout the day.
• Mood & mental clarity: Movement triggers helpful neurotransmitters that calm stress and improve sleep quality.

Building a realistic routine:
Start with activities you genuinely enjoy—a 20-minute morning walk, gentle stretching, dancing, or gardening. Consistency over months matters far more than intensity over a single week.""",
            contentHi = """नियमित शारीरिक गतिविधि जीवनभर के स्वास्थ्य के लिए सबसे प्रमाणित आदतों में से एक है—चाहे आपका वजन या शरीर का आकार कुछ भी हो।

शरीर को मिलने वाले प्रमुख लाभ:
• हृदय और रक्त संचार: तेज चलना, तैराकी या साइकिलिंग हृदय की मांसपेशियों को मजबूत बनाती है।
• मांसपेशियों और हड्डियों की सुरक्षा: सरल स्ट्रेंथ व्यायाम उम्र के साथ मांसपेशियों और हड्डियों की ताकत बनाए रखते हैं।
• ऊर्जा और ब्लड शुगर संतुलन: सक्रिय मांसपेशियाँ ग्लूकोज का बेहतर उपयोग करती हैं जिससे दिनभर स्थिर ऊर्जा बनी रहती है।
• मानसिक शांति: हल्का व्यायाम तनाव कम करने और नींद की गुणवत्ता सुधारने में मदद करता है।

यथार्थवादी शुरुआत:
ऐसी गतिविधि चुनें जिसमें आपको आनंद आए—सुबह 20 मिनट की सैर, स्ट्रेचिंग, योग या बागवानी। एक सप्ताह की कठोर मेहनत से कहीं बेहतर है महीनों तक नियमित बने रहना।""",
            categoryId = "cat_fitness",
            categoryEn = "Fitness & Exercise",
            categoryHi = "फिटनेस और व्यायाम",
            authorName = "Rohan Kulkarni, Exercise Specialist",
            imageKey = "fitness",
            readTimeMinutes = 4L,
            featured = true,
            status = "published",
        ),
        HealthBlog(
            id = "blog_understanding_metabolism",
            titleEn = "Understanding Metabolism Without the Myths",
            titleHi = "मेटाबॉलिज्म को समझें: बिना किसी मिथक के",
            summaryEn = "A clear science-first breakdown of what truly influences metabolic speed—and why quick-fix teas or pills do not replace habits.",
            summaryHi = "विज्ञान के आधार पर जानें कि मेटाबॉलिज्म को वास्तव में क्या प्रभावित करता है और त्वरित उपाय क्यों काम नहीं करते।",
            contentEn = """People often blame a "slow" metabolism or look for foods claiming to "supercharge" it overnight. In reality, metabolism is the continuous collection of chemical reactions keeping every cell alive and balanced.

What genuinely shapes metabolic rate:
• Muscle mass: Lean tissue uses slightly more energy at rest than fat tissue.
• Body size & age: Larger bodies naturally require more energy to operate, while muscle loss over time can gently lower resting needs.
• Thyroid & hormonal health: Medical conditions such as hypothyroidism can influence metabolism—always consult a physician if you experience unusual fatigue or sudden changes.
• Activity & sleep: Regular movement and consistent rest keep hormonal signals healthy.

Beware of quick fixes:
No single detox drink, spicy shot, or unverified supplement dramatically speeds up fat loss. Focus on strength-preserving activity, balanced meals, hydration, and regular medical check-ups when needed.""",
            contentHi = """अक्सर लोग धीमे मेटाबॉलिज्म को दोष देते हैं या इसे रातों-रात तेज करने वाले नुस्खों की तलाश करते हैं। वास्तव में, मेटाबॉलिज्म उन सभी रासायनिक प्रक्रियाओं का समूह है जो हमारे शरीर की हर कोशिका को जीवित और संतुलित रखती हैं।

मेटाबॉलिज्म को वास्तव में क्या प्रभावित करता है:
• मांसपेशियों का द्रव्यमान: वसा की तुलना में मांसपेशियाँ आराम की स्थिति में थोड़ी अधिक ऊर्जा का उपयोग करती हैं।
• शरीर का आकार और उम्र: बड़े शरीर को सामान्य कार्य के लिए अधिक ऊर्जा चाहिए होती है।
• थायराइड और हार्मोन स्वास्थ्य: यदि लगातार असामान्य थकान या अचानक बदलाव हों, तो डॉक्टर से थायराइड या स्वास्थ्य जाँच कराएँ।
• सक्रियता और नींद: नियमित गतिविधि और पर्याप्त आराम हार्मोन संतुलन को बनाए रखते हैं।

त्वरित उपायों से सावधान रहें:
कोई भी एक डिटॉक्स ड्रिंक या असत्यापित सप्लीमेंट मेटाबॉलिज्म को चमत्कारी रूप से नहीं बढ़ाता। संतुलित भोजन, व्यायाम और पर्याप्त नींद सबसे भरोसेमंद आधार हैं।""",
            categoryId = "cat_metabolism",
            categoryEn = "Metabolism",
            categoryHi = "मेटाबॉलिज्म",
            authorName = "MedHealth Clinical Team",
            imageKey = "metabolism",
            readTimeMinutes = 5L,
            featured = false,
            status = "published",
        ),
        HealthBlog(
            id = "blog_protein_fiber_nutrition",
            titleEn = "Role of Protein, Fiber & Balanced Nutrition",
            titleHi = "प्रोटीन, फाइबर और संतुलित पोषण की भूमिका",
            summaryEn = "Practical, everyday meal-building ideas featuring dal, paneer, sprouts, vegetables, and whole grains for lasting fullness and energy.",
            summaryHi = "दाल, पनीर, अंकुरित अनाज, सब्जियों और साबुत अनाज के साथ संतुलित और ऊर्जावान भोजन बनाने के सरल तरीके।",
            contentEn = """Healthy nutrition isn't about strict rules or giving up cultural foods you love. It's about building balanced plates that keep you nourished, satisfied, and energized.

Why protein matters:
Protein provides amino acids needed to repair tissues, protect lean muscle, support immune health, and help you feel comfortably full after meals. Everyday sources include lentils (dal), chickpeas, kidney beans, paneer, tofu, Greek yogurt/curd, eggs, fish, and poultry.

Why dietary fiber is a silent hero:
Fiber supports smooth digestion, nourishes beneficial gut bacteria, moderates blood sugar rises, and adds gentle fullness. Include colorful vegetables, whole fruits, oats, brown rice, millets (ragi, jowar, bajra), flaxseeds, and nuts.

Healthy fats & hydration:
Small amounts of unsaturated fats from nuts, seeds, avocado, or cold-pressed oils help absorb vitamins. Drinking enough water throughout the day completes the foundation.""",
            contentHi = """स्वस्थ पोषण का अर्थ अपने पसंदीदा पारंपरिक भोजन को छोड़ना नहीं है, बल्कि ऐसी संतुलित थाली बनाना है जो आपको तृप्त, मजबूत और ऊर्जावान रखे।

प्रोटीन क्यों महत्वपूर्ण है:
प्रोटीन ऊतकों की मरम्मत करता है, मांसपेशियों को सुरक्षित रखता है, प्रतिरक्षा प्रणाली को मजबूत करता है और भोजन के बाद लंबे समय तक तृप्ति देता है। दैनिक स्रोतों में दाल, चना, राजमा, पनीर, टोफू, दही, अंडे और मछली शामिल हैं।

फाइबर का योगदान:
फाइबर पाचन को सुचारू रखता है, आंतों के अच्छे बैक्टीरिया को पोषण देता है और ब्लड शुगर को संतुलित रखने में मदद करता है। मौसमी सब्जियाँ, साबुत फल, ओट्स, मिलेट्स (रागी, ज्वार, बाजरा) और मेवे शामिल करें।

स्वस्थ वसा और पानी:
मेवे, बीज और संतुलित मात्रा में स्वस्थ तेल विटामिन के अवशोषण में मदद करते हैं। दिनभर पर्याप्त पानी पीना स्वस्थ दिनचर्या को पूरा करता है।""",
            categoryId = "cat_nutrition",
            categoryEn = "Nutrition & Healthy Food",
            categoryHi = "पोषण और स्वस्थ आहार",
            authorName = "Meera Nair, Registered Dietitian",
            imageKey = "metabolism",
            readTimeMinutes = 6L,
            featured = false,
            status = "published",
        ),
        HealthBlog(
            id = "blog_sleep_recovery",
            titleEn = "Importance of Sleep and Recovery",
            titleHi = "नींद और रिकवरी का महत्व",
            summaryEn = "Explore how restorative sleep influences hunger hormones, stress resilience, muscle recovery, and everyday decision-making.",
            summaryHi = "जानें कि गहरी नींद भूख के हार्मोन, तनाव प्रबंधन, मांसपेशियों की रिकवरी और दैनिक ऊर्जा को कैसे प्रभावित करती है।",
            contentEn = """Sleep is not lost productivity—it is the biological repair window where your brain consolidates memory, tissues heal, and appetite hormones reset.

How sleep connects to wellness and weight balance:
Short sleep can temporarily nudge hunger-signaling hormones higher (ghrelin) while lowering fullness cues (leptin), making sugary or heavy comfort foods feel harder to resist the next day. Consistently sleeping 7–9 hours for most adults supports steadier mood, clearer thinking, and healthier daily habits.

Gentle sleep hygiene tips:
• Keep a consistent wake and bedtime schedule, even on weekends.
• Dim bright screens 30–60 minutes before bed and wind down with reading or light stretching.
• Limit caffeine in the late afternoon.
• Create a cool, quiet, comfortable sleeping environment.

If you experience chronic snoring, gasping, or persistent insomnia, speak with a healthcare professional.""",
            contentHi = """नींद समय की बर्बादी नहीं है—यह वह जैविक समय है जब मस्तिष्क यादें सहेजता है, मांसपेशियों की मरम्मत होती है और भूख व ऊर्जा के हार्मोन संतुलित होते हैं।

नींद और स्वास्थ्य का संबंध:
कम नींद लेने से अगले दिन भूख बढ़ाने वाला हार्मोन (घ्रेलिन) बढ़ सकता है और संतुष्टि का संकेत देने वाला हार्मोन (लेप्टिन) कम हो सकता है। अधिकांश वयस्कों के लिए प्रतिदिन 7–9 घंटे की नियमित नींद बेहतर मनोदशा और स्वस्थ आदतों को बढ़ावा देती है।

अच्छी नींद के सरल उपाय:
• रोज़ सोने और जागने का एक निश्चित समय बनाए रखें।
• सोने से 30–60 मिनट पहले मोबाइल या स्क्रीन की तेज रोशनी कम करें।
• दोपहर के बाद कैफीन (चाय/कॉफी) सीमित रखें।
• शांत, ठंडा और आरामदायक सोने का वातावरण बनाएँ।

यदि आपको लगातार अनिद्रा या खर्राटों की समस्या हो, तो डॉक्टर से सलाह अवश्य लें।""",
            categoryId = "cat_sleep",
            categoryEn = "Sleep & Wellness",
            categoryHi = "नींद और स्वास्थ्य",
            authorName = "MedHealth Wellness Board",
            imageKey = "sleep",
            readTimeMinutes = 4L,
            featured = false,
            status = "published",
        ),
        HealthBlog(
            id = "blog_fat_burning_myths",
            titleEn = "Common Myths About Fat Burning — Debunked",
            titleHi = "फैट बर्निंग से जुड़े आम मिथक — सच्चाई जानें",
            summaryEn = "Spot-reduction exercises, magic morning drinks, and skipping meals—here is what scientific evidence actually says.",
            summaryHi = "स्पॉट रिडक्शन, जादुई सुबह के पेय और भोजन छोड़ने जैसे मिथकों पर विज्ञान वास्तव में क्या कहता है, जानें।",
            contentEn = """Wellness social media is filled with bold promises, but human physiology follows steady, evidence-based rules. Let's look at five widespread myths:

Myth 1: You can "spot reduce" fat from one area.
Doing hundreds of crunches strengthens abdominal muscles beneath the surface, which is great for posture and core stability, but your body determines where fat is mobilized genetically and systemically.

Myth 2: Special detox teas or lemon water melt body fat.
Warm water is a refreshing hydration habit, and citrus adds flavor—but no drink chemically melts adipose tissue. Your liver and kidneys already detoxify your body effectively.

Myth 3: Skipping meals speeds up results.
Severely skipping meals often causes intense rebound hunger, low concentration, irritability, and nutrient gaps. Regular, balanced meals support steadier energy.

Myth 4: Carbs are the enemy.
Whole-food carbohydrates—fruits, lentils, oats, brown rice, and millets—deliver essential energy, vitamins, and fiber for active living.

Myth 5: More sweat equals more fat burned.
Sweating regulates body temperature by releasing water and electrolytes. Hydration should always be replenished after exercise.

Healthy habits built patiently always outperform extreme trends.""",
            contentHi = """सोशल मीडिया पर तेजी से फैट घटाने के कई दावे किए जाते हैं, लेकिन मानव शरीर स्थिर और विज्ञान-आधारित नियमों पर काम करता है। आइए पांच आम मिथकों की सच्चाई जानें:

मिथक 1: एक ही हिस्से की चर्बी अलग से घटाई जा सकती है।
पेट की एक्सरसाइज कोर की मांसपेशियों को मजबूत बनाती है, लेकिन शरीर कहाँ से ऊर्जा के रूप में वसा का उपयोग करेगा, यह पूरे शरीर की प्रक्रिया और आनुवंशिकी पर निर्भर करता है।

मिथक 2: डिटॉक्स चाय या गर्म नींबू पानी चर्बी को पिघलाते हैं।
गर्म पानी पीना एक अच्छी हाइड्रेशन आदत है, लेकिन कोई भी पेय चर्बी को रासायनिक रूप से नहीं पिघलाता। आपका लिवर और किडनी शरीर की प्राकृतिक सफाई स्वयं करते हैं।

मिथक 3: भोजन छोड़ने से जल्दी परिणाम मिलते हैं।
भोजन छोड़ने से अक्सर अत्यधिक थकान, पोषक तत्वों की कमी और बाद में अधिक भूख लगती है। नियमित संतुलित भोजन ऊर्जा बनाए रखता है।

मिथक 4: सभी कार्बोहाइड्रेट नुकसानदायक हैं।
फल, दाल, ओट्स, ब्राउन राइस और मिलेट्स जैसे प्राकृतिक कार्ब्स ऊर्जा और फाइबर के उत्कृष्ट स्रोत हैं।

मिथक 5: अधिक पसीना मतलब अधिक फैट बर्न।
पसीना शरीर के तापमान को नियंत्रित करने का तरीका है। व्यायाम के बाद हमेशा पर्याप्त पानी पिएँ।

धैर्य से अपनाई गई स्वस्थ आदतें हमेशा किसी भी चरम ट्रेंड से बेहतर होती हैं।""",
            categoryId = "cat_lifestyle",
            categoryEn = "Healthy Lifestyle",
            categoryHi = "स्वस्थ जीवनशैली",
            authorName = "Dr. Ananya Sharma, Clinical Educator",
            imageKey = "fitness",
            readTimeMinutes = 6L,
            featured = false,
            status = "published",
        ),
    )
}
