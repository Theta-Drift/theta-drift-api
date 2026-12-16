package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.theta_drift_api.clients.dtos.ArticleDetailsDto
import io.github.luchiancode.theta_drift_api.db.entities.Article

fun ArticleDetailsDto.toEntity() = Article(
    externalId = externalId,
    title = title,
    body = body.orEmpty(),
    publisher = publisher,
    originalUrl = originalUrl,
    thumbnail = thumbnail,
    publishedAt = publishedAt,
)
