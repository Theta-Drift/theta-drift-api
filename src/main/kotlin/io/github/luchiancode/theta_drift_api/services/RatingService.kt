package io.github.luchiancode.theta_drift_api.services

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.db.repositories.RatingRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RatingService(
    private val ratingRepository: RatingRepository,
) {
    @Transactional(readOnly = true)
    fun getArticlesForTicker(ticker: String): List<Article> =
        ratingRepository.findByInstrumentTickerIgnoreCaseOrderByArticlePublishedAtDesc(ticker)
            .map { it.article }
            .distinctBy { it.id }

    fun findByArticleId(articleId: Long): List<Rating> =
        ratingRepository.findByArticleId(articleId)

    fun findByArticleIds(articleIds: Collection<Long>): List<Rating> =
        ratingRepository.findByArticleIdIn(articleIds)

    fun saveAll(ratings: List<Rating>): List<Rating> =
        ratingRepository.saveAll(ratings)
}
