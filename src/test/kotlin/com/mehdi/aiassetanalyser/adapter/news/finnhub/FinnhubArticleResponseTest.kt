package com.mehdi.aiassetanalyser.adapter.news.finnhub

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FinnhubArticleResponseTest {

	@Test
	fun `maps onto an article`() {
		assertEquals(
			Article(
				id = ArticleId("111000111"),
				headline = "Acme Corp beats Q3 earnings expectations",
				summary = "Acme Corp reported Q3 revenue above analyst estimates.",
				source = "Reuters",
				url = "https://example.com/news/acme-q3-earnings",
				publishedAt = Instant.parse("2024-09-10T16:00:00Z"),
			),
			response().toArticleOrNull(),
		)
	}

	@Test
	fun `is skipped when a required field is missing`() {
		assertNull(response(id = null).toArticleOrNull())
		assertNull(response(headline = null).toArticleOrNull())
		assertNull(response(summary = null).toArticleOrNull())
		assertNull(response(source = null).toArticleOrNull())
		assertNull(response(url = null).toArticleOrNull())
		assertNull(response(datetime = null).toArticleOrNull())
	}

	@Test
	fun `is skipped when a required field is blank`() {
		assertNull(response(headline = " ").toArticleOrNull())
		assertNull(response(summary = "").toArticleOrNull())
		assertNull(response(source = "").toArticleOrNull())
		assertNull(response(url = "").toArticleOrNull())
	}

	@Test
	fun `is skipped when the datetime is out of range`() {
		assertNull(response(datetime = Long.MAX_VALUE).toArticleOrNull())
	}

	private fun response(
		id: Long? = 111000111,
		headline: String? = "Acme Corp beats Q3 earnings expectations",
		summary: String? = "Acme Corp reported Q3 revenue above analyst estimates.",
		source: String? = "Reuters",
		url: String? = "https://example.com/news/acme-q3-earnings",
		datetime: Long? = 1725984000,
	) = FinnhubArticleResponse(id, headline, summary, source, url, datetime)
}
