package com.mehdi.aiassetanalyser.api

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy
import tools.jackson.databind.annotation.JsonNaming
import java.time.Instant

@JsonNaming(SnakeCaseStrategy::class)
data class StockSummaryResponse(
	val ticker: String,
	val overallSentiment: String,
	val takeaways: List<TakeawayResponse>,
	val riskNote: String,
	val articles: List<ArticleResponse>,
	val sourceProvider: String,
	val summaryStatus: String,
)

@JsonNaming(SnakeCaseStrategy::class)
data class TakeawayResponse(
	val text: String,
	val articleIds: List<String>,
)

@JsonNaming(SnakeCaseStrategy::class)
data class ArticleResponse(
	val id: String,
	val headline: String,
	val summary: String,
	val source: String,
	val url: String,
	val publishedAt: Instant,
)

fun StockSummary.toResponse() = StockSummaryResponse(
	ticker = ticker.value,
	overallSentiment = overallSentiment.name.lowercase(),
	takeaways = takeaways.map { it.toResponse() },
	riskNote = riskNote,
	articles = articles.map { it.toResponse() },
	sourceProvider = sourceProvider,
	summaryStatus = summaryStatus.name.lowercase(),
)

private fun Takeaway.toResponse() = TakeawayResponse(text, articleIds.map { it.value })

private fun Article.toResponse() = ArticleResponse(id.value, headline, summary, source, url, publishedAt)
