package io.github.luchiancode.theta_drift_api.clients.decision

import io.github.luchiancode.theta_drift_api.clients.dtos.SelectedInstrumentsDto
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class DecisionClient(
    @param:Qualifier("decisionRestClient") private val restClient: RestClient,
    @param:Value("\${decision.model}") private val model: String,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun filterRelevantInstruments(
        title: String,
        description: String,
        instruments: List<Instrument>,
    ): List<Instrument> {
        val state = "$title\n\n$description"

        return instruments.chunked(254).flatMap { batch ->
            val keyed = batch.associateBy { "${it.assetClass}:${it.identifier}" }
            val criteria = keyed.mapValues { (_, i) -> "${i.name} (${i.sector})" } +
                ("none" to "None of these assets are relevant")

            val response = restClient.post()
                .uri("/v1/systemone")
                .body(
                    mapOf(
                        "model" to model,
                        "state" to state,
                        "questions" to mapOf(
                            "relevant" to mapOf(
                                "type" to "choice",
                                "instructions" to "Which of these assets is this financial article relevant to or likely to impact?",
                                "criteria" to criteria,
                            ),
                        ),
                    ),
                )
                .retrieve()
                .body(SelectedInstrumentsDto::class.java)
                ?: throw IllegalStateException("Decision model returned an empty response.")

            val answer = response.answers["relevant"] ?: return@flatMap emptyList()
            val noneProb = answer.probabilities["none"] ?: 0.0
            val selected = keyed.filterKeys { key ->
                val p = answer.probabilities[key] ?: 0.0
                p >= 0.1 && p > noneProb
            }

            logger.info("Decision: choice={}, none={}, selected={}", answer.choice, noneProb, selected.keys)
            selected.values
        }
    }
}
