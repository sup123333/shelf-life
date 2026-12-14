package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}