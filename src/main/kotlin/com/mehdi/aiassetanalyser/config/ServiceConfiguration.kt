package com.mehdi.aiassetanalyser.config

import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.Summarizer
import com.mehdi.aiassetanalyser.domain.service.SummaryService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class ServiceConfiguration {

	@Bean
	fun summaryService(newsProvider: NewsProvider, summarizer: Summarizer, newsProperties: NewsProperties) =
		SummaryService(newsProvider, summarizer, newsProperties.maxArticles)
}
