package io.github.luchiancode.theta_drift_api.services.report

import io.github.luchiancode.theta_drift_api.api.normalizeSymbol
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.entities.Quote
import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import io.github.luchiancode.theta_drift_api.services.fundamentals.FundamentalsService
import org.springframework.stereotype.Service

data class InstrumentReport(
    val ratio: Ratio?,
    val quote: Quote?,
)

@Service
class ReportService(
    private val fundamentalsService: FundamentalsService,
) {
    fun buildReport(instruments: List<Instrument>): Map<String, InstrumentReport> {
        val symbols = instruments
            .mapNotNull { it.ticker?.takeIf(String::isNotBlank)?.let(::normalizeSymbol) }
            .distinct()

        if (symbols.isEmpty()) return emptyMap()

        val quotes = fundamentalsService.getQuotes(symbols)

        return symbols.associateWith { symbol ->
            InstrumentReport(
                ratio = fundamentalsService.getRatios(symbol),
                quote = quotes[symbol],
            )
        }
    }
}
