package io.github.luchiancode.theta_drift_api.db.mappers

import io.github.luchiancode.eulerpool_adapter.domain.EPArticle
import io.github.luchiancode.theta_drift_api.db.entities.Article

fun EPArticle.toEntity() = Article(
    guid = guid,
    pubDate = pubDate,
    title = title,
    description = description,
    link = link,
    category = category,
)
