package io.github.luchiancode.theta_drift_api.services.rating

import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.PROCESSED
import io.github.luchiancode.theta_drift_api.db.entities.Rating
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.db.repositories.RatingRepository
import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto
import io.github.luchiancode.theta_drift_api.services.mappers.toRatedArticleDto
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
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

    
    @Transactional(readOnly = true)
    fun getRatedArticles(limit: Int): List<RatedArticleDto> =
        toRatedArticles(articleRepository.findByStatusOrderByPubDateDesc(PROCESSED, PageRequest.of(0, limit)))

    @Transactional(readOnly = true)
    fun getRatedArticle(articleId: Long): RatedArticleDto {
        val article = articleRepository.findByIdOrNull(articleId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Article $articleId not found")
        return toRatedArticles(listOf(article)).single()
    }

    private fun toRatedArticles(articles: List<Article>): List<RatedArticleDto> {
        val ratings = ratingRepository.findByArticleIdIn(articles.mapNotNull { it.id })
            .groupBy { it.article.id }

        return articles.map { it.toRatedArticleDto(ratings[it.id].orEmpty()) }
    }

    // TODO: LOCKING
    @Transactional
    fun saveRatings(articleId: Long, ratings: List<RatingDto>) {
        val article = articleRepository.findByIdOrNull(articleId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Article $articleId not found")

        val identifiedTickers = ratings.associateBy { it.ticker }

        val instruments = instrumentRepository.findByTickerIn(identifiedTickers.keys)
            .mapNotNull { instrument -> instrument.ticker?.let { it to instrument } }
            .toMap()

        val rated = ratingRepository.findByArticleId(articleId).map { it.instrument.id }.toSet()

        // splits into two lists: tickers with the article already rated and new tickers
        val (conflicts, new) = identifiedTickers.values.partition { instruments.getValue(it.ticker).id in rated }

        conflicts.forEach { logger.error("Article {} already has a rating for {}", articleId, it.ticker) }

        ratingRepository.saveAll(
            new.map { Rating(article, instruments.getValue(it.ticker), it.score, it.confidence, it.explanation) },
        )
        article.status = PROCESSED
    }
}
