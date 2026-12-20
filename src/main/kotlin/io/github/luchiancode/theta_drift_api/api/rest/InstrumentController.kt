package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.services.instrument.InstrumentService
import jakarta.validation.constraints.Min
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

// TODO: we need another controller that removes duplicate instruments then calls an LLM to generate a description for each one also embeds them.
//  For the job:  each article gets embedded, searched against all instrument vectors, and the 96 closest instruments are sent to the decider as options in batches of 24.
@RestController
class InstrumentController(private val instrumentService: InstrumentService) {
    @GetMapping("/instruments/seed")
    fun seedInstruments(@RequestParam assetClass: AssetClass, @RequestParam @Min(1) limit: Int, ) = instrumentService.seedInstruments(limit, assetClass)
}
