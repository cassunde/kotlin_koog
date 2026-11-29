package com.cassunde.agent.samples.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Detalhes sobre o produto")
@JsonIgnoreProperties(ignoreUnknown = true)
data class ProductStock(
    @property:LLMDescription("ID do Produto")
    val id : Int,
    @property:LLMDescription("Nome do Produto")
    val name : String,
    @property:LLMDescription("Quantidade de itens no estoque")
    val stock : Int,
    @property:LLMDescription("Preco unitario do produto")
    val price: Double,
    @property:LLMDescription("Descricao do produto")
    val description: String = ""
)
