package com.mehdi.aiassetanalyser.api

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.service.SummaryService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coVerify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Instant
import kotlin.test.Test

@WebFluxTest(SummaryController::class)
@ActiveProfiles("test")
class SummaryControllerTest {

	@Autowired
	private lateinit var client: WebTestClient

	@MockkBean
	private lateinit var summaryService: SummaryService

	@Test
	fun `returns the summary in the snake case json contract`() {
		coEvery { summaryService.getSummary(ACME) } returns StockSummary(
			ticker = ACME,
			overallSentiment = Sentiment.POSITIVE,
			takeaways = listOf(Takeaway("Strong quarter", listOf(ArticleId("a1")))),
			riskNote = "Guidance was not raised.",
			articles = listOf(ARTICLE),
			sourceProvider = "finnhub",
		)

		client.get().uri("/api/summary/ACME").exchange()
			.expectStatus().isOk
			.expectBody().json(
				"""
				{
				  "ticker": "ACME",
				  "overall_sentiment": "positive",
				  "takeaways": [{"text": "Strong quarter", "article_ids": ["a1"]}],
				  "risk_note": "Guidance was not raised.",
				  "articles": [{
				    "id": "a1",
				    "headline": "Acme beats earnings",
				    "summary": "Acme reported Q3 results above expectations.",
				    "source": "Reuters",
				    "url": "https://example.com/a1",
				    "published_at": "2024-09-10T00:00:00Z"
				  }],
				  "source_provider": "finnhub",
				  "summary_status": "ok"
				}
				""",
				JsonCompareMode.STRICT,
			)
	}

	@Test
	fun `normalizes the ticker before asking for the summary`() {
		coEvery { summaryService.getSummary(ACME) } returns StockSummary.noRecentNews(ACME, "finnhub")

		client.get().uri("/api/summary/{ticker}", " acme ").exchange()
			.expectStatus().isOk

		coVerify { summaryService.getSummary(ACME) }
	}

	@Test
	fun `surfaces a degraded summary with a 200`() {
		coEvery { summaryService.getSummary(ACME) } returns StockSummary.degraded(ACME, listOf(ARTICLE), "finnhub")

		client.get().uri("/api/summary/ACME").exchange()
			.expectStatus().isOk
			.expectBody()
			.jsonPath("$.summary_status").isEqualTo("degraded")
			.jsonPath("$.overall_sentiment").isEqualTo("unknown")
	}

	@Test
	fun `returns 503 when the news provider is unavailable`() {
		coEvery { summaryService.getSummary(ACME) } throws RuntimeException("provider down")

		client.get().uri("/api/summary/ACME").exchange()
			.expectStatus().isEqualTo(503)
			.expectBody()
			.jsonPath("$.detail").isEqualTo("News provider unavailable")
	}

	@Test
	fun `returns 400 for a blank ticker`() {
		client.get().uri("/api/summary/{ticker}", " ").exchange()
			.expectStatus().isBadRequest
			.expectBody()
			.jsonPath("$.detail").isEqualTo("Ticker must not be blank")
	}

	private companion object {
		val ACME = Ticker.of("ACME")
		val ARTICLE = Article(
			ArticleId("a1"),
			"Acme beats earnings",
			"Acme reported Q3 results above expectations.",
			"Reuters",
			"https://example.com/a1",
			Instant.parse("2024-09-10T00:00:00Z"),
		)
	}
}
