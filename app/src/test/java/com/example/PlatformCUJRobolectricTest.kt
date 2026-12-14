package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.AiModelTier
import com.example.data.ai.OutputFormat
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.TargetPlatform
import com.example.data.local.AppDatabase
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.SettingsDataStore
import com.example.data.repository.PlatformRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FounderScreen
import com.example.ui.theme.ShahBasitAiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlatformCUJRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var prefs: SettingsDataStore
    private lateinit var repository: PlatformRepository
    private val aiRepository = PlaceholderAiRepository()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = SettingsDataStore(context)
        repository = PlatformRepository(context, db, prefs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `user registration login recovery and strict owner isolation`() = runTest {
        repository.ensureInitialized()

        // 1. Register regular user
        val regResult = repository.registerUser("علی احمدی", "ali@example.com", "secret123")
        assertTrue(regResult.isSuccess)
        val regularUser = regResult.getOrThrow()
        assertEquals("USER", regularUser.role)
        assertFalse(repository.isOwnerVerified.first())

        // 2. Regular user cannot escalate or call admin actions
        val blockAttempt = repository.adminToggleBlockUser(regularUser.uid, regularUser.uid, true)
        assertTrue(blockAttempt.isFailure)
        val planAttempt = repository.adminSetUserPlan(regularUser.uid, regularUser.uid, "VIP")
        assertTrue(planAttempt.isFailure)
        val configAttempt = repository.adminUpdatePlatformConfig(regularUser.uid, PlatformConfigEntity())
        assertTrue(configAttempt.isFailure)

        // 3. Password recovery & login
        val recoverResult = repository.recoverAccountPassword("ali@example.com", "newpass99")
        assertTrue(recoverResult.isSuccess)
        repository.logout()

        val wrongLogin = repository.loginUser("ali@example.com", "secret123")
        assertTrue(wrongLogin.isFailure)
        val okLogin = repository.loginUser("ali@example.com", "newpass99")
        assertTrue(okLogin.isSuccess)

        // 4. Invalid owner verification is rejected
        val fakeOwner = repository.verifyAndLoginOwner("@fake", "12345", "ali@example.com", "ownerpass1")
        assertTrue(fakeOwner.isFailure)

        // 5. Real owner verification succeeds
        val realOwner = repository.verifyAndLoginOwner(
            telegramUsername = PlatformRepository.OWNER_TELEGRAM_USERNAME,
            numericId = PlatformRepository.OWNER_TELEGRAM_NUMERIC_ID,
            email = PlatformRepository.OWNER_EMAIL,
            password = "OwnerStrongPassword123"
        )
        assertTrue(realOwner.isSuccess)
        val owner = realOwner.getOrThrow()
        assertEquals("OWNER", owner.role)
        assertTrue(repository.isOwnerVerified.first())

        // 6. Owner can block regular user and update support config
        assertTrue(repository.adminToggleBlockUser(owner.uid, regularUser.uid, true).isSuccess)
        val blockedLogin = repository.loginUser("ali@example.com", "newpass99")
        assertTrue(blockedLogin.isFailure)
    }

    @Test
    fun `one-prompt build saves project version rollback and creates valid zip archive`() = runTest {
        val user = repository.registerUser("توسعه‌دهنده", "dev@example.com", "devpass1").getOrThrow()
        val progressList = aiRepository.buildProjectWithAgents(
            prompt = "یک فروشگاه اینترنتی بساز",
            targetPlatform = TargetPlatform.ANDROID,
            outputFormat = OutputFormat.ANDROID_STUDIO_ZIP,
            modelTier = AiModelTier.HYDROGEN,
            highThinking = false
        ).toList()
        val draft = requireNotNull(progressList.last().completedDraft)

        val v1 = repository.saveGeneratedProject(
            uid = user.uid,
            prompt = "یک فروشگاه اینترنتی بساز",
            targetPlatformName = TargetPlatform.ANDROID.labelFa,
            outputFormatName = OutputFormat.ANDROID_STUDIO_ZIP.labelFa,
            draft = draft
        )
        assertEquals(1, v1.currentVersion)

        val v2 = repository.saveGeneratedProject(
            uid = user.uid,
            prompt = "افزودن پنل مدیریت پیشرفته",
            targetPlatformName = TargetPlatform.ANDROID.labelFa,
            outputFormatName = OutputFormat.ANDROID_STUDIO_ZIP.labelFa,
            draft = draft,
            existingProjectId = v1.id
        )
        assertEquals(2, v2.currentVersion)

        val versions = repository.observeProjectVersions(v1.id).first()
        assertEquals(2, versions.size)
        val oldVer = versions.first { it.versionNumber == 1 }
        assertTrue(repository.rollbackProjectToVersion(user.uid, oldVer).isSuccess)

        val zipResult = repository.exportProjectAsZipUri(v1.id, v1.name)
        assertTrue(zipResult.isSuccess)
        val uri = zipResult.getOrThrow()
        assertNotNull(uri)

        val exportsDir = File(context.cacheDir, "exports")
        val zipFile = exportsDir.listFiles()?.firstOrNull { it.name.endsWith(".zip") }
        assertNotNull(zipFile)
        ZipFile(zipFile!!).use { zip ->
            assertTrue(zip.size() >= 6)
        }
    }

    @Test
    fun `compose ui renders auth screen and founder bio cleanly`() {
        composeRule.setContent {
            ShahBasitAiTheme(darkTheme = true) {
                AuthScreen(
                    authError = null,
                    authMessage = null,
                    onLogin = { _, _ -> },
                    onRegister = { _, _, _ -> },
                    onRecover = { _, _ -> },
                    onOwnerLogin = { _, _, _, _ -> },
                    onClearFeedback = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_email_input").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_input").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_owner_login_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("owner_telegram_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("owner_id_input").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `founder screen displays official identity`() {
        composeRule.setContent {
            ShahBasitAiTheme(darkTheme = false) {
                FounderScreen(config = PlatformConfigEntity())
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("عبدالباسط انصاری").assertIsDisplayed()
        composeRule.onNodeWithText("ولایت کندز، افغانستان").assertIsDisplayed()
    }
}
