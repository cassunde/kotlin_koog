package com.cassunde.agent.samples.skill

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.singleRunStrategy
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.features.eventHandler.feature.handleEvents
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.rag.base.files.JVMFileSystemProvider
import ai.koog.skills.discovery.discoverSkills
import ai.koog.skills.prompt.SkillsPromptFormat
import ai.koog.skills.prompt.generateSkillsPrompt
import com.cassunde.agent.llm.models.LFM3_LATEST
import com.cassunde.agent.samples.tools.ProductsTool
import kotlinx.coroutines.runBlocking
import java.nio.file.Paths

fun main() = runBlocking {

    val skillsResource = object {}.javaClass.classLoader.getResource("skills")?:
        error("Pasta 'skills' não encontrada em resources!")

    val skillsRootPath = Paths.get(skillsResource.toURI()).toFile().absolutePath
    val discoveredSkills = discoverSkills(JVMFileSystemProvider.ReadOnly, listOf(skillsRootPath))
    val skillsPrompt = generateSkillsPrompt(discoveredSkills, SkillsPromptFormat.XML)

    val toolRegistry = ToolRegistry.builder()
        .tools(ProductsTool())
        .build()

    val agent2 = AIAgent(
        promptExecutor = simpleOllamaAIExecutor(),
        strategy = singleRunStrategy(),
        llmModel = LFM3_LATEST,
        toolRegistry = toolRegistry,
        systemPrompt = """
            Você é um assistente com acesso a um conjunto de skills especializadas.
            Antes de utilizar uma skill, examine suas definições e diretrizes lendo os arquivos correspondentes.
            $skillsPrompt
        """.trimIndent()
    ) {
        handleEvents {
            onToolCallStarting { context ->
                println(">> Chamando tool: ${context.toolName} | args: ${context.toolArgs}")
            }

            onAgentExecutionFailed { eventContext ->
                println("Erro na execução do agente: ${eventContext.error.message}")
            }

            onLLMStreamingFailed { context ->
                println("Erro durante streaming: ${context.error}")
            }
        }
    }

    val result = agent2.run("Reserve 2 Noteboks para a empresa Stefanini")
    print(result)
}
