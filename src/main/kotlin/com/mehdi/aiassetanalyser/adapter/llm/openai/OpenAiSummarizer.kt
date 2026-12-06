package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.config.OpenAiProperties
import com.mehdi.aiassetanalyser.config.OpenAiWebClient
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.StockSummary
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import org.slf4j.LoggerFactory
import org.springframework.core.codec.CodecException
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientException
import org.springframework.web.reactive.function.client.awaitBody
import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper

@Component
class OpenAiSummarizer(
	@OpenAiWebClient private val webClient: WebClient,
	private val properties: OpenAiProperties,
	private val jsonMapper: JsonMapper,
) : Summarizer {

	override suspend fun summarize(ticker: Ticker, articles: List<Article>): StockSummary =
		try {
			val completion = webClient.post()
				.uri("/chat/completions")
				.bodyValue(SummaryRequestFactory.create(properties.model, ticker, articles))
				.retrieve()
				.awaitBody<ChatCompletionResponse>()
			val content = completion.content ?: throw InvalidSummaryException("completion has no message content")
			content.toStockSummary(ticker, articles)
		} catch (e: Exception) {
			if (DEGRADING_FAILURES.none { it.isInstance(e) }) throw e
			log.warn("Summarizer degraded for ticker {}: {}", ticker.value, e.toString())
			StockSummary.degraded(ticker, articles, SOURCE_PROVIDER)
		}

	private fun String.toStockSummary(
		ticker: Ticker,
		articles: List<Article>
	): StockSummary =
		jsonMapper.readValue(this, SummarizerOutput::class.java).toStockSummary(ticker, articles, SOURCE_PROVIDER)

	companion object {
		const val SOURCE_PROVIDER = "openai"

		private val log = LoggerFactory.getLogger(OpenAiSummarizer::class.java)

		private val DEGRADING_FAILURES = listOf(
			WebClientException::class,
			CodecException::class,
			JacksonException::class,
			InvalidSummaryException::class,
		)
	}
}
