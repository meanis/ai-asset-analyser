package com.mehdi.aiassetanalyser.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class StockSummaryTest {

	@Test
	fun `summary status defaults to ok`() {
		val summary = StockSummary(
			ticker = Ticker.of("ACME"),
			overallSentiment = Sentiment.POSITIVE,
			takeaways = listOf(Takeaway("Strong quarter", listOf(ArticleId("a1")))),
			riskNote = "Guidance was not raised.",
			articles = emptyList(),
			sourceProvider = "finnhub",
		)

		assertEquals(SummaryStatus.OK, summary.summaryStatus)
	}
}
