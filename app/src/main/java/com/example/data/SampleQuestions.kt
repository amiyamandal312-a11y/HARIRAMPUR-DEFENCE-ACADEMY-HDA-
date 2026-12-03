package com.example.data

import com.example.model.ExamLanguage
import com.example.model.ExamQuestion
import com.example.model.ExamSection
import com.example.model.QuestionContent

object SampleQuestions {

  val defaultBank: Map<ExamSection, List<ExamQuestion>> =
    mapOf(
      ExamSection.MATH to
        listOf(
          ExamQuestion(
            id = "math_1",
            section = ExamSection.MATH,
            text = "A train 180 m long crosses a pole in 9 seconds. What is its speed in km/h?",
            options = listOf("72 km/h", "64 km/h", "80 km/h", "60 km/h"),
            correctIndex = 0,
            explanation = "Speed = 180 / 9 = 20 m/s. Converting to km/h: 20 × (18 / 5) = 72 km/h.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "180 मीटर लंबी एक ट्रेन एक खंभे को 9 सेकंड में पार करती है। किमी/घंटा में इसकी गति क्या है?",
                    options = listOf("72 किमी/घंटा", "64 किमी/घंटा", "80 किमी/घंटा", "60 किमी/घंटा"),
                    explanation =
                      "गति = 180 / 9 = 20 मी/से। किमी/घंटा में बदलने पर: 20 × (18 / 5) = 72 किमी/घंटा।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "180 মিটার দীর্ঘ একটি ট্রেন 9 সেকেন্ডে একটি খুঁটি অতিক্রম করে। কিমি/ঘণ্টায় ট্রেনটির গতিবেগ কত?",
                    options = listOf("72 কিমি/ঘণ্টা", "64 কিমি/ঘণ্টা", "80 কিমি/ঘণ্টা", "60 কিমি/ঘণ্টা"),
                    explanation =
                      "গতিবেগ = 180 / 9 = 20 মি/সে। কিমি/ঘণ্টায় রূপান্তর: 20 × (18 / 5) = 72 কিমি/ঘণ্টা।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "math_2",
            section = ExamSection.MATH,
            text = "If 15% of x is equal to 25% of y, then what is the ratio x : y?",
            options = listOf("3 : 5", "4 : 3", "5 : 3", "3 : 4"),
            correctIndex = 2,
            explanation = "15% of x = 25% of y ⇒ x / y = 25 / 15 = 5 / 3, so x : y = 5 : 3.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "यदि x का 15%, y के 25% के बराबर है, तो x : y का अनुपात क्या है?",
                    options = listOf("3 : 5", "4 : 3", "5 : 3", "3 : 4"),
                    explanation = "x का 15% = y का 25% ⇒ x / y = 25 / 15 = 5 / 3, अतः x : y = 5 : 3।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "যদি x-এর 15%, y-এর 25%-এর সমান হয়, তবে x : y অনুপাত কত?",
                    options = listOf("3 : 5", "4 : 3", "5 : 3", "3 : 4"),
                    explanation = "x-এর 15% = y-এর 25% ⇒ x / y = 25 / 15 = 5 / 3, অর্থাৎ x : y = 5 : 3।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "math_3",
            section = ExamSection.MATH,
            text =
              "The cost price of 20 articles is equal to the selling price of 16 articles. Find the profit percentage.",
            options = listOf("20%", "25%", "30%", "15%"),
            correctIndex = 1,
            explanation =
              "20 × CP = 16 × SP ⇒ SP / CP = 20 / 16 = 5 / 4. Profit % = (1 / 4) × 100 = 25%.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "20 वस्तुओं का क्रय मूल्य 16 वस्तुओं के विक्रय मूल्य के बराबर है। लाभ प्रतिशत ज्ञात कीजिए।",
                    options = listOf("20%", "25%", "30%", "15%"),
                    explanation =
                      "20 × क्रय मूल्य = 16 × विक्रय मूल्य ⇒ लाभ % = (4 / 16) × 100 = 25%।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "20টি দ্রব্যের ক্রয়মূল্য 16টি দ্রব্যের বিক্রয়মূল্যের সমান। লাভের শতকরা হার নির্ণয় করো।",
                    options = listOf("20%", "25%", "30%", "15%"),
                    explanation =
                      "20 × ক্রয়মূল্য = 16 × বিক্রয়মূল্য ⇒ লাভ % = (4 / 16) × 100 = 25%।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "math_4",
            section = ExamSection.MATH,
            text =
              "Find the compound interest on ₹10,000 for 2 years at 10% per annum, compounded annually.",
            options = listOf("₹2,000", "₹2,200", "₹1,900", "₹2,100"),
            correctIndex = 3,
            explanation = "Amount = 10,000 × (1.1)² = ₹12,100. CI = 12,100 − 10,000 = ₹2,100.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "₹10,000 पर 10% वार्षिक दर से 2 वर्षों का वार्षिक चक्रवृद्धि ब्याज ज्ञात कीजिए।",
                    options = listOf("₹2,000", "₹2,200", "₹1,900", "₹2,100"),
                    explanation =
                      "मिश्रधन = 10,000 × (1.1)² = ₹12,100। चक्रवृद्धि ब्याज = 12,100 − 10,000 = ₹2,100।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "বার্ষিক 10% চক্রবৃদ্ধি সুদের হারে ₹10,000-এর 2 বছরের চক্রবৃদ্ধি সুদ কত হবে?",
                    options = listOf("₹2,000", "₹2,200", "₹1,900", "₹2,100"),
                    explanation =
                      "সুদ-আসল = 10,000 × (1.1)² = ₹12,100। চক্রবৃদ্ধি সুদ = 12,100 − 10,000 = ₹2,100।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "math_5",
            section = ExamSection.MATH,
            text =
              "A and B together can complete a work in 12 days, and A alone can complete it in 20 days. In how many days can B alone complete the work?",
            options = listOf("25 days", "30 days", "36 days", "40 days"),
            correctIndex = 1,
            explanation = "B's 1-day work = 1/12 − 1/20 = (5 − 3)/60 = 1/30. Hence 30 days.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "A और B मिलकर एक कार्य को 12 दिनों में पूरा कर सकते हैं, और A अकेले इसे 20 दिनों में पूरा कर सकता है। B अकेले उस कार्य को कितने दिनों में पूरा कर सकता है?",
                    options = listOf("25 दिन", "30 दिन", "36 दिन", "40 दिन"),
                    explanation = "B का 1 दिन का कार्य = 1/12 − 1/20 = 1/30। अतः 30 दिन।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "A এবং B একত্রে একটি কাজ 12 দিনে করতে পারে, এবং A একা কাজটি 20 দিনে করতে পারে। B একা কাজটি কত দিনে সম্পন্ন করতে পারবে?",
                    options = listOf("25 দিন", "30 দিন", "36 দিন", "40 দিন"),
                    explanation = "B-এর 1 দিনের কাজ = 1/12 − 1/20 = 1/30। সুতরাং 30 দিন।",
                  ),
              ),
          ),
        ),
      ExamSection.REASONING to
        listOf(
          ExamQuestion(
            id = "reas_1",
            section = ExamSection.REASONING,
            text =
              "Select the number that will replace the question mark (?) in the series: 7, 13, 25, 49, 97, ?",
            options = listOf("191", "193", "195", "189"),
            correctIndex = 1,
            explanation = "Each term follows (previous × 2 − 1): 97 × 2 − 1 = 193.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "निम्नलिखित श्रृंखला में प्रश्न चिह्न (?) के स्थान पर आने वाली संख्या का चयन कीजिए: 7, 13, 25, 49, 97, ?",
                    options = listOf("191", "193", "195", "189"),
                    explanation = "प्रत्येक पद (पिछला × 2 − 1) का अनुसरण करता है: 97 × 2 − 1 = 193।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "নিচের সিরিজে প্রশ্নবোধক চিহ্নের (?) স্থানে কোন সংখ্যা বসবে: 7, 13, 25, 49, 97, ?",
                    options = listOf("191", "193", "195", "189"),
                    explanation = "প্রতিটি পদ (পূর্ববর্তী × 2 − 1) নিয়ম মেনে চলে: 97 × 2 − 1 = 193।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "reas_2",
            section = ExamSection.REASONING,
            text =
              "In a certain code language, 'TARGET' is written as 'UBSHFU'. How will 'SYSTEM' be written in that code?",
            options = listOf("TZTUFN", "TZTUFM", "SZTUEN", "UZTVFO"),
            correctIndex = 0,
            explanation =
              "Each letter shifts +1 forward in the alphabet: S→T, Y→Z, S→T, T→U, E→F, M→N.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "एक निश्चित कूट भाषा में, 'TARGET' को 'UBSHFU' लिखा जाता है। उसी कूट भाषा में 'SYSTEM' को कैसे लिखा जाएगा?",
                    options = listOf("TZTUFN", "TZTUFM", "SZTUEN", "UZTVFO"),
                    explanation =
                      "प्रत्येक अक्षर वर्णमाला में +1 आगे बढ़ता है: S→T, Y→Z, S→T, T→U, E→F, M→N।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "একটি নির্দিষ্ট কোড ভাষায় 'TARGET'-কে 'UBSHFU' লেখা হয়। ওই একই কোডে 'SYSTEM'-কে কীভাবে লেখা হবে?",
                    options = listOf("TZTUFN", "TZTUFM", "SZTUEN", "UZTVFO"),
                    explanation =
                      "প্রতিটি অক্ষর বর্ণমালায় +1 করে এগিয়েছে: S→T, Y→Z, S→T, T→U, E→F, M→N।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "reas_3",
            section = ExamSection.REASONING,
            text =
              "Pointing to a photograph, Rohan said, 'She is the daughter of my grandfather's only son.' How is the girl related to Rohan?",
            options = listOf("Cousin", "Aunt", "Sister", "Mother"),
            correctIndex = 2,
            explanation =
              "Grandfather's only son is Rohan's father; his daughter is Rohan's sister.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "एक तस्वीर की ओर इशारा करते हुए रोहन ने कहा, 'वह मेरे दादाजी के इकलौते बेटे की बेटी है।' तस्वीर में दिख रही लड़की का रोहन से क्या संबंध है?",
                    options = listOf("चचेरी बहन", "बुआ", "बहन", "माँ"),
                    explanation =
                      "दादाजी के इकलौते बेटे रोहन के पिता हैं; उनकी बेटी रोहन की बहन है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "একটি ছবির দিকে নির্দেশ করে রোহন বলল, 'সে আমার ঠাকুরদার একমাত্র ছেলের মেয়ে।' ছবির মেয়েটি রোহনের কে হয়?",
                    options = listOf("তুতো বোন", "পিসি", "বোন", "মা"),
                    explanation = "ঠাকুরদার একমাত্র ছেলে হলেন রোহনের বাবা; তাঁর মেয়ে রোহনের বোন।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "reas_4",
            section = ExamSection.REASONING,
            text =
              "Three of the following four words are alike in a certain way and one is different. Pick the odd word out.",
            options = listOf("Square", "Triangle", "Circle", "Cube"),
            correctIndex = 3,
            explanation = "Square, Triangle, and Circle are 2D figures, whereas Cube is 3D.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "निम्नलिखित चार शब्दों में से तीन एक निश्चित तरीके से समान हैं और एक भिन्न है। असंगत शब्द का चयन कीजिए।",
                    options = listOf("वर्ग", "त्रिभुज", "वृत्त", "घन"),
                    explanation = "वर्ग, त्रिभुज और वृत्त 2D आकृतियाँ हैं, जबकि घन एक 3D आकृति है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "নিচের চারটি শব্দের মধ্যে তিনটি কোনোভাবে একরকম এবং একটি ভিন্ন। বেমানান শব্দটি বেছে নাও।",
                    options = listOf("বর্গক্ষেত্র", "ত্রিভুজ", "বৃত্ত", "ঘনক"),
                    explanation =
                      "বর্গক্ষেত্র, ত্রিভুজ এবং বৃত্ত হলো 2D আকৃতি, কিন্তু ঘনক (Cube) হলো 3D আকৃতি।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "reas_5",
            section = ExamSection.REASONING,
            text =
              "Select the option related to the third word in the same way as the second is related to the first: Doctor : Hospital :: Teacher : ?",
            options = listOf("Court", "School", "Factory", "Laboratory"),
            correctIndex = 1,
            explanation = "A Doctor works in a Hospital; similarly, a Teacher works in a School.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text =
                      "उस विकल्प का चयन कीजिए जो तीसरे शब्द से उसी प्रकार संबंधित है जैसे दूसरा शब्द पहले शब्द से संबंधित है: डॉक्टर : अस्पताल :: शिक्षक : ?",
                    options = listOf("न्यायालय", "विद्यालय", "कारखाना", "प्रयोगशाला"),
                    explanation =
                      "डॉक्टर अस्पताल में काम करता है; इसी प्रकार शिक्षक विद्यालय में पढ़ाता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "প্রথম দুটি শব্দের সম্পর্কের মতো তৃতীয় শব্দের সাথে সম্পর্কিত সঠিক বিকল্পটি বেছে নাও: ডাক্তার : হাসপাতাল :: শিক্ষক : ?",
                    options = listOf("আদালত", "বিদ্যালয়", "কারখানা", "পরীক্ষাগার"),
                    explanation =
                      "ডাক্তার হাসপাতালে কাজ করেন; একইভাবে শিক্ষক বিদ্যালয়ে পড়ান।",
                  ),
              ),
          ),
        ),
      ExamSection.GK to
        listOf(
          ExamQuestion(
            id = "gk_1",
            section = ExamSection.GK,
            text =
              "Which Article of the Indian Constitution deals with the abolition of Untouchability?",
            options = listOf("Article 15", "Article 16", "Article 17", "Article 18"),
            correctIndex = 2,
            explanation = "Article 17 abolishes untouchability and forbids its practice in any form.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "भारतीय संविधान का कौन-सा अनुच्छेद अस्पृश्यता के उन्मूलन से संबंधित है?",
                    options = listOf("अनुच्छेद 15", "अनुच्छेद 16", "अनुच्छेद 17", "अनुच्छेद 18"),
                    explanation =
                      "अनुच्छेद 17 अस्पृश्यता को समाप्त करता है और किसी भी रूप में इसके आचरण का निषेध करता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "ভারতীয় সংবিধানের কোন অনুচ্ছেদে অস্পৃশ্যতা দূরীকরণের কথা বলা হয়েছে?",
                    options = listOf("অনুচ্ছেদ 15", "অনুচ্ছেদ 16", "অনুচ্ছেদ 17", "অনুচ্ছেদ 18"),
                    explanation =
                      "অনুচ্ছেদ 17 অস্পৃশ্যতা বিলোপ করে এবং যেকোনো রূপে এর অনুশীলন নিষিদ্ধ করে।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "gk_2",
            section = ExamSection.GK,
            text =
              "Which river is popularly known as the 'Sorrow of Bihar' due to frequent floods and shifting courses?",
            options = listOf("Kosi", "Gandak", "Son", "Damodar"),
            correctIndex = 0,
            explanation =
              "The Kosi River frequently changes course and causes severe floods in northern Bihar.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "लगातार बाढ़ और मार्ग बदलने के कारण किस नदी को 'बिहार का शोक' कहा जाता है?",
                    options = listOf("कोसी", "गंडक", "सोन", "दामोदर"),
                    explanation =
                      "कोसी नदी बार-बार अपना मार्ग बदलती है और उत्तरी बिहार में भीषण बाढ़ लाती है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text =
                      "বারবার গতিপথ পরিবর্তন ও বন্যার কারণে কোন নদীকে 'বিহারের দুঃখ' বলা হয়?",
                    options = listOf("কোসি", "গণ্ডক", "শোন", "দামোদর"),
                    explanation =
                      "কোসি নদী ঘন ঘন গতিপথ পরিবর্তন করে এবং উত্তর বিহারে ভয়াবহ বন্যার সৃষ্টি করে।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "gk_3",
            section = ExamSection.GK,
            text = "Who was the first woman President of the Indian National Congress?",
            options =
              listOf("Sarojini Naidu", "Annie Besant", "Sucheta Kripalani", "Vijaya Lakshmi Pandit"),
            correctIndex = 1,
            explanation =
              "Annie Besant presided over the 1917 Calcutta session (Sarojini Naidu was the first Indian woman President in 1925).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "भारतीय राष्ट्रीय कांग्रेस की प्रथम महिला अध्यक्ष कौन थीं?",
                    options =
                      listOf("सरोजिनी नायडू", "एनी बेसेंट", "सुचेता कृपलानी", "विजयलक्ष्मी पंडित"),
                    explanation =
                      "एनी बेसेंट ने 1917 के कलकत्ता अधिवेशन की अध्यक्षता की थी (सरोजिनी नायडू 1925 में प्रथम भारतीय महिला अध्यक्ष थीं)।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "ভারতীয় জাতীয় কংগ্রেসের প্রথম মহিলা সভাপতি কে ছিলেন?",
                    options =
                      listOf("সরোজিনী নাইডু", "অ্যানি বেসান্ত", "সুচেতা কৃপালনী", "বিজয়লক্ষ্মী পণ্ডিত"),
                    explanation =
                      "অ্যানি বেসান্ত 1917 সালের কলকাতা অধিবেশনের সভাপতিত্ব করেন (সরোজিনী নাইডু 1925 সালে প্রথম ভারতীয় মহিলা সভাপতি হন)।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "gk_4",
            section = ExamSection.GK,
            text = "Deficiency of which vitamin causes Scurvy?",
            options = listOf("Vitamin A", "Vitamin B12", "Vitamin D", "Vitamin C"),
            correctIndex = 3,
            explanation = "Scurvy is caused by prolonged deficiency of Vitamin C (ascorbic acid).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "किस विटामिन की कमी से स्कर्वी रोग होता है?",
                    options = listOf("विटामिन A", "विटामिन B12", "विटामिन D", "विटामिन C"),
                    explanation =
                      "स्कर्वी रोग विटामिन C (एस्कॉर्बिक एसिड) की लंबे समय तक कमी के कारण होता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "কোন ভিটামিনের অভাবে স্কার্ভি রোগ হয়?",
                    options = listOf("ভিটামিন A", "ভিটামিন B12", "ভিটামিন D", "ভিটামিন C"),
                    explanation =
                      "ভিটামিন C (অ্যাসকরবিক অ্যাসিড)-এর দীর্ঘস্থায়ী অভাবের ফলে স্কার্ভি রোগ হয়।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "gk_5",
            section = ExamSection.GK,
            text = "In which year was the historic Battle of Plassey fought?",
            options = listOf("1757", "1764", "1761", "1773"),
            correctIndex = 0,
            explanation =
              "The Battle of Plassey was fought on 23 June 1757 between the British East India Company and Siraj-ud-Daulah.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "प्लासी का ऐतिहासिक युद्ध किस वर्ष लड़ा गया था?",
                    options = listOf("1757", "1764", "1761", "1773"),
                    explanation =
                      "प्लासी का युद्ध 23 जून 1757 को ब्रिटिश ईस्ट इंडिया कंपनी और सिराजुद्दौला के बीच लड़ा गया था।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "পলাশীর ঐতিহাসিক যুদ্ধ কত সালে সংঘটিত হয়েছিল?",
                    options = listOf("1757", "1764", "1761", "1773"),
                    explanation =
                      "পলাশীর যুদ্ধ 1757 সালের 23 জুন ব্রিটিশ ইস্ট ইন্ডিয়া কোম্পানি ও সিরাজউদ্দৌলার মধ্যে সংঘটিত হয়।",
                  ),
              ),
          ),
        ),
      ExamSection.HINDI to
        listOf(
          ExamQuestion(
            id = "hindi_1",
            section = ExamSection.HINDI,
            text = "'आँख का तारा होना' मुहावरे का सही अर्थ क्या है?",
            options =
              listOf("अत्यंत प्रिय होना", "आँखों में दर्द होना", "बहुत चालाक होना", "दूर की सोचना"),
            correctIndex = 0,
            explanation =
              "The idiom 'आँख का तारा होना' means 'अत्यंत प्रिय होना' (being very dear).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "'आँख का तारा होना' मुहावरे का सही अर्थ क्या है?",
                    options =
                      listOf("अत्यंत प्रिय होना", "आँखों में दर्द होना", "बहुत चालाक होना", "दूर की सोचना"),
                    explanation = "'आँख का तारा होना' का अर्थ 'अत्यंत प्रिय या बहुत प्यारा होना' होता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "'आँख का तारा होना' বাগধারাটির সঠিক অর্থ কী? (हिन्दी व्याकरण)",
                    options =
                      listOf(
                        "अत्यंत प्रिय होना (অত্যন্ত প্রিয় হওয়া)",
                        "आँखों में दर्द होना (চোখে ব্যথা হওয়া)",
                        "बहुत चालाक होना (খুব চালাক হওয়া)",
                        "दूर की सोचना (দূরদর্শী হওয়া)",
                      ),
                    explanation = "'आँख का तारा होना' বাগধারাটির অর্থ হলো 'অত্যন্ত প্রিয় হওয়া'।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "hindi_2",
            section = ExamSection.HINDI,
            text = "'कमल' शब्द का पर्यायवाची शब्द इनमें से कौन-सा नहीं है?",
            options = listOf("पंकज", "नीरज", "जलद", "सरोज"),
            correctIndex = 2,
            explanation =
              "'जलद' is a synonym for cloud (बादल), whereas पंकज, नीरज, and सरोज mean lotus (कमल).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "'कमल' शब्द का पर्यायवाची शब्द इनमें से कौन-सा नहीं है?",
                    options = listOf("पंकज", "नीरज", "जलद", "सरोज"),
                    explanation =
                      "'जलद' बादल का पर्यायवाची है, जबकि पंकज, नीरज और सरोज कमल के पर्यायवाची हैं।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "নিচের কোনটি 'कमल' (পদ্ম) শব্দের সমার্থক শব্দ নয়?",
                    options = listOf("पंकज", "नीरज", "जलद", "सरोज"),
                    explanation =
                      "'जलद' হলো মেঘের (बादल) সমার্থক শব্দ, যেখানে पंकज, नीरज এবং सरोज পদ্মের সমার্থক।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "hindi_3",
            section = ExamSection.HINDI,
            text = "निम्नलिखित में से शुद्ध वर्तनी वाले शब्द का चयन कीजिए:",
            options = listOf("कवयित्री", "कवियित्री", "कवयीत्री", "कवयत्री"),
            correctIndex = 0,
            explanation = "The grammatically correct feminine spelling of कवि (poet) is 'कवयित्री'.",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "निम्नलिखित में से शुद्ध वर्तनी वाले शब्द का चयन कीजिए:",
                    options = listOf("कवयित्री", "कवियित्री", "कवयीत्री", "कवयत्री"),
                    explanation = "कवि का स्त्रीलिंग शुद्ध रूप 'कवयित्री' होता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "নিচের কোন বানানটি শুদ্ধ (शुद्ध वर्तनी)?",
                    options = listOf("कवयित्री", "कवियित्री", "कवयीत्री", "कवयत्री"),
                    explanation = "'कवि' শব্দের শুদ্ধ স্ত্রীলিঙ্গ বানান হলো 'कवयित्री'।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "hindi_4",
            section = ExamSection.HINDI,
            text = "'जो सब कुछ जानता हो' वाक्यांश के लिए एक सार्थक शब्द क्या होगा?",
            options = listOf("अल्पज्ञ", "सर्वज्ञ", "अज्ञानी", "मर्मज्ञ"),
            correctIndex = 1,
            explanation = "One who knows everything is called 'सर्वज्ञ' (omniscient).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "'जो सब कुछ जानता हो' वाक्यांश के लिए एक सार्थक शब्द क्या होगा?",
                    options = listOf("अल्पज्ञ", "सर्वज्ञ", "अज्ञानी", "मर्मज्ञ"),
                    explanation = "जो सब कुछ जानता हो उसे 'सर्वज्ञ' कहा जाता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "'जो सब कुछ जानता हो' (যিনি সব কিছু জানেন) — এক কথায় কী হবে?",
                    options = listOf("अल्पज्ञ", "सर्वज्ञ", "अज्ञानी", "मर्मज्ञ"),
                    explanation = "যিনি সব কিছু জানেন তাঁকে 'सर्वज्ञ' (সর্বজ্ঞ) বলা হয়।",
                  ),
              ),
          ),
          ExamQuestion(
            id = "hindi_5",
            section = ExamSection.HINDI,
            text = "'उत्कर्ष' शब्द का सही विलोम शब्द क्या है?",
            options = listOf("अपकर्ष", "निष्कर्ष", "प्रकर्ष", "आकर्ष"),
            correctIndex = 0,
            explanation = "The antonym of 'उत्कर्ष' (rise/progress) is 'अपकर्ष' (decline).",
            translations =
              mapOf(
                ExamLanguage.HINDI to
                  QuestionContent(
                    text = "'उत्कर्ष' शब्द का सही विलोम शब्द क्या है?",
                    options = listOf("अपकर्ष", "निष्कर्ष", "प्रकर्ष", "आकर्ष"),
                    explanation = "'उत्कर्ष' (उन्नति) का विलोम शब्द 'अपकर्ष' (अवनति) होता है।",
                  ),
                ExamLanguage.BENGALI to
                  QuestionContent(
                    text = "'उत्कर्ष' শব্দের সঠিক বিপরীত শব্দ (विलोम शब्द) কোনটি?",
                    options = listOf("अपकर्ष", "निष्कर्ष", "प्रकर्ष", "आकर्ष"),
                    explanation = "'उत्कर्ष' (উন্নতি)-এর বিপরীত শব্দ হলো 'अपकर्ष' (অবনতি)।",
                  ),
              ),
          ),
        ),
    )
}
