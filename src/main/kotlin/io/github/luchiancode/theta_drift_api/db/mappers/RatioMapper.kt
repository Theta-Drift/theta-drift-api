package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.eulerpool_adapter.domain.EPRatio
import io.github.luchiancode.theta_drift_api.db.entities.Ratio

fun EPRatio.toEntity() = Ratio(
    symbol = symbol,
    asOf = asOf,
    updatedAt = updatedAt,
    fetchedAt = fetchedAt,
    data = data,
)
