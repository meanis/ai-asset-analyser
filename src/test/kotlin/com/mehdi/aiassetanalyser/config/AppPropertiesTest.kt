package com.mehdi.aiassetanalyser.config

import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertFailsWith

class AppPropertiesTest {

	@Test
	fun `rejects invalid values`() {
		assertFailsWith<IllegalArgumentException> { OpenAiProperties("", "gpt-4o-mini", OPENAI_URL, FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { OpenAiProperties("key", "", OPENAI_URL, FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { OpenAiProperties("key", "gpt-4o-mini", "", FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { OpenAiProperties("key", "gpt-4o-mini", OPENAI_URL, Duration.ZERO) }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "", baseUrl = FINNHUB_URL, timeout = FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "key", baseUrl = "", timeout = FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "key", baseUrl = FINNHUB_URL, timeout = Duration.ZERO) }
		assertFailsWith<IllegalArgumentException> { AlphaVantageProperties(apiKey = null, baseUrl = "", timeout = FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { AlphaVantageProperties(apiKey = null, baseUrl = ALPHAVANTAGE_URL, timeout = Duration.ZERO) }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 0, maxArticles = 10) }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 7, maxArticles = 0) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ofSeconds(-1), maxEntries = 256) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ZERO, maxEntries = 0) }
	}

	private companion object {
		const val OPENAI_URL = "https://api.openai.com/v1"
		const val FINNHUB_URL = "https://finnhub.io/api/v1"
		const val ALPHAVANTAGE_URL = "https://www.alphavantage.co"
		val FIVE_SECONDS: Duration = Duration.ofSeconds(5)
	}
}
