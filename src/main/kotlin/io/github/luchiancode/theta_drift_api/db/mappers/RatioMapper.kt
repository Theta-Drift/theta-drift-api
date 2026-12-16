package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.theta_drift_api.clients.dtos.RatiosDto
import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import java.time.Instant

fun RatiosDto.toEntity(fetchedAt: Instant) = Ratio(
    ticker = symbol,
    currentPrice = currentPrice,
    marketCap = marketCap,
    enterpriseValue = enterpriseValue,
    averageVolume = averageVolume,
    currentRatio = currentRatio,
    quickRatio = quickRatio,
    debtToEquity = debtToEquity,
    dividendYield = dividendYield,
    trailingEps = trailingEps,
    enterpriseToEbitda = enterpriseToEbitda,
    enterpriseToRevenue = enterpriseToRevenue,
    freeCashflow = freeCashflow,
    priceToBook = priceToBook,
    trailingPE = trailingPE,
    priceToSalesTrailing12Months = priceToSalesTrailing12Months,
    returnOnAssets = returnOnAssets,
    returnOnEquity = returnOnEquity,
    fetchedAt = fetchedAt,
)
