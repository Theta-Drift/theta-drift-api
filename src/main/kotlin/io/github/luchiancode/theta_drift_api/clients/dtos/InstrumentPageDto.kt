package io.github.luchiancode.theta_drift_api.clients.dtos

data class InstrumentPageDto(
    val items: List<InstrumentDto> = emptyList(),
    val total: Int = 0,
    val offset: Int = 0,
    val nextOffset: Int? = null,
)
