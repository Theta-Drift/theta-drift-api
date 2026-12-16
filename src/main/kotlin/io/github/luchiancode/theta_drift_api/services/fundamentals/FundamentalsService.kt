package io.github.luchiancode.theta_drift_api.services.fundamentals

import io.github.luchiancode.theta_drift_api.clients.fininfo.FinInfoClient
import io.github.luchiancode.theta_drift_api.db.entities.Quote
import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.QuoteRepository
import io.github.luchiancode.theta_drift_api.db.repositories.RatioRepository
import java.time.Duration
import java.time.Instant
import org.springframework.stereotype.Service

@Service
class FundamentalsService(
    private val finInfoClient: FinInfoClient,
    private val quoteRepository: QuoteRepository,
    private val ratioRepository: RatioRepository,
) {
    private val maxAge = Duration.ofMinutes(2)

    fun getQuotes(tickers: List<String>): Map<String, Quote> {
        val startedAt = Instant.now()
        val cutoff = startedAt.minus(maxAge)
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
        if (latest != null && latest.fetchedAt >= startedAt.minus(maxAge)) {
            return latest
        }

        val fetched = finInfoClient.getRatios(ticker)?.toEntity(startedAt) ?: return null
        return ratioRepository.save(fetched)
    }
}
