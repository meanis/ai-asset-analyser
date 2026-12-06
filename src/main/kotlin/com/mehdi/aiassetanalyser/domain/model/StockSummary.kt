package com.mehdi.aiassetanalyser.domain.model

data class StockSummary(
	val ticker: Ticker,
	val overallSentiment: Sentiment,
	val takeaways: List<Takeaway>,
	val riskNote: String,
	val articles: List<Article>,
	val sourceProvider: String,
	val summaryStatus: SummaryStatus = SummaryStatus.OK,
) {

	companion object {
		/** The summary for a ticker with no recent articles: neutral, with nothing to summarize. */
		fun noRecentNews(ticker: Ticker, sourceProvider: String) = StockSummary(
			ticker = ticker,
			overallSentiment = Sentiment.NEUTRAL,
			takeaways = emptyList(),
			riskNote = "No recent news found for ${ticker.value}.",
			articles = emptyList(),
			sourceProvider = sourceProvider,
			summaryStatus = SummaryStatus.OK,
		)
	}
}

/** One bullet point of a summary, with the ids of the articles that support it. */
data class Takeaway(
	val text: String,
	val articleIds: List<ArticleId>,
)

enum class Sentiment {
	POSITIVE,
	NEGATIVE,
	NEUTRAL,
	MIXED,

	/** The summary could not be produced, so no sentiment is known. */
	UNKNOWN,
}

enum class SummaryStatus {
	OK,

	/** The summarizer failed: the articles are real, but there are no takeaways. */
	DEGRADED,
}
