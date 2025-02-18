package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.ProductRepositoryJpa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductValidator {
    @Autowired
    private ProductRepositoryJpa productRepository;

    public void validateProductExists(long id) throws EntityNotFoundException {
        if(productRepository.existsById(id)) {
            throw new EntityNotFoundException("Product not found");
        }
    }
}
