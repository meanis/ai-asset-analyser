package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.adapter.llm.openai.SummarizerOutput.TakeawayOutput
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SummarizerOutputTest {

	@Test
	fun `reads the model's snake case json and maps it onto a summary`() {
		val output = jsonMapper { addModule(kotlinModule()) }.readValue(
			"""{"overall_sentiment": "positive", "takeaways": [{"text": "Strong quarter", "article_ids": ["a1", "a2"]}],
			   "risk_note": "Guidance was not raised."}""",
			SummarizerOutput::class.java,
		)

		assertEquals(
			StockSummary(
				ticker = ACME,
				overallSentiment = Sentiment.POSITIVE,
				takeaways = listOf(Takeaway("Strong quarter", listOf(ArticleId("a1"), ArticleId("a2")))),
				riskNote = "Guidance was not raised.",
				articles = ARTICLES,
				sourceProvider = "openai",
			),
			output.toStockSummary(ACME, ARTICLES, "openai"),
		)
	}

	@Test
	fun `rejects a takeaway citing an unknown article`() {
		assertInvalid(output(takeaways = listOf(TakeawayOutput("Strong quarter", listOf("a1", "unknown-id")))))
	}

	@Test
	fun `rejects a takeaway citing no articles`() {
		assertInvalid(output(takeaways = listOf(TakeawayOutput("Uncited claim", emptyList()))))
		assertInvalid(output(takeaways = listOf(TakeawayOutput("Uncited claim", null))))
	}

	@Test
	fun `rejects a sentiment outside the expected values`() {
		assertInvalid(output(overallSentiment = "unknown"))
		assertInvalid(output(overallSentiment = "Positive"))
		assertInvalid(output(overallSentiment = null))
	}

	@Test
	fun `rejects fewer than one or more than five takeaways`() {
		assertInvalid(output(takeaways = emptyList()))
		assertInvalid(output(takeaways = List(6) { TakeawayOutput("Takeaway $it", listOf("a1")) }))
	}

	@Test
	fun `rejects missing text or risk note`() {
		assertInvalid(output(takeaways = listOf(TakeawayOutput(null, listOf("a1")))))
		assertInvalid(output(riskNote = null))
	}

	private fun assertInvalid(output: SummarizerOutput) {
		assertFailsWith<InvalidSummaryException> { output.toStockSummary(ACME, ARTICLES, "openai") }
	}

	private fun output(
		overallSentiment: String? = "positive",
		takeaways: List<TakeawayOutput>? = listOf(TakeawayOutput("Strong quarter", listOf("a1"))),
		riskNote: String? = "none",
	) = SummarizerOutput(overallSentiment, takeaways, riskNote)

	private companion object {
		val ACME = Ticker.of("ACME")
		val ARTICLES = listOf("a1", "a2", "a3").map {
			Article(ArticleId(it), "Headline $it", "Summary $it", "Reuters", "https://example.com/$it", Instant.EPOCH)
		}
	}
}
