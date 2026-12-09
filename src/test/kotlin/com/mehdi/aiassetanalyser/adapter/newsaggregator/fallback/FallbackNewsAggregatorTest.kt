package com.mehdi.aiassetanalyser.adapter.newsaggregator.fallback

import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.ArticleId
import com.mehdi.aiassetanalyser.domain.model.NewsResult
import com.mehdi.aiassetanalyser.domain.model.Ticker
import com.mehdi.aiassetanalyser.domain.port.NewsProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FallbackNewsAggregatorTest {

	private val primary = mockk<NewsProvider>()
	private val secondary = mockk<NewsProvider>()
	private val tertiary = mockk<NewsProvider>()

	@Test
	fun `returns the primary result without calling the fallback when it has articles`() = runTest {
		val expected = news("primary", "p1")
		coEvery { primary.fetch(ACME) } returns expected

		val result = FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME)

		assertEquals(expected, result)
		coVerify(exactly = 0) { secondary.fetch(any()) }
	}

	@Test
	fun `falls back when the primary returns no articles`() = runTest {
		val expected = news("secondary", "s1")
		coEvery { primary.fetch(ACME) } returns news("primary")
		coEvery { secondary.fetch(ACME) } returns expected

		assertEquals(expected, FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME))
	}

	@Test
	fun `falls back when the primary fails`() = runTest {
		val expected = news("secondary", "s1")
		coEvery { primary.fetch(ACME) } throws IllegalStateException("primary down")
		coEvery { secondary.fetch(ACME) } returns expected

		assertEquals(expected, FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME))
	}

	@Test
	fun `tries providers in order until one returns articles`() = runTest {
		val expected = news("tertiary", "t1")
		coEvery { primary.fetch(ACME) } throws IllegalStateException("primary down")
		coEvery { secondary.fetch(ACME) } returns news("secondary")
		coEvery { tertiary.fetch(ACME) } returns expected

		assertEquals(expected, FallbackNewsAggregator(listOf(primary, secondary, tertiary)).fetch(ACME))
	}

	@Test
	fun `returns the last empty result when no provider has articles`() = runTest {
		coEvery { primary.fetch(ACME) } returns news("primary")
		coEvery { secondary.fetch(ACME) } returns news("secondary")

		assertEquals(news("secondary"), FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME))
	}

	@Test
	fun `returns an empty result rather than a later failure`() = runTest {
		coEvery { primary.fetch(ACME) } returns news("primary")
		coEvery { secondary.fetch(ACME) } throws IllegalStateException("secondary down")

		assertEquals(news("primary"), FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME))
	}

	@Test
	fun `propagates the last failure when every provider fails`() = runTest {
		coEvery { primary.fetch(ACME) } throws IllegalStateException("primary down")
		coEvery { secondary.fetch(ACME) } throws IllegalStateException("secondary down")

		val error = assertFailsWith<IllegalStateException> { FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME) }

		assertEquals("secondary down", error.message)
	}

	@Test
	fun `keeps the earlier failures as suppressed when every provider fails`() = runTest {
		coEvery { primary.fetch(ACME) } throws IllegalStateException("primary down")
		coEvery { secondary.fetch(ACME) } throws IllegalStateException("secondary down")
		coEvery { tertiary.fetch(ACME) } throws IllegalStateException("tertiary down")

		val error = assertFailsWith<IllegalStateException> {
			FallbackNewsAggregator(listOf(primary, secondary, tertiary)).fetch(ACME)
		}

		assertEquals("tertiary down", error.message)
		assertEquals(listOf("secondary down"), error.suppressed.map { it.message })
		assertEquals(listOf("primary down"), error.suppressed.single().suppressed.map { it.message })
	}

	@Test
	fun `propagates a single provider's failure`() = runTest {
		coEvery { primary.fetch(ACME) } throws IllegalStateException("primary down")

		assertFailsWith<IllegalStateException> { FallbackNewsAggregator(listOf(primary)).fetch(ACME) }
	}

	@Test
	fun `does not fall back on cancellation`() = runTest {
		coEvery { primary.fetch(ACME) } throws CancellationException("cancelled")

		assertFailsWith<CancellationException> { FallbackNewsAggregator(listOf(primary, secondary)).fetch(ACME) }
		coVerify(exactly = 0) { secondary.fetch(any()) }
	}

	@Test
	fun `requires at least one provider`() {
		assertFailsWith<IllegalArgumentException> { FallbackNewsAggregator(emptyList()) }
	}

	private companion object {
		val ACME = Ticker.of("ACME")

		fun news(sourceProvider: String, vararg ids: String) = NewsResult(
			ids.map {
				Article(
					id = ArticleId(it),
					headline = "Headline $it",
					summary = "Summary",
					source = "Some Source",
					url = "https://example.com/$it",
					publishedAt = Instant.parse("2024-09-10T00:00:00Z"),
				)
			},
			sourceProvider,
		)
	}
}
