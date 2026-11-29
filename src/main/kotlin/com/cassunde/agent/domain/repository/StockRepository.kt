package com.cassunde.agent.domain.repository

import com.cassunde.agent.domain.entity.StockEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface StockRepository : JpaRepository<StockEntity, Long> {

    @Query("SELECT s FROM StockEntity s JOIN FETCH s.product p WHERE p.name = :name")
    fun findStockByName(@Param("name") name: String): StockEntity?

    @Query("SELECT s FROM StockEntity s JOIN FETCH s.product p WHERE s.balance > 0")
    fun findAllAvailableInStock(): List<StockEntity>
}
