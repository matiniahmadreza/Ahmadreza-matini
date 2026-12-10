package com.example.data.curriculum

import com.example.data.DifficultyLevel
import com.example.data.ExploreResource

object ExploreCurriculum {
    val preloadedResources: List<ExploreResource> = listOf(
        ExploreResource(
            id = "res_haylingua",
            title = "Haylingua — مسیر گام‌به‌گام ارمنی شرقی و پادکست‌های A1",
            creator = "Haylingua",
            level = DifficultyLevel.A1.name,
            contentType = "پادکست و تمرین تعاملی",
            persianDescription = "پلتفرم تخصصی ارمنی شرقی با آموزش الفبا، لغات روزمره و داستان‌های صوتی کوتاه در سطح مبتدی با گویش استاندارد ایروان.",
            duration = "۵ تا ۱۰ دقیقه",
            url = "https://haylingua.am",
            topics = listOf("الفبا", "مکالمه روزمره", "شنیداری مبتدی")
        ),
        ExploreResource(
            id = "res_talkinarmenian",
            title = "Talk In Armenian — درس‌های صوتی مکالمه‌محور",
            creator = "Talk In Armenian",
            level = DifficultyLevel.A1.name,
            contentType = "پادکست آموزشی",
            persianDescription = "مجموعه درس‌های صوتی و تصویری برای ارمنی شرقی با تمرکز بر تلفظ واقعی بومی و جملات کاربردی زندگی در ارمنستان.",
            duration = "۱۰ تا ۱۵ دقیقه",
            url = "https://talkinarmenian.com",
            topics = listOf("مکالمه", "تلفظ بومی", "خرید و شهر")
        ),
        ExploreResource(
            id = "res_avc_agbu",
            title = "AGBU Armenian Virtual College — دوره چندرسانه‌ای",
            creator = "AGBU AVC",
            level = DifficultyLevel.A1.name,
            contentType = "وب‌سایت آموزشی و ویدئو",
            persianDescription = "دوره‌های ساختاریافته دانشگاه مجازی ارمنی برای یادگیری اصولی الفبا، گرامر و واژگان ارمنی شرقی در سطوح A1 تا B1.",
            duration = "ماژول‌های ۳۰ دقیقه‌ای",
            url = "https://www.avc-agbu.org",
            topics = listOf("گرامر پایه", "خواندن و نوشتن", "ساختار جمله")
        ),
        ExploreResource(
            id = "res_ayolingo",
            title = "AYOlingo — آموزش سریع واژگان و عبارات کاربردی",
            creator = "Armenian Volunteer Corps",
            level = DifficultyLevel.A1.name,
            contentType = "اپلیکیشن و منبع واژگان",
            persianDescription = "طراحی‌شده برای داوطلبان و ساکنان جدید ارمنستان؛ تمرکز بر لغات ضروری خرید، حمل‌ونقل و معاشرت روزمره به گویش شرقی.",
            duration = "۵ تا ۱۰ دقیقه",
            url = "https://ayolingo.org",
            topics = listOf("واژگان ضروری", "حمل‌ونقل", "مکالمه سریع")
        ),
        ExploreResource(
            id = "res_anahit_centre",
            title = "Anahit Eastern Armenian Centre — گرامر و تمرین",
            creator = "Anahit Centre",
            level = DifficultyLevel.A2.name,
            contentType = "وب‌سایت گرامر",
            persianDescription = "منبع تخصصی آموزش ارمنی شرقی با تمرین‌های ساختاریافته برای حالت‌های اسمی، صرف فعل‌ها و جمله‌سازی روزمره.",
            duration = "۱۵ تا ۲۵ دقیقه",
            url = "https://armenian-language.org",
            topics = listOf("حالت‌های اسمی", "زمان فعل‌ها", "جمله‌سازی")
        ),
        ExploreResource(
            id = "res_hakobyan_textbook",
            title = "Eastern Armenian: A Comprehensive Language Course",
            creator = "Mary Hakobyan",
            level = DifficultyLevel.A2.name,
            contentType = "کتاب و فایل صوتی",
            persianDescription = "یکی از معتبرترین منابع نظام‌مند ارمنی شرقی با فایل‌های صوتی همراه، تمرین‌های کاربردی و توضیح دقیق گرامر معاصر.",
            duration = "درس‌های ۲۰ دقیقه‌ای",
            url = "https://easternarmeniantextbook.com",
            topics = listOf("گرامر جامع", "شنیداری", "مکالمه")
        ),
        ExploreResource(
            id = "res_nayiri",
            title = "Nayiri — فرهنگ لغت و ریشه‌یابی ارمنی",
            creator = "Nayiri.com",
            level = DifficultyLevel.A2.name,
            contentType = "فرهنگ لغت آنلاین",
            persianDescription = "مجموعه‌ای از فرهنگ‌های معتبر ارمنی برای بررسی املا، مترادف‌ها و کاربرد دقیق واژگان در متون استاندارد.",
            duration = "مرجع آنلاین",
            url = "https://www.nayiri.com",
            topics = listOf("واژگان", "املا", "فرهنگ لغت")
        ),
        ExploreResource(
            id = "res_azatutyun",
            title = "Azatutyun Radiokayan — خبرها و گزارش‌های ویدئویی",
            creator = "RFE/RL Armenia",
            level = DifficultyLevel.B1.name,
            contentType = "خبر، ویدئو و پادکست",
            persianDescription = "گزارش‌های کوتاه خبری و اجتماعی درباره زندگی در ایروان و ارمنستان همراه با متن خبر؛ عالی برای تقویت شنیداری B1 و B2.",
            duration = "۳ تا ۱۰ دقیقه",
            url = "https://www.azatutyun.am",
            topics = listOf("اخبار ارمنستان", "شنیداری متوسط", "جامعه و کار")
        ),
        ExploreResource(
            id = "res_1lurer",
            title = "1Lurer (Public TV of Armenia) — بخش‌های خبری کوتاه",
            creator = "AMPTV Armenia",
            level = DifficultyLevel.B2.name,
            contentType = "ویدئو و گزارش خبری",
            persianDescription = "اخبار رسمی تلویزیون عمومی ارمنستان با تلفظ معیار و دقیق ارمنی شرقی برای آشنایی با زبان رسانه‌ای و رسمی.",
            duration = "۵ تا ۱۵ دقیقه",
            url = "https://www.1lurer.am",
            topics = listOf("زبان رسمی", "اخبار", "شنیداری پیشرفته")
        )
    )
}
