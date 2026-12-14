package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.AgentBuildProgress
import com.example.data.ai.AiImageResult
import com.example.data.ai.AiModelTier
import com.example.data.ai.AiRepository
import com.example.data.ai.AiTtsResult
import com.example.data.ai.ImageResolution
import com.example.data.ai.OutputFormat
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.TargetPlatform
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.GeneratedFileEntity
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectVersionEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserEntity
import com.example.data.repository.PlatformRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val repository: PlatformRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    val isPlaceholderAiMode: Boolean = aiRepository.isPlaceholderMode

    val activeUid: StateFlow<String?> = repository.activeUid.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        null
    )

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkTheme.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        true
    )

    val isOwnerVerified: StateFlow<Boolean> = repository.isOwnerVerified.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        false
    )

    val platformConfig: StateFlow<PlatformConfigEntity> = repository.platformConfig.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PlatformConfigEntity()
    )

    val currentUser: StateFlow<UserEntity?> = activeUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val userProjects: StateFlow<List<ProjectEntity>> = activeUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeProjects(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val userFiles: StateFlow<List<GeneratedFileEntity>> = activeUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeFilesForUser(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = activeUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeChatMessages(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val userTickets: StateFlow<List<SupportTicketEntity>> = activeUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeTicketsForUser(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Admin streams (active only when owner is verified)
    val allUsers: StateFlow<List<UserEntity>> = isOwnerVerified.flatMapLatest { verified ->
        if (verified) repository.observeAllUsers() else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allProjects: StateFlow<List<ProjectEntity>> = isOwnerVerified.flatMapLatest { verified ->
        if (verified) repository.observeAllProjects() else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allFiles: StateFlow<List<GeneratedFileEntity>> = isOwnerVerified.flatMapLatest { verified ->
        if (verified) repository.observeAllFiles() else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allTickets: StateFlow<List<SupportTicketEntity>> = isOwnerVerified.flatMapLatest { verified ->
        if (verified) repository.observeAllTickets() else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _selectedProjectId = MutableStateFlow<String?>(null)
    val selectedProjectId: StateFlow<String?> = _selectedProjectId.asStateFlow()

    val selectedProjectVersions: StateFlow<List<ProjectVersionEntity>> =
        _selectedProjectId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeProjectVersions(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _buildProgress = MutableStateFlow<AgentBuildProgress?>(null)
    val buildProgress: StateFlow<AgentBuildProgress?> = _buildProgress.asStateFlow()

    private val _isBuilding = MutableStateFlow(false)
    val isBuilding: StateFlow<Boolean> = _isBuilding.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _ttsStatus = MutableStateFlow<AiTtsResult?>(null)
    val ttsStatus: StateFlow<AiTtsResult?> = _ttsStatus.asStateFlow()

    private val _imageResult = MutableStateFlow<AiImageResult?>(null)
    val imageResult: StateFlow<AiImageResult?> = _imageResult.asStateFlow()

    private val _isGeneratingImage = MutableStateFlow(false)
    val isGeneratingImage: StateFlow<Boolean> = _isGeneratingImage.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearAuthFeedback() {
        _authError.value = null
        _authMessage.value = null
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun selectProject(projectId: String?) {
        _selectedProjectId.value = projectId
    }

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            repository.registerUser(fullName, email, password)
                .onFailure { _authError.value = it.localizedMessage }
                .onSuccess { _authMessage.value = "حساب با موفقیت ساخته شد." }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            repository.loginUser(email, password)
                .onFailure { _authError.value = it.localizedMessage }
        }
    }

    fun recoverPassword(email: String, newPassword: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            repository.recoverAccountPassword(email, newPassword)
                .onFailure { _authError.value = it.localizedMessage }
                .onSuccess { _authMessage.value = "رمز عبور جدید ذخیره شد. اکنون وارد شوید." }
        }
    }

    fun loginAsOwner(telegramUsername: String, numericId: String, email: String, password: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            repository.verifyAndLoginOwner(telegramUsername, numericId, email, password)
                .onFailure { _authError.value = it.localizedMessage }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun startAppBuild(
        prompt: String,
        targetPlatform: TargetPlatform,
        outputFormat: OutputFormat,
        modelTier: AiModelTier,
        highThinking: Boolean,
        existingProject: ProjectEntity? = null
    ) {
        val uid = activeUid.value ?: return
        if (prompt.isBlank() || _isBuilding.value) return
        viewModelScope.launch {
            _isBuilding.value = true
            try {
                aiRepository.buildProjectWithAgents(
                    prompt = prompt.trim(),
                    targetPlatform = targetPlatform,
                    outputFormat = outputFormat,
                    modelTier = modelTier,
                    highThinking = highThinking,
                    existingProjectContext = existingProject?.architectureSummary
                ).collect { progress ->
                    _buildProgress.value = progress
                    val draft = progress.completedDraft
                    if (draft != null) {
                        val saved = repository.saveGeneratedProject(
                            uid = uid,
                            prompt = prompt.trim(),
                            targetPlatformName = targetPlatform.labelFa,
                            outputFormatName = outputFormat.labelFa,
                            draft = draft,
                            existingProjectId = existingProject?.id
                        )
                        _selectedProjectId.value = saved.id
                        _statusBanner.value = "پروژه «${saved.name}» (نسخه ${saved.currentVersion}) ذخیره شد."
                    }
                }
            } finally {
                _isBuilding.value = false
            }
        }
    }

    fun sendChatMessage(prompt: String, modelTier: AiModelTier, highThinking: Boolean) {
        val uid = activeUid.value ?: return
        val clean = prompt.trim()
        if (clean.isBlank() || _isChatSending.value) return
        viewModelScope.launch {
            _isChatSending.value = true
            try {
                repository.saveChatMessage(uid, "USER", clean, isPlaceholderSample = false)
                val history = chatMessages.value.takeLast(8).map { it.sender to it.text }
                val reply = aiRepository.sendChatPrompt(clean, history, modelTier, highThinking)
                repository.saveChatMessage(
                    uid = uid,
                    sender = "AI",
                    text = reply.text,
                    modelLabel = reply.modelUsed,
                    highThinkingUsed = reply.highThinkingUsed,
                    isPlaceholderSample = reply.isPlaceholderSample
                )
            } finally {
                _isChatSending.value = false
            }
        }
    }

    fun sendVoiceTurn(transcript: String) {
        val uid = activeUid.value ?: return
        val clean = transcript.trim()
        if (clean.isBlank() || _isChatSending.value) return
        viewModelScope.launch {
            _isChatSending.value = true
            try {
                repository.saveChatMessage(uid, "USER", "🎙️ $clean", isPlaceholderSample = false)
                val turn = aiRepository.generateVoiceTurn(clean)
                repository.saveChatMessage(
                    uid = uid,
                    sender = "VOICE_AI",
                    text = turn.transcriptReply,
                    modelLabel = turn.modelLabel,
                    isPlaceholderSample = turn.isPlaceholderSample
                )
            } finally {
                _isChatSending.value = false
            }
        }
    }

    fun clearChatHistory() {
        val uid = activeUid.value ?: return
        viewModelScope.launch { repository.clearChat(uid) }
    }

    fun speakTextPreview(text: String, expressive: Boolean) {
        viewModelScope.launch {
            _ttsStatus.value = aiRepository.synthesizeSpeech(text, expressive)
        }
    }

    fun generateImagePreview(prompt: String, resolution: ImageResolution) {
        if (prompt.isBlank() || _isGeneratingImage.value) return
        viewModelScope.launch {
            _isGeneratingImage.value = true
            try {
                _imageResult.value = aiRepository.generatePreviewImage(prompt.trim(), resolution)
            } finally {
                _isGeneratingImage.value = false
            }
        }
    }

    fun rollbackVersion(version: ProjectVersionEntity) {
        val uid = activeUid.value ?: return
        viewModelScope.launch {
            repository.rollbackProjectToVersion(uid, version)
                .onSuccess { _statusBanner.value = "پروژه به نسخه ${version.versionNumber} بازگردانده شد." }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun deleteProject(projectId: String) {
        val uid = activeUid.value ?: return
        viewModelScope.launch {
            repository.deleteProject(uid, projectId)
            if (_selectedProjectId.value == projectId) _selectedProjectId.value = null
            _statusBanner.value = "پروژه حذف شد."
        }
    }

    fun exportProjectZip(projectId: String, projectName: String, onUriReady: (Uri) -> Unit) {
        viewModelScope.launch {
            repository.exportProjectAsZipUri(projectId, projectName)
                .onSuccess(onUriReady)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun selectPlan(planCode: String) {
        val uid = activeUid.value ?: return
        viewModelScope.launch {
            repository.requestPlanUpgrade(uid, planCode)
            _statusBanner.value = if (planCode == "FREE") {
                "پلن رایگان فعال شد."
            } else {
                "درخواست پلن $planCode به‌صورت آزمایشی ثبت شد. فعال‌سازی مالی واقعی نیازمند اتصال درگاه پرداخت معتبر است."
            }
        }
    }

    fun submitSupportTicket(category: String, subject: String, description: String, attachmentName: String) {
        val uid = activeUid.value ?: return
        val email = currentUser.value?.email ?: ""
        if (subject.isBlank() || description.isBlank()) {
            _statusBanner.value = "عنوان و شرح درخواست را وارد کنید."
            return
        }
        viewModelScope.launch {
            repository.submitTicket(uid, email, category, subject.trim(), description.trim(), attachmentName.trim())
            _statusBanner.value = "تیکت پشتیبانی با موفقیت ثبت شد."
        }
    }

    // Owner Admin Actions
    fun adminSetUserBlocked(targetUid: String, blocked: Boolean) {
        val caller = activeUid.value ?: return
        viewModelScope.launch {
            repository.adminToggleBlockUser(caller, targetUid, blocked)
                .onFailure { _statusBanner.value = it.localizedMessage }
                .onSuccess { _statusBanner.value = if (blocked) "کاربر مسدود شد." else "انسداد کاربر رفع شد." }
        }
    }

    fun adminSetUserPlan(targetUid: String, plan: String) {
        val caller = activeUid.value ?: return
        viewModelScope.launch {
            repository.adminSetUserPlan(caller, targetUid, plan)
                .onFailure { _statusBanner.value = it.localizedMessage }
                .onSuccess { _statusBanner.value = "اشتراک کاربر به $plan تغییر یافت." }
        }
    }

    fun adminReplyTicket(ticketId: String, status: String, reply: String) {
        val caller = activeUid.value ?: return
        viewModelScope.launch {
            repository.adminReplyTicket(caller, ticketId, status, reply)
                .onFailure { _statusBanner.value = it.localizedMessage }
                .onSuccess { _statusBanner.value = "پاسخ مدیریت ثبت شد." }
        }
    }

    fun adminSaveConfig(config: PlatformConfigEntity) {
        val caller = activeUid.value ?: return
        viewModelScope.launch {
            repository.adminUpdatePlatformConfig(caller, config)
                .onFailure { _statusBanner.value = it.localizedMessage }
                .onSuccess { _statusBanner.value = "اطلاعات تماس و تنظیمات پلتفرم ذخیره شد." }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val db = AppDatabase.getInstance(app)
                val prefs = SettingsDataStore(app)
                val repo = PlatformRepository(app, db, prefs)
                val aiRepo = PlaceholderAiRepository()
                AppViewModel(repo, aiRepo)
            }
        }
    }
}
