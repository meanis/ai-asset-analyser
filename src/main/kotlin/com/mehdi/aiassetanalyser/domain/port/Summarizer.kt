package com.mehdi.aiassetanalyser.domain.port

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.StockSummary

/** Turns a list of articles about a ticker into a summary. */
interface Summarizer {
	suspend fun summarize(ticker: String, articles: List<Article>): StockSummary
}
