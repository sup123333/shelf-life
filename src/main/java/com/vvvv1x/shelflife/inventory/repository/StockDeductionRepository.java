package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.StockDeduction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockDeductionRepository extends JpaRepository<StockDeduction, Long> {
}