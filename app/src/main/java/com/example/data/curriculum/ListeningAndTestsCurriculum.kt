package com.example.data.curriculum

import com.example.data.DifficultyLevel
import com.example.data.ExerciseType
import com.example.data.GrammarExample
import com.example.data.InteractiveQuestion
import com.example.data.ListeningExercise

object ListeningAndTestsCurriculum {
    val listeningExercises: List<ListeningExercise> = listOf(
        ListeningExercise(
            id = "list_1",
            title = "احوالپرسی رسمی در ایروان",
            typeLabel = "عبارت کوتاه",
            level = DifficultyLevel.A1,
            armenian = "Բարև ձեզ, ինչպե՞ս եք։",
            persianPronunciation = "باِرِو دزِز، اینچپِس اِک؟",
            persianTranslation = "سلام، حالتان چطور است؟",
            tipPersian = "در پایان جمله «ե՞ք» با آهنگ بالارونده پرسشی تلفظ می‌شود."
        ),
        ListeningExercise(
            id = "list_2",
            title = "پرسیدن قیمت در میوه‌فروشی",
            typeLabel = "جمله روزمره",
            level = DifficultyLevel.A1,
            armenian = "Ներողություն, մեկ կիլո ծիրանը ի՞նչ արժե։",
            persianPronunciation = "نِرُغوتْیون، مِک کیلو تْسیرانُ اینچ آرژِ؟",
            persianTranslation = "ببخشید، یک کیلو زردآلو چند است؟",
            tipPersian = "حرف ծ در «ծիրան» را بدون خروج هوا و سفت (تْس) تلفظ کنید."
        ),
        ListeningExercise(
            id = "list_3",
            title = "آدرس در تاکسی",
            typeLabel = "مکالمه کوتاه",
            level = DifficultyLevel.A1,
            armenian = "Խնդրում եմ կանգնեցրեք այստեղ՝ անկյունում։",
            persianPronunciation = "خُندْروم اِم کانگنِتْسْرِک آیستِغ՝ آنکْیونوم.",
            persianTranslation = "لطفاً همینجا سر نبش نگه دارید.",
            tipPersian = "تکیه روی هجای آخر «կանգնեցրե՛ք» و «անկյունո՛ւմ» قرار دارد."
        ),
        ListeningExercise(
            id = "list_4",
            title = "کاربرد حالت‌های «من»",
            typeLabel = "گرامر شنیداری",
            level = DifficultyLevel.A2,
            armenian = "Նա ինձնից փող վերցրեց և ինձ ասաց՝ վաղը կվերադարձնեմ։",
            persianPronunciation = "نا ایندْزْنیتْس پُغ وِرتْسرِتْس یِو ایندْز آساتْس՝ واغُ کِوِراداردْزْنِم.",
            persianTranslation = "او از من پول گرفت و به من گفت: فردا برمی‌گردانم.",
            tipPersian = "تفاوت «ինձնից» (از من) و «ինձ» (به من) را در جمله بشنوید."
        ),
        ListeningExercise(
            id = "list_5",
            title = "سفارش در قصابی",
            typeLabel = "گفتگوی روزمره",
            level = DifficultyLevel.A1,
            armenian = "Երկու կիլո առանց ոսկորի տավարի միս տվեք։",
            persianPronunciation = "یِرکو کیلو آڕانتْس وُسْکُری تاواری میس تِوِک.",
            persianTranslation = "دو کیلو گوشت گوساله بدون استخوان بدهید.",
            tipPersian = "کلمه «ոսկոր» به معنی استخوان است و با «առանց» (بدون) می‌آید."
        ),
        ListeningExercise(
            id = "list_6",
            title = "پرسیدن مبدأ و مقصد",
            typeLabel = "عبارت کاربردی",
            level = DifficultyLevel.A1,
            armenian = "Ո՞ւր ես գնում և որտեղի՞ց ես գալիս։",
            persianPronunciation = "اور اِس گِنوم یِو وُرتِغیتْس اِس گالیس؟",
            persianTranslation = "کجا می‌روی و از کجا می‌آیی؟",
            tipPersian = "«ո՞ւր» برای مقصد حرکت و «որտեղի՞ց» برای مبدأ استفاده می‌شود."
        )
    )

