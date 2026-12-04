package io.github.luchiancode.theta_drift_api.services.article

import io.github.luchiancode.eulerpool_adapter.services.article.ArticleService as EulerpoolArticleService
import io.github.luchiancode.theta_drift_api.clients.embedding.EmbeddingClient
import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class ArticleService(
    private val eulerpoolArticleService: EulerpoolArticleService,
    private val articleRepository: ArticleRepository,
    private val embeddingClient: EmbeddingClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun getLatestArticles(): List<Article> =
        eulerpoolArticleService.getLatestArticles().map { epArticle ->
            val existing = articleRepository.findByGuidAndPubDate(epArticle.guid, epArticle.pubDate)
            if (existing != null) {
                existing
            } else {
                val entity = epArticle.toEntity()
                entity.embedding = runCatching { embedArticle(entity) }
                    .onFailure { logger.warn("Unable to embed article {}: {}", entity.guid, it.message) }
                    .getOrNull()
                articleRepository.save(entity)
            }
        }

    fun searchArticles(query: String, days: Int, limit: Int): List<Article> {
        val since = Instant.now().minus(days.toLong(), ChronoUnit.DAYS)
        val queryVector = embeddingClient.embed(query.trim())

        return articleRepository.searchByEmbedding(queryVector, since, 0.4, PageRequest.of(0, limit))
    }

    fun getArticles(limit: Int) = eulerpoolArticleService.getArticles(limit)

    fun getArticlesForTicker(symbol: String) = eulerpoolArticleService.getArticlesForTicker(symbol)

    private fun embedArticle(article: Article): FloatArray {
        val text = listOf(article.title, article.description)
            .map(String::trim)
            .filter(String::isNotEmpty)
            .joinToString("\n\n")
            
        return embeddingClient.embed(text)
    }
}
