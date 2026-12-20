package com.rakovar.cyberos.feature.nfc

import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class NfcTagSnapshot(
    val uidHex: String,
    val techs: List<String>,
    val ndefSummary: String
)

object NfcTagBus {
    private val _lastTag = MutableStateFlow<NfcTagSnapshot?>(null)
    val lastTag: StateFlow<NfcTagSnapshot?> = _lastTag

    fun emitTag(tag: Tag) {
        val uid = tag.id.joinToString(":") { "%02X".format(it) }
        val techs = tag.techList.map { it.substringAfterLast('.') }
        val ndefText = runCatching {
            val ndef = Ndef.get(tag) ?: return@runCatching "NDEF не обнаружен"
            ndef.connect()
            val msg = ndef.ndefMessage
            val size = ndef.maxSize
            val writable = ndef.isWritable
            ndef.close()
            "Макс. объём: $size Б, Запись: ${if (writable) "Да" else "Только чтение"}, Записей: ${msg?.records?.size ?: 0}"
        }.getOrElse { "Чтение NDEF: ${it.message}" }
        _lastTag.value = NfcTagSnapshot(uid, techs, ndefText)
    }
}

@Composable
fun NfcLabScreen(module: ModuleId, onBack: () -> Unit) {
    val context = LocalContext.current
    val adapter = remember { NfcAdapter.getDefaultAdapter(context) }
    val lastTag by NfcTagBus.lastTag.collectAsState()

    Scaffold(
        topBar = { RakovarTopBar(module.titleRu, "NfcAdapter 13.56 МГц • NDEF / UID / HCE", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    MetricRow("Аппаратный NFC", if (adapter != null) "Присутствует" else "Отсутствует в данной модификации")
                    MetricRow("Состояние", if (adapter?.isEnabled == true) "Включён" else "Выключен / Недоступен")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Ограничение Android: встроенный NFC работает на 13.56 МГц (ISO 14443/15693). Эмуляция произвольных UID, взлом защищённых секторов и RFID 125 кГц аппаратно невозможны без внешнего оборудования.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            item {
                CyberCard {
                    Text("Последняя прочитанная метка", style = MaterialTheme.typography.titleSmall)
                    if (lastTag == null) {
                        Text("Поднесите NFC-метку к задней панели смартфона.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        MetricRow("UID (HEX)", lastTag!!.uidHex)
                        MetricRow("Технологии", lastTag!!.techs.joinToString(", "))
                        MetricRow("NDEF", lastTag!!.ndefSummary)
                    }
                }
            }
        }
    }
}
