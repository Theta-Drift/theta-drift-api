package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.theta_drift_api.clients.dtos.QuoteDto
import io.github.luchiancode.theta_drift_api.db.entities.Quote
import java.time.Instant

fun QuoteDto.toEntity(fetchedAt: Instant) = Quote(
    ticker = symbol,
    name = name,
    exchange = exchange,
    currency = currency,
    regularMarketPrice = regularMarketPrice,
    regularMarketTime = regularMarketTime,
    regularMarketChange = regularMarketChange,
    regularMarketChangePercent = regularMarketChangePercent,
    regularMarketVolume = regularMarketVolume,
    regularMarketDayLow = regularMarketDayLow,
    regularMarketDayHigh = regularMarketDayHigh,
    regularMarketOpen = regularMarketOpen,
    regularMarketPreviousClose = regularMarketPreviousClose,
    fiftyTwoWeekLow = fiftyTwoWeekLow,
    fiftyTwoWeekHigh = fiftyTwoWeekHigh,
    fiftyDayAverage = fiftyDayAverage,
    twoHundredDayAverage = twoHundredDayAverage,
    marketCap = marketCap,
    fetchedAt = fetchedAt,
)
