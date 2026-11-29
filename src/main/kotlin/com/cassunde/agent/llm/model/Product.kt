package com.cassunde.agent.llm.model

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Details about a product item")
data class Product(
    @property:LLMDescription("Name of the product")
    val name: String,
    @property:LLMDescription("Price in USD")
    val price: Double
)
