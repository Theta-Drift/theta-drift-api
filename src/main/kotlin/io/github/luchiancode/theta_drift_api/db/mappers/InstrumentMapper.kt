package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.theta_drift_api.clients.dtos.InstrumentDto
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument

fun InstrumentDto.toEntity(assetClass: AssetClass, id: Long? = null) = Instrument(
    ticker = symbol,
    assetClass = assetClass,
    name = name,
    aliases = aliases,
    exchange = exchange,
    currency = currency,
    reportCurrency = reportCurrency,
    id = id,
)
