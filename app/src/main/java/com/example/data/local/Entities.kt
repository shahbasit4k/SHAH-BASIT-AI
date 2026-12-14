package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String = "USER", // USER or OWNER
    val telegramUsername: String = "",
    val telegramNumericId: String = "",
    val subscriptionPlan: String = "FREE", // FREE, PRO, VIP, ENTERPRISE
    val subscriptionExpiresAt: Long = 0L,
    val storageUsedKb: Long = 0L,
    val aiTokensUsed: Long = 0L,
    val isBlocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val prompt: String,
    val category: String,
    val targetPlatform: String, // Android, iOS, Cross-Platform, Full-Stack
    val selectedStack: String,
    val outputFormat: String,
    val status: String, // COMPLETED, IN_PROGRESS, NEEDS_EXTERNAL_BUILD
    val currentVersion: Int = 1,
    val securityScore: Int = 92,
    val testsPassed: Int = 12,
    val testsTotal: Int = 12,
    val architectureSummary: String,
    val databaseSchemaSummary: String,
    val backendApiSummary: String,
    val storeReadinessSummary: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "project_versions")
data class ProjectVersionEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val ownerUid: String,
    val versionNumber: Int,
    val changeNote: String,
    val promptSnapshot: String,
    val architectureSnapshot: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_files")
data class GeneratedFileEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val ownerUid: String,
    val fileName: String,
    val relativePath: String,
    val formatTag: String, // Kotlin, Swift, Dart, JS, SQL, JSON, XML, Markdown, Shell
    val content: String,
    val sizeBytes: Long,
    val securityNotes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val projectId: String? = null,
    val sender: String, // USER, AI, VOICE_AI
    val text: String,
    val modelLabel: String = "",
    val highThinkingUsed: Boolean = false,
    val isPlaceholderSample: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val userEmail: String,
    val category: String, // BUG_REPORT, FEATURE_REQUEST, SUPPORT_CHAT, BILLING
    val subject: String,
    val description: String,
    val attachmentName: String = "",
    val status: String = "OPEN", // OPEN, IN_REVIEW, RESOLVED
    val adminReply: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "platform_config")
data class PlatformConfigEntity(
    @PrimaryKey val configKey: String = "singleton",
    val founderName: String = "عبدالباسط انصاری",
    val founderFatherName: String = "عبدالله انصاری",
    val founderEthnicity: String = "ترکمن",
    val founderLocation: String = "ولایت کندز، افغانستان",
    val founderTitle: String = "بنیان‌گذار و سازنده SHAH BASIT AI",
    val founderBio: String = "عبدالباسط انصاری، فرزند عبدالله انصاری، جوانی کوشا و توانا از قوم ترکمن، باشنده ولایت کندز افغانستان است. او با علاقه به تکنولوژی، هوش مصنوعی، برنامه‌نویسی و امنیت سایبری در مسیر ساخت فناوری‌های نوین و ابزارهای هوشمند گام برداشته است.",
    val supportEmail: String = "shahbasit4k@gmail.com",
    val supportPhone: String = "0778124710",
    val supportTelegram: String = "@Pv_Shah_Basit",
    val officialChannel: String = "https://t.me/Lahezat_Kelam",
    val ownerTelegramUsername: String = "@Pv_Shah_Basit",
    val ownerTelegramNumericId: String = "8266296985",
    val activeAiModelsSummary: String = "Gemini 4 Hydrogen, Gemini 4 Carbon (High Thinking), Gemini 4 Neon, Gemini 3.5 Flash Lite, Gemini 4 Live, Gemini 3.8 Flash TTS, Nano Banana 3 (Preview Mode)",
    val globalAnnouncement: String = "به پلتفرم SHAH BASIT AI خوش آمدید. برای فعال‌سازی موتور ابری Gemini و همگام‌سازی Firestore، Firebase را متصل کنید.",
    val updatedAt: Long = System.currentTimeMillis()
)
