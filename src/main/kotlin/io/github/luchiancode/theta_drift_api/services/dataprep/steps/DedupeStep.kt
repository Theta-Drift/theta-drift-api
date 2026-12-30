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

        val MAIN_LISTING_COMPARATOR = compareBy<Instrument>(

            { it.currency?.take(2) != it.reportCurrency?.take(2) }, // priced in the currency the company reports in
            { it.ticker.contains('.') }, // US tickers have no suffix
            { it.id }, // added first
        )
    }

    @Transactional
    fun execute(): Map<String, Int> {
        val equities = instrumentService.findByAssetClass(AssetClass.EQUITY)

        val duplicates = equities.groupBy { it.name }.values.flatMap { it.sortedWith(MAIN_LISTING_COMPARATOR).drop(1) }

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
