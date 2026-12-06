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

data class Takeaway(
	val text: String,
	val articleIds: List<ArticleId>,
)

enum class Sentiment {
	POSITIVE,
	NEGATIVE,
	NEUTRAL,
	MIXED,
	UNKNOWN,
}

enum class SummaryStatus {
	OK,
	DEGRADED,
}
