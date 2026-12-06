package io.github.luchiancode.theta_drift_api.jobs

import io.github.luchiancode.theta_drift_api.clients.decision.DecisionClient
import io.github.luchiancode.theta_drift_api.clients.finanalysis.FinAnalysisClient
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.*
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.services.article.ArticleService
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(name = ["articles.polling-enabled"], havingValue = "true")
class ArticleIngestionJob(
    private val articleService: ArticleService,
    private val articleRepository: ArticleRepository,
    private val instrumentRepository: InstrumentRepository,
    private val decisionClient: DecisionClient,
    private val finAnalysisClient: FinAnalysisClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    fun pollLatestArticles() {
        val instruments = instrumentRepository.findAll().ifEmpty { return }

        articleService.getLatestArticles()
            .filter { it.status == PENDING }
            .forEach { article ->
                article.status = try {
                    val relevant = decisionClient.filterRelevantInstruments(article.title, article.description, instruments)
                    if (relevant.isEmpty()) {
                        NO_OP
                    } else {
                        //finAnalysisClient.rate(article, relevant)
                        IN_PROGRESS
                    }
                } catch (e: Exception) {
                    logger.warn("Article {} failed: {}", article.id, e.message)
                    FAILED
                }
                articleRepository.save(article)
            }
    }
}
