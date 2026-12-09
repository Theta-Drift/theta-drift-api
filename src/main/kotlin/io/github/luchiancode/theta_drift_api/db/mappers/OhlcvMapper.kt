package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.eulerpool_adapter.domain.EPOhlcv
import io.github.luchiancode.theta_drift_api.db.entities.Ohlcv

fun EPOhlcv.toEntity() = Ohlcv(
    symbol = symbol,
    timestamp = timestamp,
    open = open,
    high = high,
    low = low,
    close = close,
    volume = volume,
)
