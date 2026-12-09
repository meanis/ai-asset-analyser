package com.mehdi.aiassetanalyser.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("app.openai")
data class OpenAiProperties(
	val apiKey: String,
	val model: String,
	val baseUrl: String,
	val timeout: Duration,
) {
	init {
		require(apiKey.isNotBlank()) { "app.openai.api-key must be set (env var OPENAI_API_KEY)" }
		require(model.isNotBlank()) { "app.openai.model must not be blank (env var OPENAI_MODEL)" }
		require(baseUrl.isNotBlank()) { "app.openai.base-url must not be blank" }
		require(timeout.isPositive) { "app.openai.timeout must be positive" }
	}
}

@ConfigurationProperties("app.finnhub")
data class FinnhubProperties(
	val apiKey: String,
	val baseUrl: String,
	val timeout: Duration,
) {
	init {
		require(apiKey.isNotBlank()) { "app.finnhub.api-key must be set (env var FINNHUB_API_KEY)" }
		require(baseUrl.isNotBlank()) { "app.finnhub.base-url must not be blank" }
		require(timeout.isPositive) { "app.finnhub.timeout must be positive" }
	}
}

@ConfigurationProperties("app.alphavantage")
data class AlphaVantageProperties(
	val apiKey: String?,
	val baseUrl: String,
	val timeout: Duration,
) {
	init {
		require(baseUrl.isNotBlank()) { "app.alphavantage.base-url must not be blank" }
		require(timeout.isPositive) { "app.alphavantage.timeout must be positive" }
	}

	val enabled: Boolean
		get() = !apiKey.isNullOrBlank()
}

@ConfigurationProperties("app.news")
data class NewsProperties(
	val lookbackDays: Int,
	val maxArticles: Int,
) {
	init {
		require(lookbackDays > 0) { "app.news.lookback-days must be positive (env var NEWS_LOOKBACK_DAYS)" }
		require(maxArticles > 0) { "app.news.max-articles must be positive (env var MAX_ARTICLES)" }
	}
}
