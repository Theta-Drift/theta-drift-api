package io.github.luchiancode.theta_drift_api.services.article

import io.github.luchiancode.theta_drift_api.clients.articlesource.ArticleSourceClient
import io.github.luchiancode.theta_drift_api.clients.embedding.EmbeddingClient
import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.db.repositories.RatingRepository
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class ArticleService(
    private val articleSourceClient: ArticleSourceClient,
    private val articleRepository: ArticleRepository,
    private val ratingRepository: RatingRepository,
    private val embeddingClient: EmbeddingClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun getLatestArticles(): List<Article> {
        val items = articleSourceClient.getLatestArticles().distinctBy { it.externalId }
        val existing = articleRepository.findByExternalIdIn(items.map { it.externalId }).associateBy { it.externalId }

        return items.mapNotNull { item -> existing[item.externalId] ?: fetchArticle(item.externalId) }
    }

    private fun fetchArticle(externalId: String): Article? {
        Thread.sleep(2_000)

        val article = try {
            articleSourceClient.getDetails(externalId)?.toEntity()
        } catch (_: Exception) {
            logger.warn("article fetch failed")
            null
        } ?: return null

        article.embedding = try {
            embeddingClient.embed(listOf(article.title, article.body).joinToString("\n\n"))
        } catch (_: Exception) {
            logger.warn("article failed embedding (externalId={})", externalId)
            null
        }
        return articleRepository.save(article)
    }

    fun searchArticles(query: String, days: Int, limit: Int): List<Article> {
        val since = Instant.now().minus(days.toLong(), ChronoUnit.DAYS)
        val queryVector = embeddingClient.embed(query.trim())

        return articleRepository.searchByEmbedding(queryVector, since, 0.4, PageRequest.of(0, limit))
    }

    fun getArticles(limit: Int): List<Article> =
        articleRepository.findAllByOrderByPublishedAtDesc(PageRequest.of(0, limit))

    fun getArticlesForTicker(ticker: String): List<Article> =
        ratingRepository.findByInstrumentTickerIgnoreCaseOrderByArticlePublishedAtDesc(ticker)
            .map { it.article }
            .distinctBy { it.id }
}
