package io.github.luchiancode.theta_drift_api.services.rating

import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.db.repositories.RatingRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class RatingService(
    private val articleRepository: ArticleRepository,
    private val instrumentRepository: InstrumentRepository,
    private val ratingRepository: RatingRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    
    // TODO: LOCKING
    @Transactional
    fun saveRatings(articleId: Long, ratings: List<RatingDto>) {
        val article = articleRepository.findByIdOrNull(articleId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Article $articleId not found")

        val identifiedSymbols = ratings.associateBy { it.symbol }

        val instruments = instrumentRepository.findByTickerIn(identifiedSymbols.keys)
            .mapNotNull { instrument -> instrument.ticker?.let { it to instrument } }
            .toMap()

        val rated = ratingRepository.findByArticleId(articleId).map { it.instrument.id }.toSet()

        // splits into two lists: symbols with the article already rated and new symbols
        val (conflicts, new) = identifiedSymbols.values.partition { instruments.getValue(it.symbol).id in rated }

        conflicts.forEach { logger.error("Article {} already has a rating for {}", articleId, it.symbol) }

        ratingRepository.saveAll(
            new.map { Rating(article, instruments.getValue(it.symbol), it.score, it.confidence, it.explanation) },
        )
    }
}
