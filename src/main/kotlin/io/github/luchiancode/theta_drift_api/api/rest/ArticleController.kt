package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.api.TICKER_PATTERN
import io.github.luchiancode.theta_drift_api.api.normalizeSymbol
import io.github.luchiancode.theta_drift_api.services.article.ArticleService
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class ArticleController(private val articleService: ArticleService) {
    @GetMapping("/articles")
    fun marketArticles(
        @RequestParam(defaultValue = "25") @Min(1) @Max(1000) limit: Int,
    ) = articleService.getArticles(limit)

    @GetMapping("/articles/latest")
    fun latestArticles() = articleService.getLatestArticles()

    @GetMapping("/articles/search")
    fun searchArticles(
        @RequestParam @NotBlank @Size(max = 500) query: String,
        @RequestParam @Min(1) @Max(30) days: Int,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) limit: Int,
    ) = articleService.searchArticles(query.trim(), days, limit)

    @GetMapping("/tickers/{symbol}/articles")
    fun tickerArticles(
        @PathVariable @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ) = articleService.getArticlesForTicker(normalizeSymbol(symbol))
}
