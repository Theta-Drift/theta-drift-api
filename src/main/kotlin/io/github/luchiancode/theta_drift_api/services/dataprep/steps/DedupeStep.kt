package io.github.luchiancode.theta_drift_api.services.dataprep.steps

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class DedupeStep(
    private val instrumentService: InstrumentService,
) {
    companion object {
        const val DUPLICATE_DESCRIPTION = "DUPLICATE"

        val PREFERRED_ALIAS_PATTERN = Regex("""\(\d*P[A-Z]*\)|\bPRF\b|\bBEE\b""", RegexOption.IGNORE_CASE)
        val PREFERRED_LONDON_TICKER = Regex("""-[A-Z]\.L$""")

        val US_EXCHANGES = setOf("NMS", "NGM", "NYQ", "PCX", "BTS", "NAS", "ASE")
        val PRIMARY_EXCHANGES = setOf(
            "LSE", "JPX", "HKG", "TAI", "TWO", "KSC", "KOE",
            "NSI", "JKT", "VSE", "JNB", "TLV", "SAU", "KUW",
            "IST", "SES", "STO", "CPH", "BUD", "SGO",
        )
        val SECONDARY_DOMESTIC_EXCHANGES = setOf("BSE", "BUE", "MEX", "BVC", "PRA", "TOR")

        val MAIN_LISTING_COMPARATOR = compareBy<Instrument>(
            { isSecondaryShareClass(it) },
            { listingTier(it) },
            { it.id ?: Long.MAX_VALUE },
            { it.ticker },
        )

        fun isSecondaryShareClass(instrument: Instrument): Boolean {
            if (instrument.aliases.any { PREFERRED_ALIAS_PATTERN.containsMatchIn(it) }) return true
            val ticker = instrument.ticker.uppercase()
            if ((ticker.endsWith(".KS") || ticker.endsWith(".KQ")) &&
                ticker.substringBefore('.').let { it.length == 6 && !it.endsWith('0') }
            ) {
                return true
            }
            if (ticker.endsWith(".CL") && ticker.startsWith("PF")) return true
            if (ticker.endsWith(".L") && PREFERRED_LONDON_TICKER.containsMatchIn(ticker)) return true
            return false
        }

        fun listingTier(instrument: Instrument): Int {
            val exchange = instrument.exchange?.uppercase()
            if (!instrument.ticker.contains('.') && exchange in US_EXCHANGES) return 0
            if (!instrument.ticker.contains('.')) return 1
            return when (exchange) {
                in PRIMARY_EXCHANGES -> 2
                in SECONDARY_DOMESTIC_EXCHANGES -> 3
                else -> 4
            }
        }
    }

    @Transactional
    fun execute(): Map<String, Int> {
        val equities = instrumentService.findByAssetClass(AssetClass.EQUITY)

        val duplicates = equities
            .filter { !it.name.isNullOrBlank() }
            .groupBy { it.name!!.trim().lowercase() }
            .values
            .filter { it.size > 1 }
            .flatMap { it.sortedWith(MAIN_LISTING_COMPARATOR).drop(1) }

        duplicates.forEach {
            it.description = DUPLICATE_DESCRIPTION
            it.embedding = null
        }

        return mapOf(
            "before" to equities.size,
            "duplicates" to duplicates.size,
            "remaining" to (equities.size - duplicates.size),
        )
    }
}
