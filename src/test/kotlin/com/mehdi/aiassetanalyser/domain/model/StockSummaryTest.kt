package com.mehdi.aiassetanalyser.domain.model

import java.time.Instant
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

	@Test
	fun `degraded summary keeps the articles, with an unknown sentiment and no takeaways`() {
		val article = Article(ArticleId("a1"), "Headline", "Summary", "Reuters", "https://example.com/a1", Instant.EPOCH)

		val summary = StockSummary.degraded(Ticker.of("ACME"), listOf(article), sourceProvider = "openai")

		assertEquals(Ticker.of("ACME"), summary.ticker)
		assertEquals(Sentiment.UNKNOWN, summary.overallSentiment)
		assertTrue(summary.takeaways.isEmpty())
		assertEquals(listOf(article), summary.articles)
		assertEquals("Summary unavailable; showing headlines only.", summary.riskNote)
		assertEquals("openai", summary.sourceProvider)
		assertEquals(SummaryStatus.DEGRADED, summary.summaryStatus)
	}
}
