package com.mehdi.aiassetanalyser.adapter.news.alphavantage

import com.mehdi.aiassetanalyser.config.AlphaVantageWebClient
import com.mehdi.aiassetanalyser.config.NewsProperties
import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Component
class AlphaVantageNewsProvider(
	@AlphaVantageWebClient private val webClient: WebClient,
	private val newsProperties: NewsProperties,
	private val clock: Clock = Clock.systemUTC(),
) : NewsProvider {

	override suspend fun fetch(ticker: Ticker): NewsResult {
		val timeFrom = LocalDateTime.now(clock).minusDays(newsProperties.lookbackDays.toLong())
		val response = webClient.get()
			.uri { uri ->
				uri.path("/query")
					.queryParam("function", "NEWS_SENTIMENT")
					.queryParam("tickers", ticker.value)
					.queryParam("time_from", timeFrom.format(TIME_FROM_FORMAT))
					.build()
			}
			.retrieve()
			.awaitBodyOrNull<AlphaVantageNewsResponse>()

		// TODO: Alpha Vantage reports rate limits and errors as HTTP 200 with an "Information", "Note" or
		//  "Error Message" body and no "feed", which ends up here as an empty result. Map those fields in
		//  AlphaVantageNewsResponse and throw when "feed" is missing and one is set (without echoing the body),
		//  so FallbackNewsAggregator treats it as a failure. Add fixtures and adapter tests for each case.
		return NewsResult(response?.feed.orEmpty().mapNotNull { it.toArticleOrNull() }, SOURCE_PROVIDER)
	}

	companion object {
		const val SOURCE_PROVIDER = "alphavantage"

		private val TIME_FROM_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmm")
	}
}
