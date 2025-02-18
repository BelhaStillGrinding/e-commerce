package com.example.demo;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.model.*;
import com.example.demo.repository.jpa.definition.OrderRepositoryJpa;
import com.example.demo.service.OrderCalculator;
import com.example.demo.service.OrderValidator;
import com.example.demo.service.definition.ClientService;
import com.example.demo.service.definition.ProductService;
import com.example.demo.service.implementation.OrderServiceImpl;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
public class OrderServiceTests {

    @Mock
    OrderRepositoryJpa orderRepositoryJpa;

    @Mock
    OrderMapper orderMapper;

    @InjectMocks
    OrderServiceImpl orderService;
    @Mock
    ProductService productService;
    @Mock
    OrderValidator orderValidator;
    @Mock
    OrderCalculator orderCalculator;

    @Mock
    ClientService clientService;

    private Order order;
    private OrderDTO orderDTO;
    private Client client;
    private ClientDTO clientDTO;
    private List<Product> productList;
    private List<ProductDTO> productDTOList;

    @BeforeEach
    void setUp() {
        client = new Client(1L, "John", "Doe", "john.doe@example.com", "+123456789", Role.USER, "password");
        clientDTO = new ClientDTO(1L, "John", "Doe", "john.doe@example.com", "+123456789", "password", Role.USER);

        Product product1 = new Product(1L, "Bici", 200, 3);
        Product product2 = new Product(2L, "Cuffie", 70, 4);
        Product product3 = new Product(3L, "Tastiera", 20, 10);

        productList = Arrays.asList(product1, product2, product3);

        ProductDTO productDTO1 = new ProductDTO(1L, "Bici", 200, 3);
        ProductDTO productDTO2 = new ProductDTO(2L, "Cuffie", 70, 4);
        ProductDTO productDTO3 = new ProductDTO(3L, "Tastiera", 20, 10);

        productDTOList = Arrays.asList(productDTO1, productDTO2, productDTO3);

        order = new Order(1L, LocalDateTime.now(), 290, OrderState.PENDING, client,productList);
        orderDTO = new OrderDTO(1L, LocalDateTime.now(), 290, productDTOList, clientDTO, OrderState.PENDING);

    }

    @Test
    public void testCreateOrder() throws Exception{
        when(orderMapper.toOrder(orderDTO)).thenReturn(order);
        when(orderMapper.toOrderDTO(order)).thenReturn(orderDTO);
        when(orderRepositoryJpa.save(order)).thenReturn(order);
        when(productService.getProductById(anyLong())).thenReturn(productDTOList.get(0));
        when(clientService.getClientById(anyLong())).thenReturn(clientDTO);

        OrderDTO res= orderService.createOrder(orderDTO);

        assertNotNull(res);
        assertEquals(orderDTO.getTotal(), res.getTotal());
        verify(orderRepositoryJpa, times(1)).save(order);
    }

    @Test
    public void testGetOrderById() throws Exception{
        when(orderRepositoryJpa.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toOrderDTO(order)).thenReturn(orderDTO);

        OrderDTO res= orderService.getOrderById(1L);

        assertNotNull(res);
        assertEquals(orderDTO.getTotal(), res.getTotal());
        verify(orderRepositoryJpa, times(1)).findById(1L);
    }

    @Test
    public void testGetOrderById_NotFound() throws Exception{
        when(orderRepositoryJpa.existsById(1L)).thenReturn(false);
        doThrow(new EntityNotFoundException()).when(orderValidator).validateOrderExists(1L);
        assertThrows(EntityNotFoundException.class, () -> orderService.getOrderById(1L));
        verify(orderRepositoryJpa, times(0)).findById(1L);
    }

    @Test
    public void testDeleteOrder() throws Exception{
        when(orderRepositoryJpa.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toOrderDTO(order)).thenReturn(orderDTO);
        doNothing().when(orderRepositoryJpa).deleteById(1L);

        OrderDTO res= orderService.deleteOrder(1L);
        assertNotNull(res);
        assertEquals(orderDTO.getTotal(), res.getTotal());
        verify(orderRepositoryJpa, times(1)).delete(order);
    }

    @Test
    public void testUpdateOrder() throws Exception{
        when(orderRepositoryJpa.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepositoryJpa.save(order)).thenReturn(order);
        when(orderMapper.toOrderDTO(order)).thenReturn(orderDTO);
        when(orderMapper.toOrder(orderDTO)).thenReturn(order);
        when(productService.getProductById(1L)).thenReturn(productDTOList.get(0));
        when(productService.getProductById(2L)).thenReturn(productDTOList.get(1));
        when(productService.getProductById(3L)).thenReturn(productDTOList.get(2));


        OrderDTO res= orderService.updateOrder(orderDTO);

        assertNotNull(res);
        assertEquals(orderDTO.getTotal(), res.getTotal());
        verify(orderRepositoryJpa, times(1)).save(order);
    }

    @Test
    public void testGetAllOrders() throws Exception{
        int offset = 0;
        int pageSize = 5;

        Page<Order> productPage = new PageImpl<>(List.of(order), PageRequest.of(offset,pageSize),1);
        when(orderRepositoryJpa.findAll(PageRequest.of(offset,pageSize))).thenReturn(productPage);

        when(orderMapper.toOrderDTO(order)).thenReturn(orderDTO);

        Page<OrderDTO> res= orderService.getAllOrders(offset, pageSize);

        assertNotNull(res);
        assertEquals(1,res.getTotalElements());
        assertEquals(1,res.getContent().size());
        assertEquals(orderDTO.getTotal(), res.getContent().get(0).getTotal());

        verify(orderRepositoryJpa, times(1)).findAll(PageRequest.of(offset,pageSize));
    }

}
