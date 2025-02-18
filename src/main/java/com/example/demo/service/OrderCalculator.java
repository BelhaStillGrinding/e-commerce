package com.example.demo.service;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ProductDTO;
import org.springframework.stereotype.Component;

@Component
public class OrderCalculator {

    public double calculateOrderTotal(OrderDTO dto) {
        return dto.getProducts().stream().mapToDouble(ProductDTO::getPrice).sum();
    }
}
