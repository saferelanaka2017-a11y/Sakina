package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.remote.Mp3QuranTafsirRepository
import com.example.data.seed.BundledAssetsLoader
import com.example.ui.components.ThemedAppIconBadge
import com.example.ui.components.ThemedBrandLogo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import kotlinx.coroutines.launch

private data class AppFeatureDefinition(
    val title: String,
    val description: String
)

private val ElMushafFeatureCards = listOf(
    AppFeatureDefinition(
        title = "المصحف الشريف",
        description = "قراءة القرآن الكريم بالرسم العثماني وخط حفص، مع التنقل السهل بين السور وصفحات المصحف."
    ),
    AppFeatureDefinition(
        title = "تكبير نص القرآن",
        description = "تكبير النص بإصبعين لقراءة أوضح، مع إعادة توزيع السطور أثناء التكبير. أثناء التكبير، يمكنك تقليب الصفحات بالسحب يمينًا أو يسارًا فقط بعد الوصول إلى أسفل الصفحة، لتكمل قراءتها أولًا."
    ),
    AppFeatureDefinition(
        title = "خلفيات المصحف",
        description = "اختيار لون خلفية صفحة المصحف بما يناسب راحتك أثناء القراءة. اضغط على زر الألوان للتنقل بينها، أو اضغط عليه مطولًا ليظهر لك ١٦ لونًا تختار منها مباشرة."
    ),
    AppFeatureDefinition(
        title = "الوضع الليلي",
        description = "تفعيل الوضع الليلي داخل المصحف لقراءة مريحة في الإضاءة المنخفضة."
    ),
    AppFeatureDefinition(
        title = "الحفظ التلقائي",
        description = "حفظ آخر موضع للقراءة تلقائيًا، والعودة للمتابعة من حيث توقفت."
    ),
    AppFeatureDefinition(
        title = "تذكير بقراءة القرآن",
        description = "ضبط موعدين للتذكير بقراءة القرآن، مثل الصباح والمساء، مع تغيير كل وقت وتشغيله أو إيقافه بشكل مستقل. الإشعارات متاحة في التطبيق بعد السماح بها."
    ),
    AppFeatureDefinition(
        title = "الاستماع والتكرار",
        description = "الاستماع إلى التلاوات، واختيار القارئ والسورة، ومتابعة نص الآية مع الصوت، مع إمكانية إعادة الآية وتكرارها."
    ),
    AppFeatureDefinition(
        title = "الاستماع دون إنترنت",
        description = "تنزيل صوت السور وحفظه للاستماع إليه لاحقًا دون اتصال بالإنترنت."
    ),
    AppFeatureDefinition(
        title = "التفسير الميسر",
        description = "الاطلاع على التفسير الميسر لفهم معاني الآيات أثناء القراءة والاستماع."
    ),
    AppFeatureDefinition(
        title = "البحث في القرآن",
        description = "البحث عن الكلمات في القرآن، مع تمييز المواضع المطابقة وإظهار عدد مرات ظهور الكلمات المظللة."
    ),
    AppFeatureDefinition(
        title = "المفضلة والمشاركة",
        description = "حفظ الآيات في المفضلة، ومشاركة النصوص أو صور الآيات وصفحات المصحف."
    ),
    AppFeatureDefinition(
        title = "مواقيت الصلاة والإشعارات",
        description = "عرض مواقيت الصلاة بحسب الموقع أو المدينة المختارة، مع إمكانية تشغيل إشعارات الصلاة أو إيقافها."
    ),
    AppFeatureDefinition(
        title = "اتجاه القبلة",
        description = "المساعدة في تحديد اتجاه القبلة باستخدام موقع الجهاز والمستشعرات المتاحة."
    ),
    AppFeatureDefinition(
        title = "الأذكار والأدعية",
        description = "قراءة الأذكار والأدعية اليومية، مع إمكانية مشاركة النصوص والصور."
    ),
    AppFeatureDefinition(
        title = "التسابيح",
        description = "عداد تسبيح لمتابعة الأذكار والتسبيحات، مع اختيار الذكر وإعادة ضبط العداد."
    ),
    AppFeatureDefinition(
        title = "مناسك العمرة والحج",
        description = "دليل مبسط لمتابعة مناسك العمرة والحج والأدعية المرتبطة بها."
    ),
    AppFeatureDefinition(
        title = "متابعة الأشواط",
        description = "متابعة عدد أشواط الطواف والسعي وتحديد الأشواط المكتملة."
    ),
    AppFeatureDefinition(
        title = "ترتيب الصفحة الرئيسية",
        description = "تخصيص ترتيب أزرار الصفحة الرئيسية بالضغط المطوّل والسحب."
    )
)

