package io.github.luchiancode.theta_drift_api.services.article

import io.github.luchiancode.news_aggregator.aggregator.ArticleAggregator
import io.github.luchiancode.news_aggregator.aggregator.SourceArticle
import io.github.luchiancode.theta_drift_api.clients.embedding.EmbeddingClient
import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class ArticleService(
    private val articleAggregator: ArticleAggregator,
    private val articleRepository: ArticleRepository,
    private val embeddingClient: EmbeddingClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun getLatestArticles(): List<Article> {
        val articles = articleAggregator.getLatestArticles()
        val existing = articleRepository.findByExternalIdIn(articles.map { it.id }).associateBy { it.externalId }

        return articles.map { existing[it.id] ?: saveArticle(it) }
    }

    private fun saveArticle(sourceArticle: SourceArticle): Article {
        val article = sourceArticle.toEntity()

        article.embedding = try {
            embeddingClient.embed(listOf(article.title, article.body).joinToString("\n\n"))
        } catch (_: Exception) {
            logger.warn("article failed embedding (externalId={})", article.externalId)
            null
        }
        return articleRepository.save(article)
    }

    fun save(article: Article): Article =
        articleRepository.save(article)

    fun findById(id: Long): Article? =
        articleRepository.findByIdOrNull(id)

    fun findForUpdateById(id: Long): Article? =
        articleRepository.findForUpdateById(id)

    fun findByStatus(status: ArticleProcessingStatus, limit: Int): List<Article> =
        articleRepository.findByStatusOrderByPublishedAtDesc(status, PageRequest.of(0, limit))

    fun searchArticles(query: String, days: Int, limit: Int): List<Article> {
        val since = Instant.now().minus(days.toLong(), ChronoUnit.DAYS)
        val queryVector = embeddingClient.embed(query.trim())

        return articleRepository.searchByEmbedding(queryVector, since, 0.4, PageRequest.of(0, limit))
    }

    fun getArticles(limit: Int): List<Article> =
        articleRepository.findAllByOrderByPublishedAtDesc(PageRequest.of(0, limit))
}
