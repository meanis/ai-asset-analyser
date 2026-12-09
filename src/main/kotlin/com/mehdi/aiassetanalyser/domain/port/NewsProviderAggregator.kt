package com.mehdi.aiassetanalyser.domain.port

/** A [NewsProvider] that combines the results of several [providers] according to its own strategy. */
interface NewsProviderAggregator : NewsProvider {
	val providers: List<NewsProvider>
}
