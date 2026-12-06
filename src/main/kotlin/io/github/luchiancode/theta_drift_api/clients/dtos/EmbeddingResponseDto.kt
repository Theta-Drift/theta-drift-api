package io.github.luchiancode.theta_drift_api.clients.dtos

data class EmbeddingResponseDto(
    val data: List<EmbeddingDataDto> = emptyList(),
)

data class EmbeddingDataDto(
    val embedding: List<Float> = emptyList(),
)
