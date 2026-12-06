package com.mehdi.aiassetanalyser.domain.port

import com.mehdi.aiassetanalyser.domain.model.NewsResult

/** Fetches recent news articles for a ticker. */
interface NewsProvider {
	suspend fun fetch(ticker: String): NewsResult
}
