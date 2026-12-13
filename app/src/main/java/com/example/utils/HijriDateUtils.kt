package com.example.utils

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import java.util.Date
import java.util.Locale

object HijriDateUtils {

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val dailyFaithPhrases = listOf(
        "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾ — اجعل لسانك رطباً بذكر الله.",
        "﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾ — شرف عظيم أن يذكرك الله.",
        "قال ﷺ: «أحب الأعمال إلى الله أدومها وإن قلّ» — داوم على وردك اليومي.",
        "قال ﷺ: «طوبى لمن وجد في صحيفته استغفاراً كثيراً» — أكثر من الاستغفار.",
        "قال ﷺ: «مثل الذي يذكر ربه والذي لا يذكر ربه مثل الحي والميت».",
        "﴿وَالذَّاكِرِينَ اللَّهَ كَثِيرًا وَالذَّاكِرَاتِ أَعَدَّ اللَّهُ لَهُم مَّغْفِرَةً وَأَجْرًا عَظِيمًا﴾.",
        "قال ﷺ: «لأن أقول سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر، أحب إلي مما طلعت عليه الشمس».",
        "﴿فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا﴾ — الاستغفار مفتاح الفرج والبركة.",
        "قال ﷺ: «سبق المفردون» قالوا: وما المفردون يا رسول الله؟ قال: «الذاكرون الله كثيراً والذاكرات».",
        "كل تسبيحة تغرس لك بها نخلة في الجنة — اغتنم دقائق يومك في الذكر."
    )

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(cal.time)
    }

    fun shortArabicDayLabel(dateKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateKey) ?: return dateKey
            val out = SimpleDateFormat("EEE", ULocale("ar"))
            out.format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun getGregorianDateAr(): String {
        val formatter = SimpleDateFormat("EEEE، d MMMM yyyy", ULocale("ar"))
        return formatter.format(Date())
    }

    fun getHijriDateAr(): String {
        val islamic = IslamicCalendar(ULocale("ar"))
        val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIdx = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val year = islamic.get(IslamicCalendar.YEAR)
        return "$day ${hijriMonths[monthIdx]} $year هـ"
    }

    fun getGreetingAr(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 4..11 -> "صباح الخير والبركة"
            hour in 12..16 -> "طاب يومك بذكر الله"
            hour in 17..20 -> "مساء السكينة والطمأنينة"
            else -> "طابت ليلتك بذكر الله"
        }
    }

    fun getDailyFaithPhrase(): String {
        val cal = Calendar.getInstance()
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return dailyFaithPhrases[dayOfYear % dailyFaithPhrases.size]
    }
}
