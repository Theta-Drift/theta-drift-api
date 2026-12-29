package io.github.luchiancode.theta_drift_api.services

import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.FAILED
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.NO_OP
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.PROCESSED
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto
import io.github.luchiancode.theta_drift_api.services.dtos.mappers.toRatedArticleDto
import io.github.luchiancode.theta_drift_api.services.dtos.mappers.toRatedArticles
import io.github.luchiancode.theta_drift_api.services.events.ArticleRatedEvent
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class RatingArticleService(
    private val articleService: ArticleService,
    private val instrumentService: InstrumentService,
    private val ratingService: RatingService,
    private val eventPublisher: ApplicationEventPublisher,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    // UI
    @Transactional(readOnly = true)
    fun getRatedArticles(tickers: List<String>, limit: Int): List<RatedArticleDto> {
        val articles =
            if (tickers.isEmpty()) articleService.findByStatus(PROCESSED, limit)
            else articleService.findRatedByTickers(tickers, limit)
        val ratings = ratingService.findByArticleIds(articles.mapNotNull { it.id })

        return articles.toRatedArticles(ratings)
    }

    // UI
    @Transactional(readOnly = true)
    fun getRatedArticle(articleId: Long): RatedArticleDto {
        val article = articleService.findById(articleId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Article $articleId not found")
        return article.toRatedArticleDto(ratingService.findByArticleIds(listOf(articleId)))
    }

    @Transactional
    fun saveRatings(articleId: Long, ratings: List<RatingDto>, failed: Boolean) {
        val article = articleService.findForUpdateById(articleId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Article $articleId not found")

        article.status = when {
            failed -> FAILED
            ratings.isEmpty() -> NO_OP
            else -> PROCESSED
        }
        if (ratings.isEmpty()) return

        val identifiedTickers = ratings.associateBy { it.ticker }

        val instruments = instrumentService.findByTickerIn(identifiedTickers.keys).associateBy { it.ticker }

        val rated = ratingService.findByArticleId(articleId).map { it.instrument.id }.toSet()

        // splits into two lists: tickers with the article already rated and new tickers
        val (conflicts, new) = identifiedTickers.values.partition { instruments.getValue(it.ticker).id in rated }

        conflicts.forEach { logger.error("Article {} already has a rating for {}", articleId, it.ticker) }

        val saved = ratingService.saveAll(
            new.map {
                Rating(
                    article = article,
                    instrument = instruments.getValue(it.ticker),
                    score = it.score,
                    confidence = it.confidence,
                    explanation = it.explanation,
                )
            },
        )

        eventPublisher.publishEvent(ArticleRatedEvent(article.toRatedArticleDto(saved)))
    }
}
