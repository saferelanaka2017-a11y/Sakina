package com.example.data.remote

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.PrayerTimeItem
import com.example.util.ArabicUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class AlAdhanResult(
    val timings24h: Map<String, String>,
    val methodId: Int,
    val methodNameArabic: String,
    val hijriDateArabic: String?,
    val dateKey: String,
    val fetchedAtMs: Long
)

data class CitySearchResult(
    val name: String,
    val country: String,
    val admin1: String? = null,
    val lat: Double,
    val lng: Double,
    val timezone: String? = null
)

object AlAdhanRepository {

    private val PRAYER_KEYS_ORDER = listOf(
        "Fajr" to "الفجر",
        "Sunrise" to "الشروق",
        "Dhuhr" to "الظهر",
        "Asr" to "العصر",
        "Maghrib" to "المغرب",
        "Isha" to "العشاء"
    )

    val PRAYER_ADJUST_LIST = PRAYER_KEYS_ORDER

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    fun methodForCountry(countryCode: String): Pair<Int, String> =
        when (countryCode.uppercase(Locale.US)) {
            "EG" -> 5 to "الهيئة المصرية العامة للمساحة"
            "SA" -> 4 to "تقويم أم القرى — مكة المكرمة"
            "AE" -> 16 to "دائرة الشؤون الإسلامية — دبي"
            "KW" -> 9 to "وزارة الأوقاف — الكويت"
            "QA" -> 10 to "تقويم قطر"
            "BH", "OM", "YE" -> 4 to "تقويم أم القرى"
            "JO" -> 23 to "وزارة الأوقاف — الأردن"
            "PS", "SY", "LB", "IQ" -> 3 to "رابطة العالم الإسلامي"
            "DZ" -> 19 to "وزارة الشؤون الدينية — الجزائر"
            "TN" -> 18 to "وزارة الشؤون الدينية — تونس"
            "MA" -> 21 to "وزارة الأوقاف — المغرب"
            "TR" -> 13 to "رئاسة الشؤون الدينية — تركيا"
            "US", "CA" -> 2 to "الجمعية الإسلامية لأمريكا الشمالية (ISNA)"
            "PK", "IN", "BD" -> 1 to "جامعة العلوم الإسلامية بكراتشي"
            else -> 3 to "رابطة العالم الإسلامي"
        }

    fun buildDateKey(lat: Double, lng: Double, date: Calendar): String {
        val y = date.get(Calendar.YEAR)
        val m = date.get(Calendar.MONTH) + 1
        val d = date.get(Calendar.DAY_OF_MONTH)
        val rLat = String.format(Locale.US, "%.2f", lat)
        val rLng = String.format(Locale.US, "%.2f", lng)
        return "$rLat,$rLng|$y-$m-$d"
    }

