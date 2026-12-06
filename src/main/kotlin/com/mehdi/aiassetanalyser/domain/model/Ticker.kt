package com.mehdi.aiassetanalyser.domain.model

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
