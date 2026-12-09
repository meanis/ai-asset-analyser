package com.mehdi.aiassetanalyser.adapter.news.finnhub

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class FinnhubArticleResponseTest {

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

	@ParameterizedTest
	@MethodSource("incompleteResponses")
	fun `is skipped when a required field is missing or invalid`(response: FinnhubArticleResponse) {
		assertNull(response.toArticleOrNull())
	}

	private companion object {
		@JvmStatic
		fun incompleteResponses() = listOf(
			argumentSet("missing id", response(id = null)),
			argumentSet("missing headline", response(headline = null)),
			argumentSet("missing summary", response(summary = null)),
			argumentSet("missing source", response(source = null)),
			argumentSet("missing url", response(url = null)),
			argumentSet("missing datetime", response(datetime = null)),
			argumentSet("blank headline", response(headline = " ")),
			argumentSet("blank summary", response(summary = "")),
			argumentSet("blank source", response(source = "")),
			argumentSet("blank url", response(url = "")),
			argumentSet("out of range datetime", response(datetime = Long.MAX_VALUE)),
		)

		fun response(
			id: Long? = 111000111,
			headline: String? = "Acme Corp beats Q3 earnings expectations",
			summary: String? = "Acme Corp reported Q3 revenue above analyst estimates.",
			source: String? = "Reuters",
			url: String? = "https://example.com/news/acme-q3-earnings",
			datetime: Long? = 1725984000,
		) = FinnhubArticleResponse(id, headline, summary, source, url, datetime)
	}
}
