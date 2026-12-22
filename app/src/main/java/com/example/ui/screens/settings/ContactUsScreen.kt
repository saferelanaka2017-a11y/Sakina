package com.example.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette

private const val SUPPORT_EMAIL = "safer.elanaka2017@gmail.com"
private const val GMAIL_PACKAGE = "com.google.android.gm"

@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val messageFocusRequester = remember { FocusRequester() }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    val canSend = message.isNotBlank() || subject.isNotBlank()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.cardFill.copy(alpha = 0.94f),
        unfocusedContainerColor = palette.cardFill.copy(alpha = 0.92f),
        focusedBorderColor = palette.accentGold.copy(alpha = 0.7f),
        unfocusedBorderColor = palette.cardBorder,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        cursorColor = palette.accentGold,
        focusedPlaceholderColor = palette.textSecondary.copy(alpha = 0.78f),
        unfocusedPlaceholderColor = palette.textSecondary.copy(alpha = 0.78f)
    )

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            MidnightTopBar(
                title = "تواصل معنا",
                onBackClick = onBackClick,
                backTestTag = "contact_back_button"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    textStyle = LocalTextStyle.current.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = 16.sp,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Start,
                        textDirection = TextDirection.ContentOrRtl
                    ),
                    placeholder = {
                        Text(
                            text = "الموضوع",
                            fontFamily = CairoFontFamily,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences,
                        autoCorrectEnabled = true,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { messageFocusRequester.requestFocus() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_subject_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    singleLine = false,
                    shape = RoundedCornerShape(22.dp),
                    colors = fieldColors,
                    textStyle = LocalTextStyle.current.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Start,
                        textDirection = TextDirection.ContentOrRtl
                    ),
                    placeholder = {
                        Text(
                            text = "اكتب رسالتك أو اقتراحك هنا...",
                            fontFamily = CairoFontFamily,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences,
                        autoCorrectEnabled = true,
                        imeAction = ImeAction.Default
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .focusRequester(messageFocusRequester)
                        .testTag("contact_message_input")
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (canSend) palette.accentGold else palette.cardFill.copy(alpha = 0.9f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (canSend) palette.accentGold else palette.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable {
                            if (!canSend) {
                                Toast.makeText(
                                    context,
                                    "يرجى كتابة رسالتك أو اقتراحك أولاً",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                sendSupportEmail(
                                    context = context,
                                    subject = subject.trim().ifEmpty { "رسالة من تطبيق سكينة Sakina" },
                                    body = message.trim()
                                )
                            }
                        }
                        .testTag("contact_send_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "إرسال",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = if (canSend) palette.onAccent else palette.textSecondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال",
                            tint = if (canSend) palette.onAccent else palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { showPrivacyDialog = true }
                            .padding(horizontal = 10.dp)
                            .testTag("contact_privacy_link"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "سياسة الخصوصية",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = palette.accentGold
                        )
                    }
                    Text(
                        text = "·",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = palette.accentGold.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { showSupportDialog = true }
                            .padding(horizontal = 10.dp)
                            .testTag("contact_support_link"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "الدعم الفني",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = palette.accentGold
                        )
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = palette.sheetSurface,
            titleContentColor = palette.accentGold,
            textContentColor = palette.textPrimary,
            title = {
                Text(
                    text = "سياسة الخصوصية",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            },
            text = {
                Text(
                    text = "يحترم تطبيق سكينة (Sakina) خصوصيتك بالكامل. يتم حفظ إعدادات القراءة، المفضلة، الأذكار، والتنبيهات محليًا على جهازك فقط، ولا يتم جمع أو مشاركة أي بيانات شخصية مع أي طرف ثالث. لا يحتوي التطبيق على إعلانات أو أدوات تتبّع.",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 24.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.testTag("privacy_dialog_close_button")
                ) {
                    Text(
                        text = "حسناً",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentGold
                    )
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = palette.sheetSurface,
            titleContentColor = palette.accentGold,
            textContentColor = palette.textPrimary,
            title = {
                Text(
                    text = "الدعم الفني",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "يسعدنا استقبال استفساراتك ومقترحاتك لتحسين تطبيق سكينة (Sakina) عبر البريد الإلكتروني التالي:",
                        fontFamily = CairoFontFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MailOutline,
                                contentDescription = null,
                                tint = palette.accentGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = SUPPORT_EMAIL,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = palette.accentGoldBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                copySupportEmail(context)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.cardFill,
                                contentColor = palette.accentGold
                            ),
                            border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نسخ",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                showSupportDialog = false
                                sendSupportEmail(
                                    context = context,
                                    subject = "دعم فني - تطبيق سكينة Sakina",
                                    body = ""
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentGold,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "مراسلة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSupportDialog = false },
                    modifier = Modifier.testTag("support_dialog_close_button")
                ) {
                    Text(
                        text = "إغلاق",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentGold
                    )
                }
            }
        )
    }
}

private fun sendSupportEmail(context: Context, subject: String, body: String) {
    // 1) Try launching Gmail directly so there is no extra chooser popup
    val gmailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        setPackage(GMAIL_PACKAGE)
        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(gmailIntent)
        return
    } catch (_: ActivityNotFoundException) {
        // Gmail not installed — continue to default email client
    }

    // 2) Try default email app directly via mailto:
    val defaultMailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse(
            "mailto:$SUPPORT_EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
        )
        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(defaultMailIntent)
        return
    } catch (_: ActivityNotFoundException) {
        // No ACTION_SENDTO handler — continue to RFC822 fallback
    }

    // 3) Fallback to ACTION_SEND for email clients
    val fallback = Intent(Intent.ACTION_SEND).apply {
        type = "message/rfc822"
        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(fallback)
    } catch (_: ActivityNotFoundException) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val copied = buildString {
            append(SUPPORT_EMAIL)
            if (subject.isNotBlank()) append("\n").append(subject)
            if (body.isNotBlank()) append("\n").append(body)
        }
        clipboard?.setPrimaryClip(ClipData.newPlainText("Support Message", copied))
        Toast.makeText(
            context,
            "لم يتم العثور على تطبيق بريد — تم نسخ البريد والرسالة",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun copySupportEmail(context: Context) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Support Email", SUPPORT_EMAIL))
    Toast.makeText(context, "تم نسخ البريد الإلكتروني", Toast.LENGTH_SHORT).show()
}
