package com.mehdi.aiassetanalyser.config

import com.mehdi.aiassetanalyser.adapter.news.alphavantage.AlphaVantageNewsProvider
import com.mehdi.aiassetanalyser.adapter.news.finnhub.FinnhubNewsProvider
import io.mockk.mockk
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals

class ServiceConfigurationTest {

	private val finnhub = mockk<FinnhubNewsProvider>()
	private val alphaVantage = mockk<AlphaVantageNewsProvider>()

	@Test
	fun `includes Alpha Vantage after Finnhub when its API key is set`() {
		assertEquals(listOf(finnhub, alphaVantage), newsProviderAggregator(alphaVantageKey = "av-key").providers)
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = [" "])
	fun `leaves Alpha Vantage out when its API key is unset or blank`(alphaVantageKey: String?) {
		assertEquals(listOf(finnhub), newsProviderAggregator(alphaVantageKey).providers)
	}

	private fun newsProviderAggregator(alphaVantageKey: String?) = ServiceConfiguration().newsProviderAggregator(
		finnhub,
		alphaVantage,
		AlphaVantageProperties(alphaVantageKey, "https://www.alphavantage.co", Duration.ofSeconds(5)),
	)
}
