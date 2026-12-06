package com.mehdi.aiassetanalyser.adapter.news.finnhub

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import java.time.DateTimeException
import java.time.Instant

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class FinnhubArticleResponse(
	val id: Long?,
	val headline: String?,
	val summary: String?,
	val source: String?,
	val url: String?,
	val datetime: Long?,
) {

	fun toArticleOrNull(): Article? {
		if (id == null || headline.isNullOrBlank() || summary.isNullOrBlank() || source.isNullOrBlank() ||
			url.isNullOrBlank() || datetime == null
		) {
			return null
		}
		val publishedAt = try {
			Instant.ofEpochSecond(datetime)
		} catch (_: DateTimeException) {
			return null
		}
		return Article(ArticleId(id.toString()), headline, summary, source, url, publishedAt)
	}
}
