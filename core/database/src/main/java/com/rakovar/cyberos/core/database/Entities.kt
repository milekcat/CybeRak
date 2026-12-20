package com.rakovar.cyberos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "device_profiles")
data class DeviceProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val ipAddress: String?,
    val macAddress: String?,
    val bleAddress: String?,
    val vendor: String,
    val category: String,
    val roomGroup: String,
    val protocolsCsv: String,
    val confidence: String,
    val firstSeenMs: Long,
    val lastSeenMs: Long
)

@Entity(tableName = "vault_entries")
data class VaultEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val encryptedPayload: ByteArray,
    val updatedAtMs: Long
)

@Entity(tableName = "forensic_cases")
data class ForensicCaseEntity(
    @PrimaryKey val caseId: String,
    val title: String,
    val description: String,
    val createdAtMs: Long,
    val evidenceCount: Int
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
    @PrimaryKey val ruleId: String,
    val name: String,
    val triggerType: String,
    val conditionExpr: String,
    val actionType: String,
    val enabled: Boolean,
    val requiresExplicitConfirmation: Boolean
)

@Entity(tableName = "audit_events")
data class AuditEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleRoute: String,
    val action: String,
    val summary: String,
    val timestampMs: Long = System.currentTimeMillis()
)
