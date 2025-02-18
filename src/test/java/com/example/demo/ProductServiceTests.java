package com.example.demo;


import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.ProductRepositoryJpa;
import com.example.demo.service.ProductValidator;
import com.example.demo.service.implementation.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductServiceTests {

    @Mock
    private ProductRepositoryJpa productRepositoryJpa;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private ProductValidator productValidator;
    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    public void setUp() {
         product = new Product(1L, "Bici", 200, 3);
         productDTO = new ProductDTO(1L, "Bici", 200, 3);
    }

    @Test
    public void testCreateProduct() {
        when(productRepositoryJpa.save(product)).thenReturn(product);
        when(productMapper.toProductDTO(product)).thenReturn(productDTO);
        when(productMapper.toProduct(productDTO)).thenReturn(product);

        ProductDTO res = productService.insertProduct(productDTO);

        assertNotNull(res);
        assertEquals(productDTO.getPrice(), res.getPrice());
        verify(productRepositoryJpa, times(1)).save(product);
    }
    @Test
    public void testGetProductById() throws EntityNotFoundException {
        when(productRepositoryJpa.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toProductDTO(product)).thenReturn(productDTO);

        ProductDTO res=productService.getProductById(1L);

        assertNotNull(res);
        assertEquals(productDTO.getPrice(), res.getPrice());
        verify(productRepositoryJpa, times(1)).findById(1L);
    }
    @Test
    public void testGetProductById_NotFound() throws EntityNotFoundException {
        when(productRepositoryJpa.findById(1L)).thenReturn(Optional.empty());
        doThrow(new EntityNotFoundException()).when(productValidator).validateProductExists(1L);

        assertThrows(EntityNotFoundException.class, () -> productService.getProductById(1L));
        verify(productRepositoryJpa, times(0)).findById(1L);
    }
    @Test
    public void testDeleteProduct() throws EntityNotFoundException {
        when(productRepositoryJpa.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toProductDTO(product)).thenReturn(productDTO);
        doNothing().when(productRepositoryJpa).deleteById(1L);

        ProductDTO res = productService.deleteProduct(1L);

        assertNotNull(res);
        assertEquals(productDTO.getPrice(), res.getPrice());
        verify(productRepositoryJpa, times(1)).deleteById(1L);
    }
    @Test
    public void testUpdateProduct() throws EntityNotFoundException {
        when(productRepositoryJpa.findById(1L)).thenReturn(Optional.of(product));
        when(productRepositoryJpa.save(product)).thenReturn(product);
        when(productMapper.toProductDTO(product)).thenReturn(productDTO);

        ProductDTO res= productService.updateProduct(productDTO);

        assertNotNull(res);
        assertEquals(productDTO.getPrice(), res.getPrice());
        verify(productRepositoryJpa, times(1)).save(product);
    }
    @Test
    void testGetAllProducts() throws EntityNotFoundException {
        int offset = 0;
        int pageSize = 5;

        // Mock product repository response
        Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(offset, pageSize), 1);
        when(productRepositoryJpa.findAll(PageRequest.of(offset, pageSize))).thenReturn(productPage);

        // Mock product mapping
        when(productMapper.toProductDTO(product)).thenReturn(productDTO);

        // Call the method
        Page<ProductDTO> result = productService.getAllProducts(offset, pageSize);

        // Assertions
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Bici", result.getContent().get(0).getName());

        // Verify interactions
        verify(productRepositoryJpa, times(1)).findAll(PageRequest.of(offset, pageSize));
        verify(productMapper, times(1)).toProductDTO(product);
    }


}





