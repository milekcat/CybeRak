package com.rakovar.cyberos.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceProfileDao {
    @Query("SELECT * FROM device_profiles ORDER BY lastSeenMs DESC")
    fun observeAll(): Flow<List<DeviceProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DeviceProfileEntity)

    @Query("DELETE FROM device_profiles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_entries ORDER BY updatedAtMs DESC")
    fun observeAll(): Flow<List<VaultEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: VaultEntryEntity)

    @Query("DELETE FROM vault_entries WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ForensicCaseDao {
    @Query("SELECT * FROM forensic_cases ORDER BY createdAtMs DESC")
    fun observeCases(): Flow<List<ForensicCaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCase(caseEntity: ForensicCaseEntity)
}

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automation_rules ORDER BY name ASC")
    fun observeRules(): Flow<List<AutomationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRule(rule: AutomationRuleEntity)
}

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_events ORDER BY timestampMs DESC LIMIT 200")
    fun observeRecent(): Flow<List<AuditEventEntity>>

    @Insert
    suspend fun insert(event: AuditEventEntity)
}

@Database(
    entities = [
        DeviceProfileEntity::class,
        VaultEntryEntity::class,
        ForensicCaseEntity::class,
        AutomationRuleEntity::class,
        AuditEventEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RakovarDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceProfileDao
    abstract fun vaultDao(): VaultDao
    abstract fun caseDao(): ForensicCaseDao
    abstract fun automationDao(): AutomationDao
    abstract fun auditDao(): AuditDao
}
