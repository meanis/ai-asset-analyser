package com.mehdi.aiassetanalyser.adapter.news.alphavantage

import com.mehdi.aiassetanalyser.config.NewsProperties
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
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AlphaVantageNewsProviderTest {

	private val exchange = mockk<ExchangeFunction>()
	private val request = slot<ClientRequest>()

	private val provider = AlphaVantageNewsProvider(
		WebClient.builder().baseUrl("https://alphavantage.test?apikey=$API_KEY").exchangeFunction(exchange).build(),
		NewsProperties(lookbackDays = 7, maxArticles = 10),
		clock = Clock.fixed(Instant.parse("2024-09-10T12:00:00Z"), ZoneOffset.UTC),
	)

	@Test
	fun `requests the news sentiment for the ticker over the lookback window`() = runTest {
		respond(HttpStatus.OK, """{"feed": []}""")

		provider.fetch(Ticker.of("ACME"))

		val url = request.captured.url()
		assertEquals("/query", url.path)
		assertEquals(
			mapOf("apikey" to API_KEY, "function" to "NEWS_SENTIMENT", "tickers" to "ACME", "time_from" to "20240903T1200"),
			UriComponentsBuilder.fromUri(url).build().queryParams.toSingleValueMap(),
		)
	}

	@Test
	fun `maps the feed into articles, skipping incomplete items`() = runTest {
		respond(HttpStatus.OK, javaClass.getResource("/fixtures/alphavantage/news-sentiment.json")!!.readText())

		val result = provider.fetch(Ticker.of("ACME"))

		assertEquals("alphavantage", result.sourceProvider)
		assertEquals(listOf("ea2208a171a70777", "5fc856127f0b77fa"), result.articles.map { it.id.value })
	}

	@Test
	fun `returns no articles when the feed is missing`() = runTest {
		respond(HttpStatus.OK, """{"Information": "rate limit reached"}""")

		val result = provider.fetch(Ticker.of("ACME"))

		assertTrue(result.articles.isEmpty())
	}

	@Test
	fun `fails on an error response without exposing the api key`() = runTest {
		respond(HttpStatus.INTERNAL_SERVER_ERROR, """{"error": "boom"}""")

		val error = assertFailsWith<WebClientResponseException> { provider.fetch(Ticker.of("ACME")) }

		assertContains(error.message, "500")
		assertFalse(API_KEY in error.toString())
	}

	private fun respond(status: HttpStatus, body: String) {
		every { exchange.exchange(capture(request)) } returns Mono.just(
			ClientResponse.create(status).header(CONTENT_TYPE, APPLICATION_JSON_VALUE).body(body).build(),
		)
	}

	private companion object {
		const val API_KEY = "secret-av-key"
	}
}
