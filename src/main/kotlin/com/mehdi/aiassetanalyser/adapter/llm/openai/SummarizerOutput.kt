package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy
import tools.jackson.databind.annotation.JsonNaming

internal class InvalidSummaryException(message: String) : RuntimeException(message)

@JsonNaming(SnakeCaseStrategy::class)
internal data class SummarizerOutput(
	val overallSentiment: String?,
	val takeaways: List<TakeawayOutput>?,
	val riskNote: String?,
) {

	fun toStockSummary(ticker: Ticker, articles: List<Article>, sourceProvider: String): StockSummary {
		val sentiment = SENTIMENTS[overallSentiment] ?: invalid("unexpected overall_sentiment: $overallSentiment")
		if (takeaways.isNullOrEmpty() || takeaways.size > MAX_TAKEAWAYS) {
			invalid("expected 1 to $MAX_TAKEAWAYS takeaways, got ${takeaways?.size ?: 0}")
		}
		if (riskNote == null) invalid("missing risk_note")
		val knownIds = articles.map { it.id.value }.toSet()
		return StockSummary(
			ticker = ticker,
			overallSentiment = sentiment,
			takeaways = takeaways.map { it.toTakeaway(knownIds) },
			riskNote = riskNote,
			articles = articles,
			sourceProvider = sourceProvider,
		)
	}

	@JsonNaming(SnakeCaseStrategy::class)
	data class TakeawayOutput(val text: String?, val articleIds: List<String>?) {

		fun toTakeaway(knownIds: Set<String>): Takeaway {
			if (text == null) invalid("takeaway has no text")
			if (articleIds.isNullOrEmpty()) invalid("takeaway cites no articles: '$text'")
			articleIds.firstOrNull { it !in knownIds }?.let { invalid("takeaway cites unknown article id: '$it'") }
			return Takeaway(text, articleIds.map(::ArticleId))
		}
	}


	private companion object {
		const val MAX_TAKEAWAYS = 5
		val SENTIMENTS = mapOf(
			"positive" to Sentiment.POSITIVE,
			"negative" to Sentiment.NEGATIVE,
			"neutral" to Sentiment.NEUTRAL,
			"mixed" to Sentiment.MIXED,
		)
	}
}

private fun invalid(message: String): Nothing = throw InvalidSummaryException(message)
