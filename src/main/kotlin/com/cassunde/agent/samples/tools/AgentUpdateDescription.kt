package com.cassunde.agent.samples.tools

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.singleRunStrategy
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import com.cassunde.agent.llm.models.LFM3_LATEST
import kotlinx.coroutines.runBlocking


fun main() = runBlocking {

    val toolRegistry = ToolRegistry.builder()
        .tools(ProductsTool()).build()

    val agent = AIAgent(
        promptExecutor = simpleOllamaAIExecutor(),
        strategy = singleRunStrategy(),
        llmModel = LFM3_LATEST,
        toolRegistry = toolRegistry,
        systemPrompt = """
            Seu papel é melhorar a descrição dos produtos, deixe a descrição mais comercial
        """
    )

    val result = agent.run("Revise as descrições de todos os produtos")
    print(result)
}
