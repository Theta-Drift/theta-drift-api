package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.services.dataprep.DataPrepService
import jakarta.validation.constraints.Min
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

// TODO: Gate these endpoints by user role once authentication/authorization is in place.
// TODO: Also embed each instrument description; for the job, each article gets embedded, searched against all
//  instrument vectors, and the 150 closest instruments are sent to the decider in 6 batches of 25 + 1 "none" (26 options per batch, 156 total slots).
@RestController
class DataPrepController(private val dataPrepService: DataPrepService) {

    @GetMapping("/data-prep/seed")
    fun seedInstruments(
        @RequestParam assetClass: AssetClass,
        @RequestParam @Min(1) limit: Int,
    ) = dataPrepService.seedInstruments(assetClass, limit)

    @GetMapping("/data-prep/process")
    fun processInstruments() = dataPrepService.processInstruments()
}
