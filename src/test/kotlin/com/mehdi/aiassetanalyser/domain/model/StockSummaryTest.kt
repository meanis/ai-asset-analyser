package com.mehdi.aiassetanalyser.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StockSummaryTest {

	@Test
	fun `no recent news summary is neutral and empty, and names the ticker`() {
		val summary = StockSummary.noRecentNews(Ticker.of("ACME"), sourceProvider = "finnhub")

		assertEquals(Ticker.of("ACME"), summary.ticker)
		assertEquals(Sentiment.NEUTRAL, summary.overallSentiment)
		assertTrue(summary.takeaways.isEmpty())
		assertTrue(summary.articles.isEmpty())
		assertEquals("No recent news found for ACME.", summary.riskNote)
		assertEquals("finnhub", summary.sourceProvider)
		assertEquals(SummaryStatus.OK, summary.summaryStatus)
	}
}
