package com.cassunde.agent.llm.tool

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import com.cassunde.agent.domain.repository.StockRepository
import org.springframework.stereotype.Component

@Component
@LLMDescription("Tools for querying product stock information and finding available alternatives")
class StockTools(
    private val stockRepository: StockRepository
) : ToolSet {

    @Tool
    @LLMDescription("Finds the stock balance and details of a specific product by its exact name")
    fun findStockByProductName(
        @LLMDescription("The exact name of the product to search in stock")
        productName: String
    ): String {
        val stock = stockRepository.findStockByName(productName)
            ?: return "Stock not found for product: $productName"

        return "Product: ${stock.product.name} | Balance: ${stock.balance} | Price: ${stock.product.price}"
    }

    @Tool
    @LLMDescription("Lists all products that currently have available stock balance greater than zero")
    fun listAvailableProductsInStock(): String {
        val availableStocks = stockRepository.findAllAvailableInStock()
        if (availableStocks.isEmpty()) {
            return "No products currently have stock balance available."
        }

        return availableStocks.joinToString("\n") { stock ->
            "Product: ${stock.product.name} | Balance: ${stock.balance} | Price: ${stock.product.price}"
        }
    }
}
