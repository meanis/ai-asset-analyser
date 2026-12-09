package com.mehdi.aiassetanalyser.adapter.news.alphavantage

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy
import tools.jackson.databind.annotation.JsonNaming
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.HexFormat

internal data class AlphaVantageNewsResponse(val feed: List<Item>?) {

	@JsonNaming(SnakeCaseStrategy::class)
	data class Item(
		val title: String?,
		val summary: String?,
		val source: String?,
		val url: String?,
		val timePublished: String?,
	) {

		fun toArticleOrNull(): Article? {
			if (title.isNullOrBlank() || summary.isNullOrBlank() || source.isNullOrBlank() || url.isNullOrBlank() ||
				timePublished.isNullOrBlank()
			) {
				return null
			}
			val publishedAt = try {
				LocalDateTime.parse(timePublished, TIME_PUBLISHED_FORMAT).toInstant(ZoneOffset.UTC)
			} catch (_: DateTimeParseException) {
				return null
			}
			return Article(articleId(url), title, summary, source, url, publishedAt)
		}

		private fun articleId(url: String): ArticleId {
			val digest = MessageDigest.getInstance("SHA-1").digest(url.toByteArray())
			return ArticleId(HexFormat.of().formatHex(digest).take(ARTICLE_ID_LENGTH))
		}

		private companion object {
			const val ARTICLE_ID_LENGTH = 16
			val TIME_PUBLISHED_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
		}
	}
}
