package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv
import java.time.Instant
import org.springframework.data.jpa.repository.JpaRepository

interface OhlcvRepository : JpaRepository<Ohlcv, Long> {
    fun findFirstBySymbolOrderByTimestampDesc(symbol: String): Ohlcv?

    fun findBySymbolAndTimestampBetweenOrderByTimestampAsc(
        symbol: String,
        from: Instant,
        to: Instant,
    ): List<Ohlcv>
}
