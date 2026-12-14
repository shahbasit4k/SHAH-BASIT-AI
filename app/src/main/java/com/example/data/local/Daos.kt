package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE users SET isBlocked = :blocked WHERE uid = :uid")
    suspend fun setUserBlocked(uid: String, blocked: Boolean)

    @Query("UPDATE users SET subscriptionPlan = :plan, subscriptionExpiresAt = :expiresAt WHERE uid = :uid")
    suspend fun updateSubscription(uid: String, plan: String, expiresAt: Long)

    @Query("UPDATE users SET aiTokensUsed = aiTokensUsed + :tokensDelta, storageUsedKb = storageUsedKb + :storageDeltaKb WHERE uid = :uid")
    suspend fun incrementUsage(uid: String, tokensDelta: Long, storageDeltaKb: Long)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects WHERE ownerUid = :uid ORDER BY updatedAt DESC")
    fun observeProjectsForUser(uid: String): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :projectId AND ownerUid = :uid")
    suspend fun deleteProject(projectId: String, uid: String)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun adminDeleteProject(projectId: String)

    @Query("SELECT * FROM project_versions WHERE projectId = :projectId ORDER BY versionNumber DESC")
    fun observeVersions(projectId: String): Flow<List<ProjectVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: ProjectVersionEntity)
}

@Dao
interface GeneratedFileDao {
    @Query("SELECT * FROM generated_files WHERE ownerUid = :uid ORDER BY createdAt DESC")
    fun observeFilesForUser(uid: String): Flow<List<GeneratedFileEntity>>

    @Query("SELECT * FROM generated_files WHERE projectId = :projectId ORDER BY relativePath ASC")
    fun observeFilesForProject(projectId: String): Flow<List<GeneratedFileEntity>>

    @Query("SELECT * FROM generated_files WHERE projectId = :projectId ORDER BY relativePath ASC")
    suspend fun getFilesForProject(projectId: String): List<GeneratedFileEntity>

    @Query("SELECT * FROM generated_files ORDER BY createdAt DESC")
    fun observeAllFiles(): Flow<List<GeneratedFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<GeneratedFileEntity>)

    @Query("DELETE FROM generated_files WHERE projectId = :projectId")
    suspend fun deleteFilesForProject(projectId: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE ownerUid = :uid ORDER BY createdAt ASC")
    fun observeMessagesForUser(uid: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE ownerUid = :uid")
    suspend fun clearMessagesForUser(uid: String)
}

@Dao
interface SupportDao {
    @Query("SELECT * FROM support_tickets WHERE ownerUid = :uid ORDER BY updatedAt DESC")
    fun observeTicketsForUser(uid: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets ORDER BY updatedAt DESC")
    fun observeAllTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: SupportTicketEntity)

    @Query("UPDATE support_tickets SET status = :status, adminReply = :reply, updatedAt = :updatedAt WHERE id = :ticketId")
    suspend fun replyTicket(ticketId: String, status: String, reply: String, updatedAt: Long)
}

@Dao
interface PlatformConfigDao {
    @Query("SELECT * FROM platform_config WHERE configKey = 'singleton' LIMIT 1")
    fun observeConfig(): Flow<PlatformConfigEntity?>

    @Query("SELECT * FROM platform_config WHERE configKey = 'singleton' LIMIT 1")
    suspend fun getConfig(): PlatformConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: PlatformConfigEntity)
}
