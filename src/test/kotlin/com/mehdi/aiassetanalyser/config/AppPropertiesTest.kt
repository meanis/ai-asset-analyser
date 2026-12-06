package com.mehdi.aiassetanalyser.config

import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertFailsWith

class AppPropertiesTest {

	@Test
	fun `rejects invalid values`() {
		assertFailsWith<IllegalArgumentException> { OpenAiProperties(apiKey = "", model = "gpt-4o-mini") }
		assertFailsWith<IllegalArgumentException> { OpenAiProperties(apiKey = "key", model = "") }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "", baseUrl = FINNHUB_URL, timeout = FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "key", baseUrl = "", timeout = FIVE_SECONDS) }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "key", baseUrl = FINNHUB_URL, timeout = Duration.ZERO) }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 0, maxArticles = 10) }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 7, maxArticles = 0) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ofSeconds(-1), maxEntries = 256) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ZERO, maxEntries = 0) }
	}

	private companion object {
		const val FINNHUB_URL = "https://finnhub.io/api/v1"
		val FIVE_SECONDS: Duration = Duration.ofSeconds(5)
	}
}
