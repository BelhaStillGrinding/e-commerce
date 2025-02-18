package com.example.demo.service.implementation;

import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.ProductRepositoryJpa;
import com.example.demo.service.ProductValidator;
import com.example.demo.service.definition.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepositoryJpa productRepository;
    private final ProductMapper productMapper;
    private final ProductValidator productValidator;
    @Autowired
    public ProductServiceImpl(ProductRepositoryJpa productRepository, ProductMapper productMapper, ProductValidator productValidator) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productValidator = productValidator;
    }
    @Override
    public ProductDTO insertProduct(ProductDTO dto) {
        return productMapper.toProductDTO(productRepository.save(productMapper.toProduct(dto)));
    }

    @Override
    public ProductDTO getProductById(long id) throws EntityNotFoundException {
        productValidator.validateProductExists(id);
        return productRepository.findById(id).map(productMapper::toProductDTO).get();
    }

    @Override
    public Page<ProductDTO> getAllProducts(int offset, int pageSize) throws EntityNotFoundException {
        Page<Product> productPage=productRepository.findAll(PageRequest.of(offset, pageSize));
        if(productPage.isEmpty())
            throw new EntityNotFoundException("The page you requested is empty");
        List<ProductDTO> res=productPage.getContent().stream().map(productMapper::toProductDTO).collect(Collectors.toList());
        return new PageImpl<>(res,PageRequest.of(offset, pageSize),productPage.getTotalElements());
    }

    @Override
    public ProductDTO deleteProduct(long id) throws EntityNotFoundException {
        productValidator.validateProductExists(id);
        Product product=productRepository.findById(id).get();
        productRepository.deleteById(id);
        return productMapper.toProductDTO(product);
    }

    @Override
    public ProductDTO updateProduct(ProductDTO dto) throws EntityNotFoundException {
        productValidator.validateProductExists(dto.getId());
        Product updatedProduct=productRepository.findById(dto.getId()).get();
        updatedProduct.setName(dto.getName());
        updatedProduct.setPrice(dto.getPrice());
        updatedProduct.setQuantity(dto.getQuantity());
        return productMapper.toProductDTO(productRepository.save(updatedProduct));
    }
}