    val testQuestions: List<InteractiveQuestion> = listOf(
        InteractiveQuestion(
            id = "q_mc_1",
            type = ExerciseType.MULTIPLE_CHOICE,
            topic = "احوالپرسی",
            promptPersian = "کدام عبارت برای «صبح بخیر» در ارمنی شرقی درست است؟",
            options = listOf(
                GrammarExample("Բարի լույս", "باری لویس", "صبح بخیر"),
                GrammarExample("Բարի երեկո", "باری یِرِکو", "عصر بخیر"),
                GrammarExample("Ցտեսություն", "تْسِتِسوتْیون", "خداحافظ")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Բարի լույս",
            expectedPronunciation = "باری لویس",
            expectedTranslation = "صبح بخیر",
            explanationPersian = "«Բարի լույս» به معنای «صبح بخیر» (به‌طور تحت‌اللفظی: نورِ نیک) است."
        ),
        InteractiveQuestion(
            id = "q_fill_1",
            type = ExerciseType.FILL_IN_BLANK,
            topic = "حروف اضافه و ضمایر",
            promptPersian = "جای خالی را کامل کنید: «من با تو می‌آیم» -> Ես ___ հետ եմ գալիս։",
            armenianPrompt = "Ես ___ հետ եմ գալիս։",
            armenianPromptPronunciation = "یِس ___ هِت اِم گالیس.",
            options = listOf(
                GrammarExample("քեզ", "کِز", "با تو (քեզ հետ)"),
                GrammarExample("քո", "کُ", "مالِ تو"),
                GrammarExample("ինձնից", "ایندْزْنیتْس", "از من")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Ես քեզ հետ եմ գալիս։",
            expectedPronunciation = "یِس کِز هِت اِم گالیس.",
            expectedTranslation = "من با تو می‌آیم.",
            explanationPersian = "با حرف اضافه پسین «հետ» در معیار شرقی از شکل مفعولی «քեզ» استفاده می‌شود: քեզ հետ."
        ),
        InteractiveQuestion(
            id = "q_p2a_1",
            type = ExerciseType.PERSIAN_TO_ARMENIAN,
            topic = "خرید و قیمت",
            promptPersian = "به ارمنی شرقی ترجمه کنید: «این چقدر می‌ارزد (قیمتش چنده)؟»",
            expectedArmenianAnswer = "Սա ինչ արժե",
            expectedPronunciation = "سا اینچ آرژِ؟",
            expectedTranslation = "این چقدر می‌ارزد؟",
            explanationPersian = "برای پرسیدن قیمت از «Ի՞նչ արժե» (اینچ آرژِ) یا «Սա ի՞նչ արժե» استفاده می‌کنیم."
        ),
        InteractiveQuestion(
            id = "q_a2p_1",
            type = ExerciseType.ARMENIAN_TO_PERSIAN,
            topic = "فعل‌ها و ضمایر",
            promptPersian = "به فارسی ترجمه کنید:",
            armenianPrompt = "Ես նրան փող տվեցի։",
            armenianPromptPronunciation = "یِس نِران پُغ تِوِتْسی.",
            options = listOf(
                GrammarExample("Ես նրան փող տվեցի։", "یِس نِران پُغ تِوِتْسی.", "من به او پول دادم."),
                GrammarExample("Նա ինձնից փող վերցրեց։", "نا ایندْزْنیتْس پُغ وِرتْسرِتْس.", "او از من پول گرفت."),
                GrammarExample("Ես քեզ տեսա։", "یِس کِز تِسا.", "من تو را دیدم.")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Ես նրան փող տվեցի։",
            expectedPronunciation = "یِس نِران پُغ تِوِتْسی.",
            expectedTranslation = "من به او پول دادم.",
            explanationPersian = "«նրան» یعنی به او، «փող» یعنی پول، و «տվեցի» گذشته اول‌شخص از տալ (دادن) است."
        ),
        InteractiveQuestion(
            id = "q_arr_1",
            type = ExerciseType.ARRANGE_WORDS,
            topic = "ساختار جمله",
            promptPersian = "کلمات را برای ساختن جمله «من الان قهوه می‌نوشم» مرتب کنید:",
            wordTiles = listOf("խմում", "Ես", "սուրճ", "հիմա", "եմ"),
            expectedArmenianAnswer = "Ես հիմա սուրճ եմ խմում",
            expectedPronunciation = "یِس هیما سورچ اِم خِموم.",
            expectedTranslation = "من الان قهوه می‌نوشم.",
            explanationPersian = "ترتیب طبیعی: فاعل (Ես) + قید زمان (հիմա) + مفعول (սուրճ) + فعل کمکی (եմ) + ریشه حال (խմում)."
        ),
        InteractiveQuestion(
            id = "q_opp_1",
            type = ExerciseType.MATCH_OPPOSITES,
            topic = "صفت‌ها و متضادها",
            promptPersian = "متضاد کلمه «թանկ» (تانک = گران) کدام است؟",
            armenianPrompt = "թանկ",
            armenianPromptPronunciation = "تانک",
            options = listOf(
                GrammarExample("էժան", "اِژان", "ارزان"),
                GrammarExample("տաք", "تاک", "گرم"),
                GrammarExample("բաց", "باتْس", "باز")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "էժան",
            expectedPronunciation = "اِژان",
            expectedTranslation = "ارزان",
            explanationPersian = "متضاد «թանկ» (گران) کلمه «էժան» (اِژان = ارزان) است."
        ),
        InteractiveQuestion(
            id = "q_match_1",
            type = ExerciseType.MATCH_MEANINGS,
            topic = "میوه و سبزیجات",
            promptPersian = "معادل ارمنی کلمه «انار» کدام است؟",
            options = listOf(
                GrammarExample("նուռ", "نوڕ", "انار"),
                GrammarExample("ծիրան", "تْسیران", "زردآلو"),
                GrammarExample("խնձոր", "خُندْزُر", "سیب")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "նուռ",
            expectedPronunciation = "نوڕ",
            expectedTranslation = "انار",
            explanationPersian = "«նուռ» با حرف ռ (رِ غلتان) به معنی انار است."
        ),
        InteractiveQuestion(
            id = "q_conj_1",
            type = ExerciseType.VERB_CONJUGATION,
            topic = "صرف فعل",
            promptPersian = "صرف صحیح فعل «գալ» (آمدن) برای «Մենք» (ما) در زمان حال کدام است؟",
            options = listOf(
                GrammarExample("Մենք գալիս ենք", "مِنک گالیس اِنک", "ما می‌آییم"),
                GrammarExample("Մենք գնում ենք", "مِنک گِنوم اِنک", "ما می‌رویم"),
                GrammarExample("Մենք եկանք", "مِنک یِکانک", "ما آمدیم (گذشته)")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Մենք գալիս ենք",
            expectedPronunciation = "مِنک گالیس اِنک",
            expectedTranslation = "ما می‌آییم",
            explanationPersian = "فعل «գալ» در زمان حال به شکل «գալիս» صرف می‌شود و برای Մենք فعل کمکی «ենք» می‌گیرد."
        ),
        InteractiveQuestion(
            id = "q_list_1",
            type = ExerciseType.LISTENING_COMPREHENSION,
            topic = "درک شنیداری",
            promptPersian = "عبارت را بشنوید و معنی صحیح آن را انتخاب کنید:",
            armenianPrompt = "Կանգնեցրեք այստեղ",
            armenianPromptPronunciation = "کانگنِتْسْرِک آیستِغ",
            options = listOf(
                GrammarExample("Կանգնեցրեք այստեղ", "کانگنِتْسْرِک آیستِغ", "همینجا نگه دارید"),
                GrammarExample("Որտե՞ղ է կանգառը", "وُرتِغ اِ کانگاڕُ؟", "ایستگاه کجاست؟"),
                GrammarExample("Գնացեք ուղիղ", "گِناتْسِک اوغیغ", "مستقیم بروید")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Կանգնեցրեք այստեղ",
            expectedPronunciation = "کانگنِتْسْرِک آیستِغ",
            expectedTranslation = "همینجا نگه دارید",
            explanationPersian = "«Կանգնեցրեք այստեղ» در تاکسی برای متوقف کردن ماشین در محل مورد نظر استفاده می‌شود."
        ),
        InteractiveQuestion(
            id = "q_role_1",
            type = ExerciseType.CONVERSATION_ROLE_PLAY,
            topic = "مکالمه روزمره",
            promptPersian = "فروشنده به شما می‌گوید: «Տոպրակ պե՞տք է ձեզ» (کیسه نیاز دارید؟). بهترین پاسخ چیست؟",
            armenianPrompt = "Տոպրակ պե՞տք է ձեզ։",
            armenianPromptPronunciation = "تُپراک پِتْک اِ دزِز؟",
            options = listOf(
                GrammarExample("Այո, խնդրում եմ մեկ տոպրակ։", "آیو، خُندْروم اِم مِک تُپراک.", "بله، لطفاً یک کیسه."),
                GrammarExample("Ես Իրանից եմ։", "یِس ایرانیتْس اِم.", "من از ایران هستم."),
                GrammarExample("Ժամը երեքին։", "ژامُ یِرِکین.", "ساعت سه.")
            ),
            correctOptionIndex = 0,
            expectedArmenianAnswer = "Այո, խնդրում եմ մեկ տոպրակ։",
            expectedPronunciation = "آیو، خُندْروم اِم مِک تُپراک.",
            expectedTranslation = "بله، لطفاً یک کیسه بدهید.",
            explanationPersian = "در فروشگاه‌ها برای پاسخ به «Տոպրակ պե՞տք է» می‌توانیم بگوییم «Այո, խնդրում եմ» یا «Ոչ, շնորհակալություն»."
        )
    )
}
