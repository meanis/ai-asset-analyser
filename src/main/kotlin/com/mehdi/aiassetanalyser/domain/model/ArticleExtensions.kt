package com.mehdi.aiassetanalyser.domain.model

fun Iterable<Article>.deduplicateAndOrderByNewest(): List<Article> =
	distinctBy { it.id }.sortedByDescending { it.publishedAt }
