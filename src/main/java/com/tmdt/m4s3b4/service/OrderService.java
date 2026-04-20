package com.tmdt.m4s3b4.service;

import com.tmdt.m4s3b4.dto.OrderRequestDTO;
import com.tmdt.m4s3b4.dto.OrderResponseDTO;
import com.tmdt.m4s3b4.dto.ProductResponseDTO;
import com.tmdt.m4s3b4.entity.Order;
import com.tmdt.m4s3b4.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient webClient;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        // Gọi Product Service để lấy giá
        ProductResponseDTO product = webClient.get()
                .uri("/api/v1/products/{id}", request.getProductId())
                .retrieve()
                .bodyToMono(ProductResponseDTO.class)
                .block();   // block() vì hiện tại dùng synchronous

        if (product == null) {
            throw new RuntimeException("Không tìm thấy sản phẩm");
        }

        double totalAmount = product.getPrice() * request.getQuantity();

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .totalAmount(totalAmount)
                .orderDate(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }

    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        return convertToResponse(order);
    }

    private OrderResponseDTO convertToResponse(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .orderDate(order.getOrderDate())
                .build();
    }
}
