package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class InstrumentController(private val instrumentService: InstrumentService) {
    // UI
    @GetMapping("/instruments/tickers")
    fun getInstruments() = instrumentService.findAll()
}
