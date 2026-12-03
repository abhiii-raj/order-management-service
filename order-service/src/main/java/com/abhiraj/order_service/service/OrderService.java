package com.abhiraj.order_service.service;

import com.abhiraj.order_service.dto.request.OrderItemRequest;
import com.abhiraj.order_service.dto.request.OrderRequest;
import com.abhiraj.order_service.dto.response.OrderItemResponse;
import com.abhiraj.order_service.dto.response.OrderResponse;
import com.abhiraj.order_service.entity.Order;
import com.abhiraj.order_service.entity.OrderItem;
import com.abhiraj.order_service.enums.OrderStatus;
import com.abhiraj.order_service.exception.OrderNotFoundException;
import com.abhiraj.order_service.repository.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request){
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for(OrderItemRequest itemRequest: request.getItems()){
            OrderItem item = new OrderItem();
            item.setProductId(item.getProductId());
            item.setQuantity(item.getQuantity());
            item.setUnitPrice(item.getUnitPrice());
            BigDecimal lineTotal = itemRequest.getUnitPrice()
                            .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            item.setLineTotal(lineTotal);
            order.addItem(item);
            totalAmount = totalAmount.add(lineTotal);
        }
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long id){
        Order order = orderRepository.findById(id)
                .orElseThrow(()->
                        new OrderNotFoundException("Order with id "+id+" is not found"));
        return mapToResponse(order);
    }

    public List<OrderResponse> getAllOrders(){
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void deleteOrder(Long id){
        Order order = orderRepository.findById(id)
                    .orElseThrow(()->
                            new OrderNotFoundException("Order with id "+id+" is not found"));
        orderRepository.deleteById(id);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus status){
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order with id "+ id+ " is not found"));

        order.setStatus(status);
        return mapToResponse(order);
    }

    private OrderResponse mapToResponse(Order order){
        List<OrderItemResponse> itemResponses  = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                )).toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
