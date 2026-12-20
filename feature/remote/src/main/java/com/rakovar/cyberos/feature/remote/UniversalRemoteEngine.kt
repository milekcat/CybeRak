package com.rakovar.cyberos.feature.remote

import android.content.Context
import android.hardware.ConsumerIrManager

data class IrCommand(
    val label: String,
    val brand: String,
    val deviceType: String,
    val carrierFreqHz: Int,
    val patternMicros: IntArray
)

/**
 * Real IR Blaster driver using Android ConsumerIrManager (hardware present on Redmi 15).
 * Encodes standard NEC 32-bit IR frames dynamically into microsecond mark/space bursts.
 */
class UniversalRemoteEngine(context: Context) {
    private val ir = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun isAvailable(): Boolean = ir?.hasIrEmitter() == true

    fun transmit(command: IrCommand): Result<Unit> = runCatching {
        val mgr = ir ?: error("ConsumerIrManager недоступен")
        require(mgr.hasIrEmitter()) { "ИК-передатчик отсутствует на этом смартфоне" }
        mgr.transmit(command.carrierFreqHz, command.patternMicros)
    }

    companion object {
        /** Encodes standard 32-bit NEC IR frame (38 kHz) into mark/space microsecond array. */
        fun encodeNec32(code: Long): IntArray {
            val out = ArrayList<Int>(68)
            out.add(9000); out.add(4500) // NEC leader
            for (bit in 31 downTo 0) {
                out.add(560)
                val isOne = ((code ushr bit) and 1L) == 1L
                out.add(if (isOne) 1690 else 560)
            }
            out.add(560) // trailing burst
            return out.toIntArray()
        }

        val builtInPresets: List<IrCommand> = listOf(
            IrCommand("Питание (Power)", "LG TV (NEC)", "Телевизор", 38000, encodeNec32(0x20DF10EF)),
            IrCommand("Громкость +", "LG TV (NEC)", "Телевизор", 38000, encodeNec32(0x20DF40BF)),
            IrCommand("Громкость -", "LG TV (NEC)", "Телевизор", 38000, encodeNec32(0x20DFC03F)),
            IrCommand("Mute (Без звука)", "LG TV (NEC)", "Телевизор", 38000, encodeNec32(0x20DF906F)),
            IrCommand("Питание (Power)", "Xiaomi / Mi TV (NEC)", "Телевизор", 38000, encodeNec32(0x00FF00FF)),
            IrCommand("Питание (Power)", "Samsung TV (NEC-ext)", "Телевизор", 38000, encodeNec32(0xE0E040BF)),
            IrCommand("Вкл/Выкл", "Кондиционер (Универсал NEC)", "Кондиционер", 38000, encodeNec32(0x8800B0B0))
        )
    }
}
