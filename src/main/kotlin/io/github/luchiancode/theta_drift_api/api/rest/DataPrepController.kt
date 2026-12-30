package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.services.dataprep.DataPrepService
import io.github.luchiancode.theta_drift_api.services.dataprep.ProcessStep
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

// TODO: Gate these endpoints by user role once authentication/authorization is in place.
@RestController
class DataPrepController(private val dataPrepService: DataPrepService) {

    // 'ae', 'ar', 'at', 'au', 'be', 'br', 'ca', 'ch', 'cl', 'cn', 'co', 'cz', 'de', 'dk', 'ee', 'eg', 'es', 'fi', 'fr',
    // 'gb', 'gr', 'hk', 'hu', 'id', 'ie', 'il', 'in', 'is', 'it', 'jp', 'kr', 'kw', 'lk', 'lt', 'lv', 'mx', 'my', 'nl',
    // 'no', 'nz', 'pe', 'ph', 'pk', 'pl', 'pt', 'qa', 'ro', 'ru', 'sa', 'se', 'sg', 'sr', 'th', 'tr', 'tw', 'us', 've',
    // 'vn' or 'za'
    @GetMapping("/data-prep/seed")
    fun seedInstruments(
        @RequestParam assetClass: AssetClass,
        @RequestParam @Min(1) limit: Int,
        @RequestParam(defaultValue = "us") @Pattern(regexp = "[a-zA-Z]{2}") country: String,
    ) = dataPrepService.seedInstruments(assetClass, limit, country.lowercase())

    @GetMapping("/data-prep/process")
    fun processInstruments(
        @RequestParam @Pattern(regexp = "dedupe|enhance|embed|all") step: String,
    ) = dataPrepService.processInstruments(ProcessStep.valueOf(step.uppercase()))
}
