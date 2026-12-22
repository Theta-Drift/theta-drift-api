package io.github.luchiancode.theta_drift_api.services

import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.PROCESSED
import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto
import io.github.luchiancode.theta_drift_api.services.dtos.mappers.toRatedArticles
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RatedArticleService(
    private val articleService: ArticleService,
    private val ratingService: RatingService,
) {
    @Transactional(readOnly = true)
    fun getRatedArticles(limit: Int): List<RatedArticleDto> {
        val articles = articleService.findByStatus(PROCESSED, limit)
        val ratings = ratingService.findByArticleIds(articles.mapNotNull { it.id })

        return articles.toRatedArticles(ratings)
    }
}
