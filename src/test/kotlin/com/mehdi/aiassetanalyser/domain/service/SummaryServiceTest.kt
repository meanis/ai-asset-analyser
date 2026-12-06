package com.mehdi.aiassetanalyser.domain.service

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.SummaryStatus
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import kotlinx.coroutines.test.runTest
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SummaryServiceTest {

	@Test
	fun `deduplicates and orders articles newest first before summarizing`() = runTest {
		val newest = article("a2", daysOld = 0)
		val oldest = article("a1", daysOld = 5)
		val duplicateOfOldest = article("a1", daysOld = 5)
		val summarizer = StubSummarizer(stubResponse(ACME, listOf(oldest, newest)))
		val service = SummaryService(FakeNewsProvider(listOf(oldest, newest, duplicateOfOldest)), summarizer, maxArticles = 10)

		service.getSummary(ACME)

		assertEquals(1, summarizer.calls.size)
		assertEquals(listOf("a2", "a1"), summarizer.calls.single().second.map { it.id.value })
	}

	@Test
	fun `caps article count before summarizing`() = runTest {
		val articles = (0 until 5).map { article("a$it", daysOld = it.toLong()) }
		val summarizer = StubSummarizer(stubResponse(ACME, articles.take(2)))
		val service = SummaryService(FakeNewsProvider(articles), summarizer, maxArticles = 2)

		val result = service.getSummary(ACME)

		assertEquals(listOf("a0", "a1"), summarizer.calls.single().second.map { it.id.value })
		assertEquals(listOf("a0", "a1"), result.articles.map { it.id.value })
	}

	@Test
	fun `returns a no-news summary without calling the summarizer when there are no articles`() = runTest {
		val summarizer = StubSummarizer(stubResponse(ACME, emptyList()))
		val service = SummaryService(FakeNewsProvider(emptyList(), sourceProvider = "finnhub"), summarizer, maxArticles = 10)

		val result = service.getSummary(ACME)

		assertTrue(summarizer.calls.isEmpty())
		assertEquals(Sentiment.NEUTRAL, result.overallSentiment)
		assertTrue(result.takeaways.isEmpty())
		assertTrue(result.articles.isEmpty())
		assertEquals(SummaryStatus.OK, result.summaryStatus)
		assertEquals("finnhub", result.sourceProvider)
		assertContains(result.riskNote, "ACME")
	}

	@Test
	fun `overwrites source provider with the news result source`() = runTest {
		val articles = listOf(article("a1"))
		val summarizer = StubSummarizer(stubResponse(ACME, articles))
		val service = SummaryService(FakeNewsProvider(articles, sourceProvider = "alphavantage"), summarizer, maxArticles = 10)

		val result = service.getSummary(ACME)

		assertEquals("alphavantage", result.sourceProvider)
	}

	private class FakeNewsProvider(
		private val articles: List<Article>,
		private val sourceProvider: String = "finnhub",
	) : NewsProvider {
		override suspend fun fetch(ticker: Ticker) = NewsResult(articles, sourceProvider)
	}

	private class StubSummarizer(private val response: StockSummary) : Summarizer {
		val calls = mutableListOf<Pair<Ticker, List<Article>>>()

		override suspend fun summarize(ticker: Ticker, articles: List<Article>): StockSummary {
			calls += ticker to articles
			return response
		}
	}

	private companion object {
		val ACME = Ticker.of("ACME")
		val BASE_TIME: Instant = Instant.parse("2024-09-10T00:00:00Z")

		fun article(id: String, daysOld: Long = 0) = Article(
			id = ArticleId(id),
			headline = "Headline $id",
			summary = "Summary",
			source = "Some Source",
			url = "https://example.com/$id",
			publishedAt = BASE_TIME - Duration.ofDays(daysOld),
		)

		fun stubResponse(ticker: Ticker, articles: List<Article>) = StockSummary(
			ticker = ticker,
			overallSentiment = Sentiment.POSITIVE,
			takeaways = listOf(Takeaway("stub takeaway", articles.map { it.id })),
			riskNote = "stub risk",
			articles = articles,
			sourceProvider = "openai",
		)
	}
}
