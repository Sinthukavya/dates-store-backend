package com.example.DatesStore.repository;

import com.example.DatesStore.entity.OrderHeader;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderHeader, Long> {
    List<OrderHeader> findByCustomerId(Long customerId);
}
