package com.cassunde.agent.samples.basic

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.singleRunStrategy
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import com.cassunde.agent.llm.models.LFM3_LATEST
import kotlinx.coroutines.runBlocking

class AgentBasic

    fun main() = runBlocking {

        val agent = AIAgent(
            promptExecutor = simpleOllamaAIExecutor(),
            llmModel = LFM3_LATEST,
            strategy = singleRunStrategy()
        )

        val result = agent.run("O que voce consegue fazer ?")
        println(result)
    }
