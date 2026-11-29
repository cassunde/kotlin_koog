package com.cassunde.agent.samples.objects

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.dsl.builder.node
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import com.cassunde.agent.llm.model.ProductCatalog
import com.cassunde.agent.llm.models.LFM3_LATEST

class AgentObject

val catalogStrategy = strategy<String, ProductCatalog>("catalog-extractor") {
    val extractNode by node<String, ProductCatalog> { userQuery ->
        llm.writeSession {
            appendPrompt { user(userQuery) }
            val response = requestLLMStructured<ProductCatalog>()
            response.getOrNull()?.data ?: ProductCatalog(emptyList())
        }
    }

//    val translate by node<ProductCatalog, ProductCatalog> { userQuery ->
//        llm.writeSession {
//            appendPrompt { user( """Create a simple message in Spanish to client using 50 characters""" ) }
//            val response = requestLLMWithoutTools()
//            userQuery.clientMessage = response.textContent()
//            userQuery
//        }
//    }
    edge(nodeStart forwardTo extractNode)
    edge(extractNode forwardTo nodeFinish)
//    edge(translate forwardTo nodeFinish)
}

val agent = AIAgent(
    promptExecutor = simpleOllamaAIExecutor(),
    llmModel = LFM3_LATEST,
    strategy = catalogStrategy
)

suspend fun main() {
    val catalog: ProductCatalog = agent.run("I would like three products, one: Notebook Dell by $1000.00, Second: Keyboard Longitech MX22 by $34,00 and last a Bag by $50.00 ")
//    println(catalog.clientMessage)
    catalog.products.forEach { println(">> nome: ${it.name}: preco>>>: $${it.price}") }
}