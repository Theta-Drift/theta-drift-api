package io.github.luchiancode.theta_drift_api.services.ohlcv

import io.github.luchiancode.eulerpool_adapter.services.ohlcv.OhlcvService as EulerpoolOhlcvService
import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.OhlcvRepository
import java.time.Duration
import java.time.Instant
import org.springframework.stereotype.Service

@Service
class OhlcvService(
    private val eulerpoolOhlcvService: EulerpoolOhlcvService,
    private val ohlcvRepository: OhlcvRepository,
) {
    private val lookback = Duration.ofDays(365)
    private val barInterval = Duration.ofDays(1)

    fun getOhlcv(ticker: String): List<Ohlcv> {
        val now = Instant.now()
        val from = now.minus(lookback)
        val latest = ohlcvRepository.findFirstByTickerOrderByTimestampDesc(ticker)

        if (latest == null) {
            val fetched = eulerpoolOhlcvService.getOhlcv(ticker, from, now)
            if (fetched.isNotEmpty()) {
                ohlcvRepository.saveAll(fetched.map { it.toEntity() })
            }
        } else if (!now.isBefore(latest.timestamp.plus(barInterval))) {
            val newCandles = eulerpoolOhlcvService
                .getOhlcv(ticker, latest.timestamp.plusSeconds(1), now)
                .filter { it.timestamp.isAfter(latest.timestamp) }

            if (newCandles.isNotEmpty()) {
                ohlcvRepository.saveAll(newCandles.map { it.toEntity() })
            }
        }

        return ohlcvRepository.findByTickerAndTimestampBetweenOrderByTimestampAsc(ticker, from, now)
    }
}
