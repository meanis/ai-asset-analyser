package com.mehdi.aiassetanalyser.domain.service

import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.SummaryStatus
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.model.deduplicateAndOrderByNewest
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer

/**
 * Fetches news for a ticker, removes duplicates and orders it newest first, caps it at
 * [maxArticles], and summarizes it. The summarizer is skipped when there is no news.
 */
class SummaryService(
	private val newsProvider: NewsProvider,
	private val summarizer: Summarizer,
	private val maxArticles: Int,
) {

	suspend fun getSummary(ticker: Ticker): StockSummary {
		val news = newsProvider.fetch(ticker)
		val articles = news.articles.deduplicateAndOrderByNewest().take(maxArticles)

		if (articles.isEmpty()) {
			return StockSummary(
				ticker = ticker,
				overallSentiment = Sentiment.NEUTRAL,
				takeaways = emptyList(),
				riskNote = "No recent news found for ${ticker.value}.",
				articles = emptyList(),
				sourceProvider = news.sourceProvider,
				summaryStatus = SummaryStatus.OK,
			)
		}

		return summarizer.summarize(ticker, articles)
			.copy(sourceProvider = news.sourceProvider)
	}
}
