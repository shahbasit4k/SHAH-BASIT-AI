package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.SupportTicketEntity
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader

@Composable
fun SupportScreen(
    tickets: List<SupportTicketEntity>,
    config: PlatformConfigEntity,
    onSubmitTicket: (category: String, subject: String, description: String, attachmentName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var category by remember { mutableStateOf("SUPPORT_CHAT") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var attachmentName by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker per Google Play policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachmentName = uri.lastPathSegment ?: "screenshot_attached"
        }
    }

    val categories = listOf(
        "SUPPORT_CHAT" to "درخواست پشتیبانی",
        "BUG_REPORT" to "گزارش مشکل",
        "FEATURE_REQUEST" to "پیشنهاد امکانات"
    )

    val faqs = listOf(
        "چگونه فقط با یک پرامپت اپلیکیشن بسازم؟" to "وارد بخش اپ‌ساز شوید، ایده خود را بنویسید، پلتفرم و فرمت خروجی را انتخاب کنید و دکمه ساخت را بزنید.",
        "آیا فایل سورس کامل قابل دانلود است؟" to "بله، از بخش فایل‌های تولیدشده می‌توانید بسته واقعی ZIP تمام کدها، SQL و مستندات را دریافت کنید.",
        "چرا برای هوش مصنوعی زنده نیاز به Firebase است؟" to "در اپلیکیشن‌های اندروید، اتصال امن به مدل‌های Gemini از طریق Firebase AI Logic و App Check انجام می‌شود."
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader(
                title = "پشتیبانی کاربران و ثبت تیکت",
                subtitle = "ثبت درخواست پشتیبانی، گزارش خطا، پیشنهاد امکانات و پرسش‌های متداول"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ثبت تیکت جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { (code, label) ->
                            FilterChip(
                                selected = category == code,
                                onClick = { category = code },
                                label = { Text(label) },
                                modifier = Modifier.testTag("ticket_cat_$code")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("عنوان درخواست") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ticket_subject_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("شرح کامل مشکل یا پیشنهاد") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ticket_description_input")
                    )

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(if (attachmentName.isBlank()) "پیوست تصویر (Photo Picker بدون نیاز به مجوز)" else "پیوست‌شده: $attachmentName")
                    }

                    Button(
                        onClick = {
                            onSubmitTicket(category, subject, description, attachmentName)
                            subject = ""
                            description = ""
                            attachmentName = ""
                        },
                        enabled = subject.isNotBlank() && description.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_ticket_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("ارسال تیکت")
                    }
                }
            }

            if (tickets.isNotEmpty()) {
                Text("تیکت‌های ثبت‌شده شما", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                tickets.forEach { t ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(t.status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(t.description, style = MaterialTheme.typography.bodyMedium)
                            if (t.attachmentName.isNotBlank()) {
                                Text("فایل پیوست: ${t.attachmentName}", style = MaterialTheme.typography.labelSmall)
                            }
                            if (t.adminReply.isNotBlank()) {
                                HorizontalDivider()
                                Text(
                                    text = "پاسخ مدیریت: ${t.adminReply}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("پرسش‌های متداول (FAQ)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    faqs.forEach { (q, a) ->
                        Text(q, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(a, style = MaterialTheme.typography.bodyMedium)
                        HorizontalDivider()
                    }
                    Text("راه‌های مستقیم پشتیبانی:", style = MaterialTheme.typography.labelLarge)
                    KeyValueRow("ایمیل", config.supportEmail)
                    KeyValueRow("شماره تماس", config.supportPhone)
                    KeyValueRow("تلگرام", config.supportTelegram)
                }
            }
        }
    }
}

@Composable
fun FounderScreen(
    config: PlatformConfigEntity,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionHeader(
                title = "معرفی سازنده",
                subtitle = config.founderTitle
            )

            Image(
                painter = painterResource(id = R.drawable.img_founder_avatar_1797187894609),
                contentDescription = config.founderName,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(config.founderName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    KeyValueRow("نام پدر", config.founderFatherName)
                    KeyValueRow("قومیت", config.founderEthnicity)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Text("محل سکونت", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(config.founderLocation, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                    KeyValueRow("عنوان رسمی", config.founderTitle)
                    HorizontalDivider()
                    Text(
                        text = config.founderBio,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun ContactFounderScreen(
    config: PlatformConfigEntity,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = "ارتباط با سازنده",
                subtitle = "اطلاعات رسمی تماس با ${config.founderName} (قابل ویرایش در پنل مدیریت)"
            )

            ContactChannelCard(
                label = "ایمیل رسمی پشتیبانی",
                value = config.supportEmail,
                icon = Icons.Filled.Email,
                actionLabel = "ارسال ایمیل",
                testTag = "contact_email_button",
                onAction = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${config.supportEmail}"))
                    runCatching { context.startActivity(intent) }
                },
                onCopy = { copyToClipboard(context, config.supportEmail) }
            )

            ContactChannelCard(
                label = "شماره تماس",
                value = config.supportPhone,
                icon = Icons.Filled.Call,
                actionLabel = "تماس تلفنی",
                testTag = "contact_phone_button",
                onAction = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${config.supportPhone}"))
                    runCatching { context.startActivity(intent) }
                },
                onCopy = { copyToClipboard(context, config.supportPhone) }
            )

            ContactChannelCard(
                label = "نام کاربری تلگرام",
                value = config.supportTelegram,
                icon = Icons.Filled.Send,
                actionLabel = "باز کردن در تلگرام",
                testTag = "contact_telegram_button",
                onAction = {
                    val handle = config.supportTelegram.removePrefix("@")
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$handle"))
                    runCatching { context.startActivity(intent) }
                },
                onCopy = { copyToClipboard(context, config.supportTelegram) }
            )

            ContactChannelCard(
                label = "کانال رسمی",
                value = config.officialChannel,
                icon = Icons.Filled.Forum,
                actionLabel = "عضویت در کانال",
                testTag = "contact_channel_button",
                onAction = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(config.officialChannel))
                    runCatching { context.startActivity(intent) }
                },
                onCopy = { copyToClipboard(context, config.officialChannel) }
            )
        }
    }
}

@Composable
private fun ContactChannelCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    actionLabel: String,
    testTag: String,
    onAction: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "کپی")
                }
            }
            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(actionLabel)
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText("contact", text))
    Toast.makeText(context, "در حافظه کپی شد", Toast.LENGTH_SHORT).show()
}
