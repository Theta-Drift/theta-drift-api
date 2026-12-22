package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.news_aggregator.aggregator.SourceArticle
import io.github.luchiancode.theta_drift_api.db.entities.Article

fun SourceArticle.toEntity(embedding: FloatArray) = Article(
    externalId = id,
    title = title,
    body = body.orEmpty(),
    publisher = publisher,
    originalUrl = originalUrl,
    thumbnail = thumbnail,
    publishedAt = publishedAt,
    embedding = embedding,
)
