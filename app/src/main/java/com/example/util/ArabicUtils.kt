package com.example.util

import android.os.Build
import com.example.data.model.PrayerTimeItem
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object ArabicUtils {

    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED\\u0640]")
    private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val HIJRI_MONTHS = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun toArabicDigits(value: Int): String = toArabicDigits(value.toString())

    fun toArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(ARABIC_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Normalizes Arabic text for accurate text and voice search:
     * strips tashkeel/diacritics, tatweel, and normalizes alef/ya/ta marbuta variants.
     */
    fun normalizeForSearch(input: String): String {
        var result = DIACRITICS_REGEX.replace(input, "")
        result = result
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace('ة', 'ه')
            .replace(Regex("\\s+"), " ")
            .trim()
        return result
    }

    data class HijriCountryProfile(
        val countryNameArabic: String,
        val countryCode: String,
        val timeZoneId: String,
        val useUmmAlQura: Boolean
    )

    data class HijriDateDetails(
        val formattedDate: String,
        val day: Int,
        val monthIndex: Int,
        val year: Int,
        val epochDay: Long,
        val profile: HijriCountryProfile
    )

    private val UMM_AL_QURA_COUNTRIES = setOf(
        "SA", "AE", "QA", "KW", "BH", "OM", "JO", "PS", "YE", "IQ", "SY", "LB"
    )

    private val CITY_COUNTRY_TO_PROFILE = mapOf(
        "مصر" to HijriCountryProfile("مصر", "EG", "Africa/Cairo", useUmmAlQura = false),
        "السعودية" to HijriCountryProfile("السعودية", "SA", "Asia/Riyadh", useUmmAlQura = true),
        "الإمارات" to HijriCountryProfile("الإمارات", "AE", "Asia/Dubai", useUmmAlQura = true),
        "فلسطين" to HijriCountryProfile("فلسطين", "PS", "Asia/Hebron", useUmmAlQura = true),
        "الأردن" to HijriCountryProfile("الأردن", "JO", "Asia/Amman", useUmmAlQura = true),
        "المغرب" to HijriCountryProfile("المغرب", "MA", "Africa/Casablanca", useUmmAlQura = false),
        "الجزائر" to HijriCountryProfile("الجزائر", "DZ", "Africa/Algiers", useUmmAlQura = false),
        "تونس" to HijriCountryProfile("تونس", "TN", "Africa/Tunis", useUmmAlQura = false),
        "الكويت" to HijriCountryProfile("الكويت", "KW", "Asia/Kuwait", useUmmAlQura = true),
        "قطر" to HijriCountryProfile("قطر", "QA", "Asia/Qatar", useUmmAlQura = true),
        "البحرين" to HijriCountryProfile("البحرين", "BH", "Asia/Bahrain", useUmmAlQura = true),
        "عمان" to HijriCountryProfile("عمان", "OM", "Asia/Muscat", useUmmAlQura = true),
        "اليمن" to HijriCountryProfile("اليمن", "YE", "Asia/Aden", useUmmAlQura = true),
        "العراق" to HijriCountryProfile("العراق", "IQ", "Asia/Baghdad", useUmmAlQura = true),
        "ليبيا" to HijriCountryProfile("ليبيا", "LY", "Africa/Tripoli", useUmmAlQura = false),
        "السودان" to HijriCountryProfile("السودان", "SD", "Africa/Khartoum", useUmmAlQura = false)
    )

    private val TIMEZONE_TO_COUNTRY_CODE = mapOf(
        "Africa/Cairo" to "EG",
        "Asia/Riyadh" to "SA",
        "Asia/Dubai" to "AE",
        "Asia/Qatar" to "QA",
        "Asia/Kuwait" to "KW",
        "Asia/Bahrain" to "BH",
        "Asia/Muscat" to "OM",
        "Asia/Amman" to "JO",
        "Asia/Jerusalem" to "PS",
        "Asia/Hebron" to "PS",
        "Asia/Gaza" to "PS",
        "Asia/Aden" to "YE",
        "Asia/Baghdad" to "IQ",
        "Asia/Damascus" to "SY",
        "Asia/Beirut" to "LB",
        "Africa/Casablanca" to "MA",
        "Africa/Algiers" to "DZ",
        "Africa/Tunis" to "TN",
        "Africa/Tripoli" to "LY",
        "Africa/Khartoum" to "SD",
        "Europe/Istanbul" to "TR",
        "Asia/Karachi" to "PK",
        "Asia/Jakarta" to "ID",
        "Asia/Kuala_Lumpur" to "MY",
        "Europe/London" to "GB"
    )

    private val COUNTRY_CODE_TO_ARABIC = mapOf(
        "EG" to "مصر",
        "SA" to "السعودية",
        "AE" to "الإمارات",
        "QA" to "قطر",
        "KW" to "الكويت",
        "BH" to "البحرين",
        "OM" to "عمان",
        "JO" to "الأردن",
        "PS" to "فلسطين",
        "YE" to "اليمن",
        "IQ" to "العراق",
        "SY" to "سوريا",
        "LB" to "لبنان",
        "MA" to "المغرب",
        "DZ" to "الجزائر",
        "TN" to "تونس",
        "LY" to "ليبيا",
        "SD" to "السودان",
        "TR" to "تركيا",
        "PK" to "باكستان",
        "ID" to "إندونيسيا",
        "MY" to "ماليزيا",
        "GB" to "بريطانيا",
        "US" to "الولايات المتحدة"
    )

    private val DAILY_FOOTER_DUAS: List<String> = listOf(
        "اللهم إنك عفو كريم، تحب العفو، فاعف عنا",
        "ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة",
        "اللهم إني أسألك الهدى والتقى والعفاف والغنى",
        "يا مقلب القلوب، ثبت قلبي على دينك",
        "اللهم أعني على ذكرك وشكرك وحسن عبادتك",
        "ربنا لا تزغ قلوبنا بعد إذ هديتنا",
        "اللهم إني أسألك علمًا نافعًا ورزقًا طيبًا",
        "رب اشرح لي صدري ويسر لي أمري",
        "اللهم اغفر لي ولوالدي وللمؤمنين أجمعين",
        "حسبي الله لا إله إلا هو عليه توكلت",
        "اللهم اكفني بحلالك عن حرامك وأغنني بفضلك",
        "اللهم إني أسألك العفو والعافية في الدنيا والآخرة",
        "رب هب لي من لدنك ذرية طيبة",
        "اللهم اجعل القرآن ربيع قلبي ونور صدري",
        "لا إله إلا أنت سبحانك إني كنت من الظالمين",
        "اللهم أصلح لي شأني كله ولا تكلني لنفسي",
        "رب اغفر وارحم وأنت خير الراحمين",
        "اللهم ارزقنا حسن الخاتمة والقبول",
        "رب زدني علمًا وارزقني فهمًا وتقوى",
        "اللهم إنا نعوذ بك من الهم والحزن",
        "اللهم ارزقنا حبك وحب من يحبك",
        "ربنا هب لنا من أزواجنا وذرياتنا قرة أعين",
        "اللهم بارك لنا في أرزاقنا وأوقاتنا وأهلنا",
        "يا حي يا قيوم برحمتك أستغيث",
        "اللهم ألف بين قلوبنا وأصلح ذات بيننا",
        "ربنا تقبل منا إنك أنت السميع العليم",
        "اللهم اهدنا فيمن هديت وعافنا فيمن عافيت",
        "اللهم اجعل خير أعمارنا خواتيمها",
        "ربنا اغفر لنا ذنوبنا وثبت أقدامنا",
        "اللهم إني أسألك الجنة وأعوذ بك من النار"
    )

    fun resolveHijriCountryProfile(selectedCountryName: String? = null): HijriCountryProfile {
        if (!selectedCountryName.isNullOrBlank()) {
            CITY_COUNTRY_TO_PROFILE[selectedCountryName.trim()]?.let { return it }
        }
        val deviceTz = TimeZone.getDefault()
        val tzId = deviceTz.id
        val tzCountry = TIMEZONE_TO_COUNTRY_CODE[tzId]
        val localeCountry = Locale.getDefault().country.uppercase(Locale.US).ifBlank { null }
        val code = tzCountry ?: localeCountry ?: "EG"
        val displayCountry = COUNTRY_CODE_TO_ARABIC[code]
            ?: runCatching { Locale("", code).getDisplayCountry(Locale("ar")) }.getOrNull().orEmpty()
        return HijriCountryProfile(
            countryNameArabic = displayCountry.ifBlank { "التوقيت المحلي" },
            countryCode = code,
            timeZoneId = tzId,
            useUmmAlQura = code in UMM_AL_QURA_COUNTRIES
        )
    }

    fun getCurrentHijriDateDetails(
        dayOffset: Int = 0,
        selectedCountryName: String? = null,
        nowMs: Long = System.currentTimeMillis()
    ): HijriDateDetails {
        val profile = resolveHijriCountryProfile(selectedCountryName)
        val tz = TimeZone.getTimeZone(profile.timeZoneId)
        val safeOffset = dayOffset.coerceIn(-2, 2)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            if (safeOffset != 0) add(Calendar.DAY_OF_MONTH, safeOffset)
        }
        val localMidnightMs = cal.timeInMillis + tz.getOffset(cal.timeInMillis)
        val epochDay = Math.floorDiv(localMidnightMs, 86_400_000L)

        val (day, monthIndex, year) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val icuTz = android.icu.util.TimeZone.getTimeZone(profile.timeZoneId)
            val hijri = android.icu.util.IslamicCalendar(icuTz).apply {
                calculationType = if (profile.useUmmAlQura) {
                    android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                } else {
                    android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_CIVIL
                }
                timeInMillis = cal.timeInMillis
            }
            Triple(
                hijri.get(android.icu.util.IslamicCalendar.DAY_OF_MONTH),
                hijri.get(android.icu.util.IslamicCalendar.MONTH),
                hijri.get(android.icu.util.IslamicCalendar.YEAR)
            )
        } else {
            gregorianToHijri(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }
        val monthName = HIJRI_MONTHS.getOrElse(monthIndex.coerceIn(0, 11)) { "رجب" }
        val formatted = "${toArabicDigits(day)} $monthName ${toArabicDigits(year)} هـ"
        return HijriDateDetails(
            formattedDate = formatted,
            day = day,
            monthIndex = monthIndex.coerceIn(0, 11),
            year = year,
            epochDay = epochDay,
            profile = profile
        )
    }

    fun getCurrentHijriDateArabic(
        dayOffset: Int = 0,
        selectedCountryName: String? = null,
        nowMs: Long = System.currentTimeMillis()
    ): String = getCurrentHijriDateDetails(dayOffset, selectedCountryName, nowMs).formattedDate

    /**
     * Returns a short authentic daily dua that rotates every day based on the
     * geographic country's current date and Hijri calendar.
     */
    fun getDailyFooterDua(details: HijriDateDetails): String {
        // Highlight the Laylat al-Qadr dua during the last 10 days of Ramadan
        if (details.monthIndex == 8 && details.day in 21..30) {
            return DAILY_FOOTER_DUAS.first()
        }
        val idx = ((details.epochDay % DAILY_FOOTER_DUAS.size) + DAILY_FOOTER_DUAS.size) % DAILY_FOOTER_DUAS.size
        return DAILY_FOOTER_DUAS[idx.toInt()]
    }

    /**
     * Returns milliseconds remaining until the next local midnight in the resolved country's timezone.
     */
    fun millisUntilNextDayInCountry(
        selectedCountryName: String? = null,
        nowMs: Long = System.currentTimeMillis()
    ): Long {
        val profile = resolveHijriCountryProfile(selectedCountryName)
        val tz = TimeZone.getTimeZone(profile.timeZoneId)
        val nextMidnight = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 5)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - nowMs).coerceIn(30_000L, 86_405_000L)
    }

    fun formatHijriOffsetLabel(dayOffset: Int): String = when (dayOffset.coerceIn(-2, 2)) {
        0 -> "بدون تعديل"
        1 -> "+١ يوم"
        2 -> "+٢ يوم"
        -1 -> "-١ يوم"
        else -> "-٢ يوم"
    }

    fun formatRelativeTimeArabic(timestampMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (timestampMs <= 0L) return "منذ لحظات"
        val diffMinutes = ((nowMs - timestampMs).coerceAtLeast(0L) / 60_000L).toInt()
        return when {
            diffMinutes < 1 -> "الآن"
            diffMinutes == 1 -> "منذ دقيقة"
            diffMinutes == 2 -> "منذ دقيقتين"
            diffMinutes in 3..10 -> "منذ ${toArabicDigits(diffMinutes)} دقائق"
            diffMinutes in 11..59 -> "منذ ${toArabicDigits(diffMinutes)} دقيقة"
            else -> {
                val diffHours = diffMinutes / 60
                when {
                    diffHours == 1 -> "منذ ساعة"
                    diffHours == 2 -> "منذ ساعتين"
                    diffHours in 3..10 -> "منذ ${toArabicDigits(diffHours)} ساعات"
                    diffHours in 11..23 -> "منذ ${toArabicDigits(diffHours)} ساعة"
                    else -> {
                        val diffDays = diffHours / 24
                        when {
                            diffDays == 1 -> "منذ يوم"
                            diffDays == 2 -> "منذ يومين"
                            diffDays in 3..10 -> "منذ ${toArabicDigits(diffDays)} أيام"
                            else -> "منذ ${toArabicDigits(diffDays)} يومًا"
                        }
                    }
                }
            }
        }
    }

    private fun gregorianToHijri(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l1 = l - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = (24 * l2) / 709
        val hd = l2 - (709 * hm) / 24
        val hy = 30 * n + j - 30
        return Triple(hd, hm - 1, hy)
    }

    /**
     * Computes Qibla bearing angle in degrees clockwise from True North.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Float {
        val kaabaLat = Math.toRadians(21.422487)
        val kaabaLng = Math.toRadians(39.826206)
        val userLat = Math.toRadians(latitude)
        val userLng = Math.toRadians(longitude)
        val dLng = kaabaLng - userLng
        val y = sin(dLng)
        val x = cos(userLat) * tan(kaabaLat) - sin(userLat) * cos(dLng)
        val deg = Math.toDegrees(atan2(y, x))
        return ((deg + 360.0) % 360.0).toFloat()
    }

    /**
     * Calculates approximate astronomical prayer times (Egyptian/MWL convention).
     */
    fun calculatePrayerTimes(latitude: Double, longitude: Double): List<PrayerTimeItem> {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3600000.0

        val d = julianDay(year, month, day) - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))

        val dhuhr = 12.0 + tzOffsetHours - longitude / 15.0 - eqT
        val sunrise = dhuhr - hourAngle(latitude, decl, -0.833) / 15.0
        val sunset = dhuhr + hourAngle(latitude, decl, -0.833) / 15.0
        val fajr = dhuhr - hourAngle(latitude, decl, -19.5) / 15.0
        val isha = dhuhr + hourAngle(latitude, decl, -17.5) / 15.0

        val asrAlt = Math.toDegrees(atan2(1.0, 1.0 + tan(Math.toRadians(kotlin.math.abs(latitude - decl)))))
        val asr = dhuhr + hourAngle(latitude, decl, asrAlt) / 15.0

        val rawTimes = listOf(
            "الفجر" to fajr,
            "الشروق" to sunrise,
            "الظهر" to dhuhr,
            "العصر" to asr,
            "المغرب" to sunset,
            "العشاء" to isha
        )

        val nowHours = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
        val nextIdx = rawTimes.indexOfFirst { it.second > nowHours }.let { if (it == -1) 0 else it }

        return rawTimes.mapIndexed { idx, (name, hours) ->
            PrayerTimeItem(
                nameArabic = name,
                timeFormatted = formatArabicTime(hours),
                isNext = idx == nextIdx
            )
        }
    }

    private fun hourAngle(lat: Double, decl: Double, alt: Double): Double {
        val latR = Math.toRadians(lat)
        val declR = Math.toRadians(decl)
        val altR = Math.toRadians(alt)
        val cosH = (sin(altR) - sin(latR) * sin(declR)) / (cos(latR) * cos(declR))
        return Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0)))
    }

    private fun julianDay(y: Int, m: Int, d: Int): Double {
        var yr = y
        var mo = m
        if (mo <= 2) {
            yr -= 1
            mo += 12
        }
        val a = floor(yr / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (yr + 4716)) + floor(30.6001 * (mo + 1)) + d + b - 1524.5
    }

    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(a: Double): Double = ((a % 24.0) + 24.0) % 24.0

    private fun formatArabicTime(hours: Double): String {
        val fixed = fixHour(hours + 0.5 / 60.0)
        val h24 = fixed.toInt()
        val m = ((fixed - h24) * 60).toInt().coerceIn(0, 59)
        val suffix = if (h24 >= 12) "م" else "ص"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val text = String.format(Locale.US, "%d:%02d", h12, m)
        return "${toArabicDigits(text)} $suffix"
    }

    fun formatDurationMs(ms: Int): String {
        if (ms <= 0) return "٠:٠٠"
        val totalSec = ms / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return toArabicDigits(String.format(Locale.US, "%d:%02d", min, sec))
    }
}
