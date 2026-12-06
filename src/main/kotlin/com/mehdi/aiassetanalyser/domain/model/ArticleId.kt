package com.mehdi.aiassetanalyser.domain.model

/** Identifies an article within a summary; takeaways cite articles by this id. */
@JvmInline
value class ArticleId(val value: String) {
	init {
		require(value.isNotBlank()) { "ArticleId must not be blank" }
	}
}
