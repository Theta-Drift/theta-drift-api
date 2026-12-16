package io.github.luchiancode.theta_drift_api.clients.articlesource

import io.github.luchiancode.theta_drift_api.clients.dtos.ArticleDetailsDto
import io.github.luchiancode.theta_drift_api.clients.dtos.ArticleDetailsResponseDto
import io.github.luchiancode.theta_drift_api.clients.dtos.ArticleItemDto
import io.github.luchiancode.theta_drift_api.clients.dtos.ArticlePageDto
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
class ArticleSourceClient(
    builder: RestClient.Builder,
    @param:Value("\${ARTICLE_SOURCE_BASE_URL:https://api.freenewsapi.io/v1}") baseUrl: String,
    @param:Value("\${ARTICLE_SOURCE_API_KEY:}") apiKey: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .defaultHeaders { if (apiKey.isNotBlank()) it.set("x-api-key", apiKey) }
        .build()

    fun getLatestArticles(): List<ArticleItemDto> =
        restClient.get()
            .uri {
                it.path("/news")
                    .queryParam("language", "en")
                    .queryParam("country", "US")
                    .queryParam("topic", "world")
                    .queryParam("order_by", "recent")
                    .queryParam("offset", 0)
                    .build()
            }
            .retrieve()
            .body<ArticlePageDto>()
            ?.data
            .orEmpty()

    fun getDetails(externalId: String): ArticleDetailsDto? =
        restClient.get()
            .uri { it.path("/details").queryParam("uuid", externalId).build() }
            .retrieve()
            .body<ArticleDetailsResponseDto>()
            ?.data
}
