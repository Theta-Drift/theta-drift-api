package io.github.luchiancode.theta_drift_api.services.dtos

import java.time.Instant

data class RatedArticleDto(
    val id: Long,
    val title: String,
    val body: String,
    val publisher: String?,
    val originalUrl: String?,
    val thumbnail: String?,
    val publishedAt: Instant,
    val ratings: List<RatedAssetDto>,
)

data class RatedAssetDto(
    val ticker: String,
    val name: String?,
    val score: Int,
    val confidence: Int,
    val explanation: String,
)
