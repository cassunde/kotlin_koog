package com.cassunde.agent.llm.strategy

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.*
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.executor.ollama.client.OllamaModels
import com.cassunde.agent.llm.tool.StockTools
import org.springframework.stereotype.Service

@Service
class StockAssistantStrategy(
    private val stockTools: StockTools
) {

    val assistantStrategy = strategy<String, String>("stock-assistant-multi-hop") {
        val callLLM by nodeLLMRequest()
        val executeTool by nodeExecuteTools()
        val sendToolResult by nodeLLMSendToolResults()

        edge(nodeStart forwardTo callLLM)

        // First hop: LLM decides whether to invoke tool(s) or respond directly
        edge(callLLM forwardTo executeTool onToolCalls { true })
        edge(callLLM forwardTo nodeFinish onTextMessage { true })

        // Return tool output to LLM context
        edge(executeTool forwardTo sendToolResult)

        // Multi-hop reasoning loop: after inspecting the tool result, the LLM can call another tool
        // (e.g., check a fallback product or list available alternatives) or finish with an answer
        edge(sendToolResult forwardTo executeTool onToolCalls { true })
        edge(sendToolResult forwardTo nodeFinish onTextMessage { true })
    }

    suspend fun chat(message: String): String {
        val toolRegistry = ToolRegistry {
            tools(stockTools.asTools())
        }

        val agent = AIAgent(
            promptExecutor = simpleOllamaAIExecutor(),
            llmModel = OllamaModels.Meta.LLAMA_3_2_3B,
            toolRegistry = toolRegistry,
            systemPrompt = """
                You are a stock assistant capable of multi-step reasoning.
                1. When a user asks about a product, check its stock using findStockByProductName.
                2. If the requested product is out of stock (Balance: 0) or not found:
                   - If the user mentioned a second/alternative product, call findStockByProductName for that next product.
                   - Otherwise, call listAvailableProductsInStock to suggest in-stock alternatives.
                3. Only provide your final answer after verifying stock availability via tools.
            """.trimIndent(),
            strategy = assistantStrategy
        )

        val response: String = agent.run(message)
        println(response)
        return response
    }
}
