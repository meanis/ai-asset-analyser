package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.adapter.llm.openai.ChatCompletionRequest.ResponseFormat
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.Ticker
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class SummaryRequestFactoryTest {

	@Test
	fun `asks for deterministic json output from the configured model`() {
		val request = SummaryRequestFactory.create("gpt-4o-mini", Ticker.of("ACME"), listOf(article("a1")))

		assertEquals("gpt-4o-mini", request.model)
		assertEquals(0.0, request.temperature)
		assertEquals(500, request.maxTokens)
		assertEquals(ResponseFormat("json_object"), request.responseFormat)
		assertEquals(listOf("system", "user"), request.messages.map { it.role })
		assertContains(request.messages.first().content, "Using ONLY the information in those articles")
	}

	@Test
	fun `lists each article with its id, headline and summary`() {
		val request = SummaryRequestFactory.create("gpt-4o-mini", Ticker.of("ACME"), listOf(article("a1"), article("a2")))

		assertEquals(
			"Ticker: ACME\nArticles:\n[a1] Headline a1 — Summary a1\n[a2] Headline a2 — Summary a2",
			request.messages.last().content,
		)
	}

	@Test
	fun `truncates long article summaries`() {
		val request = SummaryRequestFactory.create("gpt-4o-mini", Ticker.of("ACME"), listOf(article("a1", summary = "x".repeat(600))))

		assertEquals("[a1] Headline a1 — ${"x".repeat(500)}...", request.messages.last().content.lines().last())
	}

	@Test
	fun `serializes with the snake case field names of the OpenAI API`() {
		val mapper = jsonMapper { addModule(kotlinModule()) }

		val json = mapper.readTree(mapper.writeValueAsString(SummaryRequestFactory.create("gpt-4o-mini", Ticker.of("ACME"), emptyList())))

		assertEquals(setOf("model", "temperature", "max_tokens", "response_format", "messages"), json.propertyNames().toSet())
		assertEquals("json_object", json["response_format"]["type"].stringValue())
	}

	private fun article(id: String, summary: String = "Summary $id") =
		Article(ArticleId(id), "Headline $id", summary, "Reuters", "https://example.com/$id", Instant.EPOCH)
}
