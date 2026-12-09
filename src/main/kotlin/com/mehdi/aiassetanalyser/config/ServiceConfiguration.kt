package com.mehdi.aiassetanalyser.config

import com.mehdi.aiassetanalyser.adapter.news.finnhub.FinnhubNewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import com.mehdi.aiassetanalyser.domain.service.SummaryService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class ServiceConfiguration {

	@Bean
	fun summaryService(finnhub: FinnhubNewsProvider, summarizer: Summarizer, newsProperties: NewsProperties) =
		SummaryService(finnhub, summarizer, newsProperties.maxArticles)
}
