package io.github.luchiancode.theta_drift_api.clients.llm

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

@Component
class LLMClient(
    builder: RestClient.Builder,
    private val jsonMapper: JsonMapper,
    @param:Value("\${LLM_BASE_URL:}") baseUrl: String,
    @param:Value("\${LLM_API_KEY:}") apiKey: String,
    @param:Value("\${LLM_MODEL:}") private val model: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .defaultHeaders { if (apiKey.isNotBlank()) it.setBearerAuth(apiKey) }
        .build()

    fun complete(prompt: String): String =
        restClient.post()
            .uri("/v1/chat/completions")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                jsonMapper.writeValueAsBytes(
                    mapOf(
                        "model" to model,
                        "messages" to listOf(mapOf("role" to "user", "content" to prompt)),
                    ),
                ),
            )
            .retrieve()
            .body(JsonNode::class.java)
            ?.path("choices")?.path(0)?.path("message")?.path("content")
            ?.asString("")
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("LLM endpoint returned no completion content.")
}
