package com.mehdi.aiassetanalyser.adapter.llm.openai

import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy
import tools.jackson.databind.annotation.JsonNaming

@JsonNaming(SnakeCaseStrategy::class)
internal data class ChatCompletionRequest(
	val model: String,
	val temperature: Double,
	val maxTokens: Int,
	val responseFormat: ResponseFormat,
	val messages: List<Message>,
) {

	data class ResponseFormat(val type: String)

	data class Message(val role: String, val content: String)
}
