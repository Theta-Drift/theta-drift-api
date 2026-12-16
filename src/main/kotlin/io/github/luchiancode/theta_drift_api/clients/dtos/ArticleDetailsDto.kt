package io.github.luchiancode.theta_drift_api.clients.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

data class ArticleDetailsDto(
    @param:JsonProperty("uuid") val externalId: String,
    val title: String,
    val thumbnail: String? = null,
    val publisher: String? = null,
    @param:JsonProperty("published_at") val publishedAt: Instant,
    @param:JsonProperty("original_url") val originalUrl: String? = null,
    val body: String? = null,
)
