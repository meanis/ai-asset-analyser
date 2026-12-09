package com.mehdi.aiassetanalyser.domain.port

import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker

/** Combines the results of several [providers] according to its own strategy. */
interface NewsProviderAggregator {
	val providers: List<NewsProvider>

	suspend fun fetch(ticker: Ticker): NewsResult
}
