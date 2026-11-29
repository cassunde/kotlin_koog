package com.cassunde.agent.samples.events

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.singleRunStrategy
import ai.koog.agents.features.eventHandler.feature.handleEvents
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import com.cassunde.agent.llm.models.LFM3_LATEST
import kotlinx.coroutines.runBlocking

class AgentBasicWithEvents

    fun main() = runBlocking {

        val agent = AIAgent(
            promptExecutor = simpleOllamaAIExecutor(),
            llmModel = LFM3_LATEST,
            strategy = singleRunStrategy()
        ){
            handleEvents {
                onAgentExecutionFailed { eventContext ->
                    println("Erro na execução do agente: ${eventContext.error.message}")
                }

                onLLMStreamingFailed { context ->
                    println("Erro durante streaming: ${context.error}")
                }

                onLLMCallCompleted { context ->
                    println(">> Finalizando processo: ${context.prompt}")
                }

                onLLMCallStarting { context ->
                    println(">> Iniciando processo: ${context.prompt}")
                }
            }
        }

        val result = agent.run("O que voce consegue fazer ?")
        println(result)
    }
