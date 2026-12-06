package io.github.luchiancode.theta_drift_api.services.fundamentals

import io.github.luchiancode.eulerpool_adapter.services.fundamentals.FundamentalsService as EulerpoolFundamentalsService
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
    private val eulerpoolFundamentalsService: EulerpoolFundamentalsService,
    private val quoteRepository: QuoteRepository,
    private val ratioRepository: RatioRepository,
) {
    private val maxAge = Duration.ofMinutes(2)

    fun getQuotes(symbols: List<String>): Map<String, Quote> {
        val startedAt = Instant.now()
        val cutoff = startedAt.minus(maxAge)
        val quotes = mutableMapOf<String, Quote>()

        for (symbol in symbols) {
            val latest = quoteRepository.findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol)
            if (latest != null && latest.fetchedAt >= cutoff) quotes[symbol] = latest
        }

        val missing = symbols.filterNot(quotes::containsKey)
        if (missing.isNotEmpty()) {
            val fetched = eulerpoolFundamentalsService.getQuotes(missing, startedAt)
                .mapValues { (_, quote) -> quote.toEntity() }

            quotes.putAll(fetched)
            quoteRepository.saveAll(fetched.values)
        }
        return symbols.mapNotNull { symbol -> quotes[symbol]?.let { symbol to it } }.toMap()
    }

    fun getRatios(symbol: String): Ratio? {
        val startedAt = Instant.now()
        val latest = ratioRepository.findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol)
        if (latest != null && latest.fetchedAt >= startedAt.minus(maxAge)) {
            return latest
        }

        val fetched = eulerpoolFundamentalsService.getRatios(symbol, startedAt)?.toEntity() ?: return null
        return ratioRepository.save(fetched)
    }
}
