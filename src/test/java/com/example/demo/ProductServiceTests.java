package com.example.demo;


import com.example.demo.dto.ProductDTO;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.ProductRepositoryJpa;
import com.example.demo.service.implementation.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductServiceTests {

    @Mock
    private ProductRepositoryJpa productRepositoryJpa;
    @Mock
    private ProductMapper productMapper;
    @InjectMocks
    private ProductServiceImpl productService;

    ProductDTO productdto1= new ProductDTO(1L,"Bici",200,3);
    ProductDTO productdto2= new ProductDTO(2L,"Cuffie",70,4);
    ProductDTO productdto3= new ProductDTO(3L,"Tastiera",20,10);

    List<ProductDTO> productDTOList= Arrays.asList(productdto1,productdto2,productdto3);
    Product product1= new Product(1L,"Bici",200,3);
    Product product2= new Product(2L,"Cuffie",70,4);
    Product product3= new Product(3L,"Tastiera",20,10);

    List<Product> productList= Arrays.asList(product1,product2,product3);
    @Test
    public void findAll() throws Exception {
//        when(productRepositoryJpa.findAll(PageRequest.of(0, 5)).thenReturn();
//        when(productMapper.toProductDTO(product1)).thenReturn(productdto1);
//        when(productMapper.toProductDTO(product2)).thenReturn(productdto2);
//        when(productMapper.toProductDTO(product3)).thenReturn(productdto3);
//        when(productService.getAllProducts(0,5).getContent()).thenReturn(productDTOList);
//        List<ProductDTO> res= productService.getAllProducts(0,5).getContent();
//        assertEquals(3,res.size());
//        verify(productRepositoryJpa, times(1)).findAll();

    }

    @Test
    public void findById() throws Exception {
        when(productRepositoryJpa.findById(1L)).thenReturn(Optional.ofNullable(product1));
        when(productMapper.toProductDTO(product1)).thenReturn(productdto1);
        when(productMapper.toProduct(productdto1)).thenReturn(product1);

        ProductDTO res= productService.getProductById(1L);
        assertEquals(productdto1,res);
        verify(productRepositoryJpa, times(1)).findById(1L);
    }

    @Test
    public void createProduct() throws Exception {
        when(productMapper.toProductDTO(product1)).thenReturn(productdto1);
        when(productMapper.toProduct(productdto1)).thenReturn(product1);
        when(productRepositoryJpa.save(product1)).thenReturn(product1);

        ProductDTO res=productService.insertProduct(productdto1);
        assertEquals(productdto1,res);

        verify(productRepositoryJpa, times(1)).save(product1);
        verify(productMapper, times(1)).toProduct(productdto1);
        verify(productMapper, times(1)).toProductDTO(product1);
    }

    @Test
    public void updateProduct() throws Exception {
        ProductDTO product = new ProductDTO(3L,"Test",200,5);
        when(productService.insertProduct(product)).thenReturn(product);

        product = productService.insertProduct(product); // Ensure product is saved
        when(productRepositoryJpa.findById(product.getId())).thenReturn(Optional.ofNullable(product1));
        when(productService.updateProduct(product)).thenReturn(product);
        // Act - Try updating it
        product.setQuantity(15);
        ProductDTO updatedProduct = productService.updateProduct(product);

        // Assert - Verify the update
        assertNotNull(updatedProduct);
        assertEquals(15, updatedProduct.getQuantity());
    }

    @Test
    public void deleteProduct() throws Exception {
        Long id= 3L;
        when(productRepositoryJpa.findById(id)).thenReturn(Optional.ofNullable(product3));
        doNothing().when(productRepositoryJpa).deleteById(id);
        when(productService.deleteProduct(id)).thenReturn(productdto3);

        verify(productRepositoryJpa, times(1)).deleteById(id);
        verify(productRepositoryJpa, times(1)).findById(id);
    }


}
