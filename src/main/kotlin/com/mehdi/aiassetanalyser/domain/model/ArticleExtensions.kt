package com.mehdi.aiassetanalyser.domain.model

/**
 * Removes articles with a duplicate id, keeping the first occurrence, then orders the rest
 * newest first. The sort is stable, so articles published at the same time keep their order.
 */
fun Iterable<Article>.deduplicateAndOrderByNewest(): List<Article> =
	distinctBy { it.id }.sortedByDescending { it.publishedAt }
