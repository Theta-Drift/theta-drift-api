package io.github.luchiancode.theta_drift_api.clients.dtos

import java.math.BigDecimal

data class RatiosDto(
    val symbol: String,
    val currentPrice: BigDecimal? = null,
    val marketCap: BigDecimal? = null,
    val enterpriseValue: BigDecimal? = null,
    val averageVolume: BigDecimal? = null,
    val currentRatio: BigDecimal? = null,
    val quickRatio: BigDecimal? = null,
    val debtToEquity: BigDecimal? = null,
    val dividendYield: BigDecimal? = null,
    val trailingEps: BigDecimal? = null,
    val enterpriseToEbitda: BigDecimal? = null,
    val enterpriseToRevenue: BigDecimal? = null,
    val freeCashflow: BigDecimal? = null,
    val priceToBook: BigDecimal? = null,
    val trailingPE: BigDecimal? = null,
    val priceToSalesTrailing12Months: BigDecimal? = null,
    val returnOnAssets: BigDecimal? = null,
    val returnOnEquity: BigDecimal? = null,
)
