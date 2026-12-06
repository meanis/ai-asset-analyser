package com.mehdi.aiassetanalyser.domain.model

/**
 * A stock ticker symbol, always trimmed and uppercase, so "aapl " and "AAPL" are the same ticker.
 * The format is not otherwise checked: an unknown symbol comes back as "no news found".
 */
@JvmInline
value class Ticker private constructor(val value: String) {

	companion object {
		fun of(raw: String): Ticker {
			val normalized = raw.trim().uppercase()
			require(normalized.isNotEmpty()) { "Ticker must not be blank" }
			return Ticker(normalized)
		}
	}
}
