package com.example.ui.screens.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.data.remote.AlAdhanRepository
import com.example.data.remote.AlAdhanResult
import com.example.data.remote.CitySearchResult
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.AdhanNotificationHelper
import com.example.util.ArabicUtils
import com.example.util.SoundEffectsHelper
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class PrayerCityPreset(val name: String, val country: String, val lat: Double, val lng: Double)

val IslamicCityPresets = listOf(
    PrayerCityPreset("القاهرة", "مصر", 30.0444, 31.2357),
    PrayerCityPreset("الإسكندرية", "مصر", 31.2001, 29.9187),
    PrayerCityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262),
    PrayerCityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6111),
    PrayerCityPreset("الرياض", "السعودية", 24.7136, 46.6753),
    PrayerCityPreset("دبي", "الإمارات", 25.2048, 55.2708),
    PrayerCityPreset("القدس", "فلسطين", 31.7683, 35.2137),
    PrayerCityPreset("عمان", "الأردن", 31.9539, 35.9106)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    hijriDayOffset: Int = 0,
    selectedCityIndex: Int = 0,
    customCity: CitySearchResult? = null,
    alAdhanResult: AlAdhanResult? = null,
    prayerMinuteOffsets: Map<String, Int> = emptyMap(),
    isRefreshingTimings: Boolean = false,
    prayerStatusMessage: String = "حساب تلقائي",
    prayerNotifyEnabled: Boolean = true,
    prayerNotifyMode: String = "adhan",
    useFajrAdhanAtFajr: Boolean = true,
    onSelectCityIndex: (Int) -> Unit = {},
    onSelectCustomCity: (CitySearchResult) -> Unit = {},
    onRefreshTimings: (lat: Double, lng: Double, countryName: String?, timeZoneId: String?) -> Unit = { _, _, _, _ -> },
    onUpdateMinuteOffset: (key: String, minutes: Int) -> Unit = { _, _ -> },
    onResetMinuteOffsets: () -> Unit = {},
    onTogglePrayerNotify: () -> Unit = {},
    onSelectPrayerNotifyMode: (String) -> Unit = {},
    onToggleUseFajrAdhan: () -> Unit = {},
    onOpenNearbyMosques: () -> Unit = {},
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val safeCityIdx = selectedCityIndex.coerceIn(0, IslamicCityPresets.lastIndex)
    val presetCity = IslamicCityPresets[safeCityIdx]
    val activeCityName = customCity?.name ?: presetCity.name
    val activeCountry = customCity?.country?.ifBlank { null } ?: presetCity.country
    val activeLat = customCity?.lat ?: presetCity.lat
    val activeLng = customCity?.lng ?: presetCity.lng
    val activeTzId = customCity?.timezone ?: ArabicUtils.resolveHijriCountryProfile(activeCountry).timeZoneId

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMs = System.currentTimeMillis()
        }
    }

    // Auto-fetch live AlAdhan timings when city changes or screen opens
    LaunchedEffect(activeLat, activeLng, activeCountry) {
        onRefreshTimings(activeLat, activeLng, activeCountry, activeTzId)
    }

    val expectedCoordPrefix = remember(activeLat, activeLng) {
        String.format(java.util.Locale.US, "%.2f,%.2f|", activeLat, activeLng)
    }
    val matchingAlAdhan = alAdhanResult?.takeIf {
        it.dateKey.startsWith(expectedCoordPrefix)
    }

    val dayBucket = nowMs / 60_000L
    val computedHijri = remember(hijriDayOffset, activeCountry, dayBucket) {
        ArabicUtils.getCurrentHijriDateArabic(hijriDayOffset, activeCountry, nowMs)
    }
    val hijri = if (hijriDayOffset == 0 && !matchingAlAdhan?.hijriDateArabic.isNullOrBlank()) {
        matchingAlAdhan!!.hijriDateArabic!!
    } else {
        computedHijri
    }

    val prayerTimes = remember(matchingAlAdhan, prayerMinuteOffsets, activeLat, activeLng, activeTzId, dayBucket) {
        if (matchingAlAdhan != null) {
            AlAdhanRepository.applyMinuteOffsetsAndFormat(
                timings24h = matchingAlAdhan.timings24h,
                minuteOffsets = prayerMinuteOffsets,
                timeZoneId = activeTzId
            )
        } else {
            ArabicUtils.calculatePrayerTimes(activeLat, activeLng)
        }
    }

    val methodFooterLabel = remember(matchingAlAdhan, activeCountry) {
        val methodName = matchingAlAdhan?.methodNameArabic
            ?: AlAdhanRepository.methodForCountry(
                ArabicUtils.resolveHijriCountryProfile(activeCountry).countryCode
            ).second
        "طريقة الحساب: $methodName\n(تلقائي)"
    }

    var showCitySheet by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSourcesDialog by remember { mutableStateOf(false) }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var isLocatingGps by remember { mutableStateOf(false) }

    val triggerGpsLocate: () -> Unit = {
        scope.launch {
            isLocatingGps = true
            val found = AlAdhanRepository.detectCurrentLocation(context)
            isLocatingGps = false
            if (found != null) {
                onSelectCustomCity(found)
                showCitySheet = false
                Toast.makeText(context, "تم تحديد الموقع: ${found.name}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "تعذّر الحصول على الموقع حاليًا، اختر المدينة يدويًا", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerGpsLocate()
        } else {
            Toast.makeText(context, "يمكنك اختيار المدينة يدويًا أو البحث عنها", Toast.LENGTH_SHORT).show()
        }
    }

    val requestAutoLocation: () -> Unit = {
        if (AlAdhanRepository.hasLocationPermission(context)) {
            triggerGpsLocate()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "يرجى السماح بالإشعارات ليصلك تنبيه الأذان", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(prayerNotifyEnabled, prayerNotifyMode, prayerTimes, activeTzId) {
        AdhanNotificationHelper.scheduleUpcomingPrayers(
            context = context,
            prayerTimes = prayerTimes,
            notifyEnabled = prayerNotifyEnabled,
            notifyMode = prayerNotifyMode,
            useFajrAdhanAtFajr = true,
            timeZoneId = activeTzId
        )
    }

    val nextPrayer = prayerTimes.firstOrNull { it.isNext } ?: prayerTimes.firstOrNull()
    val countdownText = remember(nowMs, nextPrayer) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val nowSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND)
        val parsed = parsePrayerHourMinute(nextPrayer?.timeFormatted.orEmpty())
        val targetSec = parsed.first * 3600 + parsed.second * 60
        val diff = if (targetSec > nowSec) targetSec - nowSec else (24 * 3600 - nowSec + targetSec)
        val h = diff / 3600
        val m = (diff % 3600) / 60
        val s = diff % 60
        ArabicUtils.toArabicDigits(String.format("%02d:%02d:%02d", h, m, s))
    }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "مواقيت الصلاة",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("prayer_info_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.accentGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "معلومات ومصادر المواقيت",
                                tint = palette.onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
            Text(
                text = hijri,
                fontFamily = AmiriFontFamily,
                fontSize = 15.sp,
                color = palette.accentGold,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Top notification toggle card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (prayerNotifyEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (prayerNotifyEnabled) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "تنبيهات الأذان",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = palette.textPrimary
                            )
                        }
                        Switch(
                            checked = prayerNotifyEnabled,
                            onCheckedChange = { checked ->
                                onTogglePrayerNotify()
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !AdhanNotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onAccent,
                                checkedTrackColor = palette.accentGold,
                                uncheckedThumbColor = palette.textSecondary,
                                uncheckedTrackColor = palette.bgBottom
                            ),
                            modifier = Modifier.testTag("prayer_notify_switch")
                        )
                    }
                    if (prayerNotifyEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("adhan" to "الأذان", "notify" to "إشعار فقط").forEach { (id, label) ->
                                val selected = prayerNotifyMode == id
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) palette.accentGold else palette.bgMid,
                                    border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSelectPrayerNotifyMode(id) }
                                        .testTag("prayer_mode_$id")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (selected) palette.onAccent else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6-Hexagon Grid surrounding solid gold live-countdown center
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val hexW: Dp = ((maxWidth - 18.dp) / 3.05f).coerceIn(96.dp, 122.dp)
                    val hexH: Dp = hexW * 1.08f
                    val colX = hexW * 0.91f
                    val rowY = hexH * 0.85f
                    val items = prayerTimes.take(6)

                    Box(
                        modifier = Modifier
                            .width(hexW * 3.1f)
                            .height(hexH * 2.95f),
                        contentAlignment = Alignment.Center
                    ) {
                        // Solid Gold Center Hexagon: Countdown
                        PrayerHexCard(
                            title = nextPrayer?.nameArabic.orEmpty(),
                            value = countdownText,
                            subtitle = "الوقت المتبقي",
                            isCenterGold = true,
                            isHighlighted = false,
                            width = hexW * 1.04f,
                            height = hexH * 1.04f,
                            modifier = Modifier.offset(x = 0.dp, y = 0.dp)
                        )

                        // Surrounding 6 prayers
                        val offsets = listOf(
                            Offset(0f, -1f),
                            Offset(1f, -0.5f),
                            Offset(1f, 0.5f),
                            Offset(0f, 1f),
                            Offset(-1f, 0.5f),
                            Offset(-1f, -0.5f)
                        )
                        items.forEachIndexed { idx, item ->
                            val o = offsets[idx]
                            PrayerHexCard(
                                title = item.nameArabic,
                                value = item.timeFormatted,
                                subtitle = null,
                                isCenterGold = false,
                                isHighlighted = item.isNext,
                                width = hexW,
                                height = hexH,
                                modifier = Modifier.offset(x = colX * o.x, y = rowY * o.y)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Nearby Mosques pill row
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenNearbyMosques)
                    .testTag("prayer_nearby_mosques_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Mosque, contentDescription = null, tint = palette.accentGold)
                        Text(
                            text = "المساجد القريبة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = palette.textPrimary
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = palette.accentGold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // City card + Change button
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.accentGold)
                        Column {
                            Text(
                                text = if (activeCountry.isNotBlank()) "$activeCityName، $activeCountry" else activeCityName,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                text = prayerStatusMessage,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.accentGold,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { showCitySheet = true }
                            .testTag("prayer_change_city_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "تغيير",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = palette.onAccent
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = methodFooterLabel,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 22.dp)
            )
        }
    }

    if (showInfoDialog) {
        PrayerInfoDialog(
            isRefreshing = isRefreshingTimings,
            internetStatusText = prayerStatusMessage,
            onAdjustClick = {
                showInfoDialog = false
                showAdjustDialog = true
            },
            onRefreshClick = {
                if (AlAdhanRepository.hasLocationPermission(context)) {
                    scope.launch {
                        val gpsCity = AlAdhanRepository.detectCurrentLocation(context)
                        if (gpsCity != null) {
                            onSelectCustomCity(gpsCity)
                        } else {
                            onRefreshTimings(activeLat, activeLng, activeCountry, activeTzId)
                        }
                    }
                } else {
                    onRefreshTimings(activeLat, activeLng, activeCountry, activeTzId)
                }
            },
            onSourcesClick = {
                showSourcesDialog = true
            },
            onDismiss = { showInfoDialog = false }
        )
    }

    if (showSourcesDialog) {
        PrayerSourcesDialog(
            onOpenCitySearch = {
                showSourcesDialog = false
                showInfoDialog = false
                showCitySheet = true
            },
            onDismiss = { showSourcesDialog = false }
        )
    }

    if (showAdjustDialog) {
        PrayerAdjustDialog(
            offsets = prayerMinuteOffsets,
            onChangeOffset = onUpdateMinuteOffset,
            onResetAll = onResetMinuteOffsets,
            onDismiss = { showAdjustDialog = false }
        )
    }

    if (showCitySheet) {
        PrayerCitySearchSheet(
            activeCityName = activeCityName,
            isLocatingGps = isLocatingGps,
            onRequestGpsLocation = requestAutoLocation,
            onSelectPresetCity = { idx ->
                onSelectCityIndex(idx)
                showCitySheet = false
            },
            onSelectSearchCity = { found ->
                onSelectCustomCity(found)
                showCitySheet = false
            },
            onDismiss = { showCitySheet = false }
        )
    }
}

@Composable
private fun PrayerHexCard(
    title: String,
    value: String,
    subtitle: String?,
    isCenterGold: Boolean,
    isHighlighted: Boolean,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Box(
        modifier = modifier.size(width, height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.47f
            val ry = size.height * 0.47f
            val path = Path().apply {
                for (i in 0 until 6) {
                    val angle = (PI / 3.0 * i) - PI / 2.0
                    val x = cx + (rx * cos(angle)).toFloat()
                    val y = cy + (ry * sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            if (isCenterGold) {
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(listOf(palette.accentGoldBright, palette.accentGoldSoft))
                )
            } else {
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(listOf(palette.hexTop, palette.hexBottom))
                )
                drawPath(
                    path = path,
                    color = if (isHighlighted) palette.accentGold else palette.accentGold.copy(alpha = 0.42f),
                    style = Stroke(width = if (isHighlighted) 2.2.dp.toPx() else 1.2.dp.toPx())
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = CairoFontFamily,
                    fontSize = 9.5.sp,
                    color = palette.onAccent.copy(alpha = 0.8f)
                )
            }
            Text(
                text = title,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isCenterGold) 18.sp else 16.sp,
                color = if (isCenterGold) palette.onAccent else palette.accentGold,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isCenterGold) 13.sp else 12.sp,
                color = if (isCenterGold) palette.onAccent else palette.textPrimary,
                maxLines = 1
            )
        }
    }
}

private fun parsePrayerHourMinute(timeStr: String): Pair<Int, Int> {
    val normalized = timeStr
        .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3').replace('٤', '4')
        .replace('٥', '5').replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
    val match = Regex("""(\d{1,2}):(\d{2})""").find(normalized) ?: return 12 to 0
    var hour = match.groupValues[1].toIntOrNull() ?: 12
    val minute = match.groupValues[2].toIntOrNull() ?: 0
    if (timeStr.contains("م") && hour < 12) hour += 12
    if (timeStr.contains("ص") && hour == 12) hour = 0
    return hour to minute
}

@Composable
fun QiblaCompassScreen(
    selectedCityIndex: Int = 0,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    var localCityIdx by remember(selectedCityIndex) { mutableStateOf(selectedCityIndex.coerceIn(0, IslamicCityPresets.lastIndex)) }
    val selectedCity = IslamicCityPresets[localCityIdx]
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var manualOffsetDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(false) }

    val qiblaBearing = remember(selectedCity) {
        ArabicUtils.calculateQiblaBearing(selectedCity.lat, selectedCity.lng)
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotMatrix, orientation)
                azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (rotationSensor != null) {
            hasSensor = true
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val effectiveAzimuth = if (hasSensor) azimuthDeg else manualOffsetDeg
    val needleRotation = qiblaBearing - effectiveAzimuth
    val signedDiff = ((needleRotation % 360f) + 540f) % 360f - 180f
    val absDiff = abs(signedDiff)
    var isAligned by remember { mutableStateOf(false) }

    LaunchedEffect(absDiff) {
        if (!isAligned && absDiff <= 3f) {
            isAligned = true
            SoundEffectsHelper.playQiblaDing()
            SoundEffectsHelper.vibrateHeavy(context)
        } else if (isAligned && absDiff > 8f) {
            isAligned = false
        }
    }

    val statusText = when {
        isAligned -> "أنت تواجه القبلة الآن ✓"
        signedDiff > 0f -> "استدر يمينًا ${ArabicUtils.toArabicDigits(absDiff.toInt())}°"
        else -> "استدر يسارًا ${ArabicUtils.toArabicDigits(absDiff.toInt())}°"
    }
    val ringColor = if (isAligned) Color(0xFF4CAF50) else palette.accentGold

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "اتجاه القبلة",
                onBackClick = onBackClick
            )

            // City chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                listOf(0, 2, 3, 4).forEach { idx ->
                    val city = IslamicCityPresets[idx]
                    val selected = idx == localCityIdx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.accentGold else palette.cardFill,
                        border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { localCityIdx = idx }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = city.name.substringBefore(" "),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (selected) palette.onAccent else palette.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Kaaba vector top
            Canvas(modifier = Modifier.size(44.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRect(
                    color = palette.accentGold,
                    topLeft = Offset(w * 0.16f, h * 0.30f),
                    size = Size(w * 0.68f, h * 0.10f)
                )
                drawRoundRect(
                    color = palette.accentGold,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Circular dial with rotating prayer rug + worshipper
            Box(
                modifier = Modifier
                    .size(268.dp)
                    .clip(CircleShape)
                    .background(palette.cardFill)
                    .border(4.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer tick ring
                    drawCircle(
                        color = ringColor.copy(alpha = 0.35f),
                        radius = r,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    for (deg in 0 until 360 step 15) {
                        rotate(deg.toFloat(), pivot = center) {
                            val isMajor = deg % 90 == 0
                            drawLine(
                                color = if (isMajor) palette.accentGold else palette.accentGold.copy(alpha = 0.35f),
                                start = Offset(center.x, center.y - r + 2.dp.toPx()),
                                end = Offset(center.x, center.y - r + (if (isMajor) 14.dp.toPx() else 8.dp.toPx())),
                                strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx()
                            )
                        }
                    }

                    // Rotating prayer rug pointing toward Qibla
                    rotate(needleRotation, pivot = center) {
                        // Rug body
                        val rugW = r * 0.56f
                        val rugH = r * 0.96f
                        val rugTop = center.y - rugH * 0.54f
                        val rugLeft = center.x - rugW / 2f
                        drawRoundRect(
                            color = if (isAligned) Color(0xFF1B5E20) else palette.hexTop,
                            topLeft = Offset(rugLeft, rugTop),
                            size = Size(rugW, rugH),
                            cornerRadius = CornerRadius(10.dp.toPx())
                        )
                        drawRoundRect(
                            color = ringColor,
                            topLeft = Offset(rugLeft, rugTop),
                            size = Size(rugW, rugH),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        // Mihrab arch inside rug
                        val archPath = Path().apply {
                            moveTo(center.x - rugW * 0.32f, rugTop + rugH * 0.35f)
                            quadraticTo(center.x, rugTop + rugH * 0.08f, center.x + rugW * 0.32f, rugTop + rugH * 0.35f)
                        }
                        drawPath(archPath, color = ringColor, style = Stroke(width = 2.dp.toPx()))
                        // Worshipper silhouette (top-down shoulders + head)
                        drawOval(
                            color = ringColor.copy(alpha = 0.85f),
                            topLeft = Offset(center.x - rugW * 0.28f, center.y + rugH * 0.05f),
                            size = Size(rugW * 0.56f, rugH * 0.19f)
                        )
                        drawCircle(
                            color = palette.bgBottom,
                            radius = rugW * 0.16f,
                            center = Offset(center.x, center.y + rugH * 0.12f)
                        )
                        // Direction pointer arrow tip at top
                        val arrow = Path().apply {
                            moveTo(center.x, center.y - r + 18.dp.toPx())
                            lineTo(center.x - 10.dp.toPx(), center.y - r + 36.dp.toPx())
                            lineTo(center.x + 10.dp.toPx(), center.y - r + 36.dp.toPx())
                            close()
                        }
                        drawPath(arrow, color = ringColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAligned) Color(0xFF2E7D32) else palette.cardFill,
                border = BorderStroke(1.dp, ringColor)
            ) {
                Text(
                    text = statusText,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isAligned) Color.White else palette.accentGold,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "زاوية القبلة من ${selectedCity.name}: ${ArabicUtils.toArabicDigits(qiblaBearing.toInt())}°",
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = palette.textPrimary
            )

            if (!hasSensor) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "معايرة يدوية لعدم توفر حساس البوصلة:",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Slider(
                    value = manualOffsetDeg,
                    onValueChange = { manualOffsetDeg = it },
                    valueRange = 0f..360f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accentGold,
                        activeTrackColor = palette.accentGold,
                        inactiveTrackColor = palette.cardBorder
                    )
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
