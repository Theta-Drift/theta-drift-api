package io.github.luchiancode.theta_drift_api.services

import io.github.luchiancode.theta_drift_api.api.normalizeTicker
import io.github.luchiancode.theta_drift_api.clients.FinInfoClient
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import io.github.luchiancode.theta_drift_api.db.entities.Quote
import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.OhlcvRepository
import io.github.luchiancode.theta_drift_api.db.repositories.QuoteRepository
import io.github.luchiancode.theta_drift_api.db.repositories.RatioRepository
import java.time.Duration
import java.time.Instant
import org.springframework.stereotype.Service

data class InstrumentReport(
    val ratio: Ratio?,
    val quote: Quote?,
    val ohlcv: List<Ohlcv> = emptyList(),
)

@Service
class FundamentalsService(
    private val finInfoClient: FinInfoClient,
    private val quoteRepository: QuoteRepository,
    private val ratioRepository: RatioRepository,
    private val ohlcvRepository: OhlcvRepository,
) {
    private companion object {
        val  TTL = Duration.ofMinutes(2)
        const val OHLCV_PERIOD = "3mo"
        const val OHLCV_INTERVAL = "4h"
    }

    fun getQuotes(tickers: List<String>): Map<String, Quote> {
        val startedAt = Instant.now()
        val cutoff = startedAt.minus(TTL)
        val quotes = mutableMapOf<String, Quote>()

        for (ticker in tickers) {
            val latest = quoteRepository.findFirstByTickerOrderByFetchedAtDescIdDesc(ticker)
            if (latest != null && latest.fetchedAt >= cutoff) quotes[ticker] = latest
        }

        val missing = tickers.filterNot(quotes::containsKey)
        if (missing.isNotEmpty()) {
            val fetched = finInfoClient.getQuotes(missing)
                .mapValues { (_, quote) -> quote.toEntity(startedAt) }

            quotes.putAll(fetched)
            quoteRepository.saveAll(fetched.values)
        }
        return tickers.mapNotNull { ticker -> quotes[ticker]?.let { ticker to it } }.toMap()
    }

    fun getRatios(ticker: String): Ratio? {
        val startedAt = Instant.now()
        val latest = ratioRepository.findFirstByTickerOrderByFetchedAtDescIdDesc(ticker)
        if (latest != null && latest.fetchedAt >= startedAt.minus(TTL)) {
            return latest
        }

        val fetched = finInfoClient.getRatios(ticker)?.toEntity(startedAt) ?: return null
        return ratioRepository.save(fetched)
    }

    fun getOhlcv(ticker: String): List<Ohlcv> {
        val fetched = finInfoClient.getOhlcv(ticker, OHLCV_PERIOD, OHLCV_INTERVAL)
            .map { it.toEntity(ticker, OHLCV_INTERVAL) }

        return ohlcvRepository.upsertAll(ticker, OHLCV_INTERVAL, fetched)
    }

    fun buildReport(instruments: List<Instrument>): Map<String, InstrumentReport> {
        val tickers = instruments
            .map { normalizeTicker(it.ticker) }
            .filter(String::isNotBlank)
            .distinct()

        if (tickers.isEmpty()) return emptyMap()

        val quotes = getQuotes(tickers)

        return tickers.associateWith { ticker ->
            InstrumentReport(
                ratio = getRatios(ticker),
                quote = quotes[ticker],
                ohlcv = getOhlcv(ticker),
            )
        }
    }
}
