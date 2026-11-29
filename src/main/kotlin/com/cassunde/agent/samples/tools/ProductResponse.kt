package com.cassunde.agent.samples.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Resultado da busca produtos, podendo ser sucesso ou erro de domínio")
sealed interface ProductResponse {

    @Serializable
    @SerialName("success")
    @LLMDescription("Retornado quando o produto é localizado com sucesso")
    data class Success(
        @property:LLMDescription("ID do Produto")
        val id : Int,
        @property:LLMDescription("Nome do Produto")
        val name : String,
        @property:LLMDescription("Quantidade de itens no estoque")
        val stock : Int,
        @property:LLMDescription("Preco unitario do produto")
        val price: Double,
        @property:LLMDescription("Descricao do produto")
        val description: String
    ): ProductResponse

    @Serializable
    @SerialName("success_for_all")
    @LLMDescription("Retornado todos os produtos com sucesso")
    data class AllSuccess(
        @property:LLMDescription("Lista com todos os produtos")
        val allProducts : List<Success>
    ): ProductResponse

    @Serializable
    @SerialName("not_found")
    @LLMDescription("Retornado quando o produto não é localizado")
    data class NotFound(
        @property:LLMDescription("Motivo ou detalhe do registro não encontrado")
        val message: String,
        @property:LLMDescription("Sugestão para o agente")
        val suggestion: String
    ) : ProductResponse

    @Serializable
    @SerialName("error")
    @LLMDescription("Retornado quando ocorreu erro interno")
    data class Error(
        @property:LLMDescription("Motivo ou detalhe do registro não encontrado")
        val message: String,
        @property:LLMDescription("Sugestão para o agente")
        val suggestion: String
    ) : ProductResponse
}