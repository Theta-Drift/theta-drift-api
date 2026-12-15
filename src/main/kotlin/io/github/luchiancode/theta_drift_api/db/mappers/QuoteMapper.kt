package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.eulerpool_adapter.domain.EPQuote
import io.github.luchiancode.theta_drift_api.db.entities.Quote

fun EPQuote.toEntity() = Quote(
    ticker = ticker,
    price = price,
    fetchedAt = fetchedAt,
)
