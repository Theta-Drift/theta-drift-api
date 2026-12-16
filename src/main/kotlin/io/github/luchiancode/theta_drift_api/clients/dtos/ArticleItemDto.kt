package io.github.luchiancode.theta_drift_api.clients.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

data class ArticleItemDto(
    @param:JsonProperty("uuid") val externalId: String,
    val title: String? = null,
    @param:JsonProperty("published_at") val publishedAt: Instant? = null,
    val publisher: String? = null,
)
