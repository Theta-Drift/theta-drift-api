package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional

interface OhlcvRepository : JpaRepository<Ohlcv, Long> {
    fun findByTickerAndInterval(ticker: String, interval: String): List<Ohlcv>

    @Transactional
    fun upsertAll(ticker: String, interval: String, candles: List<Ohlcv>): List<Ohlcv> {
        val existing = findByTickerAndInterval(ticker, interval).associate { it.timestamp to it.id }

        return saveAll(
            candles.map {
                Ohlcv(
                    id = existing[it.timestamp],
                    ticker = it.ticker,
                    interval = it.interval,
                    timestamp = it.timestamp,
                    open = it.open,
                    high = it.high,
                    low = it.low,
                    close = it.close,
                    volume = it.volume,
                )
            },
        )
    }
}
