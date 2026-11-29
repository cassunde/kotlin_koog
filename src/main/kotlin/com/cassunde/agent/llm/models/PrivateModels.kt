package com.cassunde.agent.llm.models

import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel

class PrivateModels {
}

@JvmField
public val LFM3_LATEST: LLModel = LLModel(
    provider = LLMProvider.Ollama,
    id = "lfm3:latest",
    capabilities = listOf(
        LLMCapability.Temperature,
        LLMCapability.Schema.JSON.Basic,
        LLMCapability.Tools
    ),
    contextLength = 131_072,
)