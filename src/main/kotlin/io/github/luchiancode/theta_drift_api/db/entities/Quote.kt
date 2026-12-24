package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "quotes")
class Quote(
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val ticker: String,
    val name: String?,
    val exchange: String?,
    val currency: String?,
    val regularMarketPrice: BigDecimal?,
    val regularMarketTime: Instant?,
    val regularMarketChange: BigDecimal?,
    val regularMarketChangePercent: BigDecimal?,
    val regularMarketVolume: BigDecimal?,
    val regularMarketDayLow: BigDecimal?,
    val regularMarketDayHigh: BigDecimal?,
    val regularMarketOpen: BigDecimal?,
    val regularMarketPreviousClose: BigDecimal?,
    val fiftyTwoWeekLow: BigDecimal?,
    val fiftyTwoWeekHigh: BigDecimal?,
    val fiftyDayAverage: BigDecimal?,
    val twoHundredDayAverage: BigDecimal?,
    val marketCap: BigDecimal?,
    val fetchedAt: Instant,
)
