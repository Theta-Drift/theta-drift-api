package io.github.luchiancode.theta_drift_api.api

internal const val TICKER_PATTERN = "(?U)\\s*[A-Za-z0-9.^=_&+\\-]{1,500}\\s*"

internal fun normalizeTicker(ticker: String): String = ticker.trim().uppercase()

internal fun normalizeQuoteTickers(tickers: List<String>): List<String> =
    tickers.map(::normalizeTicker).distinct()
    
