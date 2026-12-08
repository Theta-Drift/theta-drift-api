package io.github.luchiancode.theta_drift_api.clients.finanalysis

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.services.report.InstrumentReport
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import tools.jackson.databind.JsonNode

@Component
class FinAnalysisAgentClient(
    builder: RestClient.Builder,
    @param:Value("\${fin-analysis-agent.base-url}") baseUrl: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/')).build()

    fun rate(
        article: Article,
        instruments: List<Instrument>,
        report: Map<String, InstrumentReport>,
    ): JsonNode? = restClient.post()
        .uri("/api/v1/rate")
        .body(
            mapOf(
                "article" to mapOf("id" to article.id.toString(), "title" to article.title, "body" to article.description),
                "instruments" to instruments,
                "report" to report,
            ),
        )
        .retrieve()
        .body(JsonNode::class.java)
}
