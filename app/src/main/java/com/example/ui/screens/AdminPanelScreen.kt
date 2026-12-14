package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.GeneratedFileEntity
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserEntity
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    isOwnerVerified: Boolean,
    users: List<UserEntity>,
    projects: List<ProjectEntity>,
    files: List<GeneratedFileEntity>,
    tickets: List<SupportTicketEntity>,
    config: PlatformConfigEntity,
    onToggleBlockUser: (String, Boolean) -> Unit,
    onSetUserPlan: (String, String) -> Unit,
    onReplyTicket: (String, String, String) -> Unit,
    onSaveConfig: (PlatformConfigEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOwnerVerified) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "دسترسی محدود به مالک اصلی (OWNER / SUPER ADMIN)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "فقط مالک تأییدشده پلتفرم مجاز به مشاهده و مدیریت پنل است.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var adminTab by remember { mutableIntStateOf(0) } // 0: Dashboard, 1: Users, 2: Tickets, 3: Config

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = "پنل مدیریت مالک اصلی",
                subtitle = "OWNER: ${config.ownerTelegramUsername} (${config.ownerTelegramNumericId})"
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf("داشبورد", "کاربران", "تیکت‌ها", "تنظیمات")
                tabs.forEachIndexed { idx, title ->
                    SegmentedButton(
                        selected = adminTab == idx,
                        onClick = { adminTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("admin_tab_$idx")
                    ) {
                        Text(title)
                    }
                }
            }

            when (adminTab) {
                0 -> {
                    val activeUsers = users.count { !it.isBlocked }
                    val blockedUsers = users.count { it.isBlocked }
                    val apkPrepCount = projects.count { it.outputFormat.contains("APK") || it.outputFormat.contains("Android") }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("آمار واقعی دیتابیس محلی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    KeyValueRow("کل کاربران ثبت‌شده", users.size.toString())
                                    KeyValueRow("کاربران فعال", activeUsers.toString())
                                    KeyValueRow("کاربران مسدودشده", blockedUsers.toString())
                                    KeyValueRow("تعداد کل پروژه‌ها", projects.size.toString())
                                    KeyValueRow("فایل‌های تولیدشده", files.size.toString())
                                    KeyValueRow("پیکربندی‌های APK/AAB اندروید", apkPrepCount.toString())
                                    KeyValueRow("کل تیکت‌های پشتیبانی", tickets.size.toString())
                                }
                            }
                        }
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("مدل‌ها، سرورها و وضعیت زیرساخت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("مدل‌های پیکربندی‌شده: ${config.activeAiModelsSummary}", style = MaterialTheme.typography.bodyMedium)
                                    Text("وضعیت Firebase AI Logic / Firestore: غیرفعال (کاربر اتصال Firebase را نپذیرفته است)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                                    Text("وضعیت دیتابیس محلی: Room SQLite فعال و پایدار", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(users, key = { it.uid }) { usr ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    KeyValueRow("نام", usr.fullName)
                                    KeyValueRow("ایمیل", usr.email)
                                    KeyValueRow("نقش", usr.role)
                                    KeyValueRow("وضعیت", if (usr.isBlocked) "مسدود" else "فعال")
                                    KeyValueRow("پلن", usr.subscriptionPlan)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("FREE", "PRO", "VIP", "ENTERPRISE").forEach { plan ->
                                            FilterChip(
                                                selected = usr.subscriptionPlan == plan,
                                                onClick = { onSetUserPlan(usr.uid, plan) },
                                                label = { Text(plan) }
                                            )
                                        }
                                    }
                                    if (usr.role != "OWNER") {
                                        OutlinedButton(
                                            onClick = { onToggleBlockUser(usr.uid, !usr.isBlocked) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (usr.isBlocked) "رفع انسداد کاربر" else "مسدود کردن کاربر")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(tickets, key = { it.id }) { ticket ->
                            var replyText by remember(ticket.id) { mutableStateOf(ticket.adminReply) }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    KeyValueRow("موضوع", ticket.subject)
                                    KeyValueRow("فرستنده", ticket.userEmail)
                                    KeyValueRow("وضعیت", ticket.status)
                                    Text(ticket.description, style = MaterialTheme.typography.bodyMedium)
                                    OutlinedTextField(
                                        value = replyText,
                                        onValueChange = { replyText = it },
                                        label = { Text("پاسخ مدیریت") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onReplyTicket(ticket.id, "RESOLVED", replyText) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("ثبت پاسخ و بستن تیکت")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    var founderBio by remember(config.updatedAt) { mutableStateOf(config.founderBio) }
                    var email by remember(config.updatedAt) { mutableStateOf(config.supportEmail) }
                    var phone by remember(config.updatedAt) { mutableStateOf(config.supportPhone) }
                    var telegram by remember(config.updatedAt) { mutableStateOf(config.supportTelegram) }
                    var channel by remember(config.updatedAt) { mutableStateOf(config.officialChannel) }
                    var announcement by remember(config.updatedAt) { mutableStateOf(config.globalAnnouncement) }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("ویرایش اطلاعات سازنده و تماس", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = { Text("ایمیل پشتیبانی") },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("شماره تماس") },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = telegram,
                                        onValueChange = { telegram = it },
                                        label = { Text("نام کاربری تلگرام") },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_telegram_input")
                                    )
                                    OutlinedTextField(
                                        value = channel,
                                        onValueChange = { channel = it },
                                        label = { Text("لینک کانال رسمی") },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_channel_input")
                                    )
                                    OutlinedTextField(
                                        value = founderBio,
                                        onValueChange = { founderBio = it },
                                        label = { Text("متن معرفی سازنده") },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = announcement,
                                        onValueChange = { announcement = it },
                                        label = { Text("اعلان عمومی پلتفرم") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onSaveConfig(
                                                config.copy(
                                                    supportEmail = email.trim(),
                                                    supportPhone = phone.trim(),
                                                    supportTelegram = telegram.trim(),
                                                    officialChannel = channel.trim(),
                                                    founderBio = founderBio.trim(),
                                                    globalAnnouncement = announcement.trim()
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("admin_save_config_button")
                                    ) {
                                        Icon(Icons.Filled.Save, contentDescription = null)
                                        Spacer(Modifier.size(8.dp))
                                        Text("ذخیره تنظیمات در دیتابیس")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
