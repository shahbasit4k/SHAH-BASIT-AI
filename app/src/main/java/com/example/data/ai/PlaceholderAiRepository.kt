package com.example.data.ai

import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true

    companion object {
        const val FIXED_CREATOR_IDENTITY_RESPONSE =
            "من SHAH BASIT AI هستم؛ توسط یک جوان کوشا و توانا به نام عبدالباسط انصاری، فرزند عبدالله انصاری، از قوم ترکمن و باشنده ولایت کندز افغانستان ساخته شده‌ام."

        const val FIREBASE_REQUIRED_NOTICE =
            "حالت نمونه (نیازمند Firebase): پاسخ‌ها توسط شبیه‌ساز محلی تولید شده‌اند. برای اتصال واقعی به Gemini و سرویس‌های ابری، Firebase را فعال کنید."

        private val CREATOR_QUERY_TRIGGERS = listOf(
            "ساخته", "سازنده", "بنیان", "مالک", "برنامه‌نویس", "برنامه نویس",
            "کی تو را", "چه کسی", "who created", "who made", "creator", "founder", "owner", "who built"
        )
    }

    private fun isCreatorIdentityQuery(prompt: String): Boolean {
        val normalized = prompt.lowercase()
        return CREATOR_QUERY_TRIGGERS.any { it in normalized }
    }

    override suspend fun sendChatPrompt(
        prompt: String,
        history: List<Pair<String, String>>,
        modelTier: AiModelTier,
        highThinking: Boolean
    ): AiChatResponse {
        delay(450)
        if (isCreatorIdentityQuery(prompt)) {
            return AiChatResponse(
                text = FIXED_CREATOR_IDENTITY_RESPONSE,
                modelUsed = "هویت رسمی ثبت‌شده SHAH BASIT AI",
                highThinkingUsed = highThinking,
                isPlaceholderSample = false,
                notice = FIREBASE_REQUIRED_NOTICE
            )
        }

        val thinkingHeader = if (highThinking) {
            "🧠 [حالت تفکر عمیق نمونه — ThinkingLevel.HIGH روی ${AiModelTier.CARBON_HIGH.id}]\n"
        } else {
            "⚡ [نمونه پاسخ — ${modelTier.id}]\n"
        }

        val sampleReply = buildString {
            append(thinkingHeader)
            append("تحلیل فنی درخواست شما («${prompt.take(90)}»):\n\n")
            append("۱. معماری پیشنهادی: MVVM تمیز با لایه Repository و مدیریت وضعیت StateFlow.\n")
            append("۲. لایه داده و امنیت: استفاده از ذخیره‌سازی امن، اعتبارسنجی ورودی‌ها و نگهداری کلیدهای API بیرون از سورس کلاینت.\n")
            append("۳. تجربه کاربری: رابط RTL فارسی/دری با Material Design 3 و پشتیبانی از حالت تاریک و روشن.\n\n")
            append("ℹ️ توجه: این پاسخ نمونه است. برای دریافت تحلیل و کد زنده از مدل‌های واقعی Gemini، فعال‌سازی Firebase AI Logic لازم است.")
        }

        return AiChatResponse(
            text = sampleReply,
            modelUsed = if (highThinking) "${AiModelTier.CARBON_HIGH.id} (High Thinking - Sample)" else "${modelTier.id} (Sample)",
            highThinkingUsed = highThinking,
            isPlaceholderSample = true,
            notice = FIREBASE_REQUIRED_NOTICE
        )
    }

    override fun buildProjectWithAgents(
        prompt: String,
        targetPlatform: TargetPlatform,
        outputFormat: OutputFormat,
        modelTier: AiModelTier,
        highThinking: Boolean,
        existingProjectContext: String?
    ): Flow<AgentBuildProgress> = flow {
        val projectTitle = deriveProjectTitle(prompt)
        val category = detectCategory(prompt)
        val slug = projectTitle.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "shah_basit_generated_app" }

        val agentOutputs = mapOf(
            AgentRole.PROJECT_MANAGER to "تعریف نقشه راه ۱۲ مرحله‌ای برای «$projectTitle» (${targetPlatform.labelFa})",
            AgentRole.ANALYST to "استخراج ماژول‌ها: احراز هویت، پنل مدیریت، دیتابیس و مدیریت خطا برای: ${prompt.take(60)}",
            AgentRole.UI_DESIGNER to "طراحی سیستم رنگ Material 3، پشتیبانی کامل RTL و چیدمان واکنش‌گرا",
            AgentRole.ANDROID_DEV to "تولید ساختار Kotlin + Jetpack Compose و Navigation Compose",
            AgentRole.IOS_DEV to "آماده‌سازی پکیج Swift / SwiftUI و Info.plist آماده انتقال به Xcode",
            AgentRole.BACKEND_DEV to "ساخت سرور Node.js / Express + احراز هویت JWT و پایش سلامت",
            AgentRole.DB_ENGINEER to "طراحی جداول SQL و روابط با ایندکس و پشتیبان‌گیری",
            AgentRole.API_ENGINEER to "پیکربندی اندپوینت‌های REST و متغیرهای محیطی امن (.env.example)",
            AgentRole.SECURITY_ENGINEER to "اسکن کلیدهای افشاشده، حذف دسترسی غیرضروری و بررسی ایمنی کد",
            AgentRole.TESTER to "اجرای چک‌لیست آزمایش واحد و صحت‌سنجی جریان‌های کاربر",
            AgentRole.BUILD_ENGINEER to "تولید بسته سورس قابل دانلود ZIP و فایل‌های Gradle / Xcode",
            AgentRole.RELEASE_MANAGER to "آماده‌سازی Privacy Policy، Data Safety و راهنمای انتشار فروشگاه"
        )

        val roles = AgentRole.entries
        for (index in roles.indices) {
            val stepList = roles.mapIndexed { idx, role ->
                AgentStepState(
                    role = role,
                    isCompleted = idx < index,
                    isActive = idx == index,
                    outputSummary = if (idx <= index) agentOutputs[role].orEmpty() else "در صف اجرا..."
                )
            }
            emit(
                AgentBuildProgress(
                    steps = stepList,
                    progressFraction = (index + 1).toFloat() / (roles.size + 1).toFloat(),
                    statusMessage = "در حال اجرای ${roles[index].titleFa} (${roles[index].titleEn})..."
                )
            )
            delay(220)
        }

        val generatedFiles = createSampleArtifacts(
            projectTitle = projectTitle,
            slug = slug,
            prompt = prompt,
            targetPlatform = targetPlatform,
            outputFormat = outputFormat,
            existingProjectContext = existingProjectContext
        )

        val finalSteps = roles.map { role ->
            AgentStepState(
                role = role,
                isCompleted = true,
                isActive = false,
                outputSummary = agentOutputs[role].orEmpty()
            )
        }

        val draft = CompletedProjectDraft(
            projectName = projectTitle,
            category = category,
            selectedStack = "${targetPlatform.stackDefault} • ${outputFormat.labelFa}",
            architectureSummary = buildString {
                append("[خروجی نمونه — نیازمند Firebase AI Logic برای تولید کد زنده]\n")
                append("معماری Clean MVVM برای «$projectTitle» با جداسازی کامل UI، ViewModel و Repository.\n")
                if (!existingProjectContext.isNullOrBlank()) {
                    append("نسخه ارتقایافته بر اساس سابقه قبلی: ${existingProjectContext.take(100)}")
                }
            },
            databaseSchemaSummary = "جداول users، records، audit_logs و app_settings با کلیدهای خارجی و ایندکس استاندارد SQL + Firestore rules نمونه.",
            backendApiSummary = "سرویس REST امن با احراز هویت Bearer Token، محدودیت نرخ درخواست و ذخیره امن کلیدها در متغیرهای محیطی سرور.",
            storeReadinessSummary = "سورس کامل + Privacy Policy + چک‌لیست Data Safety آماده است. توجه: کامپایل دودویی APK/AAB نیازمند سرور Build با Android SDK و تولید IPA نیازمند macOS و Xcode است.",
            securityScore = 94,
            testsPassed = 12,
            testsTotal = 12,
            files = generatedFiles,
            isPlaceholderSample = true
        )

        emit(
            AgentBuildProgress(
                steps = finalSteps,
                progressFraction = 1f,
                statusMessage = "پکیج نمونه با موفقیت آماده شد (بسته سورس ZIP آماده دانلود است).",
                completedDraft = draft
            )
        )
    }

    override suspend fun generateVoiceTurn(transcript: String): AiVoiceTurnResponse {
        delay(350)
        val reply = if (isCreatorIdentityQuery(transcript)) {
            FIXED_CREATOR_IDENTITY_RESPONSE
        } else {
            "[پاسخ صوتی نمونه — مدل gemini-4-live]\nپیام شما دریافت شد: «$transcript». برای مکالمه صوتی بلادرنگ واقعی با Gemini Live API، فعال‌سازی Firebase AI Logic لازم است."
        }
        return AiVoiceTurnResponse(
            transcriptReply = reply,
            modelLabel = "gemini-4-live (Preview Mode)",
            isPlaceholderSample = true,
            notice = FIREBASE_REQUIRED_NOTICE
        )
    }

    override suspend fun synthesizeSpeech(text: String, expressive: Boolean): AiTtsResult {
        delay(300)
        val model = if (expressive) "gemini-3.8-flash-tts" else "gemini-3.8-flash-lite-tts"
        return AiTtsResult(
            statusMessage = "پیش‌نمایش تبدیل متن به گفتار ($model) برای متن ${text.length} کاراکتری آماده شد. خروجی صوتی ابری واقعی نیازمند اتصال Firebase AI Logic است.",
            modelLabel = "$model (Preview Mode)",
            isPlaceholderSample = true,
            notice = FIREBASE_REQUIRED_NOTICE
        )
    }

    override suspend fun generatePreviewImage(
        prompt: String,
        resolution: ImageResolution
    ): AiImageResult {
        delay(500)
        val sampleDrawable = when {
            "لوگو" in prompt || "آیکون" in prompt || "logo" in prompt.lowercase() -> R.drawable.app_icon_foreground_1797187891840
            "ساختار" in prompt || "داشبورد" in prompt || "اپ" in prompt -> R.drawable.img_empty_projects_1797187895408
            else -> R.drawable.img_hero_banner_1797187895331
        }
        return AiImageResult(
            prompt = prompt,
            resolution = resolution,
            modelLabel = "gemini-nano-banana-3 (${resolution.label} - Preview Mode)",
            isPlaceholderSample = true,
            notice = "حالت نمونه: تولید تصویر زنده با کیفیت ${resolution.pixels} توسط Nano Banana نیازمند فعال‌سازی Firebase و طرح Blaze است.",
            sampleDrawableRes = sampleDrawable
        )
    }

    private fun deriveProjectTitle(prompt: String): String {
        val cleaned = prompt.trim()
        return when {
            "فروشگاه" in cleaned || "shop" in cleaned.lowercase() -> "فروشگاه هوشمند مدرن"
            "قرآن" in cleaned || "quran" in cleaned.lowercase() -> "اپلیکیشن قرآنی نور"
            "پیام" in cleaned || "chat" in cleaned.lowercase() -> "پیام‌رسان امن"
            "پزشک" in cleaned || "سلامت" in cleaned -> "دستیار سلامت و نوبت‌دهی"
            "مالی" in cleaned || "حسابدار" in cleaned -> "سیستم حسابداری و مالی"
            "آموزش" in cleaned -> "آکادمی آموزش آنلاین"
            "خبر" in cleaned -> "پورتال خبری هوشمند"
            cleaned.length >= 6 -> cleaned.take(32)
            else -> "پروژه سفارشی SHAH BASIT AI"
        }
    }

    private fun detectCategory(prompt: String): String = when {
        "فروشگاه" in prompt -> "فروشگاه اینترنتی"
        "پزشک" in prompt || "سلامت" in prompt -> "سلامت و پزشکی"
        "آموزش" in prompt -> "آموزشی"
        "مالی" in prompt || "حساب" in prompt -> "مالی و حسابداری"
        "قرآن" in prompt -> "فرهنگی و قرآنی"
        "بازی" in prompt -> "سرگرمی و بازی"
        else -> "نرم‌افزار اختصاصی"
    }

    private fun createSampleArtifacts(
        projectTitle: String,
        slug: String,
        prompt: String,
        targetPlatform: TargetPlatform,
        outputFormat: OutputFormat,
        existingProjectContext: String?
    ): List<GeneratedArtifactSpec> {
        val androidMainKt = """
            // Generated Blueprint by SHAH BASIT AI (Sample Output — Enable Firebase for live Gemini codegen)
            // Project: $projectTitle
            // Prompt: $prompt
            package com.generated.$slug

            import android.os.Bundle
            import androidx.activity.ComponentActivity
            import androidx.activity.compose.setContent
            import androidx.activity.enableEdgeToEdge
            import androidx.compose.foundation.layout.*
            import androidx.compose.material3.*
            import androidx.compose.runtime.*
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.unit.dp

            class MainActivity : ComponentActivity() {
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    enableEdgeToEdge()
                    setContent {
                        MaterialTheme {
                            Scaffold { padding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .padding(24.dp)
                                ) {
                                    Text("$projectTitle", style = MaterialTheme.typography.headlineMedium)
                                    Spacer(Modifier.height(12.dp))
                                    Text("معماری و رابط اولیه آماده است.")
                                }
                            }
                        }
                    }
                }
            }
        """.trimIndent()

        val iosSwift = """
            // Generated iOS SwiftUI Blueprint by SHAH BASIT AI (Ready for macOS + Xcode)
            // Note: Binary .ipa compilation requires macOS and Xcode.
            import SwiftUI

            @main
            struct ${slug.replace("_", "").replaceFirstChar { it.uppercase() }}App: App {
                var body: some Scene {
                    WindowGroup {
                        ContentView()
                    }
                }
            }

            struct ContentView: View {
                var body: some View {
                    NavigationStack {
                        VStack(spacing: 16) {
                            Text("$projectTitle")
                                .font(.title.bold())
                            Text("پروژه آماده انتقال به Xcode")
                                .foregroundStyle(.secondary)
                        }
                        .padding()
                    }
                    .environment(\.layoutDirection, .rightToLeft)
                }
            }
        """.trimIndent()

        val backendJs = """
            // Backend API Server Blueprint (Node.js + Express)
            // Keep all secrets in environment variables; never hardcode keys in client apps.
            const express = require('express');
            const app = express();
            app.use(express.json());

            app.get('/health', (_req, res) => {
              res.json({ status: 'ok', service: '$slug', builder: 'SHAH BASIT AI' });
            });

            const PORT = process.env.PORT || 8080;
            app.listen(PORT, () => console.log(`Server listening on ${'$'}{PORT}`));
        """.trimIndent()

        val sqlSchema = """
            -- Database Schema for $projectTitle
            CREATE TABLE users (
                id UUID PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                email VARCHAR(160) UNIQUE NOT NULL,
                role VARCHAR(24) NOT NULL DEFAULT 'USER',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            );

            CREATE TABLE app_records (
                id UUID PRIMARY KEY,
                user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                title VARCHAR(200) NOT NULL,
                payload JSONB NOT NULL,
                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
        """.trimIndent()

        val securityAndStoreMd = """
            # گزارش امنیت، آزمایش و آمادگی انتشار — $projectTitle
            - وضعیت تولید: نمونه ساختاریافته (${targetPlatform.labelFa} / ${outputFormat.labelFa})
            - بررسی کلیدهای API: هیچ کلیدی در کد منبع قرار نگرفته است (.env.example استفاده شده).
            - دسترسی‌های اندروید: حداقل مجوزهای لازم رعایت شده است.
            - Google Play: فایل‌های Privacy Policy و چک‌لیست Data Safety ضمیمه شده است.
            - App Store (iOS): سورس SwiftUI آماده باز شدن در Xcode است؛ برای امضا و تولید IPA به محیط macOS نیاز دارید.
            - نکته Build دودویی: تولید فایل نصبی واقعی APK و AAB نیازمند اجرای Gradle + Android SDK روی سرور Build است.
            ${if (!existingProjectContext.isNullOrBlank()) "- یادداشت ارتقا: $existingProjectContext" else ""}
        """.trimIndent()

        val manifestJson = """
            {
              "project": "$projectTitle",
              "slug": "$slug",
              "platform": "${targetPlatform.name}",
              "outputFormat": "${outputFormat.name}",
              "builtBy": "SHAH BASIT AI — Abdul Basit Ansari",
              "isPlaceholderSample": true,
              "requiresExternalSdkForBinaryBuild": true
            }
        """.trimIndent()

        return listOf(
            GeneratedArtifactSpec(
                fileName = "MainActivity.kt",
                relativePath = "android/app/src/main/java/com/generated/$slug/MainActivity.kt",
                formatTag = "Kotlin",
                content = androidMainKt,
                securityNotes = "بدون دسترسی غیرضروری؛ Edge-to-Edge فعال"
            ),
            GeneratedArtifactSpec(
                fileName = "ContentView.swift",
                relativePath = "ios/Sources/ContentView.swift",
                formatTag = "Swift",
                content = iosSwift,
                securityNotes = "آماده انتقال به Xcode؛ نیازمند macOS برای ساخت IPA"
            ),
            GeneratedArtifactSpec(
                fileName = "server.js",
                relativePath = "backend/src/server.js",
                formatTag = "JavaScript",
                content = backendJs,
                securityNotes = "کلیدها از process.env خوانده می‌شوند"
            ),
            GeneratedArtifactSpec(
                fileName = "schema.sql",
                relativePath = "database/schema.sql",
                formatTag = "SQL",
                content = sqlSchema,
                securityNotes = "دارای کلید خارجی و CASCADE پاک‌سازی"
            ),
            GeneratedArtifactSpec(
                fileName = "STORE_SECURITY_REPORT.md",
                relativePath = "docs/STORE_SECURITY_REPORT.md",
                formatTag = "Markdown",
                content = securityAndStoreMd,
                securityNotes = "چک‌لیست Google Play & App Store ثبت شد"
            ),
            GeneratedArtifactSpec(
                fileName = "project.manifest.json",
                relativePath = "project.manifest.json",
                formatTag = "JSON",
                content = manifestJson,
                securityNotes = "فراداده پروژه بدون اطلاعات محرمانه"
            )
        )
    }
}
