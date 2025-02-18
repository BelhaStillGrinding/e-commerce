package com.example.demo.service;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.error.exception.ProcessOrderException;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.OrderRepositoryJpa;
import com.example.demo.service.definition.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderValidator {

    @Autowired
    private ProductService productService;
    @Autowired
    private OrderRepositoryJpa orderRepository;


    public void validateOrderProducts(OrderDTO dto) throws Exception {
        for(ProductDTO p : dto.getProducts()){
            ProductDTO product = productService.getProductById(p.getId());
            if(product.getQuantity() < 1){
                throw new ProcessOrderException("Product "+p.getName()+" is out of stock");
            }
        }
    }
    public void validateOrderTotal(OrderDTO dto) throws Exception {
        if(dto.getTotal()> 1000){
            throw new ProcessOrderException("Total price can't be greater than 1000");
        }
    }
    public void validateOrderExists(long id) throws EntityNotFoundException {
        if(orderRepository.existsById(id)) {
            throw new EntityNotFoundException("Product not found");
        }
    }
}
