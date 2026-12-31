package com.shopapi.ecommerceMini.repository;

import com.shopapi.ecommerceMini.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
