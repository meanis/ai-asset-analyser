package com.mehdi.aiassetanalyser.adapter.llm.openai

internal data class ChatCompletionResponse(val choices: List<Choice>?) {

	data class Choice(val message: Message?)

	data class Message(val content: String?)

	val content: String?
		get() = choices?.firstOrNull()?.message?.content
}
