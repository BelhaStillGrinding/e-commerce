package com.example.demo.controller;

import com.example.demo.dto.OrderDTO;
import com.example.demo.service.definition.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ResponseEntity<OrderDTO> createOrder(@RequestBody @Valid OrderDTO orderDTO) throws Exception {
        return ResponseEntity.ok().body(orderService.createOrder(orderDTO));

    }
    @GetMapping("/pagination/{offset}/{pageSize}")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(@PathVariable int offset, @PathVariable int pageSize) throws Exception {
        return ResponseEntity.ok().body(orderService.getAllOrders(offset,pageSize));
    }
    @GetMapping("/search")
    public ResponseEntity<OrderDTO> getOrderById(@RequestParam long id) throws Exception {
        return ResponseEntity.ok().body(orderService.getOrderById(id));
    }
    @DeleteMapping("/delete")
    public ResponseEntity<OrderDTO> deleteOrder(@RequestParam long id) throws Exception {
        return ResponseEntity.ok().body(orderService.deleteOrder(id));
    }
    @PutMapping("/update")
    public ResponseEntity<OrderDTO> updateOrder(@RequestBody OrderDTO orderDTO) throws Exception {
        return ResponseEntity.ok().body(orderService.updateOrder(orderDTO));
    }
    @GetMapping("/filter/{offset}/{pageSize}")
    public ResponseEntity<Page<OrderDTO>> getOrdersByCriteria (
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false, defaultValue = "0") double total,
            @PathVariable(required = false) int offset,
            @PathVariable(required = false) int pageSize) throws Exception {

        return ResponseEntity.ok().body(orderService.getOrdersByCriteria(from, total,offset,pageSize));
    }
    @PostMapping("/process")
    public ResponseEntity<OrderDTO> processOrder(@RequestBody OrderDTO orderDTO) throws Exception {
        return ResponseEntity.ok().body(orderService.processOrder(orderDTO));
    }
    @PostMapping("/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@RequestBody OrderDTO orderDTO) throws Exception {
        return ResponseEntity.ok().body(orderService.cancelOrder(orderDTO));
    }
}
