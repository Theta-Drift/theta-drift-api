package io.github.luchiancode.theta_drift_api.article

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
            articleClient.getLatestArticles(5).articlesList
        } catch (e: Exception) {
            logger.warn("Unable to fetch latest articles from eulerpool-adapter")
            return
        }

        for (article in articles) {
            val alreadySeen = try {
                articleRepository.existsByGuid(article.guid)
            } catch (_: DataAccessException) {
                logger.warn("Unable to check article {}", article.guid)
                true
            }
            if (alreadySeen) continue

            val entity = Article(
                guid = article.guid,
                status = ArticleProcessingStatus.IN_PROGRESS,
            )


            // TO DO: processing
            try {
                articleRepository.save(entity)

            } catch (_: DataAccessException) {
                logger.warn("Unable to save article {}", article.guid)
            }
        }
    }
}
