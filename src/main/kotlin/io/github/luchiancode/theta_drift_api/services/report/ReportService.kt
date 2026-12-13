package io.github.luchiancode.theta_drift_api.services.report

import io.github.luchiancode.theta_drift_api.api.normalizeSymbol
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import io.github.luchiancode.theta_drift_api.db.entities.Quote
import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import io.github.luchiancode.theta_drift_api.services.fundamentals.FundamentalsService
import io.github.luchiancode.theta_drift_api.services.ohlcv.OhlcvService
import org.springframework.stereotype.Service

data class InstrumentReport(
    val ratio: Ratio?,
    val quote: Quote?,
    val ohlcv: List<Ohlcv> = emptyList(),
)

@Service
class ReportService(
    private val fundamentalsService: FundamentalsService,
    private val ohlcvService: OhlcvService,
) {
    fun buildReport(instruments: List<Instrument>): Map<String, InstrumentReport> {
        val symbols = instruments
            .mapNotNull { it.ticker?.takeIf(String::isNotBlank)?.let(::normalizeSymbol) }
            .distinct()

        if (symbols.isEmpty()) return emptyMap()

        val quotes = fundamentalsService.getQuotes(symbols)

        return symbols.associateWith { symbol ->
            InstrumentReport(
                //TO DO
                ratio = null,
                //ratio = fundamentalsService.getRatios(symbol),
                quote = quotes[symbol],
                ohlcv = ohlcvService.getOhlcv(symbol),
            )
        }
    }
}
