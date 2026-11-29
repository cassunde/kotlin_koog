package com.cassunde.agent.samples.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.*

@LLMDescription("Ferramentas para gerenciamento de pedidos e estoque de produtos..")
class ProductsTool : ToolSet {
    private val httpClient = HttpClient.newHttpClient()

    @Tool
    @LLMDescription("Tool para Consultar o estoque do produto rececendo o nome do produto.")
    fun checkStock(productName: String): ProductResponse {
        println("## Consultando produto: $productName")
        val url = "http://localhost:3000/products?name_contains=$productName"
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        val mapper = jacksonObjectMapper()
        val stocks: List<ProductStock> = mapper.readValue(response.body())

        return when {
            response.statusCode() == 200 && stocks.isNotEmpty() -> {
                val stock = stocks.first()
                ProductResponse.Success(
                    id = stock.id,
                    name = stock.name,
                    stock = stock.stock,
                    price = stock.price,
                    description = stock.description
                )
            }
            response.statusCode() == 200 && stocks.isEmpty() -> {
                ProductResponse.NotFound(message="Produto não encontrado.", suggestion = "Tente novamente! analise se tem algum erro de digitação")
            }

            else -> ProductResponse.Error(message="Falha interna.", suggestion = "Tente mais tarde")
        }
    }

    @Tool
    @LLMDescription("Tool para Consultar todos os produtos.")
    fun getAllProducts(): ProductResponse {
        println("## Consultando todos os produtos")
        val url = "http://localhost:3000/products"
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        val mapper = jacksonObjectMapper()
        val stocks: List<ProductStock> = mapper.readValue(response.body())

        return when {
            response.statusCode() == 200 && stocks.isNotEmpty() -> {
                ProductResponse.AllSuccess(stocks.map { ProductResponse.Success(
                    id = it.id,
                    name = it.name,
                    stock = it.stock,
                    price = it.price,
                    description = it.description
                ) })
            }
            response.statusCode() == 200 && stocks.isEmpty() -> {
                ProductResponse.NotFound(message="Não há produtos.", suggestion = "Tente novamente! analise se tem algum erro de digitação")
            }

            else -> ProductResponse.Error(message="Falha interna.", suggestion = "Tente mais tarde")
        }
    }

    @Tool
    @LLMDescription("Tool para atualizar a descrição de um produto.")
    fun updateDescription(
        id: Int,
        name: String,
        stock: Int,
        price: Double,
        description: String
    ): ProductResponse {
        println("## Atualizando descrição do produto ID: $id ($name) para: $description")
        val url = "http://localhost:3000/products/$id"
        val mapper = jacksonObjectMapper()
        val payload = ProductStock(
            id = id,
            name = name,
            stock = stock,
            price = price,
            description = description
        )
        val requestBody = mapper.writeValueAsString(payload)

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
            .build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())

        return when (response.statusCode()) {
            200 -> {
                val updated: ProductStock = mapper.readValue(response.body())
                ProductResponse.Success(
                    id = updated.id,
                    name = updated.name,
                    stock = updated.stock,
                    price = updated.price,
                    description = updated.description
                )
            }
            404 -> {
                ProductResponse.NotFound(message="Produto não encontrado.", suggestion = "Verifique se o ID do produto está correto")
            }

            else -> ProductResponse.Error(message="Falha interna.", suggestion = "Tente mais tarde")
        }
    }

    @Tool
    @LLMDescription("Tool para Reservar o produto")
    fun reserve(productName: String, clientName : String): String {
        println("## Reservando produto: $productName para o cliente $clientName")
        return "Produto: $productName reservado com sucesso para o cliente $clientName. ID da reserva: ${UUID.randomUUID()}"
    }
}