package io.github.luchiancode.theta_drift_api.services.dtos.mappers

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto
import io.github.luchiancode.theta_drift_api.services.dtos.RatedAssetDto


fun Article.toRatedArticleDto(ratings: List<Rating>) = RatedArticleDto(
    id = id!!,
    title = title,
    body = body,
    publisher = publisher,
    originalUrl = originalUrl,
    thumbnail = thumbnail,
    publishedAt = publishedAt,
    ratings = ratings.map(Rating::toRatedAssetDto),
)

fun Rating.toRatedAssetDto() = RatedAssetDto(
    ticker = instrument.ticker,
    name = instrument.name,
    score = score,
    confidence = confidence,
    explanation = explanation,
)

fun List<Article>.toRatedArticles(ratings: List<Rating>): List<RatedArticleDto> {
    val ratingsByArticleId = ratings.groupBy { it.article.id }
    return map { it.toRatedArticleDto(ratingsByArticleId[it.id].orEmpty()) }
}
