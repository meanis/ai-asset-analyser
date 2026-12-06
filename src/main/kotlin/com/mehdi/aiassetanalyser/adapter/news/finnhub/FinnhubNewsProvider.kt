package com.mehdi.aiassetanalyser.adapter.news.finnhub

import com.mehdi.aiassetanalyser.config.FinnhubWebClient
import com.mehdi.aiassetanalyser.config.NewsProperties
import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import java.time.Clock
import java.time.LocalDate

@Component
class FinnhubNewsProvider(
	@FinnhubWebClient private val webClient: WebClient,
	private val newsProperties: NewsProperties,
	private val clock: Clock = Clock.systemUTC(),
) : NewsProvider {

	override suspend fun fetch(ticker: Ticker): NewsResult {
		val today = LocalDate.now(clock)
		val items = webClient.get()
			.uri { uri ->
				uri.path("/company-news")
					.queryParam("symbol", ticker.value)
					.queryParam("from", today.minusDays(newsProperties.lookbackDays.toLong()))
					.queryParam("to", today)
					.build()
			}
			.retrieve()
			.awaitBodyOrNull<List<FinnhubArticleResponse>>()
			.orEmpty()

		return NewsResult(items.mapNotNull { it.toArticleOrNull() }, SOURCE_PROVIDER)
	}

	companion object {
		const val SOURCE_PROVIDER = "finnhub"
	}
}
