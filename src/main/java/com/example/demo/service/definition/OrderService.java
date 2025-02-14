package com.example.demo.service.definition;

import com.example.demo.dto.OrderDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface OrderService {
    OrderDTO createOrder(OrderDTO dto) throws Exception;
    OrderDTO getOrderById(long id) throws Exception;
    Page<OrderDTO> getAllOrders(int offset, int pageSize) throws Exception;
    OrderDTO deleteOrder(long id) throws Exception;
    OrderDTO updateOrder(OrderDTO dto) throws Exception;
    Page<OrderDTO> getOrdersByCriteria(LocalDate from, double total, int offset, int pageSize) throws Exception;
    OrderDTO processOrder(OrderDTO dto) throws Exception;
    OrderDTO cancelOrder(OrderDTO dto) throws Exception;
}
