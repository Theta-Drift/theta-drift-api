package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.service.instrument.InstrumentSeedService
import jakarta.validation.constraints.Min
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class InstrumentController(private val instrumentSeedService: InstrumentSeedService) {
    @GetMapping("/instruments/seed")
    fun seedInstruments(@RequestParam @Min(1) limit: Int) = instrumentSeedService.seed(limit)
}
