package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MoreHubScreen(
    currentUser: UserEntity?,
    isOwnerVerified: Boolean,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = "امکانات، پشتیبانی و هویت",
                subtitle = "حساب کاربری، اشتراک‌ها، تیکت پشتیبانی، معرفی سازنده و پنل مدیریت"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("حالت تاریک (Dark Mode)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("تغییر پوسته بین حالت تاریک و روشن", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        modifier = Modifier.testTag("theme_toggle_switch")
                    )
                }
            }

            HubNavigationCard(
                title = "مدیریت حساب کاربری",
                subtitle = "${currentUser?.fullName ?: ""} • پلن ${currentUser?.subscriptionPlan ?: "FREE"}",
                icon = Icons.Filled.Person,
                testTag = "hub_account_button",
                onClick = { onNavigate("account") }
            )
            HubNavigationCard(
                title = "اشتراک‌ها و تعرفه‌ها",
                subtitle = "رایگان، حرفه‌ای، ویژه و سازمانی",
                icon = Icons.Filled.WorkspacePremium,
                testTag = "hub_subscriptions_button",
                onClick = { onNavigate("subscriptions") }
            )
            HubNavigationCard(
                title = "پشتیبانی هوشمند و تیکت‌ها",
                subtitle = "ثبت تیکت، گزارش مشکل، پیشنهاد امکانات و پرسش‌های متداول",
                icon = Icons.Filled.SupportAgent,
                testTag = "hub_support_button",
                onClick = { onNavigate("support") }
            )
            HubNavigationCard(
                title = "معرفی سازنده",
                subtitle = "آشنایی با عبدالباسط انصاری، بنیان‌گذار SHAH BASIT AI",
                icon = Icons.Filled.Badge,
                testTag = "hub_founder_button",
                onClick = { onNavigate("founder") }
            )
            HubNavigationCard(
                title = "ارتباط با سازنده",
                subtitle = "ایمیل، شماره تماس، تلگرام و کانال رسمی",
                icon = Icons.Filled.ContactMail,
                testTag = "hub_contact_founder_button",
                onClick = { onNavigate("contact_founder") }
            )
            if (isOwnerVerified) {
                HubNavigationCard(
                    title = "پنل مدیریت مالک (SUPER ADMIN)",
                    subtitle = "مدیریت کاربران، پروژه‌ها، تیکت‌ها، اشتراک‌ها و تنظیمات",
                    icon = Icons.Filled.AdminPanelSettings,
                    testTag = "hub_admin_panel_button",
                    onClick = { onNavigate("admin_panel") }
                )
            }
        }
    }
}

@Composable
private fun HubNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun AccountScreen(
    user: UserEntity?,
    projectCount: Int,
    fileCount: Int,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onLogout: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader(
                title = "مدیریت حساب کاربری",
                subtitle = "پروفایل اختصاصی، میزان مصرف منابع و تنظیمات شخصی"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KeyValueRow("نام کامل", user?.fullName ?: "-")
                    KeyValueRow("ایمیل", user?.email ?: "-")
                    KeyValueRow("نقش حساب", if (user?.role == "OWNER") "OWNER / SUPER ADMIN" else "کاربر")
                    KeyValueRow("پلن اشتراک", user?.subscriptionPlan ?: "FREE")
                    if ((user?.subscriptionExpiresAt ?: 0L) > 0L) {
                        val df = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                        KeyValueRow("تاریخ انقضا", df.format(Date(user!!.subscriptionExpiresAt)))
                    }
                    HorizontalDivider()
                    KeyValueRow("تعداد پروژه‌ها", projectCount.toString())
                    KeyValueRow("تعداد فایل‌های تولیدشده", fileCount.toString())
                    KeyValueRow("مصرف توکن AI", "${user?.aiTokensUsed ?: 0L} توکن")
                    KeyValueRow("فضای ذخیره‌سازی", "${user?.storageUsedKb ?: 0L} KB")
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تم تاریک (Dark Mode)", style = MaterialTheme.typography.titleMedium)
                    Switch(checked = isDarkTheme, onCheckedChange = onToggleDarkTheme)
                }
            }

            Button(
                onClick = onOpenSubscriptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("account_manage_subscription_button")
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("مدیریت اشتراک")
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("account_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.size(8.dp))
                Text("خروج از حساب", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private data class PlanSpec(
    val code: String,
    val titleFa: String,
    val priceLabel: String,
    val appLimit: String,
    val aiQuota: String,
    val storage: String
)

@Composable
fun SubscriptionsScreen(
    currentPlan: String,
    onSelectPlan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val plans = listOf(
        PlanSpec("FREE", "رایگان", "۰ افغانی / ماه", "تا ۳ پروژه در ماه", "محدود (پیشنمایش)", "۵۰ مگابایت"),
        PlanSpec("PRO", "حرفه‌ای", "نیازمند درگاه پرداخت", "تا ۲۵ پروژه در ماه", "استاندارد + تحلیل کد", "۲ گیگابایت"),
        PlanSpec("VIP", "ویژه", "نیازمند درگاه پرداخت", "نامحدود", "اولویت بالا + High Thinking", "۱۰ گیگابایت"),
        PlanSpec("ENTERPRISE", "سازمانی", "نیازمند درگاه پرداخت", "نامحدود تیمی", "تمام مدل‌ها و API اختصاصی", "۵۰ گیگابایت")
    )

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
                title = "اشتراک‌ها و پلن‌های پلتفرم",
                subtitle = "رایگان، حرفه‌ای، ویژه و سازمانی"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "توجه شفاف: پرداخت آنلاین واقعی تا زمان اتصال و آزمایش درگاه پرداخت معتبر غیرفعال است. مالک پلتفرم می‌تواند اشتراک‌های ویژه را به‌صورت دستی در پنل مدیریت فعال کند.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            plans.forEach { plan ->
                val isCurrent = currentPlan == plan.code
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("plan_card_${plan.code}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "پلن ${plan.titleFa} (${plan.code})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (isCurrent) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "پلن فعال", tint = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                        KeyValueRow("تعرفه", plan.priceLabel)
                        KeyValueRow("ساخت اپلیکیشن", plan.appLimit)
                        KeyValueRow("سهمیه هوش مصنوعی", plan.aiQuota)
                        KeyValueRow("فضای ذخیره‌سازی", plan.storage)

                        Button(
                            onClick = { onSelectPlan(plan.code) },
                            enabled = !isCurrent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_plan_${plan.code}")
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isCurrent) "پلن فعلی شما" else if (plan.code == "FREE") "انتخاب پلن رایگان" else "ثبت درخواست پلن ${plan.titleFa}")
                        }
                    }
                }
            }
        }
    }
}
