package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.CustomerClient;
import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.client.ProductClient.ProductDetails;
import com.ecommerce.order_service.client.ProductFeignClient;
import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.entity.*;
import com.ecommerce.order_service.exception.*;
import com.ecommerce.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public OrderService(
            OrderRepository orderRepository,
            CustomerClient customerClient,
            ProductClient productClient) {

        this.orderRepository = orderRepository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        // Step 1: Validate customer
        customerClient.validateCustomer(request.customerId());

        CustomerOrder order = new CustomerOrder();

        order.setCustomerId(request.customerId());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Step 2: Fetch product details and calculate total
        for (OrderItemRequest itemRequest : request.items()) {

            ProductFeignClient.ProductDetails product =
                    productClient.getProduct(itemRequest.productId());

            // Step 3: Check available stock
            if (product.stockQuantity() < itemRequest.quantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: "
                                + product.name());
            }

            OrderItem item = new OrderItem();

            item.setProductId(product.id());
            item.setProductName(product.name());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.price());

            order.addItem(item);

            BigDecimal subtotal = product.price()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            totalAmount = totalAmount.add(subtotal);
        }

        // Step 4: Set calculated total
        order.setTotalAmount(totalAmount);

        // Step 5: Save order
        CustomerOrder savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {

        return mapToResponse(findOrderById(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(UUID customerId) {

        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatus status) {

        CustomerOrder order = findOrderById(id);

        order.setStatus(status);

        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public void deleteOrder(UUID id) {

        CustomerOrder order = findOrderById(id);

        orderRepository.delete(order);
    }

    private CustomerOrder findOrderById(UUID id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found: " + id));
    }

    private OrderResponse mapToResponse(CustomerOrder order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> {

                    BigDecimal subtotal = item.getUnitPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    return new OrderItemResponse(
                            item.getId(),
                            item.getProductId(),
                            item.getProductName(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            subtotal
                    );
                })
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                items,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}