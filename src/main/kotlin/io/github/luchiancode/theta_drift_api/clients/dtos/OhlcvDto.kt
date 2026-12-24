package io.github.luchiancode.theta_drift_api.clients.dtos

import java.math.BigDecimal
import java.time.Instant

data class OhlcvDto(
    val timestamp: Instant,
    val open: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val close: BigDecimal,
    val volume: BigDecimal? = null,
)
