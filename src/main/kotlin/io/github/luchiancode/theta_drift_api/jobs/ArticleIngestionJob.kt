package io.github.luchiancode.theta_drift_api.jobs

import io.github.luchiancode.theta_drift_api.clients.decision.DecisionClient
import io.github.luchiancode.theta_drift_api.clients.finanalysis.FinAnalysisAgentClient
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus.*
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.repositories.ArticleRepository
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.services.article.ArticleService
import io.github.luchiancode.theta_drift_api.services.report.ReportService
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

object InstrumentsSeededEvent

@Component
@ConditionalOnProperty(name = ["POLLING_ENABLED"], havingValue = "true")
class ArticleIngestionJob(
    private val articleService: ArticleService,
    private val articleRepository: ArticleRepository,
    private val instrumentRepository: InstrumentRepository,
    private val decisionClient: DecisionClient,
    private val reportService: ReportService,
    private val finAnalysisAgentClient: FinAnalysisAgentClient,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    // value visible by other threads
    @Volatile
    private var instruments: List<Instrument> = emptyList()

    @PostConstruct
    @EventListener(InstrumentsSeededEvent::class)
    fun reloadInstruments() {
        instruments = instrumentRepository.findAll()
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    fun pollLatestArticles() {
        val instruments = instruments.ifEmpty { return }

        logger.info("Polling")

        articleService.getLatestArticles()
            .filter { it.status == PENDING }
            .forEach { article ->
                article.status = try {
                    val relevant = decisionClient.filterRelevantInstruments(article.title, article.body, instruments)
                    if (relevant.isEmpty()) {
                        NO_OP
                    } else {
                        val report = reportService.buildReport(relevant)
                        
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
                articleRepository.save(article)
            }
    }
}
