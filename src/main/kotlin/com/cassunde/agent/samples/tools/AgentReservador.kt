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
            Seu papel é apenas reservar o produto, MAS APENAS se ele tiver ESTOQUE suficiente, sempre consulte o estoque antes 
            de reservar, IMPORTANTE: lembre-se de colocar o nome dos produtos no singular antes de consultar
        """
    )

    val result = agent.run("Reserve 20 Notebooks para a empresa Stefanini")
    print(result)
}
