package io.github.luchiancode.theta_drift_api.services.dtos

import java.time.Instant

data class RatedArticleDto(
    val id: Long,
    val title: String,
    val description: String,
    val link: String?,
    val category: String?,
    val pubDate: Instant,
    val ratings: List<RatedAssetDto>,
)

data class RatedAssetDto(
    val identifier: String,
    val ticker: String?,
    val name: String?,
    val score: Int,
    val confidence: Int,
    val explanation: String,
)
