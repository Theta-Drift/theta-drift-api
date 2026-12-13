package io.github.luchiancode.theta_drift_api.services.mappers

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto
import io.github.luchiancode.theta_drift_api.services.dtos.RatedAssetDto


fun Article.toRatedArticleDto(ratings: List<Rating>) = RatedArticleDto(
    id = id!!,
    title = title,
    description = description,
    link = link,
    category = category,
    pubDate = pubDate,
    ratings = ratings.map(Rating::toRatedAssetDto),
)

fun Rating.toRatedAssetDto() = RatedAssetDto(
    identifier = instrument.identifier,
    ticker = instrument.ticker,
    name = instrument.name,
    score = score,
    confidence = confidence,
    explanation = explanation,
)

