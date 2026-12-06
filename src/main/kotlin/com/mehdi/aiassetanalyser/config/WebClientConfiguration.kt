package com.mehdi.aiassetanalyser.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.web.reactive.function.client.WebClient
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

	private fun connectorWithTimeout(timeout: Duration) =
		ReactorClientHttpConnector(HttpClient.create().responseTimeout(timeout))

	private companion object {
		const val FINNHUB_TOKEN_HEADER = "X-Finnhub-Token"
	}
}
