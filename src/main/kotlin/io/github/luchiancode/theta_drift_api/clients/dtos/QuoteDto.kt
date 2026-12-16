package io.github.luchiancode.theta_drift_api.clients.dtos

import java.math.BigDecimal
import java.time.Instant

data class QuoteDto(
    val symbol: String,
    val name: String? = null,
    val exchange: String? = null,
    val currency: String? = null,
    val regularMarketPrice: BigDecimal? = null,
    val regularMarketTime: Instant? = null,
    val regularMarketChange: BigDecimal? = null,
    val regularMarketChangePercent: BigDecimal? = null,
    val regularMarketVolume: BigDecimal? = null,
    val regularMarketDayLow: BigDecimal? = null,
    val regularMarketDayHigh: BigDecimal? = null,
    val regularMarketOpen: BigDecimal? = null,
    val regularMarketPreviousClose: BigDecimal? = null,
    val fiftyTwoWeekLow: BigDecimal? = null,
    val fiftyTwoWeekHigh: BigDecimal? = null,
    val fiftyDayAverage: BigDecimal? = null,
    val twoHundredDayAverage: BigDecimal? = null,
    val marketCap: BigDecimal? = null,
)
