package com.mehdi.aiassetanalyser.adapter.news.alphavantage

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class AlphaVantageNewsResponseTest {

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

	@ParameterizedTest
	@MethodSource("incompleteItems")
	fun `is skipped when a required field is missing or invalid`(item: AlphaVantageNewsResponse.Item) {
		assertNull(item.toArticleOrNull())
	}

	private companion object {
		@JvmStatic
		fun incompleteItems() = listOf(
			argumentSet("missing title", item(title = null)),
			argumentSet("missing summary", item(summary = null)),
			argumentSet("missing source", item(source = null)),
			argumentSet("missing url", item(url = null)),
			argumentSet("missing time published", item(timePublished = null)),
			argumentSet("blank title", item(title = " ")),
			argumentSet("blank summary", item(summary = "")),
			argumentSet("blank source", item(source = "")),
			argumentSet("blank url", item(url = "")),
			argumentSet("blank time published", item(timePublished = "")),
			argumentSet("malformed time published", item(timePublished = "2024-09-10T14:30:00")),
		)

		fun item(
			title: String? = "Acme Corp shares rally on strong guidance",
			summary: String? = "Acme Corp shares rose after management raised full-year guidance.",
			source: String? = "Zacks Commentary",
			url: String? = "https://example.com/av/acme-rally",
			timePublished: String? = "20240910T143000",
		) = AlphaVantageNewsResponse.Item(title, summary, source, url, timePublished)
	}
}
