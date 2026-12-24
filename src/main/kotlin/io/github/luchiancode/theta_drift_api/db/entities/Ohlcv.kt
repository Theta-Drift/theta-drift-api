package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "ohlcv",
    uniqueConstraints = [UniqueConstraint(columnNames = ["ticker", "candle_interval", "candle_timestamp"])],
)
class Ohlcv(
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val ticker: String,
    @Column(name = "candle_interval") val interval: String,
    @Column(name = "candle_timestamp") val timestamp: Instant,
    @Column(name = "open_price") val open: BigDecimal,
    @Column(name = "high_price") val high: BigDecimal,
    @Column(name = "low_price") val low: BigDecimal,
    @Column(name = "close_price") val close: BigDecimal,
    val volume: BigDecimal?,
)
