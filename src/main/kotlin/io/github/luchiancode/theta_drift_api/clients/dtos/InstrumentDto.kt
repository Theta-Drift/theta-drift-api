package io.github.luchiancode.theta_drift_api.clients.dtos

data class InstrumentDto(
    val symbol: String,
    val name: String? = null,
    val assetClass: String,
    val aliases: List<String> = emptyList(),
    val exchange: String? = null,
    val currency: String? = null,
    val reportCurrency: String? = null,
)
