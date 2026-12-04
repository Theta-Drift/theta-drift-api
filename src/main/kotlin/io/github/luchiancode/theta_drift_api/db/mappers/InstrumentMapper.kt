package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.eulerpool_adapter.domain.EPInstrument
import io.github.luchiancode.theta_drift_api.db.entities.Instrument

fun EPInstrument.toEntity() = Instrument(
    assetClass = assetClass,
    identifier = identifier,
    isin = isin,
    ticker = ticker,
    name = name,
    sector = sector,
    wkn = wkn,
)
