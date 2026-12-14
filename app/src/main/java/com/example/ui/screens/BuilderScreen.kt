package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AgentBuildProgress
import com.example.data.ai.AiModelTier
import com.example.data.ai.OutputFormat
import com.example.data.ai.TargetPlatform
import com.example.data.local.ProjectEntity
import com.example.ui.components.AgentPipelineCard
import com.example.ui.components.BrandGradientBadge
import com.example.ui.components.FirebaseRequiredNoticeBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppBuilderScreen(
    buildProgress: AgentBuildProgress?,
    isBuilding: Boolean,
    isPlaceholderAiMode: Boolean,
    activeEditProject: ProjectEntity?,
    onClearEditProject: () -> Unit,
    onStartBuild: (
        prompt: String,
        platform: TargetPlatform,
        outputFormat: OutputFormat,
        modelTier: AiModelTier,
        highThinking: Boolean
    ) -> Unit,
    onOpenGeneratedFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    var promptText by remember(activeEditProject?.id) {
        mutableStateOf(activeEditProject?.prompt ?: "")
    }
    var selectedPlatform by remember { mutableStateOf(TargetPlatform.ANDROID) }
    var selectedFormat by remember { mutableStateOf(OutputFormat.ANDROID_STUDIO_ZIP) }
    var selectedModelTier by remember { mutableStateOf(AiModelTier.HYDROGEN) }
    var highThinking by remember { mutableStateOf(false) }

    val samplePrompts = listOf(
        "یک فروشگاه اینترنتی حرفه‌ای با پنل مدیریت، سبد خرید، درگاه پرداخت، دیتابیس و سیستم ثبت سفارش بساز.",
        "اپلیکیشن پیام‌رسان امن با اتاق گفت‌وگو، پروفایل و رمزنگاری بساز.",
        "اپلیکیشن قرآنی کامل با ترجمه دری/فارسی، تلاوت و نشانه‌گذاری بساز.",
        "سیستم حسابداری و مدیریت مشتریان کسب‌وکار کوچک با گزارش مالی بساز.",
        "اپلیکیشن رزرو نوبت پزشکی و پرونده سلامت بیماران بساز."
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
            BrandGradientBadge(
                title = "ساخت اپلیکیشن فقط با یک پرامپت",
                subtitle = "۱۲ عامل هوشمند از تحلیل و طراحی تا سورس کامل، دیتابیس و آماده‌سازی انتشار"
            )

            if (isPlaceholderAiMode) {
                FirebaseRequiredNoticeBanner()
            }

            if (activeEditProject != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ادامه و ارتقای پروژه: ${activeEditProject.name}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "نسخه فعلی: v${activeEditProject.currentVersion}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        OutlinedButton(onClick = onClearEditProject) {
                            Text("پروژه جدید")
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "۱. ایده یا نیاز نرم‌افزاری خود را بنویسید",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        label = { Text("پرامپت ساخت اپلیکیشن (بدون محدودیت موضوع)") },
                        placeholder = { Text("مثال: یک فروشگاه اینترنتی حرفه‌ای با پنل مدیریت، سبد خرید و دیتابیس بساز...") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("builder_prompt_input")
                    )

                    Text(
                        text = "پیشنهادهای آماده:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        samplePrompts.forEachIndexed { idx, sample ->
                            AssistChip(
                                onClick = { promptText = sample },
                                label = { Text(sample.take(34) + "...") },
                                modifier = Modifier.testTag("builder_sample_chip_$idx")
                            )
                        }
                    }

                    Text(
                        text = "۲. انتخاب پلتفرم هدف",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TargetPlatform.entries.forEach { platform ->
                            FilterChip(
                                selected = selectedPlatform == platform,
                                onClick = { selectedPlatform = platform },
                                label = { Text(platform.labelFa) },
                                modifier = Modifier.testTag("platform_chip_${platform.name}")
                            )
                        }
                    }

                    Text(
                        text = "۳. فرمت خروجی و فناوری",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutputFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = selectedFormat == fmt,
                                onClick = { selectedFormat = fmt },
                                label = { Text(fmt.labelFa) },
                                modifier = Modifier.testTag("format_chip_${fmt.name}")
                            )
                        }
                    }

                    Text(
                        text = "۴. سطح هوش مصنوعی و تفکر عمیق",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AiModelTier.entries.forEach { tier ->
                            FilterChip(
                                selected = selectedModelTier == tier,
                                onClick = {
                                    selectedModelTier = tier
                                    if (tier == AiModelTier.CARBON_HIGH) highThinking = true
                                },
                                label = { Text(tier.displayNameFa) },
                                modifier = Modifier.testTag("model_chip_${tier.name}")
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column {
                                    Text(
                                        text = "حالت تفکر عمیق (High Thinking)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = "استفاده از مدل gemini-4-carbon با ThinkingLevel.HIGH برای معماری پیچیده",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = highThinking,
                                onCheckedChange = {
                                    highThinking = it
                                    if (it) selectedModelTier = AiModelTier.CARBON_HIGH
                                },
                                modifier = Modifier.testTag("builder_high_thinking_switch")
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onStartBuild(
                                promptText,
                                selectedPlatform,
                                selectedFormat,
                                selectedModelTier,
                                highThinking
                            )
                        },
                        enabled = promptText.isNotBlank() && !isBuilding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_build_button")
                    ) {
                        if (isBuilding) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.size(10.dp))
                            Text("۱۲ عامل در حال ساخت پروژه...")
                        } else {
                            Icon(Icons.Filled.RocketLaunch, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text(if (activeEditProject == null) "شروع ساخت خودکار اپلیکیشن" else "ارتقا و تولید نسخه جدید")
                        }
                    }
                }
            }

            if (buildProgress != null) {
                AgentPipelineCard(
                    steps = buildProgress.steps,
                    progressFraction = buildProgress.progressFraction,
                    statusMessage = buildProgress.statusMessage
                )

                val completed = buildProgress.completedDraft
                if (completed != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("build_completed_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = "نتیجه ساخت: ${completed.projectName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(completed.architectureSummary, style = MaterialTheme.typography.bodyMedium)
                            Text("دیتابیس: ${completed.databaseSchemaSummary}", style = MaterialTheme.typography.bodyMedium)
                            Text("امنیت و تست: امتیاز ${completed.securityScore}/100 • ${completed.testsPassed}/${completed.testsTotal} آزمون موفق", style = MaterialTheme.typography.labelLarge)
                            Text(completed.storeReadinessSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Button(
                                onClick = onOpenGeneratedFiles,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_generated_files_button")
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text("مشاهده و دانلود فایل‌های تولیدشده (${completed.files.size} فایل)")
                            }
                        }
                    }
                }
            }
        }
    }
}
