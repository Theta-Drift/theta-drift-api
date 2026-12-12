package io.github.luchiancode.theta_drift_api.api.dtos

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class RatingDto(
    @field:NotBlank val symbol: String,
    @field:Min(-100) @field:Max(100) val score: Int,
    @field:Min(0) @field:Max(100) val confidence: Int,
    @field:NotBlank val explanation: String,
)
