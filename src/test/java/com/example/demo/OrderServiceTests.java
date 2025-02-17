package com.example.demo;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.model.*;
import com.example.demo.repository.jpa.definition.OrderRepositoryJpa;
import com.example.demo.service.definition.ClientService;
import com.example.demo.service.definition.OrderService;
import com.example.demo.service.definition.ProductService;
import com.example.demo.service.implementation.OrderServiceJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
public class OrderServiceTests {

    @Mock
    OrderRepositoryJpa orderRepositoryJpa;

    @Mock
    OrderMapper orderMapper;

    @InjectMocks
    OrderServiceJpa orderService;
    @Mock
    ProductService productService;

    @Mock
    ClientService clientService;

    Product product1= new Product(1L,"Bici",200,3);
    Product product2= new Product(2L,"Cuffie",70,4);
    Product product3= new Product(3L,"Tastiera",20,10);

    Client client = new Client(1L,"Belhassen","Ben Ali","b.belhassen@yahoo.com","+393276867510", Role.USER,"Test123!");

    List<Product> productList= Arrays.asList(product1,product2,product3);
    Order order1 = new Order(1L, LocalDateTime.now(),200, OrderState.PENDING,client, productList);


    ProductDTO productdto1= new ProductDTO(1L,"Bici",200,8);
    ProductDTO productdto2= new ProductDTO(2L,"Cuffie",70,4);
    ProductDTO productdto3= new ProductDTO(3L,"Tastiera",20,10);

    ClientDTO clientdto = new ClientDTO(1L,"Belhassen","Ben Ali","b.belhassen@yahoo.com","+393276867510","Test123!", Role.USER);

    List<ProductDTO> productdtoList= Arrays.asList(productdto1,productdto2,productdto3);
    OrderDTO orderdto1 = new OrderDTO(1L, LocalDateTime.now(),200, productdtoList,clientdto, OrderState.PENDING);
    @Test
    public void findAll() {

    }
    @Test
    public void findById() throws EntityNotFoundException {
        when(orderRepositoryJpa.findById(1L)).thenReturn(Optional.ofNullable(order1));

        when(orderMapper.toOrderDTO(order1)).thenReturn(orderdto1);
        when(orderMapper.toOrder(orderdto1)).thenReturn(order1);

        OrderDTO res= orderService.getOrderById(1L);

        assertEquals(res, orderdto1);
        assertEquals(200,res.getTotal());
        verify(orderRepositoryJpa).findById(1L);


    }
    @Test
    public void create() throws Exception {
        when(orderMapper.toOrderDTO(order1)).thenReturn(orderdto1);
        when(orderMapper.toOrder(orderdto1)).thenReturn(order1);

        when(orderRepositoryJpa.save(order1)).thenReturn(order1);
        when(productService.getProductById(1L)).thenReturn(productdto1);
        when(productService.getProductById(2L)).thenReturn(productdto2);
        when(productService.getProductById(3L)).thenReturn(productdto3);
        when(clientService.getClientById(1L)).thenReturn(clientdto);

        OrderDTO res = orderService.createOrder(orderdto1);
        assertEquals(res, orderdto1);
        verify(orderRepositoryJpa).save(order1);
        verify(orderMapper,times(1)).toOrder(orderdto1);
        verify(orderMapper,times(1)).toOrderDTO(order1);
    }

    @Test
    public void update() throws Exception {
        OrderDTO orderdto2 = new OrderDTO(2L, LocalDateTime.now(),300, productdtoList,clientdto, OrderState.PENDING);
        Order order2 = new Order(2L, LocalDateTime.now(),300, OrderState.PENDING,client, productList);

        when(orderRepositoryJpa.findById(2L)).thenReturn(Optional.of(order2));
        when(productService.getProductById(1L)).thenReturn(productdto1);
        when(productService.getProductById(2L)).thenReturn(productdto2);
        when(productService.getProductById(3L)).thenReturn(productdto3);
        when(clientService.getClientById(1L)).thenReturn(clientdto);
        when(orderService.updateOrder(orderdto2)).thenReturn(orderdto2);

        when(orderService.createOrder(orderdto2)).thenReturn(orderdto2);
        when(orderMapper.toOrder(orderdto2)).thenReturn(order2);
        when(orderMapper.toOrderDTO(order2)).thenReturn(orderdto2);
        orderdto2= orderService.createOrder(orderdto2);


        orderdto2.setProducts(Arrays.asList(productdto3,productdto2));
        OrderDTO res= orderService.updateOrder(orderdto2);


        assertNotNull(res);
        assertEquals(2, res.getProducts().size());
    }
    @Test
    public void delete() throws Exception {
        Long id= 1L;
        when(orderRepositoryJpa.findById(id)).thenReturn(Optional.of(order1));
        doNothing().when(orderRepositoryJpa).delete(order1);
        when(orderService.deleteOrder(id)).thenReturn(orderdto1);

        verify(orderRepositoryJpa, times(1)).deleteById(id);
        verify(orderRepositoryJpa,times(1)).findById(id);
    }

}
