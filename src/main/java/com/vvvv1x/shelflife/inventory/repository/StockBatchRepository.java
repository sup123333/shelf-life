package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;




@Repository
public interface StockBatchRepository extends JpaRepository<StockBatch,Long> {
    @Query("""
        SELECT b FROM StockBatch b
        WHERE b.ingredient.id = :ingredientId
          AND b.remainingQuantity > 0
          AND b.expiresAt > :now
        ORDER BY b.expiresAt, b.id
        """)
    List<StockBatch> findUsableBatches(@Param("ingredientId") Long ingredientId,
                                       @Param("now") Instant now);
}
