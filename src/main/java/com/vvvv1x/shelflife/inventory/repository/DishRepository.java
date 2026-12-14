package com.vvvv1x.shelflife.inventory.repository;

import com.vvvv1x.shelflife.inventory.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DishRepository extends JpaRepository<Dish, Long> {
}