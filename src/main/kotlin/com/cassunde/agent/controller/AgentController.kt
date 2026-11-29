package com.cassunde.agent.controller

import com.cassunde.agent.llm.strategy.StockAssistantStrategy
import com.cassunde.agent.llm.strategy.StockStrategy
import kotlinx.coroutines.runBlocking
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class StockAgentRequest(
    val message: String
)

@RestController
@RequestMapping("/api/agent/stock")
class AgentController(
    private val stockStrategy: StockStrategy,
    private val stockAssistantStrategy: StockAssistantStrategy
) {

    @PostMapping
    fun processStock(@RequestBody request: StockAgentRequest): ResponseEntity<String> = runBlocking {
        val response = stockStrategy.processStock(request.message)
        ResponseEntity.ok(response)
    }

    @PostMapping("/chat")
    fun chatStock(@RequestBody request: StockAgentRequest): ResponseEntity<String> = runBlocking {
        val response = stockAssistantStrategy.chat(request.message)
        ResponseEntity.ok(response)
    }
}
