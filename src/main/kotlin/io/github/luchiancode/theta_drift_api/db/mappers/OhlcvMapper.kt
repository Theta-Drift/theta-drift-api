package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.theta_drift_api.clients.dtos.OhlcvDto
import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv

fun OhlcvDto.toEntity(ticker: String, interval: String) = Ohlcv(
    ticker = ticker,
    interval = interval,
    timestamp = timestamp,
    open = open,
    high = high,
    low = low,
    close = close,
    volume = volume,
)
