package io.github.luchiancode.theta_drift_api.clients.embedding

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import tools.jackson.databind.JsonNode

@Component
class EmbeddingClient(
    builder: RestClient.Builder,
    @param:Value("\${embedding.base-url}") baseUrl: String,
    @param:Value("\${embedding.api-key:}") apiKey: String,
    @param:Value("\${embedding.model}") private val model: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .defaultHeaders { if (apiKey.isNotBlank()) it.setBearerAuth(apiKey) }
        .build()

    fun embed(text: String): FloatArray {
        val response = restClient.post()
            .uri("/embeddings")
            .body(mapOf("model" to model, "input" to text))
            .retrieve()
            .body(JsonNode::class.java)

        val vector = response?.path("data")?.path(0)?.path("embedding")

        if (vector == null || !vector.isArray || vector.size() == 0) {
            throw IllegalStateException("Embedding endpoint returned no embedding vector.")
        }

        return FloatArray(vector.size()) { index -> vector[index].floatValue() }
    }
}

