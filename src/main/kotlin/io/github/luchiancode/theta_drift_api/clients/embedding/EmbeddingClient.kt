package io.github.luchiancode.theta_drift_api.clients.embedding

import io.github.luchiancode.theta_drift_api.clients.dtos.EmbeddingResponseDto
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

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
            .body(EmbeddingResponseDto::class.java)

        val vector = response?.data?.firstOrNull()?.embedding
        if (vector.isNullOrEmpty()) {
            throw IllegalStateException("Embedding endpoint returned no embedding vector.")
        }

        return vector.toFloatArray()
    }
}
