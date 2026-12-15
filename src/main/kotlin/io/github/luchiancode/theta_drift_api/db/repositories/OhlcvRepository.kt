package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import java.time.Instant
import org.springframework.data.jpa.repository.JpaRepository

interface OhlcvRepository : JpaRepository<Ohlcv, Long> {
    fun findFirstByTickerOrderByTimestampDesc(ticker: String): Ohlcv?

    fun findByTickerAndTimestampBetweenOrderByTimestampAsc(
        ticker: String,
        from: Instant,
        to: Instant,
    ): List<Ohlcv>
}
