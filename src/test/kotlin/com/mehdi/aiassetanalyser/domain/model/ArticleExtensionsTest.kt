package com.mehdi.aiassetanalyser.domain.model

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleExtensionsTest {

	@Test
	fun `orders articles newest first`() {
		val articles = listOf(
			article("old", "2024-09-01T00:00:00Z"),
			article("new", "2024-09-10T00:00:00Z"),
			article("mid", "2024-09-05T00:00:00Z"),
		)

		assertEquals(listOf("new", "mid", "old"), articles.deduplicateAndOrderByNewest().map { it.id.value })
	}

	@Test
	fun `keeps the first occurrence of a duplicate id even when a later one is newer`() {
		val first = article("a1", "2024-09-01T00:00:00Z", headline = "first")
		val laterDuplicate = article("a1", "2024-09-10T00:00:00Z", headline = "later duplicate")

		val result = listOf(first, laterDuplicate).deduplicateAndOrderByNewest()

		assertEquals(listOf(first), result)
	}

	@Test
	fun `keeps the input order for articles published at the same time`() {
		val sameTime = "2024-09-10T00:00:00Z"
		val articles = listOf(article("b", sameTime), article("a", sameTime), article("c", sameTime))

		assertEquals(listOf("b", "a", "c"), articles.deduplicateAndOrderByNewest().map { it.id.value })
	}

	@Test
	fun `returns an empty list for no articles`() {
		assertTrue(emptyList<Article>().deduplicateAndOrderByNewest().isEmpty())
	}

	private fun article(id: String, publishedAt: String, headline: String = "Headline $id") = Article(
		id = ArticleId(id),
		headline = headline,
		summary = "Summary",
		source = "Some Source",
		url = "https://example.com/$id",
		publishedAt = Instant.parse(publishedAt),
	)
}
