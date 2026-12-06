package com.mehdi.aiassetanalyser.adapter.llm.openai

import com.mehdi.aiassetanalyser.adapter.llm.openai.ChatCompletionRequest.Message
import com.mehdi.aiassetanalyser.adapter.llm.openai.ChatCompletionRequest.ResponseFormat
import com.mehdi.aiassetanalyser.domain.model.Article
import com.mehdi.aiassetanalyser.domain.model.Ticker

internal object SummaryRequestFactory {

	private const val MAX_ARTICLE_SUMMARY_CHARS = 500
	private const val MAX_COMPLETION_TOKENS = 500

	private const val SYSTEM_PROMPT =
		"You are a financial news summarizer. You will be given a numbered list of " +
			"news articles about a stock ticker. Using ONLY the information in those " +
			"articles, respond with a JSON object with this exact shape: " +
			"{\"overall_sentiment\": \"positive\" | \"negative\" | \"neutral\" | \"mixed\", \"takeaways\": " +
			"[{\"text\": string, \"article_ids\": [string, ...]}, ...], \"risk_note\": string}. " +
			"Every takeaway must cite at least one article, and every id in article_ids must " +
			"be one of the numbered article ids given below. " +
			"Provide 3-5 takeaways when enough material exists, and never more than 5."

	fun create(model: String, ticker: Ticker, articles: List<Article>) = ChatCompletionRequest(
		model = model,
		temperature = 0.0,
		maxTokens = MAX_COMPLETION_TOKENS,
		responseFormat = ResponseFormat("json_object"),
		messages = listOf(
			Message("system", SYSTEM_PROMPT),
			Message("user", userMessage(ticker, articles)),
		),
	)

	private fun userMessage(ticker: Ticker, articles: List<Article>): String =
		(listOf("Ticker: ${ticker.value}", "Articles:") +
			articles.map { "[${it.id.value}] ${it.headline} — ${truncate(it.summary)}" })
			.joinToString("\n")

	private fun truncate(text: String): String =
		if (text.length <= MAX_ARTICLE_SUMMARY_CHARS) text else text.take(MAX_ARTICLE_SUMMARY_CHARS) + "..."
}
