package com.mehdi.aiassetanalyser

import org.junit.jupiter.api.AfterAll
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.http.HttpHeaders
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.util.UriComponentsBuilder
import reactor.core.publisher.Mono
import reactor.netty.DisposableServer
import reactor.netty.http.server.HttpServer
import reactor.netty.http.server.HttpServerRequest
import reactor.netty.http.server.HttpServerResponse
import tools.jackson.databind.json.JsonMapper
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
class SummaryApiIntegrationTest {

	@Value("\${local.server.port}")
	private var port = 0

	private val client by lazy { WebTestClient.bindToServer().baseUrl("http://localhost:$port").build() }

	@BeforeTest
	fun clearRecordedRequests() {
		finnhubRequests.clear()
		alphaVantageRequests.clear()
		openAiRequests.clear()
	}

	@Test
	fun `summarizes the ticker's news through the injected Finnhub and OpenAI clients`() {
		client.get().uri("/api/summary/acme").exchange()
			.expectStatus().isOk
			.expectBody()
			.jsonPath("$.ticker").isEqualTo("ACME")
			.jsonPath("$.summary_status").isEqualTo("ok")
			.jsonPath("$.overall_sentiment").isEqualTo("positive")
			.jsonPath("$.source_provider").isEqualTo("finnhub")
			.jsonPath("$.takeaways[0].article_ids[0]").isEqualTo("111000111")
			.jsonPath("$.articles.length()").isEqualTo(2)

		val finnhub = finnhubRequests.single()
		assertEquals("finnhub-test-key", finnhub.headers.getFirst("X-Finnhub-Token"))
		assertEquals("ACME", UriComponentsBuilder.fromUriString(finnhub.uri).build().queryParams.getFirst("symbol"))

		val openAi = openAiRequests.single()
		assertEquals("Bearer openai-test-key", openAi.headers.getFirst(HttpHeaders.AUTHORIZATION))
		val body = JsonMapper.shared().readTree(openAi.body)
		assertEquals("gpt-4o-mini", body["model"].stringValue())
		assertEquals("json_object", body["response_format"]["type"].stringValue())
		assertContains(body["messages"][1]["content"].stringValue(), "[111000111] Acme Corp beats Q3 earnings expectations")

		assertEquals(0, alphaVantageRequests.size)
	}

	@Test
	fun `falls back to Alpha Vantage when Finnhub fails`() {
		client.get().uri("/api/summary/DOWN").exchange()
			.expectStatus().isOk
			.expectBody()
			.jsonPath("$.summary_status").isEqualTo("ok")
			.jsonPath("$.source_provider").isEqualTo("alphavantage")
			.jsonPath("$.takeaways[0].article_ids[0]").isEqualTo("ea2208a171a70777")
			.jsonPath("$.articles.length()").isEqualTo(2)

		val params = UriComponentsBuilder.fromUriString(alphaVantageRequests.single().uri).build().queryParams
		assertEquals("av-test-key", params.getFirst("apikey"))
		assertEquals("NEWS_SENTIMENT", params.getFirst("function"))
		assertEquals("DOWN", params.getFirst("tickers"))
	}

	@Test
	fun `falls back to Alpha Vantage when Finnhub has no news`() {
		client.get().uri("/api/summary/QUIET").exchange()
			.expectStatus().isOk
			.expectBody()
			.jsonPath("$.source_provider").isEqualTo("alphavantage")
			.jsonPath("$.articles.length()").isEqualTo(2)

		assertEquals(1, finnhubRequests.size)
		assertEquals(1, alphaVantageRequests.size)
	}

	@Test
	fun `returns 503 when every news provider fails`() {
		client.get().uri("/api/summary/ALLDOWN").exchange()
			.expectStatus().isEqualTo(503)

		assertEquals(1, alphaVantageRequests.size)
		assertEquals(0, openAiRequests.size)
	}

	private data class RecordedRequest(val uri: String, val headers: HttpHeaders, val body: String)

	companion object {
		private val finnhubRequests = ConcurrentLinkedQueue<RecordedRequest>()
		private val alphaVantageRequests = ConcurrentLinkedQueue<RecordedRequest>()
		private val openAiRequests = ConcurrentLinkedQueue<RecordedRequest>()

		private val finnhub: DisposableServer = HttpServer.create().port(0)
			.route { routes ->
				routes.get("/api/v1/company-news") { request, response ->
					finnhubRequests += request.record(body = "")
					when (request.queryParam("symbol")) {
						"DOWN", "ALLDOWN" -> response.status(500).sendString(Mono.just("""{"error": "down"}"""))
						"QUIET" -> response.json("[]")
						else -> response.json(fixture("finnhub/company-news.json"))
					}
				}
			}
			.bindNow()

		private val alphaVantage: DisposableServer = HttpServer.create().port(0)
			.route { routes ->
				routes.get("/query") { request, response ->
					alphaVantageRequests += request.record(body = "")
					when (request.queryParam("tickers")) {
						"ALLDOWN" -> response.status(500).sendString(Mono.just("""{"error": "down"}"""))
						else -> response.json(fixture("alphavantage/news-sentiment.json"))
					}
				}
			}
			.bindNow()

		private val openAi: DisposableServer = HttpServer.create().port(0)
			.route { routes ->
				routes.post("/v1/chat/completions") { request, response ->
					request.receive().aggregate().asString().flatMap { body ->
						openAiRequests += request.record(body)
						response.json(completion(citing = firstArticleId(body))).then()
					}
				}
			}
			.bindNow()

		@JvmStatic
		@DynamicPropertySource
		fun upstreams(registry: DynamicPropertyRegistry) {
			registry.add("app.finnhub.base-url") { "http://localhost:${finnhub.port()}/api/v1" }
			registry.add("app.finnhub.api-key") { "finnhub-test-key" }
			registry.add("app.alphavantage.base-url") { "http://localhost:${alphaVantage.port()}" }
			registry.add("app.alphavantage.api-key") { "av-test-key" }
			registry.add("app.openai.base-url") { "http://localhost:${openAi.port()}/v1" }
			registry.add("app.openai.api-key") { "openai-test-key" }
		}

		@JvmStatic
		@AfterAll
		fun stopUpstreams() {
			finnhub.disposeNow()
			alphaVantage.disposeNow()
			openAi.disposeNow()
		}

		private fun HttpServerRequest.record(body: String) =
			RecordedRequest(uri(), HttpHeaders().also { headers -> requestHeaders().forEach { headers.add(it.key, it.value) } }, body)

		private fun HttpServerRequest.queryParam(name: String) =
			UriComponentsBuilder.fromUriString(uri()).build().queryParams.getFirst(name)

		private fun HttpServerResponse.json(body: String) =
			header(HttpHeaders.CONTENT_TYPE, "application/json").sendString(Mono.just(body))

		private fun fixture(path: String) =
			SummaryApiIntegrationTest::class.java.getResource("/fixtures/$path")!!.readText()

		private fun firstArticleId(requestBody: String): String {
			val userMessage = JsonMapper.shared().readTree(requestBody)["messages"][1]["content"].stringValue()
			return Regex("""\[([^\]]+)]""").find(userMessage)!!.groupValues[1]
		}

		private fun completion(citing: String): String {
			val content = """{"overall_sentiment": "positive", "takeaways": [{"text": "Strong quarter", "article_ids": ["$citing"]}], "risk_note": "None noted."}"""
			return """{"choices": [{"message": {"role": "assistant", "content": ${JsonMapper.shared().writeValueAsString(content)}}}]}"""
		}
	}
}
