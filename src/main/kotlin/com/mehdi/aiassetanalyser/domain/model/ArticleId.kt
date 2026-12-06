package com.mehdi.aiassetanalyser.domain.model

@JvmInline
value class ArticleId(val value: String) {
	init {
		require(value.isNotBlank()) { "ArticleId must not be blank" }
	}
}
