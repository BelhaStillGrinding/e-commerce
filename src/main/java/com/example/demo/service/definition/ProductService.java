package com.example.demo.service.definition;

import com.example.demo.dto.ProductDTO;
import org.springframework.data.domain.Page;

public interface ProductService {
    ProductDTO insertProduct(ProductDTO dto);
    ProductDTO getProductById(long id) throws Exception;
    Page<ProductDTO> getAllProducts(int offset, int pageSize) throws Exception;
    ProductDTO deleteProduct(long id) throws Exception;
    ProductDTO updateProduct(ProductDTO dto) throws Exception;
}
