package com.mehdi.aiassetanalyser.domain.model

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class ArticleIdTest {

	@Test
	fun `ids with the same value are equal`() {
		assertEquals(ArticleId("a1"), ArticleId("a1"))
		assertNotEquals(ArticleId("a1"), ArticleId("a2"))
	}

	@ParameterizedTest
	@ValueSource(strings = ["", "   ", "\t"])
	fun `rejects a blank value`(value: String) {
		assertFailsWith<IllegalArgumentException> { ArticleId(value) }
	}
}
