package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery,Long> {
}
