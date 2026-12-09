package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.adapter.llm.openai.SummarizerOutput.TakeawayOutput
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class SummarizerOutputTest {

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

	@ParameterizedTest
	@MethodSource("invalidOutputs")
	fun `rejects invalid model output`(output: SummarizerOutput) {
		assertFailsWith<InvalidSummaryException> { output.toStockSummary(ACME, ARTICLES, "openai") }
	}

	private companion object {
		val ACME = Ticker.of("ACME")
		val ARTICLES = listOf("a1", "a2", "a3").map {
			Article(ArticleId(it), "Headline $it", "Summary $it", "Reuters", "https://example.com/$it", Instant.EPOCH)
		}

		@JvmStatic
		fun invalidOutputs() = listOf(
			argumentSet("takeaway citing an unknown article", output(takeaways = listOf(TakeawayOutput("Strong quarter", listOf("a1", "unknown-id"))))),
			argumentSet("takeaway citing no articles", output(takeaways = listOf(TakeawayOutput("Uncited claim", emptyList())))),
			argumentSet("takeaway without article ids", output(takeaways = listOf(TakeawayOutput("Uncited claim", null)))),
			argumentSet("takeaway without text", output(takeaways = listOf(TakeawayOutput(null, listOf("a1"))))),
			argumentSet("no takeaways", output(takeaways = emptyList())),
			argumentSet("more than five takeaways", output(takeaways = List(6) { TakeawayOutput("Takeaway $it", listOf("a1")) })),
			argumentSet("sentiment outside the expected values", output(overallSentiment = "unknown")),
			argumentSet("sentiment not in lower case", output(overallSentiment = "Positive")),
			argumentSet("missing sentiment", output(overallSentiment = null)),
			argumentSet("missing risk note", output(riskNote = null)),
		)

		fun output(
			overallSentiment: String? = "positive",
			takeaways: List<TakeawayOutput>? = listOf(TakeawayOutput("Strong quarter", listOf("a1"))),
			riskNote: String? = "none",
		) = SummarizerOutput(overallSentiment, takeaways, riskNote)
	}
}
