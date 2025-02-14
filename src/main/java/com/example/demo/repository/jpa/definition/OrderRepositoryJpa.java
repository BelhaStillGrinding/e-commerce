package com.example.demo.repository.jpa.definition;

import com.example.demo.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrderRepositoryJpa extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
}
