package com.mehdi.aiassetanalyser.domain.model

import java.time.Instant

data class Article(
	val id: ArticleId,
	val headline: String,
	val summary: String,
	val source: String,
	val url: String,
	val publishedAt: Instant,
)

/** Articles fetched for a ticker, tagged with the name of the provider that served them. */
data class NewsResult(
	val articles: List<Article>,
	val sourceProvider: String,
)