@Composable
fun AboutScreen(
    onBackClick: () -> Unit,
    onOpenSources: () -> Unit = {}
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val titleColor = if (palette.isDark) palette.accentGold else palette.textPrimary
    val bodyColor = if (palette.isDark) palette.accentGold.copy(alpha = 0.88f) else palette.textSecondary

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "عن التطبيق",
                titleIcon = Icons.Outlined.Info,
                onBackClick = onBackClick,
                backTestTag = "about_back_button"
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(ElMushafFeatureCards, key = { it.title }) { card ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = card.title,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = titleColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = card.description,
                                fontFamily = CairoFontFamily,
                                fontSize = 15.5.sp,
                                lineHeight = 27.sp,
                                color = bodyColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "نسأل الله أن ينفع بهذا العمل ويكتب الأجر لكل من قرأ واستمع وساهم في نشره.",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.5.sp,
                            lineHeight = 28.sp,
                            color = titleColor,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "شارك التطبيق",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = palette.accentGold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { shareElMushafApp(context) }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                .testTag("about_share_app_button")
                        )
                        Text(
                            text = "الدال على الخير كفاعله.",
                            fontFamily = CairoFontFamily,
                            fontSize = 15.5.sp,
                            color = bodyColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onOpenSources,
                            border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("about_open_sources_button")
                        ) {
                            Text(
                                text = "المصادر والحقوق والتراخيص",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                color = titleColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourcesAndLicensesScreen(
    selectedIconIndex: Int = 0,
    onBackClick: () -> Unit,
    onLoadLicenseText: suspend (String) -> String
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val titleColor = if (palette.isDark) palette.accentGold else palette.textPrimary
    val bodyColor = palette.textPrimary.copy(alpha = 0.92f)
    val scope = rememberCoroutineScope()
    var activeLicenseTitle by remember { mutableStateOf<String?>(null) }
    var activeLicenseBody by remember { mutableStateOf("") }
    var tanzilExpanded by remember { mutableStateOf(false) }
    var tanzilNoticeBody by remember { mutableStateOf("") }
    var licensesDetailsExpanded by remember { mutableStateOf(false) }

    val contactEmail = "safer.elanaka2017@gmail.com"

    fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    fun openContactEmail() {
        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$contactEmail")
        }
        val launched = runCatching {
            context.startActivity(mailIntent)
        }.isSuccess
        if (!launched) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("email", contactEmail))
            Toast.makeText(context, "تم نسخ البريد الإلكتروني: $contactEmail", Toast.LENGTH_SHORT).show()
        }
    }

    fun openLicense(title: String, assetPath: String) {
        scope.launch {
            activeLicenseTitle = title
            activeLicenseBody = onLoadLicenseText(assetPath)
        }
    }

    val licenseItems = remember {
        listOf(
            Triple("مصادر الموارد وحقوق النشر", BundledAssetsLoader.RESOURCE_SOURCES_ASSET_PATH, "sources_resource_button"),
            Triple("مصدر التفسير الميسر", BundledAssetsLoader.TAFSIR_SOURCE_ASSET_PATH, "sources_tafsir_button"),
            Triple("دليل تفسير المجمع v3.0", BundledAssetsLoader.KFGQPC_TAFSIR_README_ASSET_PATH, "sources_kfgqpc_readme_button"),
            Triple("ترخيص خط Amiri Quran", BundledAssetsLoader.AMIRI_QURAN_LICENSE_ASSET_PATH, "sources_amiri_button"),
            Triple("ترخيص Flutter (BSD)", BundledAssetsLoader.FLUTTER_LICENSE_ASSET_PATH, "sources_flutter_button"),
            Triple("إشعار Tanzil التاريخي", BundledAssetsLoader.TANZIL_LEGACY_NOTICE_ASSET_PATH, "sources_tanzil_legacy_button"),
            Triple("حقوق Tanzil Simple", BundledAssetsLoader.TANZIL_SIMPLE_COPYRIGHT_ASSET_PATH, "sources_tanzil_simple_button"),
            Triple("ترخيص خط حفص v30 (KFGQPC)", BundledAssetsLoader.KFGQPC_HAFS_LICENSE_ASSET_PATH, "sources_hafs_button"),
            Triple("ترخيص خط El Messiri", BundledAssetsLoader.EL_MESSIRI_LICENSE_ASSET_PATH, "sources_el_messiri_button"),
            Triple("ترخيص خط IBM Plex Sans Arabic", BundledAssetsLoader.IBM_PLEX_LICENSE_ASSET_PATH, "sources_ibm_plex_button"),
            Triple("ترخيص خط Markazi Text", BundledAssetsLoader.MARKAZI_TEXT_LICENSE_ASSET_PATH, "sources_markazi_button"),
            Triple("ترخيص رموز السجدة (Noto)", BundledAssetsLoader.SAJDAH_SYMBOLS_LICENSE_ASSET_PATH, "sources_sajdah_button"),
            Triple("ترخيص Share Latin (Roboto)", BundledAssetsLoader.SHARE_LATIN_LICENSE_ASSET_PATH, "sources_share_latin_button")
        )
    }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "المصادر والحقوق",
                titleIcon = Icons.Rounded.Verified,
                onBackClick = onBackClick,
                backTestTag = "sources_back_button"
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.2.dp, palette.accentGoldSoft.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ThemedAppIconBadge(
                                presetIndex = selectedIconIndex,
                                size = 70.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ThemedBrandLogo(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sakina v${BuildConfig.VERSION_NAME}",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.5.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
                // Card 1: مجمع الملك فهد لطباعة المصحف الشريف (Screenshot 1)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "مجمع الملك فهد لطباعة المصحف الشريف",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = titleColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = "KFGQPC",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = palette.textSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "المصدر الأساسي للنص القرآني بالرسم العثماني، وخط حفص v30، والصفحات، والتفسير الميسر، والأحزاب والأرباع.",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.5.sp,
                                lineHeight = 25.sp,
                                color = bodyColor
                            )
                            Text(
                                text = Mp3QuranTafsirRepository.KFGQPC_DEV_URL,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.KFGQPC_DEV_URL) }
                                    .padding(vertical = 4.dp)
                                    .testTag("source_link_kfgqpc")
                            )
                        }
                    }
                }

                // Card 2: MP3Quran (Screenshot 1)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "MP3Quran",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = titleColor
                                )
                            }
                            Text(
                                text = "مصدر التلاوات الصوتية وتوقيت الآيات. يتيح الموقع استخدام تلاواته للجميع، ولو لأغراض تجارية، وحقوق التسجيلات محفوظة للقرّاء. ومنه أيضًا التفسير الصوتي «الخلاصة من تفسير الطبري» في صفحة «الاستماع للتفسير»، ويُستمع إليه عبر الإنترنت.",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.5.sp,
                                lineHeight = 25.sp,
                                color = bodyColor
                            )
                            Text(
                                text = Mp3QuranTafsirRepository.MP3QURAN_HOME,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.MP3QURAN_HOME) }
                                    .padding(vertical = 4.dp)
                                    .testTag("source_link_mp3quran_home")
                            )
                            Text(
                                text = Mp3QuranTafsirRepository.MP3QURAN_TAFSIRS_PAGE,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.MP3QURAN_TAFSIRS_PAGE) }
                                    .padding(vertical = 4.dp)
                                    .testTag("source_link_mp3quran_tafsirs")
                            )
                        }
                    }
                }

                // Card 3: الأذان (Screenshot 2)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "الأذان",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = titleColor
                                )
                            }
                            Text(
                                text = "الأذان المستخدم في إشعارات مواقيت الصلاة بصوت الشيخ ولي الله ديروي، ويستخدم بإذن منه مع حفظ حقوق التسجيل لأصحابها. جزاه الله خيرا وبارك في صوته وعمله.",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.5.sp,
                                lineHeight = 25.sp,
                                color = bodyColor
                            )
                        }
                    }
                }

                // Card 4: مشروع تنزيل – توافق الإصدارات السابقة (Screenshot 2)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "مشروع تنزيل – توافق الإصدارات السابقة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.5.sp,
                                    color = titleColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = "بيانات تاريخية للحفاظ على مواضع القراءة القديمة؛ النص القرآني الحالي من KFGQPC.\n© 2008–2009 Tanzil.info · CC BY",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                color = bodyColor
                            )
                            Text(
                                text = Mp3QuranTafsirRepository.TANZIL_URL,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.TANZIL_URL) }
                                    .padding(vertical = 3.dp)
                                    .testTag("source_link_tanzil")
                            )
                            Text(
                                text = "مصدر بيانات التوافق",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.TANZIL_METADATA_URL) }
                                    .padding(vertical = 3.dp)
                                    .testTag("source_link_tanzil_metadata")
                            )
                            Text(
                                text = "Creative Commons Attribution 3.0",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.accentGold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openExternalUrl(Mp3QuranTafsirRepository.CC_BY_3_URL) }
                                    .padding(vertical = 3.dp)
                                    .testTag("source_link_cc_by")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        tanzilExpanded = !tanzilExpanded
                                        if (tanzilExpanded && tanzilNoticeBody.isBlank()) {
                                            scope.launch {
                                                val legacy = onLoadLicenseText(BundledAssetsLoader.TANZIL_LEGACY_NOTICE_ASSET_PATH)
                                                val simple = onLoadLicenseText(BundledAssetsLoader.TANZIL_SIMPLE_COPYRIGHT_ASSET_PATH)
                                                tanzilNoticeBody = "$legacy\n\n────────────\n\n$simple"
                                            }
                                        }
                                    }
                                    .padding(vertical = 8.dp)
                                    .testTag("source_tanzil_notices_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "إشعارات حقوق تنزيل",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = titleColor
                                )
                                Icon(
                                    imageVector = if (tanzilExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "عرض إشعارات تنزيل",
                                    tint = palette.accentGold
                                )
                            }

                            AnimatedVisibility(visible = tanzilExpanded) {
                                Text(
                                    text = tanzilNoticeBody.ifBlank { "جاري تحميل إشعارات الحقوق..." },
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 19.sp,
                                    color = palette.textSecondary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.cardFillElevated)
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
                // Card 5: الخطوط والتراخيص (Screenshot)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "الخطوط والتراخيص",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.5.sp,
                                    color = titleColor
                                )
                            }

                            Text(
                                text = "KFGQPC Hafs v30 · Amiri Quran · Noto · Roboto",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 15.5.sp,
                                    lineHeight = 26.sp,
                                    color = bodyColor,
                                    textDirection = TextDirection.Ltr,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { licensesDetailsExpanded = !licensesDetailsExpanded }
                                    .padding(vertical = 6.dp)
                                    .testTag("sources_licenses_details_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "تفاصيل الحقوق والتراخيص",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = titleColor
                                )
                                Icon(
                                    imageVector = if (licensesDetailsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (licensesDetailsExpanded) "إخفاء تفاصيل الحقوق والتراخيص" else "عرض تفاصيل الحقوق والتراخيص",
                                    tint = palette.accentGold
                                )
                            }

                            AnimatedVisibility(visible = licensesDetailsExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.cardFillElevated)
                                        .padding(vertical = 4.dp)
                                ) {
                                    licenseItems.forEachIndexed { index, (title, path, tag) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clickable { openLicense(title, path) }
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                                .testTag(tag),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = title,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp,
                                                color = titleColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "عرض",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.5.sp,
                                                color = palette.accentGold
                                            )
                                        }
                                        if (index < licenseItems.lastIndex) {
                                            HorizontalDivider(
                                                color = palette.cardBorder.copy(alpha = 0.55f),
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        scope.launch {
                                            activeLicenseTitle = "التراخيص الكاملة"
                                            activeLicenseBody = ""
                                            val combined = buildString {
                                                licenseItems.forEachIndexed { index, (title, path, _) ->
                                                    if (index > 0) append("\n\n════════════════════\n\n")
                                                    append("【 ")
                                                    append(title)
                                                    append(" 】\n\n")
                                                    append(onLoadLicenseText(path).trim())
                                                }
                                            }
                                            activeLicenseBody = combined
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("sources_view_full_licenses_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "عرض التراخيص الكاملة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = titleColor
                                )
                            }

                            Text(
                                text = "جميع الحقوق محفوظة لأصحابها. يُستخدم كل مصدر وفق شروط ترخيصه؛ نصوص التراخيص الأصلية مرفقة بالتطبيق.",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.5.sp,
                                lineHeight = 26.sp,
                                color = bodyColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Card 6: للاستفسارات والتواصل (Screenshot)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGoldSoft.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "للاستفسارات والتواصل",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.5.sp,
                                    color = titleColor
                                )
                            }

                            Text(
                                text = contactEmail,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 16.sp,
                                    color = palette.textPrimary,
                                    textDecoration = TextDecoration.Underline,
                                    textDirection = TextDirection.Ltr,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { openContactEmail() }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("sources_contact_email_link")
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (activeLicenseTitle != null) {
        AlertDialog(
            onDismissRequest = { activeLicenseTitle = null },
            containerColor = palette.dialogSurface,
            title = {
                Text(
                    text = activeLicenseTitle.orEmpty(),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = activeLicenseBody.ifBlank { "جاري التحميل…" },
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 20.sp,
                        color = palette.textPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { activeLicenseTitle = null }) {
                    Text(
                        "إغلاق",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentGold
                    )
                }
            }
        )
    }
}
