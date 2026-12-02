package io.github.luchiancode.theta_drift_api.service.article

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.eulerpool.client.ArticleClient
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ArticleIngestionScheduler(
    private val articleClient: ArticleClient,
    private val articleRepository: ArticleRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = "\${articles.poll-interval-ms:60000}", initialDelayString = "\${articles.poll-initial-delay-ms:10000}")
    fun pollLatestArticles() {
        val articles = try {
            articleClient.getLatestArticles(20).articlesList
        } catch (e: Exception) {
            logger.warn("Unable to fetch latest articles from eulerpool-adapter")
            return
        }

        for (article in articles) {
            val alreadySeen = try {
                articleRepository.existsByExternalId(article.id)
            } catch (_: DataAccessException) {
                logger.warn("Unable to check article {}", article.id)
                true
            }
            if (alreadySeen) continue

            val entity = Article(
                externalId = article.id,
                status = ArticleProcessingStatus.IN_PROGRESS,
            )


            // TO DO: processing
            try {
                articleRepository.save(entity)

            } catch (_: DataAccessException) {
                logger.warn("Unable to save article {}", article.id)
            }
        }
    }
}
