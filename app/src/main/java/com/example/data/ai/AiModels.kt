package com.example.data.ai

import androidx.annotation.DrawableRes

enum class AiModelTier(
    val id: String,
    val displayNameFa: String,
    val descriptionFa: String
) {
    HYDROGEN(
        id = "gemini-4-hydrogen",
        displayNameFa = "Gemini 4 Hydrogen (متعادل و سریع)",
        descriptionFa = "مدل عمومی پیش‌فرض برای طراحی، کدنویسی و تحلیل"
    ),
    CARBON_HIGH(
        id = "gemini-4-carbon",
        displayNameFa = "Gemini 4 Carbon (استدلال عمیق)",
        descriptionFa = "استدلال عمیق و معماری پیچیده با ThinkingLevel.HIGH"
    ),
    NEON(
        id = "gemini-4-neon",
        displayNameFa = "Gemini 4 Neon (تعاملی پیشرفته)",
        descriptionFa = "مناسب برای جریان‌های تعاملی و چندمرحله‌ای"
    ),
    FLASH_LITE(
        id = "gemini-3.5-flash-lite",
        displayNameFa = "Gemini 3.5 Flash Lite (فوق‌سریع)",
        descriptionFa = "پاسخ‌گویی سریع برای کارهای سبک و خلاصه‌سازی"
    )
}

enum class TargetPlatform(val labelFa: String, val stackDefault: String) {
    ANDROID("اندروید (Android)", "Kotlin + Jetpack Compose + Material 3"),
    IOS("آیفون (iOS)", "Swift + SwiftUI (آماده انتقال به Xcode)"),
    CROSS_PLATFORM("چندپلتفرمی (Cross-Platform)", "Flutter / React Native"),
    WEB_FULLSTACK("وب و بک‌اند (Full-Stack)", "HTML/CSS/JS + Node.js + PostgreSQL")
}

enum class OutputFormat(val labelFa: String, val extensionHint: String) {
    ANDROID_STUDIO_ZIP("پروژه کامل Android Studio (ZIP)", ".zip"),
    KOTLIN_COMPOSE("سورس Kotlin / Jetpack Compose", ".kt"),
    JAVA_ANDROID("سورس Java Android", ".java"),
    FLUTTER("پروژه Flutter", ".dart"),
    REACT_NATIVE("پروژه React Native", ".tsx"),
    SWIFT_UI_XCODE("پروژه Swift / SwiftUI (آماده Xcode)", ".swift"),
    WEB_BUNDLE("بسته HTML / CSS / JS / SQL / Backend", ".zip"),
    APK_AAB_PREP("پیکربندی Release APK / AAB (نیازمند Build Server)", ".gradle.kts")
}

enum class ImageResolution(val label: String, val pixels: String) {
    SIZE_1K("1K", "1024×1024"),
    SIZE_2K("2K", "2048×2048"),
    SIZE_4K("4K", "4096×4096")
}

enum class AgentRole(
    val order: Int,
    val titleEn: String,
    val titleFa: String
) {
    PROJECT_MANAGER(1, "AI Project Manager", "مدیر کل پروژه"),
    ANALYST(2, "AI Analyst", "تحلیل‌گر نیازمندی‌ها"),
    UI_DESIGNER(3, "AI UI Designer", "طراح رابط کاربری"),
    ANDROID_DEV(4, "AI Android Developer", "برنامه‌نویس اندروید"),
    IOS_DEV(5, "AI iOS Developer", "برنامه‌نویس iOS"),
    BACKEND_DEV(6, "AI Backend Developer", "توسعه‌دهنده Backend"),
    DB_ENGINEER(7, "AI Database Engineer", "مهندس دیتابیس"),
    API_ENGINEER(8, "AI API Engineer", "مهندس اتصال API"),
    SECURITY_ENGINEER(9, "AI Security Engineer", "مهندس امنیت و اسکن"),
    TESTER(10, "AI Tester", "آزمایش‌گر خودکار"),
    BUILD_ENGINEER(11, "AI Build Engineer", "مهندس کامپایل و Build"),
    RELEASE_MANAGER(12, "AI Release Manager", "مدیر آماده‌سازی انتشار")
}

data class AgentStepState(
    val role: AgentRole,
    val isCompleted: Boolean,
    val isActive: Boolean,
    val outputSummary: String
)

data class GeneratedArtifactSpec(
    val fileName: String,
    val relativePath: String,
    val formatTag: String,
    val content: String,
    val securityNotes: String
)

data class CompletedProjectDraft(
    val projectName: String,
    val category: String,
    val selectedStack: String,
    val architectureSummary: String,
    val databaseSchemaSummary: String,
    val backendApiSummary: String,
    val storeReadinessSummary: String,
    val securityScore: Int,
    val testsPassed: Int,
    val testsTotal: Int,
    val files: List<GeneratedArtifactSpec>,
    val isPlaceholderSample: Boolean
)

data class AgentBuildProgress(
    val steps: List<AgentStepState>,
    val progressFraction: Float,
    val statusMessage: String,
    val completedDraft: CompletedProjectDraft? = null
)

data class AiChatResponse(
    val text: String,
    val modelUsed: String,
    val highThinkingUsed: Boolean,
    val isPlaceholderSample: Boolean,
    val notice: String
)

data class AiVoiceTurnResponse(
    val transcriptReply: String,
    val modelLabel: String,
    val isPlaceholderSample: Boolean,
    val notice: String
)

data class AiTtsResult(
    val statusMessage: String,
    val modelLabel: String,
    val isPlaceholderSample: Boolean,
    val notice: String
)

data class AiImageResult(
    val prompt: String,
    val resolution: ImageResolution,
    val modelLabel: String,
    val isPlaceholderSample: Boolean,
    val notice: String,
    @DrawableRes val sampleDrawableRes: Int
)