    suspend fun fetchPrayerTimings(
        lat: Double,
        lng: Double,
        countryCode: String,
        timeZoneId: String? = null
    ): AlAdhanResult? = withContext(Dispatchers.IO) {
        val tz = if (!timeZoneId.isNullOrBlank()) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        val cal = Calendar.getInstance(tz)
        val dd = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val mm = String.format(Locale.US, "%02d", cal.get(Calendar.MONTH) + 1)
        val yyyy = cal.get(Calendar.YEAR)
        val (methodId, methodArabic) = methodForCountry(countryCode)
        val url = "https://api.aladhan.com/v1/timings/$dd-$mm-$yyyy?latitude=$lat&longitude=$lng&method=$methodId"

        try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val root = JSONObject(body)
                if (root.optInt("code", 0) != 200) return@withContext null
                val data = root.optJSONObject("data") ?: return@withContext null
                val timingsObj = data.optJSONObject("timings") ?: return@withContext null

                val map = linkedMapOf<String, String>()
                for ((key, _) in PRAYER_KEYS_ORDER) {
                    val raw = timingsObj.optString(key).trim()
                    val clean = raw.substringBefore(" ").trim()
                    if (clean.contains(":")) map[key] = clean
                }
                if (map.size < 6) return@withContext null

                val hijriObj = data.optJSONObject("date")?.optJSONObject("hijri")
                val hijriArabic = hijriObj?.let { h ->
                    val hDay = h.optString("day").toIntOrNull()
                    val hYear = h.optString("year").toIntOrNull()
                    val hMonth = h.optJSONObject("month")?.optString("ar").orEmpty().ifBlank { null }
                    if (hDay != null && hYear != null && hMonth != null) {
                        "${ArabicUtils.toArabicDigits(hDay)} $hMonth ${ArabicUtils.toArabicDigits(hYear)} هـ"
                    } else null
                }

                AlAdhanResult(
                    timings24h = map,
                    methodId = methodId,
                    methodNameArabic = methodArabic,
                    hijriDateArabic = hijriArabic,
                    dateKey = buildDateKey(lat, lng, cal),
                    fetchedAtMs = System.currentTimeMillis()
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchCities(query: String): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=ar&format=json"

        try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val root = JSONObject(body)
                val arr = root.optJSONArray("results") ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim().ifBlank { continue }
                        val country = obj.optString("country").trim().ifBlank { obj.optString("country_code") }
                        val admin1 = obj.optString("admin1").trim().ifBlank { null }
                        val lat = obj.optDouble("latitude", Double.NaN)
                        val lng = obj.optDouble("longitude", Double.NaN)
                        val tz = obj.optString("timezone").trim().ifBlank { null }
                        if (!lat.isNaN() && !lng.isNaN()) {
                            add(CitySearchResult(name, country, admin1, lat, lng, tz))
                        }
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun applyMinuteOffsetsAndFormat(
        timings24h: Map<String, String>,
        minuteOffsets: Map<String, Int>,
        timeZoneId: String? = null
    ): List<PrayerTimeItem> {
        val tz = if (!timeZoneId.isNullOrBlank()) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        val nowCal = Calendar.getInstance(tz)
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)

        val resolvedMinutes = PRAYER_KEYS_ORDER.map { (key, arName) ->
            val raw = timings24h[key].orEmpty()
            val parts = raw.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val offset = (minuteOffsets[key] ?: 0).coerceIn(-30, 30)
            val total = ((h * 60 + m + offset) % 1440 + 1440) % 1440
            Triple(key, arName, total)
        }

        val nextIdx = resolvedMinutes.indexOfFirst { it.third > nowMinutes }.let { if (it == -1) 0 else it }

        return resolvedMinutes.mapIndexed { idx, (_, arName, totalMin) ->
            val h24 = totalMin / 60
            val m = totalMin % 60
            val suffix = if (h24 >= 12) "م" else "ص"
            val h12 = when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
            val formatted = "${ArabicUtils.toArabicDigits(String.format(Locale.US, "%d:%02d", h12, m))} $suffix"
            PrayerTimeItem(
                nameArabic = arName,
                timeFormatted = formatted,
                isNext = idx == nextIdx
            )
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        return coarse == PackageManager.PERMISSION_GRANTED || fine == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): CitySearchResult? = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) return@withContext null
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var best: Location? = null
            for (provider in providers) {
                val enabled = runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
                if (!enabled) continue
                val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
                if (best == null || loc.accuracy < best.accuracy) {
                    best = loc
                }
            }
            val location = best ?: return@withContext null
            var cityName = "موقعي الحالي"
            var countryName = ""

            if (Geocoder.isPresent()) {
                runCatching {
                    val geocoder = Geocoder(context, Locale("ar"))
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        val addr = addresses?.firstOrNull()
                        if (addr != null) {
                            cityName = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: cityName
                            countryName = addr.countryName.orEmpty()
                        }
                    } else {
                        val addresses = runCatching {
                            @Suppress("DEPRECATION")
                            geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        }.getOrNull()
                        val addr = addresses?.firstOrNull()
                        if (addr != null) {
                            cityName = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: cityName
                            countryName = addr.countryName.orEmpty()
                        }
                    }
                }
            }

            if (countryName.isBlank()) {
                countryName = ArabicUtils.resolveHijriCountryProfile(null).countryNameArabic
            }

            CitySearchResult(
                name = cityName,
                country = countryName,
                lat = location.latitude,
                lng = location.longitude,
                timezone = TimeZone.getDefault().id
            )
        } catch (_: Exception) {
            null
        }
    }

    fun toJsonString(result: AlAdhanResult): String {
        val obj = JSONObject()
        val timingsObj = JSONObject()
        result.timings24h.forEach { (k, v) -> timingsObj.put(k, v) }
        obj.put("timings", timingsObj)
        obj.put("methodId", result.methodId)
        obj.put("methodNameArabic", result.methodNameArabic)
        if (result.hijriDateArabic != null) obj.put("hijriDateArabic", result.hijriDateArabic)
        obj.put("dateKey", result.dateKey)
        obj.put("fetchedAtMs", result.fetchedAtMs)
        return obj.toString()
    }

    fun fromJsonString(raw: String?): AlAdhanResult? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val tObj = obj.optJSONObject("timings") ?: return null
            val map = linkedMapOf<String, String>()
            for ((k, _) in PRAYER_KEYS_ORDER) {
                val v = tObj.optString(k)
                if (v.contains(":")) map[k] = v
            }
            if (map.size < 6) return null
            AlAdhanResult(
                timings24h = map,
                methodId = obj.optInt("methodId", 5),
                methodNameArabic = obj.optString("methodNameArabic", "الهيئة المصرية العامة للمساحة"),
                hijriDateArabic = obj.optString("hijriDateArabic").ifBlank { null },
                dateKey = obj.optString("dateKey"),
                fetchedAtMs = obj.optLong("fetchedAtMs", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }
}
