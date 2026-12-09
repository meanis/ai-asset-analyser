package com.mehdi.aiassetanalyser.adapter.news.alphavantage

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AlphaVantageNewsResponseTest {

	@Test
	fun `maps onto an article whose id is derived from the url`() {
		assertEquals(
			Article(
				id = ArticleId("ea2208a171a70777"),
				headline = "Acme Corp shares rally on strong guidance",
				summary = "Acme Corp shares rose after management raised full-year guidance.",
				source = "Zacks Commentary",
				url = "https://example.com/av/acme-rally",
				publishedAt = Instant.parse("2024-09-10T14:30:00Z"),
			),
			item().toArticleOrNull(),
		)
	}

	@Test
	fun `is skipped when a required field is missing`() {
		assertNull(item(title = null).toArticleOrNull())
		assertNull(item(summary = null).toArticleOrNull())
		assertNull(item(source = null).toArticleOrNull())
		assertNull(item(url = null).toArticleOrNull())
		assertNull(item(timePublished = null).toArticleOrNull())
	}

	@Test
	fun `is skipped when a required field is blank`() {
		assertNull(item(title = " ").toArticleOrNull())
		assertNull(item(summary = "").toArticleOrNull())
		assertNull(item(source = "").toArticleOrNull())
		assertNull(item(url = "").toArticleOrNull())
		assertNull(item(timePublished = "").toArticleOrNull())
	}

	@Test
	fun `is skipped when the time published is malformed`() {
		assertNull(item(timePublished = "2024-09-10T14:30:00").toArticleOrNull())
	}

	private fun item(
		title: String? = "Acme Corp shares rally on strong guidance",
		summary: String? = "Acme Corp shares rose after management raised full-year guidance.",
		source: String? = "Zacks Commentary",
		url: String? = "https://example.com/av/acme-rally",
		timePublished: String? = "20240910T143000",
	) = AlphaVantageNewsResponse.Item(title, summary, source, url, timePublished)
}
