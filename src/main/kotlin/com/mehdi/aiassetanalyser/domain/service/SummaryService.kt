package com.mehdi.aiassetanalyser.domain.service

import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.model.deduplicateAndOrderByNewest
import com.mehdi.aiassetanalyser.domain.port.NewsProviderAggregator
import com.mehdi.aiassetanalyser.domain.port.Summarizer

class SummaryService(
	private val newsAggregator: NewsProviderAggregator,
	private val summarizer: Summarizer,
	private val maxArticles: Int,
) {

	suspend fun getSummary(ticker: Ticker): StockSummary {
		val news = newsAggregator.fetch(ticker)
		val articles = news.articles.deduplicateAndOrderByNewest().take(maxArticles)

		if (articles.isEmpty()) {
			return StockSummary.noRecentNews(ticker, news.sourceProvider)
		}

		return summarizer.summarize(ticker, articles)
			.copy(sourceProvider = news.sourceProvider)
	}
}
