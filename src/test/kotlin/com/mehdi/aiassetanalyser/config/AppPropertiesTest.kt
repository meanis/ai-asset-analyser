package com.mehdi.aiassetanalyser.config

import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertFailsWith

class AppPropertiesTest {

	@Test
	fun `rejects invalid values`() {
		assertFailsWith<IllegalArgumentException> { OpenAiProperties(apiKey = "", model = "gpt-4o-mini") }
		assertFailsWith<IllegalArgumentException> { OpenAiProperties(apiKey = "key", model = "") }
		assertFailsWith<IllegalArgumentException> { FinnhubProperties(apiKey = "") }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 0, maxArticles = 10) }
		assertFailsWith<IllegalArgumentException> { NewsProperties(lookbackDays = 7, maxArticles = 0) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ofSeconds(-1), maxEntries = 256) }
		assertFailsWith<IllegalArgumentException> { SummaryCacheProperties(ttl = Duration.ZERO, maxEntries = 0) }
	}
}
