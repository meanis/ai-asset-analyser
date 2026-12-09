package com.mehdi.aiassetanalyser.adapter.newsaggregator.fallback

import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import com.mehdi.aiassetanalyser.domain.port.NewsProviderAggregator
import org.slf4j.LoggerFactory
import kotlin.coroutines.cancellation.CancellationException

/**
 * Tries providers in order and returns the first result with articles.
 * Otherwise returns the last empty result, or throws the last failure, with the earlier ones suppressed, if every provider failed.
 */
class FallbackNewsAggregator(override val providers: List<NewsProvider>) : NewsProviderAggregator {

	init {
		require(providers.isNotEmpty()) { "FallbackNewsAggregator needs at least one provider" }
	}

	override suspend fun fetch(ticker: Ticker): NewsResult {
		var lastEmpty: NewsResult? = null
		val failures = mutableListOf<Exception>()
		for (provider in providers) {
			try {
				val result = provider.fetch(ticker)
				if (result.articles.isNotEmpty()) return result
				lastEmpty = result
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				log.warn("News provider {} failed for ticker {}: {}", provider.javaClass.simpleName, ticker.value, e.toString())
				failures += e
			}
		}
		return lastEmpty ?: throw failures.last().apply { failures.dropLast(1).forEach(::addSuppressed) }
	}

	private companion object {
		val log = LoggerFactory.getLogger(FallbackNewsAggregator::class.java)
	}
}
