package com.cassunde.agent.llm.model

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Collection of products")
data class ProductCatalog(
    @property:LLMDescription("List of available products")
    val products: List<Product>,
    @property:LLMDescription("Message to client")
    var clientMessage: String? = ""
)