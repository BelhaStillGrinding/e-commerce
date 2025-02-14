package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    @NotBlank(message = "Product name is required")
    @Size(min = 3,max = 50, message = "Product name size must be between 3 and 50 characters")
    private String name;
    private double price;
    @Min(value = 1,message = "The quantity of the product must be greater than 0")
    private int quantity;
    public ProductDTO(Long id) {
        this.id = id;
    }
}
