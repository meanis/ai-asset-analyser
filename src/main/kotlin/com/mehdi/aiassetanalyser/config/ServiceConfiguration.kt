package com.mehdi.aiassetanalyser.config

import com.mehdi.aiassetanalyser.adapter.news.alphavantage.AlphaVantageNewsProvider
import com.mehdi.aiassetanalyser.adapter.news.finnhub.FinnhubNewsProvider
import com.mehdi.aiassetanalyser.adapter.newsaggregator.fallback.FallbackNewsAggregator
import com.mehdi.aiassetanalyser.domain.port.NewsProviderAggregator
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import com.mehdi.aiassetanalyser.domain.service.SummaryService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class ServiceConfiguration {

	@Bean
	fun newsProviderAggregator(
		finnhub: FinnhubNewsProvider,
		alphaVantage: AlphaVantageNewsProvider,
		alphaVantageProperties: AlphaVantageProperties,
	): NewsProviderAggregator =
		FallbackNewsAggregator(listOfNotNull(finnhub, alphaVantage.takeIf { alphaVantageProperties.enabled }))

	@Bean
	fun summaryService(newsAggregator: NewsProviderAggregator, summarizer: Summarizer, newsProperties: NewsProperties) =
		SummaryService(newsAggregator, summarizer, newsProperties.maxArticles)
}
