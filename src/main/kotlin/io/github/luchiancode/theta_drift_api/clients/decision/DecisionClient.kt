package io.github.luchiancode.theta_drift_api.clients.decision

import io.github.luchiancode.theta_drift_api.clients.dtos.SelectedInstrumentsDto
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class DecisionClient(
    builder: RestClient.Builder,
    @param:Value("\${DECISION_BASE_URL:}") baseUrl: String,
    @param:Value("\${DECISION_API_KEY:}") apiKey: String,
    @param:Value("\${DECISION_MODEL:}") private val model: String,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .defaultHeaders { if (apiKey.isNotBlank()) it.setBearerAuth(apiKey) }
        .build()

    fun filterRelevantInstruments(
        title: String,
        body: String,
        instruments: List<Instrument>,
    ): List<Instrument> {
        val state = "$title\n\n$body"

        return instruments.chunked(25).flatMap { batch ->
            val criteria = batch.associate { it.ticker to it.description.orEmpty() } +
                    ("none" to "None of these assets are relevant")

            val questions = mapOf(
                "relevant" to mapOf(
                    "type" to "choice",
                    "instructions" to "Which of these assets is this financial article relevant to or likely to have a considerable impact?",
                    "criteria" to criteria,
                ),
            )

            val response = restClient.post()
                .uri("/v1/systemone")
                .body(mapOf("model" to model, "state" to state, "questions" to questions))
                .retrieve()
                .body(SelectedInstrumentsDto::class.java)

            val answer = response?.answers["relevant"] ?: return@flatMap emptyList()

            if (answer.choice == "none") return@flatMap emptyList()

            logger.info("Selected: {}", answer.probabilities.filterValues { it > (answer.probabilities["none"] ?: 0.0) })

            batch.filter { (answer.probabilities[it.ticker] ?: 0.0) >= (answer.probabilities["none"] ?: 0.0) }
        }
    }
}
