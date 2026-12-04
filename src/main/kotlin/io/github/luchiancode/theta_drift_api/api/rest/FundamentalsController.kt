package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.theta_drift_api.api.TICKER_PATTERN
import io.github.luchiancode.theta_drift_api.api.normalizeQuoteSymbols
import io.github.luchiancode.theta_drift_api.api.normalizeSymbol
import io.github.luchiancode.theta_drift_api.services.fundamentals.FundamentalsService
import io.github.luchiancode.theta_drift_api.services.instrument.InstrumentService
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class FundamentalsController(
    private val fundamentalsService: FundamentalsService,
    private val instrumentService: InstrumentService,
) {
    @GetMapping("/quotes")
    fun quotes(
        @RequestParam @Size(min = 1, max = 20) symbols: List<@NotNull @Pattern(regexp = TICKER_PATTERN) String>,
    ) = fundamentalsService.getQuotes(normalizeQuoteSymbols(symbols))

    @GetMapping("/ratios/{symbol}")
    fun ratios(
        @PathVariable @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ) = fundamentalsService.getRatios(normalizeSymbol(symbol))

    @GetMapping("/instruments")
    fun instruments(
        @RequestParam(defaultValue = "EQUITY") assetClass: AssetClass,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "250") @Min(1) @Max(250) size: Int,
        @RequestParam(defaultValue = "false") refresh: Boolean,
    ) = instrumentService.getInstruments(assetClass, page, size, refresh)
}

