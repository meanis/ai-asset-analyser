package com.mehdi.aiassetanalyser.domain.service

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.time.Duration
import java.time.Instant
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SummaryServiceTest {

	private val newsProvider = mockk<NewsProvider>()
	private val summarizer = mockk<Summarizer>()

	@BeforeTest
	fun stubSummarizer() {
		coEvery { summarizer.summarize(any(), any()) } answers { stubSummary(firstArg(), secondArg()) }
	}

	@Test
	fun `deduplicates and orders articles newest first before summarizing`() = runTest {
		val newest = article("a2", daysOld = 0)
		val oldest = article("a1", daysOld = 5)
		val duplicateOfOldest = article("a1", daysOld = 5)
		givenNews(oldest, newest, duplicateOfOldest)

		service().getSummary(ACME)

		coVerify(exactly = 1) { summarizer.summarize(ACME, listOf(newest, oldest)) }
	}

	@Test
	fun `caps article count before summarizing`() = runTest {
		val articles = (0 until 5).map { article("a$it", daysOld = it.toLong()) }
		givenNews(*articles.toTypedArray())

		val result = service(maxArticles = 2).getSummary(ACME)

		coVerify(exactly = 1) { summarizer.summarize(ACME, articles.take(2)) }
		assertEquals(articles.take(2), result.articles)
	}

	@Test
	fun `returns the no recent news summary without calling the summarizer when there are no articles`() = runTest {
		givenNews(sourceProvider = "finnhub")

		val result = service().getSummary(ACME)

		coVerify(exactly = 0) { summarizer.summarize(any(), any()) }
		assertEquals(StockSummary.noRecentNews(ACME, sourceProvider = "finnhub"), result)
	}

	@Test
	fun `overwrites source provider with the news result source`() = runTest {
		givenNews(article("a1"), sourceProvider = "alphavantage")

		val result = service().getSummary(ACME)

		assertEquals("alphavantage", result.sourceProvider)
	}

	private fun service(maxArticles: Int = 10) = SummaryService(newsProvider, summarizer, maxArticles)

	private fun givenNews(vararg articles: Article, sourceProvider: String = "finnhub") {
		coEvery { newsProvider.fetch(ACME) } returns NewsResult(articles.toList(), sourceProvider)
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

		/** What the stubbed summarizer returns: a summary of exactly the articles it was given. */
		fun stubSummary(ticker: Ticker, articles: List<Article>) = StockSummary(
			ticker = ticker,
			overallSentiment = Sentiment.POSITIVE,
			takeaways = listOf(Takeaway("stub takeaway", articles.map { it.id })),
			riskNote = "stub risk",
			articles = articles,
			sourceProvider = "openai",
		)
	}
}
