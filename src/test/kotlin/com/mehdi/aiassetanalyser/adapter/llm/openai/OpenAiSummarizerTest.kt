package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.config.OpenAiProperties
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Sentiment
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Takeaway
import com.mehdi.aiassetanalyser.domain.model.Ticker
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpHeaders.CONTENT_TYPE
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.ExchangeFunction
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientRequestException
import reactor.core.publisher.Mono
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.net.URI
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeoutException
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@ExtendWith(OutputCaptureExtension::class)
class OpenAiSummarizerTest {

	private val exchange = mockk<ExchangeFunction>()
	private val request = slot<ClientRequest>()
	private val mapper = jsonMapper { addModule(kotlinModule()) }

	private val summarizer = OpenAiSummarizer(
		WebClient.builder().baseUrl("https://openai.test/v1").exchangeFunction(exchange).build(),
		OpenAiProperties("test-key", "gpt-4o-mini", "https://openai.test/v1", Duration.ofSeconds(30)),
		mapper,
	)

	@Test
	fun `posts the chat completion request`() = runTest {
		respond(HttpStatus.OK, fixture())

		summarizer.summarize(ACME, ARTICLES)

		assertEquals(HttpMethod.POST, request.captured.method())
		assertEquals("/v1/chat/completions", request.captured.url().path)
	}

	@Test
	fun `returns an ok summary for a valid response`() = runTest {
		respond(HttpStatus.OK, fixture())

		val result = summarizer.summarize(ACME, ARTICLES)

		assertEquals(
			StockSummary(
				ticker = ACME,
				overallSentiment = Sentiment.POSITIVE,
				takeaways = listOf(Takeaway("Acme beat Q3 estimates", listOf(ArticleId("a1")))),
				riskNote = "Guidance was not raised.",
				articles = ARTICLES,
				sourceProvider = "openai",
			),
			result,
		)
	}

	@Test
	fun `degrades on malformed json content`() = runTest {
		respond(HttpStatus.OK, completion(content = "not valid json"))

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	@Test
	fun `degrades and logs a warning on an error response`(output: CapturedOutput) = runTest {
		respond(HttpStatus.UNAUTHORIZED, """{"error": "invalid api key"}""")

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
		assertContains(output.out, "Summarizer degraded for ticker ACME")
	}

	@Test
	fun `degrades when a takeaway cites an unknown article`() = runTest {
		val content = """{"overall_sentiment": "positive", "takeaways": [{"text": "Bad citation", "article_ids": ["unknown-id"]}], "risk_note": "none"}"""
		respond(HttpStatus.OK, completion(content))

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	@Test
	fun `degrades on a server error`() = runTest {
		respond(HttpStatus.INTERNAL_SERVER_ERROR, """{"error": "boom"}""")

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	@Test
	fun `degrades when the request fails`() = runTest {
		every { exchange.exchange(any()) } returns Mono.error(
			WebClientRequestException(TimeoutException("timed out"), HttpMethod.POST, URI("https://openai.test"), HttpHeaders()),
		)

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	@Test
	fun `degrades on an unexpected response shape`() = runTest {
		respond(HttpStatus.OK, """["not", "the", "expected", "shape"]""")

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	@Test
	fun `degrades when the completion has no content`() = runTest {
		respond(HttpStatus.OK, """{"choices": []}""")

		assertEquals(DEGRADED, summarizer.summarize(ACME, ARTICLES))
	}

	private fun respond(status: HttpStatus, body: String) {
		every { exchange.exchange(capture(request)) } returns Mono.just(
			ClientResponse.create(status).header(CONTENT_TYPE, APPLICATION_JSON_VALUE).body(body).build(),
		)
	}

	private fun fixture() = javaClass.getResource("/fixtures/openai/chat-completion.json")!!.readText()

	private fun completion(content: String) =
		"""{"choices": [{"message": {"role": "assistant", "content": ${mapper.writeValueAsString(content)}}}]}"""

	private companion object {
		val ACME = Ticker.of("ACME")
		val ARTICLES = listOf(
			Article(
				ArticleId("a1"),
				"Acme beats earnings",
				"Acme reported Q3 results above expectations.",
				"Reuters",
				"https://example.com/a1",
				Instant.parse("2024-09-10T00:00:00Z"),
			),
		)
		val DEGRADED = StockSummary.degraded(ACME, ARTICLES, "openai")
	}
}
