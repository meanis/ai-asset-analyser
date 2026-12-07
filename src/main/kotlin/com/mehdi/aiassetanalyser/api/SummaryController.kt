package com.mehdi.aiassetanalyser.api

import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.service.SummaryService
import kotlinx.coroutines.CancellationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
class SummaryController(private val summaryService: SummaryService) {

	@GetMapping("/api/summary/{ticker}")
	suspend fun getSummary(@PathVariable ticker: String): StockSummaryResponse {
		val symbol = try {
			Ticker.of(ticker)
		} catch (_: IllegalArgumentException) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Ticker must not be blank")
		}
		val summary = try {
			summaryService.getSummary(symbol)
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			log.warn("News provider unavailable for ticker {}", symbol.value, e)
			throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "News provider unavailable")
		}
		return summary.toResponse()
	}

	private companion object {
		val log = LoggerFactory.getLogger(SummaryController::class.java)
	}
}
