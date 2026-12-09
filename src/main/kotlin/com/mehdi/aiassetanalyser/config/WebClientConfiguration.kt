package com.mehdi.aiassetanalyser.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.util.DefaultUriBuilderFactory
import org.springframework.web.util.UriComponentsBuilder
import reactor.netty.http.client.HttpClient
import java.time.Duration

@Configuration(proxyBeanMethods = false)
class WebClientConfiguration {

	@Bean
	@FinnhubWebClient
	fun finnhubWebClient(builder: WebClient.Builder, properties: FinnhubProperties): WebClient =
		builder.clone()
			.baseUrl(properties.baseUrl)
			.defaultHeader(FINNHUB_TOKEN_HEADER, properties.apiKey)
			.clientConnector(connectorWithTimeout(properties.timeout))
			.build()

	@Bean
	@OpenAiWebClient
	fun openAiWebClient(builder: WebClient.Builder, properties: OpenAiProperties): WebClient =
		builder.clone()
			.baseUrl(properties.baseUrl)
			.defaultHeaders { it.setBearerAuth(properties.apiKey) }
			.clientConnector(connectorWithTimeout(properties.timeout))
			.build()

	@Bean
	@AlphaVantageWebClient
	fun alphaVantageWebClient(builder: WebClient.Builder, properties: AlphaVantageProperties): WebClient =
		builder.clone()
			.uriBuilderFactory(
				DefaultUriBuilderFactory(
					UriComponentsBuilder.fromUriString(properties.baseUrl)
						.queryParam(ALPHAVANTAGE_KEY_PARAM, properties.apiKey.orEmpty()),
				),
			)
			.clientConnector(connectorWithTimeout(properties.timeout))
			.build()

	private fun connectorWithTimeout(timeout: Duration) =
		ReactorClientHttpConnector(HttpClient.create().responseTimeout(timeout))

	private companion object {
		const val FINNHUB_TOKEN_HEADER = "X-Finnhub-Token"
		const val ALPHAVANTAGE_KEY_PARAM = "apikey"
	}
}
