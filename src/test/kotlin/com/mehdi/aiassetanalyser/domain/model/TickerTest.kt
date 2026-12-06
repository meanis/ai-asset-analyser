package com.mehdi.aiassetanalyser.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TickerTest {

	@Test
	fun `trims and uppercases the raw value`() {
		assertEquals("AAPL", Ticker.of("  aApl ").value)
	}

	@Test
	fun `tickers that differ only in case or whitespace are equal`() {
		assertEquals(Ticker.of("AAPL"), Ticker.of(" aapl"))
	}

	@Test
	fun `does not otherwise restrict the format`() {
		assertEquals("BRK.B", Ticker.of("brk.b").value)
	}

	@Test
	fun `rejects a blank value`() {
		assertFailsWith<IllegalArgumentException> { Ticker.of("") }
		assertFailsWith<IllegalArgumentException> { Ticker.of("   ") }
	}
}
