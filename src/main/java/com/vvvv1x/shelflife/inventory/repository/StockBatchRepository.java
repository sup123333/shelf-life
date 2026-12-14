package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface StockBatchRepository extends JpaRepository<StockBatch, Long> {
    String USABLE_BATCHES_QUERY = """
            SELECT b FROM StockBatch b
            WHERE b.ingredient.id = :ingredientId
              AND b.remainingQuantity > 0
              AND b.expiresAt > :now
            ORDER BY b.expiresAt, b.id
            """;

    @Query(USABLE_BATCHES_QUERY)
    List<StockBatch> findUsableBatches(@Param("ingredientId") Long ingredientId,
                                       @Param("now") Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(USABLE_BATCHES_QUERY)
    List<StockBatch> findUsableBatchesForUpdate(@Param("ingredientId") Long ingredientId,
                                                @Param("now") Instant now);

    @Query("""
        SELECT b FROM StockBatch b
        WHERE b.remainingQuantity > 0
          AND b.expiresAt <= :cutoff
        ORDER BY b.expiresAt, b.id
        """)
    List<StockBatch> findBatchesExpiringBy(@Param("cutoff") Instant cutoff);
}
