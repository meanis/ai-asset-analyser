package com.mehdi.aiassetanalyser.domain.port

import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker

interface NewsProvider {
	suspend fun fetch(ticker: Ticker): NewsResult
}
