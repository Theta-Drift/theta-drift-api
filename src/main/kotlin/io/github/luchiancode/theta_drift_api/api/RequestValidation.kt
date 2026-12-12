package io.github.luchiancode.theta_drift_api.api

internal const val TICKER_PATTERN = "(?U)\\s*[A-Za-z0-9.^=_&+\\-]{1,500}\\s*"

internal fun normalizeSymbol(symbol: String): String = symbol.trim().uppercase()

internal fun normalizeQuoteSymbols(symbols: List<String>): List<String> =
    symbols.map(::normalizeSymbol).distinct()
    
