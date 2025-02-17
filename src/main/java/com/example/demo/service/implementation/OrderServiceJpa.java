package com.example.demo.service.implementation;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ProductDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.error.exception.ProcessOrderException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Order;
import com.example.demo.model.OrderState;
import com.example.demo.model.Product;
import com.example.demo.repository.jpa.definition.OrderRepositoryJpa;
import com.example.demo.service.definition.ClientService;
import com.example.demo.service.definition.OrderService;
import com.example.demo.service.definition.ProductService;
import com.example.demo.specification.OrderSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderServiceJpa implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderRepositoryJpa orderRepository;
    private final ProductService productService;
    private final ClientService clientService;
    private final ProductMapper productMapper;

    @Autowired
    public OrderServiceJpa(OrderMapper orderMapper, OrderRepositoryJpa orderRepository, ProductService productService, ClientService clientService, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.clientService = clientService;
        this.productMapper = productMapper;
    }
    @Override
    public OrderDTO createOrder(OrderDTO dto) throws Exception{
        dto.setProducts(dto.getProducts().stream().map(p -> {
            try {
                return productService.getProductById(p.getId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toList()));
        for(ProductDTO p:dto.getProducts()) {
            ProductDTO product=productService.getProductById(p.getId());
            if(product.getQuantity()<1)
                throw new ProcessOrderException("Product"+product.getName()+" out of stock");
        }
        for(ProductDTO p:dto.getProducts()) {
            p.setQuantity(p.getQuantity() - 1);
            productService.updateProduct(p);
        }
        dto.setTotal(dto.getProducts().stream().mapToDouble(ProductDTO::getPrice).sum());
        if(dto.getTotal()>1000)
            throw new ProcessOrderException("The total price of products can't be greater than 1000");
        dto.setOrderDate(LocalDateTime.now());
        dto.setClient(clientService.getClientById(dto.getClient().getId()));
        dto.setState(OrderState.PENDING);
        return orderMapper.toOrderDTO(orderRepository.save(orderMapper.toOrder(dto)));
    }

    @Override
    public OrderDTO getOrderById(long id) throws EntityNotFoundException{
        return orderRepository.findById(id).map(orderMapper::toOrderDTO).orElseThrow(EntityNotFoundException::new);
    }

    @Override
    public Page<OrderDTO> getAllOrders(int offset, int pageSize) throws EntityNotFoundException{
        Page<Order> orderPage = orderRepository.findAll(PageRequest.of(offset, pageSize));
        if(orderPage.isEmpty())
            throw new EntityNotFoundException("The page requested is empty");
        List<OrderDTO> orderDTOs = orderPage.getContent()
                .stream()
                .map(orderMapper::toOrderDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(orderDTOs, PageRequest.of(offset, pageSize), orderPage.getTotalElements());

    }

    @Override
    public OrderDTO deleteOrder(long id) throws EntityNotFoundException{
        Order order=orderRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        orderRepository.deleteById(id);
        return orderMapper.toOrderDTO(order);
    }

    @Transactional
    @Override
    public OrderDTO updateOrder(OrderDTO dto) throws Exception{
        Optional<Order> order=orderRepository.findById(dto.getId());
        if(!order.isPresent()) {
            throw new EntityNotFoundException("Order not found");
        }
        if(order.get().getState().equals(OrderState.COMPLETATO)){
            throw new ProcessOrderException("The order is already completed therefore you can't update it");
        }

        for(ProductDTO p:dto.getProducts()) {
            ProductDTO product=productService.getProductById(p.getId());
            if(product.getQuantity()<1)
                throw new ProcessOrderException("Product"+product.getName()+" out of stock");
        }
        for(ProductDTO p:dto.getProducts()) {
            ProductDTO product=productService.getProductById(p.getId());
            product.setQuantity(product.getQuantity() - 1);
            productService.updateProduct(product);
        }
        dto.setTotal(dto.getProducts().stream().mapToDouble(ProductDTO::getPrice).sum());
        if(dto.getTotal()>1000)
            throw new ProcessOrderException("The total price of products can't be greater than 1000");
        dto.setOrderDate(LocalDateTime.now());
        dto.setClient(clientService.getClientById(dto.getClient().getId()));
        dto.setState(OrderState.PENDING);
        return orderMapper.toOrderDTO(orderRepository.save(orderMapper.toOrder(dto)));
    }

    @Override
    public Page<OrderDTO> getOrdersByCriteria(LocalDate from, double total, int offset, int pageSize) {
        // Build the pageable object
        Pageable pageable = PageRequest.of(offset, pageSize);

        Specification<Order> spec = OrderSpecification.getOrdersByCriteria(from, total);
        Page<Order> orderPage = orderRepository.findAll(spec, pageable);
        List<OrderDTO> res = orderPage.stream().map(orderMapper::toOrderDTO).collect(Collectors.toList());

        return new PageImpl<>(res, pageable, orderPage.getTotalElements());
    }

    @Transactional
    @Override
    public OrderDTO processOrder(OrderDTO dto) throws Exception {
        Order order=orderRepository.findById(dto.getId()).orElseThrow(()->new EntityNotFoundException("Order not found"));
        if(order.getState()!=OrderState.PENDING) {
            throw new ProcessOrderException("Only Pending orders can be processed");
        }
        order.setState(OrderState.COMPLETATO);
        return orderMapper.toOrderDTO(orderRepository.save(order));

    }
    @Transactional
    @Override
    public OrderDTO cancelOrder(OrderDTO dto) throws Exception {
        Order order=orderRepository.findById(dto.getId()).orElseThrow(()->new EntityNotFoundException("Order not found"));
        if(order.getState()!=OrderState.PENDING) {
            throw new ProcessOrderException("Only Pending orders can be cancelled, this order is "+order.getState());
        }
        for(Product p:order.getProducts()) {
            p.setQuantity(p.getQuantity() + 1);
            productService.updateProduct(productMapper.toProductDTO(p));
        }
        order.setState(OrderState.CANCELATO);
        return orderMapper.toOrderDTO(orderRepository.save(order));
    }

    @Transactional
    @Scheduled(fixedRate = 60000)  // Run every minute
    public void cancelExpiredOrders() throws Exception {
        // Use the Specification to find pending orders older than 15 minutes
        List<Order> pendingOrders = orderRepository.findAll(OrderSpecification.isPendingAndOlderThan15Minutes());

        for (Order order : pendingOrders) {
            // Cancel the order
            cancelOrder(orderMapper.toOrderDTO(order));
        }
    }

}
