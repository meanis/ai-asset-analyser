package com.mehdi.aiassetanalyser

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class AiAssetAnalyserApplication

fun main(args: Array<String>) {
	runApplication<AiAssetAnalyserApplication>(*args)
}
