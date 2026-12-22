package io.github.luchiancode.theta_drift_api.jobs

import io.github.luchiancode.theta_drift_api.clients.DecisionClient
import io.github.luchiancode.theta_drift_api.clients.FinAnalysisAgentClient
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.*
import io.github.luchiancode.theta_drift_api.services.ArticleService
import io.github.luchiancode.theta_drift_api.services.FundamentalsService
import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(name = ["POLLING_ENABLED"], havingValue = "true")
class ArticleIngestionJob(
    private val articleService: ArticleService,
    private val instrumentService: InstrumentService,
    private val decisionClient: DecisionClient,
    private val fundamentalsService: FundamentalsService,
    private val finAnalysisAgentClient: FinAnalysisAgentClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    fun pollLatestArticles() {
        if (!instrumentService.hasEmbeddings()) return

        logger.info("Polling")

        articleService.getLatestArticles()
            .filter { it.status == PENDING }
            .forEach { article ->
                article.status = try {
                    val candidates = instrumentService.findClosestTo(article.embedding)
                    val relevant = decisionClient.filterRelevantInstruments(article.title, article.body, candidates)

                    if (relevant.isEmpty()) {
                        NO_OP
                    } else {
                        val report = fundamentalsService.buildReport(relevant)

                        finAnalysisAgentClient.rate(article, relevant, report).also {
                            check(it?.path("status")?.asString() == "received") {
                                "Article ${article.id} did not reach the agent"
                            }
                        }
                        IN_PROGRESS
                    }
                } catch (e: Exception) {
                    logger.warn("Article {} failed: {}", article.id, e.message, e)
                    FAILED
                }
                articleService.save(article)
            }
    }
}
