package com.cassunde.agent.llm.model

import kotlinx.serialization.Serializable

@Serializable
data class ProductStock(
    val name: String,
    val price: Double,
    val balance: Int,
    val hasStock: Boolean
)

@Serializable
data class ProductStockCatalog(
    val products: List<ProductStock>
)
