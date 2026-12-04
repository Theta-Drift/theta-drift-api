package io.github.luchiancode.theta_drift_api.clients.dtos

data class SelectedInstrumentsDto(
    val answers: Map<String, AnswerSelectedInstrumentsDto> = emptyMap(),
)

data class AnswerSelectedInstrumentsDto(
    val choice: String? = null,
    val confidence: Double = 0.0,
    val probabilities: Map<String, Double> = emptyMap(),
)
