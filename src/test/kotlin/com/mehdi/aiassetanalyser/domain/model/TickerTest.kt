package com.mehdi.aiassetanalyser.domain.model

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TickerTest {

	@ParameterizedTest
	@MethodSource("normalizations")
	fun `trims and uppercases the raw value without otherwise restricting the format`(normalization: Normalization) {
		assertEquals(normalization.expected, Ticker.of(normalization.raw).value)
	}

	@Test
	fun `tickers that differ only in case or whitespace are equal`() {
		assertEquals(Ticker.of("AAPL"), Ticker.of(" aapl"))
	}

	@ParameterizedTest
	@ValueSource(strings = ["", "   ", "\t"])
	fun `rejects a blank value`(raw: String) {
		assertFailsWith<IllegalArgumentException> { Ticker.of(raw) }
	}

	data class Normalization(val raw: String, val expected: String)

	private companion object {
		@JvmStatic
		fun normalizations() = listOf(
			Normalization(raw = "  aApl ", expected = "AAPL"),
			Normalization(raw = "brk.b", expected = "BRK.B"),
		)
	}
}
