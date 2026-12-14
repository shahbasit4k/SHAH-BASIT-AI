package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.ai.CompletedProjectDraft
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.GeneratedFileEntity
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectVersionEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PlatformRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: SettingsDataStore
) {
    companion object {
        // Server/Repository-side immutable Owner identity verification constants
        const val OWNER_TELEGRAM_USERNAME = "@Pv_Shah_Basit"
        const val OWNER_TELEGRAM_NUMERIC_ID = "8266296985"
        const val OWNER_EMAIL = "shahbasit4k@gmail.com"
    }

    val activeUid: Flow<String?> = prefs.activeUid
    val isDarkTheme: Flow<Boolean> = prefs.isDarkTheme
    val isOwnerVerified: Flow<Boolean> = prefs.isOwnerVerified

    val platformConfig: Flow<PlatformConfigEntity> =
        db.platformConfigDao().observeConfig().map { it ?: PlatformConfigEntity() }

    suspend fun ensureInitialized() {
        if (db.platformConfigDao().getConfig() == null) {
            db.platformConfigDao().upsertConfig(PlatformConfigEntity())
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        prefs.setDarkTheme(enabled)
    }

    fun observeUser(uid: String): Flow<UserEntity?> = db.userDao().observeUser(uid)

    fun observeAllUsers(): Flow<List<UserEntity>> = db.userDao().observeAllUsers()

    fun observeProjects(uid: String): Flow<List<ProjectEntity>> =
        db.projectDao().observeProjectsForUser(uid)

    fun observeAllProjects(): Flow<List<ProjectEntity>> = db.projectDao().observeAllProjects()

    fun observeProjectVersions(projectId: String): Flow<List<ProjectVersionEntity>> =
        db.projectDao().observeVersions(projectId)

    fun observeFilesForUser(uid: String): Flow<List<GeneratedFileEntity>> =
        db.generatedFileDao().observeFilesForUser(uid)

    fun observeFilesForProject(projectId: String): Flow<List<GeneratedFileEntity>> =
        db.generatedFileDao().observeFilesForProject(projectId)

    fun observeAllFiles(): Flow<List<GeneratedFileEntity>> =
        db.generatedFileDao().observeAllFiles()

    fun observeChatMessages(uid: String): Flow<List<ChatMessageEntity>> =
        db.chatDao().observeMessagesForUser(uid)

    fun observeTicketsForUser(uid: String): Flow<List<SupportTicketEntity>> =
        db.supportDao().observeTicketsForUser(uid)

    fun observeAllTickets(): Flow<List<SupportTicketEntity>> =
        db.supportDao().observeAllTickets()

    suspend fun registerUser(
        fullName: String,
        email: String,
        password: String
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("نام باید حداقل ۲ کاراکتر باشد."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("ایمیل معتبر نیست."))
        }
        if (password.length < 6) return Result.failure(IllegalArgumentException("رمز عبور باید حداقل ۶ کاراکتر باشد."))

        val existing = db.userDao().getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("این ایمیل قبلاً ثبت شده است."))
        }

        val uid = "usr_${UUID.randomUUID().toString().take(12)}"
        // Regular registration NEVER grants OWNER role
        val user = UserEntity(
            uid = uid,
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(cleanEmail, password),
            role = "USER",
            subscriptionPlan = "FREE"
        )
        db.userDao().upsertUser(user)
        prefs.setActiveUid(uid)
        prefs.setOwnerVerified(false)
        return Result.success(user)
    }

    suspend fun loginUser(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = db.userDao().getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("حسابی با این ایمیل یافت نشد."))
        if (user.isBlocked) {
            return Result.failure(IllegalStateException("این حساب کاربری توسط مدیریت مسدود شده است."))
        }
        if (user.passwordHash != hashPassword(cleanEmail, password)) {
            return Result.failure(IllegalArgumentException("رمز عبور اشتباه است."))
        }
        prefs.setActiveUid(user.uid)
        val isVerifiedOwner = user.role == "OWNER" &&
            user.telegramUsername.equals(OWNER_TELEGRAM_USERNAME, ignoreCase = true) &&
            user.telegramNumericId == OWNER_TELEGRAM_NUMERIC_ID
        prefs.setOwnerVerified(isVerifiedOwner)
        return Result.success(user)
    }

    suspend fun recoverAccountPassword(email: String, newPassword: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("رمز جدید باید حداقل ۶ کاراکتر باشد."))
        }
        val user = db.userDao().getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("حسابی با این ایمیل ثبت نشده است."))
        db.userDao().upsertUser(user.copy(passwordHash = hashPassword(cleanEmail, newPassword)))
        return Result.success(Unit)
    }

    suspend fun verifyAndLoginOwner(
        telegramUsername: String,
        numericId: String,
        email: String,
        password: String
    ): Result<UserEntity> {
        val cleanUsername = telegramUsername.trim()
        val cleanNumericId = numericId.trim()
        val cleanEmail = email.trim().lowercase()

        if (!cleanUsername.equals(OWNER_TELEGRAM_USERNAME, ignoreCase = true) ||
            cleanNumericId != OWNER_TELEGRAM_NUMERIC_ID ||
            cleanEmail != OWNER_EMAIL
        ) {
            return Result.failure(SecurityException("احراز هویت مالک نامعتبر است. فقط مالک اصلی پلتفرم مجاز به ورود است."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("رمز عبور مالک باید حداقل ۶ کاراکتر باشد."))
        }

        val existing = db.userDao().getUserByEmail(OWNER_EMAIL)
        val ownerUser = if (existing != null) {
            if (existing.passwordHash != hashPassword(OWNER_EMAIL, password)) {
                return Result.failure(SecurityException("رمز عبور مالک مطابقت ندارد."))
            }
            existing.copy(
                role = "OWNER",
                telegramUsername = OWNER_TELEGRAM_USERNAME,
                telegramNumericId = OWNER_TELEGRAM_NUMERIC_ID,
                subscriptionPlan = "ENTERPRISE"
            )
        } else {
            UserEntity(
                uid = "owner_8266296985",
                fullName = "عبدالباسط انصاری",
                email = OWNER_EMAIL,
                passwordHash = hashPassword(OWNER_EMAIL, password),
                role = "OWNER",
                telegramUsername = OWNER_TELEGRAM_USERNAME,
                telegramNumericId = OWNER_TELEGRAM_NUMERIC_ID,
                subscriptionPlan = "ENTERPRISE"
            )
        }
        db.userDao().upsertUser(ownerUser)
        prefs.setActiveUid(ownerUser.uid)
        prefs.setOwnerVerified(true)
        return Result.success(ownerUser)
    }

    suspend fun logout() {
        prefs.setActiveUid(null)
    }

    suspend fun saveGeneratedProject(
        uid: String,
        prompt: String,
        targetPlatformName: String,
        outputFormatName: String,
        draft: CompletedProjectDraft,
        existingProjectId: String? = null
    ): ProjectEntity {
        val now = System.currentTimeMillis()
        val existing = existingProjectId?.let { db.projectDao().getProjectById(it) }
        val projectId = existing?.id ?: "prj_${UUID.randomUUID().toString().take(10)}"
        val nextVersion = (existing?.currentVersion ?: 0) + 1

        val project = ProjectEntity(
            id = projectId,
            ownerUid = uid,
            name = draft.projectName,
            prompt = prompt,
            category = draft.category,
            targetPlatform = targetPlatformName,
            selectedStack = draft.selectedStack,
            outputFormat = outputFormatName,
            status = if (outputFormatName.contains("APK") || outputFormatName.contains("SWIFT")) "NEEDS_EXTERNAL_BUILD" else "COMPLETED",
            currentVersion = nextVersion,
            securityScore = draft.securityScore,
            testsPassed = draft.testsPassed,
            testsTotal = draft.testsTotal,
            architectureSummary = draft.architectureSummary,
            databaseSchemaSummary = draft.databaseSchemaSummary,
            backendApiSummary = draft.backendApiSummary,
            storeReadinessSummary = draft.storeReadinessSummary,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        db.projectDao().upsertProject(project)

        db.projectDao().insertVersion(
            ProjectVersionEntity(
                id = "ver_${UUID.randomUUID().toString().take(10)}",
                projectId = projectId,
                ownerUid = uid,
                versionNumber = nextVersion,
                changeNote = if (existing == null) "ساخت اولیه با ۱۲ عامل هوش مصنوعی" else "به‌روزرسانی و اصلاح بر اساس دستور جدید",
                promptSnapshot = prompt,
                architectureSnapshot = draft.architectureSummary,
                createdAt = now
            )
        )

        db.generatedFileDao().deleteFilesForProject(projectId)
        val fileEntities = draft.files.map { spec ->
            val bytes = spec.content.toByteArray(Charsets.UTF_8).size.toLong()
            GeneratedFileEntity(
                id = "fil_${UUID.randomUUID().toString().take(10)}",
                projectId = projectId,
                ownerUid = uid,
                fileName = spec.fileName,
                relativePath = spec.relativePath,
                formatTag = spec.formatTag,
                content = spec.content,
                sizeBytes = bytes,
                securityNotes = spec.securityNotes,
                createdAt = now
            )
        }
        db.generatedFileDao().insertFiles(fileEntities)
        val totalKb = (fileEntities.sumOf { it.sizeBytes } / 1024L).coerceAtLeast(1L)
        db.userDao().incrementUsage(uid, tokensDelta = 1250L, storageDeltaKb = totalKb)
        return project
    }

    suspend fun rollbackProjectToVersion(uid: String, version: ProjectVersionEntity): Result<Unit> {
        val project = db.projectDao().getProjectById(version.projectId)
            ?: return Result.failure(IllegalStateException("پروژه یافت نشد."))
        if (project.ownerUid != uid) {
            return Result.failure(SecurityException("دسترسی غیرمجاز"))
        }
        val updated = project.copy(
            prompt = version.promptSnapshot,
            architectureSummary = version.architectureSnapshot,
            currentVersion = version.versionNumber,
            updatedAt = System.currentTimeMillis()
        )
        db.projectDao().upsertProject(updated)
        return Result.success(Unit)
    }

    suspend fun deleteProject(uid: String, projectId: String) {
        db.generatedFileDao().deleteFilesForProject(projectId)
        db.projectDao().deleteProject(projectId, uid)
    }

    suspend fun saveChatMessage(
        uid: String,
        sender: String,
        text: String,
        modelLabel: String = "",
        highThinkingUsed: Boolean = false,
        isPlaceholderSample: Boolean = true
    ) {
        db.chatDao().insertMessage(
            ChatMessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(10)}",
                ownerUid = uid,
                sender = sender,
                text = text,
                modelLabel = modelLabel,
                highThinkingUsed = highThinkingUsed,
                isPlaceholderSample = isPlaceholderSample
            )
        )
        db.userDao().incrementUsage(uid, tokensDelta = 180L, storageDeltaKb = 0L)
    }

    suspend fun clearChat(uid: String) {
        db.chatDao().clearMessagesForUser(uid)
    }

    suspend fun submitTicket(
        uid: String,
        email: String,
        category: String,
        subject: String,
        description: String,
        attachmentName: String
    ) {
        db.supportDao().upsertTicket(
            SupportTicketEntity(
                id = "tkt_${UUID.randomUUID().toString().take(8)}",
                ownerUid = uid,
                userEmail = email,
                category = category,
                subject = subject,
                description = description,
                attachmentName = attachmentName,
                status = "OPEN"
            )
        )
    }

    suspend fun requestPlanUpgrade(uid: String, planCode: String) {
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
        val expiresAt = if (planCode == "FREE") 0L else System.currentTimeMillis() + thirtyDaysMs
        db.userDao().updateSubscription(uid, planCode, expiresAt)
    }

    // Owner / Admin guarded operations
    private suspend fun ensureOwner(callerUid: String): Boolean {
        val caller = db.userDao().getUserById(callerUid) ?: return false
        return caller.role == "OWNER" &&
            caller.telegramUsername.equals(OWNER_TELEGRAM_USERNAME, ignoreCase = true) &&
            caller.telegramNumericId == OWNER_TELEGRAM_NUMERIC_ID
    }

    suspend fun adminToggleBlockUser(callerUid: String, targetUid: String, blocked: Boolean): Result<Unit> {
        if (!ensureOwner(callerUid)) return Result.failure(SecurityException("نیازمند دسترسی مالک اصلی"))
        if (callerUid == targetUid) return Result.failure(IllegalArgumentException("مالک نمی‌تواند خودش را مسدود کند."))
        db.userDao().setUserBlocked(targetUid, blocked)
        return Result.success(Unit)
    }

    suspend fun adminSetUserPlan(callerUid: String, targetUid: String, plan: String): Result<Unit> {
        if (!ensureOwner(callerUid)) return Result.failure(SecurityException("نیازمند دسترسی مالک اصلی"))
        val expires = if (plan == "FREE") 0L else System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L
        db.userDao().updateSubscription(targetUid, plan, expires)
        return Result.success(Unit)
    }

    suspend fun adminReplyTicket(callerUid: String, ticketId: String, status: String, reply: String): Result<Unit> {
        if (!ensureOwner(callerUid)) return Result.failure(SecurityException("نیازمند دسترسی مالک اصلی"))
        db.supportDao().replyTicket(ticketId, status, reply, System.currentTimeMillis())
        return Result.success(Unit)
    }

    suspend fun adminUpdatePlatformConfig(callerUid: String, updated: PlatformConfigEntity): Result<Unit> {
        if (!ensureOwner(callerUid)) return Result.failure(SecurityException("نیازمند دسترسی مالک اصلی"))
        db.platformConfigDao().upsertConfig(
            updated.copy(
                configKey = "singleton",
                ownerTelegramUsername = OWNER_TELEGRAM_USERNAME,
                ownerTelegramNumericId = OWNER_TELEGRAM_NUMERIC_ID,
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun exportProjectAsZipUri(projectId: String, projectName: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            try {
                val files = db.generatedFileDao().getFilesForProject(projectId)
                if (files.isEmpty()) {
                    return@withContext Result.failure(IllegalStateException("فایلی برای خروجی گرفتن یافت نشد."))
                }
                val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safeName = projectName.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "project" }
                val zipFile = File(exportsDir, "${safeName}_${projectId.take(8)}.zip")
                ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                    files.forEach { file ->
                        val entry = ZipEntry(file.relativePath)
                        zos.putNextEntry(entry)
                        zos.write(file.content.toByteArray(Charsets.UTF_8))
                        zos.closeEntry()
                    }
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    zipFile
                )
                Result.success(uri)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun hashPassword(email: String, password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("SHAH_BASIT_AI::$email::$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
