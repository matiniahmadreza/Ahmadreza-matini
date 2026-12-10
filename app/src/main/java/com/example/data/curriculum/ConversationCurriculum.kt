package com.example.data.curriculum

import com.example.data.ConversationCategory
import com.example.data.ConversationLesson
import com.example.data.DialogueLine
import com.example.data.DifficultyLevel
import com.example.data.GrammarExample

object ConversationCurriculum {
    val lessons: List<ConversationLesson> = listOf(
        ConversationLesson(
            id = "conv_intro",
            title = "معرفی خود و آشنایی اولیه",
            category = ConversationCategory.INTRODUCING_YOURSELF,
            level = DifficultyLevel.A1,
            scenarioPersian = "شما به تازگی وارد ایروان شده‌اید و خود را به یک همسایه یا همکار جدید معرفی می‌کنید.",
            dialogue = listOf(
                DialogueLine("آرمِن", "Բարև ձեզ, իմ անունը Արմեն է։ Իսկ ձե՞ր անունը։", "باِرِو دزِز، ایم آنونُ آرمِن اِ. ایسْک دزِر آنونُ؟", "سلام، اسم من آرمن است. اسم شما چیست؟"),
                DialogueLine("شما", "Բարև ձեզ, իմ անունը Ալի է։ Ես Իրանից եմ։", "باِرِو دزِز، ایم آنونُ علی اِ. یِس ایرانیتْس اِم.", "سلام، اسم من علی است. من از ایران هستم."),
                DialogueLine("آرمِن", "Շատ հաճելի է։ Երևանում ապրո՞ւմ եք, թե՞ հյուր եք։", "شات هاچِلی اِ. یِرِوانوم آپروم اِک، تِ هْیور اِک؟", "خیلی خوشبختم. در ایروان زندگی می‌کنید یا مهمان هستید؟"),
                DialogueLine("شما", "Հիմա այստեղ եմ ապրում ու աշխատում եմ։", "هیما آیستِغ اِم آپروم او آشخاتوم اِم.", "الان اینجا زندگی و کار می‌کنم.")
            ),
            keyVocabulary = listOf(
                GrammarExample("անուն", "آنون", "اسم / نام"),
                GrammarExample("հաճելի է", "هاچِلی اِ", "خوشبختم / باعث خوشحالی است"),
                GrammarExample("հյուր", "هْیور", "مهمان")
            ),
            usefulExpressions = listOf(
                GrammarExample("Ուրախ եմ ծանոթանալու համար։", "اوراخ اِم تْسانُتانالو هامار.", "از آشنایی با شما خوشحالم.")
            ),
            rolePlayContext = "You are Armen, a friendly local neighbor in Yerevan meeting a Persian speaker who recently moved to Armenia. Speak only Eastern Armenian (A1 level) in short friendly turns."
        ),
        ConversationLesson(
            id = "conv_meeting_people",
            title = "آشنایی با افراد جدید در کافه",
            category = ConversationCategory.MEETING_NEW_PEOPLE,
            level = DifficultyLevel.A1,
            scenarioPersian = "در یک کافه یا رویداد اجتماعی در مرکز شهر با یک فرد جدید صحبت می‌کنید.",
            dialogue = listOf(
                DialogueLine("آنی", "Ողջույն, դուք հայերեն խոսո՞ւմ եք։", "وُغْجوین، دوک هایِرِن خُسوم اِک؟", "درود، شما ارمنی صحبت می‌کنید؟"),
                DialogueLine("شما", "Մի քիչ եմ խոսում, հիմա սովորում եմ։", "می کیچ اِم خُسوم، هیما سُووُروم اِم.", "کمی صحبت می‌کنم، الان دارم یاد می‌گیرم."),
                DialogueLine("آنی", "Շատ լավ է, կեցցեք։ Ո՞ր թաղամասում եք ապրում։", "شات لاو اِ، کِتْسْتْسِک. وُر تاغاماسوم اِک آپروم؟", "خیلی خوب است، آفرین! در کدام محله زندگی می‌کنید؟"),
                DialogueLine("شما", "Կենտրոնում՝ Կասկադի մոտ։", "کِنترُنوم՝ کاسکادی مُت.", "در مرکز شهر، نزدیک کاسکاد.")
            ),
            keyVocabulary = listOf(
                GrammarExample("թաղամաս", "تاغاماس", "محله"),
                GrammarExample("սովորել", "سُووُرِل", "یاد گرفتن")
            ),
            usefulExpressions = listOf(
                GrammarExample("Կարո՞ղ ենք դանդաղ խոսել։", "کارُغ اِنک دانداغ خُسِل؟", "می‌توانیم آرام‌تر صحبت کنیم؟")
            ),
            rolePlayContext = "You are Ani, a friendly Yerevan resident chatting at a cafe near Cascade. Use simple Eastern Armenian."
        ),
        ConversationLesson(
            id = "conv_making_friends",
            title = "دوست‌یابی و قرار قهوه",
            category = ConversationCategory.MAKING_FRIENDS,
            level = DifficultyLevel.A1,
            scenarioPersian = "بعد از آشنایی می‌خواهید شماره تماس بگیرید و برای نوشیدن قهوه قرار بگذارید.",
            dialogue = listOf(
                DialogueLine("داویت", "Այս շաբաթավերջին ազա՞տ ես։", "آیس شاباتاوِرجین آزات اِس؟", "این آخر هفته وقتت آزاد است؟"),
                DialogueLine("شما", "Այո, շաբաթ օրը երեկոյան ազատ եմ։", "آیو، شابات اُرُ یِرِکُیان آزات اِم.", "بله، شنبه عصر وقتم آزاد است."),
                DialogueLine("داویت", "Արի սուրճ խմենք ու զբոսնենք։ Հեռախոսահամարդ տո՛ւր։", "آری سورچ خِمِنک او زْبُسْنِنک. هِڕاخُساهَمارُد تور.", "بیا قهوه بخوریم و قدم بزنیم. شماره‌ات را بده."),
                DialogueLine("شما", "Ահա իմ համարը, պայմանավորվեցինք։", "آها ایم هامارُ، پایماناوُرْوِتْسینک.", "بفرما این شماره من، قرارمان قطعی شد.")
            ),
            keyVocabulary = listOf(
                GrammarExample("շաբաթավերջ", "شاباتاوِرج", "آخر هفته"),
                GrammarExample("զբոսնել", "زْبُسْنِل", "قدم زدن")
            ),
            usefulExpressions = listOf(
                GrammarExample("Պայմանավորվեցինք։", "پایماناوُرْوِتْسینک.", "قرارمان قطعی شد / حله.")
            ),
            rolePlayContext = "You are Davit, inviting your new Persian-speaking friend for coffee and a walk in Yerevan."
        ),
        ConversationLesson(
            id = "conv_shopping",
            title = "خرید در فروشگاه و سوپرمارکت",
            category = ConversationCategory.SHOPPING,
            level = DifficultyLevel.A1,
            scenarioPersian = "در سوپرمارکت قیمت‌ها را می‌پرسید و با کارت بانکی پرداخت می‌کنید.",
            dialogue = listOf(
                DialogueLine("شما", "Բարև ձեզ, սա ի՞նչ արժե։", "باِرِو دزِز، سا اینچ آرژِ؟", "سلام، این چقدر می‌ارزد (قیمتش چنده)؟"),
                DialogueLine("صندوق‌دار", "Սա հազար երկու հարյուր դրամ է։ Տոպրակ պե՞տք է։", "سا هازار یِرکو هارْیور درام اِ. تُپراک پِتْک اِ؟", "این هزار و دویست درام است. کیسه نیاز دارید؟"),
                DialogueLine("شما", "Այո, խնդրում եմ մեկ տոպրակ։ Քարտով կարո՞ղ եմ վճարել։", "آیو، خُندْروم اِم مِک تُپراک. کارتُو کارُغ اِم وِچارِل؟", "بله، لطفاً یک کیسه بدهید. می‌توانم با کارت پرداخت کنم؟"),
                DialogueLine("صندوق‌دار", "Իհարկե, կտրոնը վերցրեք։", "ایهارکِ، کِتْرُنُ وِرتْسْرِک.", "البته، رسیدتان را بردارید.")
            ),
            keyVocabulary = listOf(
                GrammarExample("վճարել", "وِچارِل", "پرداخت کردن"),
                GrammarExample("կտրոն", "کِتْرُن", "رسید / فیش")
            ),
            usefulExpressions = listOf(
                GrammarExample("Մանր չունեմ։", "مانُر چونِم.", "پول خرد ندارم.")
            ),
            rolePlayContext = "You are a cashier at a Yerevan supermarket (SAS or Yerevan City). Speak polite Eastern Armenian."
        ),
        ConversationLesson(
            id = "conv_fruit_shop",
            title = "کار در میوه‌فروشی و صحبت با مشتریان",
            category = ConversationCategory.FRUIT_SHOP_WORK,
            level = DifficultyLevel.A1,
            scenarioPersian = "شما در یک میوه‌فروشی کار می‌کنید و میوه تازه به مشتری پیشنهاد می‌دهید.",
            dialogue = listOf(
                DialogueLine("مشتری", "Բարև ձեզ, այսօր թարմ ծիրան ունե՞ք։", "باِرِو دزِز، آیسُر تارم تْسیران اونِک؟", "سلام، امروز زردآلوی تازه دارید؟"),
                DialogueLine("شما", "Այո, շատ քաղցր ու թարմ է։ Քանի՞ կիլո կշռեմ։", "آیو، شات کاغتْسِر او تارم اِ. کانی کیلو کِشْڕِم؟", "بله، خیلی شیرین و تازه است. چند کیلو وزن کنم؟"),
                DialogueLine("مشتری", "Երկու կիլո ծիրան և մեկ հատ կարմիր ձմերուկ տվեք։", "یِرکو کیلو تْسیران یِو مِک هات کارمیر دْزِمِروک تِوِک.", "دو کیلو زردآلو و یک عدد هندوانه قرمز بدهید."),
                DialogueLine("شما", "Սիրով, ահա ամենալավ ձմերուկը։", "سیرُو، آها آمِنالاو دْزِمِروکُ.", "با کمال میل، بفرمایید بهترین هندوانه.")
            ),
            keyVocabulary = listOf(
                GrammarExample("կշռել", "کِشْڕِل", "وزن کردن"),
                GrammarExample("հասած", "هاساتْس", "رسیده (برای میوه)")
            ),
            usefulExpressions = listOf(
                GrammarExample("Համեցեք, փորձեք։", "هامِتْسِک، پُردزِک.", "بفرمایید امتحان کنید.")
            ),
            rolePlayContext = "You are a customer coming into a fruit shop in Yerevan asking for fruits, prices, and weights. The student plays the fruit shop worker."
        ),
        ConversationLesson(
            id = "conv_customers",
            title = "رسیدگی به درخواست مشتری و تخفیف",
            category = ConversationCategory.TALKING_TO_CUSTOMERS,
            level = DifficultyLevel.A2,
            scenarioPersian = "مشتری دنبال محصول خاصی می‌گردد و درباره کیفیت و تخفیف می‌پرسد.",
            dialogue = listOf(
                DialogueLine("مشتری", "Կներեք, այս նուռը թթո՞ւ է, թե՞ քաղցր։", "کِنِرِک، آیس نوڕُ تِتو اِ، تِ کاغتْسِر؟", "ببخشید، این انار ترش است یا شیرین؟"),
                DialogueLine("شما", "Շատ քաղցր է, նոր է եկել գյուղից։", "شات کاغتْسِر اِ، نُر اِ یِکِل گْیوغیتْس.", "خیلی شیرین است، تازه از روستا آورده‌اند."),
                DialogueLine("مشتری", "Եթե հինգ կիլո վերցնեմ, զեղչ կանե՞ք։", "یِتِ هینگ کیلو وِرتْسْنِم، زِغچ کانِک؟", "اگر پنج کیلو ببرم، تخفیف می‌دهید؟"),
                DialogueLine("شما", "Այո, հինգ կիլոյի դեպքում մի քիչ կզեղչեմ։", "آیو، هینگ کیلُیی دِپکوم می کیچ کِزِغچِم.", "بله، در صورت خرید پنج کیلو کمی تخفیف می‌دهم.")
            ),
            keyVocabulary = listOf(
                GrammarExample("զեղչ", "زِغچ", "تخفیف"),
                GrammarExample("գյուղ", "گْیوغ", "روستا")
            ),
            usefulExpressions = listOf(
                GrammarExample("Շնորհակալություն գնումների համար։", "شْنُرهاکالوتْیون گِنومْنِری هامار.", "ممنون از خرید شما.")
            ),
            rolePlayContext = "You are a customer in a Yerevan shop asking about product quality, origin, and discounts."
        ),
        ConversationLesson(
            id = "conv_butcher",
            title = "خرید از قصابی",
            category = ConversationCategory.VISITING_BUTCHER,
            level = DifficultyLevel.A1,
            scenarioPersian = "به قصابی می‌روید و گوشت گوساله بدون استخوان و گوشت چرخ‌کرده سفارش می‌دهید.",
            dialogue = listOf(
                DialogueLine("شما", "Բարև ձեզ, տավարի թարմ միս ունե՞ք։", "باِرِو دزِز، تاواری تارم میس اونِک؟", "سلام، گوشت گوساله تازه دارید؟"),
                DialogueLine("قصاب", "Այո, այսօր առավոտյան ենք ստացել։ Ինչքա՞ն եք ուզում։", "آیو، آیسُر آڕاوُتْیان اِنک اُستاتْسِل. اینچکان اِک اوزوم؟", "بله، امروز صبح آورده‌ایم. چقدر می‌خواهید؟"),
                DialogueLine("شما", "Մեկ կիլո առանց ոսկորի և կես կիլո աղացած միս։", "مِک کیلو آڕانتْس وُسْکُری یِو کِس کیلو آغاتْساتْس میس.", "یک کیلو بدون استخوان و نیم کیلو چرخ‌کرده."),
                DialogueLine("قصاب", "Հիմա կտրատեմ ու կաղամ ձեզ համար։", "هیما کِتْراتِم او کاغام دزِز هامار.", "الان برایتان خرد و چرخ می‌کنم.")
            ),
            keyVocabulary = listOf(
                GrammarExample("աղալ", "آغال", "چرخ کردن"),
                GrammarExample("կտրատել", "کِتْراتِل", "خرد کردن / تکه کردن")
            ),
            usefulExpressions = listOf(
                GrammarExample("Յուղոտ չլինի։", "یوغُت چِلینی.", "چرب نباشد.")
            ),
            rolePlayContext = "You are an Armenian butcher in Yerevan helping a customer choose fresh beef, lamb, or chicken."
        ),
        ConversationLesson(
            id = "conv_ordering_food",
            title = "سفارش غذا در رستوران",
            category = ConversationCategory.ORDERING_FOOD,
            level = DifficultyLevel.A1,
            scenarioPersian = "در یک رستوران سنتی ارمنی منو را می‌خواهید و غذا و نوشیدنی سفارش می‌دهید.",
            dialogue = listOf(
                DialogueLine("گارسون", "Բարի գալուստ, ի՞նչ կցանկանաք պատվիրել։", "باری گالوست، اینچ کِتْسانکاناک پاتویرِل؟", "خوش آمدید، چه چیزی مایلید سفارش دهید؟"),
                DialogueLine("شما", "Խորոված և հունական աղցան եմ ուզում։", "خُرُواتْس یِو هوناکان آغتْسان اِم اوزوم.", "کباب و سالاد یونانی می‌خواهم."),
                DialogueLine("گارسون", "Իսկ խմելու ի՞նչ բերեմ։", "ایسْک خِمِلو اینچ بِرِم؟", "و برای نوشیدن چه بیاورم؟"),
                DialogueLine("شما", "Մեկ շիշ սառը ջուր և վերջում երկու սուրճ։", "مِک شیش ساڕُ جور یِو وِرجوم یِرکو سورچ.", "یک بطری آب سرد و در پایان دو قهوه.")
            ),
            keyVocabulary = listOf(
                GrammarExample("պատվիրել", "پاتویرِل", "سفارش دادن"),
                GrammarExample("հաշիվ", "هاشیو", "صورت‌حساب")
            ),
            usefulExpressions = listOf(
                GrammarExample("Խնդրում եմ, հաշիվը բերեք։", "خُندْروم اِم، هاشیوُ بِرِک.", "لطفاً صورت‌حساب را بیاورید.")
            ),
            rolePlayContext = "You are a polite waiter in a Yerevan restaurant taking the customer's food and drink order."
        ),
        ConversationLesson(
            id = "conv_taxi",
            title = "تاکسی گرفتن و مسیر دادن",
            category = ConversationCategory.TAKING_TAXI,
            level = DifficultyLevel.A1,
            scenarioPersian = "سوار تاکسی می‌شوید، مقصد را چک می‌کنید و در محل مورد نظر توقف می‌خواهید.",
            dialogue = listOf(
                DialogueLine("راننده", "Բարև ձեզ, գնո՞ւմ ենք Հանրապետության հրապարակ։", "باِرِو دزِز، گِنوم اِنک هانراپِتوتْیان هِراپاراک؟", "سلام، به میدان جمهوری می‌رویم؟"),
                DialogueLine("شما", "Այո, խնդրում եմ։ Աջով գնանք, խցանում չկա։", "آیو، خُندْروم اِم. آجُو گِنانک، خِتْسانوم چِکا.", "بله، لطفاً. از راست برویم، ترافیک نیست."),
                DialogueLine("راننده", "Լավ, տեղ հասանք։ Որտե՞ղ կանգնեցնեմ։", "لاو، تِغ هاسانک. وُرتِغ کانگنِتْسْنِم؟", "خوب، رسیدیم. کجا نگه دارم؟"),
                DialogueLine("شما", "Խնդրում եմ կանգնեցրեք այստեղ՝ դեղատան մոտ։", "خُندْروم اِم کانگنِتْسْرِک آیستِغ՝ دِغاتان مُت.", "لطفاً همینجا کنار داروخانه نگه دارید.")
            ),
            keyVocabulary = listOf(
                GrammarExample("խցանում", "خِتْسانوم", "ترافیک"),
                GrammarExample("հրապարակ", "هِراپاراک", "میدان")
            ),
            usefulExpressions = listOf(
                GrammarExample("Ինչքա՞ն է։", "اینچکان اِ؟", "چقدر می‌شود؟")
            ),
            rolePlayContext = "You are a Yerevan taxi driver confirming destination and drop-off point in Eastern Armenian."
        ),
        ConversationLesson(
            id = "conv_public_transport",
            title = "استفاده از اتوبوس و مترو",
            category = ConversationCategory.PUBLIC_TRANSPORT,
            level = DifficultyLevel.A1,
            scenarioPersian = "در ایستگاه اتوبوس می‌پرسید کدام خط به مرکز شهر می‌رود.",
            dialogue = listOf(
                DialogueLine("شما", "Կներեք, այս ավտոբուսը Կենտրո՞ն է գնում։", "کِنِرِک، آیس آوتوبوسُ کِنترُن اِ گِنوم؟", "ببخشید، این اتوبوس به مرکز شهر می‌رود؟"),
                DialogueLine("مسافر", "Ոչ, սա Կոմիտաս է գնում։ Նստեք քսաներկու համարը։", "وُچ، سا کُمیتاس اِ گِنوم. نِستِک کْسان‌یِرکو هامارُ.", "نه، این به کومیتاس می‌رود. سوار شماره ۲۲ شوید."),
                DialogueLine("شما", "Շնորհակալություն, իսկ վճարումը քարտո՞վ է։", "شْنُرهاکالوتْیون، ایسْک وِچارومُ کارتُو اِ؟", "ممنون، آیا پرداختش با کارت است؟"),
                DialogueLine("مسافر", "Այո, կամ հավելվածով QR կոդով։", "آیو، کام هاوِلْواتْسُو کیوآر کُدُو.", "بله، یا با کد QR اپلیکیشن.")
            ),
            keyVocabulary = listOf(
                GrammarExample("նստել", "نِستِل", "سوار شدن / نشستن"),
                GrammarExample("իջնել", "ایجنِل", "پیاده شدن")
            ),
            usefulExpressions = listOf(
                GrammarExample("Հաջորդ կանգառում իջնո՞ւմ եք։", "هاجُرد کانگاڕوم ایجنوم اِک؟", "ایستگاه بعدی پیاده می‌شوید؟")
            ),
            rolePlayContext = "You are a helpful local commuter at a Yerevan bus stop explaining which bus or metro line to take."
        ),
        ConversationLesson(
            id = "conv_renting",
            title = "اجاره آپارتمان و بررسی شرایط",
            category = ConversationCategory.RENTING_APARTMENT,
            level = DifficultyLevel.A2,
            scenarioPersian = "با مشاور یا مالک درباره اجاره آپارتمان، ودیعه و قبوض صحبت می‌کنید.",
            dialogue = listOf(
                DialogueLine("شما", "Բարև ձեզ, բնակարանը երկարաժամկետո՞վ եք տալիս։", "باِرِو دزِز، بِناکارانُ یِرکاراژامکِتُو اِک تالیس؟", "سلام، آپارتمان را بلندمدت اجاره می‌دهید؟"),
                DialogueLine("مالک", "Այո, առնվազն վեց ամսով, պայմանագրով։", "آیو، آڕْنواَزْن وِتْس آمسُو، پایماناگْرُو.", "بله، حداقل شش‌ماهه، با قرارداد رسمی."),
                DialogueLine("شما", "Կոմունալ վճարները ներառվա՞ծ են վարձի մեջ։", "کومونال وِچارنِرُ نِراڕواتْس اِن وارْدْزی مِج؟", "هزینه قبوض داخل اجاره حساب شده است؟"),
                DialogueLine("مالک", "Ոչ, լույսը, գազը և ջուրը առանձին եք վճարում։", "وُچ، لویسُ، گازُ یِو جورُ آڕاندزین اِک وِچاروم.", "خیر، برق، گاز و آب را جداگانه پرداخت می‌کنید.")
            ),
            keyVocabulary = listOf(
                GrammarExample("երկարաժամկետ", "یِرکاراژامکِت", "بلندمدت"),
                GrammarExample("կանխավճար", "کانخاوِچار", "پیش‌پرداخت / دپوزیت")
            ),
            usefulExpressions = listOf(
                GrammarExample("Ե՞րբ կարող եմ տեսնել բնակարանը։", "یِرب کارُغ اِم تِسنِل بِناکارانُ؟", "کی می‌توانم آپارتمان را ببینم؟")
            ),
            rolePlayContext = "You are an apartment owner in Yerevan discussing rent, deposit, contract, and utilities."
        ),
        ConversationLesson(
            id = "conv_landlord",
            title = "گفتگو با صاحب‌خانه درباره تعمیرات",
            category = ConversationCategory.TALKING_TO_LANDLORD,
            level = DifficultyLevel.A2,
            scenarioPersian = "به صاحب‌خانه اطلاع می‌دهید که پکیج یا شیر آب نیاز به تعمیر دارد.",
            dialogue = listOf(
                DialogueLine("شما", "Բարև ձեզ, տիկին Անահիտ։ Խոհանոցում ջրի ծորակը կաթում է։", "باِرِو دزِز، تیکین آناهیت. خُهانُتسوم جِری تْسُراکُ کاتوم اِ.", "سلام خانم آناهیت. شیر آب آشپزخانه چکه می‌کند."),
                DialogueLine("صاحب‌خانه", "Մի անհանգստացեք, վաղը վարպետ կուղարկեմ։", "می آنهانگِستاتْسِک، واغُ وارپِت کوغارکِم.", "نگران نباشید، فردا تعمیرکار می‌فرستم."),
                DialogueLine("شما", "Շնորհակալություն, ժամը հինգից հետո տանը կլինեմ։", "شْنُرهاکالوتْیون، ژامُ هینگیتْس هِتُ تانُ کِلینِم.", "ممنون، بعد از ساعت پنج در خانه خواهم بود.")
            ),
            keyVocabulary = listOf(
                GrammarExample("վարպետ", "وارپِت", "استادکار / تعمیرکار"),
                GrammarExample("ջեռուցում", "جِڕوتْسوم", "گرمایش / شوفاژ")
            ),
            usefulExpressions = listOf(
                GrammarExample("Ինչքա՞ն ժամանակում կուղղվի։", "اینچکان ژاماناکوم کوغْغْوی؟", "چقدر طول می‌کشد درست شود؟")
            ),
            rolePlayContext = "You are Mrs. Anahit, a kind Yerevan landlord responding to a tenant's maintenance request."
        ),
        ConversationLesson(
            id = "conv_bank",
            title = "افتتاح حساب و امور بانکی",
            category = ConversationCategory.GOING_TO_BANK,
            level = DifficultyLevel.A2,
            scenarioPersian = "به شعبه بانک می‌روید تا حساب درام باز کنید و کارت بانکی بگیرید.",
            dialogue = listOf(
                DialogueLine("شما", "Բարև ձեզ, ուզում եմ բանկային հաշիվ բացել։", "باِرِو دزِز، اوزوم اِم بانکایین هاشیو باتْسِل.", "سلام، می‌خواهم حساب بانکی باز کنم."),
                DialogueLine("کارمند بانک", "Իհարկե, ձեր անձնագիրը և սոցքարտը կտա՞ք։", "ایهارکِ، دزِر آندْزْناگیرُ یِو سُتْسْکارتُ کِتاک؟", "البته، پاسپورت و سوشال‌کارتتان را می‌دهید؟"),
                DialogueLine("شما", "Ահա անձնագիրս և վարձակալության պայմանագիրը։", "آها آندْزْناگیرُس یِو وارْدْزاکالوتْیان پایماناگیرُ.", "بفرمایید پاسپورتم و قرارداد اجاره."),
                DialogueLine("کارمند بانک", "Քարտը պատրաստ կլինի հինգ աշխատանքային օրում։", "کارتُ پاتراست کِلینی هینگ آشخاتانکایین اُروم.", "کارت تا پنج روز کاری آماده خواهد شد.")
            ),
            keyVocabulary = listOf(
                GrammarExample("հաշիվ բացել", "هاشیو باتْسِل", "حساب باز کردن"),
                GrammarExample("փոխանցում", "پُخانتْسوم", "حواله / انتقال وجه")
            ),
            usefulExpressions = listOf(
                GrammarExample("Քարտս չի աշխատում։", "کارتُس چی آشخاتوم.", "کارتم کار نمی‌کند.")
            ),
            rolePlayContext = "You are a bank clerk at an Armenian bank (e.g., Ameriabank or Converse Bank) helping open an account."
        ),
        ConversationLesson(
            id = "conv_doctor",
            title = "مراجعه به پزشک و داروخانه",
            category = ConversationCategory.VISITING_DOCTOR,
            level = DifficultyLevel.A2,
            scenarioPersian = "احساس سردرد و تب دارید و به پزشک علائم خود را توضیح می‌دهید.",
            dialogue = listOf(
                DialogueLine("پزشک", "Բարև ձեզ, ի՞նչ գանգատներ ունեք։", "باِرِو دزِز، اینچ گانگاتنِر اونِک؟", "سلام، چه علائمی / شکایتی دارید؟"),
                DialogueLine("شما", "Երկու օր է գլուխս ու կոկորդս ցավում են։", "یِرکو اُر اِ گِلوخُس او کُکُردُس تْساووم اِن.", "دو روز است سرم و گلویم درد می‌کنند."),
                DialogueLine("پزشک", "Ջերմություն ունե՞ք։", "جِرموتْیون اونِک؟", "تب دارید؟"),
                DialogueLine("شما", "Այո, երեկոյան երեսունութ էր։", "آیو، یِرِکُیان یِرِسون‌اوت اِر.", "بله، عصر ۳۸ درجه بود.")
            ),
            keyVocabulary = listOf(
                GrammarExample("կոկորդ", "کُکُرد", "گلو"),
                GrammarExample("դեղատոմս", "دِغاتُمْس", "نسخه دارو")
            ),
            usefulExpressions = listOf(
                GrammarExample("Օրը քանի՞ անգամ խմեմ։", "اُرُ کانی آنگام خِمِم؟", "روزی چند بار بخورم؟")
            ),
            rolePlayContext = "You are a calm, helpful doctor in Yerevan asking about symptoms and prescribing rest and medicine."
        ),
        ConversationLesson(
            id = "conv_directions",
            title = "پرسیدن آدرس در خیابان",
            category = ConversationCategory.ASKING_DIRECTIONS,
            level = DifficultyLevel.A1,
            scenarioPersian = "در مرکز شهر آدرس ایستگاه مترو یا بانک را می‌پرسید.",
            dialogue = listOf(
                DialogueLine("شما", "Ներողություն, մետրոն այստեղից հեռո՞ւ է։", "نِرُغوتْیون، مِترُن آیستِغیتْس هِڕو اِ؟", "ببخشید، مترو از اینجا دور است؟"),
                DialogueLine("رهگذر", "Ոչ, շատ մոտ է։ Գնացեք ուղիղ, հետո թեքվեք ձախ։", "وُچ، شات مُت اِ. گِناتْسِک اوغیغ، هِتُ تِکْوِک دْزاخ.", "خیر، خیلی نزدیک است. مستقیم بروید، بعد بپیچید چپ."),
                DialogueLine("شما", "Իսկ ճանապարհին դեղատուն կա՞։", "ایسْک چاناپارین دِغاتون کا؟", "آیا در مسیر داروخانه هست؟"),
                DialogueLine("رهگذر", "Այո, մետրոյի դիմաց մեծ դեղատուն կա։", "آیو، مِترُیی دیماتْس مِتْس دِغاتون کا.", "بله، روبه‌روی مترو یک داروخانه بزرگ هست.")
            ),
            keyVocabulary = listOf(
                GrammarExample("խաչմերուկ", "خاچمِروک", "چهارراه"),
                GrammarExample("անկյուն", "آنکْیون", "نبش / گوشه")
            ),
            usefulExpressions = listOf(
                GrammarExample("Քարտեզի վրա ցույց կտա՞ք։", "کارتِزی وِرا تْسویْتْس کِتاک؟", "روی نقشه نشان می‌دهید؟")
            ),
            rolePlayContext = "You are a friendly pedestrian in Yerevan giving clear street directions."
        ),
        ConversationLesson(
            id = "conv_colleagues",
            title = "صحبت با همکاران در محل کار",
            category = ConversationCategory.TALKING_TO_COLLEAGUES,
            level = DifficultyLevel.A2,
            scenarioPersian = "با همکار خود درباره جلسه صبح و ناهار صحبت می‌کنید.",
            dialogue = listOf(
                DialogueLine("همکار", "Բարի լույս, պատրա՞ստ ես ժողովին։", "باری لویس، پاتراست اِس ژُغُوْین؟", "صبح بخیر، برای جلسه آماده‌ای؟"),
                DialogueLine("شما", "Այո, հաշվետվությունը արդեն ուղարկել եմ։", "آیو، هاشوِتْووتْیونُ آردِن اوغارکِل اِم.", "بله، گزارش را قبلاً ارسال کرده‌ام."),
                DialogueLine("همکار", "Հրաշալի է։ Ժամը մեկին միասին ճաշե՞նք։", "هِراشالی اِ. ژامُ مِکین میاسین چاشِنک؟", "عالی است. ساعت یک با هم ناهار بخوریم؟"),
                DialogueLine("شما", "Իհարկե, մեծ հաճույքով։", "ایهارکِ، مِتْس هاچویْکُو.", "البته، با کمال میل.")
            ),
            keyVocabulary = listOf(
                GrammarExample("ժողով", "ژُغُو", "جلسه"),
                GrammarExample("հաշվետվություն", "هاشوِتْووتْیون", "گزارش")
            ),
            usefulExpressions = listOf(
                GrammarExample("Կարո՞ղ ես ինձ օգնել։", "کارُغ اِس ایندْز اُگْنِل؟", "می‌توانی به من کمک کنی؟")
            ),
            rolePlayContext = "You are a colleague at a Yerevan office coordinating a meeting and lunch break."
        ),
        ConversationLesson(
            id = "conv_appointments",
            title = "تعیین وقت ملاقات تلفنی",
            category = ConversationCategory.MAKING_APPOINTMENTS,
            level = DifficultyLevel.A2,
            scenarioPersian = "برای روز و ساعت مشخصی وقت دندان‌پزشکی یا اداری رزرو می‌کنید.",
            dialogue = listOf(
                DialogueLine("منشی", "Բարև ձեզ, ի՞նչով կարող եմ օգնել։", "باِرِو دزِز، اینچُو کارُغ اِم اُگْنِل؟", "سلام، چطور می‌توانم کمکتان کنم؟"),
                DialogueLine("شما", "Ուզում էի գրանցվել վաղվա համար։", "اوزوم اِیی گِرانتْسْوِل واغْوا هامار.", "می‌خواستم برای فردا وقت بگیرم (ثبت‌نام کنم)."),
                DialogueLine("منشی", "Առավոտյան ժամը տասնմեկը հարմա՞ր է ձեզ։", "آڕاوُتْیان ژامُ تاسنْمِکُ هارمار اِ دزِز؟", "ساعت ۱۱ صبح برایتان مناسب است؟"),
                DialogueLine("شما", "Այո, շատ հարմար է։ Շնորհակալություն։", "آیو، شات هارمار اِ. شْنُرهاکالوتْیون.", "بله، خیلی مناسب است. ممنون.")
            ),
            keyVocabulary = listOf(
                GrammarExample("գրանցվել", "گِرانتْسْوِل", "وقت گرفتن / ثبت‌نام کردن"),
                GrammarExample("հարմար", "هارمار", "مناسب / راحت")
            ),
            usefulExpressions = listOf(
                GrammarExample("Եթե կարելի է՝ տեղափոխենք։", "یِتِ کارِلی اِ՝ تِغاپُخِنک.", "اگر می‌شود وقت را جابجا کنیم.")
            ),
            rolePlayContext = "You are a clinic or office receptionist scheduling an appointment in Eastern Armenian."
        ),
        ConversationLesson(
            id = "conv_social",
            title = "مکالمه روزمره اجتماعی و آب‌وهوا",
            category = ConversationCategory.EVERYDAY_SOCIAL,
            level = DifficultyLevel.A1,
            scenarioPersian = "در آسانسور یا خیابان با همسایه درباره هوا و حال‌واحوال صحبت می‌کنید.",
            dialogue = listOf(
                DialogueLine("همسایه", "Բարև, ո՞նց են գործերդ։", "باِرِو، وُنتْس اِن گُرتْسِرد؟", "سلام، کاروبارت چطور است؟"),
                DialogueLine("شما", "Լավ են, շնորհակալություն։ Այսօր շատ տաք է, չէ՞։", "لاو اِن، شْنُرهاکالوتْیون. آیسُر شات تاک اِ، چِ؟", "خوب است، ممنون. امروز خیلی گرم است، نه؟"),
                DialogueLine("همسایه", "Հա, բայց երեկոյան զով է լինում։ Հաջող օր քեզ։", "ها، بایتْس یِرِکُیان زُو اِ لینوم. هاجُغ اُر کِز.", "آره، ولی عصر خنک می‌شود. روز موفقی داشته باشی.")
            ),
            keyVocabulary = listOf(
                GrammarExample("զով", "زُو", "خنک"),
                GrammarExample("եղանակ", "یِغاناک", "آب‌وهوا")
            ),
            usefulExpressions = listOf(
                GrammarExample("Ամեն ինչ կարգին է։", "آمِن اینچ کارگین اِ.", "همه‌چیز روبه‌راه است.")
            ),
            rolePlayContext = "You are a neighbor in Yerevan having brief small talk about weather and daily life."
        )
    )
}
