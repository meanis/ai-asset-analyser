package com.mehdi.aiassetanalyser.config

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppPropertiesTest {

	@ParameterizedTest
	@MethodSource("invalidProperties")
	fun `rejects an invalid value, naming the property`(invalid: InvalidProperties) {
		val error = assertFailsWith<IllegalArgumentException> { invalid.create() }

		assertEquals(invalid.expectedMessage, error.message)
	}

	data class InvalidProperties(val create: () -> Any, val expectedMessage: String)

	private companion object {
		const val OPENAI_URL = "https://api.openai.com/v1"
		const val FINNHUB_URL = "https://finnhub.io/api/v1"
		const val ALPHAVANTAGE_URL = "https://www.alphavantage.co"
		val FIVE_SECONDS: Duration = Duration.ofSeconds(5)

		@JvmStatic
		fun invalidProperties() = listOf(
			argumentSet(
				"blank OpenAI API key",
				InvalidProperties(
					create = { OpenAiProperties("", "gpt-4o-mini", OPENAI_URL, FIVE_SECONDS) },
					expectedMessage = "app.openai.api-key must be set (env var OPENAI_API_KEY)",
				),
			),
			argumentSet(
				"blank OpenAI model",
				InvalidProperties(
					create = { OpenAiProperties("key", "", OPENAI_URL, FIVE_SECONDS) },
					expectedMessage = "app.openai.model must not be blank (env var OPENAI_MODEL)",
				),
			),
			argumentSet(
				"blank OpenAI base URL",
				InvalidProperties(
					create = { OpenAiProperties("key", "gpt-4o-mini", "", FIVE_SECONDS) },
					expectedMessage = "app.openai.base-url must not be blank",
				),
			),
			argumentSet(
				"zero OpenAI timeout",
				InvalidProperties(
					create = { OpenAiProperties("key", "gpt-4o-mini", OPENAI_URL, Duration.ZERO) },
					expectedMessage = "app.openai.timeout must be positive",
				),
			),
			argumentSet(
				"blank Finnhub API key",
				InvalidProperties(
					create = { FinnhubProperties(apiKey = "", baseUrl = FINNHUB_URL, timeout = FIVE_SECONDS) },
					expectedMessage = "app.finnhub.api-key must be set (env var FINNHUB_API_KEY)",
				),
			),
			argumentSet(
				"blank Finnhub base URL",
				InvalidProperties(
					create = { FinnhubProperties(apiKey = "key", baseUrl = "", timeout = FIVE_SECONDS) },
					expectedMessage = "app.finnhub.base-url must not be blank",
				),
			),
			argumentSet(
				"zero Finnhub timeout",
				InvalidProperties(
					create = { FinnhubProperties(apiKey = "key", baseUrl = FINNHUB_URL, timeout = Duration.ZERO) },
					expectedMessage = "app.finnhub.timeout must be positive",
				),
			),
			argumentSet(
				"blank Alpha Vantage base URL",
				InvalidProperties(
					create = { AlphaVantageProperties(apiKey = null, baseUrl = "", timeout = FIVE_SECONDS) },
					expectedMessage = "app.alphavantage.base-url must not be blank",
				),
			),
			argumentSet(
				"zero Alpha Vantage timeout",
				InvalidProperties(
					create = { AlphaVantageProperties(apiKey = null, baseUrl = ALPHAVANTAGE_URL, timeout = Duration.ZERO) },
					expectedMessage = "app.alphavantage.timeout must be positive",
				),
			),
			argumentSet(
				"zero news lookback days",
				InvalidProperties(
					create = { NewsProperties(lookbackDays = 0, maxArticles = 10) },
					expectedMessage = "app.news.lookback-days must be positive (env var NEWS_LOOKBACK_DAYS)",
				),
			),
			argumentSet(
				"zero max articles",
				InvalidProperties(
					create = { NewsProperties(lookbackDays = 7, maxArticles = 0) },
					expectedMessage = "app.news.max-articles must be positive (env var MAX_ARTICLES)",
				),
			),
		)
	}
}
