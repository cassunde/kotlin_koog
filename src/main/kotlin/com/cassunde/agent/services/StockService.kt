package com.cassunde.agent.services

import com.cassunde.agent.domain.repository.StockRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.ResponseStatus
import java.math.BigDecimal

data class StockResponse(
    val stockId: Long,
    val productId: Long,
    val productName: String,
    val productPrice: BigDecimal,
    val balance: Int
)

@ResponseStatus(HttpStatus.NOT_FOUND)
class StockNotFoundException(productName: String) :
    RuntimeException("Stock not found for product ID: $productName")

@Service
class StockService(
    private val stockRepository: StockRepository
) {

    @Transactional(readOnly = true)
    fun findStockByProductId(productName: String): StockResponse {
        val stock = stockRepository.findStockByName(productName)
            ?: throw StockNotFoundException(productName)

        return StockResponse(
            stockId = requireNotNull(stock.id),
            productId = requireNotNull(stock.product.id),
            productName = stock.product.name,
            productPrice = stock.product.price,
            balance = stock.balance
        )
    }
}
