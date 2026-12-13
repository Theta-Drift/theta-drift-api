package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.api.TICKER_PATTERN
import io.github.luchiancode.theta_drift_api.api.normalizeQuoteSymbols
import io.github.luchiancode.theta_drift_api.services.fundamentals.FundamentalsService
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class FundamentalsController(
    private val fundamentalsService: FundamentalsService,
) {
    @GetMapping("/quotes")
    fun quotes(
        @RequestParam @Size(min = 1, max = 20) symbols: List<@NotNull @Pattern(regexp = TICKER_PATTERN) String>,
    ) = fundamentalsService.getQuotes(normalizeQuoteSymbols(symbols))
}
