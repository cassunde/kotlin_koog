package com.cassunde.agent.controller

import com.cassunde.agent.services.StockResponse
import com.cassunde.agent.services.StockService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class StockController(
    private val stockService: StockService
) {

    @GetMapping("/{productName}/stock")
    fun findStockByProductId(@PathVariable productName: String): ResponseEntity<StockResponse> {
        val response = stockService.findStockByProductId(productName)
        return ResponseEntity.ok(response)
    }
}
