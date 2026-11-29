package com.cassunde.agent.llm.strategy

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.dsl.builder.node
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.executor.ollama.client.OllamaModels
import com.cassunde.agent.domain.repository.StockRepository
import com.cassunde.agent.llm.model.ProductCatalog
import com.cassunde.agent.llm.model.ProductStock
import com.cassunde.agent.llm.model.ProductStockCatalog
import org.springframework.stereotype.Service

@Service
class StockStrategy(
    private val stockRepository: StockRepository
) {

    val catalogStrategy = strategy<String, String>("catalog-extractor") {
        val extractNode by node<String, ProductCatalog> { userQuery ->
            llm.writeSession {
                appendPrompt { user(userQuery) }
                val response = requestLLMStructured<ProductCatalog>()
                response.getOrNull()?.data ?: ProductCatalog(emptyList())
            }
        }

        val verifyStockNode by node<ProductCatalog, ProductStockCatalog> { catalog ->
            val verifiedProducts = catalog.products.map { product ->
                val stock = stockRepository.findStockByName(product.name)
                val balance = stock?.balance ?: 0
                print("product ${product.name} balance $balance")
                ProductStock(
                    name = product.name,
                    price = stock?.product?.price?.toDouble() ?: product.price,
                    balance = balance,
                    hasStock = balance > 0
                )
            }
            ProductStockCatalog(verifiedProducts)
        }

        val registerOrderNode by node<ProductStockCatalog, String> { catalog ->
            val itemsSummary = catalog.products.joinToString(", ") { "${it.name} ($${it.price})" }
            llm.writeSession {
                appendPrompt {
                    user(
                        "All requested products are in stock: $itemsSummary. " +
                            "Return a short confirmation message stating that the order has been registered."
                    )
                }
                requestLLMWithoutTools().textContent()
            }
        }

        val outOfStockNode by node<ProductStockCatalog, String> { catalog ->
            val unavailableProducts = catalog.products
                .filter { !it.hasStock }
                .joinToString(", ") { it.name }

            llm.writeSession {
                appendPrompt {
                    user(
                        "The order could not be registered because the following products do not have stock balance: $unavailableProducts. " +
                            "Return a clear message informing the user which products do not have stock balance."
                    )
                }
                requestLLMWithoutTools().textContent()
            }
        }

        edge(nodeStart forwardTo extractNode)
        edge(extractNode forwardTo verifyStockNode)
        edge(
            verifyStockNode forwardTo registerOrderNode onCondition { catalog ->
                catalog.products.isNotEmpty() && catalog.products.all { it.hasStock }
            }
        )
        edge(
            verifyStockNode forwardTo outOfStockNode onCondition { catalog ->
                catalog.products.isEmpty() || catalog.products.any { !it.hasStock }
            }
        )
        edge(registerOrderNode forwardTo nodeFinish)
        edge(outOfStockNode forwardTo nodeFinish)
    }

    suspend fun processStock(message: String): String {
        val agent = AIAgent(
            promptExecutor = simpleOllamaAIExecutor(),
            llmModel = OllamaModels.Meta.LLAMA_3_2_3B,
            strategy = catalogStrategy
        )

        val result: String = agent.run(message)
        println(result)
        return result
    }
}
