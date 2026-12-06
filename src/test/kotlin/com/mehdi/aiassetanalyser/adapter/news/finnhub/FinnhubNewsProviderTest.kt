package com.mehdi.aiassetanalyser.adapter.news.finnhub

import com.mehdi.aiassetanalyser.config.NewsProperties
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Ticker
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.springframework.http.HttpHeaders.CONTENT_TYPE
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.ExchangeFunction
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.util.UriComponentsBuilder
import reactor.core.publisher.Mono
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FinnhubNewsProviderTest {

	private val exchange = mockk<ExchangeFunction>()
	private val request = slot<ClientRequest>()

	private val provider = FinnhubNewsProvider(
		WebClient.builder().baseUrl("https://finnhub.test").exchangeFunction(exchange).build(),
		NewsProperties(lookbackDays = 7, maxArticles = 10),
		clock = Clock.fixed(Instant.parse("2024-09-10T12:00:00Z"), ZoneOffset.UTC),
	)

	@Test
	fun `requests company news for the ticker over the lookback window`() = runTest {
		respond(HttpStatus.OK, "[]")

		provider.fetch(Ticker.of("ACME"))

		val url = request.captured.url()
		assertEquals("/company-news", url.path)
		assertEquals(
			mapOf("symbol" to "ACME", "from" to "2024-09-03", "to" to "2024-09-10"),
			UriComponentsBuilder.fromUri(url).build().queryParams.toSingleValueMap(),
		)
	}

	@Test
	fun `maps the response into articles`() = runTest {
		respond(HttpStatus.OK, javaClass.getResource("/fixtures/finnhub/company-news.json")!!.readText())

		val result = provider.fetch(Ticker.of("ACME"))

		assertEquals("finnhub", result.sourceProvider)
		assertEquals(listOf("111000111", "111000112"), result.articles.map { it.id.value })
		assertEquals(
			Article(
				id = ArticleId("111000111"),
				headline = "Acme Corp beats Q3 earnings expectations",
				summary = "Acme Corp reported Q3 revenue above analyst estimates, driven by strong demand.",
				source = "Reuters",
				url = "https://example.com/news/acme-q3-earnings",
				publishedAt = Instant.parse("2024-09-10T16:00:00Z"),
			),
			result.articles.first(),
		)
	}

	@Test
	fun `returns no articles when there is no news`() = runTest {
		respond(HttpStatus.OK, "[]")

		val result = provider.fetch(Ticker.of("ACME"))

		assertTrue(result.articles.isEmpty())
	}

	@Test
	fun `fails on an error response`() = runTest {
		respond(HttpStatus.INTERNAL_SERVER_ERROR, """{"error": "boom"}""")

		assertFailsWith<WebClientResponseException> { provider.fetch(Ticker.of("ACME")) }
	}

	private fun respond(status: HttpStatus, body: String) {
		every { exchange.exchange(capture(request)) } returns Mono.just(
			ClientResponse.create(status).header(CONTENT_TYPE, APPLICATION_JSON_VALUE).body(body).build(),
		)
	}
}
