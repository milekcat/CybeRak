package com.rakovar.cyberos.feature.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.common.CapabilityStatus
import com.rakovar.cyberos.core.common.InterfaceMode
import com.rakovar.cyberos.core.common.ModuleCategory
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.hardware.HardwareCapabilityEngine
import com.rakovar.cyberos.core.ui.components.CapabilityBadge
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar

@Composable
fun DashboardScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenModule: (ModuleId) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(InterfaceMode.PROFESSIONAL) }
    var selectedCategory by remember { mutableStateOf<ModuleCategory?>(null) }
    var audit by remember { mutableStateOf(HardwareCapabilityEngine(context).runFullAudit()) }
    var showAuditDetails by remember { mutableStateOf(false) }

    val availableCount = audit.capabilities.count { it.status == CapabilityStatus.AVAILABLE }
    val filteredModules = remember(searchQuery, selectedMode, selectedCategory) {
        ModuleId.entries.filter { mod ->
            val modeOk = when (selectedMode) {
                InterfaceMode.SIMPLE -> mod.minMode == InterfaceMode.SIMPLE
                InterfaceMode.PROFESSIONAL -> mod.minMode != InterfaceMode.EXPERT
                InterfaceMode.EXPERT -> true
            }
            val catOk = selectedCategory == null || mod.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() || mod.titleRu.lowercase().contains(q) ||
                mod.titleEn.lowercase().contains(q) || mod.descriptionRu.lowercase().contains(q)
            modeOk && catOk && queryOk
        }
    }

    Scaffold(
        topBar = {
            RakovarTopBar(
                title = "RAKOVAR CYBER OS",
                subtitle = "ULTIMATE EDITION • ${audit.model}",
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(Icons.Default.Brightness6, contentDescription = "Переключить тему")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Поиск по 48 модулям и инструментам…") }
                )
            }

            // 3 Interface Modes (Simple / Professional / Expert)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InterfaceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.ruLabel) }
                        )
                    }
                }
            }

            // Live Hardware Audit Summary Card
            item {
                CyberCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Аппаратный аудит устройства", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { audit = HardwareCapabilityEngine(context).runFullAudit() }) {
                            Text("Обновить")
                        }
                    }
                    MetricRow("Смартфон / ОС", "${audit.model} • ${audit.androidVersion} (${audit.hyperOsVersion})")
                    MetricRow("Процессор / ABI", "${audit.socHardware} (${audit.cpuAbis.firstOrNull() ?: "-"})")
                    MetricRow("RAM / Свободно", "${audit.totalRamMb} МБ / ${audit.freeStorageMb} МБ")
                    MetricRow("Root / Ядро", "${if (audit.isRooted) "Есть su" else "Без root (штатный режим)"} • ${audit.kernelVersion}")
                    MetricRow("Доступно аппаратных узлов", "$availableCount из ${audit.capabilities.size}")

                    TextButton(onClick = { showAuditDetails = !showAuditDetails }) {
                        Text(if (showAuditDetails) "Скрыть матрицу датчиков" else "Показать матрицу датчиков (${audit.capabilities.size})")
                    }
                    if (showAuditDetails) {
                        audit.capabilities.forEach { cap ->
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cap.nameRu, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                CapabilityBadge(cap.status)
                            }
                            Text(cap.details, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Category filter row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Все (${ModuleId.entries.size})") }
                        )
                    }
                    items(ModuleCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.ruTitle) }
                        )
                    }
                }
            }

            // Module cards
            items(filteredModules, key = { it.index }) { mod ->
                CyberCard(modifier = Modifier.clickable { onOpenModule(mod) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${mod.index.toString().padStart(2, '0')}. ${mod.titleRu}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = mod.category.ruTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = mod.descriptionRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
