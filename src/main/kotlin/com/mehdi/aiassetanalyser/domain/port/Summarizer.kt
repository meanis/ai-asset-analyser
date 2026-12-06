package com.mehdi.aiassetanalyser.domain.port

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Ticker

/** Turns a list of articles about a ticker into a summary. */
interface Summarizer {
	suspend fun summarize(ticker: Ticker, articles: List<Article>): StockSummary
}
