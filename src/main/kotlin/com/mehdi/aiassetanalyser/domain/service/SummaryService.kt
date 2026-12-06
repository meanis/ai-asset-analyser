package com.mehdi.aiassetanalyser.domain.service

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.SummaryStatus
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer

/**
 * Fetches news for a ticker, deduplicates and orders it newest first, caps it at
 * [maxArticles], and summarizes it. The summarizer is skipped when there is no news.
 */
class SummaryService(
	private val newsProvider: NewsProvider,
	private val summarizer: Summarizer,
	private val maxArticles: Int,
) {

	suspend fun getSummary(ticker: String): StockSummary {
		val news = newsProvider.fetch(ticker)
		val articles = dedupeAndOrder(news.articles).take(maxArticles)

		if (articles.isEmpty()) {
			return StockSummary(
				ticker = ticker,
				overallSentiment = Sentiment.NEUTRAL,
				takeaways = emptyList(),
				riskNote = "No recent news found for $ticker.",
				articles = emptyList(),
				sourceProvider = news.sourceProvider,
				summaryStatus = SummaryStatus.OK,
			)
		}

		return summarizer.summarize(ticker, articles)
			.copy(sourceProvider = news.sourceProvider)
	}

	// Keeps the first occurrence of each id; the sort is stable, so ties keep their order.
	private fun dedupeAndOrder(articles: List<Article>): List<Article> =
		articles.distinctBy { it.id }.sortedByDescending { it.publishedAt }
}
