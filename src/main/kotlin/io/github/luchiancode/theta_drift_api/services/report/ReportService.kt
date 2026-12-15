package io.github.luchiancode.theta_drift_api.services.report

import io.github.luchiancode.theta_drift_api.api.normalizeTicker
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
        val tickers = instruments
            .mapNotNull { it.ticker?.takeIf(String::isNotBlank)?.let(::normalizeTicker) }
            .distinct()

        if (tickers.isEmpty()) return emptyMap()

        val quotes = fundamentalsService.getQuotes(tickers)

        return tickers.associateWith { ticker ->
            InstrumentReport(
                //TO DO
                ratio = null,
                //ratio = fundamentalsService.getRatios(ticker),
                quote = quotes[ticker],
                ohlcv = ohlcvService.getOhlcv(ticker),
            )
        }
    }
}
