package com.mehdi.aiassetanalyser.domain.model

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

	@Test
	fun `rejects a blank value`() {
		assertFailsWith<IllegalArgumentException> { ArticleId("") }
		assertFailsWith<IllegalArgumentException> { ArticleId("   ") }
	}
}
